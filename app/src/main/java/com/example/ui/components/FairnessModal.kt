package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.ludo.RollAuditStats
import kotlin.math.max

@Composable
fun FairnessModal(
  stats: RollAuditStats,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = Modifier.testTag("fairness_modal"),
    icon = {
      Icon(
        imageVector = Icons.Rounded.VerifiedUser,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(32.dp),
      )
    },
    title = {
      Text(
        text = "100% Pure Luck & Fair RNG",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Every roll in Pure Ludo is mathematically independent with zero hidden algorithms.",
          style = MaterialTheme.typography.bodyMedium,
        )

        FairnessBullet(
          title = "Cryptographic CSPRNG (SecureRandom)",
          detail = "Uses the device's OS-backed SecureRandom source rather than predictable pseudo-random seeds.",
        )
        FairnessBullet(
          title = "Rejection Sampling (Zero Modulo Bias)",
          detail = "Draws an unsigned byte (0–255), discards values 252–255, and maps 0–251 evenly to 1–6 so every face has an exact 1/6 (16.67%) probability.",
        )
        FairnessBullet(
          title = "Zero Manipulation Guarantees",
          detail = "No pity timers, no rubber-banding, no catch-up boosts, no streak rigging, and bots roll with the exact same unbiased die.",
        )

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "Session Roll Audit",
                style = MaterialTheme.typography.labelLarge,
              )
              Text(
                text = "${stats.totalRolls} rolls",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            val maxCount = max(1, stats.faceCounts.values.maxOrNull() ?: 1)
            (1..6).forEach { face ->
              val count = stats.faceCounts[face] ?: 0
              val pct = if (stats.totalRolls > 0) (count * 100.0 / stats.totalRolls) else 0.0
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "$face",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.size(16.dp),
                )
                Box(
                  modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                ) {
                  val fraction = if (stats.totalRolls == 0) 0f else count.toFloat() / maxCount.toFloat()
                  Box(
                    modifier = Modifier
                      .fillMaxWidth(fraction.coerceIn(0f, 1f))
                      .fillMaxHeight()
                      .clip(RoundedCornerShape(5.dp))
                      .background(MaterialTheme.colorScheme.secondary),
                  )
                }
                Text(
                  text = if (stats.totalRolls > 0) {
                    "$count (${String.format("%.0f", pct)}%)"
                  } else {
                    "0"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Rejected bias-guard bytes: ${stats.totalRejectedSamples}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("close_fairness_button"),
      ) {
        Text("Got It")
      }
    },
  )
}

@Composable
private fun FairnessBullet(
  title: String,
  detail: String,
) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Icon(
      imageVector = Icons.Rounded.CheckCircle,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.secondary,
      modifier = Modifier
        .padding(top = 2.dp)
        .size(16.dp),
    )
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
      )
      Text(
        text = detail,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
