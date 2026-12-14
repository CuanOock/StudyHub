package com.example.studyhub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey val eventId: String,
    val userId: String,
    val subjectId: String?,
    val type: String?,
    val title: String,
    val description: String?,
    val date: String,
    val status: String?,
    val createdAt: String,
    val updatedAt: String,
    val isSynced: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)