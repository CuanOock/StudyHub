package com.example.studyhub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_spots")
data class StudySpotEntity(
    @PrimaryKey val studySpotId: String,
    val name: String,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?,
    val isFavourite: Boolean?,
    val lastUpdated: Long = System.currentTimeMillis()
)