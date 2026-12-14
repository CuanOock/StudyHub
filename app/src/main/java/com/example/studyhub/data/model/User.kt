package com.example.studyhub.data.model

data class User(
    val userId: String,
    val fullName: String,
    val studentId: String,
    val email: String,
    val profileImageUrl: String?,
    val ssoProvider: String,
    val ssoProviderId: String,
    val createdAt: String,
    val updatedAt: String
)