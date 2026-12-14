package com.example.studyhub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("userId")          val userId: String,
    @SerializedName("fullName")        val fullName: String,
    @SerializedName("studentId")       val studentId: String,
    @SerializedName("email")           val email: String,
    @SerializedName("profileImageUrl") val profileImageUrl: String?,
    @SerializedName("ssoProvider")     val ssoProvider: String,
    @SerializedName("ssoProviderId")   val ssoProviderId: String,
    @SerializedName("createdAt")       val createdAt: String,
    @SerializedName("updatedAt")       val updatedAt: String
)