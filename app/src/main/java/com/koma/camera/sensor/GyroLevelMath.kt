package com.koma.camera.sensor

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

enum class LevelMode {
    HORIZON,
    FLATLAY
}

data class LevelReading(
    val mode: LevelMode = LevelMode.HORIZON,
    val rollDegrees: Float = 0f,
    val pitchDegrees: Float = 0f,
    val flatlayOffsetX: Float = 0f,
    val flatlayOffsetY: Float = 0f,
    val isLocked: Boolean = false,
    val exifRotationDegrees: Int = 0
)

data class GyroFilterState(
    val initialized: Boolean = false,
    val filteredGx: Float = 0f,
    val filteredGy: Float = 9.81f,
    val filteredGz: Float = 0f,
    val mode: LevelMode = LevelMode.HORIZON,
    val isLocked: Boolean = false,
    val exifRotationDegrees: Int = 0
)

object GyroLevelMath {
    const val LOW_PASS_ALPHA = 0.18f
    const val FLATLAY_ENTER_PITCH_DEGREES = 65f
    const val FLATLAY_EXIT_PITCH_DEGREES = 58f
    const val LOCK_ENTER_THRESHOLD_DEGREES = 1.2f
    const val LOCK_EXIT_THRESHOLD_DEGREES = 1.8f
    const val FLATLAY_MAX_TILT_DEGREES = 15f

    private const val EXIF_HYSTERESIS_DEGREES = 10f
    private const val EXIF_MIN_HORIZ_GRAVITY = 2.0f
    private const val RAD_TO_DEG = (180.0 / PI).toFloat()

    fun lowPassFilter(
        previous: Float,
        target: Float,
        alpha: Float = LOW_PASS_ALPHA
    ): Float = previous + alpha * (target - previous)

    fun lowPassFilterAngle(
        previousDegrees: Float,
        targetDegrees: Float,
        alpha: Float = LOW_PASS_ALPHA
    ): Float {
        val delta = wrapAngle180(targetDegrees - previousDegrees)
        return wrapAngle180(previousDegrees + alpha * delta)
    }

    fun nextLevelMode(
        currentMode: LevelMode,
        absPitchDegrees: Float
    ): LevelMode = when (currentMode) {
        LevelMode.HORIZON -> if (absPitchDegrees > FLATLAY_ENTER_PITCH_DEGREES) {
            LevelMode.FLATLAY
        } else {
            LevelMode.HORIZON
        }
        LevelMode.FLATLAY -> if (absPitchDegrees < FLATLAY_EXIT_PITCH_DEGREES) {
            LevelMode.HORIZON
        } else {
            LevelMode.FLATLAY
        }
    }

    fun nextLockState(
        currentlyLocked: Boolean,
        errorDegrees: Float
    ): Boolean {
        val absError = abs(errorDegrees)
        return if (!currentlyLocked) {
            absError <= LOCK_ENTER_THRESHOLD_DEGREES
        } else {
            absError <= LOCK_EXIT_THRESHOLD_DEGREES
        }
    }

    fun nearestCardinalRollDelta(rollDegrees: Float): Float {
        val normalized = wrapAngle180(rollDegrees)
        val cardinals = floatArrayOf(0f, 90f, -90f, 180f)
        var bestDelta = wrapAngle180(cardinals[0] - normalized)
        for (i in 1 until cardinals.size) {
            val candidate = wrapAngle180(cardinals[i] - normalized)
            if (abs(candidate) < abs(bestDelta)) {
                bestDelta = candidate
            }
        }
        return cleanZero(bestDelta)
    }

    fun computeFlatlayErrorDegrees(
        gravityX: Float,
        gravityY: Float,
        gravityZ: Float
    ): Triple<Float, Float, Float> {
        val absGz = abs(gravityZ)
        val horizMag = hypot(gravityX, gravityY)
        val tiltFromVerticalDegrees = cleanZero(toDegrees(atan2(horizMag, absGz)))
        val offsetX = cleanZero(
            (toDegrees(atan2(-gravityX, absGz)) / FLATLAY_MAX_TILT_DEGREES).coerceIn(-1f, 1f)
        )
        val offsetY = cleanZero(
            (toDegrees(atan2(gravityY, absGz)) / FLATLAY_MAX_TILT_DEGREES).coerceIn(-1f, 1f)
        )
        return Triple(tiltFromVerticalDegrees, offsetX, offsetY)
    }

    fun computeExifRotationDegrees(
        gravityX: Float,
        gravityY: Float,
        gravityZ: Float,
        currentRotationDegrees: Int = 0
    ): Int {
        val horizMag = hypot(gravityX, gravityY)
        val pitch = toDegrees(atan2(abs(gravityZ), horizMag))
        if (pitch > FLATLAY_ENTER_PITCH_DEGREES || horizMag < EXIF_MIN_HORIZ_GRAVITY) {
            return currentRotationDegrees
        }

        val angle = toDegrees(atan2(gravityX, gravityY))
        when (currentRotationDegrees) {
            0 -> if (abs(angle) <= 45f + EXIF_HYSTERESIS_DEGREES) return 0
            90 -> if (angle >= 45f - EXIF_HYSTERESIS_DEGREES && angle <= 135f + EXIF_HYSTERESIS_DEGREES) return 90
            270 -> if (angle <= -45f + EXIF_HYSTERESIS_DEGREES && angle >= -135f - EXIF_HYSTERESIS_DEGREES) return 270
            180 -> if (abs(angle) >= 135f - EXIF_HYSTERESIS_DEGREES) return 180
        }

        return when {
            angle >= -45f && angle <= 45f -> 0
            angle > 45f && angle <= 135f -> 90
            angle < -45f && angle >= -135f -> 270
            else -> 180
        }
    }

    fun exifDegreesToSurfaceRotation(exifDegrees: Int): Int = when (exifDegrees) {
        90 -> 1
        180 -> 2
        270 -> 3
        else -> 0
    }

    fun evaluateStep(
        state: GyroFilterState,
        rawGx: Float,
        rawGy: Float,
        rawGz: Float
    ): Pair<GyroFilterState, LevelReading> {
        val gx = if (!state.initialized) rawGx else lowPassFilter(state.filteredGx, rawGx)
        val gy = if (!state.initialized) rawGy else lowPassFilter(state.filteredGy, rawGy)
        val gz = if (!state.initialized) rawGz else lowPassFilter(state.filteredGz, rawGz)

        val horizMag = hypot(gx, gy)
        val pitchDegrees = cleanZero(toDegrees(atan2(abs(gz), horizMag)))
        val rollDegrees = cleanZero(toDegrees(atan2(gx, gy)))

        val nextMode = nextLevelMode(state.mode, pitchDegrees)
        val flatlayTriple = computeFlatlayErrorDegrees(gx, gy, gz)

        val errorDegrees = if (nextMode == LevelMode.FLATLAY) {
            flatlayTriple.first
        } else {
            abs(nearestCardinalRollDelta(rollDegrees))
        }

        val effectivePreviousLock = if (nextMode != state.mode) false else state.isLocked
        val nextLocked = nextLockState(effectivePreviousLock, errorDegrees)
        val nextExif = computeExifRotationDegrees(gx, gy, gz, state.exifRotationDegrees)

        val nextState = GyroFilterState(
            initialized = true,
            filteredGx = gx,
            filteredGy = gy,
            filteredGz = gz,
            mode = nextMode,
            isLocked = nextLocked,
            exifRotationDegrees = nextExif
        )

        val reading = LevelReading(
            mode = nextMode,
            rollDegrees = rollDegrees,
            pitchDegrees = pitchDegrees,
            flatlayOffsetX = flatlayTriple.second,
            flatlayOffsetY = flatlayTriple.third,
            isLocked = nextLocked,
            exifRotationDegrees = nextExif
        )

        return nextState to reading
    }

    private fun toDegrees(radians: Float): Float = radians * RAD_TO_DEG

    private fun wrapAngle180(degrees: Float): Float {
        val shifted = (((degrees + 180f) % 360f) + 360f) % 360f
        return cleanZero(shifted - 180f)
    }

    private fun cleanZero(value: Float): Float = if (value == 0f) 0f else value
}
