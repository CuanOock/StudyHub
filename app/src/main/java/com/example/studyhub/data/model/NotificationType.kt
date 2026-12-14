package com.example.studyhub.data.model

enum class NotificationType(val apiValue: String) {
    GENERAL("General"),
    ASSIGNMENT("Assignment"),
    EXAM("Exam"),
    REMINDER("Reminder");

    companion object {
        fun fromApi(value: String?): NotificationType? {
            if (value.isNullOrBlank()) return null
            return entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) }
        }
    }
}