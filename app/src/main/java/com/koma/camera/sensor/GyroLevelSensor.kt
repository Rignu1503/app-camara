package com.koma.camera.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class GyroLevelSensor(context: Context) {

    private val appContext = context.applicationContext
    private val sensorManager: SensorManager? =
        appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    fun observeReadings(): Flow<LevelReading> = callbackFlow {
        val manager = sensorManager
        if (manager == null) {
            trySend(LevelReading())
            awaitClose { }
            return@callbackFlow
        }

        val sensor: Sensor? =
            manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
                ?: manager.getDefaultSensor(Sensor.TYPE_GRAVITY)
                ?: manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sensor == null) {
            trySend(LevelReading())
            awaitClose { }
            return@callbackFlow
        }

        var filterState = GyroFilterState()
        val rotationMatrix = FloatArray(9)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val values = event.values
                if (values.size < 3) return

                val gx: Float
                val gy: Float
                val gz: Float

                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    SensorManager.getRotationMatrixFromVector(rotationMatrix, values)
                    gx = rotationMatrix[6] * GRAVITY_EARTH
                    gy = rotationMatrix[7] * GRAVITY_EARTH
                    gz = rotationMatrix[8] * GRAVITY_EARTH
                } else {
                    gx = values[0]
                    gy = values[1]
                    gz = values[2]
                }

                val (nextState, reading) = GyroLevelMath.evaluateStep(filterState, gx, gy, gz)
                filterState = nextState
                trySend(reading)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val registered = manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        if (!registered) {
            trySend(LevelReading())
        }

        awaitClose {
            manager.unregisterListener(listener)
        }
    }

    private companion object {
        const val GRAVITY_EARTH = 9.81f
    }
}
