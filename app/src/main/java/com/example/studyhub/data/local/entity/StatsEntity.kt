package com.example.studyhub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stats")
data class StatsEntity(
    @PrimaryKey val userId: String,
    val currentStreak: Int,
    val longestStreak: Int,
    val focusHoursThisWeek: Int,
    val totalSessions: Int,
    val tasksCompletedThisWeek: Int,
    val gradeAverage: Int?,
    val attendanceRate: Int?,
    val lastUpdated: Long = System.currentTimeMillis()
)