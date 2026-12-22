package com.gujaratexam.quiz.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gujaratexam.quiz.data.prefs.UserPreferences
import com.gujaratexam.quiz.data.repository.QuizRepository
import com.gujaratexam.quiz.domain.logic.QuizScorer
import com.gujaratexam.quiz.domain.model.DailySetSummary
import com.gujaratexam.quiz.domain.model.Question
import com.gujaratexam.quiz.domain.model.QuizResultSummary
import com.gujaratexam.quiz.domain.model.RevisionOverview
import com.gujaratexam.quiz.domain.model.SessionType
import com.gujaratexam.quiz.domain.model.StreakInfo
import com.gujaratexam.quiz.domain.model.Subject
import com.gujaratexam.quiz.domain.model.ThemeMode
import com.gujaratexam.quiz.domain.model.UserSettings
import com.gujaratexam.quiz.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class QuizSessionState(
    val isLoading: Boolean = false,
    val title: String = "",
    val sessionType: SessionType = SessionType.DAILY_SET,
    val sessionDate: String = LocalDate.now().toString(),
    val setNumber: Int? = null,
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val answersCorrect: Map<Int, Boolean> = emptyMap(),
    val lastResult: QuizResultSummary? = null
) {
    val currentQuestion: Question? get() = questions.getOrNull(currentIndex)
    val isAnswered: Boolean get() = selectedOption != null
    val isLastQuestion: Boolean get() = currentIndex >= questions.lastIndex
}

class AppViewModel(
    private val appContext: Context,
    private val repository: QuizRepository,
    private val preferences: UserPreferences
) : ViewModel() {

    private val today: LocalDate get() = LocalDate.now()

    val settings: StateFlow<UserSettings> = preferences.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings()
    )

    val dailySets: StateFlow<List<DailySetSummary>> = repository.observeDailySets(today).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val streak: StateFlow<StreakInfo> = repository.observeStreak(today).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StreakInfo(0, 0, false)
    )

    val revisionOverview: StateFlow<RevisionOverview> = repository.observeRevisionOverview(today).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RevisionOverview(0, 0, 0, 0, 0, 0, emptyList())
    )

    private val _quizState = MutableStateFlow(QuizSessionState())
    val quizState: StateFlow<QuizSessionState> = _quizState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureTodaySeeded(today)
            refreshRemoteFeed()
        }
    }

    fun refreshRemoteFeed() {
        viewModelScope.launch {
            val updated = repository.syncLatestFromRemote()
            if (!updated.isNullOrBlank()) {
                preferences.setLastUpdatedIst(updated)
            }
        }
    }

    fun startDailySet(date: String, setNumber: Int, title: String, onReady: () -> Unit) {
        launchQuiz(
            title = title,
            type = SessionType.DAILY_SET,
            sessionDate = date,
            setNumber = setNumber,
            loader = { repository.getDailySetQuestions(date, setNumber) },
            onReady = onReady
        )
    }

    fun startQuickQuiz(count: Int, title: String, onReady: () -> Unit) {
        val type = when (count) {
            10 -> SessionType.QUICK_10
            25 -> SessionType.QUICK_25
            else -> SessionType.QUICK_50
        }
        launchQuiz(
            title = title,
            type = type,
            sessionDate = today.toString(),
            setNumber = null,
            loader = { repository.getQuickQuizQuestions(count) },
            onReady = onReady
        )
    }

    fun startDueReview(title: String, onReady: () -> Unit) {
        launchQuiz(
            title = title,
            type = SessionType.DUE_REVIEW,
            sessionDate = today.toString(),
            setNumber = null,
            loader = { repository.getDueReviewQuestions(today) },
            onReady = onReady
        )
    }

    fun startWrongReview(title: String, onReady: () -> Unit) {
        launchQuiz(
            title = title,
            type = SessionType.WRONG_REVIEW,
            sessionDate = today.toString(),
            setNumber = null,
            loader = { repository.getWrongQuestions() },
            onReady = onReady
        )
    }

    fun startBookmarksReview(title: String, onReady: () -> Unit) {
        launchQuiz(
            title = title,
            type = SessionType.BOOKMARKS,
            sessionDate = today.toString(),
            setNumber = null,
            loader = { repository.getBookmarkedQuestions() },
            onReady = onReady
        )
    }

    fun startByDate(date: String, title: String, onReady: () -> Unit) {
        launchQuiz(
            title = title,
            type = SessionType.BY_DATE,
            sessionDate = date,
            setNumber = null,
            loader = { repository.getQuestionsByDate(date) },
            onReady = onReady
        )
    }

    fun startBySubject(subject: Subject, title: String, onReady: () -> Unit) {
        launchQuiz(
            title = title,
            type = SessionType.BY_SUBJECT,
            sessionDate = today.toString(),
            setNumber = null,
            loader = { repository.getQuestionsBySubject(subject) },
            onReady = onReady
        )
    }

    private fun launchQuiz(
        title: String,
        type: SessionType,
        sessionDate: String,
        setNumber: Int?,
        loader: suspend () -> List<Question>,
        onReady: () -> Unit
    ) {
        _quizState.value = QuizSessionState(
            isLoading = true,
            title = title,
            sessionType = type,
            sessionDate = sessionDate,
            setNumber = setNumber
        )
        viewModelScope.launch {
            val loaded = loader()
            _quizState.value = QuizSessionState(
                isLoading = false,
                title = title,
                sessionType = type,
                sessionDate = sessionDate,
                setNumber = setNumber,
                questions = loaded,
                currentIndex = 0
            )
            onReady()
        }
    }

    fun selectOption(optionIndex: Int) {
        val state = _quizState.value
        val question = state.currentQuestion ?: return
        if (state.isAnswered) return

        val isCorrect = optionIndex == question.correctIndex
        _quizState.update {
            it.copy(
                selectedOption = optionIndex,
                answersCorrect = it.answersCorrect + (it.currentIndex to isCorrect)
            )
        }

        viewModelScope.launch {
            repository.recordAnswer(
                questionId = question.id,
                selectedIndex = optionIndex,
                isCorrect = isCorrect,
                sessionType = state.sessionType,
                today = today
            )
        }
    }

    fun toggleCurrentBookmark() {
        val state = _quizState.value
        val question = state.currentQuestion ?: return
        val index = state.currentIndex

        viewModelScope.launch {
            val bookmarked = repository.toggleBookmark(question.id)
            _quizState.update { s ->
                val updated = s.questions.toMutableList()
                if (index in updated.indices && updated[index].id == question.id) {
                    updated[index] = updated[index].copy(isBookmarked = bookmarked)
                }
                s.copy(questions = updated)
            }
        }
    }

    fun nextOrFinish(onFinish: () -> Unit) {
        val state = _quizState.value
        if (state.questions.isEmpty()) return

        if (!state.isLastQuestion) {
            _quizState.update {
                it.copy(
                    currentIndex = it.currentIndex + 1,
                    selectedOption = null
                )
            }
            return
        }

        val score = QuizScorer.score(state.questions.size, state.answersCorrect)
        viewModelScope.launch {
            if (state.sessionType == SessionType.DAILY_SET && state.setNumber != null) {
                repository.markDailySetCompleted(
                    date = state.sessionDate,
                    setNumber = state.setNumber,
                    score = score.correct
                )
            }
            val updatedStreak = repository.getStreakSnapshot(today)
            _quizState.update {
                it.copy(
                    lastResult = QuizResultSummary(
                        sessionType = state.sessionType,
                        setNumber = state.setNumber,
                        score = score,
                        updatedStreak = updatedStreak
                    )
                )
            }
            onFinish()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun setLargeText(enabled: Boolean) {
        viewModelScope.launch { preferences.setLargeText(enabled) }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setReminderEnabled(enabled)
            val current = preferences.getSettingsSnapshot()
            if (enabled) {
                ReminderScheduler.schedule(appContext, current.reminderHour, current.reminderMinute)
            } else {
                ReminderScheduler.cancel(appContext)
            }
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferences.setReminderTime(hour, minute)
            val current = preferences.getSettingsSnapshot()
            if (current.reminderEnabled) {
                ReminderScheduler.schedule(appContext, hour, minute)
            }
        }
    }

    companion object {
        fun factory(
            appContext: Context,
            repository: QuizRepository,
            preferences: UserPreferences
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AppViewModel(appContext, repository, preferences) as T
            }
        }
    }
}
