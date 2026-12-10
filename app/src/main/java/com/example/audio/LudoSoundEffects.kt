package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

interface LudoSoundEffects {
  fun setMuted(muted: Boolean)
  fun playDiceRoll()
  fun playTokenStep()
  fun playCapture()
  fun playHomeGoal()
  fun playVictory()
  fun release()
}

object NoOpLudoSoundEffects : LudoSoundEffects {
  override fun setMuted(muted: Boolean) = Unit
  override fun playDiceRoll() = Unit
  override fun playTokenStep() = Unit
  override fun playCapture() = Unit
  override fun playHomeGoal() = Unit
  override fun playVictory() = Unit
  override fun release() = Unit
}

/**
 * Low-latency synthesized classic tabletop Ludo sound effects powered by [SoundPool].
 *
 * Tuned for warm, snappy, classic mobile-Ludo audio cues:
 * - Dice roll: rhythmic multi-clack wooden rattle + crisp landing snap
 * - Token step: signature bouncy upward-pop marimba/bubble "tok" per square
 * - Capture (cut): snappy downward slide-whistle + comic thud
 * - Home goal: sparkling ascending 4-note arpeggio chime
 * - Victory: celebratory major fanfare chord
 */
class AndroidLudoSoundEffects(context: Context) : LudoSoundEffects {

  private var muted: Boolean = false
  private var soundPool: SoundPool? = null
  private var diceRollId: Int = 0
  private var tokenStepId: Int = 0
  private var captureId: Int = 0
  private var homeGoalId: Int = 0
  private var victoryId: Int = 0

  init {
    try {
      val attrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
      val pool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(attrs)
        .build()

      val cacheDir = File(context.cacheDir, "ludo_sfx_v2").apply { mkdirs() }
      diceRollId = loadWave(pool, File(cacheDir, "dice_roll.wav"), generateDiceRollPcm())
      tokenStepId = loadWave(pool, File(cacheDir, "token_step.wav"), generateTokenStepPcm())
      captureId = loadWave(pool, File(cacheDir, "token_capture.wav"), generateCapturePcm())
      homeGoalId = loadWave(pool, File(cacheDir, "home_goal.wav"), generateHomeGoalPcm())
      victoryId = loadWave(pool, File(cacheDir, "victory.wav"), generateVictoryPcm())

      soundPool = pool
    } catch (_: Throwable) {
      soundPool = null
    }
  }

  override fun setMuted(muted: Boolean) {
    this.muted = muted
  }

  override fun playDiceRoll() = play(diceRollId, volume = 0.88f, rate = 1.0f)

  override fun playTokenStep() = play(tokenStepId, volume = 0.85f, rate = 1.0f)

  override fun playCapture() = play(captureId, volume = 0.95f, rate = 1.0f)

  override fun playHomeGoal() = play(homeGoalId, volume = 0.92f, rate = 1.0f)

  override fun playVictory() = play(victoryId, volume = 0.96f, rate = 1.0f)

  override fun release() {
    try {
      soundPool?.release()
    } catch (_: Throwable) {
    }
    soundPool = null
  }

  private fun play(soundId: Int, volume: Float, rate: Float) {
    if (muted || soundId == 0) return
    try {
      soundPool?.play(soundId, volume, volume, 1, 0, rate)
    } catch (_: Throwable) {
    }
  }

  private fun loadWave(pool: SoundPool, file: File, samples: ShortArray): Int {
    writeWavFile(file, samples, SAMPLE_RATE)
    return pool.load(file.absolutePath, 1)
  }

  private fun generateDiceRollPcm(): ShortArray {
    // Classic dice-cup rattle: 6 rapid wooden/plastic clicks + crisp final land pop
    val durationSec = 0.30f
    val totalSamples = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(totalSamples)
    val rng = Random(108)
    val hitTimes = floatArrayOf(0.0f, 0.038f, 0.080f, 0.128f, 0.178f, 0.232f)
    val hitFreqs = floatArrayOf(890f, 1120f, 760f, 1020f, 840f, 640f)
    val hitAmps = floatArrayOf(0.75f, 0.65f, 0.82f, 0.72f, 0.88f, 1.0f)

    for (i in 0 until totalSamples) {
      val t = i.toFloat() / SAMPLE_RATE
      var sum = 0.0
      for (h in hitTimes.indices) {
        val dt = t - hitTimes[h]
        if (dt >= 0f && dt < 0.052f) {
          val isFinal = h == hitTimes.lastIndex
          val env = exp(-dt * if (isFinal) 75.0 else 115.0)
          val resonance = sin(2.0 * PI * hitFreqs[h] * dt) * 0.62 +
            sin(2.0 * PI * (hitFreqs[h] * 1.56) * dt) * 0.28 +
            sin(2.0 * PI * (hitFreqs[h] * 0.52) * dt) * 0.18
          val snap = (rng.nextDouble() * 2.0 - 1.0) * exp(-dt * 260.0) * 0.42
          sum += (resonance + snap) * env * hitAmps[h]
        }
      }
      out[i] = clampToShort(sum * 0.56)
    }
    return out
  }

  private fun generateTokenStepPcm(): ShortArray {
    // Signature classic Ludo bouncy pop ("bloop-tok") on every square step
    val durationSec = 0.062f
    val totalSamples = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(totalSamples)
    var phase = 0.0
    for (i in 0 until totalSamples) {
      val t = i.toFloat() / SAMPLE_RATE
      val p = (t / durationSec).toDouble()
      // Quick upward pitch bend (390 -> 740 Hz) then slight settle (660 Hz)
      val freq = if (p < 0.45) {
        390.0 + (350.0 * (p / 0.45))
      } else {
        740.0 - (80.0 * ((p - 0.45) / 0.55))
      }
      phase += 2.0 * PI * freq / SAMPLE_RATE
      val attack = if (t < 0.004f) (t / 0.004f).toDouble() else 1.0
      val env = attack * exp(-t * 54.0)
      val wave = sin(phase) * 0.84 + sin(phase * 2.0) * 0.16
      out[i] = clampToShort(wave * env * 0.82)
    }
    return out
  }

  private fun generateCapturePcm(): ShortArray {
    // Classic dramatic cut/capture: sharp comic impact + rapid downward slide + punchy thud
    val durationSec = 0.36f
    val totalSamples = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(totalSamples)
    var slidePhase = 0.0
    var thudPhase = 0.0
    for (i in 0 until totalSamples) {
      val t = i.toFloat() / SAMPLE_RATE
      val p = (t / durationSec).toDouble()
      val slideFreq = 1280.0 * exp(-p * 2.05) + 140.0
      val thudFreq = 220.0 * exp(-p * 1.6) + 55.0
      slidePhase += 2.0 * PI * slideFreq / SAMPLE_RATE
      thudPhase += 2.0 * PI * thudFreq / SAMPLE_RATE

      val slideEnv = exp(-t * 9.0)
      val thudEnv = exp(-t * 16.0)
      val punch = sin(slidePhase) * slideEnv * 0.54 +
        sin(thudPhase) * thudEnv * 0.60
      out[i] = clampToShort(punch * 0.88)
    }
    return out
  }

  private fun generateHomeGoalPcm(): ShortArray {
    // Sparkling ascending 4-note chime when a token enters Home
    val notes = doubleArrayOf(659.25, 830.61, 987.77, 1318.51) // E5 G#5 B5 E6
    val starts = floatArrayOf(0.0f, 0.055f, 0.11f, 0.165f)
    val durationSec = 0.46f
    val totalSamples = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(totalSamples)

    for (i in 0 until totalSamples) {
      val t = i.toFloat() / SAMPLE_RATE
      var sum = 0.0
      for (n in notes.indices) {
        val dt = t - starts[n]
        if (dt >= 0f) {
          val decay = if (n == notes.lastIndex) 7.5 else 13.0
          val env = exp(-dt * decay)
          sum += (sin(2.0 * PI * notes[n] * dt) * 0.72 +
            sin(2.0 * PI * notes[n] * 2.0 * dt) * 0.22) * env
        }
      }
      out[i] = clampToShort(sum * 0.56)
    }
    return out
  }

  private fun generateVictoryPcm(): ShortArray {
    // Celebratory fanfare arpeggio + sustained chord
    val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51)
    val starts = floatArrayOf(0.0f, 0.09f, 0.18f, 0.28f, 0.38f)
    val durationSec = 0.85f
    val totalSamples = (SAMPLE_RATE * durationSec).toInt()
    val out = ShortArray(totalSamples)

    for (i in 0 until totalSamples) {
      val t = i.toFloat() / SAMPLE_RATE
      var sum = 0.0
      for (n in notes.indices) {
        val dt = t - starts[n]
        if (dt >= 0f) {
          val decay = if (n >= 3) 4.2 else 9.5
          val env = exp(-dt * decay)
          sum += (sin(2.0 * PI * notes[n] * dt) * 0.72 +
            sin(2.0 * PI * notes[n] * 2.0 * dt) * 0.24) * env
        }
      }
      out[i] = clampToShort(sum * 0.50)
    }
    return out
  }

  private fun clampToShort(value: Double): Short {
    val scaled = (value * Short.MAX_VALUE).toInt()
    return scaled.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
  }

  private fun writeWavFile(file: File, samples: ShortArray, sampleRate: Int) {
    val dataBytes = samples.size * 2
    val bos = ByteArrayOutputStream(44 + dataBytes)
    fun writeStr(s: String) = bos.write(s.toByteArray(Charsets.US_ASCII))
    fun writeIntLE(v: Int) {
      bos.write(v and 0xFF)
      bos.write((v shr 8) and 0xFF)
      bos.write((v shr 16) and 0xFF)
      bos.write((v shr 24) and 0xFF)
    }
    fun writeShortLE(v: Int) {
      bos.write(v and 0xFF)
      bos.write((v shr 8) and 0xFF)
    }

    writeStr("RIFF")
    writeIntLE(36 + dataBytes)
    writeStr("WAVE")
    writeStr("fmt ")
    writeIntLE(16)
    writeShortLE(1)
    writeShortLE(1)
    writeIntLE(sampleRate)
    writeIntLE(sampleRate * 2)
    writeShortLE(2)
    writeShortLE(16)
    writeStr("data")
    writeIntLE(dataBytes)
    for (s in samples) {
      writeShortLE(s.toInt())
    }

    FileOutputStream(file).use { it.write(bos.toByteArray()) }
  }

  companion object {
    private const val SAMPLE_RATE = 22050
  }
}
