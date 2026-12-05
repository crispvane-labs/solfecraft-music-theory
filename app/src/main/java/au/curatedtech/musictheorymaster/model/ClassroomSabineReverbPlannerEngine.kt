package au.curatedtech.musictheorymaster.model

import java.util.Locale
import kotlin.math.roundToInt

data class SabineRoomReverbReport(
    val lengthM: Double,
    val widthM: Double,
    val heightM: Double,
    val volumeM3: Double,
    val totalSabinsM2: Double,
    val rt60Sec: Double,
    val rt60Formatted: String,
    val clarityTag: String,
    val meetsClassroomClarityTarget: Boolean,
    val safePlaybackDba: Int,
    val guidance: String,
    val auditionSequence: List<List<Int>>,
    val parityToken: String,
)

/**
 * Feature 78: Classroom & Home Practice Room Sabine RT60 Acoustic Reverb & Clarity Planner.
 * Applies Wallace Clement Sabine's equation (RT60 = 0.161 * V / A) with zero microphone capture
 * to help families damp echo using household furnishings instead of turning volume above 70 dBA.
 */
object ClassroomSabineReverbPlannerEngine {
    const val TREATED_HOME_SABINS = 12.075 // 0.161 * 36 / 12.075 = 0.48s
    const val UNTREATED_TILE_SABINS = 5.2  // 0.161 * 36 / 5.2 = 1.11s

    fun evaluateRoom(
        lengthM: Double = 4.0,
        widthM: Double = 3.0,
        heightM: Double = 3.0,
        totalSabinsM2: Double = TREATED_HOME_SABINS,
        safePlaybackDba: Int = 70,
    ): SabineRoomReverbReport {
        val safeL = lengthM.coerceIn(2.0, 20.0)
        val safeW = widthM.coerceIn(2.0, 20.0)
        val safeH = heightM.coerceIn(2.2, 6.0)
        val volumeM3 = safeL * safeW * safeH
        val safeSabins = totalSabinsM2.coerceIn(1.5, 250.0)
        val rt60Sec = (0.161 * volumeM3) / safeSabins
        val rt60Formatted = String.format(Locale.US, "%.2f", rt60Sec)
        val meetsClarity = rt60Sec <= 0.65
        val clarityTag = if (meetsClarity) "ClearSpeech" else "EchoRisk"
        val clampedVol = safePlaybackDba.coerceIn(60, 75)

        val guidance = if (meetsClarity) {
            "Room RT60 ($rt60Formatted s) meets ANSI S12.60/BB93 study clarity (<= 0.65 s); keep practice playback <= $clampedVol dBA."
        } else {
            "High echo ($rt60Formatted s) muddies ear training. Add a floor rug, curtains, or filled bookcase before raising volume."
        }

        val parityToken = "SabineRT60-${volumeM3.roundToInt()}m3-${rt60Formatted}s-$clarityTag-SafeVol${clampedVol}dB"

        return SabineRoomReverbReport(
            lengthM = safeL,
            widthM = safeW,
            heightM = safeH,
            volumeM3 = volumeM3,
            totalSabinsM2 = safeSabins,
            rt60Sec = rt60Sec,
            rt60Formatted = rt60Formatted,
            clarityTag = clarityTag,
            meetsClassroomClarityTarget = meetsClarity,
            safePlaybackDba = clampedVol,
            guidance = guidance,
            auditionSequence = listOf(
                listOf(60),
                listOf(64),
                listOf(67),
                listOf(72),
            ),
            parityToken = parityToken,
        )
    }
}
