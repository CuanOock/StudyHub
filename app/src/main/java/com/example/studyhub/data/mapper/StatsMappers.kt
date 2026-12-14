package com.example.studyhub.data.mapper

import com.example.studyhub.data.local.entity.StatsEntity
import com.example.studyhub.data.remote.dto.StatsDto

fun StatsDto.toEntity(userId: String) = StatsEntity(
    userId = userId,
    currentStreak = currentStreak,
    longestStreak = longestStreak,
    focusHoursThisWeek = focusHoursThisWeek,
    totalSessions = totalSessions,
    tasksCompletedThisWeek = tasksCompletedThisWeek,
    gradeAverage = gradeAverage,
    attendanceRate = attendanceRate
)