package pl.edu.ur.ob131409.mynotes.data.repository

import androidx.room.Transaction
import pl.edu.ur.ob131409.mynotes.data.dao.FolderDao
import pl.edu.ur.ob131409.mynotes.data.dao.NoteDao
import pl.edu.ur.ob131409.mynotes.data.model.Folder
import pl.edu.ur.ob131409.mynotes.data.model.Note
import kotlinx.coroutines.flow.Flow

class NotesRepository(
    private val noteDao: pl.edu.ur.ob131409.mynotes.data.dao.NoteDao,
    private val folderDao: pl.edu.ur.ob131409.mynotes.data.dao.FolderDao
) {
    fun getAllNotes(): Flow<List<pl.edu.ur.ob131409.mynotes.data.model.Note>> = noteDao.getAllNotes()

    fun getNoteById(noteId: Long): Flow<pl.edu.ur.ob131409.mynotes.data.model.Note?> = noteDao.getNoteById(noteId)

    fun getNotesByFolder(folderId: Long): Flow<List<pl.edu.ur.ob131409.mynotes.data.model.Note>> =
        noteDao.getNotesByFolder(folderId)

    fun searchNotes(query: String): Flow<List<pl.edu.ur.ob131409.mynotes.data.model.Note>> =
        noteDao.searchNotes(query)

    suspend fun insertNote(note: pl.edu.ur.ob131409.mynotes.data.model.Note): Long = noteDao.insert(note)

    suspend fun updateNote(note: pl.edu.ur.ob131409.mynotes.data.model.Note) = noteDao.update(note)

    suspend fun deleteNote(note: pl.edu.ur.ob131409.mynotes.data.model.Note) = noteDao.delete(note)

    fun getAllFolders(): Flow<List<pl.edu.ur.ob131409.mynotes.data.model.Folder>> = folderDao.getAllFolders()

    fun getFolderById(folderId: Long): Flow<pl.edu.ur.ob131409.mynotes.data.model.Folder?> =
        folderDao.getFolderById(folderId)

    suspend fun insertFolder(folder: pl.edu.ur.ob131409.mynotes.data.model.Folder): Long = folderDao.insert(folder)

    suspend fun updateFolder(folder: pl.edu.ur.ob131409.mynotes.data.model.Folder) = folderDao.update(folder)

    suspend fun deleteFolder(folder: pl.edu.ur.ob131409.mynotes.data.model.Folder) {
        folderDao.delete(folder)
    }
}
