package com.masuidrive.gestureime.drawing

import android.content.Context
import android.graphics.Color
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DrawingDocumentTest {
    @Test fun newPagesAreSquareAndLegacyPagesKeepTheirWideShape() {
        val context: Context = RuntimeEnvironment.getApplication()
        val file = context.filesDir.resolve("drawings-v1.json")
        file.writeText("""[{"id":"legacy","strokes":[]}]""")
        val repository = DrawingRepository(context)
        val legacy = repository.pages.single()
        assertEquals(0.4f, legacy.heightRatio)
        val square = repository.newPage()
        assertEquals(1f, square.heightRatio)
        val loaded = DrawingRepository(context).pages
        assertEquals(1f, loaded.first().heightRatio)
        assertEquals(0.4f, loaded.last().heightRatio)
        val newBitmap = renderDrawing(loaded.first(), 128)
        val oldBitmap = renderDrawing(loaded.last(), 128)
        assertEquals(128, newBitmap.height)
        assertEquals(51, oldBitmap.height)
        newBitmap.recycle()
        oldBitmap.recycle()
    }

    @Test fun eleventhPageEvictsOldestAndSelectionDoesNotReorderUntilEdit() {
        val context: Context = RuntimeEnvironment.getApplication()
        context.filesDir.resolve("drawings-v1.json").delete()
        val repository = DrawingRepository(context)
        val oldest = repository.newPage().id
        repeat(10) { repository.newPage() }
        assertEquals(10, repository.pages.size)
        assertFalse(repository.pages.any { it.id == oldest })
        val selected = repository.pages.last()
        val newest = repository.pages.first().id
        assertEquals(newest, repository.pages.first().id)
        selected.strokes += DrawingStroke(1, .01f, listOf(.1f to .1f, .9f to .9f))
        repository.changed(selected)
        assertEquals(selected.id, repository.pages.first().id)
        assertEquals(selected.id, DrawingRepository(context).pages.first().id)
        assertEquals(1, DrawingRepository(context).pages.first().strokes.size)
    }

    @Test fun colorEraserRemovesOnlyItsColorAndAllEraserRemovesBoth() {
        val red = DrawingStroke(1, .08f, listOf(.1f to .25f, .9f to .25f))
        val blue = DrawingStroke(5, .08f, listOf(.1f to .75f, .9f to .75f))
        val redEraser = DrawingStroke(1, .12f, listOf(.5f to .1f, .5f to .9f), eraser = true)
        val page = DrawingPage("pixel-test", mutableListOf(red, blue, redEraser))
        val bitmap = renderDrawing(page, 200)
        assertEquals(0, bitmap.getPixel(100, 20) ushr 24)
        assertTrue("blue=${bitmap.getPixel(100, 60).toUInt().toString(16)} red=${bitmap.getPixel(60, 20).toUInt().toString(16)}", bitmap.getPixel(100, 60) ushr 24 > 0)
        bitmap.recycle()
        page.strokes += DrawingStroke(-1, .12f, listOf(.5f to .1f, .5f to .9f), eraser = true)
        val after = renderDrawing(page, 200)
        assertEquals(0, after.getPixel(100, 60) ushr 24)
        after.recycle()
    }

    @Test fun legacyYellowRemainsRenderedWhileThePickerStaysAtSixColors() {
        val legacyYellow = DrawingStroke(3, .12f, listOf(.1f to .5f, .9f to .5f))
        val bitmap = renderDrawing(DrawingPage("legacy-yellow", mutableListOf(legacyYellow)), 200)

        val pixel = bitmap.getPixel(100, 40)
        assertTrue("yellow=${pixel.toUInt().toString(16)}", pixel ushr 24 > 0)
        assertTrue("yellow=${pixel.toUInt().toString(16)}", Color.red(pixel) > 240 && Color.green(pixel) > 180 && Color.blue(pixel) < 20)
        assertFalse(DrawingPenOptions.visibleColorIndices.contains(3))
        assertEquals(6, DrawingPenOptions.visibleColors().size)
        bitmap.recycle()
    }
}
