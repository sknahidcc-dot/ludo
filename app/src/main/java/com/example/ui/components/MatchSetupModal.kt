package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.ludo.PlayerColor
import com.example.domain.ludo.PlayerSeat
import com.example.domain.ludo.SeatControl
import com.example.ui.theme.palette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchSetupModal(
  initialSeats: List<PlayerSeat>,
  onStartMatch: (List<PlayerSeat>) -> Unit,
  onDismiss: () -> Unit,
) {
  var seats by remember(initialSeats) { mutableStateOf(initialSeats) }
  val activeCount = seats.count { it.isActive }

  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = Modifier.testTag("match_setup_modal"),
    title = {
      Text(
        text = "New Ludo Match",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Quick Presets",
          style = MaterialTheme.typography.labelLarge,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          PresetChip("1P vs Bot") {
            seats = listOf(
              PlayerSeat(PlayerColor.RED, SeatControl.HUMAN, "Red"),
              PlayerSeat(PlayerColor.GREEN, SeatControl.OFF, "Green"),
              PlayerSeat(PlayerColor.YELLOW, SeatControl.BOT, "Bot (Yellow)"),
              PlayerSeat(PlayerColor.BLUE, SeatControl.OFF, "Blue"),
            )
          }
          PresetChip("2P Pass & Play") {
            seats = listOf(
              PlayerSeat(PlayerColor.RED, SeatControl.HUMAN, "Player 1"),
              PlayerSeat(PlayerColor.GREEN, SeatControl.OFF, "Green"),
              PlayerSeat(PlayerColor.YELLOW, SeatControl.HUMAN, "Player 2"),
              PlayerSeat(PlayerColor.BLUE, SeatControl.OFF, "Blue"),
            )
          }
          PresetChip("3 Players") {
            seats = listOf(
              PlayerSeat(PlayerColor.RED, SeatControl.HUMAN, "Player 1"),
              PlayerSeat(PlayerColor.GREEN, SeatControl.HUMAN, "Player 2"),
              PlayerSeat(PlayerColor.YELLOW, SeatControl.HUMAN, "Player 3"),
              PlayerSeat(PlayerColor.BLUE, SeatControl.OFF, "Blue"),
            )
          }
          PresetChip("4 Players") {
            seats = listOf(
              PlayerSeat(PlayerColor.RED, SeatControl.HUMAN, "Player 1"),
              PlayerSeat(PlayerColor.GREEN, SeatControl.HUMAN, "Player 2"),
              PlayerSeat(PlayerColor.YELLOW, SeatControl.HUMAN, "Player 3"),
              PlayerSeat(PlayerColor.BLUE, SeatControl.HUMAN, "Player 4"),
            )
          }
        }

        seats.forEachIndexed { idx, seat ->
          val palette = seat.color.palette()
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier
                .border(
                  1.dp,
                  if (seat.isActive) palette.main.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                  RoundedCornerShape(14.dp),
                )
                .padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(palette.main),
                )
                Text(
                  text = seat.color.displayName,
                  style = MaterialTheme.typography.titleMedium,
                  modifier = Modifier.weight(1f),
                )
              }

              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                SeatControl.entries.forEach { controlOption ->
                  val selected = seat.control == controlOption
                  FilterChip(
                    selected = selected,
                    onClick = {
                      val updatedName = when {
                        controlOption == SeatControl.BOT && !seat.name.startsWith("Bot") ->
                          "Bot (${seat.color.displayName})"
                        controlOption == SeatControl.HUMAN && seat.name.startsWith("Bot") ->
                          seat.color.displayName
                        else -> seat.name
                      }
                      seats = seats.toMutableList().apply {
                        this[idx] = seat.copy(control = controlOption, name = updatedName)
                      }
                    },
                    label = {
                      Text(
                        text = when (controlOption) {
                          SeatControl.HUMAN -> "Human"
                          SeatControl.BOT -> "Bot"
                          SeatControl.OFF -> "Off"
                        },
                        style = MaterialTheme.typography.labelMedium,
                      )
                    },
                    modifier = Modifier
                      .weight(1f)
                      .heightIn(min = 40.dp),
                  )
                }
              }

              if (seat.isActive) {
                OutlinedTextField(
                  value = seat.name,
                  onValueChange = { newName ->
                    seats = seats.toMutableList().apply {
                      this[idx] = seat.copy(name = newName.take(18))
                    }
                  },
                  singleLine = true,
                  label = { Text("Player name") },
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }
        }

        if (activeCount < 2) {
          Text(
            text = "Enable at least 2 players to start a match.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val normalized = seats.map { seat ->
            if (seat.isActive && seat.name.isBlank()) {
              seat.copy(name = seat.color.displayName)
            } else {
              seat
            }
          }
          onStartMatch(normalized)
        },
        enabled = activeCount >= 2,
        modifier = Modifier.testTag("start_match_button"),
      ) {
        Text("Start Match")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    },
  )
}

@Composable
private fun PresetChip(
  label: String,
  onClick: () -> Unit,
) {
  FilterChip(
    selected = false,
    onClick = onClick,
    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
  )
}
