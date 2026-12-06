package com.example.labcare.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private val displayDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val isoDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    fun getCurrentDateIso(): String = isoDateFormat.format(Date())

    fun formatEpochToDisplay(epochMillis: Long): String {
        return displayDateFormat.format(Date(epochMillis))
    }

    fun formatIsoToDisplay(isoDate: String): String {
        return runCatching {
            val date = isoDateFormat.parse(isoDate)
            if (date != null) displayDateFormat.format(date) else isoDate
        }.getOrDefault(isoDate)
    }

    fun getCurrentTimeFormatted(): String = timeFormat.format(Date())
}
