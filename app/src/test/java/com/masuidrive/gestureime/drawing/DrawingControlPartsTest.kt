package com.masuidrive.gestureime.drawing

import android.content.Context
import org.junit.Assert.assertEquals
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
}
