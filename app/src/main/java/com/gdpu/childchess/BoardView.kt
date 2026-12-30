package com.gdpu.childchess

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.min

class BoardView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    var rows = 3
    var cols = 3
    var board: Array<Array<Player>> = Array(rows) { Array(cols) { Player.EMPTY } }
        set(value) {
            field = value
            invalidate()
        }

    var onCellClick: ((Int, Int) -> Unit)? = null

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#37474F")
        strokeWidth = 6f
        style = Paint.Style.STROKE
    }
    private val xPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D32F2F")
        strokeWidth = 14f
        strokeCap = Paint.Cap.ROUND
        style = Paint.Style.STROKE
    }
    private val oPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1976D2")
        strokeWidth = 14f
        style = Paint.Style.STROKE
    }

    private var cellSize = 0f
    private var offsetX = 0f
    private var offsetY = 0f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val size = min(w, h).toFloat()
        cellSize = size / maxOf(rows, cols)
        offsetX = (w - cellSize * cols) / 2f
        offsetY = (h - cellSize * rows) / 2f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (cellSize <= 0f) return

        for (r in 0..rows) {
            val y = offsetY + r * cellSize
            canvas.drawLine(offsetX, y, offsetX + cols * cellSize, y, gridPaint)
        }
        for (c in 0..cols) {
            val x = offsetX + c * cellSize
            canvas.drawLine(x, offsetY, x, offsetY + rows * cellSize, gridPaint)
        }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cx = offsetX + c * cellSize + cellSize / 2f
                val cy = offsetY + r * cellSize + cellSize / 2f
                val radius = cellSize * 0.32f
                when (board[r][c]) {
                    Player.X -> {
                        canvas.drawLine(cx - radius, cy - radius, cx + radius, cy + radius, xPaint)
                        canvas.drawLine(cx + radius, cy - radius, cx - radius, cy + radius, xPaint)
                    }
                    Player.O -> canvas.drawCircle(cx, cy, radius, oPaint)
                    Player.EMPTY -> {}
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val x = event.x - offsetX
            val y = event.y - offsetY
            if (x >= 0 && y >= 0 && cellSize > 0f) {
                val col = (x / cellSize).toInt()
                val row = (y / cellSize).toInt()
                if (row in 0 until rows && col in 0 until cols) {
                    onCellClick?.invoke(row, col)
                    return true
                }
            }
        }
        return true
    }

    fun setup(type: GameType, data: Array<Array<Player>>) {
        rows = type.rows
        cols = type.cols
        board = data
        requestLayout()
        invalidate()
    }
}
