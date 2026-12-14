package com.example.studyhub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class NoteDto(
    @SerializedName("noteId")    val noteId: String,
    @SerializedName("userId")    val userId: String,
    @SerializedName("title")     val title: String,
    @SerializedName("content")   val content: String,
    @SerializedName("createdAt") val createdAt: String,
    @SerializedName("updatedAt") val updatedAt: String
)