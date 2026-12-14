package com.example.studyhub.data.model

data class StudySession(
    val sessionId: String,
    val userId: String,
    val startTime: String,
    val endTime: String,
    val durationMinutes: Int,
    val subjectId: String?
)