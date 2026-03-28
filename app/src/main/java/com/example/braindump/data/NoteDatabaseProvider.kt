package com.example.braindump.data

import android.app.Application
import androidx.room.Room

object NoteDatabaseProvider {

    @Volatile
    private var INSTANCE: NoteDatabase? = null

    fun getDatabase(context: Application): NoteDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context,
                NoteDatabase::class.java,
                "my_notes_db"
            ).build()
            INSTANCE = instance
            instance
        }
    }
}