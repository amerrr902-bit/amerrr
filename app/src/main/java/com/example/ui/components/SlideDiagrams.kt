package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DiagramDarkInk
import com.example.ui.theme.PastelAmber
import com.example.ui.theme.PastelCoral
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelSky
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.WarmGold

@Composable
fun SlideDiagram(
    diagramId: String,
    modifier: Modifier = Modifier,
) {
    val ink = MaterialTheme.colorScheme.onSurface
    val primary = MaterialTheme.colorScheme.primary
    val accent = WarmGold
    val danger = DangerRed

    val heightDp = when (diagramId) {
        "bar_chart_buah" -> 210.dp
        "angle_vertex", "flagpole_perp" -> 165.dp
        "ruler_pencil_9cm", "shapes_quad", "angle_right" -> 130.dp
        else -> 110.dp
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp)
            .semantics { contentDescription = diagramLabel(diagramId) },
    ) {
        val w = size.width
        val h = size.height
        val labelPaint = android.graphics.Paint().apply {
            color = ink.toArgb()
            textSize = (w * 0.036f).coerceIn(24f, 38f)
            isAntiAlias = true
            isFakeBoldText = true
            textAlign = android.graphics.Paint.Align.CENTER
        }

        when (diagramId) {
            "number_line_327_372" -> {
                val y = h * 0.52f
                val left = w * 0.06f
                val right = w * 0.94f
                drawLine(ink, Offset(left, y), Offset(right, y), strokeWidth = 6f, cap = StrokeCap.Round)
                drawLine(ink, Offset(left, y - 16f), Offset(left, y + 16f), strokeWidth = 5f)
                drawLine(ink, Offset(right, y - 16f), Offset(right, y + 16f), strokeWidth = 5f)
                val x327 = left + (right - left) * 0.27f
                val x372 = left + (right - left) * 0.72f
                drawCircle(accent, radius = 15f, center = Offset(x327, y))
                drawCircle(primary, radius = 15f, center = Offset(x372, y))
                drawContext.canvas.nativeCanvas.apply {
                    drawText("300", left, y + 48f, labelPaint)
                    drawText("400", right, y + 48f, labelPaint)
                    drawText("327", x327, y - 28f, labelPaint)
                    drawText("372", x372, y - 28f, labelPaint)
                }
            }

            "dots_4x6" -> {
                val groupSpacing = w / 4f
                val cy = h * 0.5f
                for (g in 0 until 4) {
                    val startX = g * groupSpacing + groupSpacing * 0.14f
                    val step = (groupSpacing * 0.72f) / 5f
                    drawRoundRect(
                        color = primary.copy(alpha = 0.12f),
                        topLeft = Offset(startX - 14f, cy - 34f),
                        size = Size(groupSpacing * 0.72f + 28f, 68f),
                        cornerRadius = CornerRadius(18f, 18f),
                    )
                    for (j in 0 until 6) {
                        drawCircle(
                            color = primary,
                            radius = (step * 0.34f).coerceIn(7f, 14f),
                            center = Offset(startX + j * step, cy),
                        )
                    }
                }
            }

            "ruler_pencil_9cm" -> {
                val left = w * 0.05f
                val right = w * 0.95f
                val step = (right - left) / 12f
                val pencilTop = h * 0.14f
                val pencilH = h * 0.24f
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(left, pencilTop),
                    size = Size(step * 9f, pencilH),
                    cornerRadius = CornerRadius(8f, 8f),
                )
                val tip = Path().apply {
                    moveTo(left + step * 9f, pencilTop)
                    lineTo(left + step * 9.55f, pencilTop + pencilH / 2f)
                    lineTo(left + step * 9f, pencilTop + pencilH)
                    close()
                }
                drawPath(tip, Color(0xFFC58A14))
                val rulerY = h * 0.58f
                drawLine(ink, Offset(left, rulerY), Offset(right, rulerY), strokeWidth = 5f)
                for (i in 0..12) {
                    val tx = left + i * step
                    drawLine(ink, Offset(tx, rulerY), Offset(tx, rulerY + 26f), strokeWidth = 4f)
                    drawContext.canvas.nativeCanvas.drawText(i.toString(), tx, rulerY + 62f, labelPaint)
                }
            }

            "lines_straight_curved" -> {
                drawLine(
                    color = primary,
                    start = Offset(w * 0.07f, h * 0.68f),
                    end = Offset(w * 0.43f, h * 0.2f),
                    strokeWidth = 12f,
                    cap = StrokeCap.Round,
                )
                val curve = Path().apply {
                    moveTo(w * 0.55f, h * 0.68f)
                    quadraticTo(w * 0.74f, h * 0.0f, w * 0.93f, h * 0.68f)
                }
                drawPath(curve, danger, style = Stroke(width = 12f, cap = StrokeCap.Round))
                drawContext.canvas.nativeCanvas.apply {
                    drawText("garis lurus", w * 0.25f, h * 0.92f, labelPaint)
                    drawText("garis lengkung", w * 0.74f, h * 0.92f, labelPaint)
                }
            }

            "shapes_quad" -> {
                val stroke = Stroke(width = 6f)
                val s = h * 0.68f
                val top = h * 0.16f
                // Square
                drawRect(PastelAmber, Offset(w * 0.04f, top), Size(s, s))
                drawRect(DiagramDarkInk, Offset(w * 0.04f, top), Size(s, s), style = stroke)
                // Rectangle
                val rw = w * 0.24f
                drawRect(PastelMint, Offset(w * 0.25f, top + s * 0.14f), Size(rw, s * 0.72f))
                drawRect(DiagramDarkInk, Offset(w * 0.25f, top + s * 0.14f), Size(rw, s * 0.72f), style = stroke)
                // Triangle
                val tri = Path().apply {
                    moveTo(w * 0.55f, top + s)
                    lineTo(w * 0.65f, top)
                    lineTo(w * 0.75f, top + s)
                    close()
                }
                drawPath(tri, PastelCoral)
                drawPath(tri, DiagramDarkInk, style = stroke)
                // Circle
                val r = s * 0.48f
                val c = Offset(w * 0.88f, top + s / 2f)
                drawCircle(PastelSky, r, c)
                drawCircle(DiagramDarkInk, r, c, style = stroke)
            }

            "angle_vertex" -> {
                val vertex = Offset(w * 0.26f, h * 0.74f)
                drawLine(primary, vertex, Offset(w * 0.82f, h * 0.74f), strokeWidth = 12f, cap = StrokeCap.Round)
                drawLine(primary, vertex, Offset(w * 0.68f, h * 0.18f), strokeWidth = 12f, cap = StrokeCap.Round)
                drawCircle(accent, radius = 16f, center = vertex)
                drawContext.canvas.nativeCanvas.drawText("titik sudut", vertex.x + 110f, vertex.y + 44f, labelPaint)
            }

            "angle_right" -> {
                val vertex = Offset(w * 0.32f, h * 0.8f)
                drawLine(primary, vertex, Offset(w * 0.74f, h * 0.8f), strokeWidth = 12f, cap = StrokeCap.Round)
                drawLine(primary, vertex, Offset(w * 0.32f, h * 0.14f), strokeWidth = 12f, cap = StrokeCap.Round)
                val box = h * 0.25f
                drawRect(danger, Offset(vertex.x, vertex.y - box), Size(box, box), style = Stroke(width = 6f))
            }

            "lines_parallel" -> {
                val left = w * 0.06f
                val right = w * 0.94f
                val y1 = h * 0.32f
                val y2 = h * 0.7f
                val tieColor = Color(0xFFB9955A)
                for (i in 0..7) {
                    val tx = left + 26f + i * ((right - left - 52f) / 7f)
                    drawLine(tieColor, Offset(tx, y1 - 16f), Offset(tx, y2 + 16f), strokeWidth = 9f, cap = StrokeCap.Round)
                }
                drawLine(primary, Offset(left, y1), Offset(right, y1), strokeWidth = 12f, cap = StrokeCap.Round)
                drawLine(primary, Offset(left, y2), Offset(right, y2), strokeWidth = 12f, cap = StrokeCap.Round)
            }

            "flagpole_perp" -> {
                val groundY = h * 0.82f
                val poleX = w * 0.42f
                drawLine(ink, Offset(w * 0.12f, groundY), Offset(w * 0.88f, groundY), strokeWidth = 10f, cap = StrokeCap.Round)
                drawLine(primary, Offset(poleX, groundY), Offset(poleX, h * 0.12f), strokeWidth = 10f, cap = StrokeCap.Round)
                val sq = h * 0.18f
                drawRect(danger, Offset(poleX, groundY - sq), Size(sq, sq), style = Stroke(width = 5f))
                val flag = Path().apply {
                    moveTo(poleX, h * 0.12f)
                    lineTo(poleX + w * 0.18f, h * 0.24f)
                    lineTo(poleX, h * 0.36f)
                    close()
                }
                drawPath(flag, danger)
            }

            "tally_5" -> {
                val startX = w * 0.22f
                val spacing = w * 0.09f
                val top = h * 0.2f
                val bot = h * 0.78f
                for (i in 0 until 4) {
                    val x = startX + i * spacing
                    drawLine(primary, Offset(x, top), Offset(x, bot), strokeWidth = 12f, cap = StrokeCap.Round)
                }
                drawLine(danger, Offset(startX - 24f, bot - 12f), Offset(startX + spacing * 3 + 24f, top + 12f), strokeWidth = 12f, cap = StrokeCap.Round)
                labelPaint.textSize = (w * 0.07f).coerceIn(36f, 64f)
                drawContext.canvas.nativeCanvas.drawText("= 5", startX + spacing * 4.5f, h * 0.58f, labelPaint)
            }

            "bar_chart_buah" -> {
                val data = listOf("Mangga" to 12, "Jeruk" to 8, "Pisang" to 6, "Apel" to 4)
                val base = h * 0.8f
                val maxBarH = h * 0.62f
                val slot = w / data.size
                drawLine(ink.copy(alpha = 0.4f), Offset(w * 0.05f, base), Offset(w * 0.95f, base), strokeWidth = 3f)
                data.forEachIndexed { idx, (name, value) ->
                    val barW = slot * 0.56f
                    val barH = maxBarH * (value / 12f)
                    val bx = idx * slot + (slot - barW) / 2f
                    val color = if (idx == 0) RoyalBlue else if (idx == 3) danger else primary.copy(alpha = 0.82f)
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(bx, base - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(12f, 12f),
                    )
                    drawContext.canvas.nativeCanvas.apply {
                        drawText(value.toString(), bx + barW / 2f, base - barH - 14f, labelPaint)
                        drawText(name, bx + barW / 2f, base + 40f, labelPaint)
                    }
                }
            }
        }
    }
}

private fun diagramLabel(id: String): String = when (id) {
    "number_line_327_372" -> "Garis bilangan 300 sampai 400 dengan titik 327 dan 372"
    "dots_4x6" -> "4 kelompok, masing-masing 6 titik"
    "ruler_pencil_9cm" -> "Pensil sepanjang 9 sentimeter pada penggaris"
    "lines_straight_curved" -> "Garis lurus dan garis lengkung"
    "shapes_quad" -> "Persegi, persegi panjang, segitiga, dan lingkaran"
    "angle_vertex" -> "Dua garis bertemu membentuk titik sudut"
    "angle_right" -> "Sudut siku-siku dengan tanda kotak"
    "lines_parallel" -> "Dua garis sejajar seperti rel kereta api"
    "flagpole_perp" -> "Tiang bendera tegak lurus dengan tanah"
    "tally_5" -> "Satu kelompok turus sama dengan lima"
    "bar_chart_buah" -> "Diagram batang buah kesukaan: mangga 12, jeruk 8, pisang 6, apel 4"
    else -> "Diagram pembelajaran"
}
