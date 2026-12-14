package com.example.studyhub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val fullName: String,
    val studentId: String,
    val email: String,
    val profileImageUrl: String?,
    val ssoProvider: String,
    val ssoProviderId: String,
    val createdAt: String,
    val updatedAt: String,
    val lastUpdated: Long = System.currentTimeMillis()
)