package com.example.studyhub.data.model

enum class SyncStatus(val apiValue: String) {
    PENDING("Pending"),
    SYNCED("Synced"),
    FAILED("Failed");

    companion object {
        fun fromApi(value: String?): SyncStatus? {
            if (value.isNullOrBlank()) return null
            return entries.firstOrNull { it.apiValue.equals(value, ignoreCase = true) }
        }
    }
}