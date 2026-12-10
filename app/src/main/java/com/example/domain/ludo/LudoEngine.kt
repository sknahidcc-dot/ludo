package com.example.domain.ludo

/**
 * Pure, deterministic Ludo rules engine.
 *
 * Enforces all standard Ludo rules without hidden modifiers, rubber-banding,
 * or streak interference:
 * - Roll a 6 to move a token out of the yard onto the player's start square.
 * - Rolling a 6 grants a bonus roll, EXCEPT 3 consecutive 6s forfeit the turn.
 * - Capturing opponent tokens on non-safe squares sends them back to their yard
 *   and grants a bonus roll.
 * - Exact roll required to enter the center home goal (progress = 56), which also
 *   grants a bonus roll unless the player just finished their 4th token.
 * - First player to move all 4 tokens to goal wins 1st place; game continues
 *   tracking 2nd/3rd/4th until <= 1 active player remains unfinished.
 */
object LudoEngine {

  const val TOKENS_PER_PLAYER = 4
  const val MAX_CONSECUTIVE_SIXES = 3

  fun createInitialGame(seats: List<PlayerSeat>): LudoGameState {
    val active = seats.filter { it.isActive }.sortedBy { it.color.clockwiseOrder }
    require(active.size >= 2) { "At least 2 active players are required." }

    val tokens = active.flatMap { seat ->
      (0 until TOKENS_PER_PLAYER).map { slot ->
        TokenState(
          id = seat.color.clockwiseOrder * TOKENS_PER_PLAYER + slot,
          color = seat.color,
          progress = TokenState.YARD_PROGRESS,
        )
      }
    }

    val firstPlayer = active.first()
    return LudoGameState(
      players = seats.sortedBy { it.color.clockwiseOrder },
      tokens = tokens,
      currentTurnColor = firstPlayer.color,
      phase = TurnPhase.WAITING_FOR_ROLL,
      statusMessage = "${firstPlayer.name}'s turn — Roll the die!",
    )
  }

  fun computeLegalMoves(
    state: LudoGameState,
    color: PlayerColor,
    diceValue: Int,
  ): List<LegalMove> {
    if (diceValue !in 1..6) return emptyList()
    val playerTokens = state.tokensFor(color)
    return playerTokens.mapNotNull { token ->
      val targetProgress = when {
        token.isInYard && diceValue == 6 -> TokenState.START_PROGRESS
        !token.isInYard && !token.isFinished && token.progress + diceValue <= TokenState.GOAL_PROGRESS ->
          token.progress + diceValue
        else -> null
      } ?: return@mapNotNull null

      val targetTrackIndex = LudoBoardGeometry.outerTrackIndex(color, targetProgress)
      val captured = if (
        targetTrackIndex != null &&
        targetTrackIndex !in LudoBoardGeometry.SAFE_TRACK_INDICES
      ) {
        state.tokens.filter { other ->
          other.color != color &&
            LudoBoardGeometry.outerTrackIndex(other.color, other.progress) == targetTrackIndex
        }
      } else {
        emptyList()
      }

      LegalMove(
        tokenId = token.id,
        fromProgress = token.progress,
        toProgress = targetProgress,
        willCapture = captured,
        willReachGoal = targetProgress == TokenState.GOAL_PROGRESS,
        willLandOnSafeSquare = LudoBoardGeometry.isSafeProgress(color, targetProgress),
      )
    }
  }

  /**
   * Applies a rolled dice value to the current game state.
   */
  fun onDiceRolled(
    state: LudoGameState,
    diceValue: Int,
    rejectedSamples: Int = 0,
  ): LudoGameState {
    if (state.phase == TurnPhase.GAME_OVER) return state

    val updatedStats = state.rollStats.record(diceValue, rejectedSamples)
    val seat = state.currentPlayerSeat

    // Standard rule: 3 consecutive 6s forfeits the third roll and passes turn.
    if (diceValue == 6 && state.consecutiveSixes >= MAX_CONSECUTIVE_SIXES - 1) {
      val nextColor = nextActiveUnfinishedColor(state, state.currentTurnColor)
      val nextSeat = state.players.first { it.color == nextColor }
      return state.copy(
        currentDiceValue = diceValue,
        consecutiveSixes = 0,
        legalMoves = emptyList(),
        currentTurnColor = nextColor,
        phase = TurnPhase.WAITING_FOR_ROLL,
        rollStats = updatedStats,
        statusMessage = "${seat.name} rolled three 6s in a row! Turn passed to ${nextSeat.name}.",
      )
    }

    val moves = computeLegalMoves(state, state.currentTurnColor, diceValue)
    if (moves.isEmpty()) {
      val nextColor = nextActiveUnfinishedColor(state, state.currentTurnColor)
      val nextSeat = state.players.first { it.color == nextColor }
      return state.copy(
        currentDiceValue = diceValue,
        consecutiveSixes = 0,
        legalMoves = emptyList(),
        currentTurnColor = nextColor,
        phase = TurnPhase.WAITING_FOR_ROLL,
        rollStats = updatedStats,
        statusMessage = "${seat.name} rolled $diceValue — no legal moves. ${nextSeat.name}'s turn.",
      )
    }

    return state.copy(
      currentDiceValue = diceValue,
      legalMoves = moves,
      phase = TurnPhase.SELECT_TOKEN,
      rollStats = updatedStats,
      statusMessage = if (moves.size == 1 || moves.allAreIndistinguishable(state)) {
        "${seat.name} rolled $diceValue — moving token..."
      } else {
        "${seat.name} rolled $diceValue — tap a highlighted token."
      },
    )
  }

  /**
   * Returns true if all legal moves start at the exact same progress (e.g., all in yard),
   * making manual disambiguation unnecessary.
   */
  fun List<LegalMove>.allAreIndistinguishable(state: LudoGameState): Boolean {
    if (isEmpty()) return false
    val firstProgress = first().fromProgress
    return all { it.fromProgress == firstProgress }
  }

  /**
   * Executes a legal move for [tokenId], resolving captures, home goals,
   * bonus rolls, and win conditions.
   */
  fun applyMove(state: LudoGameState, tokenId: Int): LudoGameState {
    val move = state.legalMoves.firstOrNull { it.tokenId == tokenId } ?: return state
    val diceValue = state.currentDiceValue ?: return state
    val currentSeat = state.currentPlayerSeat

    val capturedIds = move.willCapture.map { it.id }.toSet()
    val updatedTokens = state.tokens.map { token ->
      when {
        token.id == tokenId -> token.copy(progress = move.toProgress)
        token.id in capturedIds -> token.copy(progress = TokenState.YARD_PROGRESS)
        else -> token
      }
    }

    val playerNowFinished = updatedTokens
      .filter { it.color == currentSeat.color }
      .all { it.isFinished }

    val updatedWinners = if (playerNowFinished && currentSeat.color !in state.winners) {
      state.winners + currentSeat.color
    } else {
      state.winners
    }

    val activeColors = state.activePlayers.map { it.color }
    val remainingUnfinished = activeColors.filter { it !in updatedWinners }

    if (remainingUnfinished.size <= 1) {
      val finalWinners = updatedWinners + remainingUnfinished
      val firstPlaceSeat = state.players.first { it.color == finalWinners.first() }
      return state.copy(
        tokens = updatedTokens,
        legalMoves = emptyList(),
        winners = finalWinners,
        phase = TurnPhase.GAME_OVER,
        animatingTokenId = null,
        statusMessage = "${firstPlaceSeat.name} wins the match!",
      )
    }

    val earnedBonusRoll = !playerNowFinished &&
      (diceValue == 6 || capturedIds.isNotEmpty() || move.willReachGoal)

    val nextColor = if (earnedBonusRoll) {
      currentSeat.color
    } else {
      nextActiveUnfinishedColor(
        state.copy(tokens = updatedTokens, winners = updatedWinners),
        currentSeat.color,
      )
    }
    val nextSeat = state.players.first { it.color == nextColor }

    val nextConsecutiveSixes = when {
      !earnedBonusRoll -> 0
      diceValue == 6 -> state.consecutiveSixes + 1
      else -> 0
    }

    val reason = when {
      playerNowFinished -> "${currentSeat.name} finished in #${updatedWinners.size} place! ${nextSeat.name}'s turn."
      capturedIds.isNotEmpty() -> "${currentSeat.name} captured an opponent! Bonus roll!"
      move.willReachGoal -> "${currentSeat.name} reached Home! Bonus roll!"
      diceValue == 6 -> "${currentSeat.name} rolled a 6! Bonus roll!"
      else -> "${nextSeat.name}'s turn — Roll the die!"
    }

    return state.copy(
      tokens = updatedTokens,
      currentTurnColor = nextColor,
      phase = TurnPhase.WAITING_FOR_ROLL,
      currentDiceValue = if (earnedBonusRoll) diceValue else null,
      consecutiveSixes = nextConsecutiveSixes,
      legalMoves = emptyList(),
      winners = updatedWinners,
      animatingTokenId = null,
      statusMessage = reason,
    )
  }

  private fun nextActiveUnfinishedColor(
    state: LudoGameState,
    fromColor: PlayerColor,
  ): PlayerColor {
    val active = state.activePlayers
      .map { it.color }
      .sortedBy { it.clockwiseOrder }
    val currentIdx = active.indexOf(fromColor).coerceAtLeast(0)
    for (offset in 1..active.size) {
      val candidate = active[(currentIdx + offset) % active.size]
      if (candidate !in state.winners && !state.isPlayerFinished(candidate)) {
        return candidate
      }
    }
    return fromColor
  }
}
