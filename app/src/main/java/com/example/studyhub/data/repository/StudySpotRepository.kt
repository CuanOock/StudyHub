package com.example.studyhub.data.repository

import com.example.studyhub.data.local.dao.StudySpotDao
import com.example.studyhub.data.local.entity.StudySpotEntity
import com.example.studyhub.data.mapper.toEntity
import com.example.studyhub.data.remote.api.ApiService
import kotlinx.coroutines.flow.Flow

class StudySpotRepository(
    private val dao: StudySpotDao,
    private val api: ApiService
) {
    fun observeSpots(): Flow<List<StudySpotEntity>> = dao.observeAll()

    suspend fun refreshSpots(): Result<Unit> = try {
        val remote = api.getStudySpots()
        dao.upsertAll(remote.map { it.toEntity() })
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun searchSpots(query: String): Result<List<StudySpotEntity>> = try {
        val remote = api.searchStudySpots(query)
        Result.success(remote.map { it.toEntity() })
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getNearby(lat: Double, lng: Double): Result<List<StudySpotEntity>> = try {
        val remote = api.getNearbyStudySpots(lat, lng)
        Result.success(remote.map { it.toEntity() })
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun insertSpotLocally(spot: StudySpotEntity) {
        dao.upsertAll(listOf(spot))
    }
}