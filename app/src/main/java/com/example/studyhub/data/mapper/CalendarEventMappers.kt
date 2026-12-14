package com.example.studyhub.data.mapper

import com.example.studyhub.data.local.entity.CalendarEventEntity
import com.example.studyhub.data.remote.dto.CalendarEventDto

fun CalendarEventDto.toEntity() = CalendarEventEntity(
    eventId = eventId,
    userId = userId,
    subjectId = subjectId,
    type = type,
    title = title,
    description = description,
    date = date,
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt,
    isSynced = true
)

fun CalendarEventEntity.toDto() = CalendarEventDto(
    eventId = eventId,
    userId = userId,
    subjectId = subjectId,
    type = type,
    title = title,
    description = description,
    date = date,
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt
)