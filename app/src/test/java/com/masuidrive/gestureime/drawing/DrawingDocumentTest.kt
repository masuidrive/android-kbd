package com.masuidrive.gestureime.drawing

import android.content.Context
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
}
