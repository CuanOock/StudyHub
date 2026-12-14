package com.example.studyhub.data.model

data class StudySpot(
    val studySpotId: String,
    val name: String,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?,
    val isFavourite: Boolean?
)