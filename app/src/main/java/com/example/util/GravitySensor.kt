package com.example.util

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import kotlin.math.abs
import kotlin.math.atan2

data class GravityReading(
    val rotationDegrees: Float,
    val isLandscape: Boolean,
    val displayRotation: Int
)

class GravityOrientationTracker(
    private val context: Context,
    private val onReading: (GravityReading) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val gravitySensor: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var lastDegrees = 0f

    fun start() {
        gravitySensor?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        val gx = event.values[0]
        val gy = event.values[1]
        val gz = event.values[2]
        // Ignore flat face-up/down jitter
        if (abs(gx) + abs(gy) < 3.2f && abs(gz) > 7.5f) return

        val displayRot = context.getSystemService(DisplayManager::class.java)
            ?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0

        // Compute angle from gravity vector
        val angleDeg = Math.toDegrees(atan2(gx.toDouble(), gy.toDouble())).toFloat()
        val snapped = when {
            angleDeg in -45f..45f -> 0f
            angleDeg > 45f && angleDeg <= 135f -> 90f
            angleDeg < -45f && angleDeg >= -135f -> -90f
            else -> 0f // avoid upside-down flip for clean ergonomics
        }
        if (snapped != lastDegrees) {
            lastDegrees = snapped
            onReading(
                GravityReading(
                    rotationDegrees = snapped,
                    isLandscape = abs(snapped) == 90f,
                    displayRotation = displayRot
                )
            )
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
