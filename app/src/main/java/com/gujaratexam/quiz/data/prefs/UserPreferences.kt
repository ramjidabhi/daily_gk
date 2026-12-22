package com.gujaratexam.quiz.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gujaratexam.quiz.domain.model.SavedQuizProgress
import com.gujaratexam.quiz.domain.model.SessionType
import com.gujaratexam.quiz.domain.model.ThemeMode
import com.gujaratexam.quiz.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val LAST_UPDATED_IST = stringPreferencesKey("last_updated_ist")
        val MOCK_MODE = booleanPreferencesKey("mock_mode")
        val NEGATIVE_MARKING = doublePreferencesKey("negative_marking")
        val TIMER_ENABLED = booleanPreferencesKey("timer_enabled")
        val SAVED_PROGRESS_JSON = stringPreferencesKey("saved_progress_json")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val theme = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM)
        UserSettings(
            themeMode = theme,
            largeText = prefs[Keys.LARGE_TEXT] ?: false,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 7,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 30,
            lastUpdatedIst = prefs[Keys.LAST_UPDATED_IST],
            mockMode = prefs[Keys.MOCK_MODE] ?: false,
            negativeMarking = prefs[Keys.NEGATIVE_MARKING] ?: 0.0,
            timerEnabled = prefs[Keys.TIMER_ENABLED] ?: false
        )
    }

    val savedProgress: Flow<SavedQuizProgress?> = context.dataStore.data.map { prefs ->
        decodeProgress(prefs[Keys.SAVED_PROGRESS_JSON])
    }

    suspend fun getSettingsSnapshot(): UserSettings = settings.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLargeText(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LARGE_TEXT] = enabled }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDER_ENABLED] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setLastUpdatedIst(value: String) {
        context.dataStore.edit { it[Keys.LAST_UPDATED_IST] = value }
    }

    suspend fun setMockMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MOCK_MODE] = enabled }
    }

    suspend fun setNegativeMarking(value: Double) {
        context.dataStore.edit { it[Keys.NEGATIVE_MARKING] = value.coerceIn(0.0, 1.0) }
    }

    suspend fun setTimerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TIMER_ENABLED] = enabled }
    }

    suspend fun saveQuizProgress(progress: SavedQuizProgress) {
        context.dataStore.edit { it[Keys.SAVED_PROGRESS_JSON] = encodeProgress(progress) }
    }

    suspend fun clearQuizProgress() {
        context.dataStore.edit { it.remove(Keys.SAVED_PROGRESS_JSON) }
    }

    private fun encodeProgress(p: SavedQuizProgress): String {
        val obj = JSONObject()
        obj.put("title", p.title)
        obj.put("sessionType", p.sessionType.name)
        obj.put("sessionDate", p.sessionDate)
        if (p.setNumber != null) obj.put("setNumber", p.setNumber)
        obj.put("questionIds", JSONArray(p.questionIds))
        obj.put("currentIndex", p.currentIndex)
        obj.put("elapsedSeconds", p.elapsedSeconds)
        obj.put("mockMode", p.mockMode)

        val selObj = JSONObject()
        p.selectedOptions.forEach { (k, v) -> selObj.put(k.toString(), v) }
        obj.put("selectedOptions", selObj)

        val ansObj = JSONObject()
        p.answersCorrect.forEach { (k, v) -> ansObj.put(k.toString(), v) }
        obj.put("answersCorrect", ansObj)
        return obj.toString()
    }

    private fun decodeProgress(raw: String?): SavedQuizProgress? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
            val idsArr = obj.getJSONArray("questionIds")
            val ids = List(idsArr.length()) { idsArr.getString(it) }
            if (ids.isEmpty()) return null

            val selMap = mutableMapOf<Int, Int>()
            val selObj = obj.optJSONObject("selectedOptions")
            selObj?.keys()?.forEach { key ->
                selMap[key.toInt()] = selObj.getInt(key)
            }

            val ansMap = mutableMapOf<Int, Boolean>()
            val ansObj = obj.optJSONObject("answersCorrect")
            ansObj?.keys()?.forEach { key ->
                ansMap[key.toInt()] = ansObj.getBoolean(key)
            }

            SavedQuizProgress(
                title = obj.getString("title"),
                sessionType = runCatching { SessionType.valueOf(obj.getString("sessionType")) }
                    .getOrDefault(SessionType.DAILY_SET),
                sessionDate = obj.getString("sessionDate"),
                setNumber = if (obj.has("setNumber")) obj.getInt("setNumber") else null,
                questionIds = ids,
                currentIndex = obj.optInt("currentIndex", 0).coerceIn(0, ids.lastIndex),
                selectedOptions = selMap,
                answersCorrect = ansMap,
                elapsedSeconds = obj.optInt("elapsedSeconds", 0),
                mockMode = obj.optBoolean("mockMode", false)
            )
        }.getOrNull()
    }
}
