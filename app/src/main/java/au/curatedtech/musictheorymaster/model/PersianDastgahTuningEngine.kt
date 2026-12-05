package au.curatedtech.musictheorymaster.model

import java.util.Locale
import kotlin.math.pow

/**
 * Pure-Kotlin Persian Dastgah & Gusheh Explorer + Studio Microtonal Export Engine (.scl / .kbm / .tun).
 * Covers all 7 principal Dastgahs with quarter-tone koron (-50c) and sori (+50c) tunings
 * and generates standard Scala & AnaMark TUN microtonal bridge files cleanly offline.
 */

data class PersianDastgahSpec(
    val id: String,
    val name: String,
    val principalGushehs: List<String>,
    val stepCents: List<Double>,
    val shahedStepIndex: Int,
    val koronNoteDesc: String,
) {
    val summaryCode: String
        get() = "${PersianDastgahTuningEngine.sevenDastgahs.size}D-$name-${stepCents[1].toInt()}c-SCL"
}

object PersianDastgahTuningEngine {

    val sevenDastgahs: List<PersianDastgahSpec> = listOf(
        PersianDastgahSpec(
            id = "shur",
            name = "Shur",
            principalGushehs = listOf("Daramad", "Salmak", "Shahnaz", "Gereyli"),
            stepCents = listOf(0.0, 150.0, 300.0, 500.0, 700.0, 800.0, 1000.0, 1200.0),
            shahedStepIndex = 3,
            koronNoteDesc = "2nd degree neutral (koron = 150¢)",
        ),
        PersianDastgahSpec(
            id = "segah",
            name = "Segah",
            principalGushehs = listOf("Daramad", "Zabol", "Mokhalef", "Maghlub"),
            stepCents = listOf(0.0, 150.0, 350.0, 500.0, 700.0, 850.0, 1000.0, 1200.0),
            shahedStepIndex = 2,
            koronNoteDesc = "3rd & 6th neutral intervals (350¢ / 850¢)",
        ),
        PersianDastgahSpec(
            id = "chahargah",
            name = "Chahargah",
            principalGushehs = listOf("Daramad", "Zabol", "Hesar", "Mokhalef"),
            stepCents = listOf(0.0, 150.0, 400.0, 500.0, 700.0, 850.0, 1100.0, 1200.0),
            shahedStepIndex = 0,
            koronNoteDesc = "Symmetric 150¢–250¢ neutral tetrachords (koron)",
        ),
        PersianDastgahSpec(
            id = "homayun",
            name = "Homayun",
            principalGushehs = listOf("Daramad", "Chakavak", "Bidad", "Shushtari"),
            stepCents = listOf(0.0, 150.0, 400.0, 500.0, 700.0, 800.0, 1000.0, 1200.0),
            shahedStepIndex = 3,
            koronNoteDesc = "Lower neutral 2nd (150¢) + upper 400¢ M3",
        ),
        PersianDastgahSpec(
            id = "mahur",
            name = "Mahur",
            principalGushehs = listOf("Daramad", "Dad", "Delkash", "Aragh"),
            stepCents = listOf(0.0, 200.0, 400.0, 500.0, 700.0, 900.0, 1100.0, 1200.0),
            shahedStepIndex = 0,
            koronNoteDesc = "Major-frame scale with sori/koron modulation in Delkash",
        ),
        PersianDastgahSpec(
            id = "nava",
            name = "Nava",
            principalGushehs = listOf("Daramad", "Gardaniyeh", "Nahoft", "Neyshaburak"),
            stepCents = listOf(0.0, 150.0, 300.0, 500.0, 700.0, 850.0, 1000.0, 1200.0),
            shahedStepIndex = 3,
            koronNoteDesc = "4th-degree Shahed anchoring Shur/Bayat transitions",
        ),
        PersianDastgahSpec(
            id = "rast_panjgah",
            name = "Rast-Panjgah",
            principalGushehs = listOf("Daramad", "Panjgah", "Oshshaq", "Rak"),
            stepCents = listOf(0.0, 200.0, 350.0, 500.0, 700.0, 900.0, 1050.0, 1200.0),
            shahedStepIndex = 0,
            koronNoteDesc = "Neutral 3rd (350¢) + neutral 7th (1050¢) sori/koron frame",
        ),
    )

    fun buildDastgahFrequenciesHz(spec: PersianDastgahSpec, tonicHz: Double = 261.6256): List<Double> =
        spec.stepCents.map { cents ->
            tonicHz.coerceIn(110.0, 880.0) * 2.0.pow(cents / 1200.0)
        }

    fun exportScalaScl(spec: PersianDastgahSpec = sevenDastgahs.first()): String {
        val sb = StringBuilder()
        sb.append("! mtm_${spec.id}.scl\n")
        sb.append("!\n")
        sb.append("Solfecraft: Music Theory — Dastgah ${spec.name}\n")
        val steps = spec.stepCents.drop(1)
        sb.append(" ${steps.size}\n")
        sb.append("!\n")
        for (c in steps) {
            sb.append(String.format(Locale.US, " %.4f\n", c))
        }
        return sb.toString()
    }

    fun exportScalaKbm(spec: PersianDastgahSpec = sevenDastgahs.first(), referenceMidi: Int = 60, a4Hz: Double = 440.0): String {
        val count = (spec.stepCents.size - 1).coerceAtLeast(1)
        return buildString {
            appendLine("! mtm_${spec.id}.kbm")
            appendLine(count)
            appendLine(0)
            appendLine(127)
            appendLine(referenceMidi.coerceIn(24, 96))
            appendLine(69)
            appendLine(String.format(Locale.US, "%.4f", a4Hz.coerceIn(415.0, 466.0)))
            appendLine(count)
            for (i in 0 until count) appendLine(i)
        }
    }

    fun exportAnaMarkTun(spec: PersianDastgahSpec = sevenDastgahs.first()): String {
        val period = (spec.stepCents.size - 1).coerceAtLeast(1)
        val steps = spec.stepCents.dropLast(1)
        return buildString {
            appendLine("; mtm_${spec.id}.tun (AnaMark V2)")
            appendLine("[Tuning]")
            for (midi in 0..127) {
                val rel = midi - 60
                val oct = Math.floorDiv(rel, period)
                val idx = Math.floorMod(rel, period)
                val noteCents = 6000.0 + oct * 1200.0 + steps[idx]
                appendLine("note $midi=${Math.round(noteCents)}")
            }
        }
    }
}
