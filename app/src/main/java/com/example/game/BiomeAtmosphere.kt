package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.abs
import kotlin.math.sin

/**
 * Lightweight, zero-allocation atmospheric layer tailored to each of the 7 biomes.
 */
internal fun DrawScope.drawBiomeAtmosphere(
    biome: Biome,
    path: Path,
    w: Float,
    h: Float,
    groundY: Float,
    scroll: Float,
    time: Float,
    scale: Float,
) {
    when (biome) {
        Biome.FOREST -> {
            // Distant layered pine silhouettes
            val pineCol = Color(0xFF0E3328).copy(alpha = 0.55f)
            val step = 118f * scale
            val count = (w / step).toInt() + 3
            val shift = (scroll * 0.24f) % step
            for (i in 0..count) {
                val px = i * step - shift
                val treeH = (56f + ((i * 29) % 34)) * scale
                path.reset()
                path.moveTo(px - 22f * scale, groundY)
                path.lineTo(px, groundY - treeH)
                path.lineTo(px + 22f * scale, groundY)
                path.close()
                drawPath(path, pineCol)
            }
            // Sunlit drifting fireflies / golden pollen
            for (i in 0 until 12) {
                val fx = ((i * 143f - scroll * 0.22f + sin(time + i) * 24f) % w + w) % w
                val fy = groundY * (0.28f + (i % 5) * 0.13f) + sin(time * 2.1f + i * 1.3f).toFloat() * 14f * scale
                val a = 0.25f + 0.55f * abs(sin(time * 2.4f + i * 1.7f).toFloat())
                drawCircle(Color(0xFFD8FF7A).copy(alpha = a), 3.2f * scale, Offset(fx, fy))
            }
        }
        Biome.DESERT -> {
            // Distant ancient pyramid silhouettes
            val pyrCol = Color(0xFF6B2C38).copy(alpha = 0.52f)
            for (i in 0 until 3) {
                val px = ((i * 420f - scroll * 0.11f) % (w + 300f) + (w + 300f)) % (w + 300f) - 120f
                val ph = (88f + i * 26f) * scale
                val pw = ph * 1.55f
                path.reset()
                path.moveTo(px - pw * 0.5f, groundY)
                path.lineTo(px, groundY - ph)
                path.lineTo(px + pw * 0.5f, groundY)
                path.close()
                drawPath(path, pyrCol)
                drawLine(Color(0xFFFFCE73).copy(alpha = 0.24f), Offset(px, groundY - ph), Offset(px + pw * 0.5f, groundY), 2.2f * scale)
            }
            // Warm sand motes
            for (i in 0 until 10) {
                val mx = ((i * 165f - scroll * 0.65f) % w + w) % w
                val my = groundY * (0.55f + (i % 4) * 0.11f) + sin(time * 3f + i).toFloat() * 8f * scale
                drawCircle(Color(0xFFFFE59E).copy(alpha = 0.35f), 2.5f * scale, Offset(mx, my))
            }
        }
        Biome.QUAKE -> {
            // Distant cracked ruin silhouettes + drifting dust pebbles
            val ruinCol = Color(0xFF2B1D19).copy(alpha = 0.58f)
            for (i in 0 until 4) {
                val rx = ((i * 310f - scroll * 0.22f) % (w + 220f) + (w + 220f)) % (w + 220f) - 80f
                val rw = (46f + (i % 2) * 28f) * scale
                val rh = (52f + (i % 3) * 24f) * scale
                drawRect(ruinCol, Offset(rx, groundY - rh), Size(rw, rh))
                drawRect(Color(0xFFFFD18A).copy(alpha = 0.18f), Offset(rx + rw * 0.3f, groundY - rh * 0.65f), Size(rw * 0.22f, rh * 0.2f))
            }
            for (i in 0 until 12) {
                val dx = ((i * 130f - scroll * 0.45f) % w + w) % w
                val dy = groundY - (12f + (i % 5) * 42f) * scale - abs(sin(time * 1.9f + i).toFloat()) * 14f * scale
                drawCircle(Color(0xFFD6B28B).copy(alpha = 0.34f), 2.8f * scale, Offset(dx, dy))
            }
        }
        Biome.JUNGLE -> {
            // Hanging canopy vines swaying subtly along top edge
            val vineCol = Color(0xFF0E4735).copy(alpha = 0.6f)
            for (i in 0 until 8) {
                val vx = ((i * 165f - scroll * 0.32f) % (w + 165f) + (w + 165f)) % (w + 165f) - 40f
                val vLen = (58f + (i % 3) * 34f) * scale
                val sway = sin(time * 1.8f + i).toFloat() * 14f * scale
                drawLine(vineCol, Offset(vx, 0f), Offset(vx + sway, vLen), 4f * scale, StrokeCap.Round)
                drawCircle(Color(0xFF5CE08C).copy(alpha = 0.45f), 5f * scale, Offset(vx + sway, vLen))
            }
            // Floating jungle spores
            for (i in 0 until 10) {
                val sx = ((i * 155f - scroll * 0.18f) % w + w) % w
                val sy = groundY * (0.25f + (i % 4) * 0.18f) + sin(time * 1.6f + i).toFloat() * 16f * scale
                drawCircle(Color(0xFFAEFFB0).copy(alpha = 0.35f), 2.6f * scale, Offset(sx, sy))
            }
        }
        Biome.VOLCANO -> {
            // Rising glowing lava embers
            for (i in 0 until 16) {
                val ex = ((i * 112f - scroll * 0.25f + sin(time * 1.4f + i) * 20f) % w + w) % w
                val ey = groundY - ((time * (48f + (i % 4) * 18f) + i * 57f) % (groundY * 0.92f))
                val a = (0.35f + 0.5f * abs(sin(time * 5f + i).toFloat()))
                drawCircle(
                    if (i % 2 == 0) Color(0xFFFF7A2E).copy(alpha = a) else Color(0xFFFFD84D).copy(alpha = a),
                    (2.2f + (i % 3) * 1.2f) * scale,
                    Offset(ex, ey),
                )
            }
        }
        Biome.GLACIER -> {
            // Soft diagonal falling snowflakes
            for (i in 0 until 20) {
                val fx = ((i * 97f - scroll * 0.28f - time * (26f + (i % 3) * 14f)) % w + w) % w
                val fy = ((i * 67f + time * (52f + (i % 4) * 16f)) % groundY)
                drawCircle(
                    Color.White.copy(alpha = 0.45f + (i % 3) * 0.15f),
                    (2.0f + (i % 3) * 1.0f) * scale,
                    Offset(fx, fy),
                )
            }
        }
        Biome.COSMIC -> {
            // Distant ringed alien planet + drifting stardust
            val planetCenter = Offset(w * 0.24f, h * 0.24f)
            val pr = 36f * scale
            drawCircle(Color(0xFF4B288A).copy(alpha = 0.65f), pr, planetCenter)
            drawOval(
                Color(0xFF2CE6FF).copy(alpha = 0.35f),
                Offset(planetCenter.x - pr * 1.75f, planetCenter.y - pr * 0.3f),
                Size(pr * 3.5f, pr * 0.6f),
                style = Stroke(3.5f * scale),
            )
            for (i in 0 until 10) {
                val cx = ((i * 150f - scroll * 0.14f) % w + w) % w
                val cy = groundY * (0.18f + (i % 4) * 0.18f)
                drawCircle(Color(0xFF2CE6FF).copy(alpha = 0.26f), 2.5f * scale, Offset(cx, cy))
            }
        }
        Biome.CHRISTMAS_SNOW -> {
            // Distant snow-covered festive pine trees with colorful holiday ornaments!
            val step = 126f * scale
            val count = (w / step).toInt() + 3
            val shift = (scroll * 0.26f) % step
            for (i in 0..count) {
                val px = i * step - shift
                val treeH = (62f + ((i * 23) % 30)) * scale
                path.reset()
                path.moveTo(px - 24f * scale, groundY)
                path.lineTo(px, groundY - treeH)
                path.lineTo(px + 24f * scale, groundY)
                path.close()
                drawPath(path, Color(0xFF154E3E))
                // Snow cap + star
                path.reset()
                path.moveTo(px - 10f * scale, groundY - treeH * 0.58f)
                path.lineTo(px, groundY - treeH)
                path.lineTo(px + 10f * scale, groundY - treeH * 0.58f)
                path.close()
                drawPath(path, Color.White.copy(alpha = 0.85f))
                drawCircle(if (i % 2 == 0) Color(0xFFFF3855) else Color(0xFFFFD84D), 3.6f * scale, Offset(px, groundY - treeH - 3f * scale))
            }
            // Falling magical winter snowflakes
            for (i in 0 until 24) {
                val fx = ((i * 89f - scroll * 0.30f - time * (22f + (i % 3) * 12f)) % w + w) % w
                val fy = ((i * 59f + time * (48f + (i % 4) * 14f)) % groundY)
                drawCircle(Color.White.copy(alpha = 0.72f), (2.2f + (i % 3) * 1.1f) * scale, Offset(fx, fy))
            }
        }
        Biome.FUTURE_NEON -> {
            // Holographic futuristic 3042 skyline towers + cyber grid!
            val step = 140f * scale
            val count = (w / step).toInt() + 3
            val shift = (scroll * 0.18f) % step
            for (i in 0..count) {
                val tx = i * step - shift
                val th = (84f + ((i * 37) % 72)) * scale
                val tw = (36f + (i % 2) * 14f) * scale
                drawRect(Color(0xFF0E1D47).copy(alpha = 0.82f), Offset(tx, groundY - th), Size(tw, th))
                drawRect(Color(0xFF38F8FF).copy(alpha = 0.35f), Offset(tx, groundY - th), Size(tw, th), style = Stroke(1.8f * scale))
                drawLine(
                    if (i % 2 == 0) Color(0xFF38F8FF).copy(alpha = 0.55f) else Color(0xFFFF46D4).copy(alpha = 0.55f),
                    Offset(tx + tw * 0.5f, groundY - th),
                    Offset(tx + tw * 0.5f, groundY - th - 16f * scale),
                    2.5f * scale,
                )
            }
            for (i in 0 until 12) {
                val px = ((i * 140f - scroll * 0.45f) % w + w) % w
                val py = groundY * (0.22f + (i % 5) * 0.15f)
                drawCircle(Color(0xFF38F8FF).copy(alpha = 0.45f), 2.8f * scale, Offset(px, py))
            }
        }
    }
}
