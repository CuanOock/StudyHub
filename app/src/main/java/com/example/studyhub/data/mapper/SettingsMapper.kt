package com.example.studyhub.data.mapper

import com.example.studyhub.data.local.entity.SettingsEntity
import com.example.studyhub.data.remote.dto.SettingsDto

fun SettingsDto.toEntity() = SettingsEntity(
    userId = userId,
    language = language,
    notificationsEnabled = notificationsEnabled,
    theme = theme ?: "system",
    isSynced = true
)

fun SettingsEntity.toDto() = SettingsDto(
    userId = userId,
    language = language,
    notificationsEnabled = notificationsEnabled,
    theme = theme
)