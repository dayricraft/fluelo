package com.aibuddy.data.learn

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.learnProgressDataStore: DataStore<Preferences> by preferencesDataStore(name = "learn_progress")

/**
 * Persists completed Unit activity IDs locally so Learn units unlock progressively across restarts.
 */
class LearnProgressRepository private constructor(private val context: Context) {

    private object Keys {
        val COMPLETED_ACTIVITIES = stringSetPreferencesKey("completed_activity_ids")
        val ACTIVITY_TIMESTAMPS = stringSetPreferencesKey("activity_timestamps_ms")
    }

    val completedActivityIds: Flow<Set<String>> = context.learnProgressDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs -> prefs[Keys.COMPLETED_ACTIVITIES] ?: emptySet() }

    val activityTimestampsMs: Flow<List<Long>> = context.learnProgressDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            (prefs[Keys.ACTIVITY_TIMESTAMPS] ?: emptySet()).mapNotNull { it.toLongOrNull() }
        }

    suspend fun markActivityCompleted(activityId: String, timestampMs: Long = System.currentTimeMillis()) {
        if (activityId.isBlank()) return
        context.learnProgressDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_ACTIVITIES] ?: emptySet()
            prefs[Keys.COMPLETED_ACTIVITIES] = current + activityId
            val times = prefs[Keys.ACTIVITY_TIMESTAMPS] ?: emptySet()
            prefs[Keys.ACTIVITY_TIMESTAMPS] = times + timestampMs.toString()
        }
    }

    suspend fun clearActivityTimestamps() {
        context.learnProgressDataStore.edit { prefs ->
            prefs.remove(Keys.ACTIVITY_TIMESTAMPS)
        }
    }

    suspend fun resetProgress() {
        context.learnProgressDataStore.edit { prefs ->
            prefs.remove(Keys.COMPLETED_ACTIVITIES)
            prefs.remove(Keys.ACTIVITY_TIMESTAMPS)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: LearnProgressRepository? = null

        fun getInstance(context: Context): LearnProgressRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LearnProgressRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
