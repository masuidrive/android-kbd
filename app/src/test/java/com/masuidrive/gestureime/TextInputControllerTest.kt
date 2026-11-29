package com.masuidrive.gestureime

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.KeyEvent
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedText
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputContentInfo
import com.masuidrive.gestureime.keyboard.Direction
import com.masuidrive.gestureime.keyboard.Modifier
import com.masuidrive.gestureime.keyboard.CursorBoundary
import com.masuidrive.gestureime.keyboard.KanaTransform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TextInputControllerTest {
    private val context = RuntimeEnvironment.getApplication()
    private val clipboard = context.getSystemService(ClipboardManager::class.java)
    private lateinit var input: RecordingInputConnection
    private lateinit var controller: TextInputController

    @Before
    fun setUp() {
        input = RecordingInputConnection(View(context))
        controller = TextInputController(
            connection = { input },
            context = context,
            clipboard = clipboard,
        )
    }

    @Test
    fun passwordAndNoLearningFieldsArePrivate() {
        controller.beginInput(EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        })
        assertTrue(controller.isPrivateField)

        controller.beginInput(EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
        })
        assertTrue(controller.isPrivateField)

        controller.beginInput(EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT })
        assertFalse(controller.isPrivateField)
    }

    @Test
    fun pasteCommitsImageClipboardToAnEditorThatAdvertisesAMatchingMimeType() {
        controller.beginInput(EditorInfo().apply { contentMimeTypes = arrayOf("image/*") })
        clipboard.setPrimaryClip(imageClip())

        controller.paste()

        assertEquals(Uri.parse("content://clipboard/image.png"), input.committedContent?.contentUri)
        assertEquals(InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION, input.contentFlags)
        assertEquals(null, input.contextAction)
        assertTrue(input.operations.isEmpty())
    }

    @Test fun drawingImageUsesGrantedContentUriOnlyForImageCapableEditor() {
        val image = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        controller.beginInput(EditorInfo().apply { contentMimeTypes = arrayOf("image/*") })
        assertTrue(controller.commitDrawingImage(image))
        assertEquals("content", input.committedContent?.contentUri?.scheme)
        assertEquals("image/png", input.committedContent?.description?.getMimeType(0))
        assertEquals(InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION, input.contentFlags)
        input.committedContent = null
        controller.beginInput(EditorInfo().apply { contentMimeTypes = arrayOf("text/plain") })
        assertFalse(controller.commitDrawingImage(image))
        assertEquals(null, input.committedContent)
        controller.beginInput(EditorInfo().apply {
            contentMimeTypes = arrayOf("image/png")
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        })
        assertFalse(controller.commitDrawingImage(image))
        image.recycle()
    }

    @Test
    fun pasteDelegatesTextClipboardToTheEditorBeforeUsingFallback() {
        clipboard.setPrimaryClip(ClipData.newPlainText("text", "pasted text"))

        controller.paste()

        assertEquals(android.R.id.paste, input.contextAction)
        assertTrue(input.operations.isEmpty())
    }

    @Test
    fun pasteFallsBackToTextWhenTheEditorRejectsTheStandardPasteAction() {
        input.contextActionSucceeds = false
        clipboard.setPrimaryClip(ClipData.newPlainText("text", "pasted text"))

        controller.paste()

        assertEquals(android.R.id.paste, input.contextAction)
        assertEquals(listOf("commit:pasted text"), input.operations)
    }

    @Test
    fun pasteCommitsActualTextFromATextFirstMixedMimeClipboardItem() {
        clipboard.setPrimaryClip(textFirstMixedMimeClip())

        controller.paste()

        assertEquals(null, input.contextAction)
        assertEquals(listOf("commit:caption"), input.operations)
    }

    @Test
    fun pasteDoesNotDelegateImageClipboardToAnEditorWithANonmatchingMimeType() {
        controller.beginInput(EditorInfo().apply { contentMimeTypes = arrayOf("image/jpeg") })
        clipboard.setPrimaryClip(imageClip())

        controller.paste()

        assertEquals(null, input.committedContent)
        assertEquals(null, input.contextAction)
        assertTrue(input.operations.isEmpty())
    }

    @Test
    fun pasteCommitsActualTextWhenAMixedMimeItemAlsoHasAnUnsupportedImageUri() {
        clipboard.setPrimaryClip(textAndImageClip())

        controller.paste()

        assertEquals(null, input.contextAction)
        assertEquals(listOf("commit:caption"), input.operations)
    }

    @Test
    fun pastePrioritizesCompatibleImageOverTextInAMixedMimeItem() {
        controller.beginInput(EditorInfo().apply { contentMimeTypes = arrayOf("image/*") })
        clipboard.setPrimaryClip(textAndImageClip())

        controller.paste()

        assertEquals(Uri.parse("content://clipboard/image.png"), input.committedContent?.contentUri)
        assertEquals(null, input.contextAction)
        assertTrue(input.operations.isEmpty())
    }

    @Test
    fun pasteDoesNotFallBackOrReplaceSelectionWhenAnEditorRejectsImageContent() {
        input.commitContentSucceeds = false
        input.selectedContent = "selected"
        controller.beginInput(EditorInfo().apply { contentMimeTypes = arrayOf("image/png") })
        clipboard.setPrimaryClip(imageClip())

        controller.paste()

        assertEquals(Uri.parse("content://clipboard/image.png"), input.committedContent?.contentUri)
        assertEquals("selected", input.selectedContent)
        assertEquals(null, input.contextAction)
        assertTrue(input.operations.isEmpty())
    }

    @Test
    fun pasteDoesNotPassClipboardToPasswordOrNoLearningFields() {
        clipboard.setPrimaryClip(ClipData.newPlainText("text", "secret"))
        for (editorInfo in listOf(
            EditorInfo().apply {
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            },
            EditorInfo().apply {
                inputType = InputType.TYPE_CLASS_TEXT
                imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
            },
        )) {
            input.contextAction = null
            input.operations.clear()
            controller.beginInput(editorInfo)

            controller.paste()

            assertEquals(null, input.contextAction)
            assertTrue(input.operations.isEmpty())
        }
    }

    @Test
    fun predictionContextIsBoundedByCodePointAndKeepsTheCursorSides() {
        controller.beginInput(EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT })
        input.beforeCursor = "前".repeat(130)
        input.afterCursor = "後".repeat(130)

        val context = requireNotNull(controller.predictionContext())

        assertEquals("前".repeat(128), context.precedingText)
        assertEquals("後".repeat(128), context.followingText)
        assertEquals(1, input.beforeCursorReads)
        assertEquals(1, input.afterCursorReads)
    }

    @Test
    fun predictionContextDoesNotReadPrivateEditorText() {
        controller.beginInput(EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        })

        assertEquals(null, controller.predictionContext())
        assertEquals(0, input.beforeCursorReads)
        assertEquals(0, input.afterCursorReads)

        controller.beginInput(EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING
        })
        assertEquals(null, controller.predictionContext())
        assertEquals(0, input.beforeCursorReads)
        assertEquals(0, input.afterCursorReads)
    }

    @Test
    fun partialExtractedTextAddsStartOffsetWhenMovingCursor() {
        input.extracted = ExtractedText().apply {
            text = "bcde"
            startOffset = 100
            selectionStart = 2
            selectionEnd = 2
        }

        controller.moveCursor(Direction.RIGHT, 1)

        assertEquals(103 to 103, input.selection)
    }

    @Test
    fun verticalCursorMovementDoesNotEscapePastKnownEditorLines() {
        input.extracted = ExtractedText().apply {
            text = "first\nsecond"
            selectionStart = 1
            selectionEnd = 1
        }

        controller.moveCursor(Direction.DOWN, 4)

        assertEquals(7 to 7, input.selection)
        assertTrue(input.keyEvents.isEmpty())
    }

    @Test
    fun verticalCursorMovementStopsAtDocumentBoundaries() {
        input.extracted = ExtractedText().apply {
            text = "first\nsecond"
            selectionStart = 0
            selectionEnd = 0
        }
        controller.moveCursor(Direction.UP, 2)

        input.extracted = ExtractedText().apply {
            text = "first\nsecond"
            selectionStart = text.length
            selectionEnd = text.length
        }
        controller.moveCursor(Direction.DOWN, 2)

        assertEquals(12 to 12, input.selection)
        assertTrue(input.keyEvents.isEmpty())
    }

    @Test
    fun verticalCursorMovementKeepsPartialExtractedTextOffset() {
        input.extracted = ExtractedText().apply {
            text = "ab\nc"
            startOffset = 40
            selectionStart = 1
            selectionEnd = 1
        }

        controller.moveCursor(Direction.DOWN, 1)

        assertEquals(44 to 44, input.selection)
    }

    @Test
    fun terminalCursorModeSendsArrowAndMoveBoundaryKeyPairs() {
        controller.beginInput(EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT })
        controller.terminalCursorEnabled = true
        controller.moveCursor(Direction.LEFT, 1)
        controller.moveToBoundary(CursorBoundary.END)
        assertEquals(listOf(KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_MOVE_END, KeyEvent.KEYCODE_MOVE_END), input.keyEvents)
    }

    @Test
    fun terminalCursorModeDoesNotSendKeysInPrivateField() {
        controller.beginInput(EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD })
        controller.terminalCursorEnabled = true
        controller.moveCursor(Direction.RIGHT, 1)
        controller.moveToBoundary(CursorBoundary.END)
        assertTrue(input.keyEvents.isEmpty())
    }

    @Test
    fun unavailableExtractedTextFallsBackToTheCorrespondingCursorKeyPairs() {
        controller.beginInput(EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT })
        input.extracted = null

        listOf(
            Direction.LEFT to KeyEvent.KEYCODE_DPAD_LEFT,
            Direction.UP to KeyEvent.KEYCODE_DPAD_UP,
            Direction.RIGHT to KeyEvent.KEYCODE_DPAD_RIGHT,
            Direction.DOWN to KeyEvent.KEYCODE_DPAD_DOWN,
        ).forEach { (direction, keyCode) ->
            controller.moveCursor(direction, 1)
            assertEquals(listOf(keyCode, keyCode), input.keyEvents.takeLast(2))
        }
    }

    @Test
    fun regularEditorMovesEveryCursorDirectionAndBoundaryBySelectionWithoutDpad() {
        controller.beginInput(EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT })
        input.extracted = ExtractedText().apply {
            text = "first\nsecond"
            selectionStart = 2
            selectionEnd = 2
        }

        listOf(Direction.LEFT, Direction.UP, Direction.RIGHT, Direction.DOWN).forEach {
            controller.moveCursor(it, 1)
            assertTrue(input.selection != null)
        }
        controller.moveToBoundary(CursorBoundary.START)
        controller.moveToBoundary(CursorBoundary.END)

        assertTrue(input.keyEvents.isEmpty())
    }

    @Test
    fun rejectedSelectionFallsBackToCursorAndBoundaryKeyPairs() {
        controller.beginInput(EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT })
        input.selectionSucceeds = false

        controller.moveCursor(Direction.LEFT, 2)
        controller.moveToBoundary(CursorBoundary.START)
        controller.moveToBoundary(CursorBoundary.END)

        assertEquals(
            listOf(
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_MOVE_HOME, KeyEvent.KEYCODE_MOVE_HOME,
                KeyEvent.KEYCODE_MOVE_END, KeyEvent.KEYCODE_MOVE_END,
            ),
            input.keyEvents,
        )
    }

    @Test
    fun privateFieldDoesNotFallBackWhenExtractionOrSelectionIsUnavailable() {
        controller.beginInput(EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        })
        input.extracted = null
        controller.moveCursor(Direction.LEFT, 1)
        controller.moveToBoundary(CursorBoundary.START)

        input.extracted = ExtractedText().apply { text = "text" }
        input.selectionSucceeds = false
        controller.moveCursor(Direction.RIGHT, 1)
        controller.moveToBoundary(CursorBoundary.END)

        assertTrue(input.keyEvents.isEmpty())
    }

    @Test
    fun ctrlAndAltKeysSendEveryPrintableAsciiKeyAsModifiedPhysicalKeyEvents() {
        for (modifier in Modifier.entries) {
            for (label in (32..126).map(Int::toChar).map(Char::toString)) {
                input.sentKeyEvents.clear()
                controller.sendModifiedKey(label, modifier)

                val (keyCode, shifted) = expectedPrintableAsciiKey(label.single())
                val modifierMeta = if (modifier == Modifier.CTRL) KeyEvent.META_CTRL_ON else KeyEvent.META_ALT_ON
                assertEquals("$modifier+$label", listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP), input.sentKeyEvents.map { it.action })
                assertEquals("$modifier+$label", listOf(keyCode, keyCode), input.sentKeyEvents.map { it.keyCode })
                assertTrue("$modifier+$label", input.sentKeyEvents.all { it.metaState and modifierMeta != 0 })
                assertEquals("$modifier+$label shifted state", shifted,
                    input.sentKeyEvents.all { it.metaState and KeyEvent.META_SHIFT_ON != 0 })
                assertEquals("$modifier+$label", null, input.contextAction)
            }
        }
    }

    @Test
    fun ctrlAndAltNonPrintableKeyboardActionsSendPhysicalKeyEvents() {
        val labels = mapOf(
            "TAB" to KeyEvent.KEYCODE_TAB,
            "ENTER" to KeyEvent.KEYCODE_ENTER,
            "BACKSPACE" to KeyEvent.KEYCODE_DEL,
            "ESCAPE" to KeyEvent.KEYCODE_ESCAPE,
            "DPAD_LEFT" to KeyEvent.KEYCODE_DPAD_LEFT,
            "DPAD_UP" to KeyEvent.KEYCODE_DPAD_UP,
            "DPAD_RIGHT" to KeyEvent.KEYCODE_DPAD_RIGHT,
            "DPAD_DOWN" to KeyEvent.KEYCODE_DPAD_DOWN,
        )
        for (modifier in Modifier.entries) {
            val modifierMeta = if (modifier == Modifier.CTRL) KeyEvent.META_CTRL_ON else KeyEvent.META_ALT_ON
            labels.forEach { (label, keyCode) ->
                input.sentKeyEvents.clear()
                controller.sendModifiedKey(label, modifier)

                assertEquals("$modifier+$label", listOf(keyCode, keyCode), input.sentKeyEvents.map { it.keyCode })
                assertEquals("$modifier+$label", listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP), input.sentKeyEvents.map { it.action })
                assertTrue("$modifier+$label", input.sentKeyEvents.all { it.metaState and modifierMeta != 0 })
            }
        }
    }

    @Test
    fun ctrlVIsAlsoSentAsKeyEventsInPrivateFields() {
        controller.beginInput(EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        })

        controller.sendModifiedKey("v", Modifier.CTRL)

        assertEquals(null, input.contextAction)
        assertEquals(listOf(KeyEvent.KEYCODE_V, KeyEvent.KEYCODE_V), input.sentKeyEvents.map { it.keyCode })
        assertEquals(listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP), input.sentKeyEvents.map { it.action })
        assertTrue(input.sentKeyEvents.all { it.metaState and KeyEvent.META_CTRL_ON != 0 })
    }

    @Test
    fun abandoningCompositionDoesNotMutateTheNewSelection() {
        controller.appendComposing("かな")
        controller.abandonComposition()
        controller.commitText("x")

        assertEquals(listOf("compose:かな", "commit:x"), input.operations)
    }

    @Test
    fun staleEditorSessionTokenIsRejected() {
        val gate = EditorSessionGate()
        val queuedToken = gate.capture()

        gate.advance()

        assertFalse(gate.isCurrent(queuedToken))
        assertTrue(gate.isCurrent(gate.capture()))
    }

    @Test
    fun actionResumingAfterSlowResetCannotMutateNewEditor() = runBlocking {
        val gate = EditorSessionGate()
        val resetStarted = CompletableDeferred<Unit>()
        val finishReset = CompletableDeferred<Unit>()
        val oldToken = gate.capture()
        var newEditorText = ""
        val oldAction = async {
            resetStarted.complete(Unit)
            finishReset.await()
            gate.runIfCurrent(oldToken) { newEditorText = "stale input" }
        }

        resetStarted.await()
        gate.advance()
        finishReset.complete(Unit)

        assertFalse(oldAction.await())
        assertEquals("", newEditorText)
    }

    @Test
    fun endBoundaryUsesExtractedTextOffset() {
        input.extracted = ExtractedText().apply {
            text = "partial"
            startOffset = 40
            selectionStart = 0
            selectionEnd = 0
        }

        controller.moveToBoundary(CursorBoundary.END)

        assertEquals(47 to 47, input.selection)
    }

    @Test
    fun committingCandidateReplacesCompositionWithoutFinishingFirst() {
        controller.beginInput(EditorInfo().apply { inputType = InputType.TYPE_CLASS_TEXT })
        controller.appendComposing("かな")
        controller.commitCandidate("仮名")

        assertEquals(listOf("compose:かな", "commit:仮名"), input.operations)
    }

    @Test
    fun escapeSendsDownAndUpKeyEvents() {
        controller.escape()

        assertEquals(listOf(KeyEvent.KEYCODE_ESCAPE, KeyEvent.KEYCODE_ESCAPE), input.keyEvents)
    }

    @Test
    fun tabSendsDownAndUpKeyEvents() {
        controller.tab()

        assertEquals(listOf(KeyEvent.KEYCODE_TAB, KeyEvent.KEYCODE_TAB), input.keyEvents)
    }

    @Test
    fun directedKanaTransformsOnlyApplyToMatchingKana() {
        controller.appendComposing("は")
        assertEquals("ば", controller.transformKana(KanaTransform.DAKUTEN))
        assertEquals("ば", controller.transformKana(KanaTransform.HANDAKUTEN))

        controller.beginInput(EditorInfo())
        controller.appendComposing("は")
        assertEquals("ぱ", controller.transformKana(KanaTransform.HANDAKUTEN))
    }

    private fun expectedPrintableAsciiKey(character: Char): Pair<Int, Boolean> = when (character) {
        in 'a'..'z' -> KeyEvent.KEYCODE_A + (character - 'a') to false
        in 'A'..'Z' -> KeyEvent.KEYCODE_A + (character - 'A') to true
        in '0'..'9' -> KeyEvent.KEYCODE_0 + (character - '0') to false
        ' ' -> KeyEvent.KEYCODE_SPACE to false
        '`' -> KeyEvent.KEYCODE_GRAVE to false; '~' -> KeyEvent.KEYCODE_GRAVE to true
        '-' -> KeyEvent.KEYCODE_MINUS to false; '_' -> KeyEvent.KEYCODE_MINUS to true
        '=' -> KeyEvent.KEYCODE_EQUALS to false; '+' -> KeyEvent.KEYCODE_EQUALS to true
        '[' -> KeyEvent.KEYCODE_LEFT_BRACKET to false; '{' -> KeyEvent.KEYCODE_LEFT_BRACKET to true
        ']' -> KeyEvent.KEYCODE_RIGHT_BRACKET to false; '}' -> KeyEvent.KEYCODE_RIGHT_BRACKET to true
        '\\' -> KeyEvent.KEYCODE_BACKSLASH to false; '|' -> KeyEvent.KEYCODE_BACKSLASH to true
        ';' -> KeyEvent.KEYCODE_SEMICOLON to false; ':' -> KeyEvent.KEYCODE_SEMICOLON to true
        '\'' -> KeyEvent.KEYCODE_APOSTROPHE to false; '"' -> KeyEvent.KEYCODE_APOSTROPHE to true
        ',' -> KeyEvent.KEYCODE_COMMA to false; '<' -> KeyEvent.KEYCODE_COMMA to true
        '.' -> KeyEvent.KEYCODE_PERIOD to false; '>' -> KeyEvent.KEYCODE_PERIOD to true
        '/' -> KeyEvent.KEYCODE_SLASH to false; '?' -> KeyEvent.KEYCODE_SLASH to true
        '!' -> KeyEvent.KEYCODE_1 to true; '@' -> KeyEvent.KEYCODE_2 to true
        '#' -> KeyEvent.KEYCODE_3 to true; '$' -> KeyEvent.KEYCODE_4 to true
        '%' -> KeyEvent.KEYCODE_5 to true; '^' -> KeyEvent.KEYCODE_6 to true
        '&' -> KeyEvent.KEYCODE_7 to true; '*' -> KeyEvent.KEYCODE_8 to true
        '(' -> KeyEvent.KEYCODE_9 to true; ')' -> KeyEvent.KEYCODE_0 to true
        else -> error("Missing printable ASCII key mapping for $character")
    }

    private class RecordingInputConnection(view: View) : BaseInputConnection(view, true) {
        var extracted: ExtractedText? = ExtractedText().apply { text = ""; startOffset = 0; selectionStart = 0; selectionEnd = 0 }
        var selection: Pair<Int, Int>? = null
        var selectionSucceeds = true
        var contextAction: Int? = null
        var contextActionSucceeds = true
        var committedContent: InputContentInfo? = null
        var contentFlags: Int? = null
        var commitContentSucceeds = true
        var selectedContent = ""
        val keyEvents = mutableListOf<Int>()
        val sentKeyEvents = mutableListOf<KeyEvent>()
        val operations = mutableListOf<String>()
        var beforeCursor = ""
        var afterCursor = ""
        var beforeCursorReads = 0
        var afterCursorReads = 0

        override fun getTextBeforeCursor(length: Int, flags: Int): CharSequence {
            beforeCursorReads++
            return beforeCursor
        }

        override fun getTextAfterCursor(length: Int, flags: Int): CharSequence {
            afterCursorReads++
            return afterCursor
        }

        override fun getExtractedText(request: ExtractedTextRequest?, flags: Int): ExtractedText? = extracted

        override fun setSelection(start: Int, end: Int): Boolean {
            selection = start to end
            return selectionSucceeds
        }

        override fun performContextMenuAction(id: Int): Boolean {
            contextAction = id
            return contextActionSucceeds
        }

        override fun commitContent(inputContentInfo: InputContentInfo, flags: Int, opts: Bundle?): Boolean {
            committedContent = inputContentInfo
            contentFlags = flags
            if (commitContentSucceeds) selectedContent = ""
            return commitContentSucceeds
        }

        override fun sendKeyEvent(event: android.view.KeyEvent): Boolean {
            keyEvents += event.keyCode
            sentKeyEvents += event
            return true
        }

        override fun setComposingText(text: CharSequence?, newCursorPosition: Int): Boolean {
            operations += "compose:$text"
            return true
        }

        override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean {
            operations += "commit:$text"
            return true
        }

        override fun finishComposingText(): Boolean {
            operations += "finish"
            return true
        }
    }

    private fun imageClip(): ClipData = ClipData(
        ClipDescription("image", arrayOf("image/png")),
        ClipData.Item(Uri.parse("content://clipboard/image.png")),
    )

    private fun textFirstMixedMimeClip(): ClipData = ClipData(
        ClipDescription("image and text", arrayOf("image/png", ClipDescription.MIMETYPE_TEXT_PLAIN)),
        ClipData.Item("caption"),
    )

    private fun textAndImageClip(): ClipData = ClipData(
        ClipDescription("image and text", arrayOf("image/png", ClipDescription.MIMETYPE_TEXT_PLAIN)),
        ClipData.Item("caption", null, null, Uri.parse("content://clipboard/image.png")),
    )
}
