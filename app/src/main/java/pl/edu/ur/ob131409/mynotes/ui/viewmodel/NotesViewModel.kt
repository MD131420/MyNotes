package pl.edu.ur.ob131409.mynotes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import pl.edu.ur.ob131409.mynotes.data.model.Folder
import pl.edu.ur.ob131409.mynotes.data.model.Note
import pl.edu.ur.ob131409.mynotes.data.repository.NotesRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NotesViewModel(private val repository: NotesRepository) : ViewModel() {

    // Używamy prostych nazw typów (Note zamiast całej ścieżki)
    val notes: StateFlow<List<Note>> = repository.getAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val folders: StateFlow<List<Folder>> = repository.getAllFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<Note>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) flowOf(emptyList())
            else repository.searchNotes(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun getNoteById(noteId: Long): Flow<Note?> {
        return repository.getNoteById(noteId)
    }

    fun getNotesByFolder(folderId: Long): Flow<List<Note>> {
        return repository.getNotesByFolder(folderId)
    }

    data class SaveResult(
        val noteId: Long,
        val reminderTime: Long?
    )

    suspend fun saveNote(
        noteId: Long?,
        title: String,
        content: String,
        folderId: Long?,
        reminderTime: Long? = null
    ): Result<SaveResult> = try {
        val savedNoteId = if (noteId == null) {
            repository.insertNote(
                Note(
                    title = title,
                    content = content,
                    folderId = folderId,
                    reminderTime = reminderTime,
                    lastEditedAt = System.currentTimeMillis()
                )
            )
        } else {
            repository.getNoteById(noteId).firstOrNull()?.let { existingNote ->
                repository.updateNote(
                    existingNote.copy(
                        title = title,
                        content = content,
                        folderId = folderId,
                        reminderTime = reminderTime,
                        lastEditedAt = System.currentTimeMillis()
                    )
                )
            }
            noteId
        }
        Result.success(SaveResult(savedNoteId, reminderTime))
    } catch (e: Exception) {
        _error.value = "Failed to save note: ${e.message}"
        Result.failure(e)
    }

    // Uproszczony argument (Note)
    fun deleteNote(note: Note) {
        viewModelScope.launch {
            try {
                repository.deleteNote(note)
            } catch (e: Exception) {
                _error.value = "Failed to delete note: ${e.message}"
            }
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            try {
                repository.updateNote(note.copy(isPinned = !note.isPinned))
            } catch (e: Exception) {
                _error.value = "Failed to update note: ${e.message}"
            }
        }
    }

    fun toggleFavorite(note: Note) {
        viewModelScope.launch {
            try {
                repository.updateNote(note.copy(isFavorite = !note.isFavorite))
            } catch (e: Exception) {
                _error.value = "Failed to update note: ${e.message}"
            }
        }
    }

    fun createFolder(name: String, color: Long) {
        viewModelScope.launch {
            try {
                repository.insertFolder(
                    Folder(
                        name = name,
                        color = color,
                        createdAt = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                _error.value = "Failed to create folder: ${e.message}"
            }
        }
    }

    fun deleteFolder(folder: Folder) {
        viewModelScope.launch {
            try {
                repository.deleteFolder(folder)
            } catch (e: Exception) {
                _error.value = "Failed to delete folder: ${e.message}"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}