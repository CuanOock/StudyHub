package com.example.studyhub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SubjectDto(
    @SerializedName("subjectId")   val subjectId: String,
    @SerializedName("userId")      val userId: String,
    @SerializedName("subjectCode") val subjectCode: String,
    @SerializedName("subjectName") val subjectName: String
)