package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import com.example.domain.ludo.LudoGameState
import com.example.ui.theme.palette

@Composable
fun RulesModal(
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = Modifier.testTag("rules_modal"),
    icon = {
      Icon(
        imageVector = Icons.Rounded.MenuBook,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(30.dp),
      )
    },
    title = {
      Text(
        text = "Standard Ludo Rules",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        RuleItem(
          heading = "Leaving the Yard",
          body = "Roll a 6 to move a token from your colored Yard onto your Start square.",
        )
        RuleItem(
          heading = "Bonus Rolls & Three 6s",
          body = "Rolling a 6, capturing an opponent, or reaching the Home Goal grants a bonus roll. Rolling three 6s in a row forfeits that third roll and passes the turn.",
        )
        RuleItem(
          heading = "Captures & Safe Squares",
          body = "Landing on an opponent token on a normal white square sends it back to its Yard. Colored Start squares and Star squares (8 total) are safe from capture.",
        )
        RuleItem(
          heading = "Exact Roll to Finish",
          body = "Your colored Home Stretch is private and safe. You must roll the exact remaining steps to enter the center Home Goal.",
        )
        RuleItem(
          heading = "Winning",
          body = "Get all 4 tokens into the center Home Goal to claim 1st place. Remaining players continue for 2nd and 3rd.",
        )
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Close")
      }
    },
  )
}

@Composable
private fun RuleItem(heading: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(text = heading, style = MaterialTheme.typography.labelLarge)
    Text(
      text = body,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
fun WinnerPodiumDialog(
  gameState: LudoGameState,
  onPlayAgain: () -> Unit,
  onOpenSetup: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = Modifier.testTag("winner_podium_modal"),
    icon = {
      Icon(
        imageVector = Icons.Rounded.EmojiEvents,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(36.dp),
      )
    },
    title = {
      Text(
        text = "Match Complete!",
        style = MaterialTheme.typography.headlineMedium,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        gameState.winners.forEachIndexed { idx, color ->
          val seat = gameState.players.first { it.color == color }
          val palette = color.palette()
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (idx == 0) palette.tint else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "#${idx + 1}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (idx == 0) palette.dark else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Box(
                modifier = Modifier
                  .size(12.dp)
                  .clip(CircleShape)
                  .background(palette.main),
              )
              Text(
                text = seat.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
        Text(
          text = "Total fair rolls in match: ${gameState.rollStats.totalRolls}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    confirmButton = {
      Button(onClick = onPlayAgain) {
        Text("Play Again")
      }
    },
    dismissButton = {
      TextButton(onClick = onOpenSetup) {
        Text("Change Players")
      }
    },
  )
}
