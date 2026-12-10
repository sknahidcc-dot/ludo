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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.domain.ludo.LudoGameState
import com.example.domain.ludo.PlayerColor
import com.example.domain.ludo.TurnPhase
import com.example.ui.theme.DiceWellDark
import com.example.ui.theme.DiceWellLight
import com.example.ui.theme.GoldFrame
import com.example.ui.theme.GoldFrameWarm
import com.example.ui.theme.RoyalBlueMid
import com.example.ui.theme.RoyalBlueTop
import com.example.ui.theme.palette
import kotlin.math.roundToInt

/**
 * Gold-framed Royal Blue corner dice pod matching the classic Ludo screenshot:
 * - Mini teardrop token emblem on the outer edge
 * - Raised warm square dice well holding the 3D white die
 * - Animated golden-orange pointer arrow beside the active player's die
 */
@Composable
fun PlayerDicePod(
  color: PlayerColor,
  gameState: LudoGameState,
  diceFace: Int,
  isDiceRolling: Boolean,
  alignDiceEnd: Boolean,
  onRollForPlayer: (PlayerColor) -> Unit,
  onOpenSetup: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val seat = gameState.players.first { it.color == color }
  val palette = color.palette()
  val isCurrentTurn = seat.isActive &&
    gameState.currentTurnColor == color &&
    gameState.phase != TurnPhase.GAME_OVER
  val canTapToRoll = isCurrentTurn &&
    gameState.phase == TurnPhase.WAITING_FOR_ROLL &&
    !isDiceRolling &&
    !seat.isBot
  val isRollingThisDie = isCurrentTurn && isDiceRolling

  val infiniteTransition = rememberInfiniteTransition(label = "arrow_bounce_${color.name}")
  val arrowBouncePx by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 7f,
    animationSpec = infiniteRepeatable(
      animation = tween(420, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "arrow_bounce",
  )

  val rollRotation by animateFloatAsState(
    targetValue = if (isRollingThisDie) 20f else 0f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "pod_dice_rot",
  )

  val rollScale by animateFloatAsState(
    targetValue = if (isRollingThisDie) 1.12f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "pod_dice_scale",
  )

  if (!seat.isActive) {
    Row(
      modifier = modifier
        .testTag("player_pod_${color.name.lowercase()}"),
      horizontalArrangement = if (alignDiceEnd) Arrangement.End else Arrangement.Start,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        onClick = onOpenSetup,
        shape = RoundedCornerShape(10.dp),
        color = RoyalBlueMid.copy(alpha = 0.72f),
        modifier = Modifier
          .border(1.5.dp, GoldFrame.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
          .alpha(0.75f),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Canvas(modifier = Modifier.size(22.dp)) {
            drawTeardropToken(
              center = center,
              pinRadius = size.minDimension * 0.42f,
              color = palette.main.copy(alpha = 0.5f),
              darkColor = palette.dark.copy(alpha = 0.5f),
            )
          }
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Enable ${color.displayName} player",
            tint = GoldFrame,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
    return
  }

  val podRowArrangement = if (alignDiceEnd) Arrangement.End else Arrangement.Start

  Row(
    modifier = modifier.testTag("player_pod_${color.name.lowercase()}"),
    horizontalArrangement = podRowArrangement,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // If aligned on right side (Green / Yellow), pointer arrow sits on the LEFT of the pod
    if (alignDiceEnd && canTapToRoll) {
      TurnPointerArrow(
        pointLeft = false, // points right toward the die
        modifier = Modifier
          .offset { IntOffset(x = arrowBouncePx.roundToInt(), y = 0) }
          .padding(end = 6.dp),
      )
    }

    // Gold-framed Royal Blue Dock Pod
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier
        .shadow(elevation = if (isCurrentTurn) 8.dp else 3.dp, shape = RoundedCornerShape(10.dp))
        .clip(RoundedCornerShape(10.dp))
        .background(
          brush = Brush.verticalGradient(
            colors = listOf(RoyalBlueTop, RoyalBlueMid),
          ),
        )
        .border(
          width = if (isCurrentTurn) 2.4.dp else 1.8.dp,
          color = if (isCurrentTurn) GoldFrame else GoldFrame.copy(alpha = 0.72f),
          shape = RoundedCornerShape(10.dp),
        )
        .clickable(enabled = canTapToRoll, onClick = { onRollForPlayer(color) })
        .padding(horizontal = 8.dp, vertical = 5.dp),
    ) {
      if (!alignDiceEnd) {
        MiniPawnBadge(
          color = palette.main,
          darkColor = palette.dark,
          modifier = Modifier.size(30.dp),
        )
      }

      // Warm peach-ivory raised square Dice Well (empty unless it is this player's turn)
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(50.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(
            brush = Brush.verticalGradient(
              colors = listOf(DiceWellLight, DiceWellDark),
            ),
          )
          .border(2.dp, Color(0xFFFFE57F), RoundedCornerShape(8.dp))
          .padding(5.dp)
          .testTag("player_dice_${color.name.lowercase()}"),
      ) {
        if (isCurrentTurn) {
          PodDieFace(
            face = diceFace,
            accentColor = palette.main,
            canTap = canTapToRoll,
            rollScale = rollScale,
            rollRotation = rollRotation,
            modifier = Modifier
              .size(40.dp)
              .testTag("active_die_face_${color.name.lowercase()}"),
          )
        }
      }

      if (alignDiceEnd) {
        MiniPawnBadge(
          color = palette.main,
          darkColor = palette.dark,
          modifier = Modifier.size(30.dp),
        )
      }
    }

    // If aligned on left side (Red / Blue), pointer arrow sits on the RIGHT of the pod pointing left
    if (!alignDiceEnd && canTapToRoll) {
      TurnPointerArrow(
        pointLeft = true,
        modifier = Modifier
          .offset { IntOffset(x = (-arrowBouncePx).roundToInt(), y = 0) }
          .padding(start = 6.dp),
      )
    }
  }
}

@Composable
private fun MiniPawnBadge(
  color: Color,
  darkColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    drawTeardropToken(
      center = center,
      pinRadius = size.minDimension * 0.44f,
      color = color,
      darkColor = darkColor,
    )
  }
}

@Composable
private fun PodDieFace(
  face: Int,
  accentColor: Color,
  canTap: Boolean,
  rollScale: Float,
  rollRotation: Float,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .semantics {
        contentDescription = buildString {
          append("Die showing $face")
          if (canTap) append(", tap to roll")
        }
      },
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .scale(rollScale)
        .rotate(rollRotation),
    ) {
      val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())
      drawRoundRect(
        brush = Brush.verticalGradient(
          colors = listOf(Color(0xFFFFFFFF), Color(0xFFE7E9EE)),
        ),
        cornerRadius = corner,
      )
      drawRoundRect(
        color = Color(0xFF9EA5B2),
        cornerRadius = corner,
        style = Stroke(width = 1.dp.toPx()),
      )

      val pipColor = if (face == 6) accentColor else Color(0xFF151922)
      val pipRadius = size.minDimension * 0.10f
      val left = size.width * 0.27f
      val centerX = size.width * 0.50f
      val right = size.width * 0.73f
      val top = size.height * 0.27f
      val centerY = size.height * 0.50f
      val bottom = size.height * 0.73f

      val pips = when (face) {
        1 -> listOf(Offset(centerX, centerY))
        2 -> listOf(Offset(left, top), Offset(right, bottom))
        3 -> listOf(Offset(left, top), Offset(centerX, centerY), Offset(right, bottom))
        4 -> listOf(Offset(left, top), Offset(right, top), Offset(left, bottom), Offset(right, bottom))
        5 -> listOf(
          Offset(left, top), Offset(right, top),
          Offset(centerX, centerY),
          Offset(left, bottom), Offset(right, bottom),
        )
        else -> listOf(
          Offset(left, top), Offset(right, top),
          Offset(left, centerY), Offset(right, centerY),
          Offset(left, bottom), Offset(right, bottom),
        )
      }

      pips.forEach { offset ->
        drawCircle(
          color = pipColor,
          radius = if (face == 1) pipRadius * 1.45f else pipRadius,
          center = offset,
        )
      }
    }
  }
}

@Composable
private fun TurnPointerArrow(
  pointLeft: Boolean,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(28.dp)) {
    val w = size.width
    val h = size.height
    val path = if (pointLeft) {
      Path().apply {
        moveTo(0f, h * 0.50f)
        lineTo(w * 0.56f, h * 0.14f)
        lineTo(w * 0.56f, h * 0.34f)
        lineTo(w, h * 0.34f)
        lineTo(w, h * 0.66f)
        lineTo(w * 0.56f, h * 0.66f)
        lineTo(w * 0.56f, h * 0.86f)
        close()
      }
    } else {
      Path().apply {
        moveTo(w, h * 0.50f)
        lineTo(w * 0.44f, h * 0.14f)
        lineTo(w * 0.44f, h * 0.34f)
        lineTo(0f, h * 0.34f)
        lineTo(0f, h * 0.66f)
        lineTo(w * 0.44f, h * 0.66f)
        lineTo(w * 0.44f, h * 0.86f)
        close()
      }
    }

    drawPath(
      path = path,
      brush = Brush.verticalGradient(colors = listOf(GoldFrame, GoldFrameWarm)),
    )
    drawPath(
      path = path,
      color = Color(0xFF4A2500),
      style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round),
    )
  }
}
