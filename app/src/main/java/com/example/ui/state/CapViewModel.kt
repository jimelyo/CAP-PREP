package com.example.ui.state

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CapRepository
import com.example.data.ExamDatabase
import com.example.data.ExamHistoryEntity
import com.example.data.QuestionAssetLoader
import com.example.domain.CapExamBuilder
import com.example.domain.CapObjectiveInfo
import com.example.domain.CapQuestion
import com.example.domain.CapScoreCalculator
import com.example.domain.CapSpecialty
import com.example.domain.CorrectionMode
import com.example.domain.ExamResult
import com.example.domain.ExamSession
import com.example.domain.ExamType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AppDestination {
    data object Home : AppDestination
    data object Topics : AppDestination
    data object History : AppDestination
    data object Exam : AppDestination
    data object Result : AppDestination
    data object Review : AppDestination
}

enum class ReviewFilter(val label: String) {
    ALL("Todas"),
    WRONG("Falladas"),
    CORRECT("Acertadas"),
    BLANK("En blanco")
}

data class MainUiState(
    val isLoading: Boolean = true,
    val destination: AppDestination = AppDestination.Home,
    val lastTabDestination: AppDestination = AppDestination.Home,
    val questionBank: List<CapQuestion> = emptyList(),
    val objectives: List<CapObjectiveInfo> = emptyList(),
    val selectedSpecialty: CapSpecialty = CapSpecialty.MERCANCIAS,
    val selectedExamType: ExamType = ExamType.INITIAL_100,
    val selectedCorrectionMode: CorrectionMode = CorrectionMode.IMMEDIATE,
    val history: List<ExamHistoryEntity> = emptyList(),
    val failedQuestionIds: Set<String> = emptySet(),
    val bookmarkedIds: Set<String> = emptySet(),
    val activeExam: ExamSession? = null,
    val lastResult: ExamResult? = null,
    val reviewFilter: ReviewFilter = ReviewFilter.ALL,
    val showQuestionGrid: Boolean = false,
    val showExitDialog: Boolean = false,
    val showFinishDialog: Boolean = false,
    val pendingObjective: CapObjectiveInfo? = null,
    val isDarkThemeOverride: Boolean? = null
) {
    val mandatoryCount: Int get() = questionBank.count { it.isMandatory }
}

class CapViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CapRepository = CapRepository(
        assetLoader = QuestionAssetLoader(application.applicationContext),
        examDao = ExamDatabase.getInstance(application.applicationContext).examDao()
    )

    private val prefs = application.applicationContext.getSharedPreferences(
        "cap_prep_prefs",
        Context.MODE_PRIVATE
    )

    private val _uiState = MutableStateFlow(
        MainUiState(
            isDarkThemeOverride = if (prefs.contains(KEY_DARK_THEME)) {
                prefs.getBoolean(KEY_DARK_THEME, false)
            } else {
                null
            }
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun toggleTheme(currentlyDark: Boolean) {
        val nextDark = !currentlyDark
        prefs.edit().putBoolean(KEY_DARK_THEME, nextDark).apply()
        _uiState.update { it.copy(isDarkThemeOverride = nextDark) }
    }

    companion object {
        private const val KEY_DARK_THEME = "dark_theme_enabled"
    }

    init {
        viewModelScope.launch {
            val bank = repository.getQuestionBank()
            val objectives = CapExamBuilder.objectiveSummaries(bank)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    questionBank = bank,
                    objectives = objectives
                )
            }
        }

        viewModelScope.launch {
            combine(
                repository.historyFlow,
                repository.failedQuestionIdsFlow,
                repository.bookmarkedIdsFlow
            ) { history, failed, bookmarked ->
                Triple(history, failed, bookmarked)
            }.collect { (history, failed, bookmarked) ->
                _uiState.update {
                    it.copy(
                        history = history,
                        failedQuestionIds = failed,
                        bookmarkedIds = bookmarked
                    )
                }
            }
        }
    }

    fun selectTab(destination: AppDestination) {
        if (destination == AppDestination.Home ||
            destination == AppDestination.Topics ||
            destination == AppDestination.History
        ) {
            _uiState.update {
                it.copy(destination = destination, lastTabDestination = destination)
            }
        }
    }

    fun selectSpecialty(specialty: CapSpecialty) {
        _uiState.update { it.copy(selectedSpecialty = specialty) }
    }

    fun selectExamType(examType: ExamType) {
        _uiState.update { it.copy(selectedExamType = examType) }
    }

    fun selectCorrectionMode(mode: CorrectionMode) {
        _uiState.update { it.copy(selectedCorrectionMode = mode) }
    }

    fun startConfiguredExam() {
        when (_uiState.value.selectedExamType) {
            ExamType.INITIAL_100 -> startOfficial100Exam()
            ExamType.EXPANSION_25 -> startExpansion25()
        }
    }

    fun startOfficial100Exam() {
        val state = _uiState.value
        if (state.questionBank.isEmpty()) return
        val session = CapExamBuilder.buildOfficial100(
            bank = state.questionBank,
            specialty = state.selectedSpecialty,
            correctionMode = state.selectedCorrectionMode,
            shuffle = true,
            sessionId = UUID.randomUUID().toString()
        )
        launchSession(session)
    }

    fun startQuickDrill(count: Int = 20) {
        val state = _uiState.value
        if (state.questionBank.isEmpty()) return
        val session = CapExamBuilder.buildQuickDrill(
            bank = state.questionBank,
            specialty = state.selectedSpecialty,
            correctionMode = state.selectedCorrectionMode,
            count = count,
            sessionId = UUID.randomUUID().toString()
        )
        launchSession(session)
    }

    fun startExpansion25() {
        val state = _uiState.value
        if (state.questionBank.isEmpty()) return
        val session = CapExamBuilder.buildExpansion25(
            bank = state.questionBank,
            specialty = state.selectedSpecialty,
            correctionMode = state.selectedCorrectionMode,
            sessionId = UUID.randomUUID().toString()
        )
        launchSession(session)
    }

    fun openObjectivePicker(objective: CapObjectiveInfo) {
        _uiState.update { it.copy(pendingObjective = objective) }
    }

    fun dismissObjectivePicker() {
        _uiState.update { it.copy(pendingObjective = null) }
    }

    fun startObjectiveExam(objective: CapObjectiveInfo, limit: Int? = null) {
        val state = _uiState.value
        if (state.questionBank.isEmpty()) return
        _uiState.update { it.copy(pendingObjective = null) }
        val session = CapExamBuilder.buildByObjective(
            bank = state.questionBank,
            objectiveCode = objective.code,
            objectiveTitle = objective.title,
            correctionMode = state.selectedCorrectionMode,
            limit = limit,
            sessionId = UUID.randomUUID().toString()
        )
        launchSession(session)
    }

    fun startFailedQuestionsDrill() {
        val state = _uiState.value
        val failed = state.questionBank.filter { it.id in state.failedQuestionIds }
        if (failed.isEmpty()) return
        val session = CapExamBuilder.buildCustomSubset(
            title = "Repaso de fallos (${failed.size})",
            questions = failed,
            correctionMode = CorrectionMode.IMMEDIATE,
            sessionId = UUID.randomUUID().toString()
        )
        launchSession(session)
    }

    fun startBookmarkedDrill() {
        val state = _uiState.value
        val saved = state.questionBank.filter { it.id in state.bookmarkedIds }
        if (saved.isEmpty()) return
        val session = CapExamBuilder.buildCustomSubset(
            title = "Preguntas guardadas (${saved.size})",
            questions = saved,
            correctionMode = state.selectedCorrectionMode,
            sessionId = UUID.randomUUID().toString()
        )
        launchSession(session)
    }

    fun retryWrongFromLastResult() {
        val result = _uiState.value.lastResult ?: return
        val wrongIds = result.wrongQuestionIds.toSet()
        val questions = _uiState.value.questionBank.filter { it.id in wrongIds }
        if (questions.isEmpty()) return
        val session = CapExamBuilder.buildCustomSubset(
            title = "Repaso de errores (${questions.size})",
            questions = questions,
            correctionMode = CorrectionMode.IMMEDIATE,
            sessionId = UUID.randomUUID().toString()
        )
        launchSession(session)
    }

    private fun launchSession(session: ExamSession) {
        stopTimer()
        _uiState.update {
            it.copy(
                activeExam = session,
                destination = AppDestination.Exam,
                showQuestionGrid = false,
                showExitDialog = false,
                showFinishDialog = false
            )
        }
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                var timeExpired = false
                _uiState.update { state ->
                    val exam = state.activeExam ?: return@update state
                    val nextElapsed = exam.elapsedSeconds + 1L
                    val limit = exam.timeLimitSeconds
                    if (limit != null && nextElapsed >= limit) {
                        timeExpired = true
                    }
                    state.copy(activeExam = exam.copy(elapsedSeconds = nextElapsed))
                }
                if (timeExpired) {
                    finishExam()
                    break
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun selectAnswer(optionIndex: Int) {
        val currentState = _uiState.value
        val exam = currentState.activeExam ?: return
        val item = exam.currentItem
        val alreadyAnswered = exam.answers.containsKey(item.question.id)

        // In IMMEDIATE mode, lock the first choice so the user gets honest instant feedback.
        if (exam.correctionMode == CorrectionMode.IMMEDIATE && alreadyAnswered) return

        val updatedAnswers = exam.answers.toMutableMap().apply {
            put(item.question.id, optionIndex)
        }
        _uiState.update {
            it.copy(activeExam = exam.copy(answers = updatedAnswers))
        }

        if (exam.correctionMode == CorrectionMode.IMMEDIATE) {
            val isCorrect = optionIndex == item.question.correctIndex
            viewModelScope.launch {
                repository.recordImmediateAnswer(item.question.id, isCorrect)
            }
        }
    }

    fun clearCurrentAnswer() {
        val exam = _uiState.value.activeExam ?: return
        if (exam.correctionMode == CorrectionMode.IMMEDIATE) return
        val updatedAnswers = exam.answers.toMutableMap().apply {
            remove(exam.currentItem.question.id)
        }
        _uiState.update { it.copy(activeExam = exam.copy(answers = updatedAnswers)) }
    }

    fun nextQuestion() {
        val exam = _uiState.value.activeExam ?: return
        if (exam.currentIndex < exam.items.lastIndex) {
            _uiState.update {
                it.copy(activeExam = exam.copy(currentIndex = exam.currentIndex + 1))
            }
        }
    }

    fun previousQuestion() {
        val exam = _uiState.value.activeExam ?: return
        if (exam.currentIndex > 0) {
            _uiState.update {
                it.copy(activeExam = exam.copy(currentIndex = exam.currentIndex - 1))
            }
        }
    }

    fun jumpToQuestion(index: Int) {
        val exam = _uiState.value.activeExam ?: return
        val safeIndex = index.coerceIn(0, exam.items.lastIndex)
        _uiState.update {
            it.copy(
                activeExam = exam.copy(currentIndex = safeIndex),
                showQuestionGrid = false
            )
        }
    }

    fun toggleBookmarkCurrent() {
        val item = _uiState.value.activeExam?.currentItem ?: return
        toggleBookmark(item.question.id)
    }

    fun toggleBookmark(questionId: String) {
        val isSaved = questionId in _uiState.value.bookmarkedIds
        viewModelScope.launch {
            repository.toggleBookmark(questionId, isSaved)
        }
    }

    fun setQuestionGridVisible(visible: Boolean) {
        _uiState.update { it.copy(showQuestionGrid = visible) }
    }

    fun setExitDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showExitDialog = visible) }
    }

    fun setFinishDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showFinishDialog = visible) }
    }

    fun confirmExitExam() {
        stopTimer()
        _uiState.update {
            it.copy(
                activeExam = null,
                showExitDialog = false,
                showQuestionGrid = false,
                showFinishDialog = false,
                destination = it.lastTabDestination
            )
        }
    }

    fun finishExam() {
        val exam = _uiState.value.activeExam ?: return
        stopTimer()
        val result = CapScoreCalculator.evaluate(exam)
        _uiState.update {
            it.copy(
                activeExam = null,
                lastResult = result,
                reviewFilter = ReviewFilter.ALL,
                showFinishDialog = false,
                showQuestionGrid = false,
                destination = AppDestination.Result
            )
        }
        viewModelScope.launch {
            repository.recordExamResult(result)
        }
    }

    fun openReview(filter: ReviewFilter = ReviewFilter.ALL) {
        _uiState.update {
            it.copy(
                reviewFilter = filter,
                destination = AppDestination.Review
            )
        }
    }

    fun setReviewFilter(filter: ReviewFilter) {
        _uiState.update { it.copy(reviewFilter = filter) }
    }

    fun returnToResult() {
        _uiState.update { it.copy(destination = AppDestination.Result) }
    }

    fun returnHomeFromResult() {
        _uiState.update { it.copy(destination = it.lastTabDestination) }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }
}
