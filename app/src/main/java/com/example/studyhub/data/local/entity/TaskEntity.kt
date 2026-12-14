package com.example.studyhub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val taskId: String,
    val userId: String,
    val title: String,
    val notes: String?,
    val dueDate: String?,
    val priority: String?,
    val category: String?,
    val completed: Boolean,
    val subjectId: String?,
    val isSynced: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)