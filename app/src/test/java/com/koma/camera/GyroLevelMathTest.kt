package com.koma.camera

import com.koma.camera.sensor.GyroFilterState
import com.koma.camera.sensor.GyroLevelMath
import com.koma.camera.sensor.LevelMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class GyroLevelMathTest {

    @Test
    fun lowPassFilterConvergesSmoothlyAndWrapsAngles() {
        val firstStep = GyroLevelMath.lowPassFilter(previous = 0f, target = 10f)
        assertEquals(1.8f, firstStep, 1e-4f)

        var value = 0f
        repeat(40) {
            value = GyroLevelMath.lowPassFilter(previous = value, target = 10f)
        }
        assertEquals(10f, value, 0.01f)

        // Shortest-path wrap across +179 -> -179 (+2 degrees delta)
        val wrappedMid = GyroLevelMath.lowPassFilterAngle(
            previousDegrees = 179f,
            targetDegrees = -179f,
            alpha = 0.5f
        )
        assertEquals(-180f, wrappedMid, 1e-4f)

        // Moving from +175 toward -175 (+10 deg across ±180 boundary, not backward through 0)
        val forwardAcrossBoundary = GyroLevelMath.lowPassFilterAngle(
            previousDegrees = 175f,
            targetDegrees = -175f,
            alpha = 0.2f
        )
        assertEquals(177f, forwardAcrossBoundary, 1e-4f)

        // Moving from -175 toward +175 (-10 deg across ±180 boundary)
        val backwardAcrossBoundary = GyroLevelMath.lowPassFilterAngle(
            previousDegrees = -175f,
            targetDegrees = 175f,
            alpha = 0.2f
        )
        assertEquals(-177f, backwardAcrossBoundary, 1e-4f)

        // Result always stays within [-180f, 180f)
        val wrappedPositiveOverflow = GyroLevelMath.lowPassFilterAngle(
            previousDegrees = 179f,
            targetDegrees = -175f,
            alpha = 0.5f
        )
        assertEquals(-178f, wrappedPositiveOverflow, 1e-4f)
        assertTrue(wrappedPositiveOverflow >= -180f && wrappedPositiveOverflow < 180f)
    }

    @Test
    fun modeTransitionsAutoBetweenHorizonAndFlatlayWithHysteresis() {
        // Stays HORIZON at or below 65°
        assertEquals(LevelMode.HORIZON, GyroLevelMath.nextLevelMode(LevelMode.HORIZON, 45f))
        assertEquals(LevelMode.HORIZON, GyroLevelMath.nextLevelMode(LevelMode.HORIZON, 65f))

        // Enters FLATLAY strictly above 65°
        assertEquals(LevelMode.FLATLAY, GyroLevelMath.nextLevelMode(LevelMode.HORIZON, 65.5f))
        assertEquals(LevelMode.FLATLAY, GyroLevelMath.nextLevelMode(LevelMode.HORIZON, 80f))

        // Remains FLATLAY inside hysteresis band [58°..65°]
        assertEquals(LevelMode.FLATLAY, GyroLevelMath.nextLevelMode(LevelMode.FLATLAY, 60f))
        assertEquals(LevelMode.FLATLAY, GyroLevelMath.nextLevelMode(LevelMode.FLATLAY, 58f))

        // Exits back to HORIZON strictly below 58°
        assertEquals(LevelMode.HORIZON, GyroLevelMath.nextLevelMode(LevelMode.FLATLAY, 57.5f))
        assertEquals(LevelMode.HORIZON, GyroLevelMath.nextLevelMode(LevelMode.FLATLAY, 20f))
    }

    @Test
    fun lockStateRespectsEnterAndExitHysteresis() {
        // Unlocked -> Locked when |error| <= 1.2°
        assertTrue(GyroLevelMath.nextLockState(currentlyLocked = false, errorDegrees = 0f))
        assertTrue(GyroLevelMath.nextLockState(currentlyLocked = false, errorDegrees = 1.2f))
        assertTrue(GyroLevelMath.nextLockState(currentlyLocked = false, errorDegrees = -1.2f))
        assertFalse(GyroLevelMath.nextLockState(currentlyLocked = false, errorDegrees = 1.25f))

        // Locked -> stays Locked inside hysteresis band <= 1.8°
        assertTrue(GyroLevelMath.nextLockState(currentlyLocked = true, errorDegrees = 1.5f))
        assertTrue(GyroLevelMath.nextLockState(currentlyLocked = true, errorDegrees = -1.8f))

        // Locked -> Unlocked when |error| > 1.8°
        assertFalse(GyroLevelMath.nextLockState(currentlyLocked = true, errorDegrees = 1.85f))
        assertFalse(GyroLevelMath.nextLockState(currentlyLocked = true, errorDegrees = -1.85f))

        // Cardinal roll delta sanity checks
        assertEquals(0f, GyroLevelMath.nearestCardinalRollDelta(0f), 1e-4f)
        assertEquals(0f, GyroLevelMath.nearestCardinalRollDelta(90f), 1e-4f)
        assertEquals(0f, GyroLevelMath.nearestCardinalRollDelta(-90f), 1e-4f)
        assertEquals(0f, GyroLevelMath.nearestCardinalRollDelta(180f), 1e-4f)
        assertEquals(2f, abs(GyroLevelMath.nearestCardinalRollDelta(88f)), 1e-4f)
        val deltaAt45 = GyroLevelMath.nearestCardinalRollDelta(45f)
        assertTrue(deltaAt45 in -45f..45f)
    }

    @Test
    fun flatlayErrorAndOffsetsAreZeroWhenFacingStraightDown() {
        val (tiltDown, offsetXDown, offsetYDown) =
            GyroLevelMath.computeFlatlayErrorDegrees(0f, 0f, -9.81f)
        assertEquals(0f, tiltDown, 1e-4f)
        assertEquals(0f, offsetXDown, 1e-4f)
        assertEquals(0f, offsetYDown, 1e-4f)

        val (tiltUp, offsetXUp, offsetYUp) =
            GyroLevelMath.computeFlatlayErrorDegrees(0f, 0f, 9.81f)
        assertEquals(0f, tiltUp, 1e-4f)
        assertEquals(0f, offsetXUp, 1e-4f)
        assertEquals(0f, offsetYUp, 1e-4f)

        // Small 5-degree tilt in X
        val rad5 = Math.toRadians(5.0)
        val gx5 = (-9.81 * sin(rad5)).toFloat()
        val gz5 = (-9.81 * cos(rad5)).toFloat()
        val (tilt5, offsetX5, offsetY5) =
            GyroLevelMath.computeFlatlayErrorDegrees(gx5, 0f, gz5)
        assertEquals(5f, tilt5, 0.05f)
        assertEquals(5f / GyroLevelMath.FLATLAY_MAX_TILT_DEGREES, offsetX5, 0.01f)
        assertEquals(0f, offsetY5, 1e-4f)

        // Large tilt gets clamped to [-1f..1f]
        val (tiltLarge, offsetXLarge, offsetYLarge) =
            GyroLevelMath.computeFlatlayErrorDegrees(9.81f, -9.81f, -1.0f)
        assertTrue(tiltLarge > GyroLevelMath.FLATLAY_MAX_TILT_DEGREES)
        assertTrue(offsetXLarge in -1f..1f)
        assertTrue(offsetYLarge in -1f..1f)
        assertEquals(-1f, offsetXLarge, 1e-4f)
        assertEquals(-1f, offsetYLarge, 1e-4f)
    }

    @Test
    fun exifRotationMapsCardinalOrientationsAndPreservesDuringFlatlay() {
        assertEquals(0, GyroLevelMath.computeExifRotationDegrees(0f, 9.81f, 0f, currentRotationDegrees = 0))
        assertEquals(90, GyroLevelMath.computeExifRotationDegrees(9.81f, 0f, 0f, currentRotationDegrees = 0))
        assertEquals(180, GyroLevelMath.computeExifRotationDegrees(0f, -9.81f, 0f, currentRotationDegrees = 0))
        assertEquals(270, GyroLevelMath.computeExifRotationDegrees(-9.81f, 0f, 0f, currentRotationDegrees = 0))

        // Surface rotation mapping
        assertEquals(0, GyroLevelMath.exifDegreesToSurfaceRotation(0))
        assertEquals(1, GyroLevelMath.exifDegreesToSurfaceRotation(90))
        assertEquals(2, GyroLevelMath.exifDegreesToSurfaceRotation(180))
        assertEquals(3, GyroLevelMath.exifDegreesToSurfaceRotation(270))

        // Flatlay preserves previous orientation (e.g. 90 or 270)
        assertEquals(90, GyroLevelMath.computeExifRotationDegrees(0f, 0f, -9.81f, currentRotationDegrees = 90))
        assertEquals(270, GyroLevelMath.computeExifRotationDegrees(0.4f, 0.3f, -9.81f, currentRotationDegrees = 270))
        assertEquals(180, GyroLevelMath.computeExifRotationDegrees(0f, 0f, 9.81f, currentRotationDegrees = 180))

        // Hysteresis around 45° boundary prevents chatter
        val angle48Rad = Math.toRadians(48.0)
        val gx48 = (9.81 * sin(angle48Rad)).toFloat()
        val gy48 = (9.81 * cos(angle48Rad)).toFloat()
        assertEquals(0, GyroLevelMath.computeExifRotationDegrees(gx48, gy48, 0f, currentRotationDegrees = 0))

        val angle42Rad = Math.toRadians(42.0)
        val gx42 = (9.81 * sin(angle42Rad)).toFloat()
        val gy42 = (9.81 * cos(angle42Rad)).toFloat()
        assertEquals(90, GyroLevelMath.computeExifRotationDegrees(gx42, gy42, 0f, currentRotationDegrees = 90))
    }

    @Test
    fun evaluateStepIntegratesFilterModeAndLockEndToEnd() {
        // Initial upright sample seeds filter directly and locks horizon at 0°
        val (seededState, initialReading) = GyroLevelMath.evaluateStep(
            state = GyroFilterState(),
            rawGx = 0f,
            rawGy = 9.81f,
            rawGz = 0f
        )
        assertTrue(seededState.initialized)
        assertEquals(LevelMode.HORIZON, initialReading.mode)
        assertEquals(0f, initialReading.rollDegrees, 0.05f)
        assertEquals(0f, initialReading.pitchDegrees, 0.05f)
        assertTrue(initialReading.isLocked)
        assertEquals(0, initialReading.exifRotationDegrees)

        // Introduce 5° roll tilt until horizon unlocks
        val rad5 = Math.toRadians(5.0)
        var state = seededState
        var reading = initialReading
        repeat(15) {
            val step = GyroLevelMath.evaluateStep(
                state = state,
                rawGx = (9.81 * sin(rad5)).toFloat(),
                rawGy = (9.81 * cos(rad5)).toFloat(),
                rawGz = 0f
            )
            state = step.first
            reading = step.second
        }
        assertEquals(LevelMode.HORIZON, reading.mode)
        assertFalse(reading.isLocked)
        assertTrue(reading.rollDegrees > 2.0f)

        // Tilt into 68° pitch (beyond 65° threshold, ~22° from vertical) to trigger mode switch
        val rad68 = Math.toRadians(68.0)
        val gy68 = (9.81 * cos(rad68)).toFloat()
        val gz68 = (-9.81 * sin(rad68)).toFloat()
        repeat(20) {
            val step = GyroLevelMath.evaluateStep(state, 0f, gy68, gz68)
            state = step.first
            reading = step.second
        }
        assertEquals(LevelMode.FLATLAY, reading.mode)
        assertFalse(reading.isLocked)

        // Settle flatlay facing straight down -> converges to FLATLAY locked & preserves EXIF=0
        repeat(35) {
            val step = GyroLevelMath.evaluateStep(state, 0f, 0f, -9.81f)
            state = step.first
            reading = step.second
        }
        assertEquals(LevelMode.FLATLAY, reading.mode)
        assertTrue(reading.isLocked)
        assertEquals(0f, reading.flatlayOffsetX, 0.05f)
        assertEquals(0f, reading.flatlayOffsetY, 0.05f)
        assertEquals(0, reading.exifRotationDegrees)
    }
}
