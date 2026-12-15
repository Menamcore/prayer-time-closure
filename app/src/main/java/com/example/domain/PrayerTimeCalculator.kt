package com.example.domain

import com.example.model.ClosureWindow
import com.example.model.PrayerSettings
import com.example.model.PrayerType
import com.example.model.ShopStatus
import com.example.model.TripEvaluation
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

  private const val DEG_TO_RAD = PI / 180.0
  private const val MS_PER_MIN = 60_000L
  private const val MS_PER_DAY = 86_400_000L
  private const val CLOSING_SOON_THRESHOLD_MIN = 15L

  private fun sinDeg(deg: Double): Double = sin(deg * DEG_TO_RAD)

  private fun cosDeg(deg: Double): Double = cos(deg * DEG_TO_RAD)

  private fun tanDeg(deg: Double): Double = tan(deg * DEG_TO_RAD)

  /** True Euclidean positive modulo so wraparound never breaks on negative inputs. */
  private fun posMod(value: Double, modulus: Double): Double {
    val r = value % modulus
    return if (r < 0.0) r + modulus else r
  }

  /**
   * Computes the 5 daily Adhan timestamps (in UTC epoch millis) for the local calendar date
   * determined by [year], [month1to12], [dayOfMonth] in the configured timezone offset.
   */
  fun computePrayerEpochMillis(
    year: Int,
    month1to12: Int,
    dayOfMonth: Int,
    settings: PrayerSettings,
  ): List<Long> {
    val lat = settings.latitude.coerceIn(-65.0, 65.0)
    val lon = settings.longitude.coerceIn(-180.0, 180.0)
    val tz = settings.timezoneOffsetHours

    val midnightUtc =
      Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(year, month1to12 - 1, dayOfMonth, 0, 0, 0)
      }

    // Local midnight adjusted by timezone offset so hours map cleanly onto the target civil day.
    val localMidnightUtcMs = midnightUtc.timeInMillis - (tz * 3_600_000.0).roundToLong()

    val jd = (midnightUtc.timeInMillis / MS_PER_DAY.toDouble()) + 2440587.5 - (lon / 360.0)
    val d = jd - 2451545.0
    val g = posMod(357.529 + 0.98560028 * d, 360.0)
    val q = posMod(280.459 + 0.98564736 * d, 360.0)
    val ls = posMod(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g), 360.0)
    val e = 23.439 - 0.00000036 * d

    val ra = posMod(atan2(cosDeg(e) * sinDeg(ls), cosDeg(ls)) / DEG_TO_RAD / 15.0, 24.0)
    val decl = asin((sinDeg(e) * sinDeg(ls)).coerceIn(-1.0, 1.0)) / DEG_TO_RAD
    val eqt = posMod(q / 15.0 - ra + 12.0, 24.0) - 12.0
    val noonHours = 12.0 + tz - (lon / 15.0) - eqt

    fun hourAngleForDepression(depressionDeg: Double): Double {
      val cosH =
        (-sinDeg(depressionDeg) - sinDeg(lat) * sinDeg(decl)) /
          (cosDeg(lat) * cosDeg(decl)).coerceAtLeast(1e-6)
      return acos(cosH.coerceIn(-1.0, 1.0)) / DEG_TO_RAD / 15.0
    }

    val asrAltitudeDeg =
      atan(1.0 / (settings.asrRule.factor + tanDeg(abs(lat - decl)))) / DEG_TO_RAD
    val cosAsr =
      (sinDeg(asrAltitudeDeg) - sinDeg(lat) * sinDeg(decl)) /
        (cosDeg(lat) * cosDeg(decl)).coerceAtLeast(1e-6)
    val asrOffsetHours = acos(cosAsr.coerceIn(-1.0, 1.0)) / DEG_TO_RAD / 15.0

    val fajrHours = noonHours - hourAngleForDepression(settings.fajrAngle)
    val dhuhrHours = noonHours
    val asrHours = noonHours + asrOffsetHours
    val maghribHours = noonHours + hourAngleForDepression(0.833)
    val ishaHours =
      if (settings.ishaMinAfterMaghrib > 0) {
        maghribHours + (settings.ishaMinAfterMaghrib / 60.0)
      } else {
        noonHours + hourAngleForDepression(settings.ishaAngle)
      }

    return listOf(fajrHours, dhuhrHours, asrHours, maghribHours, ishaHours).map { hours ->
      localMidnightUtcMs + (hours * 60.0).roundToLong() * MS_PER_MIN
    }
  }

  fun computeWindowsForLocalDate(
    localDateCal: Calendar,
    settings: PrayerSettings,
  ): List<ClosureWindow> {
    val year = localDateCal.get(Calendar.YEAR)
    val month = localDateCal.get(Calendar.MONTH) + 1
    val day = localDateCal.get(Calendar.DAY_OF_MONTH)
    val isFriday = localDateCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

    val adhanTimes = computePrayerEpochMillis(year, month, day, settings)
    val preMin = settings.preAdhanBufferMinutes.coerceAtLeast(0)
    val postMin = settings.postPrayerBufferMinutes.coerceAtLeast(0)

    return PrayerType.entries.map { prayer ->
      val adhan = adhanTimes[prayer.index]
      val isFridayDhuhr = isFriday && prayer == PrayerType.DHUHR
      val iqamaMin = if (isFridayDhuhr) 0 else settings.iqamaFor(prayer).coerceAtLeast(0)
      val durMin =
        if (isFridayDhuhr) settings.fridayJumuahMinutes.coerceAtLeast(1)
        else settings.durationFor(prayer).coerceAtLeast(1)

      val start = adhan - preMin * MS_PER_MIN
      val end = adhan + (iqamaMin + durMin + postMin) * MS_PER_MIN

      ClosureWindow(
        prayer = prayer,
        adhanMillis = adhan,
        windowStartMillis = start,
        windowEndMillis = end,
        isFridayDhuhr = isFridayDhuhr,
        preBufferMinutes = preMin,
        iqamaMinutes = iqamaMin,
        prayerMinutes = durMin,
        postBufferMinutes = postMin,
      )
    }
  }

  /**
   * Builds a fixed TimeZone representing the user's configured [timezoneOffsetHours]
   * so civil dates and clock times match the configured location accurately.
   */
  fun timeZoneForOffset(offsetHours: Double): TimeZone {
    val totalMinutes = (offsetHours * 60.0).roundToLong().toInt()
    val sign = if (totalMinutes >= 0) "+" else "-"
    val absMin = abs(totalMinutes)
    val h = absMin / 60
    val m = absMin % 60
    val gmtId = String.format("GMT%s%02d:%02d", sign, h, m)
    return TimeZone.getTimeZone(gmtId)
  }

  fun localCalendarAt(nowMillis: Long, settings: PrayerSettings): Calendar {
    return Calendar.getInstance(timeZoneForOffset(settings.timezoneOffsetHours)).apply {
      timeInMillis = nowMillis
    }
  }

  fun computeHorizonWindows(
    nowMillis: Long,
    settings: PrayerSettings,
  ): Triple<List<ClosureWindow>, List<ClosureWindow>, List<ClosureWindow>> {
    val tz = timeZoneForOffset(settings.timezoneOffsetHours)
    val todayCal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
    val yesterdayCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -1) }
    val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }

    val yesterday = computeWindowsForLocalDate(yesterdayCal, settings)
    val today = computeWindowsForLocalDate(todayCal, settings)
    val tomorrow = computeWindowsForLocalDate(tomorrowCal, settings)
    return Triple(yesterday, today, tomorrow)
  }

  fun evaluateShopStatus(
    nowMillis: Long,
    allWindows: List<ClosureWindow>,
    ignoreFajr: Boolean,
  ): ShopStatus {
    val relevant =
      if (ignoreFajr) allWindows.filter { it.prayer != PrayerType.FAJR } else allWindows

    val active = relevant.firstOrNull { nowMillis >= it.windowStartMillis && nowMillis < it.windowEndMillis }
    if (active != null) {
      val minsLeft = ((active.windowEndMillis - nowMillis + MS_PER_MIN - 1) / MS_PER_MIN).coerceAtLeast(1)
      return ShopStatus.Closed(active, minsLeft)
    }

    val next = relevant.firstOrNull { it.windowStartMillis > nowMillis }
    if (next != null) {
      val minsUntil = ((next.windowStartMillis - nowMillis) / MS_PER_MIN).coerceAtLeast(0)
      return if (minsUntil <= CLOSING_SOON_THRESHOLD_MIN) {
        ShopStatus.ClosingSoon(next, minsUntil)
      } else {
        ShopStatus.Open(next, minsUntil)
      }
    }

    return ShopStatus.Open(null, null)
  }

  fun evaluateTrip(
    nowMillis: Long,
    allWindows: List<ClosureWindow>,
    settings: PrayerSettings,
  ): TripEvaluation {
    val relevant =
      if (settings.ignoreFajrInShopStatus) {
        allWindows.filter { it.prayer != PrayerType.FAJR }
      } else {
        allWindows
      }

    val tz = timeZoneForOffset(settings.timezoneOffsetHours)
    val nowCal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }

    val customH = settings.customDepartureHour
    val customM = settings.customDepartureMinute
    var departureIsTomorrow = false

    val departureMillis =
      if (customH != null && customM != null) {
        val depCal =
          (nowCal.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, customH.coerceIn(0, 23))
            set(Calendar.MINUTE, customM.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
          }
        if (depCal.timeInMillis < nowMillis - 30_000L) {
          depCal.add(Calendar.DAY_OF_MONTH, 1)
          departureIsTomorrow = true
        }
        depCal.timeInMillis
      } else {
        nowMillis
      }

    val travelMs = settings.travelMinutes.coerceAtLeast(0) * MS_PER_MIN
    val arrivalMillis = departureMillis + travelMs

    val arrCal = Calendar.getInstance(tz).apply { timeInMillis = arrivalMillis }
    val arrivalIsTomorrow =
      arrCal.get(Calendar.YEAR) != nowCal.get(Calendar.YEAR) ||
        arrCal.get(Calendar.DAY_OF_YEAR) != nowCal.get(Calendar.DAY_OF_YEAR)

    val hit = relevant.firstOrNull { arrivalMillis >= it.windowStartMillis && arrivalMillis < it.windowEndMillis }

    if (hit != null) {
      val idealDeparture = hit.windowEndMillis - travelMs
      val suggestedDeparture = if (idealDeparture >= nowMillis) idealDeparture else null
      return TripEvaluation(
        departureMillis = departureMillis,
        departureIsTomorrow = departureIsTomorrow,
        arrivalMillis = arrivalMillis,
        arrivalIsTomorrow = arrivalIsTomorrow,
        hitsClosure = hit,
        suggestedDepartureMillis = suggestedDeparture,
        reopenMillis = hit.windowEndMillis,
        nextClosureAfterArrival = null,
        minutesOpenAfterArrival = null,
      )
    }

    val nextAfterArrival = relevant.firstOrNull { it.windowStartMillis > arrivalMillis }
    val minutesOpen =
      nextAfterArrival?.let { ((it.windowStartMillis - arrivalMillis) / MS_PER_MIN).coerceAtLeast(0) }

    return TripEvaluation(
      departureMillis = departureMillis,
      departureIsTomorrow = departureIsTomorrow,
      arrivalMillis = arrivalMillis,
      arrivalIsTomorrow = arrivalIsTomorrow,
      hitsClosure = null,
      suggestedDepartureMillis = null,
      reopenMillis = null,
      nextClosureAfterArrival = nextAfterArrival,
      minutesOpenAfterArrival = minutesOpen,
    )
  }
}
