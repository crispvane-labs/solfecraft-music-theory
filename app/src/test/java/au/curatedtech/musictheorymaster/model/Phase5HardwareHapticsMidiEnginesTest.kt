package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase5HardwareHapticsMidiEnginesTest {

    @Test
    fun bluetoothLatencyCalibrationTrimsOutliersAndCompensatesTaps() {
        val bt = BluetoothAudioLatencyEngine.calibrateRoute(
            AudioOutputRouteType.BLUETOOTH_A2DP,
            listOf(142, 148, 145, 195, 110),
        )
        assertEquals(145, bt.calibratedOffsetMs)
        assertTrue(bt.muteTapEcho)
        assertEquals(3, bt.trimmedSampleCount)
        assertEquals("BT-145ms-EchoMute", bt.parityToken)
        assertEquals(355L, BluetoothAudioLatencyEngine.compensateTapOnsetMs(500L, bt.calibratedOffsetMs))
        assertEquals(0L, BluetoothAudioLatencyEngine.compensateTapOnsetMs(50L, 145))

        val wired = BluetoothAudioLatencyEngine.calibrateRoute(
            AudioOutputRouteType.WIRED_HEADSET,
            listOf(8, 8, 8, 14, 2),
        )
        assertFalse(wired.muteTapEcho)
        assertEquals("WIRED-8ms-EchoLive", wired.parityToken)
    }

    @Test
    fun tactileHapticsFoldableStylusWakeCommuterWidgetAndMidi2UmpWorkCleanly() {
        val haptics = TactileMetronomeHapticsEngine.buildPolyrhythmSchedule(3, 2, 6, silentAudioMode = true)
        assertEquals(listOf(0, 2, 3, 4), haptics.activeStepIndices)
        assertEquals("3x2-0,2,3,4-HapticSilent", haptics.parityToken)
        assertEquals("PITCH_LOCKED_CONFIRM", TactileMetronomeHapticsEngine.pitchLockCue(-4))
        assertEquals("SHARP_TICK_HIGH", TactileMetronomeHapticsEngine.pitchLockCue(14))

        val tabletop = FoldableTabletopPostureEngine.solveTabletopSplit(840, 408, 432, isHalfOpened = true)
        assertEquals("Tabletop-408/24/408dp", tabletop.parityToken)
        val book = FoldableTabletopPostureEngine.solveBookSplit(880, 428, 452, isHalfOpened = true)
        assertEquals("Book-428/24/428dp", book.parityToken)

        val stylus = StylusNotationHubEngine.anchorStylusPoint(300, 100, 400, 4, 140, 160, 5, hubSlot = 2)
        assertEquals("Stylus-B2.0-S+4-HubD", stylus.parityToken)
        assertEquals(300, StylusNotationHubEngine.projectBeatToCanvasX(stylus.beatTenths, 100, 400, 4))
        assertEquals(600, StylusNotationHubEngine.projectBeatToCanvasX(stylus.beatTenths, 200, 800, 4))

        val wake = WakeSafePracticeSessionEngine.evaluateSession(true, 900_000L, 80, 45)
        assertTrue(wake.keepScreenOnActive)
        assertFalse(wake.autoStopReached)
        assertEquals("Wake45m-1200b", wake.parityToken)
        val capped = WakeSafePracticeSessionEngine.evaluateSession(true, 3_600_000L, 80, 45)
        assertFalse(capped.keepScreenOnActive)
        assertTrue(capped.autoStopReached)

        val commuter = CommuterHandsFreeEarEngine.buildCommuterCycle(8, 60, 4)
        assertEquals("Commuter-4s-minor sixth", commuter.parityToken)
        assertEquals(CommuterMediaAction.NEXT_DRILL, CommuterHandsFreeEarEngine.mapHardwareKeyToAction("MEDIA_NEXT"))

        val widget = HomeWidgetMicroDrillEngine.selectDailyMicroDrill(20791L, 3)
        assertEquals("Widget-Due3-vii°7->I", widget.parityToken)

        val pkt = UsbMidi2UmpDiagnosticsEngine.encodeMidi2NoteOnUmp(0, 0, 60, 0xC000)
        assertEquals("40903C00C0000000", pkt.hexString)
        val decoded = UsbMidi2UmpDiagnosticsEngine.decodeMidi2NoteUmp(pkt.word0, pkt.word1)
        assertEquals(60, decoded?.note)
        assertEquals(0xC000, decoded?.velocity16)
        assertNull(UsbMidi2UmpDiagnosticsEngine.decodeMidi2NoteUmp(0x20903C60, 0))
        assertEquals(
            UsbOtgDiagnosticStatus.USB_MIDI2_UMP_READY,
            UsbMidi2UmpDiagnosticsEngine.evaluateOtgStatus(true, true, 1, 0),
        )
    }

    @Test
    fun phase5CanonicalSixRuntimeParityVectorMatchesContract() {
        val parity = UsbMidi2UmpDiagnosticsEngine.computePhase5ParityVector()
        println("KOTLIN_PHASE5_PARITY=$parity")
        assertEquals(UsbMidi2UmpDiagnosticsEngine.EXPECTED_PHASE5_PARITY, parity)
    }
}
