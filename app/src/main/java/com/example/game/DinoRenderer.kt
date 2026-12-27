package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.sin

private val DefaultInk = Color(0xFF1A1026)
private val BrightGold = Color(0xFFFFDF73)
private val WarmAmber = Color(0xFFFFB830)
private val SolarOrange = Color(0xFFFF6B2B)
private val CyanEnergy = Color(0xFF2CE6FF)

data class ResolvedDinoPalette(
    val body: Color,
    val shade: Color,
    val belly: Color,
    val accent: Color,
    val outline: Color,
)

fun resolveDinoPalette(skin: DinoSkin, charSkin: CharacterSkinDef?): ResolvedDinoPalette {
    val body = charSkin?.primaryOverride ?: skin.primary
    val shade = charSkin?.secondaryOverride ?: skin.secondary
    val belly = charSkin?.bellyOverride ?: skin.belly
    val accent = charSkin?.accentOverride ?: skin.accent
    val outline = charSkin?.outlineOverride ?: DefaultInk
    return ResolvedDinoPalette(body, shade, belly, accent, outline)
}

@Composable
fun DinoPreviewCanvas(
    skin: DinoSkin,
    modifier: Modifier = Modifier,
    charSkin: CharacterSkinDef? = null,
    isMastered: Boolean = false,
) {
    Canvas(modifier = modifier) {
        val groundY = size.height * 0.85f
        val scale = (size.width / 124f).coerceAtLeast(0.60f)
        val palette = resolveDinoPalette(skin, charSkin)
        if (isMastered) {
            drawCircle(
                color = BrightGold.copy(alpha = 0.22f),
                radius = size.minDimension * 0.44f,
                center = Offset(size.width * 0.5f, size.height * 0.48f),
            )
        }
        drawLine(
            (if (isMastered) BrightGold else palette.accent).copy(alpha = 0.6f),
            Offset(size.width * 0.12f, groundY),
            Offset(size.width * 0.88f, groundY),
            3f,
            StrokeCap.Round,
        )
        drawDinoSprite(
            x = size.width * 0.25f,
            groundY = groundY,
            scale = scale,
            skin = skin,
            charSkin = charSkin,
            animTime = 0.4f,
            ducking = false,
            airborne = false,
            squashX = 1f,
            squashY = 1f,
            alpha = 1f,
            silhouetteColor = null,
            outlineOverride = null,
            overdrive = false,
            shield = skin.starterCard == CardId.OBSIDIAN_SHIELD,
            crown = skin.id == DinoSkinId.ASTRO || isMastered,
            isMastered = isMastered,
        )
    }
}

fun DrawScope.drawDinoSprite(
    x: Float,
    groundY: Float,
    scale: Float,
    skin: DinoSkin,
    charSkin: CharacterSkinDef?,
    animTime: Float,
    ducking: Boolean,
    airborne: Boolean,
    squashX: Float,
    squashY: Float,
    alpha: Float,
    silhouetteColor: Color?,
    outlineOverride: Color?,
    overdrive: Boolean,
    shield: Boolean,
    crown: Boolean,
    isMastered: Boolean = false,
    santaHat: Boolean = false,
) {
    val pal = resolveDinoPalette(skin, charSkin)
    val outline = (silhouetteColor ?: outlineOverride ?: pal.outline).copy(alpha = alpha)
    val body = (silhouetteColor ?: pal.body).copy(alpha = alpha)
    val shade = (silhouetteColor ?: pal.shade).copy(alpha = alpha)
    val belly = (silhouetteColor ?: pal.belly).copy(alpha = alpha)
    val accent = (silhouetteColor ?: pal.accent).copy(alpha = alpha)
    val strokeW = if (silhouetteColor == null) 2.9f * scale else 0f

    if (silhouetteColor == null) {
        drawOval(
            Color.Black.copy(alpha = 0.26f),
            Offset(x + 2f * scale, groundY - 3f * scale),
            Size((if (ducking) 76f else 60f) * scale, 8f * scale),
        )
        if (isMastered) {
            val glowPulse = 1f + sin(animTime * 8f).toFloat() * 0.08f
            val center = Offset(x + 28f * scale, groundY - (if (ducking) 20f else 42f) * scale)
            drawCircle(BrightGold.copy(alpha = 0.16f), 50f * scale * glowPulse, center)
            drawCircle(
                BrightGold.copy(alpha = 0.50f),
                44f * scale * glowPulse,
                center,
                style = Stroke(2.4f * scale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f * scale, 10f * scale), animTime * 45f)),
            )
        }
    }

    withTransform({
        val pivotX = x + 28f * scale
        translate(pivotX, groundY)
        scale(squashX, squashY, Offset.Zero)
        translate(-pivotX, -groundY)
    }) {
        if (overdrive) {
            val pulse = 1f + sin(animTime * 22f).toFloat() * 0.1f
            val center = Offset(x + 30f * scale, groundY - (if (ducking) 22f else 42f) * scale)
            drawCircle(
                WarmAmber.copy(alpha = 0.42f),
                56f * scale * pulse,
                center,
                style = Stroke(3.8f * scale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f * scale, 10f * scale), animTime * 80f)),
            )
            drawCircle(SolarOrange.copy(alpha = 0.18f), 66f * scale * pulse, center)
        }

        val legSwing = if (airborne) 8f else sin(animTime * 22f).toFloat() * 11f

        if (ducking) {
            drawDuckingDino(x, groundY, scale, skin.bodyShape, body, shade, belly, accent, outline, strokeW, alpha, animTime)
        } else {
            when (skin.bodyShape) {
                DinoBodyShape.DRAKOBLOXXER ->
                    drawDrakobloxxer(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.BRACHIOSAURUS ->
                    drawBrachiosaurus(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.STEGOSAURUS ->
                    drawStegosaurus(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.ANKYLOSAURUS ->
                    drawAnkylosaurus(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.TRICERATOPS ->
                    drawTriceratops(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.SPINOSAURUS ->
                    drawSpinosaurus(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.PARASAUROLOPHUS ->
                    drawParasaurolophus(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.CARNOTAURUS ->
                    drawCarnotaurus(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.THERIZINOSAURUS ->
                    drawTherizinosaurus(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.PACHYCEPHALOSAURUS ->
                    drawPachycephalosaurus(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.ALLOSAURUS ->
                    drawAllosaurus(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.DILOPHOSAURUS ->
                    drawDilophosaurus(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.DIMETRODON ->
                    drawDimetrodon(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.KENTROSAURUS ->
                    drawKentrosaurus(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.GIGANOTOSAURUS ->
                    drawGiganotosaurus(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.WINTER_CERATOPS ->
                    drawWinterCeratops(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.FROST_REX ->
                    drawFrostRex(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
                DinoBodyShape.THEROPOD ->
                    drawTheropod(x, groundY, scale, body, shade, belly, accent, outline, strokeW, alpha, animTime, legSwing)
            }

            if (crown && silhouetteColor == null) {
                val cPath = Path().apply {
                    val cx = x + 28f * scale
                    val cy = if (skin.bodyShape == DinoBodyShape.BRACHIOSAURUS) groundY - 102f * scale else groundY - 78f * scale
                    moveTo(cx, cy); lineTo(cx - 2f * scale, cy - 14f * scale); lineTo(cx + 8f * scale, cy - 7f * scale)
                    lineTo(cx + 13f * scale, cy - 17f * scale); lineTo(cx + 18f * scale, cy - 7f * scale); lineTo(cx + 25f * scale, cy - 14f * scale)
                    lineTo(cx + 22f * scale, cy); close()
                }
                drawPath(cPath, BrightGold)
                drawPath(cPath, outline, style = Stroke(2.2f * scale))
            }
            if ((santaHat || skin.isChristmasExclusive) && silhouetteColor == null) {
                val hx = x + 26f * scale
                val hy = if (skin.bodyShape == DinoBodyShape.BRACHIOSAURUS) groundY - 104f * scale else groundY - 79f * scale
                val hat = Path().apply {
                    moveTo(hx, hy)
                    lineTo(hx + 6f * scale, hy - 18f * scale)
                    lineTo(hx + 24f * scale, hy)
                    close()
                }
                drawPath(hat, Color(0xFFFF3855))
                drawRoundRect(Color.White, Offset(hx - 2f * scale, hy - 3f * scale), Size(28f * scale, 6f * scale), CornerRadius(3f * scale))
                drawCircle(Color.White, 4.5f * scale, Offset(hx + 5f * scale, hy - 19f * scale))
            }
        }

        if (shield && silhouetteColor == null) {
            val sr = (if (ducking) 48f else 54f) * scale
            val cy = groundY - (if (ducking) 22f else 42f) * scale
            drawCircle(
                CyanEnergy.copy(alpha = 0.85f),
                sr,
                Offset(x + 30f * scale, cy),
                style = Stroke(3.4f * scale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f * scale, 8f * scale), animTime * 35f)),
            )
            drawCircle(CyanEnergy.copy(alpha = 0.14f), sr, Offset(x + 30f * scale, cy))
        }
    }
}

/**
 * Faithful classic 2008 Roblox Drakobloxxer rework:
 * Bright classic red body, orange-red belly, iconic retro studs texture,
 * horizontally flat torso, crooked hind legs, long tail, thin neck,
 * blocky classic Roblox head with toothy grin, bright orange-yellow flame dorsal spikes!
 */
private fun DrawScope.drawDrakobloxxer(
    x: Float,
    groundY: Float,
    s: Float,
    body: Color,
    shade: Color,
    belly: Color,
    accent: Color,
    outline: Color,
    sw: Float,
    alpha: Float,
    t: Float,
    legSwing: Float,
) {
    val tailBob = sin(t * 11f).toFloat() * 3.5f * s
    // Long blocky segmented tail
    val tail = Path().apply {
        moveTo(x + 4f * s, groundY - 40f * s)
        lineTo(x - 16f * s, groundY - 43f * s + tailBob * 0.5f)
        lineTo(x - 34f * s, groundY - 47f * s + tailBob)
        lineTo(x - 30f * s, groundY - 37f * s + tailBob)
        lineTo(x + 6f * s, groundY - 26f * s)
        close()
    }
    drawPath(tail, shade)
    if (sw > 0f) drawPath(tail, outline, style = Stroke(sw))

    // Back crooked hind leg
    drawRect(shade, Offset(x + (12f - legSwing * 0.55f) * s, groundY - 26f * s), Size(11f * s, 26f * s))
    drawRect(Color.White.copy(alpha = alpha), Offset(x + (21f - legSwing * 0.55f) * s, groundY - 6f * s), Size(6f * s, 6f * s))

    // Horizontally flat blocky dragon torso!
    drawRect(body, Offset(x + 2f * s, groundY - 50f * s), Size(44f * s, 26f * s))
    drawRect(belly, Offset(x + 8f * s, groundY - 32f * s), Size(32f * s, 8f * s))
    if (sw > 0f) drawRect(outline, Offset(x + 2f * s, groundY - 50f * s), Size(44f * s, 26f * s), style = Stroke(sw))

    // Classic 2008 Roblox universal studs along back & flank
    if (sw > 0f) {
        val studCol = Color.White.copy(alpha = 0.24f * alpha)
        for (i in 0 until 4) {
            drawCircle(studCol, 2.2f * s, Offset(x + (10f + i * 10f) * s, groundY - 42f * s))
        }
    }

    // Bright orange-to-yellow fiery dorsal spikes across back & tail
    for (i in 0 until 4) {
        val sx = x + (-2f + i * 11f) * s
        val sp = Path().apply {
            moveTo(sx, groundY - 50f * s)
            lineTo(sx + 5f * s, groundY - (65f + (i % 2) * 3f) * s)
            lineTo(sx + 10f * s, groundY - 50f * s)
            close()
        }
        drawPath(sp, if (i % 2 == 0) accent else SolarOrange.copy(alpha = alpha))
        if (sw > 0f) drawPath(sp, outline, style = Stroke(1.8f * s))
    }

    // Tiny classic dragon arms with sharp white claws
    drawRect(shade, Offset(x + 36f * s, groundY - 36f * s), Size(14f * s, 6f * s))
    if (sw > 0f) drawRect(outline, Offset(x + 36f * s, groundY - 36f * s), Size(14f * s, 6f * s), style = Stroke(1.8f * s))
    drawRect(Color.White.copy(alpha = alpha), Offset(x + 49f * s, groundY - 35f * s), Size(4f * s, 5f * s))

    // Front crooked hind leg + white claw
    drawRect(body, Offset(x + (22f + legSwing * 0.6f) * s, groundY - 26f * s), Size(12f * s, 26f * s))
    if (sw > 0f) drawRect(outline, Offset(x + (22f + legSwing * 0.6f) * s, groundY - 26f * s), Size(12f * s, 26f * s), style = Stroke(sw * 0.85f))
    drawRect(Color.White.copy(alpha = alpha), Offset(x + (32f + legSwing * 0.6f) * s, groundY - 6f * s), Size(7f * s, 6f * s))

    // Thin reptilian neck leading into classic blocky Roblox head!
    drawRect(body, Offset(x + 34f * s, groundY - 62f * s), Size(12f * s, 16f * s))
    if (sw > 0f) drawRect(outline, Offset(x + 34f * s, groundY - 62f * s), Size(12f * s, 16f * s), style = Stroke(sw * 0.85f))

    // Classic blocky Robloxian head (slight top/bottom corner bevel)
    drawRoundRect(body, Offset(x + 28f * s, groundY - 86f * s), Size(32f * s, 28f * s), CornerRadius(3f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 28f * s, groundY - 86f * s), Size(32f * s, 28f * s), CornerRadius(3f * s), style = Stroke(sw))

    // Small classic red corner ear-spikes/crests
    val crest = Path().apply {
        moveTo(x + 29f * s, groundY - 86f * s)
        lineTo(x + 24f * s, groundY - 96f * s)
        lineTo(x + 38f * s, groundY - 86f * s)
        close()
    }
    drawPath(crest, accent)
    if (sw > 0f) drawPath(crest, outline, style = Stroke(1.8f * s))

    // Iconic retro monster face: bold yellow-white glare eyes & toothy grin!
    drawRect(Color(0xFFFFF59D).copy(alpha = alpha), Offset(x + 42f * s, groundY - 78f * s), Size(10f * s, 6f * s))
    drawRect(Color.Black.copy(alpha = alpha), Offset(x + 47f * s, groundY - 77f * s), Size(4f * s, 4f * s))
    drawRect(Color(0xFF2B0707).copy(alpha = alpha), Offset(x + 39f * s, groundY - 68f * s), Size(19f * s, 6f * s))
    for (ti in 0 until 3) {
        val tx = x + (41f + ti * 6f) * s
        val tooth = Path().apply {
            moveTo(tx, groundY - 68f * s); lineTo(tx + 2.5f * s, groundY - 63f * s); lineTo(tx + 5f * s, groundY - 68f * s); close()
        }
        drawPath(tooth, Color.White.copy(alpha = alpha))
    }
}

private fun DrawScope.drawTheropod(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    drawRoundRect(shade, Offset(x + (16f - legSwing * 0.6f) * s, groundY - 24f * s), Size(13f * s, 24f * s), CornerRadius(4f * s))
    val tail = Path().apply {
        moveTo(x + 10f * s, groundY - 42f * s)
        lineTo(x - 22f * s, groundY - 49f * s + sin(t * 12f).toFloat() * 4f * s)
        lineTo(x + 12f * s, groundY - 24f * s)
        close()
    }
    drawPath(tail, shade); if (sw > 0f) drawPath(tail, outline, style = Stroke(sw))

    drawRoundRect(body, Offset(x + 6f * s, groundY - 56f * s), Size(38f * s, 36f * s), CornerRadius(11f * s))
    drawRoundRect(belly, Offset(x + 22f * s, groundY - 46f * s), Size(19f * s, 22f * s), CornerRadius(8f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 6f * s, groundY - 56f * s), Size(38f * s, 36f * s), CornerRadius(11f * s), style = Stroke(sw))

    drawRoundRect(body, Offset(x + (24f + legSwing * 0.7f) * s, groundY - 24f * s), Size(14f * s, 24f * s), CornerRadius(4f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + (24f + legSwing * 0.7f) * s, groundY - 24f * s), Size(14f * s, 24f * s), CornerRadius(4f * s), style = Stroke(sw * 0.85f))

    for (i in 0 until 3) {
        val sy = groundY - (54f - i * 9f) * s
        val sp = Path().apply { moveTo(x + 7f * s, sy); lineTo(x - 2f * s, sy - 6f * s); lineTo(x + 7f * s, sy - 10f * s); close() }
        drawPath(sp, accent); if (sw > 0f) drawPath(sp, outline, style = Stroke(1.8f * s))
    }

    drawRoundRect(body, Offset(x + 18f * s, groundY - 78f * s), Size(36f * s, 28f * s), CornerRadius(10f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 18f * s, groundY - 78f * s), Size(36f * s, 28f * s), CornerRadius(10f * s), style = Stroke(sw))
    drawFace(x + 42f * s, groundY - 68f * s, s, outline, alpha, x + 34f * s, x + 54f * s, groundY - 58f * s)
}

private fun DrawScope.drawBrachiosaurus(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    // Long drooping tail
    val tail = Path().apply {
        moveTo(x + 4f * s, groundY - 36f * s); lineTo(x - 26f * s, groundY - 24f * s + sin(t * 9f).toFloat() * 3f * s); lineTo(x + 8f * s, groundY - 22f * s); close()
    }
    drawPath(tail, shade); if (sw > 0f) drawPath(tail, outline, style = Stroke(sw))

    // Stout pillar legs
    drawRoundRect(shade, Offset(x + (4f - legSwing * 0.4f) * s, groundY - 26f * s), Size(14f * s, 26f * s), CornerRadius(4f * s))
    drawRoundRect(shade, Offset(x + (30f + legSwing * 0.4f) * s, groundY - 28f * s), Size(14f * s, 28f * s), CornerRadius(4f * s))

    // Rounded tall-shouldered body
    drawRoundRect(body, Offset(x + 0f, groundY - 54f * s), Size(46f * s, 32f * s), CornerRadius(14f * s))
    drawRoundRect(belly, Offset(x + 10f * s, groundY - 34f * s), Size(30f * s, 12f * s), CornerRadius(6f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 0f, groundY - 54f * s), Size(46f * s, 32f * s), CornerRadius(14f * s), style = Stroke(sw))

    // Iconic graceful VERY TALL arched neck!
    val neck = Path().apply {
        moveTo(x + 28f * s, groundY - 46f * s)
        lineTo(x + 36f * s, groundY - 96f * s)
        lineTo(x + 49f * s, groundY - 96f * s)
        lineTo(x + 44f * s, groundY - 42f * s)
        close()
    }
    drawPath(neck, body); if (sw > 0f) drawPath(neck, outline, style = Stroke(sw))

    // Domed Brachiosaurus head crest high above!
    drawRoundRect(body, Offset(x + 33f * s, groundY - 104f * s), Size(30f * s, 18f * s), CornerRadius(9f * s))
    drawCircle(accent, 6f * s, Offset(x + 42f * s, groundY - 104f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 33f * s, groundY - 104f * s), Size(30f * s, 18f * s), CornerRadius(9f * s), style = Stroke(sw * 0.9f))
    drawCircle(Color.White.copy(alpha = alpha), 4f * s, Offset(x + 51f * s, groundY - 96f * s))
    drawCircle(outline, 1.9f * s, Offset(x + 52f * s, groundY - 96f * s))

    // Front pillar leg overlay
    drawRoundRect(body, Offset(x + (8f + legSwing * 0.4f) * s, groundY - 26f * s), Size(14f * s, 26f * s), CornerRadius(4f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + (8f + legSwing * 0.4f) * s, groundY - 26f * s), Size(14f * s, 26f * s), CornerRadius(4f * s), style = Stroke(sw * 0.85f))
}

private fun DrawScope.drawStegosaurus(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    // Low tail with twin thagomizer spikes!
    val tail = Path().apply {
        moveTo(x + 4f * s, groundY - 34f * s); lineTo(x - 28f * s, groundY - 28f * s + sin(t * 10f).toFloat() * 3f * s); lineTo(x + 6f * s, groundY - 20f * s); close()
    }
    drawPath(tail, shade); if (sw > 0f) drawPath(tail, outline, style = Stroke(sw))
    // Thagomizer spikes
    val sp1 = Path().apply { moveTo(x - 20f * s, groundY - 28f * s); lineTo(x - 28f * s, groundY - 40f * s); lineTo(x - 14f * s, groundY - 28f * s); close() }
    drawPath(sp1, accent); if (sw > 0f) drawPath(sp1, outline, style = Stroke(1.8f * s))

    // Legs
    drawRoundRect(shade, Offset(x + (8f - legSwing * 0.4f) * s, groundY - 22f * s), Size(13f * s, 22f * s), CornerRadius(4f * s))
    drawRoundRect(body, Offset(x + (30f + legSwing * 0.4f) * s, groundY - 20f * s), Size(12f * s, 20f * s), CornerRadius(4f * s))

    // 5 Big Diamond Dorsal Solar Plates along arched back!
    for (i in 0 until 5) {
        val px = x + (2f + i * 10f) * s
        val arch = if (i == 2) 66f else if (i == 1 || i == 3) 61f else 51f
        val plate = Path().apply {
            moveTo(px, groundY - 38f * s)
            lineTo(px + 2f * s, groundY - arch * s)
            lineTo(px + 8f * s, groundY - (arch + 6f) * s)
            lineTo(px + 13f * s, groundY - 38f * s)
            close()
        }
        drawPath(plate, accent); if (sw > 0f) drawPath(plate, outline, style = Stroke(2f * s))
    }

    // Arched rounded body
    drawOval(body, Offset(x - 2f * s, groundY - 48f * s), Size(54f * s, 32f * s))
    drawOval(belly, Offset(x + 8f * s, groundY - 28f * s), Size(34f * s, 12f * s))
    if (sw > 0f) drawOval(outline, Offset(x - 2f * s, groundY - 48f * s), Size(54f * s, 32f * s), style = Stroke(sw))

    // Low cute snout head
    drawRoundRect(body, Offset(x + 44f * s, groundY - 40f * s), Size(24f * s, 18f * s), CornerRadius(8f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 44f * s, groundY - 40f * s), Size(24f * s, 18f * s), CornerRadius(8f * s), style = Stroke(sw * 0.9f))
    drawCircle(Color.White.copy(alpha = alpha), 3.8f * s, Offset(x + 59f * s, groundY - 33f * s))
    drawCircle(outline, 1.8f * s, Offset(x + 60f * s, groundY - 33f * s))
}

private fun DrawScope.drawAnkylosaurus(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    // Heavy tail club swinging!
    val clubY = groundY - 22f * s + sin(t * 10f).toFloat() * 4f * s
    drawLine(shade, Offset(x + 4f * s, groundY - 22f * s), Offset(x - 26f * s, clubY), 8f * s, StrokeCap.Round)
    drawCircle(accent, 11f * s, Offset(x - 28f * s, clubY))
    if (sw > 0f) drawCircle(outline, 11f * s, Offset(x - 28f * s, clubY), style = Stroke(sw * 0.85f))

    // Short stout legs
    drawRoundRect(shade, Offset(x + (8f - legSwing * 0.35f) * s, groundY - 17f * s), Size(13f * s, 17f * s), CornerRadius(4f * s))
    drawRoundRect(body, Offset(x + (32f + legSwing * 0.35f) * s, groundY - 17f * s), Size(13f * s, 17f * s), CornerRadius(4f * s))

    // Wide domed armored tank shell + spikes
    drawOval(shade, Offset(x - 4f * s, groundY - 42f * s), Size(56f * s, 30f * s))
    drawOval(body, Offset(x - 2f * s, groundY - 40f * s), Size(52f * s, 24f * s))
    if (sw > 0f) drawOval(outline, Offset(x - 4f * s, groundY - 42f * s), Size(56f * s, 30f * s), style = Stroke(sw))
    for (i in 0 until 4) {
        val sx = x + (5f + i * 11f) * s
        val spike = Path().apply { moveTo(sx, groundY - 38f * s); lineTo(sx + 4f * s, groundY - 50f * s); lineTo(sx + 9f * s, groundY - 38f * s); close() }
        drawPath(spike, accent); if (sw > 0f) drawPath(spike, outline, style = Stroke(1.8f * s))
    }

    // Armored horned head
    drawRoundRect(body, Offset(x + 44f * s, groundY - 34f * s), Size(25f * s, 19f * s), CornerRadius(6f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 44f * s, groundY - 34f * s), Size(25f * s, 19f * s), CornerRadius(6f * s), style = Stroke(sw))
    drawCircle(Color.White.copy(alpha = alpha), 3.8f * s, Offset(x + 59f * s, groundY - 26f * s))
    drawCircle(outline, 1.8f * s, Offset(x + 60f * s, groundY - 26f * s))
}

private fun DrawScope.drawTriceratops(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    // Sturdy tail + quadruped legs
    val tail = Path().apply {
        moveTo(x + 4f * s, groundY - 34f * s); lineTo(x - 20f * s, groundY - 28f * s + sin(t * 10f).toFloat() * 2f * s); lineTo(x + 6f * s, groundY - 19f * s); close()
    }
    drawPath(tail, shade); if (sw > 0f) drawPath(tail, outline, style = Stroke(sw))
    drawRoundRect(shade, Offset(x + (8f - legSwing * 0.45f) * s, groundY - 22f * s), Size(14f * s, 22f * s), CornerRadius(4f * s))
    drawRoundRect(body, Offset(x + (28f + legSwing * 0.45f) * s, groundY - 22f * s), Size(14f * s, 22f * s), CornerRadius(4f * s))

    // Chunky barrel torso
    drawRoundRect(body, Offset(x + 0f, groundY - 50f * s), Size(46f * s, 32f * s), CornerRadius(12f * s))
    drawRoundRect(belly, Offset(x + 8f * s, groundY - 32f * s), Size(30f * s, 14f * s), CornerRadius(6f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 0f, groundY - 50f * s), Size(46f * s, 32f * s), CornerRadius(12f * s), style = Stroke(sw))

    // Broad royal shield frill!
    val frill = Path().apply {
        moveTo(x + 34f * s, groundY - 58f * s)
        lineTo(x + 22f * s, groundY - 76f * s)
        lineTo(x + 42f * s, groundY - 68f * s)
        lineTo(x + 44f * s, groundY - 36f * s)
        close()
    }
    drawPath(frill, shade); if (sw > 0f) drawPath(frill, outline, style = Stroke(sw))

    // Beaked head + 3 sharp curved horns!
    drawRoundRect(body, Offset(x + 34f * s, groundY - 58f * s), Size(32f * s, 28f * s), CornerRadius(9f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 34f * s, groundY - 58f * s), Size(32f * s, 28f * s), CornerRadius(9f * s), style = Stroke(sw))
    val hornTop = Path().apply { moveTo(x + 46f * s, groundY - 56f * s); lineTo(x + 74f * s, groundY - 72f * s); lineTo(x + 56f * s, groundY - 50f * s); close() }
    val hornNose = Path().apply { moveTo(x + 58f * s, groundY - 46f * s); lineTo(x + 72f * s, groundY - 58f * s); lineTo(x + 65f * s, groundY - 40f * s); close() }
    drawPath(hornTop, accent); if (sw > 0f) drawPath(hornTop, outline, style = Stroke(2f * s))
    drawPath(hornNose, BrightGold); if (sw > 0f) drawPath(hornNose, outline, style = Stroke(1.8f * s))
    drawCircle(Color.White.copy(alpha = alpha), 4.2f * s, Offset(x + 52f * s, groundY - 48f * s))
    drawCircle(outline, 2f * s, Offset(x + 53.5f * s, groundY - 48f * s))
}

private fun DrawScope.drawSpinosaurus(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    // Huge iconic electric dorsal SAIL fin!
    val sail = Path().apply {
        moveTo(x - 2f * s, groundY - 42f * s)
        quadraticTo(x + 12f * s, groundY - 94f * s, x + 28f * s, groundY - 48f * s)
        close()
    }
    drawPath(sail, accent)
    if (sw > 0f) {
        drawPath(sail, outline, style = Stroke(sw))
        drawLine(shade, Offset(x + 12f * s, groundY - 48f * s), Offset(x + 12f * s, groundY - 76f * s), 2.2f * s)
    }

    drawTheropodBase(x, groundY, s, body, shade, belly, outline, sw, alpha, t, legSwing, snoutLen = 46f)
}

private fun DrawScope.drawParasaurolophus(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    // Iconic swept-back curved musical CREST behind head!
    val crest = Path().apply {
        moveTo(x + 28f * s, groundY - 72f * s)
        quadraticTo(x + 4f * s, groundY - 88f * s, x - 4f * s, groundY - 80f * s)
        quadraticTo(x + 14f * s, groundY - 74f * s, x + 24f * s, groundY - 62f * s)
        close()
    }
    drawPath(crest, accent); if (sw > 0f) drawPath(crest, outline, style = Stroke(2.2f * s))
    drawTheropodBase(x, groundY, s, body, shade, belly, outline, sw, alpha, t, legSwing, snoutLen = 38f)
}

private fun DrawScope.drawCarnotaurus(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    drawTheropodBase(x, groundY, s, body, shade, belly, outline, sw, alpha, t, legSwing, snoutLen = 32f)
    // Fierce forward bull horns!
    val horn = Path().apply {
        moveTo(x + 30f * s, groundY - 78f * s)
        lineTo(x + 44f * s, groundY - 94f * s)
        lineTo(x + 40f * s, groundY - 76f * s)
        close()
    }
    drawPath(horn, accent); if (sw > 0f) drawPath(horn, outline, style = Stroke(2f * s))
}

private fun DrawScope.drawTherizinosaurus(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    drawTheropodBase(x, groundY, s, body, shade, belly, outline, sw, alpha, t, legSwing, snoutLen = 34f)
    // HUGE dramatic curved golden scythe claws sweeping forward!
    for (k in 0 until 3) {
        val cy = groundY - (38f + k * 5f) * s
        val claw = Path().apply {
            moveTo(x + 36f * s, cy)
            quadraticTo(x + 62f * s, cy - 6f * s, x + 70f * s, cy + 12f * s)
            quadraticTo(x + 56f * s, cy + 2f * s, x + 36f * s, cy + 4f * s)
            close()
        }
        drawPath(claw, accent); if (sw > 0f) drawPath(claw, outline, style = Stroke(1.8f * s))
    }
}

private fun DrawScope.drawPachycephalosaurus(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    drawTheropodBase(x, groundY, s, body, shade, belly, outline, sw, alpha, t, legSwing, snoutLen = 32f)
    // Thick glowing battering-ram DOME skull!
    drawOval(accent, Offset(x + 19f * s, groundY - 90f * s), Size(32f * s, 20f * s))
    if (sw > 0f) drawOval(outline, Offset(x + 19f * s, groundY - 90f * s), Size(32f * s, 20f * s), style = Stroke(2.2f * s))
    drawCircle(Color.White.copy(alpha = 0.45f * alpha), 4f * s, Offset(x + 38f * s, groundY - 82f * s))
}

private fun DrawScope.drawAllosaurus(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    drawTheropodBase(x, groundY, s, body, shade, belly, outline, sw, alpha, t, legSwing, snoutLen = 40f)
    // Sleek twin brow crests!
    val crest = Path().apply {
        moveTo(x + 32f * s, groundY - 76f * s)
        lineTo(x + 26f * s, groundY - 90f * s)
        lineTo(x + 44f * s, groundY - 76f * s)
        close()
    }
    drawPath(crest, accent); if (sw > 0f) drawPath(crest, outline, style = Stroke(2f * s))
}

private fun DrawScope.drawDilophosaurus(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    val frillPulse = 1f + sin(t * 9f).toFloat() * 0.14f
    // Glowing flared venom neck frill
    drawOval(accent, Offset(x + 12f * s, groundY - 76f * s), Size(24f * s * frillPulse, 30f * s))
    if (sw > 0f) drawOval(outline, Offset(x + 12f * s, groundY - 76f * s), Size(24f * s * frillPulse, 30f * s), style = Stroke(2f * s))
    drawTheropodBase(x, groundY, s, body, shade, belly, outline, sw, alpha, t, legSwing, snoutLen = 36f)
    // Twin head crests
    val crest = Path().apply {
        moveTo(x + 26f * s, groundY - 78f * s)
        quadraticTo(x + 36f * s, groundY - 94f * s, x + 50f * s, groundY - 78f * s)
        close()
    }
    drawPath(crest, accent); if (sw > 0f) drawPath(crest, outline, style = Stroke(2f * s))
}

private fun DrawScope.drawDimetrodon(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    // Broad sun-sail fin along back
    val sail = Path().apply {
        moveTo(x - 4f * s, groundY - 34f * s)
        quadraticTo(x + 20f * s, groundY - 88f * s, x + 44f * s, groundY - 36f * s)
        close()
    }
    drawPath(sail, accent)
    if (sw > 0f) {
        drawPath(sail, outline, style = Stroke(sw))
        for (i in 1..4) {
            val rx = x + (4f + i * 7f) * s
            drawLine(shade, Offset(rx, groundY - 36f * s), Offset(rx + 2f * s, groundY - 64f * s), 2f * s)
        }
    }
    val tail = Path().apply {
        moveTo(x + 2f * s, groundY - 28f * s)
        lineTo(x - 28f * s, groundY - 22f * s + sin(t * 10f).toFloat() * 3f * s)
        lineTo(x + 4f * s, groundY - 14f * s)
        close()
    }
    drawPath(tail, shade); if (sw > 0f) drawPath(tail, outline, style = Stroke(sw))
    drawRoundRect(shade, Offset(x + (4f - legSwing * 0.4f) * s, groundY - 18f * s), Size(14f * s, 18f * s), CornerRadius(4f * s))
    drawRoundRect(body, Offset(x + (28f + legSwing * 0.4f) * s, groundY - 18f * s), Size(14f * s, 18f * s), CornerRadius(4f * s))
    drawOval(body, Offset(x - 6f * s, groundY - 40f * s), Size(54f * s, 26f * s))
    drawOval(belly, Offset(x + 6f * s, groundY - 24f * s), Size(32f * s, 10f * s))
    if (sw > 0f) drawOval(outline, Offset(x - 6f * s, groundY - 40f * s), Size(54f * s, 26f * s), style = Stroke(sw))
    drawRoundRect(body, Offset(x + 40f * s, groundY - 44f * s), Size(30f * s, 22f * s), CornerRadius(7f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 40f * s, groundY - 44f * s), Size(30f * s, 22f * s), CornerRadius(7f * s), style = Stroke(sw))
    drawFace(x + 58f * s, groundY - 35f * s, s, outline, alpha, x + 50f * s, x + 70f * s, groundY - 27f * s)
}

private fun DrawScope.drawKentrosaurus(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    drawStegosaurus(x, groundY, s, body, shade, belly, accent, outline, sw, alpha, t, legSwing)
    // Shoulder spike + sharp tail spines
    val shoulder = Path().apply {
        moveTo(x + 34f * s, groundY - 36f * s); lineTo(x + 54f * s, groundY - 56f * s); lineTo(x + 42f * s, groundY - 28f * s); close()
    }
    drawPath(shoulder, BrightGold)
    if (sw > 0f) drawPath(shoulder, outline, style = Stroke(1.8f * s))
}

private fun DrawScope.drawGiganotosaurus(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    // Tall massive alpha predator with dorsal ridge spikes
    for (i in 0 until 4) {
        val sx = x + 6f * s
        val sy = groundY - (56f - i * 8f) * s
        val sp = Path().apply { moveTo(sx, sy); lineTo(sx - 9f * s, sy - 5f * s); lineTo(sx, sy - 9f * s); close() }
        drawPath(sp, accent)
    }
    drawTheropodBase(x, groundY, s * 1.06f, body, shade, belly, outline, sw, alpha, t, legSwing, snoutLen = 44f)
    // Chin ridge & golden brow crest
    val brow = Path().apply {
        moveTo(x + 28f * s, groundY - 82f * s); lineTo(x + 44f * s, groundY - 90f * s); lineTo(x + 52f * s, groundY - 82f * s); close()
    }
    drawPath(brow, accent); if (sw > 0f) drawPath(brow, outline, style = Stroke(2f * s))
}

private fun DrawScope.drawWinterCeratops(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    drawTriceratops(x, groundY, s, body, shade, belly, accent, outline, sw, alpha, t, legSwing)
    // Festive reindeer antlers + glowing red nose + green bell collar!
    drawLine(Color(0xFFFFD84D), Offset(x + 42f * s, groundY - 62f * s), Offset(x + 36f * s, groundY - 88f * s), 3.2f * s, StrokeCap.Round)
    drawLine(Color(0xFFFFD84D), Offset(x + 38f * s, groundY - 76f * s), Offset(x + 28f * s, groundY - 84f * s), 2.5f * s, StrokeCap.Round)
    drawLine(Color(0xFFFFD84D), Offset(x + 37f * s, groundY - 82f * s), Offset(x + 46f * s, groundY - 88f * s), 2.5f * s, StrokeCap.Round)
    drawCircle(Color(0xFFFF3855), 5f * s, Offset(x + 67f * s, groundY - 46f * s))
    drawCircle(Color(0xFF2CE58B), 4.5f * s, Offset(x + 34f * s, groundY - 30f * s))
}

private fun DrawScope.drawFrostRex(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float,
) {
    drawTheropodBase(x, groundY, s * 1.04f, body, shade, belly, outline, sw, alpha, t, legSwing, snoutLen = 38f)
    // Ice crystal dorsal spines & festive red scarf!
    for (i in 0 until 3) {
        val sy = groundY - (56f - i * 9f) * s
        val sp = Path().apply { moveTo(x + 7f * s, sy); lineTo(x - 4f * s, sy - 6f * s); lineTo(x + 7f * s, sy - 11f * s); close() }
        drawPath(sp, Color(0xFFE0FCFF))
    }
    drawRoundRect(Color(0xFFFF3855), Offset(x + 16f * s, groundY - 56f * s), Size(28f * s, 7f * s), CornerRadius(3f * s))
}

private fun DrawScope.drawTheropodBase(
    x: Float, groundY: Float, s: Float,
    body: Color, shade: Color, belly: Color, outline: Color,
    sw: Float, alpha: Float, t: Float, legSwing: Float, snoutLen: Float,
) {
    drawRoundRect(shade, Offset(x + (16f - legSwing * 0.6f) * s, groundY - 24f * s), Size(13f * s, 24f * s), CornerRadius(4f * s))
    val tail = Path().apply {
        moveTo(x + 10f * s, groundY - 42f * s)
        lineTo(x - 24f * s, groundY - 48f * s + sin(t * 12f).toFloat() * 4f * s)
        lineTo(x + 12f * s, groundY - 24f * s)
        close()
    }
    drawPath(tail, shade); if (sw > 0f) drawPath(tail, outline, style = Stroke(sw))

    drawRoundRect(body, Offset(x + 6f * s, groundY - 56f * s), Size(38f * s, 36f * s), CornerRadius(11f * s))
    drawRoundRect(belly, Offset(x + 22f * s, groundY - 46f * s), Size(19f * s, 22f * s), CornerRadius(8f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 6f * s, groundY - 56f * s), Size(38f * s, 36f * s), CornerRadius(11f * s), style = Stroke(sw))

    drawRoundRect(body, Offset(x + (24f + legSwing * 0.7f) * s, groundY - 24f * s), Size(14f * s, 24f * s), CornerRadius(4f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + (24f + legSwing * 0.7f) * s, groundY - 24f * s), Size(14f * s, 24f * s), CornerRadius(4f * s), style = Stroke(sw * 0.85f))

    drawRoundRect(body, Offset(x + 18f * s, groundY - 78f * s), Size(snoutLen * s, 26f * s), CornerRadius(9f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 18f * s, groundY - 78f * s), Size(snoutLen * s, 26f * s), CornerRadius(9f * s), style = Stroke(sw))
    drawFace(x + 42f * s, groundY - 68f * s, s, outline, alpha, x + 34f * s, x + (18f + snoutLen) * s, groundY - 58f * s)
}

private fun DrawScope.drawFace(
    eyeX: Float, eyeY: Float, s: Float, outline: Color, alpha: Float,
    jawStart: Float, jawEnd: Float, jawY: Float,
) {
    drawLine(outline, Offset(jawStart, jawY), Offset(jawEnd, jawY), 2.4f * s)
    drawCircle(Color.White.copy(alpha = alpha), 5.2f * s, Offset(eyeX, eyeY))
    drawCircle(outline, 2.3f * s, Offset(eyeX + 1.8f * s, eyeY))
}

private fun DrawScope.drawDuckingDino(
    x: Float, groundY: Float, s: Float, shape: DinoBodyShape,
    body: Color, shade: Color, belly: Color, accent: Color, outline: Color,
    sw: Float, alpha: Float, t: Float,
) {
    val corner = if (shape == DinoBodyShape.DRAKOBLOXXER) 2f * s else 10f * s
    val tail = Path().apply {
        moveTo(x + 12f * s, groundY - 18f * s)
        lineTo(x - 24f * s, groundY - 24f * s + sin(t * 14f).toFloat() * 2f * s)
        lineTo(x + 10f * s, groundY - 8f * s)
        close()
    }
    drawPath(tail, shade); if (sw > 0f) drawPath(tail, outline, style = Stroke(sw))

    drawRoundRect(body, Offset(x + 4f * s, groundY - 34f * s), Size(52f * s, 26f * s), CornerRadius(corner))
    drawRoundRect(belly, Offset(x + 14f * s, groundY - 18f * s), Size(32f * s, 8f * s), CornerRadius(4f * s))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 4f * s, groundY - 34f * s), Size(52f * s, 26f * s), CornerRadius(corner), style = Stroke(sw))

    if (shape == DinoBodyShape.SPINOSAURUS && sw > 0f) {
        val sail = Path().apply {
            moveTo(x + 8f * s, groundY - 34f * s); lineTo(x + 22f * s, groundY - 48f * s); lineTo(x + 40f * s, groundY - 34f * s); close()
        }
        drawPath(sail, accent); drawPath(sail, outline, style = Stroke(2f * s))
    } else if (shape == DinoBodyShape.STEGOSAURUS || shape == DinoBodyShape.DRAKOBLOXXER) {
        for (i in 0 until 4) {
            val sx = x + (10f + i * 10f) * s
            val sp = Path().apply { moveTo(sx, groundY - 34f * s); lineTo(sx + 5f * s, groundY - 46f * s); lineTo(sx + 10f * s, groundY - 34f * s); close() }
            drawPath(sp, accent); if (sw > 0f) drawPath(sp, outline, style = Stroke(1.8f * s))
        }
    }

    drawRoundRect(body, Offset(x + 42f * s, groundY - 37f * s), Size(34f * s, 24f * s), CornerRadius(corner))
    if (sw > 0f) drawRoundRect(outline, Offset(x + 42f * s, groundY - 37f * s), Size(34f * s, 24f * s), CornerRadius(corner), style = Stroke(sw))
    if (shape == DinoBodyShape.DRAKOBLOXXER) {
        drawRect(Color(0xFFFFF59D).copy(alpha = alpha), Offset(x + 56f * s, groundY - 30f * s), Size(12f * s, 5f * s))
        drawRect(Color.Black.copy(alpha = alpha), Offset(x + 62f * s, groundY - 29f * s), Size(4f * s, 3f * s))
    } else {
        drawCircle(Color.White.copy(alpha = alpha), 4.8f * s, Offset(x + 62f * s, groundY - 27f * s))
        drawCircle(outline, 2.2f * s, Offset(x + 63.5f * s, groundY - 27f * s))
    }
    drawRoundRect(shade, Offset(x + 14f * s, groundY - 10f * s), Size(18f * s, 10f * s), CornerRadius(2f * s))
    drawRoundRect(shade, Offset(x + 36f * s, groundY - 10f * s), Size(18f * s, 10f * s), CornerRadius(2f * s))
}
