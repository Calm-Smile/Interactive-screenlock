package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trusted_zones")
data class TrustedZoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val vehicleIdentifier: String,
    val connectionType: String, // "ANDROID_AUTO", "BLUETOOTH", "GEOFENCE"
    val latitude: Double? = null,
    val longitude: Double? = null,
    val radiusMeters: Int = 150,
    val autoUnlockEnabled: Boolean = true,
    val lastConnectedAt: Long? = null
)

@Entity(tableName = "lock_widgets")
data class LockWidgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val widgetType: String,
    val xFraction: Float,   // 0f..0.85f relative to canvas width
    val yFraction: Float,   // 0f..0.85f relative to canvas height
    val widthFraction: Float, // 0.22f..0.92f relative width
    val heightFraction: Float, // 0.08f..0.45f relative height
    val configValue: String = "", // e.g., WorldCity id
    val surfaceMode: String = "WALL_WATCH", // "WALL_WATCH" or "LIVE_OVERLAY"
    val zOrder: Int = 0
)

@Entity(tableName = "unlock_events")
data class UnlockEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val method: String, // "ANDROID_AUTO", "BIOMETRIC", "PATTERN", "VOICE"
    val label: String,
    val timestamp: Long = System.currentTimeMillis()
)
