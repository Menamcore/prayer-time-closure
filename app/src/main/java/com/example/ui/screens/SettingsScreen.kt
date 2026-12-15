package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.AsrRule
import com.example.model.CalculationMethod
import com.example.model.LocalStrings
import com.example.model.PrayerType
import com.example.ui.PrayerUiState
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  state: PrayerUiState,
  onSelectMethod: (CalculationMethod) -> Unit,
  onSelectAsrRule: (AsrRule) -> Unit,
  onAnglesChange: (Double, Double, Int) -> Unit,
  onPreBufferChange: (Int) -> Unit,
  onPostBufferChange: (Int) -> Unit,
  onIqamaChange: (PrayerType, Int) -> Unit,
  onDurationChange: (PrayerType, Int) -> Unit,
  onFridayJumuahChange: (Int) -> Unit,
  onIgnoreFajrChange: (Boolean) -> Unit,
  onResetDefaults: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val settings = state.settings
  var showResetDialog by remember { mutableStateOf(false) }

  var fajrAngleText by remember { mutableStateOf(settings.fajrAngle.toString()) }
  var ishaAngleText by remember { mutableStateOf(settings.ishaAngle.toString()) }
  var ishaMinText by remember { mutableStateOf(settings.ishaMinAfterMaghrib.toString()) }

  LaunchedEffect(settings.fajrAngle, settings.ishaAngle, settings.ishaMinAfterMaghrib) {
    fajrAngleText = settings.fajrAngle.toString()
    ishaAngleText = settings.ishaAngle.toString()
    ishaMinText = settings.ishaMinAfterMaghrib.toString()
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Calculation Method & Asr Rule
      item {
        Card(
          modifier = Modifier.fillMaxWidth().testTag("method_settings_card"),
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = strings.calcMethodTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            val methodLabels =
              listOf(
                CalculationMethod.MWL to strings.methodMwl,
                CalculationMethod.EGYPT to strings.methodEgypt,
                CalculationMethod.UMM_AL_QURA to strings.methodUmm,
                CalculationMethod.KARACHI to strings.methodKarachi,
                CalculationMethod.ISNA to strings.methodIsna,
                CalculationMethod.CUSTOM to strings.methodCustom,
              )

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              methodLabels.forEach { (method, label) ->
                FilterChip(
                  selected = settings.method == method,
                  onClick = { onSelectMethod(method) },
                  label = { Text(label) },
                  modifier = Modifier.testTag("method_chip_${method.id}"),
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = strings.asrRuleTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FilterChip(
                selected = settings.asrRule == AsrRule.STANDARD,
                onClick = { onSelectAsrRule(AsrRule.STANDARD) },
                label = { Text(strings.asrStandard) },
                modifier = Modifier.testTag("asr_standard_chip"),
              )
              FilterChip(
                selected = settings.asrRule == AsrRule.HANAFI,
                onClick = { onSelectAsrRule(AsrRule.HANAFI) },
                label = { Text(strings.asrHanafi) },
                modifier = Modifier.testTag("asr_hanafi_chip"),
              )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
              text = strings.anglesTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = fajrAngleText,
                onValueChange = { raw ->
                  fajrAngleText = raw
                  raw.toDoubleOrNull()?.let { fa ->
                    onAnglesChange(fa, settings.ishaAngle, settings.ishaMinAfterMaghrib)
                  }
                },
                label = { Text(strings.fajrAngleLabel) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f).testTag("fajr_angle_input"),
              )
              OutlinedTextField(
                value = ishaAngleText,
                onValueChange = { raw ->
                  ishaAngleText = raw
                  raw.toDoubleOrNull()?.let { ia ->
                    onAnglesChange(settings.fajrAngle, ia, settings.ishaMinAfterMaghrib)
                  }
                },
                label = { Text(strings.ishaAngleLabel) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f).testTag("isha_angle_input"),
              )
              OutlinedTextField(
                value = ishaMinText,
                onValueChange = { raw ->
                  ishaMinText = raw
                  raw.toIntOrNull()?.let { im ->
                    onAnglesChange(settings.fajrAngle, settings.ishaAngle, im)
                  }
                },
                label = { Text(strings.ishaMaghribMinLabel) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f).testTag("isha_min_input"),
              )
            }
          }
        }
      }

      // Closure Windows Tuning
      item {
        Card(
          modifier = Modifier.fillMaxWidth().testTag("closure_tuning_card"),
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = strings.closureTuningTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            StepperSettingRow(
              label = strings.preAdhanBufferLabel,
              value = settings.preAdhanBufferMinutes,
              unit = strings.minutesUnit,
              onDecrement = { onPreBufferChange((settings.preAdhanBufferMinutes - 1).coerceAtLeast(0)) },
              onIncrement = { onPreBufferChange((settings.preAdhanBufferMinutes + 1).coerceAtMost(30)) },
              tagPrefix = "pre_buffer",
            )
            StepperSettingRow(
              label = strings.postPrayerBufferLabel,
              value = settings.postPrayerBufferMinutes,
              unit = strings.minutesUnit,
              onDecrement = { onPostBufferChange((settings.postPrayerBufferMinutes - 1).coerceAtLeast(0)) },
              onIncrement = { onPostBufferChange((settings.postPrayerBufferMinutes + 1).coerceAtMost(30)) },
              tagPrefix = "post_buffer",
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(strings.retailIgnoreFajrTitle, style = MaterialTheme.typography.titleSmall)
                Text(
                  strings.retailIgnoreFajrSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = settings.ignoreFajrInShopStatus,
                onCheckedChange = onIgnoreFajrChange,
                modifier = Modifier.testTag("ignore_fajr_switch"),
              )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            Text(
              text = strings.iqamaWaitHeader,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            PrayerType.entries.forEach { p ->
              val current = settings.iqamaFor(p)
              StepperSettingRow(
                label = strings.prayerName(p),
                value = current,
                unit = strings.minutesUnit,
                onDecrement = { onIqamaChange(p, (current - 1).coerceAtLeast(0)) },
                onIncrement = { onIqamaChange(p, (current + 1).coerceAtMost(60)) },
                tagPrefix = "iqama_${p.name.lowercase()}",
              )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            Text(
              text = strings.prayerLengthHeader,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            PrayerType.entries.forEach { p ->
              val current = settings.durationFor(p)
              StepperSettingRow(
                label = strings.prayerName(p),
                value = current,
                unit = strings.minutesUnit,
                onDecrement = { onDurationChange(p, (current - 1).coerceAtLeast(1)) },
                onIncrement = { onDurationChange(p, (current + 1).coerceAtMost(60)) },
                tagPrefix = "dur_${p.name.lowercase()}",
              )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            StepperSettingRow(
              label = strings.fridayJumuahLabel,
              subtitle = strings.fridayJumuahHint,
              value = settings.fridayJumuahMinutes,
              unit = strings.minutesUnit,
              onDecrement = { onFridayJumuahChange((settings.fridayJumuahMinutes - 5).coerceAtLeast(15)) },
              onIncrement = { onFridayJumuahChange((settings.fridayJumuahMinutes + 5).coerceAtMost(120)) },
              tagPrefix = "friday_jumuah",
            )
          }
        }
      }

      // Reset Defaults Button
      item {
        OutlinedButton(
          onClick = { showResetDialog = true },
          modifier = Modifier.fillMaxWidth().testTag("reset_defaults_button"),
        ) {
          Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(strings.resetDefaults)
        }
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text(strings.resetConfirmTitle) },
      text = { Text(strings.resetConfirmBody) },
      confirmButton = {
        TextButton(
          onClick = {
            onResetDefaults()
            showResetDialog = false
          },
          modifier = Modifier.testTag("confirm_reset_button"),
        ) {
          Text(strings.confirm)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) { Text(strings.cancel) }
      },
    )
  }
}

@Composable
private fun StepperSettingRow(
  label: String,
  value: Int,
  unit: String,
  onDecrement: () -> Unit,
  onIncrement: () -> Unit,
  tagPrefix: String,
  subtitle: String? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(text = label, style = MaterialTheme.typography.bodyMedium)
      if (subtitle != null) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      FilledTonalIconButton(
        onClick = onDecrement,
        modifier = Modifier.size(34.dp).minimumInteractiveComponentSize().testTag("${tagPrefix}_minus"),
      ) {
        Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", modifier = Modifier.size(16.dp))
      }
      Text(
        text = "$value $unit",
        fontFamily = JetBrainsMonoFamily,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(horizontal = 10.dp),
      )
      FilledTonalIconButton(
        onClick = onIncrement,
        modifier = Modifier.size(34.dp).minimumInteractiveComponentSize().testTag("${tagPrefix}_plus"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Increase $label", modifier = Modifier.size(16.dp))
      }
    }
  }
}
