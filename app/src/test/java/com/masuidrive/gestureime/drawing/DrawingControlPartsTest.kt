package com.masuidrive.gestureime.drawing

import android.content.Context
import android.graphics.drawable.GradientDrawable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DrawingControlPartsTest {
    @Test fun toolbarIconsAndLongPressLabelsLoad() {
        val context: Context = RuntimeEnvironment.getApplication()
        DrawingControl.entries.forEach { control ->
            assertNotNull(context.getDrawable(control.icon))
            assertTrue(control.label.isNotBlank())
        }
        assertEquals("キャンバス一覧", DrawingControl.NEW.longPressLabel)
        assertEquals("やり直す", DrawingControl.UNDO.longPressLabel)
        assertEquals("色と太さを選ぶ", DrawingControl.PEN.longPressLabel)
    }

    @Test fun sixVisibleColorsKeepLegacySevenColorStorageIndices() {
        assertEquals(7, DrawingPalette.colors.size)
        assertEquals(listOf(0, 1, 2, 4, 5, 6), DrawingPenOptions.visibleColorIndices)
        assertEquals(6, DrawingPenOptions.visibleColors().size)
        assertEquals(4, DrawingPenOptions.widths.size)
        assertEquals(.009f, DrawingPenOptions.widths[DrawingPenOptions.defaultWidthIndex])
        assertEquals(DrawingPenOptions.widths.sorted(), DrawingPenOptions.widths)
    }

    @Test fun selectedPenAndEraserHaveDistinctBackgroundColors() {
        val context: Context = RuntimeEnvironment.getApplication()
        val pen = DrawingToolButton(context).apply { bind(DrawingControl.PEN, selected = true, onClick = {}) }
        val eraser = DrawingToolButton(context).apply { bind(DrawingControl.ERASER, selected = true, onClick = {}) }
        val penColor = (pen.background as GradientDrawable).color!!.defaultColor
        val eraserColor = (eraser.background as GradientDrawable).color!!.defaultColor
        assertEquals(context.getColor(com.masuidrive.gestureime.R.color.keyboard_selected), penColor)
        assertEquals(context.getColor(com.masuidrive.gestureime.R.color.drawing_eraser_selected), eraserColor)
        assertNotEquals(penColor, eraserColor)
    }
}
