package com.example.domain.ludo

/**
 * Fair local Bot decision maker.
 *
 * Strictly evaluates legal moves available AFTER the unbiased dice roll.
 * Never influences dice outcomes or cheats.
 */
object LudoBotStrategy {

  fun chooseMove(state: LudoGameState): LegalMove? {
    val moves = state.legalMoves
    if (moves.isEmpty()) return null
    if (moves.size == 1) return moves.first()

    val color = state.currentTurnColor
    return moves.maxByOrNull { move -> scoreMove(state, color, move) }
  }

  private fun scoreMove(
    state: LudoGameState,
    color: PlayerColor,
    move: LegalMove,
  ): Double {
    var score = 0.0

    // 1. Capturing an opponent token is top tactical priority.
    if (move.willCapture.isNotEmpty()) {
      val lostProgress = move.willCapture.maxOf { it.progress.coerceAtLeast(0) }
      score += 140.0 + lostProgress * 0.6
    }

    // 2. Reaching the home goal secures a token permanently + grants a bonus roll.
    if (move.willReachGoal) {
      score += 120.0
    }

    // 3. Bringing a token out of the yard expands board presence.
    if (move.fromProgress == TokenState.YARD_PROGRESS) {
      score += 85.0
    }

    // 4. Entering private home stretch keeps the token permanently safe.
    if (move.fromProgress <= TokenState.OUTER_TRACK_END_PROGRESS &&
      move.toProgress in TokenState.HOME_STRETCH_START..TokenState.HOME_STRETCH_END
    ) {
      score += 75.0
    }

    // 5. Safe square landing bonus.
    if (move.willLandOnSafeSquare && move.toProgress <= TokenState.OUTER_TRACK_END_PROGRESS) {
      score += 50.0
    }

    // 6. Escape danger if currently exposed on a non-safe outer square.
    val currentlyExposed = isExposed(state, color, move.fromProgress)
    val destinationExposed = isExposed(state, color, move.toProgress)
    if (currentlyExposed && !destinationExposed) {
      score += 45.0
    } else if (!currentlyExposed && destinationExposed) {
      score -= 25.0
    }

    // 7. Prefer advancing further along the board.
    score += move.toProgress * 0.4

    return score
  }

  private fun isExposed(
    state: LudoGameState,
    color: PlayerColor,
    progress: Int,
  ): Boolean {
    val myTrack = LudoBoardGeometry.outerTrackIndex(color, progress) ?: return false
    if (myTrack in LudoBoardGeometry.SAFE_TRACK_INDICES) return false

    return state.tokens.any { opponent ->
      if (opponent.color == color) return@any false
      val oppTrack = LudoBoardGeometry.outerTrackIndex(opponent.color, opponent.progress)
        ?: return@any false
      val distance = (myTrack - oppTrack + LudoBoardGeometry.TRACK_LENGTH) %
        LudoBoardGeometry.TRACK_LENGTH
      distance in 1..6
    }
  }
}
