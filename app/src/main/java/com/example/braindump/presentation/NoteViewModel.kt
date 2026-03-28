package com.example.braindump.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.data.NoteDataRepository
import com.example.braindump.data.NoteDatabaseProvider
import com.example.braindump.domain.Note
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val db = NoteDatabaseProvider.getDatabase(application)
    private val noteRepository = NoteDataRepository(db.noteDao())

    private val _selectedNote = MutableStateFlow<Note?>(null)
    val selectedNotes: StateFlow<Note?> = _selectedNote.asStateFlow()

    private val _selectedFilter = MutableStateFlow(NoteFilter.ALL)
    val selectedFilter: StateFlow<NoteFilter> = _selectedFilter.asStateFlow()

    val notes = combine(
        noteRepository.getNotes(),
        selectedFilter
    ) { allNotes, filter ->
        when (filter) {
            NoteFilter.ALL -> allNotes.filter { !it.isTrash && !it.isHidden }
            NoteFilter.FAVOURITES -> allNotes.filter { it.isFavourite && !it.isTrash }
            NoteFilter.HIDDEN -> allNotes.filter { it.isHidden && !it.isTrash }
            NoteFilter.TRASH -> allNotes.filter { it.isTrash }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun setFilter(filter: NoteFilter) {
        _selectedFilter.value = filter
    }

    fun addNote(note: Note) {
        viewModelScope.launch {
            noteRepository.addNote(note)
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            noteRepository.updateNote(note)
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            noteRepository.deleteNote(note)
        }
    }

    fun loadNoteById(id: Int) {
        viewModelScope.launch {
            val note = noteRepository.getNoteById(id)
            _selectedNote.value = note
        }
    }
}