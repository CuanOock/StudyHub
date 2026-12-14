package com.example.studyhub.data.local.dao

import androidx.room.*
import com.example.studyhub.data.local.entity.BadgeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BadgeDao {
    @Query("SELECT * FROM badges WHERE userId = :userId")
    fun observeForUser(userId: String): Flow<List<BadgeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(badges: List<BadgeEntity>)

    @Query("DELETE FROM badges WHERE userId = :userId")
    suspend fun clearForUser(userId: String)
}