package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.PrayerTimeCalculator
import com.example.model.AppLanguage
import com.example.model.LocalStrings
import com.example.model.PrayerSettings
import com.example.model.TripEvaluation
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalStatusColors
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TripCheckerCard(
  settings: PrayerSettings,
  evaluation: TripEvaluation?,
  nowMillis: Long,
  onTravelMinutesChange: (Int) -> Unit,
  onCustomDepartureChange: (Int?, Int?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val statusColors = LocalStatusColors.current
  val context = LocalContext.current
  val isArabic = settings.language == AppLanguage.AR

  var showTimePicker by remember { mutableStateOf(false) }

  Card(
    modifier = modifier.fillMaxWidth().testTag("trip_checker_card"),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.DirectionsCar,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.tripPlannerTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }

        // Stepper for travel minutes
        Row(verticalAlignment = Alignment.CenterVertically) {
          FilledTonalIconButton(
            onClick = { onTravelMinutesChange((settings.travelMinutes - 5).coerceAtLeast(0)) },
            modifier = Modifier.size(36.dp).minimumInteractiveComponentSize().testTag("travel_minus_btn"),
          ) {
            Icon(Icons.Rounded.Remove, contentDescription = "Decrease travel minutes", modifier = Modifier.size(18.dp))
          }
          Text(
            text = "${settings.travelMinutes} ${strings.minutesUnit}",
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(horizontal = 10.dp),
          )
          FilledTonalIconButton(
            onClick = { onTravelMinutesChange((settings.travelMinutes + 5).coerceAtMost(360)) },
            modifier = Modifier.size(36.dp).minimumInteractiveComponentSize().testTag("travel_plus_btn"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = "Increase travel minutes", modifier = Modifier.size(18.dp))
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Quick duration chips
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        listOf(5, 10, 15, 30, 45, 60).forEach { mins ->
          FilterChip(
            selected = settings.travelMinutes == mins,
            onClick = { onTravelMinutesChange(mins) },
            label = { Text("$mins ${strings.minutesUnit}") },
            modifier = Modifier.testTag("travel_chip_$mins"),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Departure selector row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val isLeaveNow = settings.customDepartureHour == null || settings.customDepartureMinute == null
        FilterChip(
          selected = isLeaveNow,
          onClick = { onCustomDepartureChange(null, null) },
          label = { Text(strings.leaveNow) },
          modifier = Modifier.testTag("leave_now_chip"),
        )

        val pickedTimeLabel =
          if (!isLeaveNow) {
            val formatted =
              formatTimeOfDay(
                context,
                settings.customDepartureHour ?: 0,
                settings.customDepartureMinute ?: 0,
              )
            if (evaluation?.departureIsTomorrow == true) "$formatted · ${strings.tomorrowTag}" else formatted
          } else {
            strings.pickDeparture
          }

        FilterChip(
          selected = !isLeaveNow,
          onClick = { showTimePicker = true },
          leadingIcon = {
            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
          },
          label = { Text(pickedTimeLabel) },
          modifier = Modifier.testTag("pick_departure_chip"),
        )
      }

      if (evaluation != null) {
        Spacer(modifier = Modifier.height(14.dp))
        val arrivalTimeStr = formatClockTime(context, evaluation.arrivalMillis, settings.timezoneOffsetHours)
        val arrivalDisplay =
          if (evaluation.arrivalIsTomorrow) "$arrivalTimeStr (${strings.tomorrowTag})" else arrivalTimeStr

        AnimatedContent(targetState = evaluation.hitsClosure != null, label = "tripVerdict") { isHit ->
          if (isHit && evaluation.hitsClosure != null) {
            val hit = evaluation.hitsClosure
            val prayerName = strings.prayerName(hit.prayer, hit.isFridayDhuhr, isArabic)
            val reopenStr = formatClockTime(context, hit.windowEndMillis, settings.timezoneOffsetHours)
            val advice =
              if (evaluation.suggestedDepartureMillis != null) {
                val leaveStr =
                  formatClockTime(context, evaluation.suggestedDepartureMillis, settings.timezoneOffsetHours)
                strings.suggestLeaveAt(leaveStr, reopenStr)
              } else {
                strings.suggestLeaveNowBeforeReopen(reopenStr)
              }

            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(statusColors.closedContainer)
                  .padding(14.dp)
            ) {
              Row(verticalAlignment = Alignment.Top) {
                Icon(
                  imageVector = Icons.Rounded.WarningAmber,
                  contentDescription = null,
                  tint = statusColors.closedContent,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = strings.arriveClosed(arrivalDisplay, prayerName),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = statusColors.closedContent,
                  )
                  Spacer(modifier = Modifier.height(3.dp))
                  Text(
                    text = advice,
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColors.closedContent.copy(alpha = 0.9f),
                  )
                }
              }
            }
          } else {
            val detail =
              if (evaluation.nextClosureAfterArrival != null && evaluation.minutesOpenAfterArrival != null) {
                val next = evaluation.nextClosureAfterArrival
                val pName = strings.prayerName(next.prayer, next.isFridayDhuhr, isArabic)
                val closeStr = formatClockTime(context, next.windowStartMillis, settings.timezoneOffsetHours)
                strings.arriveOpenDetail(evaluation.minutesOpenAfterArrival, pName, closeStr)
              } else {
                strings.arriveOpenNoNext(arrivalDisplay)
              }

            Surface(
              color = statusColors.openContainer,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                Icon(
                  imageVector = Icons.Rounded.EventAvailable,
                  contentDescription = null,
                  tint = statusColors.openContent,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = strings.arriveOpen(arrivalDisplay),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = statusColors.openContent,
                  )
                  Spacer(modifier = Modifier.height(3.dp))
                  Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColors.openContent.copy(alpha = 0.9f),
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (showTimePicker) {
    val cal = PrayerTimeCalculator.localCalendarAt(nowMillis, settings)
    val initialH = settings.customDepartureHour ?: cal.get(Calendar.HOUR_OF_DAY)
    val initialM = settings.customDepartureMinute ?: cal.get(Calendar.MINUTE)
    val pickerState = rememberTimePickerState(initialHour = initialH, initialMinute = initialM)

    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      title = { Text(strings.pickDeparture) },
      text = { TimePicker(state = pickerState) },
      confirmButton = {
        TextButton(
          onClick = {
            onCustomDepartureChange(pickerState.hour, pickerState.minute)
            showTimePicker = false
          },
          modifier = Modifier.testTag("confirm_departure_time"),
        ) {
          Text(strings.applyCoordinates.split(" ").first())
        }
      },
      dismissButton = {
        Row {
          if (settings.customDepartureHour != null) {
            TextButton(
              onClick = {
                onCustomDepartureChange(null, null)
                showTimePicker = false
              }
            ) {
              Text(strings.clearTime)
            }
          }
          TextButton(onClick = { showTimePicker = false }) { Text(strings.cancel) }
        }
      },
    )
  }
}
