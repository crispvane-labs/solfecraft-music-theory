package au.curatedtech.musictheorymaster.model

import kotlin.math.pow

data class DragFreeStaveState(
    val slots: List<Int>,
    val activeSlotIndex: Int,
    val minTargetDp: Int,
    val gapDp: Int,
    val maxUndoDepth: Int,
    val undoStack: List<List<Int>>,
    val pointerUpCommitOnly: Boolean,
) {
    val slotFrequenciesHz: List<Double>
        get() = slots.map { midi -> 440.0 * 2.0.pow((midi - 69) / 12.0) }

    val wcag257Compliant: Boolean
        get() = minTargetDp >= 48 && gapDp >= 8 && pointerUpCommitOnly && slots.isNotEmpty()

    val parityToken: String
        get() = "WCAG257-NoDrag1Tap-${minTargetDp}dpGap${gapDp}dp-${slots.size}slots-Undo$maxUndoDepth"
}

/**
 * Feature 76: WCAG 2.2 SC 2.5.7 Drag-Free Single-Tap Stave Builder & Pointer-Safe Verifier.
 * Eliminates drag-and-drop gestures in favor of single-tap slot selection + pitch assignment,
 * enforcing >=48dp touch targets with >=8dp clearance (SC 2.5.8), up-event commit (SC 2.5.2),
 * and a bounded 8-step local undo stack.
 */
object WcagDragFreeSingleTapBuilderEngine {
    const val MIN_MIDI = 36
    const val MAX_MIDI = 84
    const val MAX_UNDO_DEPTH = 8

    fun createState(
        slots: List<Int> = listOf(60, 64, 67, 72),
        activeSlotIndex: Int = 0,
        minTargetDp: Int = 48,
        gapDp: Int = 8,
    ): DragFreeStaveState {
        val cleanSlots = (if (slots.isEmpty()) listOf(60, 64, 67, 72) else slots.take(8))
            .map { it.coerceIn(MIN_MIDI, MAX_MIDI) }
        return DragFreeStaveState(
            slots = cleanSlots,
            activeSlotIndex = activeSlotIndex.coerceIn(0, cleanSlots.lastIndex),
            minTargetDp = minTargetDp.coerceIn(48, 96),
            gapDp = gapDp.coerceIn(8, 24),
            maxUndoDepth = MAX_UNDO_DEPTH,
            undoStack = emptyList(),
            pointerUpCommitOnly = true,
        )
    }

    fun selectSlot(state: DragFreeStaveState, index: Int): DragFreeStaveState =
        state.copy(activeSlotIndex = index.coerceIn(0, state.slots.lastIndex))

    fun tapAssignMidi(state: DragFreeStaveState, midi: Int): DragFreeStaveState {
        val clamped = midi.coerceIn(MIN_MIDI, MAX_MIDI)
        if (state.slots[state.activeSlotIndex] == clamped) return state
        val updated = state.slots.toMutableList().apply { this[state.activeSlotIndex] = clamped }
        val nextUndo = (state.undoStack + listOf(state.slots)).takeLast(state.maxUndoDepth)
        return state.copy(slots = updated, undoStack = nextUndo)
    }

    fun nudgeActiveSlot(state: DragFreeStaveState, semitoneDelta: Int): DragFreeStaveState =
        tapAssignMidi(state, state.slots[state.activeSlotIndex] + semitoneDelta)

    fun undo(state: DragFreeStaveState): DragFreeStaveState {
        if (state.undoStack.isEmpty()) return state
        return state.copy(
            slots = state.undoStack.last(),
            undoStack = state.undoStack.dropLast(1),
        )
    }

    fun formatMidiName(midi: Int): String {
        val names = listOf("C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B")
        val pc = ((midi % 12) + 12) % 12
        val octave = (midi / 12) - 1
        return "${names[pc]}$octave"
    }
}
