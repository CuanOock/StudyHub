package com.example.studyhub.data.model

enum class TaskPriority(val apiValue: String) {
    URGENT("Urgent"),
    DUE_SOON("DueSoon"),
    NORMAL("Normal");

    companion object {
        fun fromApi(value: String?): TaskPriority? {
            if (value.isNullOrBlank()) return null
            return entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) }
        }
    }
}

enum class TaskCategory(val apiValue: String) {
    PERSONAL("Personal"),
    GROUP("Group"),
    ACADEMIC("Academic");

    companion object {
        fun fromApi(value: String?): TaskCategory? {
            if (value.isNullOrBlank()) return null
            return entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) }
        }
    }
}