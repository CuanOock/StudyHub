package com.example.studyhub.data.mapper

import com.example.studyhub.data.local.entity.StudySessionEntity
import com.example.studyhub.data.remote.dto.StudySessionDto

fun StudySessionDto.toEntity() = StudySessionEntity(
    sessionId = sessionId,
    userId = userId,
    startTime = startTime,
    endTime = endTime,
    durationMinutes = durationMinutes,
    subjectId = subjectId,
    isSynced = true
)

fun StudySessionEntity.toDto() = StudySessionDto(
    sessionId = sessionId,
    userId = userId,
    startTime = startTime,
    endTime = endTime,
    durationMinutes = durationMinutes,
    subjectId = subjectId
)