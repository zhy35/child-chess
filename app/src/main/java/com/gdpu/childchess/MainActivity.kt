package com.gdpu.childchess

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: GameViewModel
    private lateinit var boardView: BoardView
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        statusText = TextView(this).apply {
            text = "并字棋 - 双人本地"
            textSize = 18f
            setPadding(24, 24, 24, 16)
        }
        boardView = BoardView(this)
        val btnReset = Button(this).apply { text = "重新开始" }
        val btnSwitch = Button(this).apply { text = "切换：并字棋/四子连线/五子棋" }

        root.addView(statusText)
        root.addView(boardView, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(btnReset)
        root.addView(btnSwitch)
        setContentView(root)

        viewModel = ViewModelProvider(this)[GameViewModel::class.java]

        boardView.onCellClick = { r, c -> viewModel.onCellClicked(r, c) }

        viewModel.board.observe(this) { b ->
            boardView.setup(viewModel.gameType, b)
        }
        viewModel.state.observe(this) { s ->
            val modeName = if (viewModel.mode == GameMode.PVP) "双人" else "AI-${viewModel.difficulty.name}"
            val prefix = "${viewModel.gameType.name} - $modeName - "
            statusText.text = prefix + when (s) {
                is GameState.PlayerXTurn -> "轮到 X"
                is GameState.PlayerOTurn -> "轮到 O"
                is GameState.Win -> "胜者：${s.winner}"
                is GameState.Draw -> "平局"
            }
        }

        btnReset.setOnClickListener {
            viewModel.startGame(viewModel.gameType, viewModel.mode, viewModel.difficulty)
        }
        btnSwitch.setOnClickListener {
            val nextType = when (viewModel.gameType) {
                GameType.TIC_TAC_TOE -> GameType.FOUR_IN_ROW
                GameType.FOUR_IN_ROW -> GameType.MINI_GOMOKU
                GameType.MINI_GOMOKU -> GameType.TIC_TAC_TOE
            }
            val nextMode = if (viewModel.mode == GameMode.PVP) GameMode.PVE else GameMode.PVP
            viewModel.startGame(nextType, nextMode, Difficulty.MEDIUM)
        }

        viewModel.startGame(GameType.TIC_TAC_TOE, GameMode.PVP, Difficulty.MEDIUM)
    }
}
