package pl.edu.ur.ob131409.mynotes.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import pl.edu.ur.ob131409.mynotes.data.model.Folder

@Dao
interface FolderDao {
    @Query("SELECT * FROM folders ORDER BY name ASC")
    fun getAllFolders(): Flow<List<Folder>>

    @Query("SELECT * FROM folders WHERE id = :folderId")
    fun getFolderById(folderId: Long): Flow<Folder?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(folder: Folder): Long

    @Update
    suspend fun update(folder: Folder)

    @Delete
    suspend fun delete(folder: Folder)
}