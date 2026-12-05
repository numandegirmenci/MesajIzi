package app.clearsms.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import app.clearsms.data.db.MessageDao
import app.clearsms.data.db.MessageEntity
import app.clearsms.domain.model.Category
import app.clearsms.notification.ActionReminderNotifier
import app.clearsms.ui.inbox.ActionQueueStore
import app.clearsms.ui.inbox.actionKey
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/** User-requested reminder; no SMS text or sender is exposed in the notification. */
@HiltWorker
class ActionReminderWorker
    @AssistedInject
    constructor(
        @Assisted context: Context,
        @Assisted params: WorkerParameters,
        private val messageDao: MessageDao,
        private val store: ActionQueueStore,
        private val notifier: ActionReminderNotifier,
    ) : CoroutineWorker(context, params) {
        override suspend fun doWork(): Result {
            val message = messageDao.getById(inputData.getLong("id", -1)) ?: return Result.success()
            val until = inputData.getLong("until", 0)
            if (message.timestamp != inputData.getLong("timestamp", -1)) return Result.success()
            if (store.states.first()[actionKey(message)] != until) return Result.success()
            if (message.deletedAt != null || message.isOutgoing || message.isBlockedSender) return Result.success()
            if (message.category == Category.SPAM || message.category == Category.OTP) return Result.success()
            if (message.extractedDataJson?.contains("\"insight_kind\":\"ACTION_REQUIRED\"") != true) return Result.success()
            if (System.currentTimeMillis() < until) return Result.retry()

            notifier.notifyReminder(message)
            return Result.success()
        }

        companion object {
            fun workName(message: MessageEntity): String = "action-reminder-${actionKey(message)}"

            fun enqueue(
                workManager: WorkManager,
                message: MessageEntity,
                until: Long,
            ) {
                val request =
                    OneTimeWorkRequestBuilder<ActionReminderWorker>()
                        .setInitialDelay((until - System.currentTimeMillis()).coerceAtLeast(0), TimeUnit.MILLISECONDS)
                        .setInputData(workDataOf("id" to message.id, "timestamp" to message.timestamp, "until" to until))
                        .build()
                workManager.enqueueUniqueWork(workName(message), ExistingWorkPolicy.REPLACE, request)
            }
        }
    }
