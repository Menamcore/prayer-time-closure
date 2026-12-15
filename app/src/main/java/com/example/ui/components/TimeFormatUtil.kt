package com.example.ui.components

import android.content.Context
import android.text.format.DateFormat
import com.example.domain.PrayerTimeCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatClockTime(
  context: Context,
  epochMillis: Long,
  timezoneOffsetHours: Double,
): String {
  val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
  val sdf = SimpleDateFormat(pattern, Locale.US)
  sdf.timeZone = PrayerTimeCalculator.timeZoneForOffset(timezoneOffsetHours)
  return sdf.format(Date(epochMillis))
}

fun formatTimeOfDay(context: Context, hour24: Int, minute: Int): String {
  val is24 = DateFormat.is24HourFormat(context)
  return if (is24) {
    String.format(Locale.US, "%02d:%02d", hour24, minute)
  } else {
    val suffix = if (hour24 < 12) "AM" else "PM"
    val h12 =
      when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
      }
    String.format(Locale.US, "%d:%02d %s", h12, minute, suffix)
  }
}
