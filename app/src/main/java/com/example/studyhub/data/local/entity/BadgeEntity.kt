package com.example.studyhub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey val badgeId: String,
    val name: String,
    val description: String?,
    val iconUrl: String?,
    val isEarned: Boolean,
    val earnedAt: String?,
    val userId: String,
    val lastUpdated: Long = System.currentTimeMillis()
)