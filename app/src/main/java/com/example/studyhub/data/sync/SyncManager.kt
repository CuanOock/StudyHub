package com.example.studyhub.data.sync

import android.util.Log
import com.example.studyhub.data.local.dao.CalendarEventDao
import com.example.studyhub.data.local.dao.NoteDao
import com.example.studyhub.data.local.dao.StudySessionDao
import com.example.studyhub.data.local.dao.SubjectDao
import com.example.studyhub.data.local.dao.TaskDao
import com.example.studyhub.data.mapper.toDto
import com.example.studyhub.data.remote.api.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SyncManager(
    private val taskDao: TaskDao,
    private val noteDao: NoteDao,
    private val subjectDao: SubjectDao,
    private val eventDao: CalendarEventDao,
    private val sessionDao: StudySessionDao,
    private val api: ApiService
) {
    private val TAG = "SyncManager"

    /**
     * Pushes every unsynced row for the specific user from Room to the API.
     */
    suspend fun syncAll(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Starting full sync for user $userId...")

            syncTasks(userId)
            syncNotes(userId)
            syncSubjects(userId)
            syncEvents(userId)
            syncStudySessions(userId)

            Log.d(TAG, "Full sync complete for user $userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Sync failed for user $userId", e)
            Result.failure(e)
        }
    }

    private suspend fun syncTasks(userId: String) {
        val unsynced = taskDao.getUnsynced(userId)
        if (unsynced.isEmpty()) return
        Log.d(TAG, "Pushing ${unsynced.size} unsynced tasks")
        unsynced.forEach { task ->
            try {
                api.createTask(task.toDto())
                taskDao.upsert(task.copy(isSynced = true))
            } catch (e: Exception) {
                Log.w(TAG, "Task sync failed: ${task.taskId} — ${e.message}")
            }
        }
    }

    private suspend fun syncNotes(userId: String) {
        val unsynced = noteDao.getUnsynced(userId)
        if (unsynced.isEmpty()) return
        Log.d(TAG, "Pushing ${unsynced.size} unsynced notes")
        unsynced.forEach { note ->
            try {
                api.createNote(note.toDto())
                noteDao.upsert(note.copy(isSynced = true))
            } catch (e: Exception) {
                Log.w(TAG, "Note sync failed: ${note.noteId} — ${e.message}")
            }
        }
    }

    private suspend fun syncSubjects(userId: String) {
        val unsynced = subjectDao.getUnsynced(userId)
        if (unsynced.isEmpty()) return
        Log.d(TAG, "Pushing ${unsynced.size} unsynced subjects")
        unsynced.forEach { subject ->
            try {
                api.createSubject(subject.toDto())
                subjectDao.upsert(subject.copy(isSynced = true))
            } catch (e: Exception) {
                Log.w(TAG, "Subject sync failed: ${subject.subjectId} — ${e.message}")
            }
        }
    }

    private suspend fun syncEvents(userId: String) {
        val unsynced = eventDao.getUnsynced(userId)
        if (unsynced.isEmpty()) return
        Log.d(TAG, "Pushing ${unsynced.size} unsynced events")
        unsynced.forEach { event ->
            try {
                api.createEvent(event.toDto())
                eventDao.upsert(event.copy(isSynced = true))
            } catch (e: Exception) {
                Log.w(TAG, "Event sync failed: ${event.eventId} — ${e.message}")
            }
        }
    }

    private suspend fun syncStudySessions(userId: String) {
        val unsynced = sessionDao.getUnsynced(userId)
        if (unsynced.isEmpty()) return
        Log.d(TAG, "Pushing ${unsynced.size} unsynced study sessions")
        unsynced.forEach { session ->
            try {
                api.createStudySession(session.toDto())
                sessionDao.upsert(session.copy(isSynced = true))
            } catch (e: Exception) {
                Log.w(TAG, "Study session sync failed: ${session.sessionId} — ${e.message}")
            }
        }
    }
}