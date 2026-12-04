package au.curatedtech.musictheorymaster.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import java.util.concurrent.Executors

class CadenceSoundEngine(
    context: Context? = null,
) {

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var chimesEnabled: Boolean = true

    @Volatile
    var activeVoice: SynthVoice = SynthVoice.AcousticGrand

    @Volatile
    var concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ

    @Volatile
    var lowLatencyFastMixerEnabled: Boolean = true

    private fun buildSafeStaticAudioTrack(
        attributes: AudioAttributes,
        format: AudioFormat,
        bufferBytes: Int,
    ): AudioTrack {
        if (lowLatencyFastMixerEnabled) {
            val fastTrack = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(attributes)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                    .build()
            }.getOrNull()
            if (fastTrack != null) return fastTrack
        }
        return AudioTrack.Builder()
            .setAudioAttributes(attributes)
            .setAudioFormat(format)
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_NONE)
            .build()
    }

    private val audioManager: AudioManager? =
        context?.applicationContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var activeFocusRequest: AudioFocusRequest? = null

    private val executor = Executors.newSingleThreadExecutor()
    private val lock = Any()
    private var currentTrack: AudioTrack? = null
    private var droneTrack: AudioTrack? = null

    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        if (focusChange == AudioManager.AUDIOFOCUS_LOSS || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            stopAllActiveAudio()
        }
    }

    private fun requestFocusLocked(sustained: Boolean) {
        val manager = audioManager ?: return
        val gainType = if (sustained) AudioManager.AUDIOFOCUS_GAIN else AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
        val req = AudioFocusRequest.Builder(gainType)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            .setOnAudioFocusChangeListener(audioFocusListener)
            .build()
        activeFocusRequest?.let { prev -> runCatching { manager.abandonAudioFocusRequest(prev) } }
        activeFocusRequest = req
        runCatching { manager.requestAudioFocus(req) }
    }

    private fun abandonFocusLocked() {
        val manager = audioManager ?: return
        val req = activeFocusRequest ?: return
        activeFocusRequest = null
        runCatching { manager.abandonAudioFocusRequest(req) }
    }

    private val primaryClickPcm by lazy {
        PianoSynthesizer.synthesizeMetronomeClick(MetronomeBeatAccent.Primary)
    }
    private val secondaryClickPcm by lazy {
        PianoSynthesizer.synthesizeMetronomeClick(MetronomeBeatAccent.Secondary)
    }
    private val regularClickPcm by lazy {
        PianoSynthesizer.synthesizeMetronomeClick(MetronomeBeatAccent.Regular)
    }
    private val polyHighClickPcm by lazy {
        PianoSynthesizer.synthesizePolyrhythmClick(isHighVoice = true)
    }
    private val polyLowClickPcm by lazy {
        PianoSynthesizer.synthesizePolyrhythmClick(isHighVoice = false)
    }
    private val polyBothClickPcm by lazy {
        PianoSynthesizer.synthesizePolyrhythmMixedPulse(playHigh = true, playLow = true)
    }

    fun playNote(midiNote: Int, durationMs: Int = 680) {
        playNoteWithVoice(midiNote = midiNote, voice = activeVoice, durationMs = durationMs)
    }

    fun playNoteWithVoice(
        midiNote: Int,
        voice: SynthVoice = activeVoice,
        durationMs: Int = 680,
    ) {
        if (!soundEnabled) return
        val a4 = concertA4Hz
        submitPlayback {
            PianoSynthesizer.synthesizeNote(
                midiNote = midiNote,
                durationMs = durationMs,
                voice = voice,
                concertA4Hz = a4,
            )
        }
    }

    fun playChord(midiNotes: List<Int>, arpeggiated: Boolean = false) {
        if (!soundEnabled || midiNotes.isEmpty()) return
        val voice = activeVoice
        val a4 = concertA4Hz
        submitPlayback {
            PianoSynthesizer.synthesizeChord(
                midiNotes = midiNotes,
                durationMs = if (arpeggiated) 1250 else 1000,
                arpeggioDelayMs = if (arpeggiated) 160 else 0,
                voice = voice,
                concertA4Hz = a4,
            )
        }
    }

    fun playFrequencies(frequenciesHz: List<Double>, arpeggiated: Boolean = false) {
        if (!soundEnabled || frequenciesHz.isEmpty()) return
        val voice = activeVoice
        submitPlayback {
            PianoSynthesizer.synthesizeFrequencies(
                frequenciesHz = frequenciesHz,
                durationMs = 1600,
                arpeggioDelayMs = if (arpeggiated) 180 else 0,
                voice = voice,
            )
        }
    }

    fun playSequence(chords: List<List<Int>>, stepDurationMs: Int = 460) {
        if (!soundEnabled || chords.isEmpty()) return
        val voice = activeVoice
        val a4 = concertA4Hz
        submitPlayback {
            PianoSynthesizer.synthesizeSequence(
                chords = chords,
                stepDurationMs = stepDurationMs,
                gapMs = 35,
                voice = voice,
                concertA4Hz = a4,
            )
        }
    }

    fun playExpressiveDemo(events: List<ExpressiveNoteEvent>) {
        if (!soundEnabled || events.isEmpty()) return
        val voice = activeVoice
        val a4 = concertA4Hz
        submitPlayback {
            PianoSynthesizer.synthesizeExpressiveDemo(
                events = events,
                voice = voice,
                concertA4Hz = a4,
            )
        }
    }

    fun playMetronomeTick(accent: Boolean) {
        playMetronomeTick(
            if (accent) MetronomeBeatAccent.Primary else MetronomeBeatAccent.Regular,
        )
    }

    fun playMetronomeTick(accent: MetronomeBeatAccent) {
        if (!soundEnabled) return
        val pcm = when (accent) {
            MetronomeBeatAccent.Primary -> primaryClickPcm
            MetronomeBeatAccent.Secondary -> secondaryClickPcm
            MetronomeBeatAccent.Regular -> regularClickPcm
        }
        submitPlayback { pcm }
    }

    fun playPolyrhythmVoice(playHigh: Boolean, playLow: Boolean = false) {
        if (!soundEnabled || (!playHigh && !playLow)) return
        val pcm = when {
            playHigh && playLow -> polyBothClickPcm
            playHigh -> polyHighClickPcm
            else -> polyLowClickPcm
        }
        submitPlayback { pcm }
    }

    fun playRhythmDictation(
        onsetSteps: List<Int>,
        totalSteps: Int,
        stepDurationMs: Int = 220,
        includeMetronomePulse: Boolean = false,
        pulseIntervalSteps: Int = 2,
    ) {
        if (!soundEnabled) return
        submitPlayback {
            PianoSynthesizer.synthesizeRhythmDictation(
                onsetSteps = onsetSteps,
                totalSteps = totalSteps,
                stepDurationMs = stepDurationMs,
                includeMetronomePulse = includeMetronomePulse,
                pulseIntervalSteps = pulseIntervalSteps,
            )
        }
    }

    fun playSuccessChime() {
        if (!soundEnabled || !chimesEnabled) return
        val voice = activeVoice
        submitPlayback(isFeedbackChime = true) {
            PianoSynthesizer.synthesizeChord(
                midiNotes = listOf(72, 76, 79),
                durationMs = 700,
                arpeggioDelayMs = 85,
                voice = voice,
            )
        }
    }

    fun playErrorTone() {
        if (!soundEnabled || !chimesEnabled) return
        submitPlayback(isFeedbackChime = true) {
            PianoSynthesizer.synthesizeChord(
                midiNotes = listOf(52, 53),
                durationMs = 320,
                arpeggioDelayMs = 0,
            )
        }
    }

    private fun submitPlayback(
        isFeedbackChime: Boolean = false,
        renderPcm: () -> ShortArray,
    ) {
        if (executor.isShutdown) return
        executor.execute {
            if (!soundEnabled) return@execute
            if (isFeedbackChime && !chimesEnabled) return@execute
            val pcm = renderPcm()
            if (pcm.isEmpty()) return@execute
            playStaticBuffer(pcm)
        }
    }

    private fun playStaticBuffer(pcm: ShortArray) {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val format = AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(PianoSynthesizer.DEFAULT_SAMPLE_RATE)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        val track = buildSafeStaticAudioTrack(
            attributes = attributes,
            format = format,
            bufferBytes = pcm.size * 2,
        )

        synchronized(lock) {
            requestFocusLocked(sustained = false)
            stopAndReleaseLocked()
            currentTrack = track
        }
        runCatching {
            track.write(pcm, 0, pcm.size)
            track.play()
        }.onFailure {
            synchronized(lock) {
                if (currentTrack === track) {
                    currentTrack = null
                }
            }
            runCatching { track.release() }
        }
    }

    private fun stopAndReleaseLocked() {
        val existing = currentTrack ?: return
        currentTrack = null
        runCatching {
            if (existing.playState == AudioTrack.PLAYSTATE_PLAYING) {
                existing.stop()
            }
        }
        runCatching { existing.release() }
    }

    private fun stopAndReleaseDroneLocked() {
        val existing = droneTrack ?: return
        droneTrack = null
        runCatching {
            if (existing.playState == AudioTrack.PLAYSTATE_PLAYING) {
                existing.stop()
            }
        }
        runCatching { existing.release() }
    }

    fun startDrone(
        rootMidi: Int,
        includeFifth: Boolean = true,
    ) {
        if (!soundEnabled || executor.isShutdown) return
        val a4 = concertA4Hz
        executor.execute {
            if (!soundEnabled) return@execute
            val pcm = PianoSynthesizer.synthesizeDroneLoop(
                rootMidi = rootMidi,
                includeFifth = includeFifth,
                concertA4Hz = a4,
            )
            if (pcm.isEmpty()) return@execute
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val format = AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(PianoSynthesizer.DEFAULT_SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            val track = AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            synchronized(lock) {
                requestFocusLocked(sustained = true)
                stopAndReleaseDroneLocked()
                droneTrack = track
            }
            runCatching {
                track.write(pcm, 0, pcm.size)
                track.setLoopPoints(0, pcm.size, -1)
                track.play()
            }.onFailure {
                synchronized(lock) {
                    if (droneTrack === track) droneTrack = null
                }
                runCatching { track.release() }
            }
        }
    }

    fun stopDrone() {
        synchronized(lock) {
            stopAndReleaseDroneLocked()
            if (currentTrack == null) {
                abandonFocusLocked()
            }
        }
    }

    fun stopAllActiveAudio() {
        synchronized(lock) {
            stopAndReleaseLocked()
            stopAndReleaseDroneLocked()
            abandonFocusLocked()
        }
    }

    fun release() {
        stopAllActiveAudio()
        executor.shutdownNow()
    }
}
