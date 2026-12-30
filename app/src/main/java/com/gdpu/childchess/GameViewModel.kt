package com.gdpu.childchess

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class GameViewModel : ViewModel() {

    private val _board = MutableLiveData<Array<Array<Player>>>()
    val board: LiveData<Array<Array<Player>>> = _board

    private val _state = MutableLiveData<GameState>(GameState.PlayerXTurn)
    val state: LiveData<GameState> = _state

    var gameType: GameType = GameType.TIC_TAC_TOE
    var mode: GameMode = GameMode.PVP
    var difficulty: Difficulty = Difficulty.MEDIUM

    private var currentPlayer: Player = Player.X
    private var aiPlayer: Player = Player.O
    private var humanPlayer: Player = Player.X
    private var aiStrategy: AiStrategy? = null
    private var moveCount = 0
    private var startTime = 0L

    fun startGame(type: GameType, gameMode: GameMode, diff: Difficulty, firstIsHuman: Boolean = true) {
        gameType = type; mode = gameMode; difficulty = diff
        humanPlayer = if (firstIsHuman) Player.X else Player.O
        aiPlayer = if (humanPlayer == Player.X) Player.O else Player.X
        currentPlayer = Player.X
        moveCount = 0
        startTime = System.currentTimeMillis()

        _board.value = Array(type.rows) { Array(type.cols) { Player.EMPTY } }
        _state.value = GameState.PlayerXTurn

        aiStrategy = when (type) {
            GameType.TIC_TAC_TOE -> TicTacToeMinimaxAi(diff)
            GameType.FOUR_IN_ROW, GameType.MINI_GOMOKU -> HeuristicLineAi(type.winLen, diff)
        }

        if (mode == GameMode.PVE && currentPlayer == aiPlayer) {
            postAiMove()
        }
    }

    fun onCellClicked(row: Int, col: Int) {
        val b = _board.value ?: return
        if (_state.value is GameState.Win || _state.value is GameState.Draw) return
        if (mode == GameMode.PVE && currentPlayer == aiPlayer) return
        if (!GameEngine.isValidMove(b, row, col)) return

        b[row][col] = currentPlayer
        moveCount++
        _board.value = b
        refreshState(b)

        if (_state.value is GameState.PlayerXTurn || _state.value is GameState.PlayerOTurn) {
            if (mode == GameMode.PVE && currentPlayer == aiPlayer) {
                postAiMove()
            }
        }
    }

    private fun postAiMove() {
        val b = _board.value ?: return
        val move = aiStrategy?.nextMove(
            Array(b.size) { r -> b[r].clone() }, aiPlayer, humanPlayer
        ) ?: return
        if (GameEngine.isValidMove(b, move.row, move.col)) {
            b[move.row][move.col] = aiPlayer
            moveCount++
            _board.value = b
            refreshState(b)
        }
    }

    private fun refreshState(b: Array<Array<Player>>) {
        if (GameEngine.checkWin(b, currentPlayer, gameType.winLen)) {
            _state.value = GameState.Win(currentPlayer)
        } else if (GameEngine.isDraw(b)) {
            _state.value = GameState.Draw
        } else {
            currentPlayer = if (currentPlayer == Player.X) Player.O else Player.X
            _state.value = if (currentPlayer == Player.X) GameState.PlayerXTurn else GameState.PlayerOTurn
        }
    }
}
