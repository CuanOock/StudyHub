package com.example.studyhub.data.repository

import com.example.studyhub.data.local.dao.CalendarEventDao
import com.example.studyhub.data.local.entity.CalendarEventEntity
import com.example.studyhub.data.mapper.toDto
import com.example.studyhub.data.mapper.toEntity
import com.example.studyhub.data.remote.api.ApiService
import kotlinx.coroutines.flow.Flow

class CalendarEventRepository(
    private val dao: CalendarEventDao,
    private val api: ApiService
) {
    fun observeEvents(userId: String): Flow<List<CalendarEventEntity>> =
        dao.observeAllForUser(userId)

    suspend fun refreshEvents(userId: String): Result<Unit> = try {
        val remote = api.getTimeline()
        dao.upsertAll(remote.map { it.toEntity() }
            .filter { it.userId == userId })
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createEvent(event: CalendarEventEntity): Result<CalendarEventEntity> = try {
        dao.upsert(event.copy(isSynced = false))
        try {
            val remote = api.createEvent(event.toDto())
            val saved = remote.toEntity().copy(isSynced = true)
            dao.upsert(saved)
            Result.success(saved)
        } catch (e: Exception) {
            // Saved locally, sync later
            Result.success(event)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}