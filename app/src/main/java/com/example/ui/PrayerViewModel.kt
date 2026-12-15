package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.LocationHelper
import com.example.data.SettingsRepository
import com.example.domain.PrayerTimeCalculator
import com.example.model.AppLanguage
import com.example.model.AsrRule
import com.example.model.CalculationMethod
import com.example.model.CityCatalog
import com.example.model.CityPreset
import com.example.model.ClosureWindow
import com.example.model.PrayerSettings
import com.example.model.PrayerType
import com.example.model.ShopStatus
import com.example.model.ThemeMode
import com.example.model.TripEvaluation
import java.util.Calendar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

enum class LocationNotice {
  NONE,
  PERMISSION_DENIED,
  UNAVAILABLE,
}

data class PrayerUiState(
  val settings: PrayerSettings = PrayerSettings(),
  val nowMillis: Long = System.currentTimeMillis(),
  val todayWindows: List<ClosureWindow> = emptyList(),
  val allHorizonWindows: List<ClosureWindow> = emptyList(),
  val shopStatus: ShopStatus = ShopStatus.Open(null, null),
  val tripEvaluation: TripEvaluation? = null,
  val isFriday: Boolean = false,
  val activeCityLabelEn: String = "Tripoli",
  val activeCityLabelAr: String = "طرابلس",
  val isLocatingGps: Boolean = false,
  val locationNotice: LocationNotice = LocationNotice.NONE,
)

class PrayerViewModel(
  private val repository: SettingsRepository,
  private val locationHelper: LocationHelper,
) : ViewModel() {

  private val nowFlow = MutableStateFlow(System.currentTimeMillis())
  private val locatingFlow = MutableStateFlow(false)
  private val locationNoticeFlow = MutableStateFlow(LocationNotice.NONE)
  private val _uiState = MutableStateFlow(PrayerUiState())
  val uiState: StateFlow<PrayerUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      while (true) {
        delay(15_000L)
        nowFlow.value = System.currentTimeMillis()
      }
    }

    viewModelScope.launch {
      combine(
          repository.settingsFlow,
          nowFlow,
          locatingFlow,
          locationNoticeFlow,
        ) { settings, now, locating, notice ->
          computeState(settings, now, locating, notice)
        }
        .collect { state -> _uiState.value = state }
    }
  }

  private fun computeState(
    settings: PrayerSettings,
    nowMillis: Long,
    locating: Boolean,
    notice: LocationNotice,
  ): PrayerUiState {
    val (yesterday, today, tomorrow) = PrayerTimeCalculator.computeHorizonWindows(nowMillis, settings)
    val horizon = yesterday + today + tomorrow
    val status =
      PrayerTimeCalculator.evaluateShopStatus(
        nowMillis = nowMillis,
        allWindows = horizon,
        ignoreFajr = settings.ignoreFajrInShopStatus,
      )
    val trip = PrayerTimeCalculator.evaluateTrip(nowMillis, horizon, settings)
    val localCal = PrayerTimeCalculator.localCalendarAt(nowMillis, settings)
    val isFriday = localCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

    val preset = CityCatalog.findById(settings.selectedCityId)
    val labelEn =
      preset?.nameEn ?: settings.customCityName ?: String.format("%.2f, %.2f", settings.latitude, settings.longitude)
    val labelAr =
      preset?.nameAr ?: settings.customCityName ?: String.format("%.2f, %.2f", settings.latitude, settings.longitude)

    return PrayerUiState(
      settings = settings,
      nowMillis = nowMillis,
      todayWindows = today,
      allHorizonWindows = horizon,
      shopStatus = status,
      tripEvaluation = trip,
      isFriday = isFriday,
      activeCityLabelEn = labelEn,
      activeCityLabelAr = labelAr,
      isLocatingGps = locating,
      locationNotice = notice,
    )
  }

  fun refreshNow() {
    nowFlow.value = System.currentTimeMillis()
  }

  private fun update(transform: (PrayerSettings) -> PrayerSettings) {
    val updated = transform(_uiState.value.settings)
    viewModelScope.launch { repository.saveSettings(updated) }
  }

  fun toggleLanguage() {
    update {
      it.copy(language = if (it.language == AppLanguage.EN) AppLanguage.AR else AppLanguage.EN)
    }
  }

  fun cycleThemeMode() {
    update {
      val next =
        when (it.themeMode) {
          ThemeMode.SYSTEM -> ThemeMode.LIGHT
          ThemeMode.LIGHT -> ThemeMode.DARK
          ThemeMode.DARK -> ThemeMode.SYSTEM
        }
      it.copy(themeMode = next)
    }
  }

  fun selectCity(city: CityPreset) {
    locationNoticeFlow.value = LocationNotice.NONE
    update {
      it.copy(
        selectedCityId = city.id,
        customCityName = null,
        latitude = city.latitude,
        longitude = city.longitude,
        timezoneOffsetHours = city.timezoneOffsetHours,
      )
    }
  }

  fun applyManualCoordinates(lat: Double, lon: Double, tzHours: Double) {
    locationNoticeFlow.value = LocationNotice.NONE
    update {
      it.copy(
        selectedCityId = null,
        customCityName = null,
        latitude = lat.coerceIn(-65.0, 65.0),
        longitude = lon.coerceIn(-180.0, 180.0),
        timezoneOffsetHours = tzHours.coerceIn(-12.0, 14.0),
      )
    }
  }

  fun deviceTimezoneOffset(): Double = locationHelper.deviceTimezoneOffsetHours()

  fun onLocationPermissionDenied() {
    locationNoticeFlow.value = LocationNotice.PERMISSION_DENIED
  }

  fun detectGpsLocation() {
    if (locatingFlow.value) return
    locationNoticeFlow.value = LocationNotice.NONE
    locatingFlow.value = true
    viewModelScope.launch {
      try {
        val detected = locationHelper.fetchCoarseLocation()
        if (detected != null) {
          repository.saveSettings(
            _uiState.value.settings.copy(
              selectedCityId = null,
              customCityName = detected.localityName,
              latitude = (detected.latitude * 100.0).toInt() / 100.0,
              longitude = (detected.longitude * 100.0).toInt() / 100.0,
              timezoneOffsetHours = detected.timezoneOffsetHours,
            )
          )
        } else {
          locationNoticeFlow.value = LocationNotice.UNAVAILABLE
        }
      } finally {
        locatingFlow.value = false
      }
    }
  }

  fun setTravelMinutes(minutes: Int) {
    update { it.copy(travelMinutes = minutes.coerceIn(0, 360)) }
  }

  fun setCustomDeparture(hour: Int?, minute: Int?) {
    update { it.copy(customDepartureHour = hour, customDepartureMinute = minute) }
  }

  fun setCalculationMethod(method: CalculationMethod) {
    update {
      if (method == CalculationMethod.CUSTOM) {
        it.copy(method = method)
      } else {
        it.copy(
          method = method,
          fajrAngle = method.fajrAngle,
          ishaAngle = method.ishaAngle,
          ishaMinAfterMaghrib = method.ishaMinAfterMaghrib,
        )
      }
    }
  }

  fun setAsrRule(rule: AsrRule) {
    update { it.copy(asrRule = rule) }
  }

  fun setAngles(fajrAngle: Double, ishaAngle: Double, ishaMinAfterMaghrib: Int) {
    update {
      it.copy(
        method = CalculationMethod.CUSTOM,
        fajrAngle = fajrAngle.coerceIn(10.0, 24.0),
        ishaAngle = ishaAngle.coerceIn(10.0, 24.0),
        ishaMinAfterMaghrib = ishaMinAfterMaghrib.coerceIn(0, 150),
      )
    }
  }

  fun setIqamaGap(prayer: PrayerType, minutes: Int) {
    update { current ->
      val list = current.iqamaGaps.toMutableList()
      list[prayer.index] = minutes.coerceIn(0, 60)
      current.copy(iqamaGaps = list)
    }
  }

  fun setPrayerDuration(prayer: PrayerType, minutes: Int) {
    update { current ->
      val list = current.prayerDurations.toMutableList()
      list[prayer.index] = minutes.coerceIn(1, 60)
      current.copy(prayerDurations = list)
    }
  }

  fun setFridayJumuahMinutes(minutes: Int) {
    update { it.copy(fridayJumuahMinutes = minutes.coerceIn(15, 120)) }
  }

  fun setPreAdhanBuffer(minutes: Int) {
    update { it.copy(preAdhanBufferMinutes = minutes.coerceIn(0, 30)) }
  }

  fun setPostPrayerBuffer(minutes: Int) {
    update { it.copy(postPrayerBufferMinutes = minutes.coerceIn(0, 30)) }
  }

  fun setIgnoreFajrInStatus(ignore: Boolean) {
    update { it.copy(ignoreFajrInShopStatus = ignore) }
  }

  fun resetDefaults() {
    val current = _uiState.value.settings
    locationNoticeFlow.value = LocationNotice.NONE
    viewModelScope.launch {
      repository.resetToDefaults(keepLanguage = current.language, keepTheme = current.themeMode)
    }
  }
}

class PrayerViewModelFactory(
  private val repository: SettingsRepository,
  private val locationHelper: LocationHelper,
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    return PrayerViewModel(repository, locationHelper) as T
  }
}
