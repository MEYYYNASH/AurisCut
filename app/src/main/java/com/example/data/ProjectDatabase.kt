package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import android.content.Context
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val status: String = "Draft", // "Draft", "Exported", "Recovered"
    val aspectRatio: String = "9:16",
    val durationMs: Long = 15000L,
    val thumbnailUri: String? = null,
    val mediaUrisCsv: String = "",
    val timelineJson: String = "",
    val filterPreset: String = "None",
    val filterIntensity: Float = 0.8f,
    val isDeleted: Boolean = false,
    val lastModifiedMs: Long = System.currentTimeMillis()
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects WHERE isDeleted = 0 ORDER BY lastModifiedMs DESC")
    fun getActiveProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE isDeleted = 1 ORDER BY lastModifiedMs DESC")
    fun getTrashProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: Long): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Query("UPDATE projects SET isDeleted = 1, lastModifiedMs = :now WHERE id = :id")
    suspend fun moveToTrash(id: Long, now: Long = System.currentTimeMillis())

    @Query("UPDATE projects SET isDeleted = 0, lastModifiedMs = :now WHERE id = :id")
    suspend fun restoreFromTrash(id: Long, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun permanentDelete(id: Long)
}

@Database(entities = [ProjectEntity::class], version = 1, exportSchema = false)
abstract class AurisCutDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao

    companion object {
        @Volatile
        private var INSTANCE: AurisCutDatabase? = null

        fun getInstance(context: Context): AurisCutDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AurisCutDatabase::class.java,
                    "auriscut_projects.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class ProjectRepository(private val dao: ProjectDao) {
    val activeProjects: Flow<List<ProjectEntity>> = dao.getActiveProjects()
    val trashProjects: Flow<List<ProjectEntity>> = dao.getTrashProjects()

    suspend fun getById(id: Long): ProjectEntity? = dao.getProjectById(id)

    suspend fun saveProject(project: ProjectEntity): Long {
        return dao.insertProject(project.copy(lastModifiedMs = System.currentTimeMillis()))
    }

    suspend fun renameProject(id: Long, newTitle: String) {
        val existing = dao.getProjectById(id) ?: return
        dao.updateProject(
            existing.copy(
                title = newTitle.trim().ifEmpty { "Untitled Project" },
                lastModifiedMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun duplicateProject(id: Long): Long? {
        val existing = dao.getProjectById(id) ?: return null
        val copy = existing.copy(
            id = 0,
            title = "${existing.title} (Copy)",
            status = "Draft",
            lastModifiedMs = System.currentTimeMillis()
        )
        return dao.insertProject(copy)
    }

    suspend fun softDeleteProject(id: Long) = dao.moveToTrash(id)

    suspend fun restoreProject(id: Long) = dao.restoreFromTrash(id)

    suspend fun permanentDeleteProject(id: Long) = dao.permanentDelete(id)
}
