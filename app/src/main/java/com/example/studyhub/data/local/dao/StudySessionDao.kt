package com.example.studyhub.data.local.dao

import androidx.room.*
import com.example.studyhub.data.local.entity.StudySessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {

    @Query("SELECT * FROM study_sessions WHERE userId = :userId ORDER BY startTime DESC")
    fun observeAllForUser(userId: String): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE sessionId = :id LIMIT 1")
    suspend fun getById(id: String): StudySessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(session: StudySessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(sessions: List<StudySessionEntity>)

    @Delete
    suspend fun delete(session: StudySessionEntity)

    @Query("SELECT * FROM study_sessions WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsynced(userId: String): List<StudySessionEntity>

    @Query("DELETE FROM study_sessions WHERE userId = :userId")
    suspend fun clearForUser(userId: String)

    @Query("DELETE FROM study_sessions")
    suspend fun clearAll()
}