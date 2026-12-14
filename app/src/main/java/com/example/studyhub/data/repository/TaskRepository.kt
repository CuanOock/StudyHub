package com.example.studyhub.data.repository

import com.example.studyhub.data.local.dao.TaskDao
import com.example.studyhub.data.local.entity.TaskEntity
import com.example.studyhub.data.mapper.toDto
import com.example.studyhub.data.mapper.toEntity
import com.example.studyhub.data.remote.api.ApiService
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao,
    private val api: ApiService
) {
    fun observeTasks(userId: String): Flow<List<TaskEntity>> =
        taskDao.observeAllForUser(userId)

    suspend fun refreshTasks(userId: String): Result<Unit> = try {
        val remote = api.getTasks()
        // Only cache tasks belonging to this user
        taskDao.upsertAll(remote.map { it.toEntity() }
            .filter { it.userId == userId })
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createTask(task: TaskEntity): Result<TaskEntity> = try {
        taskDao.upsert(task.copy(isSynced = false))
        try {
            val remote = api.createTask(task.toDto())
            val saved = remote.toEntity().copy(isSynced = true)
            taskDao.upsert(saved)
            Result.success(saved)
        } catch (e: Exception) {
            Result.success(task)
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateTask(task: TaskEntity): Result<Unit> = try {
        taskDao.upsert(task.copy(isSynced = false, lastUpdated = System.currentTimeMillis()))
        try {
            api.updateTask(task.taskId, task.toDto())
            taskDao.upsert(task.copy(isSynced = true))
        } catch (e: Exception) { }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteTask(taskId: String): Result<Unit> = try {
        try { api.deleteTask(taskId) } catch (e: Exception) { }
        taskDao.deleteById(taskId)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun syncPending(userId: String): Result<Unit> = try {
        taskDao.getUnsynced(userId).forEach { task ->
            try {
                api.createTask(task.toDto())
                taskDao.upsert(task.copy(isSynced = true))
            } catch (_: Exception) { }
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}