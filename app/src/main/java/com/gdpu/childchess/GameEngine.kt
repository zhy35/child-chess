package com.gdpu.childchess

object GameEngine {

    fun isValidMove(board: Array<Array<Player>>, row: Int, col: Int): Boolean {
        return row in board.indices && col in board[0].indices && board[row][col] == Player.EMPTY
    }

    fun checkWin(board: Array<Array<Player>>, player: Player, winLen: Int): Boolean {
        val rows = board.size
        val cols = board[0].size
        val dirs = arrayOf(0 to 1, 1 to 0, 1 to 1, 1 to -1)

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (board[r][c] != player) continue
                for ((dr, dc) in dirs) {
                    var count = 1
                    var nr = r + dr
                    var nc = c + dc
                    while (nr in 0 until rows && nc in 0 until cols && board[nr][nc] == player) {
                        count++
                        nr += dr
                        nc += dc
                    }
                    if (count >= winLen) return true
                }
            }
        }
        return false
    }

    fun isDraw(board: Array<Array<Player>>): Boolean {
        return board.all { row -> row.all { it != Player.EMPTY } }
    }
}
