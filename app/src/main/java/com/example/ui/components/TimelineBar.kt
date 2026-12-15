package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.PrayerTimeCalculator
import com.example.model.ClosureWindow
import com.example.model.PrayerType
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Calendar

@Composable
fun TimelineBar(
  windows: List<ClosureWindow>,
  nowMillis: Long,
  timezoneOffsetHours: Double,
  tripArrivalMillis: Long?,
  ignoreFajr: Boolean,
  trackColor: Color,
  closureColor: Color,
  activeClosureColor: Color,
  nowMarkerColor: Color,
  tripMarkerColor: Color,
  labelColor: Color,
  modifier: Modifier = Modifier,
) {
  val tz = PrayerTimeCalculator.timeZoneForOffset(timezoneOffsetHours)
  val dayStart =
    Calendar.getInstance(tz).apply {
      timeInMillis = nowMillis
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
  val dayMs = 86_400_000.0

  Column(modifier = modifier.fillMaxWidth()) {
    Canvas(modifier = Modifier.fillMaxWidth().height(28.dp)) {
      val barTop = 8.dp.toPx()
      val barHeight = 12.dp.toPx()
      val radius = CornerRadius(barHeight / 2f, barHeight / 2f)

      // Base 24h track
      drawRoundRect(
        color = trackColor,
        topLeft = Offset(0f, barTop),
        size = Size(size.width, barHeight),
        cornerRadius = radius,
      )

      // Closure segments
      windows.forEach { w ->
        val startFrac = ((w.windowStartMillis - dayStart) / dayMs).toFloat().coerceIn(0f, 1f)
        val endFrac = ((w.windowEndMillis - dayStart) / dayMs).toFloat().coerceIn(0f, 1f)
        if (endFrac > startFrac) {
          val x = startFrac * size.width
          val wPx = ((endFrac - startFrac) * size.width).coerceAtLeast(3.dp.toPx())
          val isActive = nowMillis >= w.windowStartMillis && nowMillis < w.windowEndMillis
          val alpha = if (ignoreFajr && w.prayer == PrayerType.FAJR) 0.35f else 1f
          drawRoundRect(
            color = (if (isActive) activeClosureColor else closureColor).copy(alpha = alpha),
            topLeft = Offset(x, barTop),
            size = Size(wPx, barHeight),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
          )
        }
      }

      // Trip arrival marker (gold downward triangle above track)
      if (tripArrivalMillis != null) {
        val arrFrac = ((tripArrivalMillis - dayStart) / dayMs).toFloat()
        if (arrFrac in 0f..1f) {
          val ax = arrFrac * size.width
          val tri =
            Path().apply {
              moveTo(ax, barTop - 1.dp.toPx())
              lineTo(ax - 4.5.dp.toPx(), barTop - 7.dp.toPx())
              lineTo(ax + 4.5.dp.toPx(), barTop - 7.dp.toPx())
              close()
            }
          drawPath(tri, color = tripMarkerColor)
        }
      }

      // Current time needle
      val nowFrac = ((nowMillis - dayStart) / dayMs).toFloat().coerceIn(0f, 1f)
      val nx = nowFrac * size.width
      drawLine(
        color = nowMarkerColor,
        start = Offset(nx, barTop - 3.dp.toPx()),
        end = Offset(nx, barTop + barHeight + 3.dp.toPx()),
        strokeWidth = 2.5.dp.toPx(),
      )
      drawCircle(
        color = nowMarkerColor,
        radius = 3.5.dp.toPx(),
        center = Offset(nx, barTop + barHeight / 2f),
      )
    }

    Spacer(modifier = Modifier.height(2.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      listOf("00:00", "06:00", "12:00", "18:00", "24:00").forEach { tick ->
        Text(
          text = tick,
          fontFamily = JetBrainsMonoFamily,
          fontSize = 10.sp,
          color = labelColor,
        )
      }
    }
  }
}
