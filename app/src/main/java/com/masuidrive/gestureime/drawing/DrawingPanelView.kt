package com.masuidrive.gestureime.drawing

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.FrameLayout
import com.masuidrive.gestureime.R

/** Full-size keyboard overlay. The panel never changes the IME window's measured height. */
class DrawingPanelView(context: Context) : LinearLayout(context) {
    private val repository = DrawingRepository(context)
    private var page = repository.pages.firstOrNull() ?: repository.newPage()
    private var selectedColor = 0
    private var eraseColor: Int? = null
    private var erasing = false
    private var choosingEraserColor = false
    private val undo = ArrayDeque<List<DrawingStroke>>()
    private val historyRow = LinearLayout(context).apply { orientation = HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    private val toolRow = LinearLayout(context).apply { orientation = HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
    private val canvasView = DrawingCanvas(context)
    var onBack: (() -> Unit)? = null
    var onPaste: ((Bitmap) -> Unit)? = null

    init {
        orientation = VERTICAL
        setBackgroundColor(context.getColor(R.color.keyboard_background))
        historyRow.addView(button("＋", "新しいページ") { page = repository.newPage(); undo.clear(); refresh() })
        addView(HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            addView(historyRow)
        }, LayoutParams(LayoutParams.MATCH_PARENT, dp(48)))
        addView(canvasView, LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f))
        addView(HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            addView(toolRow)
        }, LayoutParams(LayoutParams.MATCH_PARENT, dp(44)))
        addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(button("‹", "文字入力に戻る") { onBack?.invoke() })
            addView(button("↶", "元に戻す") { undo() })
            addView(button("×", "現在の絵を全消去") { clearPage() })
            addView(View(context), LayoutParams(0, 1, 1f))
            addView(button("貼り付け", "画像を貼り付け") { onPaste?.invoke(renderDrawing(page, includeWhite = true)) })
        }, LayoutParams(LayoutParams.MATCH_PARENT, dp(48)))
        refresh()
    }

    private fun refresh() {
        historyRow.removeAllViews()
        historyRow.addView(button("＋", "新しいページ") { page = repository.newPage(); undo.clear(); refresh() })
        repository.pages.forEachIndexed { index, item ->
            val thumbnail = renderDrawing(item, 80, includeWhite = true)
            historyRow.addView(object : View(context) {
                private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                override fun onDraw(canvas: Canvas) {
                    canvas.drawColor(if (item.id == page.id) 0xff70747a.toInt() else 0xff494b50.toInt())
                    val availableWidth = (width - dp(10)).toFloat()
                    val availableHeight = (height - dp(6)).toFloat()
                    val scale = minOf(availableWidth / thumbnail.width, availableHeight / thumbnail.height)
                    val imageWidth = thumbnail.width * scale
                    val imageHeight = thumbnail.height * scale
                    val left = (width - imageWidth) / 2f
                    val top = (height - imageHeight) / 2f
                    canvas.drawBitmap(thumbnail, null, RectF(left, top, left + imageWidth, top + imageHeight), paint)
                }
                override fun onDetachedFromWindow() { thumbnail.recycle(); super.onDetachedFromWindow() }
            }.apply {
                contentDescription = "保存した絵 ${index + 1}"
                isClickable = true
                setOnClickListener { page = item; undo.clear(); refresh() }
            }, LayoutParams(dp(58), dp(44)).apply { marginStart = dp(5) })
        }
        if (choosingEraserColor) {
            showEraserColors()
            canvasView.invalidateBitmap()
            return
        }
        toolRow.removeAllViews()
        DrawingPalette.colors.forEachIndexed { index, color ->
            toolRow.addView(button("●", "ペン ${index + 1}") {
                selectedColor = index; erasing = false; refreshTools()
            }.apply { setTextColor(color); alpha = if (!erasing && selectedColor == index) 1f else 0.65f })
        }
        val eraser = button("⌫", "消しゴム。長押しで色を選択") {
            erasing = true; eraseColor = null; refreshTools()
        }
        eraser.setOnLongClickListener {
            choosingEraserColor = true
            showEraserColors()
            true
        }
        toolRow.addView(eraser)
        canvasView.invalidateBitmap()
    }

    private fun showEraserColors() {
        toolRow.removeAllViews()
        toolRow.addView(button("全", "すべての色を消す") {
            erasing = true; eraseColor = null; choosingEraserColor = false; refresh()
        })
        listOf("黒", "赤", "オレンジ", "黄", "緑", "青", "紫").forEachIndexed { color, name ->
            toolRow.addView(button("●", "${name}だけ消す") {
                erasing = true; eraseColor = color; choosingEraserColor = false; refresh()
            }.apply { setTextColor(DrawingPalette.colors[color]) })
        }
    }

    private fun refreshTools() {
        toolRow.children().forEachIndexed { index, view ->
            if (index in DrawingPalette.colors.indices) view.alpha = if (!erasing && selectedColor == index) 1f else 0.65f
        }
        canvasView.invalidate()
    }

    private fun LinearLayout.children() = (0 until childCount).map(::getChildAt)
    private fun snapshot() { undo.addLast(page.strokes.toList()); if (undo.size > 30) undo.removeFirst() }
    private fun undo() {
        if (undo.isEmpty()) return
        page.strokes.clear(); page.strokes.addAll(undo.removeLast())
        repository.changed(page); refresh()
    }
    private fun clearPage() {
        if (page.strokes.isEmpty()) return
        snapshot(); page.strokes.clear(); repository.changed(page); refresh()
    }

    private fun button(label: String, description: String, click: () -> Unit) = TextView(context).apply {
        text = label
        textSize = 18f
        gravity = Gravity.CENTER
        setTextColor(context.getColor(R.color.keyboard_text))
        background = GradientDrawable().apply {
            cornerRadius = dp(5).toFloat()
            setColor(context.getColor(R.color.keyboard_key))
        }
        contentDescription = description
        isClickable = true
        setOnClickListener { click() }
        layoutParams = LayoutParams(dp(if (label == "貼り付け") 88 else 43), dp(38)).apply {
            marginStart = dp(3)
            marginEnd = dp(3)
        }
    }

    fun currentPageId(): String = page.id
    fun pageCount(): Int = repository.pages.size

    private inner class DrawingCanvas(context: Context) : View(context) {
        private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val previewPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        }
        private val scaleDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                zoom = (zoom * detector.scaleFactor).coerceIn(1f, 4f)
                invalidate(); return true
            }
        })
        private var zoom = 1f
        private val current = mutableListOf<Pair<Float, Float>>()
        private var drawing = false
        private var bitmap: Bitmap? = null
        private var bitmapPageId = ""
        private var bitmapStrokeCount = -1
        fun invalidateBitmap() { bitmapStrokeCount = -1; invalidate() }

        private fun bounds(): RectF {
            val canvasWidth = minOf((width - dp(12)).toFloat(), height * 2.5f).coerceAtLeast(1f) * zoom
            val canvasHeight = canvasWidth / 2.5f
            return RectF((width - canvasWidth) / 2, (height - canvasHeight) / 2,
                (width + canvasWidth) / 2, (height + canvasHeight) / 2)
        }
        private fun point(event: MotionEvent): Pair<Float, Float> {
            val bounds = bounds()
            return ((event.x - bounds.left) / bounds.width()).coerceIn(0f, 1f) to
                ((event.y - bounds.top) / bounds.height()).coerceIn(0f, 1f)
        }
        override fun onDraw(canvas: Canvas) {
            val rect = bounds()
            canvas.drawColor(0xffeeeeee.toInt())
            canvas.drawRect(rect, Paint().apply { color = Color.WHITE })
            if (bitmapPageId != page.id || bitmapStrokeCount != page.strokes.size) {
                bitmap?.recycle()
                bitmap = renderDrawing(page, 512)
                bitmapPageId = page.id; bitmapStrokeCount = page.strokes.size
            }
            bitmap?.let { canvas.drawBitmap(it, null, rect, bitmapPaint) }
            if (drawing && current.isNotEmpty()) {
                previewPaint.color = if (erasing) 0xff999999.toInt() else DrawingPalette.colors[selectedColor]
                previewPaint.strokeWidth = rect.width() * if (erasing) 0.035f else 0.009f
                val path = Path().apply {
                    moveTo(rect.left + current[0].first * rect.width(), rect.top + current[0].second * rect.height())
                    current.drop(1).forEach { (x, y) -> lineTo(rect.left + x * rect.width(), rect.top + y * rect.height()) }
                }
                canvas.drawPath(path, previewPaint)
            }
        }
        override fun onTouchEvent(event: MotionEvent): Boolean {
            scaleDetector.onTouchEvent(event)
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> { drawing = true; current.clear(); current += point(event); invalidate(); return true }
                MotionEvent.ACTION_POINTER_DOWN -> { drawing = false; current.clear(); invalidate(); return true }
                MotionEvent.ACTION_MOVE -> {
                    if (event.pointerCount == 1 && drawing && !scaleDetector.isInProgress) {
                        current += point(event); invalidate()
                    }
                    return true
                }
                MotionEvent.ACTION_UP -> {
                    if (drawing && current.isNotEmpty()) {
                        current += point(event)
                        snapshot()
                        page.strokes += DrawingStroke(if (erasing) eraseColor ?: -1 else selectedColor,
                            if (erasing) 0.035f else 0.009f, current.toList(), erasing)
                        repository.changed(page)
                        bitmapStrokeCount = -1
                        refresh()
                    }
                    drawing = false; current.clear(); invalidate(); return true
                }
                MotionEvent.ACTION_CANCEL -> { drawing = false; current.clear(); invalidate(); return true }
            }
            return true
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
