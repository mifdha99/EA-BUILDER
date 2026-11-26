package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EaProjectDao {
    @Query("SELECT * FROM ea_projects ORDER BY updatedAt DESC")
    fun observeAllProjects(): Flow<List<EaProjectEntity>>

    @Query("SELECT * FROM ea_projects WHERE id = :id LIMIT 1")
    suspend fun getProjectById(id: Long): EaProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: EaProjectEntity): Long

    @Update
    suspend fun updateProject(project: EaProjectEntity)

    @Query("DELETE FROM ea_projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)

    @Query("SELECT * FROM ea_revisions WHERE projectId = :projectId ORDER BY versionNumber DESC")
    fun observeRevisions(projectId: Long): Flow<List<EaRevisionEntity>>

    @Query("SELECT COALESCE(MAX(versionNumber), 0) FROM ea_revisions WHERE projectId = :projectId")
    suspend fun getMaxVersion(projectId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevision(revision: EaRevisionEntity): Long
}
