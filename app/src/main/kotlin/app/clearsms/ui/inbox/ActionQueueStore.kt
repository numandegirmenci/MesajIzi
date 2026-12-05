package app.clearsms.ui.inbox

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import app.clearsms.data.db.MessageEntity
import app.clearsms.di.UiSettingsDataStore
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

internal const val ACTION_DONE = -1L

internal fun actionKey(message: MessageEntity): String = "${message.id}:${message.timestamp}"

/** Device-local workflow state, separate from SMS content and classification. */
@Singleton
class ActionQueueStore
    @Inject
    constructor(
        @UiSettingsDataStore private val dataStore: DataStore<Preferences>,
    ) {
        val states =
            dataStore.data.map { prefs ->
                prefs[KEY]
                    .orEmpty()
                    .mapNotNull { entry ->
                        val value = entry.substringAfterLast(':').toLongOrNull() ?: return@mapNotNull null
                        entry.substringBeforeLast(':') to value
                    }.toMap()
            }

        suspend fun set(
            message: MessageEntity,
            value: Long?,
        ) {
            val prefix = "${actionKey(message)}:"
            dataStore.edit { prefs ->
                val updated = prefs[KEY].orEmpty().filterNot { it.startsWith(prefix) }.toMutableSet()
                if (value != null) updated.add(prefix + value)
                prefs[KEY] = updated
            }
        }

        private companion object {
            val KEY = stringSetPreferencesKey("action_queue_states")
        }
    }
