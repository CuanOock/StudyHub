package com.example.studyhub.data.repository

import com.example.studyhub.data.local.dao.SubjectDao
import com.example.studyhub.data.local.entity.SubjectEntity
import com.example.studyhub.data.mapper.toDto
import com.example.studyhub.data.mapper.toEntity
import com.example.studyhub.data.remote.api.ApiService
import kotlinx.coroutines.flow.Flow

class SubjectRepository(
    private val subjectDao: SubjectDao,
    private val api: ApiService
) {
    fun observeSubjects(userId: String): Flow<List<SubjectEntity>> =
        subjectDao.observeAllForUser(userId)

    suspend fun refreshSubjects(userId: String): Result<Unit> = try {
        val remote = api.getSubjects()
        subjectDao.upsertAll(remote.map { it.toEntity() }
            .filter { it.userId == userId })
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createSubject(subject: SubjectEntity): Result<SubjectEntity> = try {
        subjectDao.upsert(subject.copy(isSynced = false))
        try {
            val remote = api.createSubject(subject.toDto())
            val saved = remote.toEntity().copy(isSynced = true)
            subjectDao.upsert(saved)
            Result.success(saved)
        } catch (e: Exception) {
            Result.success(subject)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteSubject(subject: SubjectEntity): Result<Unit> = try {
        api.deleteSubject(subject.subjectId)
        subjectDao.delete(subject)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}