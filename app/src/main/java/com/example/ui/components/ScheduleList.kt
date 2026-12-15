package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.ClosureWindow
import com.example.model.LocalStrings
import com.example.model.PrayerSettings
import com.example.model.PrayerType
import com.example.model.ShopStatus
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalStatusColors

@Composable
fun ScheduleSection(
  windows: List<ClosureWindow>,
  shopStatus: ShopStatus,
  nowMillis: Long,
  settings: PrayerSettings,
  isFriday: Boolean,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val nextPrayer =
    when (shopStatus) {
      is ShopStatus.Open -> shopStatus.nextClosure?.prayer
      is ShopStatus.ClosingSoon -> shopStatus.nextClosure.prayer
      is ShopStatus.Closed -> null
    }
  val activePrayer = (shopStatus as? ShopStatus.Closed)?.currentClosure?.prayer

  Column(modifier = modifier.fillMaxWidth().testTag("schedule_section")) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = strings.dailyScheduleTitle,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      if (isFriday) {
        Text(
          text = strings.fridayBanner,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.secondary,
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      windows.forEach { window ->
        val isActive = window.prayer == activePrayer
        val isNext = window.prayer == nextPrayer
        val isPast = nowMillis >= window.windowEndMillis
        SchedulePrayerCard(
          window = window,
          settings = settings,
          isActive = isActive,
          isNext = isNext,
          isPast = isPast,
        )
      }
    }
  }
}

@Composable
private fun SchedulePrayerCard(
  window: ClosureWindow,
  settings: PrayerSettings,
  isActive: Boolean,
  isNext: Boolean,
  isPast: Boolean,
) {
  val strings = LocalStrings.current
  val statusColors = LocalStatusColors.current
  val context = LocalContext.current
  val isArabic = settings.language == AppLanguage.AR

  val border =
    when {
      isActive -> BorderStroke(1.5.dp, statusColors.closedContent)
      isNext -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
      else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

  val containerColor =
    when {
      isActive -> statusColors.closedContainer.copy(alpha = 0.45f)
      isNext -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
      else -> MaterialTheme.colorScheme.surface
    }

  val startStr = formatClockTime(context, window.windowStartMillis, settings.timezoneOffsetHours)
  val endStr = formatClockTime(context, window.windowEndMillis, settings.timezoneOffsetHours)
  val adhanStr = formatClockTime(context, window.adhanMillis, settings.timezoneOffsetHours)
  val prayerName = strings.prayerName(window.prayer, window.isFridayDhuhr, isArabic)

  Card(
    modifier =
      Modifier.fillMaxWidth()
        .alpha(if (isPast && !isActive) 0.65f else 1f)
        .testTag("prayer_row_${window.prayer.name.lowercase()}"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = border,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(CircleShape)
              .background(
                if (isActive) statusColors.closedContainer
                else MaterialTheme.colorScheme.surfaceVariant
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = iconForPrayer(window.prayer),
            contentDescription = null,
            tint =
              if (isActive) statusColors.closedContent
              else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = prayerName,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            if (isActive) {
              StatusPill(text = strings.activeNowTag, bg = statusColors.closedContent, fg = MaterialTheme.colorScheme.onPrimary)
            } else if (isNext) {
              StatusPill(
                text = strings.nextUpTag,
                bg = MaterialTheme.colorScheme.primary,
                fg = MaterialTheme.colorScheme.onPrimary,
              )
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${strings.adhanLabel} $adhanStr",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = strings.closedRangeLabel(startStr, endStr),
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = if (isActive) statusColors.closedContent else MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "${window.totalMinutes} ${strings.minutesUnit}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun StatusPill(text: String, bg: androidx.compose.ui.graphics.Color, fg: androidx.compose.ui.graphics.Color) {
  Surface(color = bg, shape = RoundedCornerShape(6.dp)) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = fg,
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
    )
  }
}

private fun iconForPrayer(prayer: PrayerType): ImageVector =
  when (prayer) {
    PrayerType.FAJR -> Icons.Rounded.WbTwilight
    PrayerType.DHUHR -> Icons.Rounded.LightMode
    PrayerType.ASR -> Icons.Rounded.WbSunny
    PrayerType.MAGHRIB -> Icons.Rounded.NightsStay
    PrayerType.ISHA -> Icons.Rounded.Bedtime
  }
