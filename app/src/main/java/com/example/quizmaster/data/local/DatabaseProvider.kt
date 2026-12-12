package com.example.quizmaster.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: QuizDatabase? = null

    fun getDatabase(context: Context): QuizDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                QuizDatabase::class.java,
                "quizmaster_database"
            ).build()

            INSTANCE = instance
            instance
        }
    }
}