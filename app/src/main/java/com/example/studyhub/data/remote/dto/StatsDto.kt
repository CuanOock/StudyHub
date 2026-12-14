package com.example.studyhub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StatsDto(
    @SerializedName("currentStreak")          val currentStreak: Int,
    @SerializedName("longestStreak")          val longestStreak: Int,
    @SerializedName("focusHoursThisWeek")     val focusHoursThisWeek: Int,
    @SerializedName("totalSessions")          val totalSessions: Int,
    @SerializedName("tasksCompletedThisWeek") val tasksCompletedThisWeek: Int,
    @SerializedName("gradeAverage")           val gradeAverage: Int?,
    @SerializedName("attendanceRate")         val attendanceRate: Int?
)