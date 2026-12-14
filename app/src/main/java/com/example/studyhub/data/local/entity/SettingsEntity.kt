package com.example.studyhub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val userId: String,
    val language: String = "en",
    val notificationsEnabled: Boolean = true,
    val theme: String = "system",       // "system" | "light" | "dark"

    // Device-local only — never synced to API
    val biometricEnabled: Boolean = false,
    val requireAppLock: Boolean = false,

    val isSynced: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)