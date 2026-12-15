package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppLanguage
import com.example.model.ClosureWindow
import com.example.model.LocalStrings
import com.example.model.PrayerSettings
import com.example.model.ShopStatus
import com.example.ui.theme.LocalStatusColors

@Composable
fun HeroStatusCard(
  status: ShopStatus,
  todayWindows: List<ClosureWindow>,
  nowMillis: Long,
  tripArrivalMillis: Long?,
  settings: PrayerSettings,
  isFriday: Boolean,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val statusColors = LocalStatusColors.current
  val context = LocalContext.current
  val isArabic = settings.language == AppLanguage.AR

  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseAlpha by
    infiniteTransition.animateFloat(
      initialValue = 0.45f,
      targetValue = 1.0f,
      animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
      label = "pulseAlpha",
    )

  val (badgeBg, badgeFg, statusTitle, statusSub, statusIcon) =
    when (status) {
      is ShopStatus.Open -> {
        val next = status.nextClosure
        val sub =
          if (next != null) {
            val pName = strings.prayerName(next.prayer, next.isFridayDhuhr, isArabic)
            val tStr = formatClockTime(context, next.windowStartMillis, settings.timezoneOffsetHours)
            strings.nextClosure(pName, tStr)
          } else {
            strings.noMoreClosuresToday
          }
        Tuple5(
          Color(0xFF47E093).copy(alpha = 0.22f),
          Color(0xFF9DF7C6),
          strings.likelyOpen,
          sub,
          Icons.Rounded.CheckCircle,
        )
      }
      is ShopStatus.ClosingSoon -> {
        val pName = strings.prayerName(status.nextClosure.prayer, status.nextClosure.isFridayDhuhr, isArabic)
        val tStr = formatClockTime(context, status.nextClosure.windowStartMillis, settings.timezoneOffsetHours)
        Tuple5(
          Color(0xFFFFC14D).copy(alpha = 0.25f),
          Color(0xFFFFDF99),
          strings.closingSoon,
          strings.closesIn(pName, tStr, status.minutesUntilClose),
          Icons.Rounded.AccessTimeFilled,
        )
      }
      is ShopStatus.Closed -> {
        val pName = strings.prayerName(status.currentClosure.prayer, status.currentClosure.isFridayDhuhr, isArabic)
        val tStr = formatClockTime(context, status.currentClosure.windowEndMillis, settings.timezoneOffsetHours)
        Tuple5(
          Color(0xFFFF6E66).copy(alpha = 0.26f),
          Color(0xFFFFB5B0),
          "${strings.likelyClosed} · $pName",
          strings.reopensAround(tStr, status.minutesUntilReopen),
          Icons.Rounded.LockClock,
        )
      }
    }

  Card(
    modifier = modifier.fillMaxWidth().testTag("hero_status_card"),
    shape = MaterialTheme.shapes.large,
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      // Generated architectural oasis artwork
      Image(
        painter = painterResource(id = R.drawable.img_hero_oasis_1797325554850),
        contentDescription = stringResource(id = R.string.cd_hero_banner),
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize().alpha(0.38f),
      )

      // Rich emerald gradient scrim ensuring crisp legibility
      Box(
        modifier =
          Modifier.matchParentSize()
            .background(
              Brush.horizontalGradient(
                colors =
                  listOf(
                    statusColors.heroStart.copy(alpha = 0.96f),
                    statusColors.heroStart.copy(alpha = 0.88f),
                    statusColors.heroEnd.copy(alpha = 0.72f),
                  )
              )
            )
      )

      Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = badgeBg,
            shape = RoundedCornerShape(50),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier.size(8.dp)
                    .clip(CircleShape)
                    .background(badgeFg.copy(alpha = pulseAlpha))
              )
              Spacer(modifier = Modifier.width(8.dp))
              Icon(
                imageVector = statusIcon,
                contentDescription = null,
                tint = badgeFg,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = formatClockTime(context, nowMillis, settings.timezoneOffsetHours),
                style = MaterialTheme.typography.labelLarge,
                color = badgeFg,
              )
            }
          }

          if (isFriday) {
            Surface(
              color = Color(0xFFE2B765).copy(alpha = 0.22f),
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = strings.jumuahTag,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFFE1A8),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = statusTitle,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = statusSub,
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.88f),
        )

        if (settings.ignoreFajrInShopStatus) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = strings.fajrIgnoredNote,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.68f),
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
          text = strings.timelineTitle,
          style = MaterialTheme.typography.labelSmall,
          color = Color.White.copy(alpha = 0.72f),
        )
        Spacer(modifier = Modifier.height(4.dp))

        TimelineBar(
          windows = todayWindows,
          nowMillis = nowMillis,
          timezoneOffsetHours = settings.timezoneOffsetHours,
          tripArrivalMillis = tripArrivalMillis,
          ignoreFajr = settings.ignoreFajrInShopStatus,
          trackColor = Color.White.copy(alpha = 0.16f),
          closureColor = Color(0xFFFF8A80).copy(alpha = 0.78f),
          activeClosureColor = Color(0xFFFF5252),
          nowMarkerColor = Color(0xFF8CFFC7),
          tripMarkerColor = Color(0xFFFFD166),
          labelColor = Color.White.copy(alpha = 0.70f),
        )
      }
    }
  }
}

private data class Tuple5<A, B, C, D, E>(
  val first: A,
  val second: B,
  val third: C,
  val fourth: D,
  val fifth: E,
)
