package com.example.data

import com.example.domain.CapQuestion
import com.example.domain.ExamResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class CapRepository(
    private val assetLoader: QuestionAssetLoader,
    private val examDao: ExamDao
) {
    @Volatile
    private var cachedQuestions: List<CapQuestion>? = null

    suspend fun getQuestionBank(): List<CapQuestion> = withContext(Dispatchers.IO) {
        cachedQuestions ?: assetLoader.loadQuestions().also { cachedQuestions = it }
    }

    val historyFlow: Flow<List<ExamHistoryEntity>> = examDao.observeHistory()

    val failedQuestionIdsFlow: Flow<Set<String>> = examDao.observeFailedQuestions()
        .map { list -> list.map { it.questionId }.toSet() }

    val bookmarkedIdsFlow: Flow<Set<String>> = examDao.observeBookmarks()
        .map { list -> list.map { it.questionId }.toSet() }

    suspend fun recordExamResult(result: ExamResult) {
        val now = System.currentTimeMillis()
        examDao.insertHistory(
            ExamHistoryEntity(
                title = result.title,
                specialtyLabel = result.specialty?.shortLabel ?: "Práctica",
                correctionModeName = result.correctionMode.name,
                isOfficialExam = result.isOfficialExam,
                totalQuestions = result.items.size,
                scoredQuestions = result.scoredCount,
                correctCount = result.correctCount,
                wrongCount = result.wrongCount,
                blankCount = result.blankCount,
                score = result.score,
                maxScore = result.maxScore,
                passed = result.passed,
                elapsedSeconds = result.elapsedSeconds,
                timestampMillis = now
            )
        )
        result.items.forEach { item ->
            val selected = result.answers[item.question.id] ?: return@forEach
            if (selected == item.question.correctIndex) {
                examDao.removeFailedQuestion(item.question.id)
            } else {
                recordFailure(item.question.id, now)
            }
        }
    }

    suspend fun recordImmediateAnswer(questionId: String, isCorrect: Boolean) {
        if (isCorrect) {
            examDao.removeFailedQuestion(questionId)
        } else {
            recordFailure(questionId, System.currentTimeMillis())
        }
    }

    private suspend fun recordFailure(questionId: String, now: Long) {
        val existing = examDao.getFailedQuestion(questionId)
        examDao.upsertFailedQuestion(
            FailedQuestionEntity(
                questionId = questionId,
                failCount = (existing?.failCount ?: 0) + 1,
                lastFailedMillis = now
            )
        )
    }

    suspend fun toggleBookmark(questionId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            examDao.deleteBookmark(questionId)
        } else {
            examDao.insertBookmark(
                BookmarkedQuestionEntity(
                    questionId = questionId,
                    savedMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteHistoryItem(id: Long) {
        examDao.deleteHistoryById(id)
    }

    suspend fun clearHistory() {
        examDao.clearHistory()
    }
}
