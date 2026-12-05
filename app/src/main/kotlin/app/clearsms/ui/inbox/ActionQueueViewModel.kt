package app.clearsms.ui.inbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkManager
import app.clearsms.data.db.MessageDao
import app.clearsms.data.db.MessageEntity
import app.clearsms.work.ActionReminderWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ActionQueue(
    val pending: List<MessageEntity> = emptyList(),
    val deferred: List<MessageEntity> = emptyList(),
    val completed: List<MessageEntity> = emptyList(),
)

internal fun buildActionQueue(
    messages: List<MessageEntity>,
    states: Map<String, Long>,
    now: Long,
): ActionQueue {
    val completed = messages.filter { states[actionKey(it)] == ACTION_DONE }
    val deferred = messages.filter { (states[actionKey(it)] ?: 0L) > now }
    val pending = messages.filter { (states[actionKey(it)] ?: 0L) in 0L..now }
    return ActionQueue(pending, deferred, completed)
}

@HiltViewModel
class ActionQueueViewModel
    @Inject
    constructor(
        messageDao: MessageDao,
        private val store: ActionQueueStore,
        private val workManager: WorkManager,
    ) : ViewModel() {
        private val clock =
            flow {
                while (true) {
                    emit(System.currentTimeMillis())
                    delay(30_000)
                }
            }

        val queue =
            combine(messageDao.observeActionRequired(), store.states, clock, ::buildActionQueue)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActionQueue())

        fun complete(message: MessageEntity) {
            viewModelScope.launch {
                store.set(message, ACTION_DONE)
                workManager.cancelUniqueWork(ActionReminderWorker.workName(message))
            }
        }

        fun reopen(message: MessageEntity) {
            viewModelScope.launch {
                store.set(message, null)
                workManager.cancelUniqueWork(ActionReminderWorker.workName(message))
            }
        }

        fun remindLater(
            message: MessageEntity,
            hours: Long,
        ) {
            viewModelScope.launch {
                val until = System.currentTimeMillis() + hours * 3_600_000
                store.set(message, until)
                ActionReminderWorker.enqueue(workManager, message, until)
            }
        }
    }
