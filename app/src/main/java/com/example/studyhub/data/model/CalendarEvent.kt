package com.example.studyhub.data.model

data class CalendarEvent(
    val eventId: String,
    val userId: String,
    val subjectId: String?,
    val type: EventType?,
    val title: String,
    val description: String?,
    val date: String,
    val status: EventStatus?,
    val createdAt: String,
    val updatedAt: String
)

enum class EventType(val apiValue: String) {
    ASSIGNMENT("Assignment"),
    EXAM("Exam"),
    CLASS("Class"),
    TASK_ACTIVITY("TaskActivity");

    companion object {
        fun fromApi(value: String?): EventType? {
            if (value.isNullOrBlank()) return null
            return entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) }
        }
    }
}

enum class EventStatus(val apiValue: String) {
    PENDING("Pending"),
    COMPLETED("Completed"),
    SUBMITTED("Submitted"),
    MISSED("Missed");

    companion object {
        fun fromApi(value: String?): EventStatus? {
            if (value.isNullOrBlank()) return null
            return entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) }
        }
    }
}