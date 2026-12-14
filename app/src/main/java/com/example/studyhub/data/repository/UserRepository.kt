package com.example.studyhub.data.repository

import android.util.Log
import com.example.studyhub.data.local.dao.UserDao
import com.example.studyhub.data.local.entity.UserEntity
import com.example.studyhub.data.mapper.toDto
import com.example.studyhub.data.mapper.toEntity
import com.example.studyhub.data.remote.api.ApiService
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.time.Instant

class UserRepository(
    private val userDao: UserDao,
    private val api: ApiService
) {

    private val TAG = "UserRepository"

    fun observeUser(userId: String): Flow<UserEntity?> = userDao.observeUser(userId)

    suspend fun getUser(userId: String): UserEntity? = userDao.getUser(userId)

    suspend fun refreshUser(userId: String): Result<Unit> = try {
        val remote = api.getUser(userId)
        val local = userDao.getUser(userId)

        val merged = remote.toEntity().copy(
            studentId = remote.studentId?.takeIf { it.isNotBlank() }
                ?: local?.studentId ?: ""
        )
        userDao.upsert(merged)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Save a locally-authenticated user from Firebase to Room.
     * IMPORTANT: preserves an existing studentId if the record already exists.
     */
    suspend fun saveLocalUser(
        userId: String,
        email: String,
        fullName: String,
        profileImageUrl: String?,
        ssoProvider: String,
        ssoProviderId: String
    ) {
        val existing = userDao.getUser(userId)
        val now = Instant.now().toString()

        // Preserve the existing studentId — never wipe it
        val preservedStudentId = existing?.studentId ?: ""

        val user = UserEntity(
            userId = userId,
            fullName = fullName,
            studentId = preservedStudentId,
            email = email,
            profileImageUrl = profileImageUrl,
            ssoProvider = ssoProvider,
            ssoProviderId = ssoProviderId,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
            lastUpdated = System.currentTimeMillis()
        )
        userDao.upsert(user)

        Log.d(TAG, "saveLocalUser: user=$userId, studentId='$preservedStudentId'")
    }

    /**
     * Update the local user's student ID.
     * Logs an error if the user record doesn't exist yet.
     */
    suspend fun updateStudentId(userId: String, studentId: String) {
        val user = userDao.getUser(userId)

        if (user == null) {
            Log.e(TAG, "updateStudentId: user $userId NOT FOUND in Room — cannot save studentId '$studentId'")
            return
        }

        Log.d(TAG, "updateStudentId: updating '$studentId' for user $userId")
        userDao.upsert(
            user.copy(
                studentId = studentId,
                updatedAt = Instant.now().toString(),
                lastUpdated = System.currentTimeMillis()
            )
        )

        val verify = userDao.getUser(userId)
        Log.d(TAG, "updateStudentId: verify → studentId now = '${verify?.studentId}'")
    }

    suspend fun trySyncUser(userId: String): Result<Unit> {
        return try {
            val local = userDao.getUser(userId)
                ?: return Result.failure(Exception("No local user to sync"))

            try {
                val remote = api.getUser(userId)

                // If the server has an empty studentId but we have one locally, push it up
                if (remote.studentId.isNullOrBlank() && !local.studentId.isNullOrBlank()) {
                    Log.d(TAG, "trySyncUser: server studentId is empty, pushing local '${local.studentId}' to API")
                    val updated = api.createUser(local.toDto())
                    userDao.upsert(updated.toEntity())
                } else {
                    val merged = remote.toEntity().copy(
                        studentId = remote.studentId?.takeIf { it.isNotBlank() }
                            ?: local.studentId
                    )
                    userDao.upsert(merged)
                }
            } catch (e: HttpException) {
                if (e.code() == 404) {
                    val created = api.createUser(local.toDto())
                    userDao.upsert(created.toEntity())
                } else throw e
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "trySyncUser failed", e)
            Result.success(Unit)
        }
    }

    suspend fun isProfileComplete(userId: String): Boolean {
        val user = userDao.getUser(userId) ?: return false
        return user.studentId.isNotBlank()
    }
}