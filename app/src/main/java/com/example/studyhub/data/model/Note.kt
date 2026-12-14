package com.example.studyhub.data.model

data class Note(
    val noteId: String,
    val userId: String,
    val title: String,
    val content: String,
    val createdAt: String,
    val updatedAt: String
)