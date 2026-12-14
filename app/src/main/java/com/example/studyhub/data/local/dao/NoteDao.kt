package com.example.studyhub.data.local.dao

import androidx.room.*
import com.example.studyhub.data.local.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes WHERE userId = :userId ORDER BY updatedAt DESC")
    fun observeAllForUser(userId: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE noteId = :id LIMIT 1")
    suspend fun getById(id: String): NoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(notes: List<NoteEntity>)

    @Delete
    suspend fun delete(note: NoteEntity)

    @Query("SELECT * FROM notes WHERE userId = :userId AND isSynced = 0")
    suspend fun getUnsynced(userId: String): List<NoteEntity>

    @Query("DELETE FROM notes WHERE userId = :userId")
    suspend fun clearForUser(userId: String)

    @Query("DELETE FROM notes")
    suspend fun clearAll()
}