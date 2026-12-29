package com.sifr.app.ui.games

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset

/**
 * Vérifie un tracé au doigt contre le modèle du chiffre.
 * Le chiffre est rendu dans une petite grille, puis comparé aux points du tracé avec une tolérance.
 */
object TraceCheck {
    private const val GRID = 64

    fun check(digit: String, strokes: List<List<Offset>>, grid: Int = GRID): Boolean {
        val points = sampleStrokes(strokes)
        if (points.size < 8) return false
        val model = renderModel(digit, grid)
        val modelPoints = mutableListOf<Pair<Int, Int>>()
        for (x in 0 until grid) {
            for (y in 0 until grid) {
                if (model[x][y]) modelPoints.add(x to y)
            }
        }
        if (modelPoints.isEmpty()) return false
        val radius = (grid * 0.09f).toInt().coerceAtLeast(2)
        val modelDilated = dilate(modelPoints, grid, radius)
        val userPoints = points.map { p ->
            val x = (p.x * (grid - 1)).toInt().coerceIn(0, grid - 1)
            val y = (p.y * (grid - 1)).toInt().coerceIn(0, grid - 1)
            x to y
        }
        val userDilated = dilate(userPoints, grid, radius)
        var inside = 0
        userPoints.forEach { (x, y) -> if (modelDilated[x][y]) inside++ }
        val insideRatio = inside.toFloat() / userPoints.size
        var covered = 0
        modelPoints.forEach { (x, y) -> if (userDilated[x][y]) covered++ }
        val coverRatio = covered.toFloat() / modelPoints.size
        return insideRatio >= 0.75f && coverRatio >= 0.45f
    }

    private fun sampleStrokes(strokes: List<List<Offset>>): List<Offset> {
        val result = mutableListOf<Offset>()
        strokes.forEach { stroke ->
            if (stroke.isEmpty()) return@forEach
            result.add(stroke.first())
            for (i in 1 until stroke.size) {
                val from = stroke[i - 1]
                val to = stroke[i]
                val distance = kotlin.math.hypot((to.x - from.x).toDouble(), (to.y - from.y).toDouble())
                val steps = (distance / 0.01).toInt().coerceIn(1, 8)
                for (s in 1..steps) {
                    val t = s.toFloat() / steps
                    result.add(Offset(from.x + (to.x - from.x) * t, from.y + (to.y - from.y) * t))
                }
            }
        }
        return result
    }

    private fun renderModel(digit: String, grid: Int): Array<BooleanArray> {
        val bitmap = Bitmap.createBitmap(grid, grid, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = grid * 0.72f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        val metrics = paint.fontMetrics
        val baseline = grid / 2f - (metrics.ascent + metrics.descent) / 2f
        canvas.drawText(digit, grid / 2f, baseline, paint)
        val mask = Array(grid) { BooleanArray(grid) }
        for (x in 0 until grid) {
            for (y in 0 until grid) {
                val alpha = Color.alpha(bitmap.getPixel(x, y))
                mask[x][y] = alpha > 80
            }
        }
        bitmap.recycle()
        return mask
    }

    private fun dilate(points: List<Pair<Int, Int>>, grid: Int, radius: Int): Array<BooleanArray> {
        val mask = Array(grid) { BooleanArray(grid) }
        val radiusSquared = radius * radius
        points.forEach { (px, py) ->
            for (dx in -radius..radius) {
                for (dy in -radius..radius) {
                    if (dx * dx + dy * dy > radiusSquared) continue
                    val x = px + dx
                    val y = py + dy
                    if (x in 0 until grid && y in 0 until grid) mask[x][y] = true
                }
            }
        }
        return mask
    }
}
