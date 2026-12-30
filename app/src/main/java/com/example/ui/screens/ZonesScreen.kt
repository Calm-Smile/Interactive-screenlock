package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.TrustedZoneEntity
import com.example.util.LocalSukoonStrings
import com.example.util.SecurityHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZonesScreen(
    zones: List<TrustedZoneEntity>,
    onAddZone: (name: String, identifier: String, type: String, lat: Double?, lon: Double?, radius: Int) -> Unit,
    onToggleZone: (TrustedZoneEntity) -> Unit,
    onDeleteZone: (Int) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalSukoonStrings.current
    var showAddSheet by remember { mutableStateOf(false) }

    var draftName by remember { mutableStateOf("") }
    var draftIdentifier by remember { mutableStateOf("") }
    var draftType by remember { mutableStateOf("ANDROID_AUTO") }
    var draftRadius by remember { mutableIntStateOf(150) }
    var hasCoords by remember { mutableStateOf(false) }
    var draftLat by remember { mutableDoubleStateOf(0.0) }
    var draftLon by remember { mutableDoubleStateOf(0.0) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val loc = SecurityHelper.getLastKnownLocation(context)
            if (loc != null) {
                draftLat = loc.latitude
                draftLon = loc.longitude
                hasCoords = true
                onShowToast(strings.gpsCaptured)
            } else {
                onShowToast(strings.gpsCaptured)
            }
        } else {
            onShowToast(strings.locationDenied)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.zonesTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = strings.zonesSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    draftName = ""
                    draftIdentifier = ""
                    draftType = "ANDROID_AUTO"
                    draftRadius = 150
                    hasCoords = false
                    showAddSheet = true
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("add_zone_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.addZone, style = MaterialTheme.typography.labelLarge)
            }
        }

        if (zones.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsCar,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            text = strings.emptyZonesTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.emptyZonesBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(zones, key = { it.id }) { zone ->
                val icon = when (zone.connectionType) {
                    "BLUETOOTH" -> Icons.Rounded.Bluetooth
                    "GEOFENCE" -> Icons.Rounded.LocationOn
                    else -> Icons.Rounded.DirectionsCar
                }
                val typeLabel = when (zone.connectionType) {
                    "BLUETOOTH" -> strings.typeBluetooth
                    "GEOFENCE" -> strings.typeGeofence
                    else -> strings.typeAndroidAuto
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = zone.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$typeLabel • ${zone.vehicleIdentifier} • ${zone.radiusMeters}m",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (zone.latitude != null && zone.longitude != null) {
                                Text(
                                    text = String.format("%.4f, %.4f", zone.latitude, zone.longitude),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Switch(
                            checked = zone.autoUnlockEnabled,
                            onCheckedChange = { onToggleZone(zone) }
                        )
                        IconButton(onClick = { onDeleteZone(zone.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = strings.delete,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(strings.addZone, style = MaterialTheme.typography.titleLarge)

                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text(strings.zoneNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("zone_name_input")
                )

                OutlinedTextField(
                    value = draftIdentifier,
                    onValueChange = { draftIdentifier = it },
                    label = { Text(strings.vehicleIdLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("zone_id_input")
                )

                Text(strings.connectionTypeLabel, style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "ANDROID_AUTO" to strings.typeAndroidAuto,
                        "BLUETOOTH" to strings.typeBluetooth,
                        "GEOFENCE" to strings.typeGeofence
                    ).forEach { (id, label) ->
                        FilterChip(
                            selected = draftType == id,
                            onClick = { draftType = id },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.radiusLabel, style = MaterialTheme.typography.bodyMedium)
                        Text("${draftRadius}m", color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = draftRadius.toFloat(),
                        onValueChange = { draftRadius = it.toInt() },
                        valueRange = 50f..500f
                    )
                }

                OutlinedButton(
                    onClick = {
                        val fine = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (fine) {
                            val loc = SecurityHelper.getLastKnownLocation(context)
                            if (loc != null) {
                                draftLat = loc.latitude
                                draftLon = loc.longitude
                                hasCoords = true
                            }
                            onShowToast(strings.gpsCaptured)
                        } else {
                            locationLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (hasCoords) "${strings.gpsCaptured}: %.3f, %.3f".format(draftLat, draftLon) else strings.captureGps)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { showAddSheet = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.cancel)
                    }
                    Button(
                        onClick = {
                            if (draftName.isNotBlank()) {
                                onAddZone(
                                    draftName,
                                    draftIdentifier,
                                    draftType,
                                    if (hasCoords) draftLat else null,
                                    if (hasCoords) draftLon else null,
                                    draftRadius
                                )
                                showAddSheet = false
                            }
                        },
                        enabled = draftName.isNotBlank(),
                        modifier = Modifier.weight(1f).testTag("save_zone_btn")
                    ) {
                        Text(strings.saveZone)
                    }
                }
            }
        }
    }
}
