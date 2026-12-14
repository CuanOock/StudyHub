package com.example.studyhub.data.local.dao

import androidx.room.*
import com.example.studyhub.data.local.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {

    @Query("SELECT * FROM subjects WHERE userId = :userId ORDER BY subjectName ASC")
    fun observeAllForUser(userId: String): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE subjectId = :id LIMIT 1")
    suspend fun getById(id: String): SubjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(subject: SubjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(subjects: List<SubjectEntity>)

    @Delete
    suspend fun delete(subject: SubjectEntity)

    @Query("SELECT * FROM subjects WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsynced(userId: String): List<SubjectEntity>

    @Query("DELETE FROM subjects WHERE userId = :userId")
    suspend fun clearForUser(userId: String)

    @Query("DELETE FROM subjects")
    suspend fun clearAll()
}