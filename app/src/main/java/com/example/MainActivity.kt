package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LocationHelper
import com.example.data.SettingsRepository
import com.example.ui.PrayerViewModel
import com.example.ui.PrayerViewModelFactory
import com.example.ui.PrayerWindowsApp
import com.example.ui.theme.PrayerWindowsTheme

class MainActivity : ComponentActivity() {

  private lateinit var viewModel: PrayerViewModel

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val repository = SettingsRepository(applicationContext)
    val locationHelper = LocationHelper(applicationContext)
    viewModel =
      ViewModelProvider(this, PrayerViewModelFactory(repository, locationHelper))[PrayerViewModel::class.java]

    setContent {
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      PrayerWindowsTheme(
        themeMode = state.settings.themeMode,
        language = state.settings.language,
      ) {
        PrayerWindowsApp(state = state, viewModel = viewModel)
      }
    }
  }

  override fun onResume() {
    super.onResume()
    if (::viewModel.isInitialized) {
      viewModel.refreshNow()
    }
  }
}
