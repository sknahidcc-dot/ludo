package com.example

import com.example.audio.LudoSoundEffects
import com.example.domain.ludo.PlayerColor
import com.example.domain.ludo.PlayerSeat
import com.example.domain.ludo.SeatControl
import com.example.domain.ludo.TokenState
import com.example.domain.ludo.TurnPhase
import com.example.domain.rng.DiceRollOutcome
import com.example.domain.rng.DiceRoller
import com.example.ui.LudoViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class RecordingSoundEffects : LudoSoundEffects {
  val events = mutableListOf<String>()
  var mutedState = false
  override fun setMuted(muted: Boolean) { mutedState = muted }
  override fun playDiceRoll() { events.add("dice") }
  override fun playTokenStep() { events.add("step") }
  override fun playCapture() { events.add("capture") }
  override fun playHomeGoal() { events.add("goal") }
  override fun playVictory() { events.add("victory") }
  override fun release() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class LudoViewModelTest {

  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `human rolls 6 via own corner die auto-moves first token and plays dice plus step sounds`() = runTest {
    val scripted = ArrayDeque(listOf(6))
    val roller = object : DiceRoller {
      override fun roll(): DiceRollOutcome = DiceRollOutcome(scripted.removeFirst(), 0)
    }
    val sfx = RecordingSoundEffects()

    val vm = LudoViewModel(diceRoller = roller, soundEffects = sfx, enableAnimations = false)
    // Tapping non-turn GREEN die should be ignored
    vm.rollDiceFor(PlayerColor.GREEN)
    advanceUntilIdle()
    assertTrue(sfx.events.isEmpty())

    // Tapping active RED die rolls
    vm.rollDiceFor(PlayerColor.RED)
    advanceUntilIdle()

    val state = vm.uiState.value.gameState
    assertEquals(PlayerColor.RED, state.currentTurnColor)
    assertEquals(TurnPhase.WAITING_FOR_ROLL, state.phase)
    assertEquals(1, state.consecutiveSixes)
    assertEquals(1, state.tokensFor(PlayerColor.RED).count { it.progress == TokenState.START_PROGRESS })
    assertEquals(listOf("dice", "step"), sfx.events)
  }

  @Test
  fun `bot automatically rolls and passes turn back to human when no legal moves`() = runTest {
    val scripted = ArrayDeque(listOf(3, 2))
    val roller = object : DiceRoller {
      override fun roll(): DiceRollOutcome = DiceRollOutcome(scripted.removeFirst(), 0)
    }
    val sfx = RecordingSoundEffects()

    val vm = LudoViewModel(diceRoller = roller, soundEffects = sfx, enableAnimations = false)
    vm.startNewMatch(
      listOf(
        PlayerSeat(PlayerColor.RED, SeatControl.HUMAN, "Red"),
        PlayerSeat(PlayerColor.GREEN, SeatControl.OFF, "Green"),
        PlayerSeat(PlayerColor.YELLOW, SeatControl.BOT, "Bot (Yellow)"),
        PlayerSeat(PlayerColor.BLUE, SeatControl.OFF, "Blue"),
      ),
    )

    vm.rollDiceFor(PlayerColor.RED)
    advanceUntilIdle()

    val state = vm.uiState.value.gameState
    assertEquals(PlayerColor.RED, state.currentTurnColor)
    assertEquals(TurnPhase.WAITING_FOR_ROLL, state.phase)
    assertEquals(2, state.rollStats.totalRolls)
    assertEquals(listOf("dice", "dice"), sfx.events)
    assertTrue(scripted.isEmpty())
  }
}
