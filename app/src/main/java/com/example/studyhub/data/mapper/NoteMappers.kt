package com.example.studyhub.data.mapper

import com.example.studyhub.data.local.entity.NoteEntity
import com.example.studyhub.data.remote.dto.NoteDto

fun NoteDto.toEntity() = NoteEntity(
    noteId = noteId,
    userId = userId,
    title = title,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt,
    isSynced = true
)

fun NoteEntity.toDto() = NoteDto(
    noteId = noteId,
    userId = userId,
    title = title,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt
)