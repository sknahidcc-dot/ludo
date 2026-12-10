package com.example.domain.ludo

data class GridCell(val row: Int, val col: Int)

data class BoardPoint(val x: Float, val y: Float)

/**
 * Exact 15x15 standard Ludo board geometry.
 *
 * Grid coordinate system: x = col (0..15 left to right), y = row (0..15 top to bottom).
 * Cell (row, col) has center (col + 0.5f, row + 0.5f).
 */
object LudoBoardGeometry {

  const val GRID_SIZE = 15
  const val TRACK_LENGTH = 52

  /**
   * 52-square clockwise outer track starting at Red's start square (row=6, col=1).
   */
  val OUTER_TRACK: List<GridCell> = listOf(
    // 0..4: Red arm top row moving right
    GridCell(6, 1), // 0: RED START
    GridCell(6, 2),
    GridCell(6, 3),
    GridCell(6, 4),
    GridCell(6, 5),
    // 5..10: Top arm left col moving up
    GridCell(5, 6),
    GridCell(4, 6),
    GridCell(3, 6),
    GridCell(2, 6), // 8: STAR SAFE
    GridCell(1, 6),
    GridCell(0, 6),
    // 11: Top middle (Green home-stretch entry)
    GridCell(0, 7),
    // 12..17: Top arm right col moving down
    GridCell(0, 8),
    GridCell(1, 8), // 13: GREEN START
    GridCell(2, 8),
    GridCell(3, 8),
    GridCell(4, 8),
    GridCell(5, 8),
    // 18..23: Right arm top row moving right
    GridCell(6, 9),
    GridCell(6, 10),
    GridCell(6, 11),
    GridCell(6, 12), // 21: STAR SAFE
    GridCell(6, 13),
    GridCell(6, 14),
    // 24: Right middle (Yellow home-stretch entry)
    GridCell(7, 14),
    // 25..30: Right arm bottom row moving left
    GridCell(8, 14),
    GridCell(8, 13), // 26: YELLOW START
    GridCell(8, 12),
    GridCell(8, 11),
    GridCell(8, 10),
    GridCell(8, 9),
    // 31..36: Bottom arm right col moving down
    GridCell(9, 8),
    GridCell(10, 8),
    GridCell(11, 8),
    GridCell(12, 8), // 34: STAR SAFE
    GridCell(13, 8),
    GridCell(14, 8),
    // 37: Bottom middle (Blue home-stretch entry)
    GridCell(14, 7),
    // 38..43: Bottom arm left col moving up
    GridCell(14, 6),
    GridCell(13, 6), // 39: BLUE START
    GridCell(12, 6),
    GridCell(11, 6),
    GridCell(10, 6),
    GridCell(9, 6),
    // 44..49: Left arm bottom row moving left
    GridCell(8, 5),
    GridCell(8, 4),
    GridCell(8, 3),
    GridCell(8, 2), // 47: STAR SAFE
    GridCell(8, 1),
    GridCell(8, 0),
    // 50..51: Left middle (Red home-stretch entry) & top corner
    GridCell(7, 0),
    GridCell(6, 0),
  )

  val START_TRACK_INDICES: Map<PlayerColor, Int> = mapOf(
    PlayerColor.RED to 0,
    PlayerColor.GREEN to 13,
    PlayerColor.YELLOW to 26,
    PlayerColor.BLUE to 39,
  )

  val STAR_TRACK_INDICES: Set<Int> = setOf(8, 21, 34, 47)

  val SAFE_TRACK_INDICES: Set<Int> = START_TRACK_INDICES.values.toSet() + STAR_TRACK_INDICES

  /**
   * 5 colored home-stretch cells per player (progress 51..55).
   */
  val HOME_STRETCHES: Map<PlayerColor, List<GridCell>> = mapOf(
    PlayerColor.RED to listOf(
      GridCell(7, 1), GridCell(7, 2), GridCell(7, 3), GridCell(7, 4), GridCell(7, 5),
    ),
    PlayerColor.GREEN to listOf(
      GridCell(1, 7), GridCell(2, 7), GridCell(3, 7), GridCell(4, 7), GridCell(5, 7),
    ),
    PlayerColor.YELLOW to listOf(
      GridCell(7, 13), GridCell(7, 12), GridCell(7, 11), GridCell(7, 10), GridCell(7, 9),
    ),
    PlayerColor.BLUE to listOf(
      GridCell(13, 7), GridCell(12, 7), GridCell(11, 7), GridCell(10, 7), GridCell(9, 7),
    ),
  )

  /**
   * Yard base top-left corners (each yard is 6x6 cells).
   */
  val YARD_ORIGINS: Map<PlayerColor, GridCell> = mapOf(
    PlayerColor.RED to GridCell(0, 0),
    PlayerColor.GREEN to GridCell(0, 9),
    PlayerColor.YELLOW to GridCell(9, 9),
    PlayerColor.BLUE to GridCell(9, 0),
  )

  /**
   * Four token slot centers inside each 6x6 yard (centered in the 4x4 inner white frame).
   */
  fun yardSlotCenter(color: PlayerColor, slotIndex: Int): BoardPoint {
    val origin = YARD_ORIGINS.getValue(color)
    val localX = if (slotIndex % 2 == 0) 2.1f else 3.9f
    val localY = if (slotIndex < 2) 2.1f else 3.9f
    return BoardPoint(origin.col + localX, origin.row + localY)
  }

  /**
   * Four resting spots inside each player's center home triangle (6..9, 6..9).
   */
  fun goalSlotCenter(color: PlayerColor, slotIndex: Int): BoardPoint {
    val jitter = when (slotIndex) {
      0 -> -0.24f
      1 -> 0.24f
      2 -> -0.10f
      else -> 0.10f
    }
    return when (color) {
      PlayerColor.RED -> BoardPoint(
        x = if (slotIndex < 2) 6.52f else 6.82f,
        y = 7.5f + jitter,
      )
      PlayerColor.GREEN -> BoardPoint(
        x = 7.5f + jitter,
        y = if (slotIndex < 2) 6.52f else 6.82f,
      )
      PlayerColor.YELLOW -> BoardPoint(
        x = if (slotIndex < 2) 8.48f else 8.18f,
        y = 7.5f + jitter,
      )
      PlayerColor.BLUE -> BoardPoint(
        x = 7.5f + jitter,
        y = if (slotIndex < 2) 8.48f else 8.18f,
      )
    }
  }

  fun outerTrackIndex(color: PlayerColor, progress: Int): Int? {
    if (progress !in 0..TokenState.OUTER_TRACK_END_PROGRESS) return null
    return (color.startTrackIndex + progress) % TRACK_LENGTH
  }

  fun isSafeProgress(color: PlayerColor, progress: Int): Boolean {
    if (progress in TokenState.HOME_STRETCH_START..TokenState.GOAL_PROGRESS) return true
    val idx = outerTrackIndex(color, progress) ?: return false
    return idx in SAFE_TRACK_INDICES
  }

  fun cellForProgress(color: PlayerColor, progress: Int): GridCell? {
    return when (progress) {
      in 0..TokenState.OUTER_TRACK_END_PROGRESS -> {
        val idx = outerTrackIndex(color, progress) ?: return null
        OUTER_TRACK[idx]
      }
      in TokenState.HOME_STRETCH_START..TokenState.HOME_STRETCH_END -> {
        HOME_STRETCHES.getValue(color)[progress - TokenState.HOME_STRETCH_START]
      }
      else -> null
    }
  }

  fun pointForToken(token: TokenState, slotIndexWithinColor: Int): BoardPoint {
    return when (token.progress) {
      TokenState.YARD_PROGRESS -> yardSlotCenter(token.color, slotIndexWithinColor)
      TokenState.GOAL_PROGRESS -> goalSlotCenter(token.color, slotIndexWithinColor)
      else -> {
        val cell = cellForProgress(token.color, token.progress)
          ?: return yardSlotCenter(token.color, slotIndexWithinColor)
        BoardPoint(cell.col + 0.5f, cell.row + 0.5f)
      }
    }
  }
}
