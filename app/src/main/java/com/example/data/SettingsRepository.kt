package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.AsrRule
import com.example.model.CalculationMethod
import com.example.model.PrayerSettings
import com.example.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "prayer_windows_prefs")

class SettingsRepository(private val context: Context) {

  private object Keys {
    val LANGUAGE = stringPreferencesKey("language")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val METHOD = stringPreferencesKey("method")
    val ASR_RULE = intPreferencesKey("asr_rule")
    val CITY_ID = stringPreferencesKey("city_id")
    val CUSTOM_CITY_NAME = stringPreferencesKey("custom_city_name")
    val LATITUDE = doublePreferencesKey("latitude")
    val LONGITUDE = doublePreferencesKey("longitude")
    val TIMEZONE_OFFSET = doublePreferencesKey("timezone_offset")
    val FAJR_ANGLE = doublePreferencesKey("fajr_angle")
    val ISHA_ANGLE = doublePreferencesKey("isha_angle")
    val ISHA_MIN_MAGHRIB = intPreferencesKey("isha_min_maghrib")
    val IQAMA_0 = intPreferencesKey("iqama_0")
    val IQAMA_1 = intPreferencesKey("iqama_1")
    val IQAMA_2 = intPreferencesKey("iqama_2")
    val IQAMA_3 = intPreferencesKey("iqama_3")
    val IQAMA_4 = intPreferencesKey("iqama_4")
    val DUR_0 = intPreferencesKey("dur_0")
    val DUR_1 = intPreferencesKey("dur_1")
    val DUR_2 = intPreferencesKey("dur_2")
    val DUR_3 = intPreferencesKey("dur_3")
    val DUR_4 = intPreferencesKey("dur_4")
    val FRIDAY_JUMUAH = intPreferencesKey("friday_jumuah")
    val PRE_ADHAN_BUF = intPreferencesKey("pre_adhan_buf")
    val POST_PRAYER_BUF = intPreferencesKey("post_prayer_buf")
    val IGNORE_FAJR_STATUS = booleanPreferencesKey("ignore_fajr_status")
    val TRAVEL_MINUTES = intPreferencesKey("travel_minutes")
    val DEP_HOUR = intPreferencesKey("dep_hour")
    val DEP_MINUTE = intPreferencesKey("dep_minute")
  }

  val settingsFlow: Flow<PrayerSettings> =
    context.dataStore.data.map { prefs ->
      val defaults = PrayerSettings()
      val lang =
        AppLanguage.entries.firstOrNull { it.code == prefs[Keys.LANGUAGE] } ?: defaults.language
      val theme =
        ThemeMode.entries.firstOrNull { it.name == prefs[Keys.THEME_MODE] } ?: defaults.themeMode
      val method =
        CalculationMethod.entries.firstOrNull { it.id == prefs[Keys.METHOD] } ?: defaults.method
      val asr =
        AsrRule.entries.firstOrNull { it.factor == prefs[Keys.ASR_RULE] } ?: defaults.asrRule

      val hasCityKey = prefs.contains(Keys.CITY_ID)
      val cityId =
        if (hasCityKey) prefs[Keys.CITY_ID]?.takeIf { it.isNotEmpty() } else defaults.selectedCityId

      val depHour = prefs[Keys.DEP_HOUR]?.takeIf { it in 0..23 }
      val depMinute = prefs[Keys.DEP_MINUTE]?.takeIf { it in 0..59 }

      PrayerSettings(
        language = lang,
        themeMode = theme,
        method = method,
        asrRule = asr,
        selectedCityId = cityId,
        customCityName = prefs[Keys.CUSTOM_CITY_NAME]?.takeIf { it.isNotBlank() },
        latitude = prefs[Keys.LATITUDE] ?: defaults.latitude,
        longitude = prefs[Keys.LONGITUDE] ?: defaults.longitude,
        timezoneOffsetHours = prefs[Keys.TIMEZONE_OFFSET] ?: defaults.timezoneOffsetHours,
        fajrAngle = prefs[Keys.FAJR_ANGLE] ?: defaults.fajrAngle,
        ishaAngle = prefs[Keys.ISHA_ANGLE] ?: defaults.ishaAngle,
        ishaMinAfterMaghrib = prefs[Keys.ISHA_MIN_MAGHRIB] ?: defaults.ishaMinAfterMaghrib,
        iqamaGaps =
          listOf(
            prefs[Keys.IQAMA_0] ?: defaults.iqamaGaps[0],
            prefs[Keys.IQAMA_1] ?: defaults.iqamaGaps[1],
            prefs[Keys.IQAMA_2] ?: defaults.iqamaGaps[2],
            prefs[Keys.IQAMA_3] ?: defaults.iqamaGaps[3],
            prefs[Keys.IQAMA_4] ?: defaults.iqamaGaps[4],
          ),
        prayerDurations =
          listOf(
            prefs[Keys.DUR_0] ?: defaults.prayerDurations[0],
            prefs[Keys.DUR_1] ?: defaults.prayerDurations[1],
            prefs[Keys.DUR_2] ?: defaults.prayerDurations[2],
            prefs[Keys.DUR_3] ?: defaults.prayerDurations[3],
            prefs[Keys.DUR_4] ?: defaults.prayerDurations[4],
          ),
        fridayJumuahMinutes = prefs[Keys.FRIDAY_JUMUAH] ?: defaults.fridayJumuahMinutes,
        preAdhanBufferMinutes = prefs[Keys.PRE_ADHAN_BUF] ?: defaults.preAdhanBufferMinutes,
        postPrayerBufferMinutes = prefs[Keys.POST_PRAYER_BUF] ?: defaults.postPrayerBufferMinutes,
        ignoreFajrInShopStatus = prefs[Keys.IGNORE_FAJR_STATUS] ?: defaults.ignoreFajrInShopStatus,
        travelMinutes = prefs[Keys.TRAVEL_MINUTES] ?: defaults.travelMinutes,
        customDepartureHour = depHour,
        customDepartureMinute = depMinute,
      )
    }

  suspend fun saveSettings(settings: PrayerSettings) {
    context.dataStore.edit { prefs ->
      prefs[Keys.LANGUAGE] = settings.language.code
      prefs[Keys.THEME_MODE] = settings.themeMode.name
      prefs[Keys.METHOD] = settings.method.id
      prefs[Keys.ASR_RULE] = settings.asrRule.factor
      prefs[Keys.CITY_ID] = settings.selectedCityId ?: ""
      prefs[Keys.CUSTOM_CITY_NAME] = settings.customCityName ?: ""
      prefs[Keys.LATITUDE] = settings.latitude
      prefs[Keys.LONGITUDE] = settings.longitude
      prefs[Keys.TIMEZONE_OFFSET] = settings.timezoneOffsetHours
      prefs[Keys.FAJR_ANGLE] = settings.fajrAngle
      prefs[Keys.ISHA_ANGLE] = settings.ishaAngle
      prefs[Keys.ISHA_MIN_MAGHRIB] = settings.ishaMinAfterMaghrib
      prefs[Keys.IQAMA_0] = settings.iqamaGaps[0]
      prefs[Keys.IQAMA_1] = settings.iqamaGaps[1]
      prefs[Keys.IQAMA_2] = settings.iqamaGaps[2]
      prefs[Keys.IQAMA_3] = settings.iqamaGaps[3]
      prefs[Keys.IQAMA_4] = settings.iqamaGaps[4]
      prefs[Keys.DUR_0] = settings.prayerDurations[0]
      prefs[Keys.DUR_1] = settings.prayerDurations[1]
      prefs[Keys.DUR_2] = settings.prayerDurations[2]
      prefs[Keys.DUR_3] = settings.prayerDurations[3]
      prefs[Keys.DUR_4] = settings.prayerDurations[4]
      prefs[Keys.FRIDAY_JUMUAH] = settings.fridayJumuahMinutes
      prefs[Keys.PRE_ADHAN_BUF] = settings.preAdhanBufferMinutes
      prefs[Keys.POST_PRAYER_BUF] = settings.postPrayerBufferMinutes
      prefs[Keys.IGNORE_FAJR_STATUS] = settings.ignoreFajrInShopStatus
      prefs[Keys.TRAVEL_MINUTES] = settings.travelMinutes
      if (settings.customDepartureHour != null && settings.customDepartureMinute != null) {
        prefs[Keys.DEP_HOUR] = settings.customDepartureHour
        prefs[Keys.DEP_MINUTE] = settings.customDepartureMinute
      } else {
        prefs.remove(Keys.DEP_HOUR)
        prefs.remove(Keys.DEP_MINUTE)
      }
    }
  }

  suspend fun resetToDefaults(keepLanguage: AppLanguage, keepTheme: ThemeMode) {
    saveSettings(PrayerSettings(language = keepLanguage, themeMode = keepTheme))
  }
}
