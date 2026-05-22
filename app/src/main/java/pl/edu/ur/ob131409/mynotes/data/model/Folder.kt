package pl.edu.ur.ob131409.mynotes.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "folders")
data class Folder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val color: Long = 0xFF6750A4,
    val createdAt: Long = System.currentTimeMillis()
)
