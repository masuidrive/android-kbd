package com.masuidrive.gestureime.drawing

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import androidx.appcompat.widget.AppCompatImageButton
import com.masuidrive.gestureime.R

/** Icons and labels shared by the drawing toolbar and its long-press choices. */
enum class DrawingControl(val icon: Int, val label: String, val longPressLabel: String? = null) {
    NEW(R.drawable.ic_drawing_new, "新しいキャンバス", "キャンバス一覧"),
    PEN(R.drawable.ic_drawing, "ペン", "色と太さを選ぶ"),
    ERASER(R.drawable.ic_drawing_eraser, "消しゴム", "消す色を選ぶ"),
    UNDO(R.drawable.ic_drawing_undo, "元に戻す", "やり直す"),
    REDO(R.drawable.ic_drawing_redo, "やり直す"),
    PASTE(R.drawable.ic_drawing_send, "画像を送信"),
    BACK(R.drawable.ic_arrow_back, "編集中のキャンバスに戻る"),
    CLOSE(R.drawable.ic_drawing_close, "文字入力に戻る"),
}

/** Saved stroke color indices are stable. Yellow stays at index 3 for existing drawings. */
object DrawingPenOptions {
    val visibleColorIndices = listOf(0, 1, 2, 4, 5, 6)
    val widths = listOf(0.0045f, 0.009f, 0.017f, 0.028f)
    const val defaultWidthIndex = 1

    fun visibleColors(): List<Int> = visibleColorIndices.map { DrawingPalette.colors[it] }
}

/** One compact, accessible icon button for the fixed-height drawing panel. */
class DrawingToolButton(context: Context) : AppCompatImageButton(context) {
    private var tipColor: Int? = null
    private var tipControl: DrawingControl? = null
    private val tipPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun bind(control: DrawingControl, selected: Boolean = false, onClick: () -> Unit, onLongClick: (() -> Unit)? = null, selectedTipColor: Int? = null) {
        tipColor = selectedTipColor
        tipControl = control
        setImageResource(control.icon)
        contentDescription = control.label + (control.longPressLabel?.let { "。長押しで$it" } ?: "")
        tooltipText = contentDescription
        isSelected = selected
        val keyColor = context.getColor(when {
            selected && control == DrawingControl.ERASER -> R.color.drawing_eraser_selected
            selected -> R.color.keyboard_selected
            else -> R.color.keyboard_key
        })
        val inkColor = context.getColor(when {
            selected && control == DrawingControl.ERASER -> R.color.drawing_eraser_selected_text
            selected -> R.color.keyboard_selected_text
            else -> R.color.keyboard_text
        })
        background = GradientDrawable().apply {
            cornerRadius = 8 * resources.displayMetrics.density
            setColor(keyColor)
        }
        imageTintList = ColorStateList.valueOf(inkColor)
        scaleType = ScaleType.CENTER_INSIDE
        setPadding(dp(9), dp(9), dp(9), dp(9))
        setOnClickListener { onClick() }
        setOnLongClickListener(onLongClick?.let { action ->
            OnLongClickListener { action(); true }
        })
        isClickable = true
        isFocusable = true
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val color = tipColor
        if (color == null) { super.onDraw(canvas); return }
        val point = when (tipControl) {
            DrawingControl.PEN -> 4.5f to 19f
            DrawingControl.ERASER -> 5.5f to 15.5f
            else -> { super.onDraw(canvas); return }
        }
        val iconSize = minOf(width - paddingLeft - paddingRight, height - paddingTop - paddingBottom).toFloat()
        val left = (width - iconSize) / 2f
        val top = (height - iconSize) / 2f
        val x = left + point.first / 24f * iconSize
        val y = top + point.second / 24f * iconSize
        tipPaint.style = Paint.Style.FILL
        tipPaint.color = color
        canvas.drawCircle(x, y, dp(5f), tipPaint)
        tipPaint.style = Paint.Style.STROKE
        tipPaint.strokeWidth = dp(0.7f)
        tipPaint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(5f), tipPaint)
        super.onDraw(canvas)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun dp(value: Float) = value * resources.displayMetrics.density
}
