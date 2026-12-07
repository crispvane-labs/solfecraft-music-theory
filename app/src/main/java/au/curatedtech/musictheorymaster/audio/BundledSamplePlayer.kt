package au.curatedtech.musictheorymaster.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/**
 * Offline Safe-SPL audio player for bundled CC0-1.0 VSCO 2 CE Upright Piano WAV samples
 * stored in app/src/main/assets/samples/. Zero network, zero microphone, automatic resource release.
 */
object BundledSampleCatalog {
    const val MAX_SAFE_VOLUME: Float = 0.70f // Safe-SPL -14 LUFS ceiling

    data class BundledWavSample(
        val id: String,
        val label: String,
        val assetPath: String,
    )

    val pianoSamples: List<BundledWavSample> = listOf(
        BundledWavSample("vsco2_038", "Upright Piano Sample 038 (CC0)", "samples/vsco2_piano_038.wav"),
        BundledWavSample("vsco2_042", "Upright Piano Sample 042 (CC0)", "samples/vsco2_piano_042.wav"),
        BundledWavSample("vsco2_044", "Upright Piano Sample 044 (CC0)", "samples/vsco2_piano_044.wav"),
    )

    fun clampVolume(requested: Float): Float = requested.coerceIn(0.0f, MAX_SAFE_VOLUME)
}

class BundledSamplePlayer(context: Context) {
    private val appContext = context.applicationContext
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build(),
        )
        .build()

    private val loadedIds = mutableMapOf<String, Int>()
    private val readyIds = mutableSetOf<Int>()

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                readyIds.add(sampleId)
            }
        }
    }

    fun playAssetSample(assetPath: String, volume: Float = BundledSampleCatalog.MAX_SAFE_VOLUME): Boolean {
        val safeVol = BundledSampleCatalog.clampVolume(volume)
        val existing = loadedIds[assetPath]
        if (existing != null && readyIds.contains(existing)) {
            return soundPool.play(existing, safeVol, safeVol, 1, 0, 1.0f) != 0
        }
        return runCatching {
            val afd = appContext.assets.openFd(assetPath)
            val id = soundPool.load(afd, 1)
            afd.close()
            loadedIds[assetPath] = id
            soundPool.setOnLoadCompleteListener { pool, sampleId, status ->
                if (status == 0) {
                    readyIds.add(sampleId)
                    if (sampleId == id) {
                        pool.play(sampleId, safeVol, safeVol, 1, 0, 1.0f)
                    }
                }
            }
            true
        }.getOrDefault(false)
    }

    fun release() {
        loadedIds.clear()
        readyIds.clear()
        soundPool.release()
    }
}
