package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class CityTimeSnapshot(
    val timeHhMm: String,
    val amPm: String,
    val seconds: String,
    val full12Hour: String,
    val dateLabel: String,
    val utcOffset: String,
    val isDst: Boolean,
    val isDaytime: Boolean,
    val hour24: Int,
    val minute: Int,
    val second: Int
)

/**
 * Shared 12-hour AM/PM clock formatter with automatic DST handling via IANA timezone IDs.
 * Compatible with Android minSdk 24 (uses java.util.TimeZone & Calendar).
 */
object WorldClockFormatter {
    fun formatCity(timeZoneId: String, nowMs: Long): CityTimeSnapshot {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMs }
        val date = Date(nowMs)
        val hhmm = SimpleDateFormat("hh:mm", Locale.US).apply { timeZone = tz }.format(date)
        val amPm = SimpleDateFormat("a", Locale.US).apply { timeZone = tz }.format(date).uppercase(Locale.US)
        val sec = SimpleDateFormat("ss", Locale.US).apply { timeZone = tz }.format(date)
        val dayStr = SimpleDateFormat("EEE, MMM dd", Locale.US).apply { timeZone = tz }.format(date).uppercase(Locale.US)
        val offsetHrs = tz.getOffset(nowMs) / 3_600_000.0
        val offsetStr = if (offsetHrs % 1.0 == 0.0) {
            val i = offsetHrs.toInt()
            if (i >= 0) "UTC+$i" else "UTC$i"
        } else {
            if (offsetHrs >= 0) "UTC+$offsetHrs" else "UTC$offsetHrs"
        }
        val h = cal.get(Calendar.HOUR_OF_DAY)
        return CityTimeSnapshot(
            timeHhMm = hhmm,
            amPm = amPm,
            seconds = sec,
            full12Hour = "$hhmm:$sec $amPm",
            dateLabel = dayStr,
            utcOffset = offsetStr,
            isDst = tz.inDaylightTime(date),
            isDaytime = h in 6..18,
            hour24 = h,
            minute = cal.get(Calendar.MINUTE),
            second = cal.get(Calendar.SECOND)
        )
    }

    fun formatAlgiers12Hour(nowMs: Long): String =
        formatCity("Africa/Algiers", nowMs).full12Hour
}
