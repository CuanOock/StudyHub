package com.example.studyhub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    @SerializedName("idToken")   val idToken: String,
    @SerializedName("studentId") val studentId: String
)

data class LoginRequest(
    @SerializedName("idToken") val idToken: String
)

data class DeviceDto(
    @SerializedName("deviceId")  val deviceId: String,
    @SerializedName("userId")    val userId: String,
    @SerializedName("pushToken") val pushToken: String,
    @SerializedName("platform")  val platform: String = "Android"
)