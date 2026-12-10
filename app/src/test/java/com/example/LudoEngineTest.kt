package com.example

import com.example.domain.ludo.LudoBoardGeometry
import com.example.domain.ludo.LudoEngine
import com.example.domain.ludo.PlayerColor
import com.example.domain.ludo.PlayerSeat
import com.example.domain.ludo.SeatControl
import com.example.domain.ludo.TokenState
import com.example.domain.ludo.TurnPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LudoEngineTest {

  private fun twoPlayerSeats() = listOf(
    PlayerSeat(PlayerColor.RED, SeatControl.HUMAN, "Red"),
    PlayerSeat(PlayerColor.GREEN, SeatControl.OFF, "Green"),
    PlayerSeat(PlayerColor.YELLOW, SeatControl.HUMAN, "Yellow"),
    PlayerSeat(PlayerColor.BLUE, SeatControl.OFF, "Blue"),
  )

  @Test
  fun `rolling less than 6 with all tokens in yard passes turn`() {
    val initial = LudoEngine.createInitialGame(twoPlayerSeats())
    val afterRoll = LudoEngine.onDiceRolled(initial, 4)

    assertEquals(TurnPhase.WAITING_FOR_ROLL, afterRoll.phase)
    assertEquals(PlayerColor.YELLOW, afterRoll.currentTurnColor)
    assertTrue(afterRoll.legalMoves.isEmpty())
  }

  @Test
  fun `rolling 6 lets yard token move to start square and grants bonus roll`() {
    val initial = LudoEngine.createInitialGame(twoPlayerSeats())
    val afterRoll = LudoEngine.onDiceRolled(initial, 6)
    assertEquals(TurnPhase.SELECT_TOKEN, afterRoll.phase)
    assertEquals(4, afterRoll.legalMoves.size)

    val redTokenId = afterRoll.legalMoves.first().tokenId
    val afterMove = LudoEngine.applyMove(afterRoll, redTokenId)

    val movedToken = afterMove.tokens.first { it.id == redTokenId }
    assertEquals(TokenState.START_PROGRESS, movedToken.progress)
    assertEquals(PlayerColor.RED, afterMove.currentTurnColor)
    assertEquals(1, afterMove.consecutiveSixes)
  }

  @Test
  fun `three consecutive sixes forfeit turn`() {
    var state = LudoEngine.createInitialGame(twoPlayerSeats())
    state = LudoEngine.onDiceRolled(state, 6)
    state = LudoEngine.applyMove(state, state.legalMoves.first().tokenId)
    assertEquals(1, state.consecutiveSixes)

    state = LudoEngine.onDiceRolled(state, 6)
    state = LudoEngine.applyMove(state, state.legalMoves.first().tokenId)
    assertEquals(2, state.consecutiveSixes)

    state = LudoEngine.onDiceRolled(state, 6)
    assertEquals(PlayerColor.YELLOW, state.currentTurnColor)
    assertEquals(0, state.consecutiveSixes)
    assertEquals(TurnPhase.WAITING_FOR_ROLL, state.phase)
  }

  @Test
  fun `capture on non-safe square sends opponent back to yard and grants bonus roll`() {
    val base = LudoEngine.createInitialGame(twoPlayerSeats())
    val redToken = base.tokens.first { it.color == PlayerColor.RED }
    val yellowToken = base.tokens.first { it.color == PlayerColor.YELLOW }

    // Red at progress 27 -> outer track index 27 (non-safe!)
    // Yellow at progress 1 -> outer track index (26 + 1) % 52 = 27
    val modified = base.copy(
      tokens = base.tokens.map {
        when (it.id) {
          redToken.id -> it.copy(progress = 23)
          yellowToken.id -> it.copy(progress = 1)
          else -> it
        }
      },
    )

    val afterRoll = LudoEngine.onDiceRolled(modified, 4)
    val move = afterRoll.legalMoves.first { it.tokenId == redToken.id }
    assertEquals(1, move.willCapture.size)

    val afterMove = LudoEngine.applyMove(afterRoll, redToken.id)
    val capturedYellow = afterMove.tokens.first { it.id == yellowToken.id }
    assertEquals(TokenState.YARD_PROGRESS, capturedYellow.progress)
    assertEquals(PlayerColor.RED, afterMove.currentTurnColor) // bonus roll on capture
  }

  @Test
  fun `safe star square protects opponent token from capture`() {
    val base = LudoEngine.createInitialGame(twoPlayerSeats())
    val redToken = base.tokens.first { it.color == PlayerColor.RED }
    val yellowToken = base.tokens.first { it.color == PlayerColor.YELLOW }

    // Track index 34 is a STAR safe square.
    // For Red: progress 34 -> track 34. For Yellow (start 26): progress 8 -> track (26+8)=34.
    assertTrue(34 in LudoBoardGeometry.SAFE_TRACK_INDICES)

    val modified = base.copy(
      tokens = base.tokens.map {
        when (it.id) {
          redToken.id -> it.copy(progress = 30)
          yellowToken.id -> it.copy(progress = 8)
          else -> it
        }
      },
    )

    val afterRoll = LudoEngine.onDiceRolled(modified, 4)
    val move = afterRoll.legalMoves.first { it.tokenId == redToken.id }
    assertTrue(move.willCapture.isEmpty())

    val afterMove = LudoEngine.applyMove(afterRoll, redToken.id)
    val yellowAfter = afterMove.tokens.first { it.id == yellowToken.id }
    assertEquals(8, yellowAfter.progress)
    assertEquals(PlayerColor.YELLOW, afterMove.currentTurnColor) // normal turn pass
  }

  @Test
  fun `exact roll required to enter home goal and finish match`() {
    val base = LudoEngine.createInitialGame(twoPlayerSeats())
    val redTokens = base.tokensFor(PlayerColor.RED)

    // 3 Red tokens finished, 1 Red token at progress 54 (needs exact 2 to reach 56)
    val nearWin = base.copy(
      tokens = base.tokens.map { token ->
        when (token.id) {
          redTokens[0].id, redTokens[1].id, redTokens[2].id -> token.copy(progress = 56)
          redTokens[3].id -> token.copy(progress = 54)
          else -> token
        }
      },
    )

    // Rolling 3 overshoots 56 -> no legal move
    val overshoot = LudoEngine.onDiceRolled(nearWin, 3)
    assertFalse(overshoot.currentTurnColor == PlayerColor.RED)

    // Rolling exact 2 finishes the game
    val exact = LudoEngine.onDiceRolled(nearWin, 2)
    assertEquals(1, exact.legalMoves.size)
    val won = LudoEngine.applyMove(exact, redTokens[3].id)
    assertEquals(TurnPhase.GAME_OVER, won.phase)
    assertEquals(listOf(PlayerColor.RED, PlayerColor.YELLOW), won.winners)
  }
}
