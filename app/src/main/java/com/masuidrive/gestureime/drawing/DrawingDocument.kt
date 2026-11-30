package com.masuidrive.gestureime.drawing

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/** Edits remain vector operations. Each color is rasterized separately for selective erasing. */
data class DrawingStroke(val color: Int, val width: Float, val points: List<Pair<Float, Float>>, val eraser: Boolean = false)
data class DrawingPage(val id: String, val strokes: MutableList<DrawingStroke> = mutableListOf(), val heightRatio: Float = 0.4f)

object DrawingPalette {
    val colors = intArrayOf(0xff202124.toInt(), 0xfff44336.toInt(), 0xffff9800.toInt(),
        0xffffd600.toInt(), 0xff43a047.toInt(), 0xff1e88e5.toInt(), 0xff8e24aa.toInt())
}

class DrawingRepository(context: Context) {
    private val file = File(context.filesDir, "drawings-v1.json")
    val pages: MutableList<DrawingPage> = mutableListOf()

    init { load() }

    fun newPage(): DrawingPage {
        val page = DrawingPage(UUID.randomUUID().toString(), heightRatio = 1f)
        pages.add(0, page)
        while (pages.size > 10) pages.removeAt(pages.lastIndex)
        save()
        return page
    }

    fun changed(page: DrawingPage) {
        pages.removeAll { it.id == page.id }
        pages.add(0, page)
        save()
    }

    fun deletePage(id: String): Boolean {
        if (!pages.removeAll { it.id == id }) return false
        if (pages.isEmpty()) pages.add(DrawingPage(UUID.randomUUID().toString(), heightRatio = 1f))
        save()
        return true
    }

    fun save() {
        val array = JSONArray()
        for (page in pages) {
            val strokes = JSONArray()
            for (stroke in page.strokes) {
                val points = JSONArray()
                stroke.points.forEach { (x, y) -> points.put(JSONArray().put(x.toDouble()).put(y.toDouble())) }
                strokes.put(JSONObject().put("color", stroke.color).put("width", stroke.width.toDouble())
                    .put("eraser", stroke.eraser).put("points", points))
            }
            array.put(JSONObject().put("id", page.id).put("strokes", strokes).put("heightRatio", page.heightRatio.toDouble()))
        }
        val temp = File(file.parentFile, "${file.name}.tmp")
        temp.writeText(array.toString())
        if (!temp.renameTo(file)) { file.writeText(temp.readText()); temp.delete() }
    }

    private fun load() {
        if (!file.exists()) return
        runCatching {
            val array = JSONArray(file.readText())
            for (i in 0 until minOf(array.length(), 10)) {
                val json = array.getJSONObject(i)
                val strokes = mutableListOf<DrawingStroke>()
                val saved = json.getJSONArray("strokes")
                for (j in 0 until saved.length()) {
                    val item = saved.getJSONObject(j)
                    val points = item.getJSONArray("points")
                    strokes += DrawingStroke(item.getInt("color"), item.getDouble("width").toFloat(),
                        List(points.length()) { k -> points.getJSONArray(k).let { it.getDouble(0).toFloat() to it.getDouble(1).toFloat() } },
                        item.optBoolean("eraser"))
                }
                val ratio = json.optDouble("heightRatio", 0.4).toFloat().takeIf { it.isFinite() && it in 0.2f..2f } ?: 0.4f
                pages += DrawingPage(json.getString("id"), strokes, ratio)
            }
        }
    }
}

/** Coordinates are normalized per page; legacy pages retain 5:2, new pages are square. */
fun renderDrawing(page: DrawingPage, size: Int = 1024, includeWhite: Boolean = false): Bitmap {
    val imageHeight = (size * page.heightRatio).toInt().coerceAtLeast(1)
    val layers = DrawingPalette.colors.map { Bitmap.createBitmap(size, imageHeight, Bitmap.Config.ARGB_8888) }
    for (stroke in page.strokes) {
        if (stroke.points.isEmpty()) continue
        val path = Path().apply {
            moveTo(stroke.points[0].first * size, stroke.points[0].second * imageHeight)
            stroke.points.drop(1).forEach { (x, y) -> lineTo(x * size, y * imageHeight) }
            if (stroke.points.size == 1) lineTo(stroke.points[0].first * size + 0.1f, stroke.points[0].second * imageHeight)
        }
        val targets = if (stroke.eraser && stroke.color == -1) layers.indices.toList() else listOf(stroke.color)
        for (index in targets) {
            if (index !in layers.indices) continue
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                strokeWidth = stroke.width * size
                color = DrawingPalette.colors[index]
                alpha = 225
                if (stroke.eraser) xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
            }
            Canvas(layers[index]).drawPath(path, paint)
        }
    }
    return Bitmap.createBitmap(size, imageHeight, Bitmap.Config.ARGB_8888).also { result ->
        val canvas = Canvas(result)
        if (includeWhite) canvas.drawColor(Color.WHITE)
        layers.forEach { canvas.drawBitmap(it, 0f, 0f, null); it.recycle() }
    }
}
