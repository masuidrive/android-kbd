package com.masuidrive.gestureime

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID
import android.icu.text.BreakIterator
import android.text.InputType
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedText
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputContentInfo
import com.masuidrive.gestureime.conversion.PredictionContext
import com.masuidrive.gestureime.keyboard.Direction
import com.masuidrive.gestureime.keyboard.Modifier
import com.masuidrive.gestureime.keyboard.CursorBoundary
import com.masuidrive.gestureime.keyboard.KanaTransform

class TextInputController(
    private val connection: () -> InputConnection?,
    private val context: Context,
    private val clipboard: ClipboardManager,
) {
    private var editorInfo: EditorInfo = EditorInfo()
    private var composing = ""
    var terminalCursorEnabled: Boolean = false

    val isPrivateField: Boolean
        get() = editorInfo.isPasswordField() ||
            editorInfo.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING != 0

    fun beginInput(info: EditorInfo) {
        editorInfo = info
        composing = ""
    }

    fun appendComposing(text: String): String {
        if (isPrivateField) {
            commitText(text)
            return ""
        }
        composing += text
        connection()?.setComposingText(composing, 1)
        return composing
    }

    fun replaceComposing(reading: String) {
        composing = reading
        if (reading.isEmpty()) connection()?.finishComposingText()
        else connection()?.setComposingText(reading, 1)
    }

    fun commitCandidate(text: String) {
        connection()?.commitText(text, 1)
        composing = ""
    }

    fun commitText(text: String): Boolean {
        finishComposition()
        return connection()?.commitText(text, 1) ?: false
    }

    /**
     * Returns a bounded snapshot around the cursor for local next-word prediction.
     * Private editors must not be queried, even when a caller accidentally requests it.
     */
    fun predictionContext(): PredictionContext? {
        if (isPrivateField) return null
        val input = connection() ?: return null
        return PredictionContext(
            precedingText = input.getTextBeforeCursor(MAX_PREDICTION_CONTEXT_CODE_UNITS, 0)
                ?.toString()
                .orEmpty()
                .takeLastCodePoints(MAX_PREDICTION_CONTEXT_CODE_POINTS),
            followingText = input.getTextAfterCursor(MAX_PREDICTION_CONTEXT_CODE_UNITS, 0)
                ?.toString()
                .orEmpty()
                .takeCodePoints(MAX_PREDICTION_CONTEXT_CODE_POINTS),
        )
    }

    fun finishComposition() {
        if (composing.isNotEmpty()) connection()?.finishComposingText()
        composing = ""
    }

    fun cancelComposition() {
        if (composing.isNotEmpty()) connection()?.setComposingText("", 1)
        composing = ""
    }

    fun abandonComposition() {
        composing = ""
    }

    fun backspace(): String {
        val input = connection() ?: return composing
        val selected = input.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            input.commitText("", 1)
            return composing
        }
        if (composing.isNotEmpty()) {
            composing = composing.dropLastGrapheme()
            if (composing.isEmpty()) input.setComposingText("", 1)
            else input.setComposingText(composing, 1)
            return composing
        }
        val before = input.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        val deleteChars = before.lastGraphemeLength()
        if (deleteChars > 0) input.deleteSurroundingText(deleteChars, 0)
        else sendKey(KeyEvent.KEYCODE_DEL)
        return composing
    }

    fun transformKana(transform: KanaTransform = KanaTransform.CYCLE): String {
        if (composing.isEmpty()) return composing
        val last = composing.substring(composing.offsetByCodePoints(composing.length, -1))
        val transformed = when (transform) {
            KanaTransform.CYCLE -> KANA_TRANSFORMS[last]
            KanaTransform.SMALL -> SMALL_KANA_TRANSFORMS[last]
            KanaTransform.DAKUTEN -> DAKUTEN_TRANSFORMS[last]
            KanaTransform.HANDAKUTEN -> HANDAKUTEN_TRANSFORMS[last]
        } ?: return composing
        composing = composing.dropLast(last.length) + transformed
        connection()?.setComposingText(composing, 1)
        return composing
    }

    fun moveCursor(direction: Direction, units: Int) {
        finishComposition()
        val input = connection() ?: return
        if (terminalCursorEnabled && !isPrivateField) {
            val code = when (direction) { Direction.LEFT -> KeyEvent.KEYCODE_DPAD_LEFT; Direction.UP -> KeyEvent.KEYCODE_DPAD_UP; Direction.RIGHT -> KeyEvent.KEYCODE_DPAD_RIGHT; Direction.DOWN -> KeyEvent.KEYCODE_DPAD_DOWN; Direction.CENTER -> return }
            repeat(units.coerceAtLeast(1)) { sendKeyPair(input, code) }
            return
        }
        if (direction == Direction.CENTER) return
        if (direction == Direction.UP || direction == Direction.DOWN) {
            val extracted = input.getExtractedText(ExtractedTextRequest(), 0) ?: run {
                sendCursorFallback(input, direction, units)
                return
            }
            val target = verticalCursorPosition(extracted, direction, units.coerceAtLeast(1))
            if (!input.setSelection(extracted.startOffset + target, extracted.startOffset + target)) {
                sendCursorFallback(input, direction, units)
            }
            return
        }
        val extracted = input.getExtractedText(ExtractedTextRequest(), 0) ?: run {
            sendCursorFallback(input, direction, units)
            return
        }
        val text = extracted.text?.toString().orEmpty()
        var cursor = extracted.selectionEnd.coerceIn(0, text.length)
        val iterator = BreakIterator.getCharacterInstance().apply { setText(text) }
        repeat(units.coerceAtLeast(1)) {
            cursor = when (direction) {
                Direction.LEFT -> iterator.preceding(cursor).takeUnless { it == BreakIterator.DONE } ?: 0
                Direction.RIGHT -> iterator.following(cursor).takeUnless { it == BreakIterator.DONE } ?: text.length
                else -> cursor
            }
        }
        val absoluteCursor = extracted.startOffset + cursor
        if (!input.setSelection(absoluteCursor, absoluteCursor)) sendCursorFallback(input, direction, units)
    }

    private fun verticalCursorPosition(extracted: ExtractedText, direction: Direction, requested: Int): Int {
        val text = extracted.text?.toString().orEmpty()
        val cursor = extracted.selectionEnd.coerceIn(0, text.length)
        val starts = buildList {
            add(0)
            text.forEachIndexed { index, character -> if (character == '\n') add(index + 1) }
        }
        val currentLine = starts.indexOfLast { it <= cursor }.coerceAtLeast(0)
        val targetLine = when (direction) {
            Direction.UP -> (currentLine - requested).coerceAtLeast(0)
            Direction.DOWN -> (currentLine + requested).coerceAtMost(starts.lastIndex)
            else -> currentLine
        }
        val currentColumn = cursor - starts[currentLine]
        val targetStart = starts[targetLine]
        val targetEnd = text.indexOf('\n', targetStart).takeUnless { it < 0 } ?: text.length
        val proposed = (targetStart + currentColumn).coerceAtMost(targetEnd)
        val iterator = BreakIterator.getCharacterInstance().apply { setText(text) }
        return if (iterator.isBoundary(proposed)) proposed else iterator.preceding(proposed).coerceAtLeast(targetStart)
    }

    fun moveToBoundary(boundary: CursorBoundary) {
        finishComposition()
        val input = connection() ?: return
        if (terminalCursorEnabled && !isPrivateField) {
            sendKeyPair(input, if (boundary == CursorBoundary.START) KeyEvent.KEYCODE_MOVE_HOME else KeyEvent.KEYCODE_MOVE_END)
            return
        }
        val extracted = input.getExtractedText(ExtractedTextRequest(), 0) ?: run {
            sendBoundaryFallback(input, boundary)
            return
        }
        val position = when (boundary) {
            CursorBoundary.START -> 0
            CursorBoundary.END -> extracted.startOffset + (extracted.text?.length ?: 0)
        }
        if (!input.setSelection(position, position)) sendBoundaryFallback(input, boundary)
    }

    private fun sendCursorFallback(input: InputConnection, direction: Direction, units: Int) {
        if (isPrivateField) return
        val code = when (direction) {
            Direction.LEFT -> KeyEvent.KEYCODE_DPAD_LEFT
            Direction.UP -> KeyEvent.KEYCODE_DPAD_UP
            Direction.RIGHT -> KeyEvent.KEYCODE_DPAD_RIGHT
            Direction.DOWN -> KeyEvent.KEYCODE_DPAD_DOWN
            Direction.CENTER -> return
        }
        repeat(units.coerceAtLeast(1)) { sendKeyPair(input, code) }
    }

    private fun sendBoundaryFallback(input: InputConnection, boundary: CursorBoundary) {
        if (isPrivateField) return
        sendKeyPair(input, if (boundary == CursorBoundary.START) KeyEvent.KEYCODE_MOVE_HOME else KeyEvent.KEYCODE_MOVE_END)
    }

    private fun sendKeyPair(input: InputConnection, keyCode: Int) {
        input.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        input.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    fun enter() {
        finishComposition()
        val action = editorInfo.imeOptions and EditorInfo.IME_MASK_ACTION
        val noAction = editorInfo.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0
        if (!noAction && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            connection()?.performEditorAction(action)
        } else {
            connection()?.commitText("\n", 1)
        }
    }

    fun escape() {
        finishComposition()
        sendKey(KeyEvent.KEYCODE_ESCAPE)
    }

    fun tab() {
        finishComposition()
        sendKey(KeyEvent.KEYCODE_TAB)
    }

    fun paste() {
        if (isPrivateField || !clipboard.hasPrimaryClip()) return
        val clip = clipboard.primaryClip ?: return
        val item = clip.getItemAt(0)
        val imageMimeTypes = (0 until clip.description.mimeTypeCount)
            .map { clip.description.getMimeType(it) }
            .filter { it.startsWith("image/", ignoreCase = true) }
        val imageUri = item.uri?.takeIf { it.scheme == ContentResolver.SCHEME_CONTENT }
        if (imageUri != null && imageMimeTypes.any { imageMimeType ->
                editorInfo.contentMimeTypes.orEmpty().any { editorMimeType ->
                    ClipDescription.compareMimeTypes(imageMimeType, editorMimeType)
                }
            }) {
            finishComposition()
            connection()?.commitContent(
                InputContentInfo(imageUri, clip.description),
                InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
                null,
            )
            return
        }
        val text = item.text?.toString()?.takeIf { it.isNotEmpty() } ?: return
        if (imageMimeTypes.isNotEmpty()) {
            commitText(text)
            return
        }
        finishComposition()
        val input = connection() ?: return
        if (!input.performContextMenuAction(android.R.id.paste)) input.commitText(text, 1)
    }

    /** Returns false when the editor does not advertise image input or rejects the URI. */
    fun commitDrawingImage(bitmap: Bitmap): Boolean {
        if (isPrivateField || editorInfo.contentMimeTypes.orEmpty().none {
                ClipDescription.compareMimeTypes("image/png", it)
            }) return false
        val dir = File(context.cacheDir, "drawing-share").apply { mkdirs() }
        val expiry = System.currentTimeMillis() - 24L * 60 * 60 * 1000
        dir.listFiles()?.filter { it.lastModified() < expiry }?.forEach { it.delete() }
        // Each commit gets its own URI: an editor may read the previous content later.
        val file = File(dir, "${UUID.randomUUID()}.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.drawing", file)
        finishComposition()
        return connection()?.commitContent(
            InputContentInfo(uri, ClipDescription("お絵描き", arrayOf("image/png"))),
            InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
            null,
        ) ?: false
    }

    fun sendModifiedKey(label: String, modifier: Modifier) {
        finishComposition()
        val physicalKey = requireNotNull(physicalKeyFor(label)) {
            "No physical key mapping for modified key: $label"
        }
        val modifierMeta = if (modifier == Modifier.CTRL) KeyEvent.META_CTRL_ON else KeyEvent.META_ALT_ON
        val meta = modifierMeta or if (physicalKey.shifted) KeyEvent.META_SHIFT_ON else 0
        sendKey(physicalKey.keyCode, meta)
    }

    private fun sendKey(keyCode: Int, meta: Int = 0) {
        val input = connection() ?: return
        input.sendKeyEvent(KeyEvent(0L, 0L, KeyEvent.ACTION_DOWN, keyCode, 0, meta))
        input.sendKeyEvent(KeyEvent(0L, 0L, KeyEvent.ACTION_UP, keyCode, 0, meta))
    }
}

/**
 * Android key codes describe physical keys, rather than printable characters.  Keep this finite
 * mapping here so Ctrl/Alt punctuation uses the same keys as a hardware keyboard (and does not
 * disappear through [KeyEvent.keyCodeFromString], which only accepts key-code names).
 */
private data class PhysicalKey(val keyCode: Int, val shifted: Boolean = false)

private fun physicalKeyFor(label: String): PhysicalKey? = when (label) {
    " " -> PhysicalKey(KeyEvent.KEYCODE_SPACE)
    "TAB" -> PhysicalKey(KeyEvent.KEYCODE_TAB)
    "ENTER" -> PhysicalKey(KeyEvent.KEYCODE_ENTER)
    "BACKSPACE" -> PhysicalKey(KeyEvent.KEYCODE_DEL)
    "ESCAPE" -> PhysicalKey(KeyEvent.KEYCODE_ESCAPE)
    "DPAD_LEFT" -> PhysicalKey(KeyEvent.KEYCODE_DPAD_LEFT)
    "DPAD_UP" -> PhysicalKey(KeyEvent.KEYCODE_DPAD_UP)
    "DPAD_RIGHT" -> PhysicalKey(KeyEvent.KEYCODE_DPAD_RIGHT)
    "DPAD_DOWN" -> PhysicalKey(KeyEvent.KEYCODE_DPAD_DOWN)
    else -> printableAsciiKey(label)
}

private fun printableAsciiKey(label: String): PhysicalKey? {
    if (label.length != 1) return null
    val character = label.single()
    return when (character) {
        in 'a'..'z' -> PhysicalKey(KeyEvent.KEYCODE_A + (character - 'a'))
        in 'A'..'Z' -> PhysicalKey(KeyEvent.KEYCODE_A + (character - 'A'), shifted = true)
        in '0'..'9' -> PhysicalKey(KeyEvent.KEYCODE_0 + (character - '0'))
        '`' -> PhysicalKey(KeyEvent.KEYCODE_GRAVE)
        '~' -> PhysicalKey(KeyEvent.KEYCODE_GRAVE, shifted = true)
        '-' -> PhysicalKey(KeyEvent.KEYCODE_MINUS)
        '_' -> PhysicalKey(KeyEvent.KEYCODE_MINUS, shifted = true)
        '=' -> PhysicalKey(KeyEvent.KEYCODE_EQUALS)
        '+' -> PhysicalKey(KeyEvent.KEYCODE_EQUALS, shifted = true)
        '[' -> PhysicalKey(KeyEvent.KEYCODE_LEFT_BRACKET)
        '{' -> PhysicalKey(KeyEvent.KEYCODE_LEFT_BRACKET, shifted = true)
        ']' -> PhysicalKey(KeyEvent.KEYCODE_RIGHT_BRACKET)
        '}' -> PhysicalKey(KeyEvent.KEYCODE_RIGHT_BRACKET, shifted = true)
        '\\' -> PhysicalKey(KeyEvent.KEYCODE_BACKSLASH)
        '|' -> PhysicalKey(KeyEvent.KEYCODE_BACKSLASH, shifted = true)
        ';' -> PhysicalKey(KeyEvent.KEYCODE_SEMICOLON)
        ':' -> PhysicalKey(KeyEvent.KEYCODE_SEMICOLON, shifted = true)
        '\'' -> PhysicalKey(KeyEvent.KEYCODE_APOSTROPHE)
        '"' -> PhysicalKey(KeyEvent.KEYCODE_APOSTROPHE, shifted = true)
        ',' -> PhysicalKey(KeyEvent.KEYCODE_COMMA)
        '<' -> PhysicalKey(KeyEvent.KEYCODE_COMMA, shifted = true)
        '.' -> PhysicalKey(KeyEvent.KEYCODE_PERIOD)
        '>' -> PhysicalKey(KeyEvent.KEYCODE_PERIOD, shifted = true)
        '/' -> PhysicalKey(KeyEvent.KEYCODE_SLASH)
        '?' -> PhysicalKey(KeyEvent.KEYCODE_SLASH, shifted = true)
        '!' -> PhysicalKey(KeyEvent.KEYCODE_1, shifted = true)
        '@' -> PhysicalKey(KeyEvent.KEYCODE_2, shifted = true)
        '#' -> PhysicalKey(KeyEvent.KEYCODE_3, shifted = true)
        '$' -> PhysicalKey(KeyEvent.KEYCODE_4, shifted = true)
        '%' -> PhysicalKey(KeyEvent.KEYCODE_5, shifted = true)
        '^' -> PhysicalKey(KeyEvent.KEYCODE_6, shifted = true)
        '&' -> PhysicalKey(KeyEvent.KEYCODE_7, shifted = true)
        '*' -> PhysicalKey(KeyEvent.KEYCODE_8, shifted = true)
        '(' -> PhysicalKey(KeyEvent.KEYCODE_9, shifted = true)
        ')' -> PhysicalKey(KeyEvent.KEYCODE_0, shifted = true)
        else -> null
    }
}

private const val MAX_PREDICTION_CONTEXT_CODE_POINTS = 128
private const val MAX_PREDICTION_CONTEXT_CODE_UNITS = MAX_PREDICTION_CONTEXT_CODE_POINTS * 2

private fun String.takeLastCodePoints(maximum: Int): String {
    if (codePointCount(0, length) <= maximum) return this
    return substring(offsetByCodePoints(length, -maximum))
}

private fun String.takeCodePoints(maximum: Int): String {
    if (codePointCount(0, length) <= maximum) return this
    return substring(0, offsetByCodePoints(0, maximum))
}

private fun EditorInfo.isPasswordField(): Boolean {
    val variation = inputType and InputType.TYPE_MASK_VARIATION
    return when (inputType and InputType.TYPE_MASK_CLASS) {
        InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
        InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
        else -> false
    }
}

private fun String.dropLastGrapheme(): String = dropLast(lastGraphemeLength())

private fun String.lastGraphemeLength(): Int {
    if (isEmpty()) return 0
    val iterator = BreakIterator.getCharacterInstance().apply { setText(this@lastGraphemeLength) }
    val start = iterator.preceding(length).takeUnless { it == BreakIterator.DONE } ?: 0
    return length - start
}

private val KANA_TRANSFORMS = mapOf(
    "か" to "が", "が" to "か", "き" to "ぎ", "ぎ" to "き", "く" to "ぐ", "ぐ" to "く",
    "け" to "げ", "げ" to "け", "こ" to "ご", "ご" to "こ", "さ" to "ざ", "ざ" to "さ",
    "し" to "じ", "じ" to "し", "す" to "ず", "ず" to "す", "せ" to "ぜ", "ぜ" to "せ",
    "そ" to "ぞ", "ぞ" to "そ", "た" to "だ", "だ" to "た", "ち" to "ぢ", "ぢ" to "ち",
    "つ" to "っ", "っ" to "づ", "づ" to "つ", "て" to "で", "で" to "て", "と" to "ど", "ど" to "と",
    "は" to "ば", "ば" to "ぱ", "ぱ" to "は", "ひ" to "び", "び" to "ぴ", "ぴ" to "ひ",
    "ふ" to "ぶ", "ぶ" to "ぷ", "ぷ" to "ふ", "へ" to "べ", "べ" to "ぺ", "ぺ" to "へ",
    "ほ" to "ぼ", "ぼ" to "ぽ", "ぽ" to "ほ", "や" to "ゃ", "ゃ" to "や", "ゆ" to "ゅ",
    "ゅ" to "ゆ", "よ" to "ょ", "ょ" to "よ", "わ" to "ゎ", "ゎ" to "わ", "あ" to "ぁ",
    "ぁ" to "あ", "い" to "ぃ", "ぃ" to "い", "う" to "ぅ", "ぅ" to "ゔ", "ゔ" to "う",
    "え" to "ぇ", "ぇ" to "え", "お" to "ぉ", "ぉ" to "お",
)

private val SMALL_KANA_TRANSFORMS = mapOf(
    "あ" to "ぁ", "ぁ" to "あ", "い" to "ぃ", "ぃ" to "い", "う" to "ぅ", "ぅ" to "う",
    "え" to "ぇ", "ぇ" to "え", "お" to "ぉ", "ぉ" to "お", "つ" to "っ", "っ" to "つ",
    "や" to "ゃ", "ゃ" to "や", "ゆ" to "ゅ", "ゅ" to "ゆ", "よ" to "ょ", "ょ" to "よ",
    "わ" to "ゎ", "ゎ" to "わ",
)

private val DAKUTEN_TRANSFORMS = mapOf(
    "か" to "が", "き" to "ぎ", "く" to "ぐ", "け" to "げ", "こ" to "ご",
    "さ" to "ざ", "し" to "じ", "す" to "ず", "せ" to "ぜ", "そ" to "ぞ",
    "た" to "だ", "ち" to "ぢ", "つ" to "づ", "て" to "で", "と" to "ど",
    "は" to "ば", "ひ" to "び", "ふ" to "ぶ", "へ" to "べ", "ほ" to "ぼ", "う" to "ゔ",
)

private val HANDAKUTEN_TRANSFORMS = mapOf(
    "は" to "ぱ", "ひ" to "ぴ", "ふ" to "ぷ", "へ" to "ぺ", "ほ" to "ぽ",
)
