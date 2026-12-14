package com.example.studyhub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StudySessionDto(
    @SerializedName("sessionId")       val sessionId: String,
    @SerializedName("userId")          val userId: String,
    @SerializedName("startTime")       val startTime: String,
    @SerializedName("endTime")         val endTime: String,
    @SerializedName("durationMinutes") val durationMinutes: Int,
    @SerializedName("subjectId")       val subjectId: String?
)