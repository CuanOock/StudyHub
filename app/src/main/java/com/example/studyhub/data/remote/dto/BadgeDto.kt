package com.example.studyhub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class BadgeDto(
    @SerializedName("badgeId")     val badgeId: String,
    @SerializedName("name")        val name: String,
    @SerializedName("description") val description: String?,
    @SerializedName("iconUrl")     val iconUrl: String?,
    @SerializedName("isEarned")    val isEarned: Boolean,
    @SerializedName("earnedAt")    val earnedAt: String?,
    @SerializedName("userId")      val userId: String
)