package com.example.domain.rng

import java.security.SecureRandom

/**
 * Result of a single cryptographically unbiased 6-sided die roll.
 */
data class DiceRollOutcome(
  val value: Int,
  val rejectedSamples: Int,
)

/**
 * Interface for rolling a 6-sided die, enabling deterministic testing while
 * keeping production gameplay strictly tied to [FairDiceRoller].
 */
interface DiceRoller {
  fun roll(): DiceRollOutcome
}

/**
 * Cryptographically strong, 100% unbiased 1..6 dice roller.
 *
 * Uses [SecureRandom] (OS CSPRNG) with rejection sampling on unsigned bytes [0, 255].
 * Because 256 is not divisible by 6, values >= 252 (6 * 42) are discarded and
 * resampled so each face 1..6 has an exact probability of 42/256 (1/6 after conditioning).
 *
 * Zero modulo bias. Zero state memory between rolls. Zero pity/streak/rubber-banding.
 */
class FairDiceRoller(
  private val secureRandom: SecureRandom = SecureRandom(),
) : DiceRoller {

  override fun roll(): DiceRollOutcome {
    val buffer = ByteArray(1)
    var rejected = 0
    while (true) {
      secureRandom.nextBytes(buffer)
      val unsignedSample = buffer[0].toInt() and 0xFF
      if (unsignedSample < REJECTION_THRESHOLD) {
        return DiceRollOutcome(
          value = (unsignedSample % DIE_SIDES) + 1,
          rejectedSamples = rejected,
        )
      }
      rejected++
    }
  }

  companion object {
    const val DIE_SIDES = 6
    const val REJECTION_THRESHOLD = 252 // Largest multiple of 6 <= 256 (42 * 6)
  }
}
