package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.AndroidLudoSoundEffects
import com.example.domain.ludo.PlayerColor
import com.example.ui.components.FairnessModal
import com.example.ui.components.LudoBoard
import com.example.ui.components.LudoWallpaperBackground
import com.example.ui.components.MatchSetupModal
import com.example.ui.components.PlayerDicePod
import com.example.ui.components.RulesModal
import com.example.ui.components.WinnerPodiumDialog
import com.example.ui.theme.GoldFrame
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.RoyalBlueMid
import com.example.ui.theme.RoyalBlueTop
import com.example.ui.theme.palette

@Composable
fun PureLudoScreen(
  viewModel: LudoViewModel = viewModel(),
) {
  val context = LocalContext.current.applicationContext
  val soundEffects = remember(context) { AndroidLudoSoundEffects(context) }
  DisposableEffect(soundEffects) {
    viewModel.attachSoundEffects(soundEffects)
    onDispose { soundEffects.release() }
  }

  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val gameState = uiState.gameState

  Box(modifier = Modifier.fillMaxSize()) {
    LudoWallpaperBackground()

    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
      val isWideLayout = maxWidth >= 700.dp || maxWidth > maxHeight * 1.15f

      if (isWideLayout) {
        Row(
          modifier = Modifier.fillMaxSize(),
          horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier = Modifier
              .weight(0.68f)
              .fillMaxHeight()
              .widthIn(max = 220.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            PlayerDicePod(
              color = PlayerColor.RED,
              gameState = gameState,
              diceFace = uiState.lastDiceByPlayer[PlayerColor.RED] ?: 6,
              isDiceRolling = uiState.isDiceRolling,
              alignDiceEnd = false,
              onRollForPlayer = viewModel::rollDiceFor,
              onOpenSetup = { viewModel.setSetupModalVisible(true) },
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              TurnStatusPill(
                statusMessage = gameState.statusMessage,
                activeColor = gameState.currentTurnColor,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldCircleActionButton(
                  icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                  contentDescription = "Players & Match Setup",
                  onClick = { viewModel.setSetupModalVisible(true) },
                  modifier = Modifier.testTag("setup_match_button"),
                )
                GoldCircleActionButton(
                  icon = if (uiState.isSoundMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                  contentDescription = if (uiState.isSoundMuted) "Unmute sounds" else "Mute sounds",
                  onClick = viewModel::toggleSound,
                  modifier = Modifier.testTag("sound_toggle_button"),
                )
              }
            }

            PlayerDicePod(
              color = PlayerColor.BLUE,
              gameState = gameState,
              diceFace = uiState.lastDiceByPlayer[PlayerColor.BLUE] ?: 6,
              isDiceRolling = uiState.isDiceRolling,
              alignDiceEnd = false,
              onRollForPlayer = viewModel::rollDiceFor,
              onOpenSetup = { viewModel.setSetupModalVisible(true) },
            )
          }

          Box(
            modifier = Modifier
              .weight(1.35f)
              .fillMaxHeight(),
            contentAlignment = Alignment.Center,
          ) {
            LudoBoard(
              gameState = gameState,
              onTokenClick = viewModel::selectToken,
              modifier = Modifier.widthIn(max = 580.dp),
            )
          }

          Column(
            modifier = Modifier
              .weight(0.68f)
              .fillMaxHeight()
              .widthIn(max = 220.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            PlayerDicePod(
              color = PlayerColor.GREEN,
              gameState = gameState,
              diceFace = uiState.lastDiceByPlayer[PlayerColor.GREEN] ?: 6,
              isDiceRolling = uiState.isDiceRolling,
              alignDiceEnd = true,
              onRollForPlayer = viewModel::rollDiceFor,
              onOpenSetup = { viewModel.setSetupModalVisible(true) },
            )

            Column(
              horizontalAlignment = Alignment.End,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FairRngBadgePill(
                onClick = { viewModel.setFairnessModalVisible(true) },
                modifier = Modifier.testTag("fairness_badge_button"),
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldCircleActionButton(
                  icon = Icons.Rounded.MenuBook,
                  contentDescription = "Ludo rules",
                  onClick = { viewModel.setRulesModalVisible(true) },
                  modifier = Modifier.testTag("rules_button"),
                )
                GoldCircleActionButton(
                  icon = Icons.Rounded.Refresh,
                  contentDescription = "Restart match",
                  onClick = viewModel::restartCurrentMatch,
                  modifier = Modifier.testTag("restart_match_button"),
                )
              }
            }

            PlayerDicePod(
              color = PlayerColor.YELLOW,
              gameState = gameState,
              diceFace = uiState.lastDiceByPlayer[PlayerColor.YELLOW] ?: 6,
              isDiceRolling = uiState.isDiceRolling,
              alignDiceEnd = true,
              onRollForPlayer = viewModel::rollDiceFor,
              onOpenSetup = { viewModel.setSetupModalVisible(true) },
            )
          }
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 540.dp)
            .align(Alignment.Center),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          // Top utility strip: Fair RNG badge + Sound/Rules/Restart
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            FairRngBadgePill(
              onClick = { viewModel.setFairnessModalVisible(true) },
              modifier = Modifier.testTag("fairness_badge_button"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              GoldCircleActionButton(
                icon = if (uiState.isSoundMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                contentDescription = if (uiState.isSoundMuted) "Unmute sounds" else "Mute sounds",
                onClick = viewModel::toggleSound,
                modifier = Modifier.testTag("sound_toggle_button"),
              )
              GoldCircleActionButton(
                icon = Icons.Rounded.MenuBook,
                contentDescription = "Standard Ludo rules",
                onClick = { viewModel.setRulesModalVisible(true) },
                modifier = Modifier.testTag("rules_button"),
              )
              GoldCircleActionButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = "Restart match",
                onClick = viewModel::restartCurrentMatch,
                modifier = Modifier.testTag("restart_match_button"),
              )
            }
          }

          // Top Corner Dice Pods: RED (left) & GREEN (right) directly above their yards
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
          ) {
            PlayerDicePod(
              color = PlayerColor.RED,
              gameState = gameState,
              diceFace = uiState.lastDiceByPlayer[PlayerColor.RED] ?: 6,
              isDiceRolling = uiState.isDiceRolling,
              alignDiceEnd = false,
              onRollForPlayer = viewModel::rollDiceFor,
              onOpenSetup = { viewModel.setSetupModalVisible(true) },
              modifier = Modifier.weight(1f),
            )
            PlayerDicePod(
              color = PlayerColor.GREEN,
              gameState = gameState,
              diceFace = uiState.lastDiceByPlayer[PlayerColor.GREEN] ?: 6,
              isDiceRolling = uiState.isDiceRolling,
              alignDiceEnd = true,
              onRollForPlayer = viewModel::rollDiceFor,
              onOpenSetup = { viewModel.setSetupModalVisible(true) },
              modifier = Modifier.weight(1f),
            )
          }

          // Center Full-Width Classic Ludo Board (scales cleanly within remaining height)
          BoxWithConstraints(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            val boardSide = minOf(maxWidth, maxHeight, 540.dp)
            LudoBoard(
              gameState = gameState,
              onTokenClick = viewModel::selectToken,
              modifier = Modifier.size(boardSide),
            )
          }

          // Bottom Corner Dice Pods: BLUE (left) & YELLOW (right) directly below their yards
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            PlayerDicePod(
              color = PlayerColor.BLUE,
              gameState = gameState,
              diceFace = uiState.lastDiceByPlayer[PlayerColor.BLUE] ?: 6,
              isDiceRolling = uiState.isDiceRolling,
              alignDiceEnd = false,
              onRollForPlayer = viewModel::rollDiceFor,
              onOpenSetup = { viewModel.setSetupModalVisible(true) },
              modifier = Modifier.weight(1f),
            )
            PlayerDicePod(
              color = PlayerColor.YELLOW,
              gameState = gameState,
              diceFace = uiState.lastDiceByPlayer[PlayerColor.YELLOW] ?: 6,
              isDiceRolling = uiState.isDiceRolling,
              alignDiceEnd = true,
              onRollForPlayer = viewModel::rollDiceFor,
              onOpenSetup = { viewModel.setSetupModalVisible(true) },
              modifier = Modifier.weight(1f),
            )
          }

          // Bottom dock: circular gold Menu/Setup button on left + turn status pill
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            GoldCircleActionButton(
              icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
              contentDescription = "Players & Match Setup",
              onClick = { viewModel.setSetupModalVisible(true) },
              modifier = Modifier.testTag("setup_match_button"),
            )

            TurnStatusPill(
              statusMessage = gameState.statusMessage,
              activeColor = gameState.currentTurnColor,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }

  if (uiState.showFairnessModal) {
    FairnessModal(
      stats = gameState.rollStats,
      onDismiss = { viewModel.setFairnessModalVisible(false) },
    )
  }

  if (uiState.showRulesModal) {
    RulesModal(
      onDismiss = { viewModel.setRulesModalVisible(false) },
    )
  }

  if (uiState.showSetupModal) {
    MatchSetupModal(
      initialSeats = gameState.players,
      onStartMatch = viewModel::startNewMatch,
      onDismiss = { viewModel.setSetupModalVisible(false) },
    )
  }

  if (uiState.showWinnerModal) {
    WinnerPodiumDialog(
      gameState = gameState,
      onPlayAgain = viewModel::restartCurrentMatch,
      onOpenSetup = {
        viewModel.dismissWinnerModal()
        viewModel.setSetupModalVisible(true)
      },
      onDismiss = viewModel::dismissWinnerModal,
    )
  }
}

@Composable
private fun GoldCircleActionButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = RoyalBlueMid,
    modifier = modifier
      .size(48.dp)
      .shadow(6.dp, CircleShape)
      .border(2.dp, GoldFrame, CircleShape),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.background(
        Brush.verticalGradient(listOf(RoyalBlueTop, RoyalBlueDeep)),
      ),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = GoldFrame,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

@Composable
private fun TurnStatusPill(
  statusMessage: String,
  activeColor: PlayerColor,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(24.dp),
    color = RoyalBlueDeep.copy(alpha = 0.85f),
  ) {
    Row(
      modifier = Modifier
        .border(1.2.dp, GoldFrame.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier
          .size(10.dp)
          .background(activeColor.palette().main, CircleShape)
          .border(1.dp, Color.White, CircleShape),
      )
      Text(
        text = statusMessage,
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun FairRngBadgePill(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = RoyalBlueDeep.copy(alpha = 0.88f),
    modifier = modifier.border(1.3.dp, GoldFrame.copy(alpha = 0.75f), RoundedCornerShape(18.dp)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.VerifiedUser,
        contentDescription = "Fair randomness info",
        modifier = Modifier.size(15.dp),
        tint = GoldFrame,
      )
      Text(
        text = "100% Fair RNG",
        style = MaterialTheme.typography.labelSmall,
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}
