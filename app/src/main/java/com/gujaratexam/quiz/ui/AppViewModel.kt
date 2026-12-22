package com.gujaratexam.quiz.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gujaratexam.quiz.data.prefs.UserPreferences
import com.gujaratexam.quiz.data.repository.QuizRepository
import com.gujaratexam.quiz.domain.logic.QuizScorer
import com.gujaratexam.quiz.domain.model.DailySetSummary
import com.gujaratexam.quiz.domain.model.MathTopic
import com.gujaratexam.quiz.domain.model.Question
import com.gujaratexam.quiz.domain.model.QuizResultSummary
import com.gujaratexam.quiz.domain.model.RevisionOverview
import com.gujaratexam.quiz.domain.model.SavedQuizProgress
import com.gujaratexam.quiz.domain.model.SessionType
import com.gujaratexam.quiz.domain.model.StreakInfo
import com.gujaratexam.quiz.domain.model.Subject
import com.gujaratexam.quiz.domain.model.SyncStatus
import com.gujaratexam.quiz.domain.model.ThemeMode
import com.gujaratexam.quiz.domain.model.UserSettings
import com.gujaratexam.quiz.notifications.ReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class SyncUiState(
    val status: SyncStatus = SyncStatus.IDLE,
    val syncedCount: Int = 0
)

data class QuizSessionState(
    val isLoading: Boolean = false,
    val title: String = "",
    val sessionType: SessionType = SessionType.DAILY_SET,
    val sessionDate: String = LocalDate.now().toString(),
    val setNumber: Int? = null,
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptions: Map<Int, Int> = emptyMap(),
    val answersCorrect: Map<Int, Boolean> = emptyMap(),
    val elapsedSeconds: Int = 0,
    val mockMode: Boolean = false,
    val lastResult: QuizResultSummary? = null
) {
    val currentQuestion: Question? get() = questions.getOrNull(currentIndex)
    val selectedOption: Int? get() = selectedOptions[currentIndex]
    val isAnswered: Boolean get() = selectedOption != null
    val isLastQuestion: Boolean get() = currentIndex >= questions.lastIndex
    val isFirstQuestion: Boolean get() = currentIndex <= 0
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
    private val appContext: Context,
    private val repository: QuizRepository,
    private val preferences: UserPreferences
) : ViewModel() {

    private val activeDate = MutableStateFlow(LocalDate.now())
    private val today: LocalDate get() = LocalDate.now()

    val settings: StateFlow<UserSettings> = preferences.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings()
    )

    val savedProgress: StateFlow<SavedQuizProgress?> = preferences.savedProgress.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    val dailySets: StateFlow<List<DailySetSummary>> = activeDate.flatMapLatest { d ->
        repository.observeDailySets(d)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val streak: StateFlow<StreakInfo> = activeDate.flatMapLatest { d ->
        repository.observeStreak(d)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StreakInfo(0, 0, false)
    )

    val revisionOverview: StateFlow<RevisionOverview> = activeDate.flatMapLatest { d ->
        repository.observeRevisionOverview(d)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RevisionOverview(0, 0, 0, 0, 0, 0, emptyList())
    )

    private val _syncState = MutableStateFlow(SyncUiState())
    val syncState: StateFlow<SyncUiState> = _syncState.asStateFlow()

    private val _quizState = MutableStateFlow(QuizSessionState())
    val quizState: StateFlow<QuizSessionState> = _quizState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureTodaySeeded(today)
            refreshRemoteFeed()
        }
    }

    /**
     * Call when the app returns to foreground so night-owl students past midnight
     * automatically see the new day's sets and streak without force-closing.
     */
    fun checkDateRollover() {
        val now = LocalDate.now()
        if (now != activeDate.value) {
            activeDate.value = now
            viewModelScope.launch {
                repository.ensureTodaySeeded(now)
            }
        }
    }

    fun refreshRemoteFeed() {
        checkDateRollover()
        if (_syncState.value.status == SyncStatus.LOADING) return

        _syncState.value = SyncUiState(status = SyncStatus.LOADING)
        viewModelScope.launch {
            val (updated, count) = repository.syncLatestFromRemote(activeDate.value)
            if (count >= 0) {
                if (!updated.isNullOrBlank()) {
                    preferences.setLastUpdatedIst(updated)
                }
                _syncState.value = SyncUiState(status = SyncStatus.SUCCESS, syncedCount = count)
            } else {
                _syncState.value = SyncUiState(status = SyncStatus.ERROR)
            }
        }
    }

    fun dismissSyncMessage() {
        _syncState.value = SyncUiState(status = SyncStatus.IDLE)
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
            sessionDate = activeDate.value.toString(),
            setNumber = null,
            loader = { repository.getQuickQuizQuestions(count) },
            onReady = onReady
        )
    }

    fun startMathTopic(topic: MathTopic, title: String, onReady: () -> Unit) {
        launchQuiz(
            title = title,
            type = SessionType.MATH_TOPIC,
            sessionDate = activeDate.value.toString(),
            setNumber = null,
            loader = { repository.getMathTopicQuestions(topic, activeDate.value, count = 15) },
            onReady = onReady
        )
    }

    fun startDueReview(title: String, onReady: () -> Unit) {
        launchQuiz(
            title = title,
            type = SessionType.DUE_REVIEW,
            sessionDate = activeDate.value.toString(),
            setNumber = null,
            loader = { repository.getDueReviewQuestions(activeDate.value) },
            onReady = onReady
        )
    }

    fun startWrongReview(title: String, onReady: () -> Unit) {
        launchQuiz(
            title = title,
            type = SessionType.WRONG_REVIEW,
            sessionDate = activeDate.value.toString(),
            setNumber = null,
            loader = { repository.getWrongQuestions() },
            onReady = onReady
        )
    }

    fun startBookmarksReview(title: String, onReady: () -> Unit) {
        launchQuiz(
            title = title,
            type = SessionType.BOOKMARKS,
            sessionDate = activeDate.value.toString(),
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
            sessionDate = activeDate.value.toString(),
            setNumber = null,
            loader = { repository.getQuestionsBySubject(subject) },
            onReady = onReady
        )
    }

    fun resumeSavedQuiz(saved: SavedQuizProgress, onReady: () -> Unit) {
        stopTimer()
        _quizState.value = QuizSessionState(isLoading = true, title = saved.title)
        viewModelScope.launch {
            val loaded = repository.getQuestionsByOrderedIds(saved.questionIds)
            if (loaded.isEmpty()) {
                preferences.clearQuizProgress()
                _quizState.value = QuizSessionState(isLoading = false)
                return@launch
            }
            _quizState.value = QuizSessionState(
                isLoading = false,
                title = saved.title,
                sessionType = saved.sessionType,
                sessionDate = saved.sessionDate,
                setNumber = saved.setNumber,
                questions = loaded,
                currentIndex = saved.currentIndex.coerceIn(0, loaded.lastIndex),
                selectedOptions = saved.selectedOptions,
                answersCorrect = saved.answersCorrect,
                elapsedSeconds = saved.elapsedSeconds,
                mockMode = saved.mockMode
            )
            startTimerIfEnabled()
            onReady()
        }
    }

    fun discardSavedQuiz() {
        viewModelScope.launch { preferences.clearQuizProgress() }
    }

    private fun launchQuiz(
        title: String,
        type: SessionType,
        sessionDate: String,
        setNumber: Int?,
        loader: suspend () -> List<Question>,
        onReady: () -> Unit
    ) {
        stopTimer()
        val mockEnabled = settings.value.mockMode
        _quizState.value = QuizSessionState(
            isLoading = true,
            title = title,
            sessionType = type,
            sessionDate = sessionDate,
            setNumber = setNumber,
            mockMode = mockEnabled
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
                currentIndex = 0,
                mockMode = mockEnabled
            )
            if (loaded.isNotEmpty()) {
                startTimerIfEnabled()
            }
            onReady()
        }
    }

    private fun startTimerIfEnabled() {
        stopTimer()
        if (!settings.value.timerEnabled && !settings.value.mockMode) return
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                _quizState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun selectOption(optionIndex: Int) {
        val state = _quizState.value
        val question = state.currentQuestion ?: return
        // In mock mode, allow changing answer before finishing; in practice mode lock after 1 tap
        if (!state.mockMode && state.isAnswered) return

        val isCorrect = optionIndex == question.correctIndex
        _quizState.update {
            it.copy(
                selectedOptions = it.selectedOptions + (it.currentIndex to optionIndex),
                answersCorrect = it.answersCorrect + (it.currentIndex to isCorrect)
            )
        }
        persistCurrentProgress()

        if (!state.mockMode) {
            viewModelScope.launch {
                repository.recordAnswer(
                    questionId = question.id,
                    selectedIndex = optionIndex,
                    isCorrect = isCorrect,
                    sessionType = state.sessionType,
                    today = activeDate.value
                )
            }
        }
    }

    fun previousQuestion() {
        val state = _quizState.value
        if (state.isFirstQuestion) return
        _quizState.update { it.copy(currentIndex = it.currentIndex - 1) }
        persistCurrentProgress()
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

    fun saveAndExitQuiz() {
        stopTimer()
        persistCurrentProgress()
    }

    private fun persistCurrentProgress() {
        val s = _quizState.value
        if (s.questions.isEmpty()) return
        val progress = SavedQuizProgress(
            title = s.title,
            sessionType = s.sessionType,
            sessionDate = s.sessionDate,
            setNumber = s.setNumber,
            questionIds = s.questions.map { it.id },
            currentIndex = s.currentIndex,
            selectedOptions = s.selectedOptions,
            answersCorrect = s.answersCorrect,
            elapsedSeconds = s.elapsedSeconds,
            mockMode = s.mockMode
        )
        viewModelScope.launch { preferences.saveQuizProgress(progress) }
    }

    fun nextOrFinish(onFinish: () -> Unit) {
        val state = _quizState.value
        if (state.questions.isEmpty()) return

        if (!state.isLastQuestion) {
            _quizState.update { it.copy(currentIndex = it.currentIndex + 1) }
            persistCurrentProgress()
            return
        }

        stopTimer()
        val negMark = settings.value.negativeMarking
        val score = QuizScorer.score(state.questions.size, state.answersCorrect, negMark)

        viewModelScope.launch {
            // In mock mode, record all answers in Room when submitting the test
            if (state.mockMode) {
                state.selectedOptions.forEach { (idx, sel) ->
                    val q = state.questions.getOrNull(idx) ?: return@forEach
                    repository.recordAnswer(
                        questionId = q.id,
                        selectedIndex = sel,
                        isCorrect = sel == q.correctIndex,
                        sessionType = state.sessionType,
                        today = activeDate.value
                    )
                }
            }

            if (state.sessionType == SessionType.DAILY_SET && state.setNumber != null) {
                repository.markDailySetCompleted(
                    date = state.sessionDate,
                    setNumber = state.setNumber,
                    score = score.correct
                )
            }
            preferences.clearQuizProgress()
            val updatedStreak = repository.getStreakSnapshot(activeDate.value)
            _quizState.update {
                it.copy(
                    lastResult = QuizResultSummary(
                        sessionType = state.sessionType,
                        title = state.title,
                        setNumber = state.setNumber,
                        score = score,
                        updatedStreak = updatedStreak,
                        elapsedSeconds = state.elapsedSeconds,
                        wasMockMode = state.mockMode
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

    fun setMockMode(enabled: Boolean) {
        viewModelScope.launch { preferences.setMockMode(enabled) }
    }

    fun setNegativeMarking(value: Double) {
        viewModelScope.launch { preferences.setNegativeMarking(value) }
    }

    fun setTimerEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setTimerEnabled(enabled) }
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

    override fun onCleared() {
        stopTimer()
        super.onCleared()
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
