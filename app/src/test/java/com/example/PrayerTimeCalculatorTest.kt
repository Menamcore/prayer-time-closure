package com.example

import com.example.domain.PrayerTimeCalculator
import com.example.model.PrayerSettings
import com.example.model.PrayerType
import com.example.model.ShopStatus
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerTimeCalculatorTest {

  @Test
  fun `tripoli equinox prayer times are strictly ordered without wraparound`() {
    val settings = PrayerSettings(latitude = 32.89, longitude = 13.19, timezoneOffsetHours = 2.0)
    // Test around March 20-21 vernal equinox where naive modulo eqt bugs happen
    for (day in 19..22) {
      val times = PrayerTimeCalculator.computePrayerEpochMillis(2026, 3, day, settings)
      assertEquals(5, times.size)
      for (i in 0 until 4) {
        assertTrue("Expected prayer $i < ${i + 1} on day $day", times[i] < times[i + 1])
      }
      val cal = PrayerTimeCalculator.localCalendarAt(times[PrayerType.DHUHR.index], settings)
      val dhuhrHour = cal.get(Calendar.HOUR_OF_DAY)
      assertTrue("Dhuhr hour should be near 13 in Tripoli UTC+2, got $dhuhrHour", dhuhrHour in 12..14)
    }
  }

  @Test
  fun `high latitude summer does not produce invalid or reversed times`() {
    val settings = PrayerSettings(latitude = 64.0, longitude = 10.0, timezoneOffsetHours = 2.0)
    val times = PrayerTimeCalculator.computePrayerEpochMillis(2026, 6, 21, settings)
    assertEquals(5, times.size)
    assertTrue(times[0] <= times[1])
    assertTrue(times[1] < times[2])
    assertTrue(times[2] < times[3])
    assertTrue(times[3] <= times[4])
  }

  @Test
  fun `friday dhuhr uses jumuah duration`() {
    val settings = PrayerSettings(fridayJumuahMinutes = 60, preAdhanBufferMinutes = 5, postPrayerBufferMinutes = 5)
    val tz = PrayerTimeCalculator.timeZoneForOffset(settings.timezoneOffsetHours)
    val fridayCal =
      Calendar.getInstance(tz).apply {
        set(2026, Calendar.DECEMBER, 18, 10, 0, 0) // Friday
      }
    val windows = PrayerTimeCalculator.computeWindowsForLocalDate(fridayCal, settings)
    val dhuhr = windows[PrayerType.DHUHR.index]
    assertTrue(dhuhr.isFridayDhuhr)
    assertEquals(70, dhuhr.totalMinutes)
  }

  @Test
  fun `trip evaluator detects closure hit and wraps past departure time to tomorrow`() {
    val settings = PrayerSettings(travelMinutes = 15, customDepartureHour = 8, customDepartureMinute = 0)
    val tz = PrayerTimeCalculator.timeZoneForOffset(settings.timezoneOffsetHours)
    val nowCal =
      Calendar.getInstance(tz).apply {
        set(2026, Calendar.DECEMBER, 15, 14, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val (_, today, tomorrow) = PrayerTimeCalculator.computeHorizonWindows(nowCal.timeInMillis, settings)
    val trip = PrayerTimeCalculator.evaluateTrip(nowCal.timeInMillis, today + tomorrow, settings)
    assertTrue(trip.departureIsTomorrow)

    // Test direct hit during Dhuhr window
    val dhuhr = today[PrayerType.DHUHR.index]
    val leaveDuring = Calendar.getInstance(tz).apply { timeInMillis = dhuhr.windowStartMillis - 5 * 60_000L }
    val hitSettings =
      settings.copy(
        travelMinutes = 15,
        customDepartureHour = leaveDuring.get(Calendar.HOUR_OF_DAY),
        customDepartureMinute = leaveDuring.get(Calendar.MINUTE),
      )
    val hitTrip = PrayerTimeCalculator.evaluateTrip(leaveDuring.timeInMillis, today + tomorrow, hitSettings)
    assertNotNull(hitTrip.hitsClosure)
    assertEquals(PrayerType.DHUHR, hitTrip.hitsClosure?.prayer)
    assertEquals(dhuhr.windowEndMillis, hitTrip.reopenMillis)
  }

  @Test
  fun `retail mode ignores fajr in shop status`() {
    val settings = PrayerSettings(ignoreFajrInShopStatus = true)
    val tz = PrayerTimeCalculator.timeZoneForOffset(settings.timezoneOffsetHours)
    val morningCal =
      Calendar.getInstance(tz).apply {
        set(2026, Calendar.DECEMBER, 15, 12, 0, 0)
      }
    val (_, today, tomorrow) = PrayerTimeCalculator.computeHorizonWindows(morningCal.timeInMillis, settings)
    val fajr = today[PrayerType.FAJR.index]
    val statusDuringFajr =
      PrayerTimeCalculator.evaluateShopStatus(fajr.windowStartMillis + 60_000L, today + tomorrow, ignoreFajr = true)
    assertTrue(statusDuringFajr is ShopStatus.Open)
  }
}
