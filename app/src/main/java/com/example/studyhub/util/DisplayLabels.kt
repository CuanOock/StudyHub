package com.example.studyhub.util

import android.content.Context
import com.example.studyhub.R

fun eventTypeLabel(context: Context, type: String): String = when (type) {
    "Assignment" -> context.getString(R.string.type_assignment)
    "Exam" -> context.getString(R.string.type_exam)
    "Class" -> context.getString(R.string.type_class)
    "Task", "TaskActivity" -> context.getString(R.string.type_task)
    else -> type
}

fun eventStatusLabel(context: Context, status: String): String = when (status) {
    "Pending" -> context.getString(R.string.status_pending)
    "Completed" -> context.getString(R.string.status_completed)
    "Submitted" -> context.getString(R.string.status_submitted)
    "Missed" -> context.getString(R.string.status_missed)
    else -> status
}
