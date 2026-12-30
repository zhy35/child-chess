package com.gdpu.childchess

sealed class GameState {
    object PlayerXTurn : GameState()
    object PlayerOTurn : GameState()
    data class Win(val winner: Player) : GameState()
    object Draw : GameState()
}

enum class Player { X, O, EMPTY }

enum class GameType(val rows: Int, val cols: Int, val winLen: Int) {
    TIC_TAC_TOE(3, 3, 3),
    FOUR_IN_ROW(4, 7, 4),
    MINI_GOMOKU(7, 7, 5)
}

enum class GameMode { PVP, PVE }

enum class Difficulty(val depth: Int, val randomRate: Double, val attackWeight: Double) {
    EASY(1, 0.45, 0.8),
    MEDIUM(3, 0.15, 1.0),
    HARD(5, 0.0, 1.2)
}

data class Move(val row: Int, val col: Int)

data class GameRecord(
    val id: Long = 0,
    val gameType: String,
    val mode: String,
    val difficulty: String,
    val winner: String,
    val totalMoves: Int,
    val durationMs: Long
)
