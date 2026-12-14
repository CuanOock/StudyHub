package com.example.studyhub.data.repository

import com.example.studyhub.data.local.dao.NoteDao
import com.example.studyhub.data.local.entity.NoteEntity
import com.example.studyhub.data.mapper.toDto
import com.example.studyhub.data.mapper.toEntity
import com.example.studyhub.data.remote.api.ApiService
import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val noteDao: NoteDao,
    private val api: ApiService
) {
    fun observeNotes(userId: String): Flow<List<NoteEntity>> =
        noteDao.observeAllForUser(userId)

    suspend fun refreshNotes(userId: String): Result<Unit> = try {
        val remote = api.getNotes()
        noteDao.upsertAll(remote.map { it.toEntity() }
            .filter { it.userId == userId })
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createNote(note: NoteEntity): Result<NoteEntity> = try {
        noteDao.upsert(note.copy(isSynced = false))
        try {
            val remote = api.createNote(note.toDto())
            val saved = remote.toEntity().copy(isSynced = true)
            noteDao.upsert(saved)
            Result.success(saved)
        } catch (e: Exception) {
            Result.success(note)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateNote(note: NoteEntity): Result<Unit> = try {
        noteDao.upsert(note.copy(isSynced = false))
        try {
            api.updateNote(note.noteId, note.toDto())
            noteDao.upsert(note.copy(isSynced = true))
        } catch (e: Exception) { /* retry later */ }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteNote(note: NoteEntity): Result<Unit> = try {
        try { api.deleteNote(note.noteId) } catch (e: Exception) { /* ignore */ }
        noteDao.delete(note)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}