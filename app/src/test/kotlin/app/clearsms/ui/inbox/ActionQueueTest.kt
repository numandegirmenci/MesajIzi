package app.clearsms.ui.inbox

import app.clearsms.data.db.MessageEntity
import app.clearsms.domain.model.Category
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ActionQueueTest {
    @Test
    fun `done and deferred state apply to individual messages in a single thread`() {
        val older = message(1)
        val newer = message(2)
        val third = message(3)
        val states = mapOf(actionKey(older) to ACTION_DONE, actionKey(newer) to 2_000L)
        val queue = buildActionQueue(listOf(third, newer, older), states, 1_000)
        assertThat(queue.pending).containsExactly(third)
        assertThat(queue.deferred).containsExactly(newer)
        assertThat(queue.completed).containsExactly(older)
        val afterReminder = buildActionQueue(listOf(third, newer, older), states, 2_000)
        assertThat(afterReminder.pending).containsExactly(third, newer).inOrder()
    }

    private fun message(id: Long): MessageEntity =
        MessageEntity(
            id = id,
            threadId = 1,
            sender = "TEST",
            normalizedSender = "TEST",
            body = "Synthetic test",
            timestamp = id,
            category = Category.IMPORTANT,
        )
}
