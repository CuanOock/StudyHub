package com.example.studyhub.data.local.dao

import androidx.room.*
import com.example.studyhub.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY dueDate ASC")
    fun observeAllForUser(userId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE taskId = :id LIMIT 1")
    suspend fun getById(id: String): TaskEntity?

    @Query("SELECT * FROM tasks WHERE subjectId = :subjectId AND userId = :userId ORDER BY dueDate ASC")
    fun observeBySubject(userId: String, subjectId: String): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(tasks: List<TaskEntity>)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE taskId = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM tasks WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsynced(userId: String): List<TaskEntity>

    @Query("DELETE FROM tasks WHERE userId = :userId")
    suspend fun clearForUser(userId: String)

    @Query("DELETE FROM tasks")
    suspend fun clearAll()
}