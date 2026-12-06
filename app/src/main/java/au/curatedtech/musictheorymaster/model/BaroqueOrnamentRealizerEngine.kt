package au.curatedtech.musictheorymaster.model

/**
 * Feature 97: Zero-Mic Baroque & Classical Ornamentation Realizer (Pre-1931 PD).
 * Realizes historical ornaments (upper-neighbor Baroque trill, upper/lower mordent, 4-note turn)
 * grounded in 1720 public-domain pedagogy with exact MIDI playback and zero mic permission.
 */
data class OrnamentRealization(
    val id: String,
    val name: String,
    val principalMidi: Int,
    val realizedMidi: List<Int>,
    val noteDescription: String
)

data class OrnamentLabReport(
    val catalog: List<OrnamentRealization>,
    val selected: OrnamentRealization,
    val parityToken: String
)

object BaroqueOrnamentRealizerEngine {
    fun buildCatalog(principalMidi: Int = 67): List<OrnamentRealization> {
        val p = principalMidi.coerceIn(48, 84)
        return listOf(
            OrnamentRealization(
                id = "trill_upper",
                name = "Baroque Trill (Upper Neighbor)",
                principalMidi = p,
                realizedMidi = listOf(p + 2, p, p + 2, p, p + 2, p),
                noteDescription = "Starts on the upper auxiliary (+2 st) and alternates smoothly."
            ),
            OrnamentRealization(
                id = "mordent_lower",
                name = "Lower Mordent",
                principalMidi = p,
                realizedMidi = listOf(p, p - 1, p),
                noteDescription = "Quick dip to the lower semitone neighbor and return."
            ),
            OrnamentRealization(
                id = "mordent_upper",
                name = "Inverted Mordent (Pralltriller)",
                principalMidi = p,
                realizedMidi = listOf(p, p + 2, p),
                noteDescription = "Crisp flick to the upper diatonic step and return."
            ),
            OrnamentRealization(
                id = "turn_four",
                name = "4-Note Turn (Gruppetto)",
                principalMidi = p,
                realizedMidi = listOf(p + 2, p, p - 1, p),
                noteDescription = "Circles the principal note: upper -> principal -> lower -> principal."
            )
        )
    }

    fun buildReport(selectedIndex: Int = 0, principalMidi: Int = 67): OrnamentLabReport {
        val list = buildCatalog(principalMidi)
        val sel = list[selectedIndex.coerceIn(0, list.lastIndex)]
        val token = "OrnamentLab-PD1720-${list.size}orn-TrillUpper-NoMic"
        return OrnamentLabReport(catalog = list, selected = sel, parityToken = token)
    }
}
