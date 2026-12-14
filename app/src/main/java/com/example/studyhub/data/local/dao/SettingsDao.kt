package com.example.studyhub.data.local.dao

import androidx.room.*
import com.example.studyhub.data.local.entity.SettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingsDao {

    @Query("SELECT * FROM settings WHERE userId = :userId LIMIT 1")
    fun observe(userId: String): Flow<SettingsEntity?>

    @Query("SELECT * FROM settings WHERE userId = :userId LIMIT 1")
    suspend fun get(userId: String): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: SettingsEntity)

    @Query("DELETE FROM settings WHERE userId = :userId")
    suspend fun delete(userId: String)
}