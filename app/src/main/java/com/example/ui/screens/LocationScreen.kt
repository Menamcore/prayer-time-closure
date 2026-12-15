package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.AppLanguage
import com.example.model.CityCatalog
import com.example.model.CityPreset
import com.example.model.CityRegion
import com.example.model.LocalStrings
import com.example.ui.LocationNotice
import com.example.ui.PrayerUiState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalStatusColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocationScreen(
  state: PrayerUiState,
  onSelectCity: (CityPreset) -> Unit,
  onRequestGps: () -> Unit,
  onLocationPermissionDenied: () -> Unit,
  onApplyManualCoords: (Double, Double, Double) -> Unit,
  deviceTimezoneOffset: () -> Double,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val statusColors = LocalStatusColors.current
  val context = LocalContext.current
  val isArabic = state.settings.language == AppLanguage.AR

  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedRegion by rememberSaveable { mutableStateOf<CityRegion?>(null) }

  var latText by remember(state.settings.latitude) { mutableStateOf(state.settings.latitude.toString()) }
  var lonText by remember(state.settings.longitude) { mutableStateOf(state.settings.longitude.toString()) }
  var tzText by remember(state.settings.timezoneOffsetHours) { mutableStateOf(state.settings.timezoneOffsetHours.toString()) }

  LaunchedEffect(state.settings.latitude, state.settings.longitude, state.settings.timezoneOffsetHours) {
    latText = state.settings.latitude.toString()
    lonText = state.settings.longitude.toString()
    tzText = state.settings.timezoneOffsetHours.toString()
  }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) onRequestGps() else onLocationPermissionDenied()
    }

  val filteredCities =
    remember(searchQuery, selectedRegion) {
      val q = searchQuery.trim().lowercase()
      CityCatalog.all.filter { city ->
        val matchesRegion = selectedRegion == null || city.region == selectedRegion
        val matchesQuery =
          q.isEmpty() ||
            city.nameEn.lowercase().contains(q) ||
            city.nameAr.contains(q)
        matchesRegion && matchesQuery
      }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // GPS Detection Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth().testTag("gps_location_card"),
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.gpsCardTitle,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = strings.gpsCardSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Button(
                onClick = {
                  val hasPerm =
                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                      PackageManager.PERMISSION_GRANTED
                  if (hasPerm) {
                    onRequestGps()
                  } else {
                    permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                  }
                },
                enabled = !state.isLocatingGps,
                modifier = Modifier.testTag("use_gps_button"),
              ) {
                if (state.isLocatingGps) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.locating)
                } else {
                  Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(strings.useMyLocation)
                }
              }
            }

            if (state.locationNotice != LocationNotice.NONE) {
              Spacer(modifier = Modifier.height(10.dp))
              Surface(
                color = statusColors.warningContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text =
                    if (state.locationNotice == LocationNotice.PERMISSION_DENIED) {
                      strings.locationDeniedHint
                    } else {
                      strings.locationUnavailableHint
                    },
                  style = MaterialTheme.typography.bodySmall,
                  color = statusColors.warningContent,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }
          }
        }
      }

      // Manual Coordinates & Timezone Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth().testTag("manual_coords_card"),
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = strings.manualCoordsTitle,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
              }
              OutlinedButton(
                onClick = { tzText = deviceTimezoneOffset().toString() },
                modifier = Modifier.testTag("device_tz_button"),
              ) {
                Text(strings.useDeviceTimezone, style = MaterialTheme.typography.labelMedium)
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = latText,
                onValueChange = { latText = it },
                label = { Text(strings.latitudeLabel) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f).testTag("lat_input"),
              )
              OutlinedTextField(
                value = lonText,
                onValueChange = { lonText = it },
                label = { Text(strings.longitudeLabel) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f).testTag("lon_input"),
              )
              OutlinedTextField(
                value = tzText,
                onValueChange = { tzText = it },
                label = { Text(strings.timezoneLabel) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(0.9f).testTag("tz_input"),
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val parsedLat = latText.toDoubleOrNull()
            val parsedLon = lonText.toDoubleOrNull()
            val parsedTz = tzText.toDoubleOrNull()
            val canApply = parsedLat != null && parsedLon != null && parsedTz != null

            Button(
              onClick = {
                if (parsedLat != null && parsedLon != null && parsedTz != null) {
                  onApplyManualCoords(parsedLat, parsedLon, parsedTz)
                }
              },
              enabled = canApply,
              modifier = Modifier.align(Alignment.End).testTag("apply_coords_button"),
            ) {
              Text(strings.applyCoordinates)
            }
          }
        }
      }

      // Search & Region Filter
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text(strings.searchCitiesHint) },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth().testTag("city_search_input"),
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val regions =
            listOf(
              null to strings.allRegions,
              CityRegion.WEST to strings.regionWest,
              CityRegion.EAST to strings.regionEast,
              CityRegion.SOUTH to strings.regionSouth,
              CityRegion.GLOBAL to strings.regionGlobal,
            )
          regions.forEach { (region, label) ->
            FilterChip(
              selected = selectedRegion == region,
              onClick = { selectedRegion = region },
              label = { Text(label) },
              modifier = Modifier.testTag("region_chip_${region?.name?.lowercase() ?: "all"}"),
            )
          }
        }
      }

      // City Presets List
      items(filteredCities, key = { it.id }) { city ->
        val isSelected = state.settings.selectedCityId == city.id
        Card(
          modifier =
            Modifier.fillMaxWidth()
              .clickable { onSelectCity(city) }
              .testTag("city_item_${city.id}"),
          shape = MaterialTheme.shapes.medium,
          colors =
            CardDefaults.cardColors(
              containerColor =
                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.surface
            ),
          border =
            if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (isArabic) "${city.nameAr} · ${city.nameEn}" else "${city.nameEn} · ${city.nameAr}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "${city.latitude}, ${city.longitude}  (UTC${if (city.timezoneOffsetHours >= 0) "+" else ""}${city.timezoneOffsetHours})",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            if (isSelected) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Selected city",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}
