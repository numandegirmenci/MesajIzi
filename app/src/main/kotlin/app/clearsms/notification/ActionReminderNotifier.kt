package app.clearsms.notification

import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import app.clearsms.ConversationDeepLink
import app.clearsms.R
import app.clearsms.data.db.MessageEntity
import app.clearsms.domain.model.StartDestination
import app.clearsms.work.ActionReminderWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Explicit reminders respect the same section and sender settings as incoming SMS. */
@Singleton
class ActionReminderNotifier
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val sectionGate: NotificationSectionGate,
        private val mutedSenderGate: MutedSenderGate,
    ) {
        suspend fun notifyReminder(message: MessageEntity) {
            if (!sectionGate.allows(StartDestination.INBOX)) return
            if (!mutedSenderGate.allows(message.sender)) return
            Channels.ensureCreated(context)
            val intent =
                PendingIntent.getActivity(
                    context,
                    0,
                    ConversationDeepLink.intent(context, message.threadId, message.id),
                    NotificationIntents.flags(),
                )
            val notification =
                NotificationCompat
                    .Builder(context, Channels.SUMMARY)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle(context.getString(R.string.action_queue_title))
                    .setContentText(context.getString(R.string.action_queue_notification))
                    .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER)
                    .setContentIntent(intent)
                    .setAutoCancel(true)
                    .build()
            try {
                NotificationManagerCompat.from(context).notify(ActionReminderWorker.workName(message), 0, notification)
            } catch (_: SecurityException) {
                // Notification permission denied; message still returns to the pending list.
            }
        }
    }
