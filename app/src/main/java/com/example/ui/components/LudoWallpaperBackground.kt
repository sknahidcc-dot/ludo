package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.RoyalBlueMid
import com.example.ui.theme.RoyalBlueTop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Diagonal royal-blue Ludo-pattern watermark background matching the classic tabletop aesthetic.
 */
@Composable
fun LudoWallpaperBackground(
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.fillMaxSize()) {
    drawRect(
      brush = Brush.verticalGradient(
        colors = listOf(RoyalBlueTop, RoyalBlueMid, RoyalBlueDeep),
      ),
    )

    val tileSize = 180.dp.toPx()
    withTransform({
      rotate(degrees = -22f, pivot = Offset(size.width / 2f, size.height / 2f))
    }) {
      val cols = (size.width / tileSize).toInt() + 4
      val rows = (size.height / tileSize).toInt() + 4
      for (r in -2..rows) {
        for (c in -2..cols) {
          val origin = Offset(c * tileSize, r * tileSize)
          drawWatermarkMiniBoard(origin, tileSize)
        }
      }
    }
  }
}

private fun DrawScope.drawWatermarkMiniBoard(origin: Offset, boardSize: Float) {
  val cell = boardSize / 15f
  val faintLine = Color.White.copy(alpha = 0.065f)
  val faintYard = Color.White.copy(alpha = 0.05f)
  val faintSpot = Color(0xFF041434).copy(alpha = 0.16f)

  // Outer mini board square
  drawRect(
    color = faintLine,
    topLeft = origin,
    size = Size(boardSize, boardSize),
    style = Stroke(width = 1.2.dp.toPx()),
  )

  // Four 6x6 corner yards
  val yardOrigins = listOf(
    Offset(0f, 0f),
    Offset(9f * cell, 0f),
    Offset(0f, 9f * cell),
    Offset(9f * cell, 9f * cell),
  )
  yardOrigins.forEach { offset ->
    val tl = origin + offset
    drawRect(
      color = faintYard,
      topLeft = tl,
      size = Size(cell * 6f, cell * 6f),
    )
    drawRect(
      color = faintLine,
      topLeft = tl + Offset(cell, cell),
      size = Size(cell * 4f, cell * 4f),
      style = Stroke(width = 1.dp.toPx()),
    )
    for (sx in listOf(2.1f, 3.9f)) {
      for (sy in listOf(2.1f, 3.9f)) {
        drawCircle(
          color = faintSpot,
          radius = cell * 0.55f,
          center = tl + Offset(sx * cell, sy * cell),
        )
      }
    }
  }

  // Mini grid lines on arms
  for (i in 0..15) {
    val p = i * cell
    drawLine(
      color = faintLine,
      start = origin + Offset(p, 6f * cell),
      end = origin + Offset(p, 9f * cell),
      strokeWidth = 0.8.dp.toPx(),
    )
    drawLine(
      color = faintLine,
      start = origin + Offset(6f * cell, p),
      end = origin + Offset(9f * cell, p),
      strokeWidth = 0.8.dp.toPx(),
    )
  }

  // Subtle star marks
  val starCenters = listOf(
    Offset(2.5f * cell, 8.5f * cell),
    Offset(6.5f * cell, 2.5f * cell),
    Offset(12.5f * cell, 6.5f * cell),
    Offset(8.5f * cell, 12.5f * cell),
  )
  starCenters.forEach { sc ->
    val center = origin + sc
    val r = cell * 0.28f
    for (k in 0 until 5) {
      val angle = -PI / 2.0 + k * (2.0 * PI / 5.0)
      drawLine(
        color = faintLine,
        start = center,
        end = Offset(center.x + (r * cos(angle)).toFloat(), center.y + (r * sin(angle)).toFloat()),
        strokeWidth = 0.8.dp.toPx(),
      )
    }
  }
}
