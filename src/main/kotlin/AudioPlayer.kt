import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import javax.sound.sampled.*
import kotlin.concurrent.thread
import kotlin.math.*

data class SoundscapeAudio(
    val key: String,
    val baseFreq: Float,
    val secondFreq: Float,
    val noiseLevel: Float,
    val lfoRate: Float,
    val durationSec: Int = 120
)

private val soundscapeConfigs = listOf(
    SoundscapeAudio("Rain forest", 180f, 260f, 0.35f, 0.3f),
    SoundscapeAudio("Deep space", 60f, 90f, 0.08f, 0.05f),
    SoundscapeAudio("Café window", 280f, 350f, 0.25f, 0.8f),
    SoundscapeAudio("Ocean cliff", 100f, 150f, 0.4f, 0.15f),
    SoundscapeAudio("Japanese morning", 440f, 660f, 0.05f, 0.4f),
    SoundscapeAudio("Cyber city", 120f, 200f, 0.2f, 0.6f)
)

object AudioPlayer {
    var isPlaying by mutableStateOf(false)
        private set
    var currentTrackKey by mutableStateOf<String?>(null)
        private set
    var progress by mutableStateOf(0f)
        private set
    var currentTimeSec by mutableStateOf(0)
        private set
    var totalTimeSec by mutableStateOf(120)
        private set

    private val lock = Object()
    private var line: SourceDataLine? = null
    private var playThread: Thread? = null
    @Volatile private var stopRequested = false
    private var pausedSampleIdx = 0

    fun play(trackKey: String) {
        if (currentTrackKey == trackKey && isPlaying) {
            pause()
            return
        }
        val resuming = currentTrackKey == trackKey && pausedSampleIdx > 0
        if (!resuming) {
            stop()
            pausedSampleIdx = 0
        } else {
            synchronized(lock) {
                stopRequested = true
                safeCloseLine()
            }
            playThread?.join(500)
        }
        val config = soundscapeConfigs.find { it.key == trackKey } ?: soundscapeConfigs[0]
        totalTimeSec = config.durationSec
        currentTrackKey = trackKey
        isPlaying = true
        stopRequested = false
        val startSample = pausedSampleIdx

        playThread = thread(isDaemon = false, name = "mw-audio") {
            try {
                val sampleRate = 44100f
                val format = AudioFormat(sampleRate, 16, 1, true, false)
                val newLine = AudioSystem.getSourceDataLine(format)
                newLine.open(format, 4096)
                newLine.start()
                synchronized(lock) { line = newLine }

                val totalSamples = (config.durationSec * sampleRate).toInt()
                val bufSize = 2048
                val buf = ByteArray(bufSize * 2)
                var sampleIdx = startSample
                val rng = java.util.Random(trackKey.hashCode().toLong())
                // Fast-forward RNG to match paused position
                repeat(startSample) { rng.nextFloat() }

                while (!stopRequested && sampleIdx < totalSamples) {
                    val samplesToWrite = minOf(bufSize, totalSamples - sampleIdx)
                    for (i in 0 until samplesToWrite) {
                        val t = (sampleIdx + i) / sampleRate
                        val lfo = sin(2.0 * PI * config.lfoRate * t).toFloat() * 0.3f + 0.7f
                        val tone1 = sin(2.0 * PI * config.baseFreq * t).toFloat() * 0.3f * lfo
                        val tone2 = sin(2.0 * PI * config.secondFreq * t).toFloat() * 0.15f * (1f - lfo)
                        val noise = (rng.nextFloat() * 2f - 1f) * config.noiseLevel
                        val fadeIn = minOf(1f, (sampleIdx + i) / (sampleRate * 2f))
                        val sample = ((tone1 + tone2 + noise) * fadeIn * 0.4f * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buf[i * 2] = (sample and 0xFF).toByte()
                        buf[i * 2 + 1] = (sample shr 8 and 0xFF).toByte()
                    }
                    newLine.write(buf, 0, samplesToWrite * 2)
                    sampleIdx += samplesToWrite

                    progress = sampleIdx.toFloat() / totalSamples
                    currentTimeSec = (sampleIdx / sampleRate).toInt()
                }

                if (!stopRequested) {
                    newLine.drain()
                    isPlaying = false
                    progress = 1f
                    pausedSampleIdx = 0
                } else {
                    pausedSampleIdx = sampleIdx
                }
                synchronized(lock) {
                    safeCloseLine()
                }
            } catch (e: Exception) {
                isPlaying = false
                System.err.println("AudioPlayer error: ${e.message}")
            }
        }
    }

    fun pause() {
        stopRequested = true
        isPlaying = false
    }

    fun resume() {
        val key = currentTrackKey ?: return
        play(key)
    }

    fun stop() {
        stopRequested = true
        isPlaying = false
        synchronized(lock) {
            safeCloseLine()
        }
        playThread?.join(500)
        playThread = null
        progress = 0f
        currentTimeSec = 0
        pausedSampleIdx = 0
    }

    private fun safeCloseLine() {
        line?.let {
            try { it.stop(); it.close() } catch (_: Exception) {}
        }
        line = null
    }

    fun playNext() {
        val idx = soundscapeConfigs.indexOfFirst { it.key == currentTrackKey }
        val next = soundscapeConfigs[(idx + 1) % soundscapeConfigs.size]
        play(next.key)
    }

    fun playPrev() {
        val idx = soundscapeConfigs.indexOfFirst { it.key == currentTrackKey }
        val prev = soundscapeConfigs[(idx - 1 + soundscapeConfigs.size) % soundscapeConfigs.size]
        play(prev.key)
    }

    fun togglePlay() {
        if (isPlaying) pause()
        else if (currentTrackKey != null) resume()
        else play(soundscapeConfigs[0].key)
    }

    fun formatTime(sec: Int): String {
        val m = sec / 60
        val s = sec % 60
        return "%d:%02d".format(m, s)
    }
}
