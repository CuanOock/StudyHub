package com.example.studyhub.data.local.dao

import androidx.room.*
import com.example.studyhub.data.local.entity.StudySpotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySpotDao {
    @Query("SELECT * FROM study_spots")
    fun observeAll(): Flow<List<StudySpotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(spots: List<StudySpotEntity>)

    @Query("DELETE FROM study_spots")
    suspend fun clear()
}