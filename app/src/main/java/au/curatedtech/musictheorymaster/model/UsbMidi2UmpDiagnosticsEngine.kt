package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Android 13+ USB-MIDI 2.0 UMP (Universal MIDI Packet), MIDI-Out & OTG Diagnostics Engine.
 * Encodes/decodes 32-bit (MT=0x2) and 64-bit (MT=0x4) UMP channel voice packets with strict bounds safety
 * and computes the canonical Phase 5 (v26) 6-runtime parity vector.
 */

data class Midi2UmpPacket64(
    val word0: Int,
    val word1: Int,
    val hexString: String,
)

data class DecodedMidi2UmpNote(
    val messageType: Int,
    val group: Int,
    val channel: Int,
    val isNoteOn: Boolean,
    val note: Int,
    val velocity16: Int,
)

enum class UsbOtgDiagnosticStatus(val label: String) {
    USB_MIDI2_UMP_READY("USB-MIDI 2.0 UMP Ready"),
    USB_MIDI1_FALLBACK("USB-MIDI 1.0 Byte-Stream Ready"),
    OTG_STANDBY("USB-OTG Host Ready (Connect Cable)"),
    MIDI_UNSUPPORTED("USB-MIDI Not Reported on Host"),
}

object UsbMidi2UmpDiagnosticsEngine {

    const val EXPECTED_PHASE5_PARITY =
        "BT-145ms-EchoMute|3x2-0,2,3,4-HapticSilent|Tabletop-408/24/408dp|Stylus-B2.0-S+4-HubD|Wake45m-1200b|Commuter-4s-minor sixth|Widget-Due3-vii°7->I|UMP64-40903C00C0000000-N60"

    fun formatUInt32Hex(word: Int): String =
        word.toUInt().toString(16).uppercase().padStart(8, '0')

    fun encodeMidi2NoteOnUmp(
        group: Int = 0,
        channel: Int = 0,
        note: Int = 60,
        velocity16: Int = 0xC000,
        attributeType: Int = 0,
        attributeData: Int = 0,
    ): Midi2UmpPacket64 {
        val g = group and 0x0F
        val ch = channel and 0x0F
        val n = note.coerceIn(0, 127)
        val attr = attributeType and 0xFF
        val vel = velocity16.coerceIn(0, 0xFFFF)
        val data = attributeData and 0xFFFF
        val word0 = (0x4 shl 28) or (g shl 24) or (0x9 shl 20) or (ch shl 16) or (n shl 8) or attr
        val word1 = (vel shl 16) or data
        val hex = formatUInt32Hex(word0) + formatUInt32Hex(word1)
        return Midi2UmpPacket64(word0 = word0, word1 = word1, hexString = hex)
    }

    fun encodeMidi1InUmp32NoteOn(
        group: Int = 0,
        channel: Int = 0,
        note: Int = 60,
        velocity7: Int = 96,
    ): Int {
        val g = group and 0x0F
        val ch = channel and 0x0F
        val n = note.coerceIn(0, 127)
        val vel = velocity7.coerceIn(0, 127)
        return (0x2 shl 28) or (g shl 24) or (0x9 shl 20) or (ch shl 16) or (n shl 8) or vel
    }

    fun decodeMidi2NoteUmp(word0: Int, word1: Int): DecodedMidi2UmpNote? {
        val mt = (word0 ushr 28) and 0x0F
        if (mt != 0x4) return null
        val status = (word0 ushr 20) and 0x0F
        if (status != 0x9 && status != 0x8) return null
        val group = (word0 ushr 24) and 0x0F
        val channel = (word0 ushr 16) and 0x0F
        val note = (word0 ushr 8) and 0x7F
        val velocity16 = (word1 ushr 16) and 0xFFFF
        return DecodedMidi2UmpNote(
            messageType = mt,
            group = group,
            channel = channel,
            isNoteOn = status == 0x9 && velocity16 > 0,
            note = note,
            velocity16 = velocity16,
        )
    }

    fun encodeChordMidiOutPackets(notes: List<Int>, velocity16: Int = 0xC000): List<Midi2UmpPacket64> =
        notes.take(12).map { n -> encodeMidi2NoteOnUmp(note = n, velocity16 = velocity16) }

    fun evaluateOtgStatus(
        hasMidiFeature: Boolean,
        hasUsbHost: Boolean,
        umpDeviceCount: Int,
        byteStreamDeviceCount: Int,
    ): UsbOtgDiagnosticStatus = when {
        !hasMidiFeature -> UsbOtgDiagnosticStatus.MIDI_UNSUPPORTED
        umpDeviceCount > 0 -> UsbOtgDiagnosticStatus.USB_MIDI2_UMP_READY
        byteStreamDeviceCount > 0 -> UsbOtgDiagnosticStatus.USB_MIDI1_FALLBACK
        hasUsbHost -> UsbOtgDiagnosticStatus.OTG_STANDBY
        else -> UsbOtgDiagnosticStatus.MIDI_UNSUPPORTED
    }

    fun parityTokenFor(note: Int = 60, velocity16: Int = 0xC000): String {
        val pkt = encodeMidi2NoteOnUmp(group = 0, channel = 0, note = note, velocity16 = velocity16)
        val decoded = decodeMidi2NoteUmp(pkt.word0, pkt.word1)
        val n = decoded?.note ?: -1
        return "UMP64-${pkt.hexString}-N$n"
    }

    fun computePhase5ParityVector(): String {
        val t1 = BluetoothAudioLatencyEngine.calibrateRoute(
            AudioOutputRouteType.BLUETOOTH_A2DP,
            listOf(142, 148, 145, 195, 110),
        ).parityToken
        val t2 = TactileMetronomeHapticsEngine.buildPolyrhythmSchedule(
            primaryPulses = 3,
            secondaryPulses = 2,
            cycleSteps = 6,
            silentAudioMode = true,
        ).parityToken
        val t3 = FoldableTabletopPostureEngine.solveTabletopSplit(
            totalHeightDp = 840,
            hingeTopDp = 408,
            hingeBottomDp = 432,
            isHalfOpened = true,
        ).parityToken
        val t4 = StylusNotationHubEngine.anchorStylusPoint(
            xPx = 300,
            measureStartPx = 100,
            measureWidthPx = 400,
            beatsPerBar = 4,
            yPx = 140,
            middleCYpx = 160,
            halfSpacePx = 5,
            hubSlot = 2,
        ).parityToken
        val t5 = WakeSafePracticeSessionEngine.evaluateSession(
            active = true,
            elapsedMs = 900_000L,
            bpm = 80,
            capMinutes = 45,
        ).parityToken
        val t6 = CommuterHandsFreeEarEngine.buildCommuterCycle(
            intervalSemitones = 8,
            rootMidi = 60,
            thinkPauseSec = 4,
        ).parityToken
        val t7 = HomeWidgetMicroDrillEngine.selectDailyMicroDrill(
            epochDay = 20791L,
            dueWeakSpotCount = 3,
        ).parityToken
        val t8 = parityTokenFor(note = 60, velocity16 = 0xC000)
        return listOf(t1, t2, t3, t4, t5, t6, t7, t8).joinToString("|")
    }
}
