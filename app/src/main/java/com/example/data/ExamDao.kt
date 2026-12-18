package com.example.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "exam_history")
data class ExamHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val specialtyLabel: String,
    val correctionModeName: String,
    @ColumnInfo(name = "isOfficial103") val isOfficialExam: Boolean,
    val totalQuestions: Int,
    val scoredQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val blankCount: Int,
    val score: Double,
    val maxScore: Double,
    val passed: Boolean,
    val elapsedSeconds: Long,
    val timestampMillis: Long
)

@Entity(tableName = "failed_questions")
data class FailedQuestionEntity(
    @PrimaryKey val questionId: String,
    val failCount: Int,
    val lastFailedMillis: Long
)

@Entity(tableName = "bookmarked_questions")
data class BookmarkedQuestionEntity(
    @PrimaryKey val questionId: String,
    val savedMillis: Long
)

@Dao
interface ExamDao {
    @Query("SELECT * FROM exam_history ORDER BY timestampMillis DESC")
    fun observeHistory(): Flow<List<ExamHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: ExamHistoryEntity)

    @Query("DELETE FROM exam_history WHERE id = :id")
    suspend fun deleteHistoryById(id: Long)

    @Query("DELETE FROM exam_history")
    suspend fun clearHistory()

    @Query("SELECT * FROM failed_questions ORDER BY lastFailedMillis DESC")
    fun observeFailedQuestions(): Flow<List<FailedQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFailedQuestion(entity: FailedQuestionEntity)

    @Query("SELECT * FROM failed_questions WHERE questionId = :questionId LIMIT 1")
    suspend fun getFailedQuestion(questionId: String): FailedQuestionEntity?

    @Query("DELETE FROM failed_questions WHERE questionId = :questionId")
    suspend fun removeFailedQuestion(questionId: String)

    @Query("SELECT * FROM bookmarked_questions ORDER BY savedMillis DESC")
    fun observeBookmarks(): Flow<List<BookmarkedQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(entity: BookmarkedQuestionEntity)

    @Query("DELETE FROM bookmarked_questions WHERE questionId = :questionId")
    suspend fun deleteBookmark(questionId: String)
}
