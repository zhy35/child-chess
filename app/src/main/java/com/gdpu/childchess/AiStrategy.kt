package com.gdpu.childchess

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

interface AiStrategy {
    fun nextMove(board: Array<Array<Player>>, ai: Player, human: Player): Move
}

class TicTacToeMinimaxAi(private val difficulty: Difficulty) : AiStrategy {
    override fun nextMove(board: Array<Array<Player>>, ai: Player, human: Player): Move {
        val empty = mutableListOf<Move>()
        for (r in board.indices) {
            for (c in board[0].indices) {
                if (board[r][c] == Player.EMPTY) {
                    empty.add(Move(r, c))
                }
            }
        }

        if (empty.isEmpty()) return Move(0, 0)

        if (difficulty == Difficulty.EASY && Random.nextDouble() < difficulty.randomRate) {
            return empty.random()
        }

        var bestScore = Int.MIN_VALUE
        var bestMove = empty.first()

        for (m in empty) {
            board[m.row][m.col] = ai
            val score = minimax(
                board,
                difficulty.depth,
                false,
                ai,
                human,
                Int.MIN_VALUE,
                Int.MAX_VALUE
            )
            board[m.row][m.col] = Player.EMPTY
            if (score > bestScore) {
                bestScore = score
                bestMove = m
            }
        }
        return bestMove
    }

    private fun minimax(
        board: Array<Array<Player>>,
        depth: Int,
        isMax: Boolean,
        ai: Player,
        human: Player,
        alpha: Int,
        beta: Int
    ): Int {
        if (GameEngine.checkWin(board, ai, 3)) return 10 + depth
        if (GameEngine.checkWin(board, human, 3)) return -10 - depth
        if (GameEngine.isDraw(board) || depth == 0) return 0

        var a = alpha
        var b = beta

        if (isMax) {
            var best = Int.MIN_VALUE
            for (r in 0..2) {
                for (c in 0..2) {
                    if (board[r][c] == Player.EMPTY) {
                        board[r][c] = ai
                        best = max(
                            best,
                            minimax(board, depth - 1, false, ai, human, a, b)
                        )
                        board[r][c] = Player.EMPTY
                        a = max(a, best)
                        if (b <= a) return best
                    }
                }
            }
            return best
        } else {
            var best = Int.MAX_VALUE
            for (r in 0..2) {
                for (c in 0..2) {
                    if (board[r][c] == Player.EMPTY) {
                        board[r][c] = human
                        best = min(
                            best,
                            minimax(board, depth - 1, true, ai, human, a, b)
                        )
                        board[r][c] = Player.EMPTY
                        b = min(b, best)
                        if (b <= a) return best
                    }
                }
            }
            return best
        }
    }
}

class HeuristicLineAi(
    private val winLen: Int,
    private val difficulty: Difficulty
) : AiStrategy {

    override fun nextMove(board: Array<Array<Player>>, ai: Player, human: Player): Move {
        val candidates = mutableListOf<Move>()
        for (r in board.indices) {
            for (c in board[0].indices) {
                if (board[r][c] == Player.EMPTY) {
                    candidates.add(Move(r, c))
                }
            }
        }

        if (candidates.isEmpty()) return Move(0, 0)

        if (difficulty == Difficulty.EASY && Random.nextDouble() < difficulty.randomRate) {
            return candidates.random()
        }

        var bestScore = Double.NEGATIVE_INFINITY
        var bestMove = candidates.first()

        for (m in candidates) {
            board[m.row][m.col] = ai
            val aiScore = evaluateBoard(board, ai, winLen).toDouble() * difficulty.attackWeight
            board[m.row][m.col] = Player.EMPTY

            board[m.row][m.col] = human
            val humanScore = evaluateBoard(board, human, winLen).toDouble()
            board[m.row][m.col] = Player.EMPTY

            val total = aiScore + humanScore * difficulty.attackWeight
            if (total > bestScore) {
                bestScore = total
                bestMove = m
            }
        }
        return bestMove
    }

    private fun evaluateBoard(
        board: Array<Array<Player>>,
        p: Player,
        winLen: Int
    ): Int {
        var score = 0
        val rows = board.size
        val cols = board[0].size
        val dirs = arrayOf(0 to 1, 1 to 0, 1 to 1, 1 to -1)

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (board[r][c] != p) continue

                for ((dr, dc) in dirs) {
                    var count = 1
                    var openEnds = 0

                    var nr = r + dr
                    var nc = c + dc
                    while (nr in 0 until rows && nc in 0 until cols && board[nr][nc] == p) {
                        count++
                        nr += dr
                        nc += dc
                    }
                    if (nr in 0 until rows && nc in 0 until cols && board[nr][nc] == Player.EMPTY) {
                        openEnds++
                    }

                    nr = r - dr
                    nc = c - dc
                    while (nr in 0 until rows && nc in 0 until cols && board[nr][nc] == p) {
                        count++
                        nr -= dr
                        nc -= dc
                    }
                    if (nr in 0 until rows && nc in 0 until cols && board[nr][nc] == Player.EMPTY) {
                        openEnds++
                    }

                    if (count >= winLen) {
                        score += 100000
                    } else if (count == winLen - 1 && openEnds == 2) {
                        score += 10000
                    } else if (count == winLen - 1 && openEnds == 1) {
                        score += 1000
                    } else if (count == winLen - 2 && openEnds == 2) {
                        score += 500
                    } else if (count == winLen - 2 && openEnds == 1) {
                        score += 100
                    }
                }
            }
        }
        return score
    }
}
