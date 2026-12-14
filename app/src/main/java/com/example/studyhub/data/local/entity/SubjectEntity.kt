package com.example.studyhub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val subjectId: String,
    val userId: String,
    val subjectCode: String,
    val subjectName: String,
    val isSynced: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
)