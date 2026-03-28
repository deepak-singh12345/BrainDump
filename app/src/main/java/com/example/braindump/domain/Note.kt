package com.example.braindump.domain

data class Note(
    val id: Int = 0,
    val title: String,
    val content: String,
    val isFavourite: Boolean = false,
    val isHidden: Boolean = false,
    val isTrash: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)