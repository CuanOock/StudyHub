package com.example.studyhub.util

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object DateUtils {
    private val isoFormatter = DateTimeFormatter.ISO_DATE_TIME

    private val dateOnlyFormatter = DateTimeFormatter.ISO_LOCAL_DATE


    fun parseIsoDateTime(value: String?): LocalDateTime? = try {
        value?.let { LocalDateTime.parse(it, isoFormatter) }
    } catch (e: Exception) { null }


    fun parseIsoDate(value: String?): LocalDate? = try {
        value?.let { LocalDate.parse(it.take(10), dateOnlyFormatter) }
    } catch (e: Exception) { null }


    fun formatShort(value: String?): String {
        val date = parseIsoDate(value) ?: return "-"
        return date.format(DateTimeFormatter.ofPattern("dd MMM"))
    }
}