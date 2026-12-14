package com.example.studyhub.data.model

data class Badge(
    val badgeId: String,
    val name: String,
    val description: String?,
    val iconUrl: String?,
    val isEarned: Boolean,
    val earnedAt: String?,
    val userId: String
)