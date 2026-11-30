package com.masuidrive.gestureime.drawing

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.TextView
import com.masuidrive.gestureime.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DrawingPanelGestureTest {
    @Test fun longPressEraserUsesTheStableSavedRedColorIndex() {
        val activity = panelActivity()
        val panel = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as DrawingPanelView

        longPress(button(panel, "消しゴム。長押しで消す色を選ぶ"))
        button(panel, "赤を選ぶ").performClick()
        draw(canvas(panel), 130f, 180f, 240f, 220f)

        val stroke = DrawingRepository(activity).pages.first().strokes.single()
        assertTrue(stroke.eraser)
        assertEquals(1, stroke.color)
    }

    @Test fun undoTapAndLongPressRedoKeepThePanelHeight() {
        val activity = panelActivity()
        val panel = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as DrawingPanelView
        val canvas = canvas(panel)
        val height = panel.height

        draw(canvas, 130f, 180f, 240f, 220f)
        assertEquals(1, DrawingRepository(activity).pages.first().strokes.size)
        val undo = button(panel, "元に戻す。長押しでやり直す")
        tap(undo)
        assertEquals(0, DrawingRepository(activity).pages.first().strokes.size)
        longPress(undo)
        assertEquals(1, DrawingRepository(activity).pages.first().strokes.size)
        assertEquals(height, panel.height)
    }

    @Test fun attachedCanvasDrawsWithOnePointerButOnlyPansWithTwoPointers() {
        val activity = panelActivity()
        val panel = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as DrawingPanelView
        val canvas = canvas(panel)
        val miniX = canvas.width - 12
        val miniY = canvas.height - 12
        val background = activity.getColor(R.color.keyboard_background)

        val minimapPixel = pixel(canvas, miniX, miniY)
        assertNotEquals(background, minimapPixel)
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_DOWN, 130f, 180f, 0))
        assertEquals(background, pixel(canvas, miniX, miniY))
        canvas.dispatchTouchEvent(multi(MotionEvent.ACTION_POINTER_DOWN or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT), 130f, 240f, 10))
        canvas.dispatchTouchEvent(multi(MotionEvent.ACTION_MOVE, 90f, 300f, 20))
        canvas.dispatchTouchEvent(multi(MotionEvent.ACTION_POINTER_UP or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT), 90f, 300f, 30))
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_UP, 90f, 180f, 40))

        assertEquals(0, DrawingRepository(activity).pages.first().strokes.size)
        assertEquals(minimapPixel, pixel(canvas, miniX, miniY))
    }

    @Test fun aTouchStartingInTheSquarePageMarginDoesNotDrawAtItsEdge() {
        val activity = panelActivity()
        val panel = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as DrawingPanelView
        val canvas = canvas(panel)
        assertFalse(canvas.dispatchTouchEvent(single(MotionEvent.ACTION_DOWN, 130f, 8f, 0)))
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_UP, 130f, 8f, 20))
        assertEquals(0, DrawingRepository(activity).pages.first().strokes.size)

        draw(canvas, 130f, 180f, 240f, 220f)
        assertEquals(1, DrawingRepository(activity).pages.first().strokes.size)
    }

    @Test fun newPageLongPressOpensTheFixedHeightCanvasListAndSelectsAPage() {
        val activity = panelActivity()
        val panel = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as DrawingPanelView
        val original = panel.currentPageId()
        val height = panel.height

        longPress(button(panel, "新しいキャンバス。長押しでキャンバス一覧"))
        assertEquals(height, panel.height)
        panel.measure(exact(400), exact(500))
        panel.layout(0, 0, 400, 500)
        val thumbnail = button(panel, "保存した絵 1")
        assertTrue(thumbnail.width > 0)
        assertEquals(thumbnail.width, thumbnail.height)
        find(panel, "保存した絵 1")!!.performClick()

        assertEquals(original, panel.currentPageId())
        assertFalse((panel.getChildAt(2) as ViewGroup).isShown)
    }

    @Test fun attachedToolLongPressesDoNotAlsoRunTheirTapActions() {
        val activity = panelActivity()
        val panel = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as DrawingPanelView
        val original = panel.currentPageId()

        tap(button(panel, "新しいキャンバス。長押しでキャンバス一覧"))
        assertEquals(2, panel.pageCount())
        assertNotEquals(original, panel.currentPageId())
        val afterTap = panel.currentPageId()
        longPress(button(panel, "新しいキャンバス。長押しでキャンバス一覧"))
        assertEquals(2, panel.pageCount())
        assertEquals(afterTap, panel.currentPageId())
        assertTrue(button(panel, "保存した絵 1").isShown)
        tap(button(panel, "編集中のキャンバスに戻る"))

        longPress(button(panel, "ペン。長押しで色と太さを選ぶ"))
        assertTrue(button(panel, "ペンの太さ 1").isShown)
        longPress(button(panel, "消しゴム。長押しで消す色を選ぶ"))
        assertTrue(button(panel, "すべての色を消す").isShown)
        assertTrue(find(panel, "ペンの太さ 1") == null)
        assertFalse((panel.getChildAt(2) as ViewGroup).isShown)

        draw(canvas(panel), 130f, 180f, 240f, 220f)
        val undo = button(panel, "元に戻す。長押しでやり直す")
        tap(undo)
        assertEquals(0, DrawingRepository(activity).pages.first().strokes.size)
        longPress(undo)
        assertEquals(1, DrawingRepository(activity).pages.first().strokes.size)
    }

    @Test fun closeAndReshowResetTransientUiAndCanvasListBlocksToolbar() {
        val activity = panelActivity()
        val panel = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as DrawingPanelView
        var closeCount = 0
        var pasteCount = 0
        panel.onBack = { closeCount++ }
        panel.onPaste = { pasteCount++ }

        longPress(button(panel, "ペン。長押しで色と太さを選ぶ"))
        val red = button(panel, "赤を選ぶ")
        tap(red)
        assertFalse(red.isShown)

        longPress(button(panel, "新しいキャンバス。長押しでキャンバス一覧"))
        val pageCount = panel.pageCount()
        val toolbar = panel.getChildAt(0)
        tap(button(toolbar, "画像を送信"))
        assertEquals(pageCount, panel.pageCount())
        assertEquals(0, pasteCount)

        val list = panel.getChildAt(2) as ViewGroup
        tap(button(list, "文字入力に戻る"))
        assertEquals(1, closeCount)
        assertFalse(list.isShown)

        longPress(button(panel, "ペン。長押しで色と太さを選ぶ"))
        val width = button(panel, "ペンの太さ 1")
        assertTrue(width.isShown)
        panel.visibility = View.GONE
        panel.visibility = View.VISIBLE
        assertFalse(width.isShown)
    }

    @Test fun longPressThumbnailConfirmsDeletionAndKeepsOneBlankPage() {
        val activity = panelActivity()
        val panel = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as DrawingPanelView
        tap(button(panel, "新しいキャンバス。長押しでキャンバス一覧"))
        assertEquals(2, panel.pageCount())
        longPress(button(panel, "新しいキャンバス。長押しでキャンバス一覧"))
        longPress(button(panel, "保存した絵 1"))
        assertTrue(button(panel, "キャンバスを削除").isShown)
        tap(button(panel, "削除をキャンセル"))
        assertEquals(2, panel.pageCount())
        longPress(button(panel, "保存した絵 1"))
        tap(button(panel, "キャンバスを削除"))
        assertEquals(1, panel.pageCount())
        val remainingId = panel.currentPageId()
        longPress(button(panel, "保存した絵 1"))
        tap(button(panel, "キャンバスを削除"))
        assertEquals(1, panel.pageCount())
        assertNotEquals(remainingId, panel.currentPageId())
        assertEquals(1f, DrawingRepository(activity).pages.single().heightRatio)
    }

    @Test @Config(qualifiers = "night") fun darkEraserPaletteShowsBlackSelectedAllAtEraserHeight() {
        val activity = panelActivity()
        val panel = activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as DrawingPanelView
        tap(button(panel, "消しゴム。長押しで消す色を選ぶ"))
        val eraser = button(panel, "消しゴム。長押しで消す色を選ぶ")
        longPress(eraser)
        val all = button(panel, "すべての色を消す") as TextView
        assertEquals(Color.BLACK, all.currentTextColor)
        val workspace = panel.getChildAt(1) as ViewGroup
        val options = workspace.getChildAt(2)
        assertTrue(kotlin.math.abs(workspace.top + options.top - (eraser.top + (panel.getChildAt(0) as ViewGroup).top)) <= 2)
    }

    private fun panelActivity(): Activity {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        activity.filesDir.resolve("drawings-v1.json").delete()
        activity.setContentView(DrawingPanelView(activity))
        val content = activity.findViewById<ViewGroup>(android.R.id.content)
        content.measure(exact(400), exact(500))
        content.layout(0, 0, 400, 500)
        shadowOf(Looper.getMainLooper()).idle()
        return activity
    }

    private fun canvas(panel: DrawingPanelView): View = (panel.getChildAt(1) as ViewGroup).getChildAt(0)

    private fun button(root: View, description: String): View = requireNotNull(find(root, description))

    private fun find(root: View, description: String): View? {
        if (root.contentDescription == description) return root
        if (root is ViewGroup) {
            for (index in 0 until root.childCount) find(root.getChildAt(index), description)?.let { return it }
        }
        return null
    }

    private fun draw(canvas: View, startX: Float, startY: Float, endX: Float, endY: Float) {
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_DOWN, startX, startY, 0))
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_MOVE, endX, endY, 20))
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_UP, endX, endY, 40))
    }

    private fun tap(target: View) {
        assertTrue("target must be laid out", target.width > 0 && target.height > 0)
        val time = SystemClock.uptimeMillis()
        val (root, x, y) = touchTarget(target)
        assertTrue(root.dispatchTouchEvent(single(MotionEvent.ACTION_DOWN, x, y, time)))
        assertTrue(root.dispatchTouchEvent(single(MotionEvent.ACTION_UP, x, y, time + 1)))
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun longPress(target: View) {
        assertTrue("target must be laid out", target.width > 0 && target.height > 0)
        val time = SystemClock.uptimeMillis()
        val (root, x, y) = touchTarget(target)
        assertTrue(root.dispatchTouchEvent(single(MotionEvent.ACTION_DOWN, x, y, time)))
        shadowOf(Looper.getMainLooper()).idleFor((ViewConfiguration.getLongPressTimeout() + 1).toLong(), TimeUnit.MILLISECONDS)
        assertTrue(root.dispatchTouchEvent(single(MotionEvent.ACTION_UP, x, y, time + ViewConfiguration.getLongPressTimeout() + 2)))
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun touchTarget(target: View): Triple<View, Float, Float> {
        var root = target
        var x = target.width / 2f
        var y = target.height / 2f
        while (root.parent is View) {
            x += root.left
            y += root.top
            root = root.parent as View
        }
        return Triple(root, x, y)
    }

    private fun pixel(view: View, x: Int, y: Int): Int {
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        return bitmap.getPixel(x, y).also { bitmap.recycle() }
    }

    private fun exact(size: Int) = View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY)

    private fun single(action: Int, x: Float, y: Float, time: Long) = MotionEvent.obtain(0, time, action, x, y, 0).apply {
        source = InputDevice.SOURCE_TOUCHSCREEN
    }

    private fun multi(action: Int, firstX: Float, secondX: Float, time: Long): MotionEvent {
        val properties = arrayOf(0, 1).map { id -> MotionEvent.PointerProperties().apply { this.id = id } }.toTypedArray()
        val coordinates = arrayOf(firstX, secondX).map { x -> MotionEvent.PointerCoords().apply { this.x = x; y = 180f; pressure = 1f; size = 1f } }.toTypedArray()
        return MotionEvent.obtain(0, time, action, 2, properties, coordinates, 0, 0, 1f, 1f, 0, 0, 0, 0).apply {
            source = InputDevice.SOURCE_TOUCHSCREEN
        }
    }
}
