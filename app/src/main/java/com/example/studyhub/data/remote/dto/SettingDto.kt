package com.example.studyhub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SettingsDto(
    @SerializedName("userId")               val userId: String,
    @SerializedName("language")             val language: String = "en",
    @SerializedName("notificationsEnabled") val notificationsEnabled: Boolean = true,
    @SerializedName("theme")                val theme: String? = "system"
)