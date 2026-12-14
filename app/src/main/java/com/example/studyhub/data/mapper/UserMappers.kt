package com.example.studyhub.data.mapper

import com.example.studyhub.data.local.entity.UserEntity
import com.example.studyhub.data.remote.dto.UserDto

fun UserDto.toEntity() = UserEntity(
    userId = userId,
    fullName = fullName,
    studentId = studentId,
    email = email,
    profileImageUrl = profileImageUrl,
    ssoProvider = ssoProvider,
    ssoProviderId = ssoProviderId,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun UserEntity.toDto() = UserDto(
    userId = userId,
    fullName = fullName,
    studentId = studentId,
    email = email,
    profileImageUrl = profileImageUrl,
    ssoProvider = ssoProvider,
    ssoProviderId = ssoProviderId,
    createdAt = createdAt,
    updatedAt = updatedAt
)