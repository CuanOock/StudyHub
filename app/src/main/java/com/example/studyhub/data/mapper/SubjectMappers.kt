package com.example.studyhub.data.mapper

import com.example.studyhub.data.local.entity.SubjectEntity
import com.example.studyhub.data.remote.dto.SubjectDto

fun SubjectDto.toEntity() = SubjectEntity(
    subjectId = subjectId,
    userId = userId,
    subjectCode = subjectCode,
    subjectName = subjectName,
    isSynced = true
)

fun SubjectEntity.toDto() = SubjectDto(
    subjectId = subjectId,
    userId = userId,
    subjectCode = subjectCode,
    subjectName = subjectName
)