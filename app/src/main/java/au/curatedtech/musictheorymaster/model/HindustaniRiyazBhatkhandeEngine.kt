package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Hindustani Classical Riyaz & Bhatkhande Notation Engine.
 * Uses strict Bhatkhande capitalization (S r R g G m M P d D n N),
 * all 10 canonical Thaats, Jaati, Saptaks (Mandra/Madhya/Taar), and Ashta Prahar windows.
 */

enum class HindustaniSaptak(val label: String, val octaveOffset: Int, val markDesc: String) {
    Mandra("Mandra (Lower)", -1, "Dot beneath swara (Ṣ)"),
    Madhya("Madhya (Middle)", 0, "Unmarked middle register"),
    Taar("Taar (Upper)", 1, "Dot above swara (Ṡ)"),
}

data class HindustaniThaatSpec(
    val id: String,
    val name: String,
    val semitones: List<Int>,
    val jaati: String,
    val praharWindow: String,
    val chalanPhraseMidis: List<Int>,
)

object HindustaniRiyazBhatkhandeEngine {

    // Strict Bhatkhande 12-semitone convention:
    // Uppercase = Shuddha (plus M = Tivra Ma), Lowercase = Komal (except m = Shuddha Ma).
    val bhatkhande12Table = listOf("S", "r", "R", "g", "G", "m", "M", "P", "d", "D", "n", "N")
    private val westernPcTable = listOf("C", "D♭", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    val tenThaats: List<HindustaniThaatSpec> = listOf(
        HindustaniThaatSpec("bilawal", "Bilawal", listOf(0, 2, 4, 5, 7, 9, 11), "Sampurna (7/7)", "Dawn 06:00–09:00", listOf(60, 62, 64, 65, 67, 69, 71, 72)),
        HindustaniThaatSpec("kalyan", "Kalyan", listOf(0, 2, 4, 6, 7, 9, 11), "Sampurna (7/7)", "Evening 18:00–21:00", listOf(59, 62, 64, 66, 67, 69, 71, 72)),
        HindustaniThaatSpec("khamaj", "Khamaj", listOf(0, 2, 4, 5, 7, 9, 10), "Shadav–Sampurna", "Night 21:00–00:00", listOf(60, 64, 65, 67, 69, 70, 69, 67)),
        HindustaniThaatSpec("bhairav", "Bhairav", listOf(0, 1, 4, 5, 7, 8, 11), "Sampurna (7/7)", "Early Morning 04:00–07:00", listOf(60, 61, 64, 65, 67, 68, 71, 72)),
        HindustaniThaatSpec("poorvi", "Poorvi", listOf(0, 1, 4, 6, 7, 8, 11), "Sampurna (7/7)", "Dusk 16:00–19:00", listOf(60, 61, 64, 66, 67, 68, 71, 72)),
        HindustaniThaatSpec("marwa", "Marwa", listOf(0, 1, 4, 6, 7, 9, 11), "Shadav (P-omitted raga forms)", "Sunset 17:00–20:00", listOf(59, 61, 64, 66, 69, 71, 73, 72)),
        HindustaniThaatSpec("kafi", "Kafi", listOf(0, 2, 3, 5, 7, 9, 10), "Sampurna (7/7)", "Late Night 22:00–02:00", listOf(60, 62, 63, 65, 67, 69, 70, 72)),
        HindustaniThaatSpec("asavari", "Asavari", listOf(0, 2, 3, 5, 7, 8, 10), "Audav–Sampurna", "Late Morning 09:00–12:00", listOf(60, 62, 65, 67, 68, 67, 65, 63)),
        HindustaniThaatSpec("bhairavi", "Bhairavi", listOf(0, 1, 3, 5, 7, 8, 10), "Sampurna (Anytime Finale)", "Morning / Finale", listOf(60, 61, 63, 65, 67, 68, 70, 72)),
        HindustaniThaatSpec("todi", "Todi", listOf(0, 1, 3, 6, 7, 8, 11), "Sampurna (7/7)", "Mid-Morning 09:00–12:00", listOf(60, 61, 63, 66, 67, 68, 71, 72)),
    )

    fun formatBhatkhandeSwaras(semitones: List<Int>): String =
        semitones.joinToString(" ") { s ->
            val clean = ((s % 12) + 12) % 12
            bhatkhande12Table[clean]
        }

    fun formatWesternEquivalent(semitones: List<Int>, saPc: Int = 0): String =
        semitones.joinToString(" ") { s ->
            val clean = ((s + saPc) % 12 + 12) % 12
            westernPcTable[clean]
        }

    fun transposePhraseToSaptak(midis: List<Int>, saptak: HindustaniSaptak): List<Int> =
        midis.map { (it + saptak.octaveOffset * 12).coerceIn(36, 96) }
}
