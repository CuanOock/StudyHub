package com.example.studyhub.data.repository

import com.example.studyhub.data.local.dao.StatsDao
import com.example.studyhub.data.local.entity.StatsEntity
import com.example.studyhub.data.mapper.toEntity
import com.example.studyhub.data.remote.api.ApiService
import kotlinx.coroutines.flow.Flow

class StatsRepository(
    private val statsDao: StatsDao,
    private val api: ApiService
) {
    fun observeStats(userId: String): Flow<StatsEntity?> = statsDao.observeStats(userId)

    suspend fun refreshStats(userId: String): Result<Unit> = try {
        val remote = api.getStats()
        statsDao.upsert(remote.toEntity(userId))
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}