package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.PrayerUiState
import com.example.ui.components.HeroStatusCard
import com.example.ui.components.ScheduleSection
import com.example.ui.components.TripCheckerCard

@Composable
fun TodayScreen(
  state: PrayerUiState,
  onTravelMinutesChange: (Int) -> Unit,
  onCustomDepartureChange: (Int?, Int?) -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 720.dp

    if (isWide) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(16.dp),
          contentPadding = PaddingValues(bottom = 24.dp),
        ) {
          item {
            HeroStatusCard(
              status = state.shopStatus,
              todayWindows = state.todayWindows,
              nowMillis = state.nowMillis,
              tripArrivalMillis = state.tripEvaluation?.arrivalMillis,
              settings = state.settings,
              isFriday = state.isFriday,
            )
          }
          item {
            TripCheckerCard(
              settings = state.settings,
              evaluation = state.tripEvaluation,
              nowMillis = state.nowMillis,
              onTravelMinutesChange = onTravelMinutesChange,
              onCustomDepartureChange = onCustomDepartureChange,
            )
          }
        }

        LazyColumn(
          modifier = Modifier.weight(1f),
          contentPadding = PaddingValues(bottom = 24.dp),
        ) {
          item {
            ScheduleSection(
              windows = state.todayWindows,
              shopStatus = state.shopStatus,
              nowMillis = state.nowMillis,
              settings = state.settings,
              isFriday = state.isFriday,
            )
          }
        }
      }
    } else {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          item {
            HeroStatusCard(
              status = state.shopStatus,
              todayWindows = state.todayWindows,
              nowMillis = state.nowMillis,
              tripArrivalMillis = state.tripEvaluation?.arrivalMillis,
              settings = state.settings,
              isFriday = state.isFriday,
            )
          }
          item {
            TripCheckerCard(
              settings = state.settings,
              evaluation = state.tripEvaluation,
              nowMillis = state.nowMillis,
              onTravelMinutesChange = onTravelMinutesChange,
              onCustomDepartureChange = onCustomDepartureChange,
            )
          }
          item {
            ScheduleSection(
              windows = state.todayWindows,
              shopStatus = state.shopStatus,
              nowMillis = state.nowMillis,
              settings = state.settings,
              isFriday = state.isFriday,
            )
          }
          item { Spacer(modifier = Modifier.height(12.dp)) }
        }
      }
    }
  }
}
