package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WindPower
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LockWidgetEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AvailableWorldCities
import com.example.data.model.SystemTelemetry
import com.example.data.model.WeatherEffect
import com.example.data.model.WidgetType
import com.example.util.LocalSukoonStrings
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun FreeformWidgetCanvas(
    widgets: List<LockWidgetEntity>,
    language: AppLanguage,
    weather: WeatherEffect,
    telemetry: SystemTelemetry,
    editMode: Boolean,
    oledShiftEnabled: Boolean,
    onUpdateWidget: (LockWidgetEntity) -> Unit,
    onDeleteWidget: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val strings = LocalSukoonStrings.current

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    // Subtle OLED burn-in drift (max ±3dp) when enabled and not editing
    val driftX = if (oledShiftEnabled && !editMode) sin(nowMillis / 45000.0).toFloat() * 3f else 0f
    val driftY = if (oledShiftEnabled && !editMode) cos(nowMillis / 52000.0).toFloat() * 2.5f else 0f

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(driftX.roundToInt(), driftY.roundToInt()) }
    ) {
        val canvasW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val canvasH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

        // Subtle snap-grid dots during Smart Launcher Edit Mode
        if (editMode) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cols = 6
                val rows = 10
                for (c in 1 until cols) {
                    for (r in 1 until rows) {
                        drawCircle(
                            color = Color(0x33E6B86A),
                            radius = 3f,
                            center = Offset(size.width * c / cols, size.height * r / rows)
                        )
                    }
                }
            }
        }

        widgets.forEach { widget ->
            keyedWidgetItem(
                widget = widget,
                canvasW = canvasW,
                canvasH = canvasH,
                nowMillis = nowMillis,
                language = language,
                weather = weather,
                telemetry = telemetry,
                editMode = editMode,
                onUpdate = onUpdateWidget,
                onDelete = onDeleteWidget
            )
        }

        AnimatedVisibility(
            visible = editMode,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        ) {
            Surface(
                color = Color(0xCC0D131E),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.border(1.dp, Color(0x55E6B86A), RoundedCornerShape(24.dp))
            ) {
                Text(
                    text = strings.dragResizeHint,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun keyedWidgetItem(
    widget: LockWidgetEntity,
    canvasW: Float,
    canvasH: Float,
    nowMillis: Long,
    language: AppLanguage,
    weather: WeatherEffect,
    telemetry: SystemTelemetry,
    editMode: Boolean,
    onUpdate: (LockWidgetEntity) -> Unit,
    onDelete: (Int) -> Unit
) {
    val density = LocalDensity.current
    val strings = LocalSukoonStrings.current
    var xFrac by remember(widget.id, widget.xFraction) { mutableFloatStateOf(widget.xFraction) }
    var yFrac by remember(widget.id, widget.yFraction) { mutableFloatStateOf(widget.yFraction) }
    var wFrac by remember(widget.id, widget.widthFraction) { mutableFloatStateOf(widget.widthFraction) }
    var hFrac by remember(widget.id, widget.heightFraction) { mutableFloatStateOf(widget.heightFraction) }
    var showCityMenu by remember { mutableStateOf(false) }

    val widthDp = with(density) { (wFrac * canvasW).toDp() }.coerceAtLeast(92.dp)
    val heightDp = with(density) { (hFrac * canvasH).toDp() }.coerceAtLeast(62.dp)
    val offsetX = (xFrac * canvasW).roundToInt()
    val offsetY = (yFrac * canvasH).roundToInt()

    val widgetType = WidgetType.fromId(widget.widgetType)
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX, offsetY) }
            .width(widthDp)
            .height(heightDp)
            .clip(shape)
            .background(Color(0x990A0F18))
            .border(
                width = if (editMode) 1.5.dp else 1.dp,
                color = if (editMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                else Color(0x2EFFFFFF),
                shape = shape
            )
            .then(
                if (editMode) {
                    Modifier.pointerInput(widget.id, canvasW, canvasH) {
                        detectDragGestures(
                            onDragEnd = {
                                onUpdate(
                                    widget.copy(
                                        xFraction = xFrac,
                                        yFraction = yFrac,
                                        widthFraction = wFrac,
                                        heightFraction = hFrac
                                    )
                                )
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            xFrac = (xFrac + dragAmount.x / canvasW).coerceIn(0f, (1f - wFrac).coerceAtLeast(0f))
                            yFrac = (yFrac + dragAmount.y / canvasH).coerceIn(0f, (1f - hFrac).coerceAtLeast(0f))
                        }
                    }
                } else {
                    Modifier.clickable(enabled = widgetType == WidgetType.WORLD_CLOCK) {
                        showCityMenu = true
                    }
                }
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            when (widgetType) {
                WidgetType.ANALOG_WATCH -> AnalogWatchContent(nowMillis = nowMillis)
                WidgetType.DIGITAL_CLOCK -> DigitalClockContent(nowMillis = nowMillis, language = language)
                WidgetType.WORLD_CLOCK -> WorldClockContent(
                    nowMillis = nowMillis,
                    cityId = widget.configValue,
                    language = language
                )
                WidgetType.WEATHER_PILL -> WeatherWidgetContent(weather = weather)
                WidgetType.BATTERY_RING -> BatteryWidgetContent(telemetry = telemetry)
                WidgetType.AUTO_STATUS -> AutoStatusWidgetContent(telemetry = telemetry)
                WidgetType.DATE_HIJRI -> DateWidgetContent(nowMillis = nowMillis, language = language)
                WidgetType.FOCUS_QUOTE -> Text(
                    text = strings.focusQuoteText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // World Clock timezone switcher menu
        if (widgetType == WidgetType.WORLD_CLOCK) {
            DropdownMenu(
                expanded = showCityMenu,
                onDismissRequest = { showCityMenu = false }
            ) {
                AvailableWorldCities.forEach { city ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (language == AppLanguage.ARABIC) city.labelAr else city.labelEn,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        onClick = {
                            showCityMenu = false
                            onUpdate(widget.copy(configValue = city.id))
                        }
                    )
                }
            }
        }

        // Edit Mode controls: Remove (top-end) & Resize Handle (bottom-end)
        if (editMode) {
            IconButton(
                onClick = { onDelete(widget.id) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("delete_widget_${widget.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.delete,
                        tint = Color.Black,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Corner Resize Drag Handle
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .minimumInteractiveComponentSize()
                    .size(26.dp)
                    .pointerInput(widget.id, canvasW, canvasH) {
                        detectDragGestures(
                            onDragEnd = {
                                onUpdate(
                                    widget.copy(
                                        xFraction = xFrac,
                                        yFraction = yFrac,
                                        widthFraction = wFrac,
                                        heightFraction = hFrac
                                    )
                                )
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            val maxW = (1f - xFrac).coerceAtLeast(0.24f)
                            val maxH = (1f - yFrac).coerceAtLeast(0.10f)
                            wFrac = (wFrac + dragAmount.x / canvasW).coerceIn(0.24f, maxW)
                            hFrac = (hFrac + dragAmount.y / canvasH).coerceIn(0.085f, maxH.coerceAtMost(0.55f))
                        }
                    }
                    .testTag("resize_widget_${widget.id}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInFull,
                        contentDescription = "Resize",
                        tint = Color.Black,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalogWatchContent(nowMillis: Long) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val cal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
    val sec = cal.get(Calendar.SECOND)
    val min = cal.get(Calendar.MINUTE) + sec / 60f
    val hour = (cal.get(Calendar.HOUR) % 12) + min / 60f

    Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Subtle outer horology bezel
        drawCircle(
            color = Color(0x28FFFFFF),
            radius = radius,
            center = center,
            style = Stroke(width = 2f)
        )
        // 12 precision indices
        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30.0) - 90.0)
            val isCardinal = i % 3 == 0
            val innerR = radius * (if (isCardinal) 0.78f else 0.86f)
            val outerR = radius * 0.94f
            drawLine(
                color = if (isCardinal) primary else Color(0x88F4EFE6),
                start = Offset(
                    center.x + (cos(angle) * innerR).toFloat(),
                    center.y + (sin(angle) * innerR).toFloat()
                ),
                end = Offset(
                    center.x + (cos(angle) * outerR).toFloat(),
                    center.y + (sin(angle) * outerR).toFloat()
                ),
                strokeWidth = if (isCardinal) 3.2f else 1.6f,
                cap = StrokeCap.Round
            )
        }

        // Hour hand
        val hourAngle = (hour * 30f - 90f) * (PI / 180f).toFloat()
        drawLine(
            color = Color(0xFFF4EFE6),
            start = center,
            end = Offset(
                center.x + cos(hourAngle) * radius * 0.50f,
                center.y + sin(hourAngle) * radius * 0.50f
            ),
            strokeWidth = 4.6f,
            cap = StrokeCap.Round
        )

        // Minute hand
        val minAngle = (min * 6f - 90f) * (PI / 180f).toFloat()
        drawLine(
            color = Color(0xFFF4EFE6),
            start = center,
            end = Offset(
                center.x + cos(minAngle) * radius * 0.72f,
                center.y + sin(minAngle) * radius * 0.72f
            ),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )

        // Sweeping celadon second hand
        val secAngle = (sec * 6f - 90f) * (PI / 180f).toFloat()
        drawLine(
            color = secondary,
            start = Offset(
                center.x - cos(secAngle) * radius * 0.16f,
                center.y - sin(secAngle) * radius * 0.16f
            ),
            end = Offset(
                center.x + cos(secAngle) * radius * 0.80f,
                center.y + sin(secAngle) * radius * 0.80f
            ),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round
        )

        drawCircle(color = primary, radius = 4.5f, center = center)
    }
}

@Composable
private fun DigitalClockContent(nowMillis: Long, language: AppLanguage) {
    val locale = if (language == AppLanguage.ARABIC) Locale("ar") else Locale.ENGLISH
    val fmt = remember(locale) { SimpleDateFormat("HH:mm", locale) }
    val secFmt = remember(locale) { SimpleDateFormat("ss", locale) }
    val date = Date(nowMillis)

    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Center) {
        Text(
            text = fmt.format(date),
            style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp),
            color = Color(0xFFF4EFE6),
            maxLines = 1
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = secFmt.format(date),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun WorldClockContent(nowMillis: Long, cityId: String, language: AppLanguage) {
    val city = AvailableWorldCities.firstOrNull { it.id == cityId } ?: AvailableWorldCities.first()
    val locale = if (language == AppLanguage.ARABIC) Locale("ar") else Locale.ENGLISH
    val fmt = remember(city.zoneId, locale) {
        SimpleDateFormat("HH:mm", locale).apply {
            timeZone = if (city.zoneId.isBlank()) TimeZone.getDefault() else TimeZone.getTimeZone(city.zoneId)
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
                imageVector = Icons.Rounded.Public,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (language == AppLanguage.ARABIC) city.labelAr else city.labelEn,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = fmt.format(Date(nowMillis)),
            style = MaterialTheme.typography.headlineSmall,
            color = Color(0xFFF4EFE6),
            maxLines = 1
        )
    }
}

@Composable
private fun WeatherWidgetContent(weather: WeatherEffect) {
    val strings = LocalSukoonStrings.current
    val icon = when (weather) {
        WeatherEffect.CLEAR_NIGHT -> Icons.Rounded.NightsStay
        WeatherEffect.RAIN -> Icons.Rounded.WaterDrop
        WeatherEffect.STORM -> Icons.Rounded.Thunderstorm
        WeatherEffect.MIST -> Icons.Rounded.Cloud
        WeatherEffect.DESERT_WIND -> Icons.Rounded.WindPower
        WeatherEffect.SNOW -> Icons.Rounded.AcUnit
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = strings.weatherName(weather),
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = strings.weatherName(weather),
            style = MaterialTheme.typography.titleSmall,
            color = Color(0xFFF4EFE6),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BatteryWidgetContent(telemetry: SystemTelemetry) {
    val color = when {
        telemetry.isCharging -> MaterialTheme.colorScheme.secondary
        telemetry.batteryPercent < 20 -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
            contentDescription = "Battery",
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = "${telemetry.batteryPercent}%",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFFF4EFE6),
            maxLines = 1
        )
    }
}

@Composable
private fun AutoStatusWidgetContent(telemetry: SystemTelemetry) {
    val strings = LocalSukoonStrings.current
    val linked = telemetry.isAutoConnected
    val accent = if (linked) Color(0xFF48BB78) else MaterialTheme.colorScheme.onSurfaceVariant
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            imageVector = Icons.Rounded.DirectionsCar,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(19.dp)
        )
        Text(
            text = if (linked) strings.androidAutoLinked else strings.androidAutoStandby,
            style = MaterialTheme.typography.labelLarge,
            color = if (linked) Color(0xFFE8FFF0) else Color(0xFFD1DAE8),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DateWidgetContent(nowMillis: Long, language: AppLanguage) {
    val locale = if (language == AppLanguage.ARABIC) Locale("ar") else Locale.ENGLISH
    val fmt = remember(locale) { SimpleDateFormat("EEE, d MMM", locale) }
    Text(
        text = fmt.format(Date(nowMillis)),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}
