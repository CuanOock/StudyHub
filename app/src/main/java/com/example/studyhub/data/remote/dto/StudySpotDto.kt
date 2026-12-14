package com.example.studyhub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StudySpotDto(
    @SerializedName("studySpotId") val studySpotId: String,
    @SerializedName("name")        val name: String,
    @SerializedName("address")     val address: String?,
    @SerializedName("latitude")    val latitude: Double?,
    @SerializedName("longitude")   val longitude: Double?,
    @SerializedName("isFavourite") val isFavourite: Boolean?
)