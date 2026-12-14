package com.example.studyhub.data.repository

import android.util.Log
import com.example.studyhub.data.local.dao.SettingsDao
import com.example.studyhub.data.local.entity.SettingsEntity
import com.example.studyhub.data.mapper.toDto
import com.example.studyhub.data.mapper.toEntity
import com.example.studyhub.data.remote.api.ApiService
import kotlinx.coroutines.flow.Flow

class SettingsRepository(
    private val dao: SettingsDao,
    private val api: ApiService
) {
    private val TAG = "SettingsRepository"

    fun observe(userId: String): Flow<SettingsEntity?> = dao.observe(userId)

    /**
     * Fetch settings from API + merge into Room.
     * If no settings exist on the server yet, keep the local defaults.
     */
    suspend fun refresh(userId: String): Result<Unit> = try {
        val remote = api.getSettings(userId)
        // Preserve local device-only prefs (biometric, app lock)
        val local = dao.get(userId)
        val merged = remote.toEntity().copy(
            biometricEnabled = local?.biometricEnabled ?: false,
            requireAppLock = local?.requireAppLock ?: false
        )
        dao.upsert(merged)
        Result.success(Unit)
    } catch (e: Exception) {
        Log.d(TAG, "refresh failed (offline?) — using local: ${e.message}")
        Result.failure(e)
    }

    /**
     * Save settings locally + push to API.
     * Silently keeps local if offline.
     */
    suspend fun save(settings: SettingsEntity): Result<Unit> = try {
        dao.upsert(settings.copy(isSynced = false, lastUpdated = System.currentTimeMillis()))
        try {
            api.updateSettings(settings.userId, settings.toDto())
            dao.upsert(settings.copy(isSynced = true))
        } catch (e: Exception) {
            Log.d(TAG, "save: API sync failed, saved locally only")
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /** Ensure a settings row exists for this user. Creates defaults if missing. */
    suspend fun ensureExists(userId: String) {
        if (dao.get(userId) == null) {
            dao.upsert(SettingsEntity(userId = userId))
        }
    }
}