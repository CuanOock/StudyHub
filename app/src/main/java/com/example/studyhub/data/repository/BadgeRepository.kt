package com.example.studyhub.data.repository

import com.example.studyhub.data.local.dao.BadgeDao
import com.example.studyhub.data.local.entity.BadgeEntity
import com.example.studyhub.data.mapper.toEntity
import com.example.studyhub.data.remote.api.ApiService
import kotlinx.coroutines.flow.Flow

class BadgeRepository(
    private val badgeDao: BadgeDao,
    private val api: ApiService
) {
    fun observeBadges(userId: String): Flow<List<BadgeEntity>> = badgeDao.observeForUser(userId)

    suspend fun refreshBadges(userId: String): Result<Unit> = try {
        val remote = api.getBadges()
        badgeDao.upsertAll(remote.map { it.toEntity() })
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}