package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.TimeoutOption
import com.example.data.model.UserSettings
import com.example.ui.components.PatternLockPad
import com.example.util.LocalSukoonStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onToggleDark: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTimeout: (TimeoutOption) -> Unit,
    onToggleAutoUnlock: (Boolean) -> Unit,
    onToggleAutoLockDisconnect: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onToggleOledShift: (Boolean) -> Unit,
    onToggleBatterySaver: (Boolean) -> Unit,
    onToggleVoiceTts: (Boolean) -> Unit,
    onToggleForceLandscape: (Boolean) -> Unit,
    onSavePattern: (List<Int>) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalSukoonStrings.current
    var showPatternEditor by remember { mutableStateOf(false) }
    var firstPattern by remember { mutableStateOf<List<Int>?>(null) }
    var patternError by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = strings.settingsSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Theme & Language (Instant Arabic RTL!)
        item {
            SettingsCard(title = strings.sectionAppearance) {
                ToggleRow(
                    icon = Icons.Rounded.DarkMode,
                    label = strings.darkModeLabel,
                    checked = settings.darkTheme,
                    onCheckedChange = onToggleDark,
                    tag = "toggle_dark_theme"
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(strings.languageLabel, style = MaterialTheme.typography.bodyLarge)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.language == AppLanguage.ENGLISH,
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                            label = { Text("English") },
                            modifier = Modifier.testTag("lang_en_chip")
                        )
                        FilterChip(
                            selected = settings.language == AppLanguage.ARABIC,
                            onClick = { onSelectLanguage(AppLanguage.ARABIC) },
                            label = { Text("العربية") },
                            modifier = Modifier.testTag("lang_ar_chip")
                        )
                    }
                }
            }
        }

        // Timeout Duration Selector
        item {
            SettingsCard(title = strings.timeoutTitle) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimeoutOption.entries.forEach { option ->
                        FilterChip(
                            selected = settings.timeoutOption == option,
                            onClick = { onSelectTimeout(option) },
                            label = { Text(strings.timeoutText(option)) },
                            modifier = Modifier.testTag("timeout_${option.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Security & Fallback Settings
        item {
            SettingsCard(title = strings.sectionSecurity) {
                ToggleRow(
                    icon = Icons.Rounded.DirectionsCar,
                    label = strings.autoUnlockToggle,
                    checked = settings.autoUnlockEnabled,
                    onCheckedChange = onToggleAutoUnlock,
                    tag = "toggle_auto_unlock"
                )
                ToggleRow(
                    icon = Icons.Rounded.Lock,
                    label = strings.autoLockDisconnect,
                    checked = settings.autoLockOnDisconnect,
                    onCheckedChange = onToggleAutoLockDisconnect,
                    tag = "toggle_auto_lock_disconnect"
                )
                ToggleRow(
                    icon = Icons.Rounded.Fingerprint,
                    label = strings.biometricToggle,
                    checked = settings.biometricEnabled,
                    onCheckedChange = onToggleBiometric,
                    tag = "toggle_biometric"
                )
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        firstPattern = null
                        patternError = false
                        showPatternEditor = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("change_pattern_btn")
                ) {
                    Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.updatePattern, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Horology Wall Watch & Offline Voice Settings
        item {
            SettingsCard(title = strings.sectionHorology) {
                ToggleRow(
                    icon = Icons.Rounded.ScreenRotation,
                    label = strings.forceLandscapeLabel,
                    checked = settings.forceLandscapeWatch,
                    onCheckedChange = onToggleForceLandscape,
                    tag = "toggle_force_landscape"
                )
                ToggleRow(
                    icon = Icons.Rounded.RecordVoiceOver,
                    label = strings.voiceTtsLabel,
                    checked = settings.voiceTtsEnabled,
                    onCheckedChange = onToggleVoiceTts,
                    tag = "toggle_voice_tts"
                )
            }
        }

        // OLED & Battery Efficiency
        item {
            SettingsCard(title = strings.sectionBattery) {
                ToggleRow(
                    icon = Icons.Rounded.Tune,
                    label = strings.oledShiftLabel,
                    checked = settings.oledShiftEnabled,
                    onCheckedChange = onToggleOledShift,
                    tag = "toggle_oled_shift"
                )
                ToggleRow(
                    icon = Icons.Rounded.BatterySaver,
                    label = strings.batterySaverLabel,
                    checked = settings.batterySaverAuto,
                    onCheckedChange = onToggleBatterySaver,
                    tag = "toggle_battery_saver"
                )
            }
        }

        item {
            Text(
                text = "${strings.appName} v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
        }

        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showPatternEditor) {
        ModalBottomSheet(
            onDismissRequest = { showPatternEditor = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val promptText = when {
                    patternError -> strings.patternMismatch
                    firstPattern == null -> strings.drawNewPatternPrompt
                    else -> strings.confirmPatternPrompt
                }
                Text(
                    text = promptText,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (patternError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
                PatternLockPad(
                    isError = patternError,
                    onPatternComplete = { nodes ->
                        if (nodes.size < 4) {
                            patternError = true
                            onShowToast(strings.patternTooShort)
                        } else if (firstPattern == null) {
                            firstPattern = nodes
                            patternError = false
                        } else if (firstPattern == nodes) {
                            onSavePattern(nodes)
                            showPatternEditor = false
                            onShowToast(strings.patternSaved)
                        } else {
                            firstPattern = null
                            patternError = true
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
