package com.example.braindump.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(
    tableName = "allNotes",
    indices = [
        Index(value = ["isFavourite"]),
        Index(value = ["isHidden"]),
        Index(value = ["isTrash", "updatedAt"])
    ]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val isFavourite: Boolean = false,
    val isHidden: Boolean = false,
    val isTrash: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()

)