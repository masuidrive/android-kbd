package com.masuidrive.gestureime.drawing

import android.content.Context
import android.content.res.Configuration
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
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.masuidrive.gestureime.R
import kotlin.math.max
import kotlin.math.min

/** Fixed-height IME drawing overlay. Legacy wide pages retain their original aspect ratio. */
class DrawingPanelView(context: Context) : FrameLayout(context) {
    private val repository = DrawingRepository(context)
    private var page = repository.pages.firstOrNull() ?: repository.newPage()
    private var selectedColor = DrawingPenOptions.visibleColorIndices.first()
    private var selectedWidth = DrawingPenOptions.defaultWidthIndex
    private var eraseColor: Int? = null
    private var erasing = false
    private val undo = ArrayDeque<List<DrawingStroke>>()
    private val redo = ArrayDeque<List<DrawingStroke>>()
    private val toolbar = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
    private val workspace = FrameLayout(context)
    private val canvasView = DrawingCanvas(context)
    private val options = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; visibility = GONE }
    private val canvasList = FrameLayout(context).apply { visibility = GONE; isClickable = true; isFocusable = true }
    private val closeButton = DrawingToolButton(context)

    var onBack: (() -> Unit)? = null
    var onPaste: ((Bitmap) -> Unit)? = null

    init {
        setBackgroundColor(context.getColor(R.color.keyboard_background))
        addView(toolbar, LayoutParams(dp(44), LayoutParams.MATCH_PARENT).apply {
            gravity = Gravity.START; leftMargin = dp(4); topMargin = dp(4); bottomMargin = dp(4)
        })
        addView(workspace, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT).apply {
            leftMargin = dp(52); rightMargin = dp(5); topMargin = dp(5); bottomMargin = dp(5)
        })
        workspace.addView(canvasView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        workspace.addView(closeButton, LayoutParams(dp(34), dp(34), Gravity.TOP or Gravity.END).apply {
            topMargin = dp(6); rightMargin = dp(6)
        })
        workspace.addView(options, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.TOP or Gravity.START; topMargin = dp(42); leftMargin = dp(6)
        })
        addView(canvasList, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        closeButton.bind(DrawingControl.CLOSE, onClick = ::closeDrawing)
        rebuildToolbar()
    }

    fun currentPageId(): String = page.id
    fun pageCount(): Int = repository.pages.size

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        resetTransientUi()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (changedView === this && visibility == VISIBLE) resetTransientUi()
    }

    override fun onDetachedFromWindow() {
        resetTransientUi()
        super.onDetachedFromWindow()
    }

    private fun rebuildToolbar() {
        toolbar.removeAllViews()
        addTool(DrawingControl.NEW, onClick = ::newPage, onLongClick = ::openCanvasList)
        addTool(DrawingControl.PEN, selected = !erasing, tipColor = DrawingPalette.colors[selectedColor], onClick = {
            erasing = false; hideOptions(); rebuildToolbar(); canvasView.invalidate()
        }, onLongClick = ::showPenOptions)
        addTool(DrawingControl.ERASER, selected = erasing, tipColor = eraseColor?.let { DrawingPalette.colors[it] }, onClick = {
            erasing = true; eraseColor = null; hideOptions(); rebuildToolbar(); canvasView.invalidate()
        }, onLongClick = ::showEraserOptions)
        addTool(DrawingControl.UNDO, onClick = ::undo, onLongClick = ::redo)
        toolbar.addView(View(context), LinearLayout.LayoutParams(1, 0, 1f))
        addTool(DrawingControl.PASTE, onClick = { onPaste?.invoke(renderDrawing(page, includeWhite = true)) })
    }

    private fun addTool(control: DrawingControl, selected: Boolean = false, tipColor: Int? = null, onClick: () -> Unit, onLongClick: (() -> Unit)? = null) {
        toolbar.addView(DrawingToolButton(context).apply { bind(control, selected, onClick, onLongClick, tipColor) },
            LinearLayout.LayoutParams(dp(38), dp(38)).apply { bottomMargin = dp(4) })
    }

    private fun newPage() {
        page = repository.newPage(); undo.clear(); redo.clear(); resetTransientUi()
        canvasView.resetViewport(); rebuildToolbar(); canvasView.invalidateBitmap()
    }

    private fun edit(strokes: List<DrawingStroke>) {
        undo.addLast(page.strokes.toList()); while (undo.size > 30) undo.removeFirst(); redo.clear()
        page.strokes.clear(); page.strokes.addAll(strokes); repository.changed(page); canvasView.invalidateBitmap()
    }

    private fun undo() {
        val previous = undo.removeLastOrNull() ?: return
        redo.addLast(page.strokes.toList()); page.strokes.clear(); page.strokes.addAll(previous)
        repository.changed(page); canvasView.invalidateBitmap()
    }

    private fun redo() {
        val next = redo.removeLastOrNull() ?: return
        undo.addLast(page.strokes.toList()); page.strokes.clear(); page.strokes.addAll(next)
        repository.changed(page); canvasView.invalidateBitmap()
    }

    private fun showPenOptions() {
        hideCanvasList()
        positionOptions(42)
        options.removeAllViews()
        options.addView(optionRow(DrawingPenOptions.visibleColorIndices.map { index -> colorChoice(index, selectedColor == index) {
            selectedColor = index; erasing = false; hideOptions(); rebuildToolbar(); canvasView.invalidate()
        } }))
        options.addView(optionRow(DrawingPenOptions.widths.indices.map { index -> widthChoice(index, selectedWidth == index) {
            selectedWidth = index; hideOptions(); canvasView.invalidate()
        } }))
        options.visibility = VISIBLE
    }

    private fun showEraserOptions() {
        hideCanvasList()
        positionOptions(83)
        options.removeAllViews()
        options.addView(optionRow(listOf(allEraserChoice()) + DrawingPenOptions.visibleColorIndices.map { index -> colorChoice(index, erasing && eraseColor == index) {
            erasing = true; eraseColor = index; hideOptions(); rebuildToolbar(); canvasView.invalidate()
        } }))
        options.visibility = VISIBLE
    }

    private fun hideOptions() { options.visibility = GONE }
    private fun positionOptions(topDp: Int) {
        val params = options.layoutParams as LayoutParams
        val top = dp(topDp)
        if (params.topMargin != top) { params.topMargin = top; options.layoutParams = params }
    }
    private fun hideCanvasList() { canvasList.visibility = GONE; canvasList.removeAllViews() }
    private fun resetTransientUi() { hideOptions(); hideCanvasList() }
    private fun closeDrawing() { resetTransientUi(); onBack?.invoke() }

    private fun optionRow(choices: List<View>) = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(5), dp(3), dp(5), dp(3))
        background = GradientDrawable().apply { cornerRadius = dp(8).toFloat(); setColor(0xee414147.toInt()) }
        choices.forEach { addView(it, LinearLayout.LayoutParams(dp(34), dp(34)).apply { marginEnd = dp(3) }) }
    }

    private fun colorChoice(index: Int, selected: Boolean, action: () -> Unit) = TextView(context).apply {
        text = "●"; textSize = 22f; gravity = Gravity.CENTER; setTextColor(DrawingPalette.colors[index])
        contentDescription = "${colorName(index)}を選ぶ"; background = selectionBackground(selected); setOnClickListener { action() }
    }

    private fun allEraserChoice() = TextView(context).apply {
        val selected = erasing && eraseColor == null
        text = "全"; textSize = 14f; gravity = Gravity.CENTER
        val isDark = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        setTextColor(if (selected && isDark) Color.BLACK else context.getColor(if (selected) R.color.keyboard_selected_text else R.color.keyboard_text))
        contentDescription = "すべての色を消す"; background = selectionBackground(selected)
        setOnClickListener { erasing = true; eraseColor = null; hideOptions(); rebuildToolbar(); canvasView.invalidate() }
    }

    private fun widthChoice(index: Int, selected: Boolean, action: () -> Unit) = object : View(context) {
        private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = context.getColor(R.color.keyboard_text); strokeCap = Paint.Cap.ROUND }
        init {
            contentDescription = "ペンの太さ ${index + 1}"; background = selectionBackground(selected); setOnClickListener { action() }
        }
        override fun onDraw(canvas: Canvas) {
            line.strokeWidth = dp(2 + index * 3).toFloat()
            canvas.drawLine(width * .22f, height / 2f, width * .78f, height / 2f, line)
        }
    }

    private fun openCanvasList() {
        hideOptions(); hideCanvasList(); canvasList.visibility = VISIBLE
        canvasList.setBackgroundColor(context.getColor(R.color.keyboard_background))
        val header = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(DrawingToolButton(context).apply { bind(DrawingControl.BACK, onClick = ::hideCanvasList) }, LinearLayout.LayoutParams(dp(32), dp(32)))
        header.addView(TextView(context).apply { text = "キャンバス"; textSize = 14f; gravity = Gravity.CENTER_VERTICAL; setTextColor(context.getColor(R.color.keyboard_text)) }, LinearLayout.LayoutParams(0, dp(32), 1f).apply { leftMargin = dp(5) })
        header.addView(DrawingToolButton(context).apply { bind(DrawingControl.CLOSE, onClick = ::closeDrawing) }, LinearLayout.LayoutParams(dp(32), dp(32)))
        canvasList.addView(header, LayoutParams(LayoutParams.MATCH_PARENT, dp(36)).apply { topMargin = dp(4); leftMargin = dp(4); rightMargin = dp(4) })
        val grid = GridLayout(context).apply { columnCount = 3; useDefaultMargins = false }
        val thumbnailSize = ((width - dp(4) - dp(18)) / 3).coerceAtLeast(dp(40))
        repository.pages.forEachIndexed { index, item ->
            grid.addView(DrawingThumbnail(context, item, item.id == page.id).apply {
                contentDescription = "保存した絵 ${index + 1}"
                setOnClickListener { page = item; undo.clear(); redo.clear(); canvasView.resetViewport(); hideCanvasList(); canvasView.invalidateBitmap() }
                setOnLongClickListener { confirmDeletePage(item, index + 1); true }
            }, GridLayout.LayoutParams().apply { width = thumbnailSize; height = thumbnailSize; setMargins(dp(3), dp(3), dp(3), dp(3)) })
        }
        canvasList.addView(ScrollView(context).apply { addView(grid) }, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT).apply { topMargin = dp(40); leftMargin = dp(2); rightMargin = dp(2); bottomMargin = dp(2) })
    }

    private fun confirmDeletePage(item: DrawingPage, number: Int) {
        val overlay = FrameLayout(context).apply {
            setBackgroundColor(0xb9000000.toInt()); isClickable = true; isFocusable = true
            contentDescription = "キャンバス $number を削除するか確認"
        }
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = GradientDrawable().apply { cornerRadius = dp(10).toFloat(); setColor(context.getColor(R.color.keyboard_key)) }
        }
        card.addView(TextView(context).apply {
            text = "このキャンバスを削除しますか？"
            textSize = 15f; setTextColor(context.getColor(R.color.keyboard_text))
        })
        val actions = LinearLayout(context).apply { gravity = Gravity.END }
        actions.addView(TextView(context).apply {
            text = "キャンセル"; contentDescription = "削除をキャンセル"; gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8)); setTextColor(context.getColor(R.color.keyboard_text))
            setOnClickListener { canvasList.removeView(overlay) }
        })
        actions.addView(TextView(context).apply {
            text = "削除"; contentDescription = "キャンバスを削除"; gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8)); setTextColor(0xffe57373.toInt())
            setOnClickListener {
                if (repository.deletePage(item.id) && page.id == item.id) {
                    page = repository.pages.first(); undo.clear(); redo.clear()
                    canvasView.resetViewport(); canvasView.invalidateBitmap()
                }
                openCanvasList()
            }
        })
        card.addView(actions)
        overlay.addView(card, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        canvasList.addView(overlay, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    private fun selectionBackground(selected: Boolean) = GradientDrawable().apply { cornerRadius = dp(5).toFloat(); setColor(if (selected) context.getColor(R.color.keyboard_selected) else 0xff57575d.toInt()) }
    private fun colorName(index: Int) = listOf("黒", "赤", "オレンジ", "黄", "緑", "青", "紫")[index]

    private inner class DrawingCanvas(context: Context) : View(context) {
        private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val previewPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
        private val scaleDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean { zoom = (zoom * detector.scaleFactor).coerceIn(1f, 4f); clampPan(); invalidate(); return true }
        })
        private var zoom = 1f
        private var panX = 0f
        private var panY = 0f
        private var focusX = 0f
        private var focusY = 0f
        private val current = mutableListOf<Pair<Float, Float>>()
        private var drawing = false
        private var touching = false
        private var bitmap: Bitmap? = null
        private var bitmapPageId = ""
        private var bitmapStrokeCount = -1

        fun invalidateBitmap() { bitmapStrokeCount = -1; invalidate() }
        fun resetViewport() { zoom = 1f; panX = 0f; panY = 0f }
        override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
            super.onSizeChanged(width, height, oldWidth, oldHeight)
            clampPan()
        }
        private fun documentBounds(): RectF {
            val docWidth = 512f; val docHeight = docWidth * page.heightRatio
            val scale = (if (page.heightRatio == 1f) min(width / docWidth, height / docHeight) else max(width / docWidth, height / docHeight)) * zoom
            val drawWidth = docWidth * scale; val drawHeight = docHeight * scale
            val left = (width - drawWidth) / 2f + panX; val top = (height - drawHeight) / 2f + panY
            return RectF(left, top, left + drawWidth, top + drawHeight)
        }
        private fun clampPan() {
            if (width <= 0 || height <= 0) return
            val bounds = documentBounds(); panX = panX.coerceIn(-max(0f, (bounds.width() - width) / 2f), max(0f, (bounds.width() - width) / 2f))
            panY = panY.coerceIn(-max(0f, (bounds.height() - height) / 2f), max(0f, (bounds.height() - height) / 2f))
        }
        private fun point(event: MotionEvent): Pair<Float, Float> { val b = documentBounds(); return ((event.x - b.left) / b.width()).coerceIn(0f, 1f) to ((event.y - b.top) / b.height()).coerceIn(0f, 1f) }
        override fun onDraw(canvas: Canvas) {
            canvas.drawColor(if (page.heightRatio == 1f) context.getColor(R.color.keyboard_background) else Color.WHITE)
            val rect = documentBounds()
            canvas.drawRect(rect, Paint().apply { color = Color.WHITE })
            if (bitmapPageId != page.id || bitmapStrokeCount != page.strokes.size) { bitmap?.recycle(); bitmap = renderDrawing(page, 512); bitmapPageId = page.id; bitmapStrokeCount = page.strokes.size }
            bitmap?.let { canvas.drawBitmap(it, null, rect, bitmapPaint) }
            if (drawing && current.isNotEmpty()) drawPreview(canvas, rect)
            if (!touching) drawMinimap(canvas, rect)
        }
        private fun drawPreview(canvas: Canvas, rect: RectF) {
            previewPaint.color = if (erasing) 0xff999999.toInt() else DrawingPalette.colors[selectedColor]
            previewPaint.strokeWidth = rect.width() * if (erasing) .035f else DrawingPenOptions.widths[selectedWidth]
            val path = Path().apply { moveTo(rect.left + current[0].first * rect.width(), rect.top + current[0].second * rect.height()); current.drop(1).forEach { (x, y) -> lineTo(rect.left + x * rect.width(), rect.top + y * rect.height()) } }
            canvas.drawPath(path, previewPaint)
        }
        private fun drawMinimap(canvas: Canvas, document: RectF) {
            val inset = dp(7).toFloat()
            val miniWidth = min(dp(82).toFloat(), width * .28f)
            val mini = RectF(width - miniWidth - inset, height - miniWidth * page.heightRatio - inset, width - inset, height - inset)
            canvas.drawRoundRect(mini, dp(3).toFloat(), dp(3).toFloat(), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x88eeeeee.toInt() })
            bitmap?.let { canvas.drawBitmap(it, null, mini, bitmapPaint) }
            canvas.drawRoundRect(mini, dp(3).toFloat(), dp(3).toFloat(), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = dp(1).toFloat(); color = 0x99808080.toInt()
            })
            val visible = RectF(((0f - document.left) / document.width()).coerceIn(0f, 1f), ((0f - document.top) / document.height()).coerceIn(0f, 1f), ((width - document.left) / document.width()).coerceIn(0f, 1f), ((height - document.top) / document.height()).coerceIn(0f, 1f))
            canvas.drawRect(RectF(mini.left + mini.width() * visible.left, mini.top + mini.height() * visible.top, mini.left + mini.width() * visible.right, mini.top + mini.height() * visible.bottom), Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = dp(1).toFloat(); color = 0xff4c4c50.toInt() })
        }
        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.actionMasked == MotionEvent.ACTION_DOWN && !documentBounds().contains(event.x, event.y)) return false
            scaleDetector.onTouchEvent(event)
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    touching = true; drawing = true; current.clear(); current += point(event); invalidate(); return true
                }
                MotionEvent.ACTION_POINTER_DOWN -> { touching = true; drawing = false; current.clear(); focusX = averageX(event); focusY = averageY(event); invalidate(); return true }
                MotionEvent.ACTION_MOVE -> {
                    if (event.pointerCount > 1) { val x = averageX(event); val y = averageY(event); panX += x - focusX; panY += y - focusY; focusX = x; focusY = y; clampPan(); invalidate(); return true }
                    if (drawing && !scaleDetector.isInProgress) { current += point(event); invalidate() }; return true
                }
                MotionEvent.ACTION_UP -> { if (drawing && current.isNotEmpty()) { current += point(event); edit(page.strokes + DrawingStroke(if (erasing) eraseColor ?: -1 else selectedColor, if (erasing) .035f else DrawingPenOptions.widths[selectedWidth], current.toList(), erasing)) }; touching = false; drawing = false; current.clear(); invalidate(); return true }
                MotionEvent.ACTION_CANCEL -> { touching = false; drawing = false; current.clear(); invalidate(); return true }
            }
            return true
        }
        private fun averageX(event: MotionEvent) = (0 until event.pointerCount).sumOf { event.getX(it).toDouble() }.toFloat() / event.pointerCount
        private fun averageY(event: MotionEvent) = (0 until event.pointerCount).sumOf { event.getY(it).toDouble() }.toFloat() / event.pointerCount
        override fun onDetachedFromWindow() { bitmap?.recycle(); bitmap = null; super.onDetachedFromWindow() }
    }

    private class DrawingThumbnail(context: Context, source: DrawingPage, selected: Boolean) : View(context) {
        private val bitmap = renderDrawing(source, 160, includeWhite = true)
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        init { background = GradientDrawable().apply { cornerRadius = 6 * resources.displayMetrics.density; setColor(Color.WHITE); if (selected) setStroke(2 * resources.displayMetrics.density.toInt(), 0xff8ab4f8.toInt()) } }
        override fun onDraw(canvas: Canvas) {
            val inset = dp(3).toFloat()
            val availableWidth = width - inset * 2
            val availableHeight = height - inset * 2
            val scale = min(availableWidth / bitmap.width, availableHeight / bitmap.height)
            val drawWidth = bitmap.width * scale
            val drawHeight = bitmap.height * scale
            val left = (width - drawWidth) / 2f
            val top = (height - drawHeight) / 2f
            canvas.drawBitmap(bitmap, null, RectF(left, top, left + drawWidth, top + drawHeight), paint)
        }
        override fun onDetachedFromWindow() { bitmap.recycle(); super.onDetachedFromWindow() }
        private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
