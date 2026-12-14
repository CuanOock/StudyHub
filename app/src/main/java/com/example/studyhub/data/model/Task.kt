package com.example.studyhub.data.model

data class Task(
    val taskId: String,
    val userId: String,
    val title: String,
    val notes: String?,
    val dueDate: String?,
    val priority: TaskPriority?,
    val category: TaskCategory?,
    val completed: Boolean,
    val subjectId: String?
)