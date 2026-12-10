package com.example.domain.ludo

enum class PlayerColor(
  val displayName: String,
  val startTrackIndex: Int,
  val clockwiseOrder: Int,
) {
  RED("Red", 0, 0),
  GREEN("Green", 13, 1),
  YELLOW("Yellow", 26, 2),
  BLUE("Blue", 39, 3),
}

enum class SeatControl {
  HUMAN,
  BOT,
  OFF,
}

data class PlayerSeat(
  val color: PlayerColor,
  val control: SeatControl,
  val name: String,
) {
  val isActive: Boolean get() = control != SeatControl.OFF
  val isBot: Boolean get() = control == SeatControl.BOT
}

/**
 * Represents a single token on the Ludo board.
 *
 * [progress] semantics:
 * - `-1`: In home yard/base (requires rolling a 6 to enter at 0)
 * - `0..50`: On shared 52-square outer track
 * - `51..55`: In color-private home stretch (safe from capture)
 * - `56`: Reached center home goal (finished)
 */
data class TokenState(
  val id: Int,
  val color: PlayerColor,
  val progress: Int = YARD_PROGRESS,
) {
  val isInYard: Boolean get() = progress == YARD_PROGRESS
  val isFinished: Boolean get() = progress == GOAL_PROGRESS
  val isOnOuterTrack: Boolean get() = progress in 0..OUTER_TRACK_END_PROGRESS
  val isInHomeStretch: Boolean get() = progress in HOME_STRETCH_START..HOME_STRETCH_END

  companion object {
    const val YARD_PROGRESS = -1
    const val START_PROGRESS = 0
    const val OUTER_TRACK_END_PROGRESS = 50
    const val HOME_STRETCH_START = 51
    const val HOME_STRETCH_END = 55
    const val GOAL_PROGRESS = 56
  }
}

enum class TurnPhase {
  WAITING_FOR_ROLL,
  ROLLING_DICE,
  SELECT_TOKEN,
  ANIMATING_MOVE,
  GAME_OVER,
}

data class RollAuditStats(
  val totalRolls: Int = 0,
  val faceCounts: Map<Int, Int> = (1..6).associateWith { 0 },
  val totalRejectedSamples: Int = 0,
  val lastRollValue: Int? = null,
) {
  fun record(value: Int, rejectedSamples: Int): RollAuditStats {
    val updated = faceCounts.toMutableMap()
    updated[value] = (updated[value] ?: 0) + 1
    return copy(
      totalRolls = totalRolls + 1,
      faceCounts = updated,
      totalRejectedSamples = totalRejectedSamples + rejectedSamples,
      lastRollValue = value,
    )
  }
}

data class LegalMove(
  val tokenId: Int,
  val fromProgress: Int,
  val toProgress: Int,
  val willCapture: List<TokenState>,
  val willReachGoal: Boolean,
  val willLandOnSafeSquare: Boolean,
)

data class LudoGameState(
  val players: List<PlayerSeat>,
  val tokens: List<TokenState>,
  val currentTurnColor: PlayerColor,
  val phase: TurnPhase,
  val currentDiceValue: Int? = null,
  val consecutiveSixes: Int = 0,
  val legalMoves: List<LegalMove> = emptyList(),
  val winners: List<PlayerColor> = emptyList(),
  val statusMessage: String = "Roll the die to begin!",
  val animatingTokenId: Int? = null,
  val rollStats: RollAuditStats = RollAuditStats(),
) {
  val activePlayers: List<PlayerSeat>
    get() = players.filter { it.isActive }

  val currentPlayerSeat: PlayerSeat
    get() = players.first { it.color == currentTurnColor }

  fun tokensFor(color: PlayerColor): List<TokenState> =
    tokens.filter { it.color == color }

  fun isPlayerFinished(color: PlayerColor): Boolean =
    tokensFor(color).all { it.isFinished }
}
