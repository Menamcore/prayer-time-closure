package com.example.model

enum class AppLanguage(val code: String) {
  EN("en"),
  AR("ar"),
}

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

enum class PrayerType(val index: Int) {
  FAJR(0),
  DHUHR(1),
  ASR(2),
  MAGHRIB(3),
  ISHA(4),
}

enum class CalculationMethod(
  val id: String,
  val fajrAngle: Double,
  val ishaAngle: Double,
  val ishaMinAfterMaghrib: Int,
) {
  MWL("mwl", 18.0, 17.0, 0),
  EGYPT("egy", 19.5, 17.5, 0),
  UMM_AL_QURA("umm", 18.5, 0.0, 90),
  KARACHI("kar", 18.0, 18.0, 0),
  ISNA("isna", 15.0, 15.0, 0),
  CUSTOM("cus", 18.0, 17.0, 0),
}

enum class AsrRule(val factor: Int) {
  STANDARD(1),
  HANAFI(2),
}

enum class CityRegion {
  WEST,
  EAST,
  SOUTH,
  GLOBAL,
}

data class CityPreset(
  val id: String,
  val nameEn: String,
  val nameAr: String,
  val region: CityRegion,
  val latitude: Double,
  val longitude: Double,
  val timezoneOffsetHours: Double = 2.0,
)

data class PrayerSettings(
  val language: AppLanguage = AppLanguage.EN,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val method: CalculationMethod = CalculationMethod.MWL,
  val asrRule: AsrRule = AsrRule.STANDARD,
  val selectedCityId: String? = "tripoli",
  val customCityName: String? = null,
  val latitude: Double = 32.89,
  val longitude: Double = 13.19,
  val timezoneOffsetHours: Double = 2.0,
  val fajrAngle: Double = 18.0,
  val ishaAngle: Double = 17.0,
  val ishaMinAfterMaghrib: Int = 0,
  val iqamaGaps: List<Int> = listOf(20, 15, 15, 8, 15),
  val prayerDurations: List<Int> = listOf(10, 10, 10, 8, 12),
  val fridayJumuahMinutes: Int = 60,
  val preAdhanBufferMinutes: Int = 0,
  val postPrayerBufferMinutes: Int = 5,
  val ignoreFajrInShopStatus: Boolean = false,
  val travelMinutes: Int = 15,
  val customDepartureHour: Int? = null,
  val customDepartureMinute: Int? = null,
) {
  fun iqamaFor(prayer: PrayerType): Int = iqamaGaps.getOrElse(prayer.index) { 15 }

  fun durationFor(prayer: PrayerType): Int = prayerDurations.getOrElse(prayer.index) { 10 }
}

data class ClosureWindow(
  val prayer: PrayerType,
  val adhanMillis: Long,
  val windowStartMillis: Long,
  val windowEndMillis: Long,
  val isFridayDhuhr: Boolean,
  val preBufferMinutes: Int,
  val iqamaMinutes: Int,
  val prayerMinutes: Int,
  val postBufferMinutes: Int,
) {
  val totalMinutes: Int
    get() = ((windowEndMillis - windowStartMillis) / 60_000L).toInt().coerceAtLeast(0)
}

sealed class ShopStatus {
  data class Open(
    val nextClosure: ClosureWindow?,
    val minutesUntilClose: Long?,
  ) : ShopStatus()

  data class ClosingSoon(
    val nextClosure: ClosureWindow,
    val minutesUntilClose: Long,
  ) : ShopStatus()

  data class Closed(
    val currentClosure: ClosureWindow,
    val minutesUntilReopen: Long,
  ) : ShopStatus()
}

data class TripEvaluation(
  val departureMillis: Long,
  val departureIsTomorrow: Boolean,
  val arrivalMillis: Long,
  val arrivalIsTomorrow: Boolean,
  val hitsClosure: ClosureWindow?,
  val suggestedDepartureMillis: Long?,
  val reopenMillis: Long?,
  val nextClosureAfterArrival: ClosureWindow?,
  val minutesOpenAfterArrival: Long?,
)
