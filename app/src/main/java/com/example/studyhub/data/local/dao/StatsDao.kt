package com.example.studyhub.data.local.dao

import androidx.room.*
import com.example.studyhub.data.local.entity.StatsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StatsDao {
    @Query("SELECT * FROM stats WHERE userId = :userId LIMIT 1")
    fun observeStats(userId: String): Flow<StatsEntity?>

    @Query("SELECT * FROM stats WHERE userId = :userId LIMIT 1")
    suspend fun getStats(userId: String): StatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(stats: StatsEntity)

    @Query("DELETE FROM stats WHERE userId = :userId")
    suspend fun delete(userId: String)
}