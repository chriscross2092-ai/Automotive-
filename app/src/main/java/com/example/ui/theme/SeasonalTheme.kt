package com.example.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import java.util.Calendar

enum class GarageSeason {
  WINTER_HOLIDAYS,
  WINTER,
  SPRING,
  SUMMER,
  AUTUMN,
}

data class SeasonalCarTheme(
  val season: GarageSeason,
  val badgeLabel: String,
  val greetingTitle: String,
  @DrawableRes val backdropRes: Int,
  @DrawableRes val heroBannerRes: Int,
  val hasSnowfall: Boolean,
  val lightTopOverlay: Color,
  val lightBottomOverlay: Color,
  val darkTopOverlay: Color,
  val darkBottomOverlay: Color,
)

fun currentSeasonalCarTheme(calendar: Calendar = Calendar.getInstance()): SeasonalCarTheme {
  val month = calendar.get(Calendar.MONTH)
  val day = calendar.get(Calendar.DAY_OF_MONTH)
  val season =
    when {
      month == Calendar.DECEMBER || (month == Calendar.JANUARY && day <= 7) ->
        GarageSeason.WINTER_HOLIDAYS
      month == Calendar.JANUARY || month == Calendar.FEBRUARY -> GarageSeason.WINTER
      month in Calendar.MARCH..Calendar.MAY -> GarageSeason.SPRING
      month in Calendar.JUNE..Calendar.AUGUST -> GarageSeason.SUMMER
      else -> GarageSeason.AUTUMN
    }

  return when (season) {
    GarageSeason.WINTER_HOLIDAYS ->
      SeasonalCarTheme(
        season = season,
        badgeLabel = "HOLIDAY GARAGE • WINTER EDITION",
        greetingTitle = "Winter Holiday Auto & Tire Deals",
        backdropRes = R.drawable.img_seasonal_winter_cars_1796890169701,
        heroBannerRes = R.drawable.img_holiday_garage_banner_1796890169768,
        hasSnowfall = true,
        lightTopOverlay = Color(0xC8EBF3FF),
        lightBottomOverlay = Color(0xD8DCEAFD),
        darkTopOverlay = Color(0xA60E2747),
        darkBottomOverlay = Color(0xBD123052),
      )
    GarageSeason.WINTER ->
      SeasonalCarTheme(
        season = season,
        badgeLabel = "WINTER GARAGE • ALL-SEASON READY",
        greetingTitle = "Cold-Weather Parts & Winter Tires",
        backdropRes = R.drawable.img_seasonal_winter_cars_1796890169701,
        heroBannerRes = R.drawable.img_holiday_garage_banner_1796890169768,
        hasSnowfall = true,
        lightTopOverlay = Color(0xC8EAF2FF),
        lightBottomOverlay = Color(0xD8D7E7FA),
        darkTopOverlay = Color(0xA6102644),
        darkBottomOverlay = Color(0xBD153257),
      )
    GarageSeason.SPRING ->
      SeasonalCarTheme(
        season = season,
        badgeLabel = "SPRING TUNE-UP • CRUISE SEASON",
        greetingTitle = "Spring Maintenance & Performance Picks",
        backdropRes = R.drawable.img_seasonal_winter_cars_1796890169701,
        heroBannerRes = R.drawable.img_hero_workshop,
        hasSnowfall = false,
        lightTopOverlay = Color(0xD0EDF9F4),
        lightBottomOverlay = Color(0xDDE0F0EC),
        darkTopOverlay = Color(0xAA102D3E),
        darkBottomOverlay = Color(0xC0123A46),
      )
    GarageSeason.SUMMER ->
      SeasonalCarTheme(
        season = season,
        badgeLabel = "SUMMER ROAD TRIP • GARAGE",
        greetingTitle = "Road-Trip Ready Parts & Tires",
        backdropRes = R.drawable.img_hero_workshop,
        heroBannerRes = R.drawable.img_hero_workshop,
        hasSnowfall = false,
        lightTopOverlay = Color(0xD0F5F4EE),
        lightBottomOverlay = Color(0xDDE4ECF7),
        darkTopOverlay = Color(0xA8182C4C),
        darkBottomOverlay = Color(0xC0203556),
      )
    GarageSeason.AUTUMN ->
      SeasonalCarTheme(
        season = season,
        badgeLabel = "AUTUMN DRIVE • PREP GARAGE",
        greetingTitle = "Fall Inspection & Brake Specials",
        backdropRes = R.drawable.img_hero_workshop,
        heroBannerRes = R.drawable.img_hero_workshop,
        hasSnowfall = false,
        lightTopOverlay = Color(0xD0FBF4EC),
        lightBottomOverlay = Color(0xDDECE8F4),
        darkTopOverlay = Color(0xAA242742),
        darkBottomOverlay = Color(0xC02E2C47),
      )
  }
}

private data class SnowFlakeSeed(
  val xFraction: Float,
  val yOffset: Float,
  val radiusPx: Float,
  val speedMultiplier: Float,
  val alpha: Float,
)

@Composable
fun SeasonalCarBackdrop(
  modifier: Modifier = Modifier,
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val seasonal = remember { currentSeasonalCarTheme() }
  val topScrim = if (darkTheme) seasonal.darkTopOverlay else seasonal.lightTopOverlay
  val bottomScrim = if (darkTheme) seasonal.darkBottomOverlay else seasonal.lightBottomOverlay

  Box(modifier = modifier.fillMaxSize()) {
    Image(
      painter = painterResource(id = seasonal.backdropRes),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(topScrim, bottomScrim)
            )
          )
    )
    if (seasonal.hasSnowfall) {
      SnowfallOverlay(
        flakeColor = if (darkTheme) Color.White else Color(0xFF93C5FD),
      )
    }
    content()
  }
}

@Composable
private fun SnowfallOverlay(
  flakeColor: Color,
) {
  val flakes = remember {
    listOf(
      SnowFlakeSeed(0.08f, 0.12f, 4.5f, 1.0f, 0.35f),
      SnowFlakeSeed(0.19f, 0.45f, 3.0f, 0.8f, 0.25f),
      SnowFlakeSeed(0.31f, 0.78f, 5.0f, 1.15f, 0.32f),
      SnowFlakeSeed(0.44f, 0.23f, 3.5f, 0.9f, 0.28f),
      SnowFlakeSeed(0.56f, 0.61f, 4.2f, 1.05f, 0.30f),
      SnowFlakeSeed(0.68f, 0.15f, 3.2f, 0.85f, 0.24f),
      SnowFlakeSeed(0.79f, 0.52f, 4.8f, 1.1f, 0.34f),
      SnowFlakeSeed(0.91f, 0.84f, 3.6f, 0.95f, 0.26f),
      SnowFlakeSeed(0.14f, 0.90f, 3.8f, 1.0f, 0.22f),
      SnowFlakeSeed(0.62f, 0.34f, 4.0f, 0.9f, 0.27f),
    )
  }
  val transition = rememberInfiniteTransition(label = "seasonal_snowfall")
  val progress by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 16000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "snow_progress",
    )

  Canvas(modifier = Modifier.fillMaxSize()) {
    flakes.forEach { flake ->
      val yFraction = (flake.yOffset + progress * flake.speedMultiplier) % 1f
      val xDrift = kotlin.math.sin((yFraction * Math.PI * 2).toFloat()) * 14f
      drawCircle(
        color = flakeColor.copy(alpha = flake.alpha),
        radius = flake.radiusPx,
        center = Offset(x = size.width * flake.xFraction + xDrift, y = size.height * yFraction),
      )
    }
  }
}
