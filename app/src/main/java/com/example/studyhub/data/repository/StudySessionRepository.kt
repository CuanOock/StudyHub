package com.example.studyhub.data.repository

import com.example.studyhub.data.local.dao.StudySessionDao
import com.example.studyhub.data.local.entity.StudySessionEntity
import com.example.studyhub.data.mapper.toDto
import com.example.studyhub.data.mapper.toEntity
import com.example.studyhub.data.remote.api.ApiService
import kotlinx.coroutines.flow.Flow

class StudySessionRepository(
    private val dao: StudySessionDao,
    private val api: ApiService
) {
    fun observeSessions(userId: String): Flow<List<StudySessionEntity>> =
        dao.observeAllForUser(userId)

    suspend fun refreshSessions(userId: String): Result<Unit> = try {
        val remote = api.getStudySessions()
        dao.upsertAll(remote.map { it.toEntity() }
            .filter { it.userId == userId })
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createSession(session: StudySessionEntity): Result<StudySessionEntity> = try {
        dao.upsert(session.copy(isSynced = false))
        val response = api.createStudySession(session.toDto())
        val saved = response.toEntity().copy(isSynced = true)
        dao.upsert(saved)
        Result.success(saved)
    } catch (e: Exception) {
        Result.success(session)
    }
}