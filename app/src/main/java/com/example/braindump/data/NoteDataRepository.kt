package com.example.braindump.data

import com.example.braindump.domain.Note
import com.example.braindump.domain.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NoteDataRepository(private val dao: NoteDao): NoteRepository {

    fun NoteEntity.toDomain(): Note {
        return Note(
            id = id,
            title = title,
            content = content,
            isFavourite = isFavourite,
            isHidden = isHidden,
            isTrash = isTrash,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    fun Note.toEntity(): NoteEntity {
        return NoteEntity(
            id = id,
            title = title,
            content = content,
            isFavourite = isFavourite,
            isHidden = isHidden,
            isTrash = isTrash,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    override fun getNotes(): Flow<List<Note>> {
        return dao.getAllNotes().map { list ->
            list.map { it.toDomain() }
        }
    }


    override suspend fun addNote(note: Note) {
        dao.insert(
            note.toEntity()
        )
    }

    override suspend fun updateNote(note: Note) {
        dao.update(
            note.toEntity()
        )
    }

    override suspend fun deleteNote(note: Note) {
        dao.update(
            note.toEntity()
        )
    }

    override suspend fun getNoteById(noteId: Int): Note? {
        return dao.getNoteById(noteId)?.toDomain()
    }
}