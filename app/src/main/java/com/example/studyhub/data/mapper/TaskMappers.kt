package com.example.studyhub.data.mapper

import com.example.studyhub.data.local.entity.TaskEntity
import com.example.studyhub.data.remote.dto.TaskDto

fun TaskDto.toEntity() = TaskEntity(
    taskId = taskId,
    userId = userId,
    title = title,
    notes = notes,
    dueDate = dueDate,
    priority = priority,
    category = category,
    completed = completed,
    subjectId = subjectId,
    isSynced = true
)

fun TaskEntity.toDto() = TaskDto(
    taskId = taskId,
    userId = userId,
    title = title,
    notes = notes,
    dueDate = dueDate,
    priority = priority,
    category = category,
    completed = completed,
    subjectId = subjectId
)