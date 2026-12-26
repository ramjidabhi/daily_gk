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
import com.gujaratexam.quiz.domain.model.AppLanguage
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
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val HAS_SELECTED_LANGUAGE = booleanPreferencesKey("has_selected_language")
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val MORNING_REMINDER_ENABLED = booleanPreferencesKey("morning_reminder_enabled")
        val MORNING_HOUR = intPreferencesKey("morning_hour")
        val MORNING_MINUTE = intPreferencesKey("morning_minute")
        val AFTERNOON_REMINDER_ENABLED = booleanPreferencesKey("afternoon_reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val NIGHT_REMINDER_ENABLED = booleanPreferencesKey("night_reminder_enabled")
        val NIGHT_HOUR = intPreferencesKey("night_hour")
        val NIGHT_MINUTE = intPreferencesKey("night_minute")
        val LAST_UPDATED_IST = stringPreferencesKey("last_updated_ist")
        val MOCK_MODE = booleanPreferencesKey("mock_mode")
        val NEGATIVE_MARKING = doublePreferencesKey("negative_marking")
        val TIMER_ENABLED = booleanPreferencesKey("timer_enabled")
        val SAVED_PROGRESS_JSON = stringPreferencesKey("saved_progress_json")
        val SYNCED_DATES_CSV = stringPreferencesKey("synced_dates_csv")
        val COMPLETED_TOPICS_DATE = stringPreferencesKey("completed_topics_date")
        val COMPLETED_TOPICS_CSV = stringPreferencesKey("completed_topics_csv")
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val MOBILE_NUMBER = stringPreferencesKey("mobile_number")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.LIGHT.name
        val theme = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.LIGHT)
        val langName = prefs[Keys.APP_LANGUAGE] ?: AppLanguage.GUJARATI.name
        val lang = runCatching { AppLanguage.valueOf(langName) }.getOrDefault(AppLanguage.GUJARATI)
        UserSettings(
            themeMode = theme,
            appLanguage = lang,
            hasSelectedLanguage = prefs[Keys.HAS_SELECTED_LANGUAGE] ?: false,
            largeText = prefs[Keys.LARGE_TEXT] ?: false,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            morningReminderEnabled = prefs[Keys.MORNING_REMINDER_ENABLED] ?: true,
            morningHour = prefs[Keys.MORNING_HOUR] ?: 6,
            morningMinute = prefs[Keys.MORNING_MINUTE] ?: 0,
            afternoonReminderEnabled = prefs[Keys.AFTERNOON_REMINDER_ENABLED] ?: true,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 13,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 30,
            nightReminderEnabled = prefs[Keys.NIGHT_REMINDER_ENABLED] ?: true,
            nightHour = prefs[Keys.NIGHT_HOUR] ?: 21,
            nightMinute = prefs[Keys.NIGHT_MINUTE] ?: 15,
            lastUpdatedIst = prefs[Keys.LAST_UPDATED_IST],
            mockMode = prefs[Keys.MOCK_MODE] ?: false,
            negativeMarking = prefs[Keys.NEGATIVE_MARKING] ?: 0.25,
            timerEnabled = prefs[Keys.TIMER_ENABLED] ?: false,
            studentName = prefs[Keys.STUDENT_NAME].orEmpty(),
            mobileNumber = prefs[Keys.MOBILE_NUMBER].orEmpty()
        )
    }

    val savedProgress: Flow<SavedQuizProgress?> = context.dataStore.data.map { prefs ->
        decodeProgress(prefs[Keys.SAVED_PROGRESS_JSON])
    }

    suspend fun getSettingsSnapshot(): UserSettings = settings.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.dataStore.edit {
            it[Keys.APP_LANGUAGE] = language.name
            it[Keys.HAS_SELECTED_LANGUAGE] = true
        }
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

    suspend fun setSlotReminderEnabled(slot: Int, enabled: Boolean) {
        context.dataStore.edit {
            when (slot) {
                1 -> it[Keys.MORNING_REMINDER_ENABLED] = enabled
                2 -> it[Keys.AFTERNOON_REMINDER_ENABLED] = enabled
                3 -> it[Keys.NIGHT_REMINDER_ENABLED] = enabled
            }
        }
    }

    suspend fun setSlotReminderTime(slot: Int, hour: Int, minute: Int) {
        context.dataStore.edit {
            val h = hour.coerceIn(0, 23)
            val m = minute.coerceIn(0, 59)
            when (slot) {
                1 -> {
                    it[Keys.MORNING_HOUR] = h
                    it[Keys.MORNING_MINUTE] = m
                }
                2 -> {
                    it[Keys.REMINDER_HOUR] = h
                    it[Keys.REMINDER_MINUTE] = m
                }
                3 -> {
                    it[Keys.NIGHT_HOUR] = h
                    it[Keys.NIGHT_MINUTE] = m
                }
            }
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

    suspend fun saveProfile(name: String, mobile: String) {
        context.dataStore.edit {
            it[Keys.STUDENT_NAME] = name.trim().take(40)
            it[Keys.MOBILE_NUMBER] = mobile.filter { ch -> ch.isDigit() }.take(10)
        }
    }

    suspend fun saveQuizProgress(progress: SavedQuizProgress) {
        context.dataStore.edit { it[Keys.SAVED_PROGRESS_JSON] = encodeProgress(progress) }
    }

    suspend fun clearQuizProgress() {
        context.dataStore.edit { it.remove(Keys.SAVED_PROGRESS_JSON) }
    }

    suspend fun getSyncedDates(): Set<String> {
        val raw = context.dataStore.data.first()[Keys.SYNCED_DATES_CSV].orEmpty()
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    suspend fun addSyncedDates(dates: Set<String>) {
        if (dates.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SYNCED_DATES_CSV].orEmpty()
                .split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
            current.addAll(dates)
            prefs[Keys.SYNCED_DATES_CSV] = current.sortedDescending().joinToString(",")
        }
    }

    fun observeCompletedTopicsForDate(date: String): Flow<Map<String, String>> = context.dataStore.data.map { prefs ->
        if (prefs[Keys.COMPLETED_TOPICS_DATE] != date) {
            emptyMap()
        } else {
            prefs[Keys.COMPLETED_TOPICS_CSV].orEmpty()
                .split(",")
                .mapNotNull { entry ->
                    val clean = entry.trim()
                    if (clean.isEmpty()) return@mapNotNull null
                    val parts = clean.split(":", limit = 2)
                    parts[0] to (parts.getOrNull(1) ?: "")
                }
                .toMap()
        }
    }

    suspend fun markHomeTopicCompleted(date: String, topicId: String, correct: Int, total: Int) {
        context.dataStore.edit { prefs ->
            val current = mutableMapOf<String, String>()
            if (prefs[Keys.COMPLETED_TOPICS_DATE] == date) {
                prefs[Keys.COMPLETED_TOPICS_CSV].orEmpty()
                    .split(",")
                    .forEach { entry ->
                        val clean = entry.trim()
                        if (clean.isNotEmpty()) {
                            val parts = clean.split(":", limit = 2)
                            current[parts[0]] = parts.getOrNull(1) ?: ""
                        }
                    }
            }
            current[topicId] = "$correct / $total"
            prefs[Keys.COMPLETED_TOPICS_DATE] = date
            prefs[Keys.COMPLETED_TOPICS_CSV] = current.entries.joinToString(",") { (k, v) ->
                if (v.isBlank()) k else "$k:$v"
            }
        }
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
