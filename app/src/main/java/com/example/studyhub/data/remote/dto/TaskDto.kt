package com.example.studyhub.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TaskDto(
    @SerializedName("taskId")      val taskId: String,
    @SerializedName("userId")      val userId: String,
    @SerializedName("title")       val title: String,
    @SerializedName("notes")       val notes: String?,
    @SerializedName("dueDate")     val dueDate: String?,
    @SerializedName("priority")    val priority: String?,
    @SerializedName("category")    val category: String?,
    @SerializedName("completed")   val completed: Boolean,
    @SerializedName("subjectId")   val subjectId: String?
)