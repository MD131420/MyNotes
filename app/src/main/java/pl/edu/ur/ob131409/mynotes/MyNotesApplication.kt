package pl.edu.ur.ob131409.mynotes

import android.app.Application
import pl.edu.ur.ob131409.mynotes.data.database.NotesDatabase
import pl.edu.ur.ob131409.mynotes.data.repository.NotesRepository

class MyNotesApplication : Application() { // Zmieniłem android.app.Application() na Application(), bo masz import

    val database by lazy {
        NotesDatabase.getDatabase(this)
    }

    val repository by lazy {
        NotesRepository(
            database.noteDao(),
            database.folderDao()
        )
    }
}