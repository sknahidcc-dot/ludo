package com.example

import com.example.domain.rng.FairDiceRoller
import java.security.SecureRandom
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FairDiceRollerTest {

  @Test
  fun `rejection sampling discards bytes 252 through 255 to eliminate modulo bias`() {
    val scriptedBytes = intArrayOf(252, 253, 254, 255, 6) // first 4 rejected, 5th -> (6 % 6) + 1 = 1
    var cursor = 0
    val fakeSecureRandom = object : SecureRandom() {
      override fun nextBytes(bytes: ByteArray) {
        bytes[0] = scriptedBytes[cursor++].toByte()
      }
    }

    val roller = FairDiceRoller(fakeSecureRandom)
    val outcome = roller.roll()

    assertEquals(1, outcome.value)
    assertEquals(4, outcome.rejectedSamples)
  }

  @Test
  fun `boundary byte 251 maps cleanly to 6 without rejection`() {
    val fakeSecureRandom = object : SecureRandom() {
      override fun nextBytes(bytes: ByteArray) {
        bytes[0] = 251.toByte()
      }
    }

    val roller = FairDiceRoller(fakeSecureRandom)
    val outcome = roller.roll()

    assertEquals(6, outcome.value)
    assertEquals(0, outcome.rejectedSamples)
  }

  @Test
  fun `60000 rolls produce all faces 1 to 6 with unbiased distribution`() {
    val roller = FairDiceRoller()
    val counts = IntArray(7)
    val total = 60_000

    repeat(total) {
      val outcome = roller.roll()
      assertTrue(outcome.value in 1..6)
      counts[outcome.value]++
    }

    val expected = total / 6.0
    var chiSquare = 0.0
    for (face in 1..6) {
      val diff = counts[face] - expected
      chiSquare += (diff * diff) / expected
    }
    // 5 degrees of freedom: critical value at p=0.001 is 20.515
    assertTrue("Chi-square too high ($chiSquare): ${counts.toList()}", chiSquare < 25.0)
  }
}
