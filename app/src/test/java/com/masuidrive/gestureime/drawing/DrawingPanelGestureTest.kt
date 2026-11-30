package com.masuidrive.gestureime.drawing

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.HorizontalScrollView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DrawingPanelGestureTest {
    @Test fun longPressEraserKeepsColorChoicesInsideTheKeyboard() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        activity.filesDir.resolve("drawings-v1.json").delete()
        val panel = DrawingPanelView(activity)
        activity.setContentView(panel)
        panel.measure(exact(400), exact(500))
        panel.layout(0, 0, 400, 500)
        val row = (panel.getChildAt(2) as HorizontalScrollView).getChildAt(0) as LinearLayout
        assertTrue(row.getChildAt(7).performLongClick())
        assertEquals(8, row.childCount) // All colors plus the seven color choices.
        row.getChildAt(2).performClick() // Red.
        assertEquals("消しゴム。長押しで色を選択", row.getChildAt(7).contentDescription)

        val canvas = panel.getChildAt(1)
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_DOWN, 150f, 180f, 0))
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_UP, 250f, 200f, 30))
        val stroke = DrawingRepository(activity).pages.first().strokes.single()
        assertTrue(stroke.eraser)
        assertEquals(1, stroke.color)
    }

    @Test fun footerCanUndoAndClearTheCurrentPage() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        activity.filesDir.resolve("drawings-v1.json").delete()
        val panel = DrawingPanelView(activity)
        activity.setContentView(panel)
        panel.measure(exact(400), exact(500))
        panel.layout(0, 0, 400, 500)
        val canvas = panel.getChildAt(1)
        val footer = panel.getChildAt(3) as LinearLayout

        fun draw() {
            canvas.dispatchTouchEvent(single(MotionEvent.ACTION_DOWN, 150f, 180f, 0))
            canvas.dispatchTouchEvent(single(MotionEvent.ACTION_UP, 250f, 200f, 30))
        }
        fun count() = DrawingRepository(activity).pages.first().strokes.size

        draw()
        assertEquals(1, count())
        footer.getChildAt(1).performClick() // Undo the stroke.
        assertEquals(0, count())
        draw()
        footer.getChildAt(2).performClick() // Clear the page.
        assertEquals(0, count())
        footer.getChildAt(1).performClick() // Undo the clear operation.
        assertEquals(1, count())
    }

    @Test fun attachedCanvasDrawsWithOnePointerAndPinchesWithTwo() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        activity.filesDir.resolve("drawings-v1.json").delete()
        val panel = DrawingPanelView(activity)
        activity.setContentView(panel)
        panel.measure(exact(400), exact(500))
        panel.layout(0, 0, 400, 500)
        val canvas = panel.getChildAt(1)
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_DOWN, 150f, 180f, 0))
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_MOVE, 250f, 200f, 20))
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_UP, 250f, 200f, 40))
        assertEquals(1, DrawingRepository(activity).pages.first().strokes.size)

        val before = pixel(canvas, 200, 96)
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_DOWN, 100f, 180f, 100))
        canvas.dispatchTouchEvent(multi(MotionEvent.ACTION_POINTER_DOWN or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT), 100f, 300f, 110))
        canvas.dispatchTouchEvent(multi(MotionEvent.ACTION_MOVE, 40f, 360f, 130))
        canvas.dispatchTouchEvent(multi(MotionEvent.ACTION_MOVE, 0f, 400f, 150))
        canvas.dispatchTouchEvent(multi(MotionEvent.ACTION_POINTER_UP or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT), 0f, 400f, 170))
        canvas.dispatchTouchEvent(single(MotionEvent.ACTION_UP, 0f, 180f, 180))
        val after = pixel(canvas, 200, 96)
        assertEquals(0xffeeeeee.toInt(), before)
        assertEquals(0xffffffff.toInt(), after)
        assertTrue(DrawingRepository(activity).pages.first().strokes.size == 1)
    }

    private fun pixel(view: View, x: Int, y: Int): Int {
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        return bitmap.getPixel(x, y).also { bitmap.recycle() }
    }
    private fun exact(size: Int) = View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY)
    private fun single(action: Int, x: Float, y: Float, time: Long) = MotionEvent.obtain(0, time, action, x, y, 0).apply {
        source = android.view.InputDevice.SOURCE_TOUCHSCREEN
    }
    private fun multi(action: Int, firstX: Float, secondX: Float, time: Long): MotionEvent {
        val properties = arrayOf(0, 1).map { id -> MotionEvent.PointerProperties().apply { this.id = id } }.toTypedArray()
        val coordinates = arrayOf(firstX, secondX).map { x -> MotionEvent.PointerCoords().apply { this.x = x; y = 180f; pressure = 1f; size = 1f } }.toTypedArray()
        return MotionEvent.obtain(0, time, action, 2, properties, coordinates, 0, 0, 1f, 1f, 0, 0, 0, 0).apply {
            source = android.view.InputDevice.SOURCE_TOUCHSCREEN
        }
    }
}
