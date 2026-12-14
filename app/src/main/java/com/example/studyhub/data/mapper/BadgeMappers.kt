package com.example.studyhub.data.mapper

import com.example.studyhub.data.local.entity.BadgeEntity
import com.example.studyhub.data.remote.dto.BadgeDto

fun BadgeDto.toEntity() = BadgeEntity(
    badgeId = badgeId,
    name = name,
    description = description,
    iconUrl = iconUrl,
    isEarned = isEarned,
    earnedAt = earnedAt,
    userId = userId
)