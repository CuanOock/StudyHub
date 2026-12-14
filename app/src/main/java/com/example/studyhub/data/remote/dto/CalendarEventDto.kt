package com.example.studyhub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CalendarEventDto(
    @SerializedName("eventId")     val eventId: String,
    @SerializedName("userId")      val userId: String,
    @SerializedName("subjectId")   val subjectId: String?,
    @SerializedName("type")        val type: String?,
    @SerializedName("title")       val title: String,
    @SerializedName("description") val description: String?,
    @SerializedName("date")        val date: String,
    @SerializedName("status")      val status: String?,
    @SerializedName("createdAt")   val createdAt: String,
    @SerializedName("updatedAt")   val updatedAt: String
)