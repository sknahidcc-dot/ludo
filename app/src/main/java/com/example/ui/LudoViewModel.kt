package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.LudoSoundEffects
import com.example.audio.NoOpLudoSoundEffects
import com.example.domain.ludo.LudoBotStrategy
import com.example.domain.ludo.LudoEngine
import com.example.domain.ludo.LudoEngine.allAreIndistinguishable
import com.example.domain.ludo.LudoGameState
import com.example.domain.ludo.PlayerColor
import com.example.domain.ludo.PlayerSeat
import com.example.domain.ludo.SeatControl
import com.example.domain.ludo.TokenState
import com.example.domain.ludo.TurnPhase
import com.example.domain.rng.DiceRoller
import com.example.domain.rng.FairDiceRoller
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LudoUiState(
  val gameState: LudoGameState,
  val displayDiceFace: Int = 6,
  val lastDiceByPlayer: Map<PlayerColor, Int> = PlayerColor.entries.associateWith { 6 },
  val isDiceRolling: Boolean = false,
  val isSoundMuted: Boolean = false,
  val showFairnessModal: Boolean = false,
  val showRulesModal: Boolean = false,
  val showSetupModal: Boolean = false,
  val showWinnerModal: Boolean = false,
)

class LudoViewModel(
  private val diceRoller: DiceRoller = FairDiceRoller(),
  private var soundEffects: LudoSoundEffects = NoOpLudoSoundEffects,
  private val enableAnimations: Boolean = true,
) : ViewModel() {

  private val defaultSeats = listOf(
    PlayerSeat(PlayerColor.RED, SeatControl.HUMAN, "Red"),
    PlayerSeat(PlayerColor.GREEN, SeatControl.HUMAN, "Green"),
    PlayerSeat(PlayerColor.YELLOW, SeatControl.HUMAN, "Yellow"),
    PlayerSeat(PlayerColor.BLUE, SeatControl.HUMAN, "Blue"),
  )

  private val _uiState = MutableStateFlow(
    LudoUiState(
      gameState = LudoEngine.createInitialGame(defaultSeats),
    ),
  )
  val uiState: StateFlow<LudoUiState> = _uiState.asStateFlow()

  private var turnJob: Job? = null

  fun attachSoundEffects(effects: LudoSoundEffects) {
    if (soundEffects === NoOpLudoSoundEffects) {
      soundEffects = effects
      soundEffects.setMuted(_uiState.value.isSoundMuted)
    }
  }

  fun toggleSound() {
    _uiState.update {
      val nextMuted = !it.isSoundMuted
      soundEffects.setMuted(nextMuted)
      it.copy(isSoundMuted = nextMuted)
    }
  }

  fun rollDice() {
    rollDiceFor(_uiState.value.gameState.currentTurnColor)
  }

  fun rollDiceFor(color: PlayerColor) {
    val current = _uiState.value.gameState
    if (current.currentTurnColor != color) return
    if (current.phase != TurnPhase.WAITING_FOR_ROLL || _uiState.value.isDiceRolling) return
    if (current.currentPlayerSeat.isBot) return
    executeRollSequence()
  }

  fun selectToken(tokenId: Int) {
    val current = _uiState.value.gameState
    if (current.phase != TurnPhase.SELECT_TOKEN) return
    if (current.currentPlayerSeat.isBot) return
    if (current.legalMoves.none { it.tokenId == tokenId }) return
    executeMoveSequence(tokenId)
  }

  fun startNewMatch(seats: List<PlayerSeat>) {
    turnJob?.cancel()
    val fresh = LudoEngine.createInitialGame(seats)
    _uiState.update {
      it.copy(
        gameState = fresh,
        displayDiceFace = 6,
        lastDiceByPlayer = PlayerColor.entries.associateWith { 6 },
        isDiceRolling = false,
        showSetupModal = false,
        showWinnerModal = false,
      )
    }
    maybeScheduleBotTurn()
  }

  fun restartCurrentMatch() {
    startNewMatch(_uiState.value.gameState.players)
  }

  fun setFairnessModalVisible(visible: Boolean) {
    _uiState.update { it.copy(showFairnessModal = visible) }
  }

  fun setRulesModalVisible(visible: Boolean) {
    _uiState.update { it.copy(showRulesModal = visible) }
  }

  fun setSetupModalVisible(visible: Boolean) {
    _uiState.update { it.copy(showSetupModal = visible) }
  }

  fun dismissWinnerModal() {
    _uiState.update { it.copy(showWinnerModal = false) }
  }

  private fun executeRollSequence() {
    turnJob?.cancel()
    turnJob = viewModelScope.launch {
      performRollForCurrentPlayer()
    }
  }

  private suspend fun performRollForCurrentPlayer() {
    val activeColor = _uiState.value.gameState.currentTurnColor
    soundEffects.playDiceRoll()

    _uiState.update {
      it.copy(
        isDiceRolling = true,
        gameState = it.gameState.copy(phase = TurnPhase.ROLLING_DICE),
      )
    }

    if (enableAnimations) {
      val visualFaces = listOf(2, 5, 3, 6, 1, 4)
      for (face in visualFaces) {
        _uiState.update { state ->
          state.copy(
            displayDiceFace = face,
            lastDiceByPlayer = state.lastDiceByPlayer + (activeColor to face),
          )
        }
        delay(45L)
      }
    }

    val outcome = diceRoller.roll()
    val afterRoll = LudoEngine.onDiceRolled(
      state = _uiState.value.gameState,
      diceValue = outcome.value,
      rejectedSamples = outcome.rejectedSamples,
    )

    _uiState.update { state ->
      state.copy(
        isDiceRolling = false,
        displayDiceFace = outcome.value,
        lastDiceByPlayer = state.lastDiceByPlayer + (activeColor to outcome.value),
        gameState = afterRoll,
      )
    }

    if (afterRoll.phase == TurnPhase.SELECT_TOKEN) {
      val seat = afterRoll.currentPlayerSeat
      if (seat.isBot) {
        if (enableAnimations) delay(360L)
        val botMove = LudoBotStrategy.chooseMove(afterRoll)
        if (botMove != null) {
          executeMoveInsideCoroutine(botMove.tokenId)
        }
      } else if (afterRoll.legalMoves.size == 1 || afterRoll.legalMoves.allAreIndistinguishable(afterRoll)) {
        if (enableAnimations) delay(240L)
        executeMoveInsideCoroutine(afterRoll.legalMoves.first().tokenId)
      }
    } else {
      maybeScheduleBotTurnInsideCoroutine()
    }
  }

  private fun executeMoveSequence(tokenId: Int) {
    turnJob?.cancel()
    turnJob = viewModelScope.launch {
      executeMoveInsideCoroutine(tokenId)
    }
  }

  private suspend fun executeMoveInsideCoroutine(tokenId: Int) {
    val preMoveState = _uiState.value.gameState
    val move = preMoveState.legalMoves.firstOrNull { it.tokenId == tokenId } ?: return

    if (enableAnimations) {
      _uiState.update {
        it.copy(
          gameState = preMoveState.copy(
            phase = TurnPhase.ANIMATING_MOVE,
            animatingTokenId = tokenId,
          ),
        )
      }

      if (move.fromProgress == TokenState.YARD_PROGRESS) {
        soundEffects.playTokenStep()
        delay(150L)
      } else {
        for (step in (move.fromProgress + 1)..move.toProgress) {
          soundEffects.playTokenStep()
          val steppedTokens = _uiState.value.gameState.tokens.map { token ->
            if (token.id == tokenId) token.copy(progress = step) else token
          }
          _uiState.update {
            it.copy(gameState = it.gameState.copy(tokens = steppedTokens))
          }
          delay(85L)
        }
      }
    } else {
      soundEffects.playTokenStep()
    }

    val resolved = LudoEngine.applyMove(preMoveState, tokenId)
    when {
      resolved.phase == TurnPhase.GAME_OVER -> soundEffects.playVictory()
      move.willCapture.isNotEmpty() -> soundEffects.playCapture()
      move.willReachGoal -> soundEffects.playHomeGoal()
    }

    _uiState.update {
      it.copy(
        gameState = resolved,
        showWinnerModal = resolved.phase == TurnPhase.GAME_OVER,
      )
    }

    maybeScheduleBotTurnInsideCoroutine()
  }

  private fun maybeScheduleBotTurn() {
    turnJob?.cancel()
    turnJob = viewModelScope.launch {
      maybeScheduleBotTurnInsideCoroutine()
    }
  }

  private suspend fun maybeScheduleBotTurnInsideCoroutine() {
    val state = _uiState.value.gameState
    if (state.phase == TurnPhase.WAITING_FOR_ROLL && state.currentPlayerSeat.isBot) {
      if (enableAnimations) delay(420L)
      performRollForCurrentPlayer()
    }
  }
}
