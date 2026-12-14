package com.example.studyhub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey val sessionId: String,
    val userId: String,
    val startTime: String,
    val endTime: String,
    val durationMinutes: Int,
    val subjectId: String?,
    val isSynced: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)