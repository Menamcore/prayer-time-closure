package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.LocalStrings
import com.example.model.ThemeMode
import com.example.ui.screens.LocationScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen

enum class AppTab {
  TODAY,
  LOCATION,
  SETTINGS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerWindowsApp(
  state: PrayerUiState,
  viewModel: PrayerViewModel,
) {
  val strings = LocalStrings.current
  val isArabic = state.settings.language == AppLanguage.AR
  var currentTab by rememberSaveable { mutableStateOf(AppTab.TODAY) }

  BackHandler(enabled = currentTab != AppTab.TODAY) {
    currentTab = AppTab.TODAY
  }

  val activeCity = if (isArabic) state.activeCityLabelAr else state.activeCityLabelEn

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        TopAppBar(
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.background,
            ),
          title = {
            Column {
              Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Surface(
                onClick = { currentTab = AppTab.LOCATION },
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(50),
                modifier = Modifier.padding(top = 2.dp).testTag("header_city_pill"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(13.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = activeCity,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          },
          actions = {
            val themeIcon =
              when (state.settings.themeMode) {
                ThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                ThemeMode.LIGHT -> Icons.Rounded.LightMode
                ThemeMode.DARK -> Icons.Rounded.DarkMode
              }
            IconButton(
              onClick = { viewModel.cycleThemeMode() },
              modifier = Modifier.testTag("theme_toggle_button"),
            ) {
              Icon(
                imageVector = themeIcon,
                contentDescription = stringResource(id = R.string.cd_theme_toggle),
              )
            }

            FilledTonalButton(
              onClick = { viewModel.toggleLanguage() },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
              modifier = Modifier.padding(end = 8.dp).testTag("language_toggle_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = stringResource(id = R.string.cd_language_toggle),
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = strings.langToggleLabel, style = MaterialTheme.typography.labelLarge)
            }
          },
        )
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            AppTab.entries.forEach { tab ->
              val selected = currentTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tabLabel(tab, strings),
                  )
                },
                label = { Text(tabLabel(tab, strings)) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            Spacer(modifier = Modifier.size(12.dp))
            AppTab.entries.forEach { tab ->
              val selected = currentTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tabLabel(tab, strings),
                  )
                },
                label = { Text(tabLabel(tab, strings)) },
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }

        when (currentTab) {
          AppTab.TODAY ->
            TodayScreen(
              state = state,
              onTravelMinutesChange = viewModel::setTravelMinutes,
              onCustomDepartureChange = viewModel::setCustomDeparture,
              modifier = Modifier.weight(1f),
            )
          AppTab.LOCATION ->
            LocationScreen(
              state = state,
              onSelectCity = viewModel::selectCity,
              onRequestGps = viewModel::detectGpsLocation,
              onLocationPermissionDenied = viewModel::onLocationPermissionDenied,
              onApplyManualCoords = viewModel::applyManualCoordinates,
              deviceTimezoneOffset = viewModel::deviceTimezoneOffset,
              modifier = Modifier.weight(1f),
            )
          AppTab.SETTINGS ->
            SettingsScreen(
              state = state,
              onSelectMethod = viewModel::setCalculationMethod,
              onSelectAsrRule = viewModel::setAsrRule,
              onAnglesChange = viewModel::setAngles,
              onPreBufferChange = viewModel::setPreAdhanBuffer,
              onPostBufferChange = viewModel::setPostPrayerBuffer,
              onIqamaChange = viewModel::setIqamaGap,
              onDurationChange = viewModel::setPrayerDuration,
              onFridayJumuahChange = viewModel::setFridayJumuahMinutes,
              onIgnoreFajrChange = viewModel::setIgnoreFajrInStatus,
              onResetDefaults = viewModel::resetDefaults,
              modifier = Modifier.weight(1f),
            )
        }
      }
    }
  }
}

private fun tabLabel(tab: AppTab, strings: com.example.model.AppStrings): String =
  when (tab) {
    AppTab.TODAY -> strings.navToday
    AppTab.LOCATION -> strings.navLocation
    AppTab.SETTINGS -> strings.navSettings
  }

private fun tabIcon(tab: AppTab, selected: Boolean) =
  when (tab) {
    AppTab.TODAY -> if (selected) Icons.Rounded.Schedule else Icons.Outlined.Schedule
    AppTab.LOCATION -> if (selected) Icons.Rounded.LocationOn else Icons.Outlined.LocationOn
    AppTab.SETTINGS -> if (selected) Icons.Rounded.Tune else Icons.Outlined.Tune
  }
