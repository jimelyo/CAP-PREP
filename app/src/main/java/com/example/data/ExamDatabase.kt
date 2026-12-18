package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ExamHistoryEntity::class,
        FailedQuestionEntity::class,
        BookmarkedQuestionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ExamDatabase : RoomDatabase() {
    abstract fun examDao(): ExamDao

    companion object {
        @Volatile
        private var instance: ExamDatabase? = null

        fun getInstance(context: Context): ExamDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ExamDatabase::class.java,
                    "test_cap_local.db"
                ).build().also { instance = it }
            }
        }
    }
}
