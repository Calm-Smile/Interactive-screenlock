package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WatchLater
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CompanionGender
import com.example.data.model.UserSettings
import com.example.data.model.WallpaperMode
import com.example.data.model.WeatherEffect
import com.example.util.LocalSukoonStrings

@Composable
fun AtmospheresScreen(
    settings: UserSettings,
    onSelectWallpaper: (WallpaperMode) -> Unit,
    onSelectCompanionGender: (CompanionGender) -> Unit,
    onPreviewLive: (WallpaperMode) -> Unit,
    onSelectWeather: (WeatherEffect) -> Unit,
    onKoiCountChange: (Int) -> Unit,
    onGrassDensityChange: (Int) -> Unit,
    onDimScrimChange: (Float) -> Unit,
    onToggleOverlayWidgets: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalSukoonStrings.current
    val isPreview = LocalInspectionMode.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = strings.atmospheresTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = strings.atmospheresSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(WallpaperMode.entries) { mode ->
            val isActive = settings.activeWallpaper == mode
            val imageRes = when (mode) {
                WallpaperMode.KOI_POND -> R.drawable.img_koi_preview_1798634130409
                WallpaperMode.GRASS_FIELD -> R.drawable.img_grass_preview_1798634131288
                WallpaperMode.AI_COMPANION -> R.drawable.img_ai_preview_1798634144521
                else -> null
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isActive) 1.5.dp else 1.dp,
                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .clickable { onSelectWallpaper(mode) }
                    .testTag("style_card_${mode.id}")
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 8.8f)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    ) {
                        if (imageRes != null) {
                            AsyncImage(
                                model = imageRes,
                                contentDescription = strings.wallpaperName(mode),
                                placeholder = if (isPreview) painterResource(imageRes) else null,
                                error = if (isPreview) painterResource(imageRes) else null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else if (mode == WallpaperMode.GESTURE_COMPANION) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = R.drawable.img_companion_female_1798649872910,
                                    contentDescription = strings.companionFemaleName,
                                    placeholder = if (isPreview) painterResource(R.drawable.img_companion_female_1798649872910) else null,
                                    error = if (isPreview) painterResource(R.drawable.img_companion_female_1798649872910) else null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.weight(1f).fillMaxSize()
                                )
                                AsyncImage(
                                    model = R.drawable.img_companion_male_1798649873690,
                                    contentDescription = strings.companionMaleName,
                                    placeholder = if (isPreview) painterResource(R.drawable.img_companion_male_1798649873690) else null,
                                    error = if (isPreview) painterResource(R.drawable.img_companion_male_1798649873690) else null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.weight(1f).fillMaxSize()
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        when (mode) {
                                            WallpaperMode.WALL_WATCH -> Brush.radialGradient(
                                                listOf(Color(0xFF1A2842), Color(0xFF0A0F1A), Color(0xFF04060A))
                                            )
                                            else -> Brush.linearGradient(
                                                listOf(Color(0xFF07111C), Color(0xFF143538), Color(0xFF282012))
                                            )
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (mode) {
                                        WallpaperMode.WALL_WATCH -> Icons.Rounded.WatchLater
                                        else -> Icons.Rounded.AutoAwesome
                                    },
                                    contentDescription = null,
                                    tint = when (mode) {
                                        WallpaperMode.WALL_WATCH -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.secondary
                                    },
                                    modifier = Modifier.size(54.dp)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(listOf(Color.Transparent, Color(0x9906090F)))
                                )
                        )
                        if (isActive) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        strings.activeBadge,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = strings.wallpaperName(mode),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.wallpaperDesc(mode),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (mode == WallpaperMode.GESTURE_COMPANION) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CompanionGender.entries.forEach { g ->
                                    FilterChip(
                                        selected = settings.companionGender == g,
                                        onClick = { onSelectCompanionGender(g) },
                                        label = {
                                            Text(strings.companionGenderLabel(g), style = MaterialTheme.typography.labelMedium)
                                        },
                                        modifier = Modifier.testTag("style_gender_${g.id}")
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onPreviewLive(mode) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (isActive) Color.Black else MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.weight(1f).testTag("preview_style_${mode.id}")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.previewLive, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // Weather Effect Selector for AI Companion
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.weatherEffectLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WeatherEffect.entries.forEach { effect ->
                            FilterChip(
                                selected = settings.weatherEffect == effect,
                                onClick = { onSelectWeather(effect) },
                                label = {
                                    Text(strings.weatherName(effect), style = MaterialTheme.typography.labelMedium)
                                },
                                modifier = Modifier.testTag("weather_chip_${effect.id}")
                            )
                        }
                    }
                }
            }
        }

        // Interactive Fine-Tuning Sliders
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.showWidgetsOverlay,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Switch(
                            checked = settings.showWidgetsOnLiveWall,
                            onCheckedChange = onToggleOverlayWidgets,
                            modifier = Modifier.testTag("toggle_live_widgets")
                        )
                    }

                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.koiCountLabel, style = MaterialTheme.typography.bodyMedium)
                            Text("${settings.koiCount}", color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = settings.koiCount.toFloat(),
                            onValueChange = { onKoiCountChange(it.toInt()) },
                            valueRange = 4f..14f
                        )
                    }

                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.grassDensityLabel, style = MaterialTheme.typography.bodyMedium)
                            Text("${settings.grassDensity}", color = MaterialTheme.colorScheme.secondary)
                        }
                        Slider(
                            value = settings.grassDensity.toFloat(),
                            onValueChange = { onGrassDensityChange(it.toInt()) },
                            valueRange = 48f..150f
                        )
                    }

                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.dimScrimLabel, style = MaterialTheme.typography.bodyMedium)
                            Text("${(settings.wallpaperDim * 100).toInt()}%", color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = settings.wallpaperDim,
                            onValueChange = onDimScrimChange,
                            valueRange = 0f..0.7f
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
