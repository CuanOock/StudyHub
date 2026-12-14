package com.example.studyhub.data.model

data class Stats(
    val currentStreak: Int,
    val longestStreak: Int,
    val focusHoursThisWeek: Int,
    val totalSessions: Int,
    val tasksCompletedThisWeek: Int,
    val gradeAverage: Int?,
    val attendanceRate: Int?
)