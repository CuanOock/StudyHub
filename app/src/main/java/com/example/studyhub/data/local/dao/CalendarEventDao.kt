package com.example.studyhub.data.local.dao

import androidx.room.*
import com.example.studyhub.data.local.entity.CalendarEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarEventDao {

    @Query("SELECT * FROM calendar_events WHERE userId = :userId ORDER BY date ASC")
    fun observeAllForUser(userId: String): Flow<List<CalendarEventEntity>>

    @Query("SELECT * FROM calendar_events WHERE eventId = :id LIMIT 1")
    suspend fun getById(id: String): CalendarEventEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(event: CalendarEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(events: List<CalendarEventEntity>)

    @Delete
    suspend fun delete(event: CalendarEventEntity)

    @Query("DELETE FROM calendar_events WHERE userId = :userId")
    suspend fun clearForUser(userId: String)

    @Query("DELETE FROM calendar_events")
    suspend fun clearAll()

    @Query("SELECT * FROM calendar_events WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsynced(userId: String): List<CalendarEventEntity>
}