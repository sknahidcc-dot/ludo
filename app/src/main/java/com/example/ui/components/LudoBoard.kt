package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.domain.ludo.GridCell
import com.example.domain.ludo.LudoBoardGeometry
import com.example.domain.ludo.LudoGameState
import com.example.domain.ludo.PlayerColor
import com.example.domain.ludo.TurnPhase
import com.example.ui.theme.GoldFrame
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.palette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LudoBoard(
  gameState: LudoGameState,
  onTokenClick: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isSelectPhase = gameState.phase == TurnPhase.SELECT_TOKEN && !gameState.currentPlayerSeat.isBot
  val legalTokenIds = remember(gameState.legalMoves, isSelectPhase) {
    if (isSelectPhase) gameState.legalMoves.map { it.tokenId }.toSet() else emptySet()
  }

  val infiniteTransition = rememberInfiniteTransition(label = "legal_pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 1.0f,
    targetValue = 1.24f,
    animationSpec = infiniteRepeatable(
      animation = tween(600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_scale",
  )

  val activePlayerColor = gameState.currentTurnColor
  val density = LocalDensity.current

  BoxWithConstraints(
    modifier = modifier
      .aspectRatio(1f)
      .shadow(elevation = 14.dp, shape = RoundedCornerShape(6.dp))
      .clip(RoundedCornerShape(6.dp))
      .background(Color.White)
      .border(1.5.dp, Color(0xFF1F2D4A), RoundedCornerShape(6.dp))
      .testTag("ludo_board"),
  ) {
    val boardPx = constraints.maxWidth.toFloat()
    val cellPx = boardPx / LudoBoardGeometry.GRID_SIZE
    val cellDp = maxWidth / LudoBoardGeometry.GRID_SIZE

    Canvas(modifier = Modifier.fillMaxSize()) {
      val cell = size.width / LudoBoardGeometry.GRID_SIZE
      drawClassicLudoBoard(
        cell = cell,
        activeColor = activePlayerColor,
        activeSeatColors = gameState.activePlayers.map { it.color }.toSet(),
      )
    }

    // Yard player name labels placed in the colored borders matching the reference design
    gameState.players.filter { it.isActive }.forEach { seat ->
      val origin = LudoBoardGeometry.YARD_ORIGINS.getValue(seat.color)
      val labelStyle = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (cellDp.value * 0.48f).coerceIn(9f, 13f).sp,
        color = Color.White,
        shadow = Shadow(color = Color.Black.copy(alpha = 0.85f), offset = Offset(1f, 1f), blurRadius = 3f),
      )

      when (seat.color) {
        PlayerColor.RED -> {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .offset(x = 0.dp, y = cellDp * 0.1f)
              .size(width = cellDp * 1.1f, height = cellDp * 5.8f)
              .rotate(90f),
          ) {
            Text(text = seat.name, style = labelStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
        PlayerColor.GREEN -> {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .offset(x = cellDp * origin.col, y = cellDp * 0.05f)
              .size(width = cellDp * 6f, height = cellDp * 0.95f),
          ) {
            Text(text = seat.name, style = labelStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
        PlayerColor.BLUE -> {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .offset(x = cellDp * origin.col, y = cellDp * (origin.row + 5.02f))
              .size(width = cellDp * 6f, height = cellDp * 0.95f),
          ) {
            Text(text = seat.name, style = labelStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
        PlayerColor.YELLOW -> {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .offset(x = cellDp * (origin.col + 4.9f), y = cellDp * (origin.row + 0.1f))
              .size(width = cellDp * 1.1f, height = cellDp * 5.8f)
              .rotate(-90f),
          ) {
            Text(text = seat.name, style = labelStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }
    }

    // Group tokens sharing the same board coordinate so stacked pieces fan out cleanly
    val slotIndicesByColor = remember(gameState.tokens) {
      val counters = mutableMapOf<PlayerColor, Int>()
      gameState.tokens.associate { token ->
        val idx = counters.getOrDefault(token.color, 0)
        counters[token.color] = idx + 1
        token.id to idx
      }
    }

    val basePoints = remember(gameState.tokens, slotIndicesByColor) {
      gameState.tokens.associate { token ->
        val slotIdx = slotIndicesByColor[token.id] ?: 0
        token.id to LudoBoardGeometry.pointForToken(token, slotIdx)
      }
    }

    val groupsByKey = remember(basePoints) {
      basePoints.entries.groupBy { (_, pt) ->
        "${(pt.x * 10f).roundToInt()}_${(pt.y * 10f).roundToInt()}"
      }
    }

    gameState.tokens.forEach { token ->
      val basePt = basePoints.getValue(token.id)
      val key = "${(basePt.x * 10f).roundToInt()}_${(basePt.y * 10f).roundToInt()}"
      val cluster = groupsByKey[key].orEmpty()
      val indexInCluster = cluster.indexOfFirst { it.key == token.id }.coerceAtLeast(0)
      val clusterSize = cluster.size

      val (dxCells, dyCells, tokenScale) = if (clusterSize <= 1 || token.isInYard) {
        Triple(0f, 0f, 1f)
      } else {
        val angle = (2.0 * PI * indexInCluster) / clusterSize
        val radius = if (token.isFinished) 0.15f else 0.22f
        val scale = when {
          clusterSize == 2 -> 0.80f
          clusterSize == 3 -> 0.72f
          else -> 0.64f
        }
        Triple((cos(angle) * radius).toFloat(), (sin(angle) * radius).toFloat(), scale)
      }

      val targetX = (basePt.x + dxCells) * cellPx
      val targetY = (basePt.y + dyCells) * cellPx

      val animX by animateFloatAsState(
        targetValue = targetX,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioNoBouncy,
          stiffness = Spring.StiffnessMedium,
        ),
        label = "token_x_${token.id}",
      )
      val animY by animateFloatAsState(
        targetValue = targetY,
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioNoBouncy,
          stiffness = Spring.StiffnessMedium,
        ),
        label = "token_y_${token.id}",
      )

      val isLegal = token.id in legalTokenIds
      val isAnimating = gameState.animatingTokenId == token.id
      val touchBoxDp = maxOf(cellDp * 1.18f, 34.dp)
      val touchBoxPx = with(density) { touchBoxDp.toPx() }
      val tokenZ = when {
        isLegal -> 4f
        isAnimating -> 3f
        token.color == activePlayerColor -> 2f
        else -> 1f
      }

      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .offset {
            IntOffset(
              x = (animX - touchBoxPx / 2f).roundToInt(),
              y = (animY - touchBoxPx / 2f).roundToInt(),
            )
          }
          .size(touchBoxDp)
          .zIndex(tokenZ)
          .clip(CircleShape)
          .clickable(
            enabled = isLegal,
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true),
            onClick = { onTokenClick(token.id) },
          )
          .semantics {
            contentDescription = buildString {
              append("${token.color.displayName} token ")
              append(
                when {
                  token.isInYard -> "in yard"
                  token.isFinished -> "in home goal"
                  else -> "at step ${token.progress}"
                },
              )
              if (isLegal) append(", legal move available")
            }
          }
          .testTag("token_${token.id}"),
      ) {
        val palette = token.color.palette()
        Canvas(modifier = Modifier.fillMaxSize()) {
          val pinWidth = size.minDimension * 0.62f * tokenScale
          if (isLegal) {
            drawCircle(
              color = GoldFrame.copy(alpha = 0.45f),
              radius = pinWidth * 0.78f * pulseScale,
            )
            drawCircle(
              color = Color.White,
              radius = pinWidth * 0.66f * pulseScale,
              style = Stroke(width = 2.2.dp.toPx()),
            )
          }
          drawTeardropToken(
            center = center,
            pinRadius = pinWidth * 0.46f,
            color = palette.main,
            darkColor = palette.dark,
            elevated = isLegal || isAnimating,
          )
        }
      }
    }
  }
}

private fun DrawScope.drawClassicLudoBoard(
  cell: Float,
  activeColor: PlayerColor,
  activeSeatColors: Set<PlayerColor>,
) {
  drawRect(color = Color.White, size = size)

  val gridLineColor = Color(0xFF7B808A)

  // Draw 4 6x6 Corner Yards
  PlayerColor.entries.forEach { color ->
    val origin = LudoBoardGeometry.YARD_ORIGINS.getValue(color)
    val palette = color.palette()
    val x0 = origin.col * cell
    val y0 = origin.row * cell
    val yardSize = cell * 6f
    val isActiveSeat = color in activeSeatColors
    val isTurn = color == activeColor

    drawRect(
      color = if (isActiveSeat) palette.main else palette.main.copy(alpha = 0.45f),
      topLeft = Offset(x0, y0),
      size = Size(yardSize, yardSize),
    )

    if (isTurn) {
      drawRect(
        color = Color.White.copy(alpha = 0.16f),
        topLeft = Offset(x0, y0),
        size = Size(yardSize, yardSize),
      )
    }

    // Crisp 4x4 white inner yard square
    val inset = cell * 1.0f
    val traySize = yardSize - inset * 2f
    drawRect(
      color = Color.White,
      topLeft = Offset(x0 + inset, y0 + inset),
      size = Size(traySize, traySize),
    )
    drawRect(
      color = Color(0xFF3E4552),
      topLeft = Offset(x0 + inset, y0 + inset),
      size = Size(traySize, traySize),
      style = Stroke(width = 0.8.dp.toPx()),
    )

    // 4 circular colored rings with white core
    for (slot in 0 until 4) {
      val pt = LudoBoardGeometry.yardSlotCenter(color, slot)
      val c = Offset(pt.x * cell, pt.y * cell)
      val r = cell * 0.56f
      drawCircle(
        color = if (isActiveSeat) palette.main else palette.main.copy(alpha = 0.45f),
        radius = r,
        center = c,
      )
      drawCircle(
        color = Color.White,
        radius = r * 0.58f,
        center = c,
      )
      drawCircle(
        color = Color(0xFF2B313C).copy(alpha = 0.35f),
        radius = r,
        center = c,
        style = Stroke(width = 0.8.dp.toPx()),
      )
    }
  }

  // Entry arrow cells (white squares right before each color's home stretch)
  val entryArrows = mapOf(
    GridCell(7, 0) to (PlayerColor.RED to 0f),     // Right arrow ->
    GridCell(0, 7) to (PlayerColor.GREEN to 90f),  // Down arrow ↓
    GridCell(7, 14) to (PlayerColor.YELLOW to 180f), // Left arrow ←
    GridCell(14, 7) to (PlayerColor.BLUE to 270f),   // Up arrow ↑
  )

  // Draw 52 outer track cells
  LudoBoardGeometry.OUTER_TRACK.forEachIndexed { index, gridCell ->
    val topLeft = Offset(gridCell.col * cell, gridCell.row * cell)
    val cellSize = Size(cell, cell)

    val startColor = LudoBoardGeometry.START_TRACK_INDICES.entries
      .firstOrNull { it.value == index }?.key

    when {
      startColor != null -> {
        drawRect(color = startColor.palette().main, topLeft = topLeft, size = cellSize)
      }
      index in LudoBoardGeometry.STAR_TRACK_INDICES -> {
        drawRect(color = Color.White, topLeft = topLeft, size = cellSize)
        drawOutlinedStar(
          center = Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f),
          outerRadius = cell * 0.34f,
          strokeColor = Color(0xFF424752),
        )
      }
      else -> {
        drawRect(color = Color.White, topLeft = topLeft, size = cellSize)
        entryArrows[gridCell]?.let { (arrowColor, deg) ->
          drawDirectionalArrow(
            center = Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f),
            radius = cell * 0.28f,
            angleDegrees = deg,
            color = arrowColor.palette().main,
          )
        }
      }
    }

    drawRect(
      color = gridLineColor,
      topLeft = topLeft,
      size = cellSize,
      style = Stroke(width = 0.8.dp.toPx()),
    )
  }

  // Draw colored home stretches (progress 51..55)
  LudoBoardGeometry.HOME_STRETCHES.forEach { (color, cells) ->
    val palette = color.palette()
    cells.forEach { gridCell ->
      val topLeft = Offset(gridCell.col * cell, gridCell.row * cell)
      drawRect(
        color = palette.main,
        topLeft = topLeft,
        size = Size(cell, cell),
      )
      drawRect(
        color = gridLineColor,
        topLeft = topLeft,
        size = Size(cell, cell),
        style = Stroke(width = 0.8.dp.toPx()),
      )
    }
  }

  // Draw 3x3 center Home Goal triangles cleanly meeting at center (matching screenshot)
  val cx = 7.5f * cell
  val cy = 7.5f * cell
  val left = 6f * cell
  val right = 9f * cell
  val top = 6f * cell
  val bottom = 9f * cell

  val triangles = listOf(
    PlayerColor.RED to listOf(Offset(left, top), Offset(cx, cy), Offset(left, bottom)),
    PlayerColor.GREEN to listOf(Offset(left, top), Offset(right, top), Offset(cx, cy)),
    PlayerColor.YELLOW to listOf(Offset(right, top), Offset(right, bottom), Offset(cx, cy)),
    PlayerColor.BLUE to listOf(Offset(left, bottom), Offset(cx, cy), Offset(right, bottom)),
  )

  triangles.forEach { (color, pts) ->
    val path = Path().apply {
      moveTo(pts[0].x, pts[0].y)
      lineTo(pts[1].x, pts[1].y)
      lineTo(pts[2].x, pts[2].y)
      close()
    }
    drawPath(path = path, color = color.palette().main)
    drawPath(
      path = path,
      color = Color(0xFF4B515C),
      style = Stroke(width = 0.9.dp.toPx()),
    )
  }

  // Outer divider frame for the 4 yards
  PlayerColor.entries.forEach { color ->
    val origin = LudoBoardGeometry.YARD_ORIGINS.getValue(color)
    drawRect(
      color = gridLineColor,
      topLeft = Offset(origin.col * cell, origin.row * cell),
      size = Size(cell * 6f, cell * 6f),
      style = Stroke(width = 0.9.dp.toPx()),
    )
  }
}

private fun DrawScope.drawOutlinedStar(
  center: Offset,
  outerRadius: Float,
  strokeColor: Color,
) {
  val innerRadius = outerRadius * 0.42f
  val path = Path()
  for (i in 0 until 10) {
    val r = if (i % 2 == 0) outerRadius else innerRadius
    val angle = -PI / 2.0 + i * (PI / 5.0)
    val x = center.x + (r * cos(angle)).toFloat()
    val y = center.y + (r * sin(angle)).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  drawPath(path = path, color = Color.White)
  drawPath(
    path = path,
    color = strokeColor,
    style = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round),
  )
}

private fun DrawScope.drawDirectionalArrow(
  center: Offset,
  radius: Float,
  angleDegrees: Float,
  color: Color,
) {
  val rad = angleDegrees * (PI / 180.0)
  val cosA = cos(rad).toFloat()
  val sinA = sin(rad).toFloat()
  fun rot(x: Float, y: Float) = Offset(
    center.x + x * cosA - y * sinA,
    center.y + x * sinA + y * cosA,
  )

  // Shaft
  drawLine(
    color = color,
    start = rot(-radius, 0f),
    end = rot(radius * 0.85f, 0f),
    strokeWidth = 1.6.dp.toPx(),
    cap = StrokeCap.Round,
  )
  // Arrowhead
  drawLine(
    color = color,
    start = rot(radius * 0.25f, -radius * 0.55f),
    end = rot(radius * 0.92f, 0f),
    strokeWidth = 1.6.dp.toPx(),
    cap = StrokeCap.Round,
  )
  drawLine(
    color = color,
    start = rot(radius * 0.25f, radius * 0.55f),
    end = rot(radius * 0.92f, 0f),
    strokeWidth = 1.6.dp.toPx(),
    cap = StrokeCap.Round,
  )
}

/**
 * Draws the classic 3D teardrop map-pin pawn token (white metallic shell + colored center head).
 */
fun DrawScope.drawTeardropToken(
  center: Offset,
  pinRadius: Float,
  color: Color,
  darkColor: Color,
  elevated: Boolean = false,
) {
  val headCenter = Offset(center.x, center.y - pinRadius * 0.16f)
  val tipY = center.y + pinRadius * 1.15f

  // Soft shadow oval beneath the pin tip
  drawOval(
    color = Color.Black.copy(alpha = if (elevated) 0.38f else 0.28f),
    topLeft = Offset(center.x - pinRadius * 0.72f, tipY - pinRadius * 0.22f),
    size = Size(pinRadius * 1.44f, pinRadius * 0.48f),
  )

  // Teardrop silhouette path
  val r = pinRadius * 0.98f
  val leftTangent = Offset(headCenter.x - r * 0.88f, headCenter.y + r * 0.45f)
  val rightTangent = Offset(headCenter.x + r * 0.88f, headCenter.y + r * 0.45f)

  val pinPath = Path().apply {
    moveTo(center.x, tipY)
    quadraticTo(
      leftTangent.x - r * 0.08f,
      (tipY + leftTangent.y) * 0.54f,
      leftTangent.x,
      leftTangent.y,
    )
    cubicTo(
      headCenter.x - r * 1.25f,
      headCenter.y - r * 1.12f,
      headCenter.x + r * 1.25f,
      headCenter.y - r * 1.12f,
      rightTangent.x,
      rightTangent.y,
    )
    quadraticTo(
      rightTangent.x + r * 0.08f,
      (tipY + rightTangent.y) * 0.54f,
      center.x,
      tipY,
    )
    close()
  }

  // White/silver gradient shell
  drawPath(
    path = pinPath,
    brush = Brush.verticalGradient(
      colors = listOf(Color(0xFFFFFFFF), Color(0xFFDADEE6)),
      startY = headCenter.y - r,
      endY = tipY,
    ),
  )
  drawPath(
    path = pinPath,
    color = Color(0xFF474E5B),
    style = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round),
  )

  // Colored center disc
  val jewelRadius = r * 0.56f
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(color.copy(alpha = 0.92f), darkColor),
      center = Offset(headCenter.x - jewelRadius * 0.25f, headCenter.y - jewelRadius * 0.25f),
      radius = jewelRadius * 1.35f,
    ),
    radius = jewelRadius,
    center = headCenter,
  )
  drawCircle(
    color = Color(0xFF363C47).copy(alpha = 0.65f),
    radius = jewelRadius,
    center = headCenter,
    style = Stroke(width = 0.9.dp.toPx()),
  )
  // Gloss dot
  drawCircle(
    color = Color.White.copy(alpha = 0.5f),
    radius = jewelRadius * 0.24f,
    center = Offset(headCenter.x - jewelRadius * 0.28f, headCenter.y - jewelRadius * 0.28f),
  )
}
