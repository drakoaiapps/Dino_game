package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val InkOutline = Color(0xFF1A1026)
private val WarmAmber = Color(0xFFFFB830)
private val BrightGold = Color(0xFFFFDF73)
private val SolarOrange = Color(0xFFFF6B2B)
private val LavaRed = Color(0xFFFF4663)
private val DinoGreen = Color(0xFF2CE58B)
private val CyanEnergy = Color(0xFF2CE6FF)
private val BarkDark = Color(0xFF4B2E1E)
private val BarkLight = Color(0xFF7B4D31)
private val CanopyDark = Color(0xFF165B3A)
private val CanopyMid = Color(0xFF248C55)
private val CanopyBright = Color(0xFF43C972)

@Composable
fun GameCanvas(
    engine: GameEngine,
    frameTick: Long,
    modifier: Modifier = Modifier,
) {
    val textPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val strokePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            style = Paint.Style.STROKE
            strokeWidth = 7f
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (frameTick < 0L) return@Canvas

        val w = size.width
        val h = size.height
        val scale = min(w / 1000f, h / 430f)
        val groundPxY = h * 0.80f
        val biome = engine.biome
        val scroll = engine.worldScroll
        val shakeX = if (engine.shakeIntensity > 0.2f) (sin(engine.runAnimTime * 91f) * engine.shakeIntensity) else 0f
        val shakeY = if (engine.shakeIntensity > 0.2f) (cos(engine.runAnimTime * 77f) * engine.shakeIntensity * 0.7f) else 0f

        withTransform({ translate(shakeX, shakeY) }) {
            // 1. Rich Prehistoric Sky Gradient
            drawRect(
                brush = Brush.verticalGradient(
                    0f to biome.skyTop,
                    0.55f to biome.skyMid,
                    1f to biome.skyBottom,
                ),
                size = size,
            )

            // 2. Twinkling Sky Stars
            for (i in 0 until 28) {
                val sx = ((i * 197f - scroll * 0.03f) % w + w) % w
                val sy = ((i * 83f) % (groundPxY * 0.56f))
                val twinkle = 0.35f + 0.65f * abs(sin(engine.runAnimTime * 2.2f + i))
                drawCircle(
                    color = Color(0xFFFFF6DC).copy(alpha = twinkle * 0.65f),
                    radius = (if (i % 5 == 0) 2.8f else 1.5f) * scale.coerceAtLeast(0.7f),
                    center = Offset(sx, sy),
                )
            }

            // 3. Glowing Sun / Eclipse
            val sunCenter = Offset(w * 0.78f, groundPxY * 0.28f)
            val sunR = min(w, h) * 0.115f
            drawCircle(color = biome.sunColor.copy(alpha = 0.18f), radius = sunR * 1.9f, center = sunCenter)
            drawCircle(color = biome.sunColor.copy(alpha = 0.34f), radius = sunR * 1.38f, center = sunCenter)
            drawCircle(color = biome.sunColor, radius = sunR, center = sunCenter)
            if (engine.activeEvent == WorldEventType.INK_ECLIPSE) {
                drawCircle(color = Color(0xFF140A2B), radius = sunR * 0.86f, center = sunCenter)
                drawCircle(
                    color = WarmAmber.copy(alpha = 0.85f),
                    radius = sunR * 0.90f,
                    center = sunCenter,
                    style = Stroke(4f * scale),
                )
            }

            // 4. Soft Layered Clouds
            val cloudColor = Color(0xFFFFF4E0).copy(alpha = 0.18f)
            for (i in 0 until 6) {
                val cx = ((i * 260f - scroll * 0.09f) % (w + 260f) + (w + 260f)) % (w + 260f) - 130f
                val cy = groundPxY * (0.14f + (i % 3) * 0.13f)
                val cloudW = (84f + (i % 2) * 34f) * scale
                drawRoundRect(cloudColor, Offset(cx, cy), Size(cloudW, 18f * scale), CornerRadius(10f * scale))
                drawRoundRect(cloudColor, Offset(cx + cloudW * 0.22f, cy - 9f * scale), Size(cloudW * 0.5f, 14f * scale), CornerRadius(8f * scale))
            }

            // 5. Parallax Prehistoric Mountains
            drawMountainLayer(w, groundPxY, scroll * 0.16f, biome.farMountain, h * 0.28f, w * 0.18f)
            drawMountainLayer(w, groundPxY, scroll * 0.34f, biome.nearMountain, h * 0.16f, w * 0.13f)

            // 6. Ground Plane
            drawRect(biome.groundBody, Offset(-20f, groundPxY), Size(w + 40f, h - groundPxY + 40f))
            drawLine(biome.groundTop, Offset(-20f, groundPxY), Offset(w + 20f, groundPxY), 5.5f * scale)
            drawLine(
                biome.groundAccent.copy(alpha = 0.55f),
                Offset(-20f, groundPxY + 10f * scale),
                Offset(w + 20f, groundPxY + 10f * scale),
                2f * scale,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f * scale, 14f * scale), scroll % (32f * scale)),
            )
            for (i in 0 until 24) {
                val gx = ((i * 82f - scroll) % w + w) % w
                val gy = groundPxY + (20f + (i % 4) * 16f) * scale
                drawRoundRect(biome.groundAccent.copy(alpha = if (i % 2 == 0) 0.28f else 0.15f), Offset(gx, gy), Size((14f + (i % 3) * 16f) * scale, 3.8f * scale), CornerRadius(2f * scale))
            }

            // 7. Kinetic Wind/Speed Lines
            if (engine.isOverdrive || engine.dashTimer > 0f || engine.activeEvent == WorldEventType.GALE_STORM || engine.activeEvent == WorldEventType.SANDSTORM_ROCKS) {
                val lineCol = when {
                    engine.activeEvent == WorldEventType.SANDSTORM_ROCKS -> Color(0xFFFFD885).copy(alpha = 0.34f)
                    engine.activeEvent == WorldEventType.GALE_STORM -> CyanEnergy.copy(alpha = 0.28f)
                    engine.isOverdrive -> WarmAmber.copy(alpha = 0.42f)
                    else -> CyanEnergy.copy(alpha = 0.55f)
                }
                for (i in 0 until 14) {
                    val ly = ((i * 61f + engine.runAnimTime * 110f) % groundPxY)
                    val lx = w - (((scroll * 2.7f + i * 195f) % (w + 260f)))
                    drawLine(
                        color = lineCol,
                        start = Offset(lx, ly),
                        end = Offset(lx + (95f + (i % 3) * 35f) * scale, ly),
                        strokeWidth = (if (i % 3 == 0) 3.4f else 1.8f) * scale,
                        cap = StrokeCap.Round,
                    )
                }
            }

            // 8. Shockwaves
            engine.shockwaves.forEach { sw ->
                val alpha = (sw.life / sw.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = sw.color.copy(alpha = alpha * 0.9f),
                    radius = sw.radius * scale,
                    center = Offset(sw.x * scale, groundPxY - sw.y * scale),
                    style = Stroke(width = (7f * alpha + 1.8f) * scale),
                )
            }

            // 9. Dash Afterimages
            engine.afterimages.forEach { ai ->
                drawDinoSprite(
                    x = ai.x * scale,
                    groundY = groundPxY - ai.y * scale,
                    scale = scale,
                    skin = engine.skin,
                    animTime = engine.runAnimTime,
                    ducking = ai.ducking,
                    airborne = ai.y > 4f,
                    squashX = 1.15f,
                    squashY = if (ai.ducking) 0.72f else 0.9f,
                    alpha = ai.alpha * 0.48f,
                    silhouetteColor = ai.color,
                    outlineColor = Color.Transparent,
                    overdrive = false,
                    shield = false,
                    crown = false,
                )
            }

            // 10. Ground-layer obstacles first
            engine.obstacles.filter {
                it.kind == ObstacleKind.TAR_PIT || it.kind == ObstacleKind.GROUND_CRACK || it.kind == ObstacleKind.SHELTER_ARCH
            }.forEach { obs ->
                drawObstacle(obs, groundPxY, scale, engine.runAnimTime, engine.isSheltered)
            }

            // 11. Pickups
            engine.pickups.forEach { pk ->
                val px = pk.x * scale
                val bob = sin(pk.bobPhase).toFloat() * 6f * scale
                val py = groundPxY - pk.y * scale + bob
                when (pk.kind) {
                    PickupKind.HEART -> drawHeartShape(px, py, 14f * scale)
                    PickupKind.BIG_AMBER -> drawAmberDiamond(px, py, 17f * scale, doubleRing = true)
                    PickupKind.AMBER -> drawAmberDiamond(px, py, 11f * scale, doubleRing = false)
                }
            }

            // 12. Foreground obstacles (including Giant Ancient Tree Wall & Horizontal Storm Rocks)
            engine.obstacles.filter {
                it.kind != ObstacleKind.TAR_PIT && it.kind != ObstacleKind.GROUND_CRACK && it.kind != ObstacleKind.SHELTER_ARCH
            }.forEach { obs ->
                drawObstacle(obs, groundPxY, scale, engine.runAnimTime, false)
            }

            // 13. Boss!
            engine.boss?.let { boss ->
                drawBoss(boss, groundPxY, scale)
            }

            // 14. Dino Hero + subtle Dash Readiness Halo
            val flashAlpha = if (engine.invulnTimer > 0f && engine.dashTimer <= 0f) {
                if ((engine.runAnimTime * 20f).toInt() % 2 == 0) 0.42f else 1f
            } else 1f
            val dinoAlpha = if (engine.ghostTimer > 0f) 0.48f else flashAlpha
            val hasCrown = (engine.hud.value.activeCards[CardId.REX_SOVEREIGNTY] ?: 0) > 0
            val dashReady = engine.dashCooldownTimer <= 0.02f && engine.dashTimer <= 0f
            if (dashReady && engine.phase == GamePhase.PLAYING) {
                val pulse = 0.25f + 0.15f * sin(engine.runAnimTime * 8f).toFloat()
                drawOval(
                    CyanEnergy.copy(alpha = pulse),
                    Offset((engine.dinoX - 2f) * scale, groundPxY - 6f * scale),
                    Size((if (engine.isDucking) 78f else 62f) * scale, 12f * scale),
                )
            }

            drawDinoSprite(
                x = engine.dinoX * scale,
                groundY = groundPxY - engine.dinoY * scale,
                scale = scale,
                skin = engine.skin,
                animTime = engine.runAnimTime,
                ducking = engine.isDucking,
                airborne = engine.dinoY > 4f,
                squashX = engine.squashX,
                squashY = engine.squashY,
                alpha = dinoAlpha,
                silhouetteColor = null,
                outlineColor = InkOutline,
                overdrive = engine.isOverdrive,
                shield = engine.shieldReady,
                crown = hasCrown,
            )

            // Orbiting Bone Turret skull if card equipped
            if ((engine.hud.value.activeCards[CardId.BONE_TURRET] ?: 0) > 0) {
                val tx = (engine.dinoX + 22f + cos(engine.runAnimTime * 3.5f).toFloat() * 14f) * scale
                val ty = groundPxY - (engine.dinoY + 98f + sin(engine.runAnimTime * 4.5f).toFloat() * 8f) * scale
                drawCircle(Color(0xFFF5E6C8), 10f * scale, Offset(tx, ty))
                drawCircle(InkOutline, 10f * scale, Offset(tx, ty), style = Stroke(2.4f * scale))
                drawCircle(CyanEnergy, 2.8f * scale, Offset(tx + 3f * scale, ty - 1f * scale))
            }

            // 15. Projectiles
            engine.projectiles.forEach { p ->
                drawProjectile(p, groundPxY, scale, engine.runAnimTime)
            }

            // 16. Colorful Particles
            engine.particles.forEach { pt ->
                val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = pt.color.copy(alpha = alpha * 0.92f),
                    radius = pt.size * scale * (0.35f + 0.65f * alpha),
                    center = Offset(pt.x * scale, groundPxY - pt.y * scale),
                )
            }

            // 17. Crisp Outlined Comic Floating Popups
            engine.floatingTexts.forEach { ft ->
                val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
                val fontSize = 22f * scale * ft.scale
                val tx = ft.x * scale
                val ty = groundPxY - ft.y * scale
                textPaint.textSize = fontSize
                strokePaint.textSize = fontSize
                strokePaint.strokeWidth = 6.5f * scale
                strokePaint.color = InkOutline.copy(alpha = alpha).toArgb()
                textPaint.color = ft.color.copy(alpha = alpha).toArgb()
                drawContext.canvas.nativeCanvas.drawText(ft.text, tx, ty, strokePaint)
                drawContext.canvas.nativeCanvas.drawText(ft.text, tx, ty, textPaint)
            }
        }

        if (engine.screenFlashAlpha > 0.01f) {
            drawRect(color = engine.screenFlashColor.copy(alpha = engine.screenFlashAlpha * 0.55f), size = size)
        }
    }
}

@Composable
fun DinoPreviewCanvas(
    skin: DinoSkin,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val groundY = size.height * 0.85f
        val scale = (size.width / 120f).coerceAtLeast(0.65f)
        drawLine(skin.accent.copy(alpha = 0.55f), Offset(size.width * 0.14f, groundY), Offset(size.width * 0.86f, groundY), 3f, StrokeCap.Round)
        drawDinoSprite(
            x = size.width * 0.25f,
            groundY = groundY,
            scale = scale,
            skin = skin,
            animTime = 0.35f,
            ducking = false,
            airborne = false,
            squashX = 1f,
            squashY = 1f,
            alpha = 1f,
            silhouetteColor = null,
            outlineColor = InkOutline,
            overdrive = false,
            shield = skin.starterCard == CardId.OBSIDIAN_SHIELD,
            crown = skin.id == DinoSkinId.ASTRO,
        )
    }
}

private fun DrawScope.drawMountainLayer(
    width: Float,
    groundY: Float,
    offset: Float,
    color: Color,
    peakHeight: Float,
    segmentWidth: Float,
) {
    val path = Path()
    val count = (width / segmentWidth).toInt() + 4
    val shift = offset % segmentWidth
    path.moveTo(-segmentWidth, groundY + 10f)
    for (i in 0..count) {
        val x = i * segmentWidth - shift - segmentWidth
        val seed = ((i + (offset / segmentWidth).toInt()) * 37) and 15
        val h = peakHeight * (0.42f + (seed / 15f) * 0.65f)
        path.lineTo(x + segmentWidth * 0.5f, groundY - h)
        path.lineTo(x + segmentWidth, groundY - h * 0.22f)
    }
    path.lineTo(width + segmentWidth, groundY + 10f)
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawDinoSprite(
    x: Float,
    groundY: Float,
    scale: Float,
    skin: DinoSkin,
    animTime: Float,
    ducking: Boolean,
    airborne: Boolean,
    squashX: Float,
    squashY: Float,
    alpha: Float,
    silhouetteColor: Color?,
    outlineColor: Color,
    overdrive: Boolean,
    shield: Boolean,
    crown: Boolean,
) {
    val outline = outlineColor.copy(alpha = alpha)
    val bodyColor = (silhouetteColor ?: skin.primary).copy(alpha = alpha)
    val shadeColor = (silhouetteColor ?: skin.secondary).copy(alpha = alpha)
    val bellyColor = (silhouetteColor ?: skin.belly).copy(alpha = alpha)
    val spineColor = (silhouetteColor ?: skin.accent).copy(alpha = alpha)
    val corner = if (skin.isBlockyDrako) 2f * scale else 11f * scale
    val strokeW = if (silhouetteColor == null) 3.1f * scale else 0f

    if (silhouetteColor == null) {
        drawOval(Color.Black.copy(alpha = 0.26f), Offset(x + 4f * scale, groundY - 3f * scale), Size((if (ducking) 72f else 54f) * scale, 8f * scale))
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
            val tail = Path().apply {
                moveTo(x + 12f * scale, groundY - 18f * scale)
                lineTo(x - 24f * scale, groundY - 24f * scale)
                lineTo(x + 10f * scale, groundY - 8f * scale)
                close()
            }
            drawPath(tail, shadeColor)
            if (strokeW > 0f) drawPath(tail, outline, style = Stroke(strokeW))
            drawRoundRect(bodyColor, Offset(x + 4f * scale, groundY - 34f * scale), Size(52f * scale, 26f * scale), CornerRadius(corner))
            if (strokeW > 0f) drawRoundRect(outline, Offset(x + 4f * scale, groundY - 34f * scale), Size(52f * scale, 26f * scale), CornerRadius(corner), style = Stroke(strokeW))

            // Electric Sail on Spinosaurus ducking
            if (skin.hasSail && silhouetteColor == null) {
                val sail = Path().apply {
                    moveTo(x + 8f * scale, groundY - 34f * scale)
                    lineTo(x + 22f * scale, groundY - 49f * scale)
                    lineTo(x + 36f * scale, groundY - 45f * scale)
                    lineTo(x + 44f * scale, groundY - 34f * scale)
                    close()
                }
                drawPath(sail, spineColor)
                drawPath(sail, outline, style = Stroke(2.2f * scale))
            }

            drawRoundRect(bodyColor, Offset(x + 42f * scale, groundY - 37f * scale), Size(34f * scale, 24f * scale), CornerRadius(corner))
            if (strokeW > 0f) drawRoundRect(outline, Offset(x + 42f * scale, groundY - 37f * scale), Size(34f * scale, 24f * scale), CornerRadius(corner), style = Stroke(strokeW))

            val spikeCount = if (skin.hasPlates) 4 else if (skin.isBlockyDrako) 4 else 3
            if (!skin.hasSail) {
                for (i in 0 until spikeCount) {
                    val sx = x + (10f + i * 9f) * scale
                    val sp = Path().apply {
                        moveTo(sx, groundY - 34f * scale)
                        lineTo(sx + 5f * scale, groundY - (if (skin.hasPlates) 48f else if (skin.isBlockyDrako) 46f else 43f) * scale)
                        lineTo(sx + 10f * scale, groundY - 34f * scale)
                        close()
                    }
                    drawPath(sp, spineColor)
                    if (strokeW > 0f) drawPath(sp, outline, style = Stroke(1.8f * scale))
                }
            }
            if (skin.isBlockyDrako) {
                drawRect(Color(0xFFFF3D5E).copy(alpha = alpha), Offset(x + 56f * scale, groundY - 30f * scale), Size(14f * scale, 5f * scale))
            } else {
                drawCircle(Color.White.copy(alpha = alpha), 5f * scale, Offset(x + 62f * scale, groundY - 27f * scale))
                drawCircle(InkOutline.copy(alpha = alpha), 2.3f * scale, Offset(x + 63.5f * scale, groundY - 27f * scale))
            }
            drawRoundRect(shadeColor, Offset(x + 14f * scale, groundY - 10f * scale), Size(18f * scale, 10f * scale), CornerRadius(2f * scale))
            drawRoundRect(shadeColor, Offset(x + 36f * scale, groundY - 10f * scale), Size(18f * scale, 10f * scale), CornerRadius(2f * scale))
        } else {
            drawRoundRect(shadeColor, Offset(x + (16f - legSwing * 0.6f) * scale, groundY - 24f * scale), Size(13f * scale, 24f * scale), CornerRadius(if (skin.isBlockyDrako) 1f else 4f * scale))
            val tail = Path().apply {
                moveTo(x + 10f * scale, groundY - 42f * scale)
                lineTo(x - (if (skin.isBlockyDrako) 28f else 22f) * scale, groundY - 49f * scale + sin(animTime * 12f).toFloat() * 4f * scale)
                lineTo(x + 12f * scale, groundY - 24f * scale)
                close()
            }
            drawPath(tail, shadeColor)
            if (strokeW > 0f) drawPath(tail, outline, style = Stroke(strokeW))

            // Spinosaurus electric sail fin behind torso!
            if (skin.hasSail && silhouetteColor == null) {
                val sail = Path().apply {
                    moveTo(x + 2f * scale, groundY - 42f * scale)
                    lineTo(x - 12f * scale, groundY - 62f * scale)
                    lineTo(x + 4f * scale, groundY - 76f * scale)
                    lineTo(x + 18f * scale, groundY - 60f * scale)
                    lineTo(x + 16f * scale, groundY - 38f * scale)
                    close()
                }
                drawPath(sail, spineColor)
                drawPath(sail, outline, style = Stroke(2.4f * scale))
            }

            // Torso
            drawRoundRect(bodyColor, Offset(x + 6f * scale, groundY - 56f * scale), Size(38f * scale, 36f * scale), CornerRadius(corner))
            drawRoundRect(bellyColor, Offset(x + 22f * scale, groundY - 46f * scale), Size(19f * scale, 22f * scale), CornerRadius(if (skin.isBlockyDrako) 2f else 8f * scale))
            if (strokeW > 0f) drawRoundRect(outline, Offset(x + 6f * scale, groundY - 56f * scale), Size(38f * scale, 36f * scale), CornerRadius(corner), style = Stroke(strokeW))

            // Front leg
            drawRoundRect(bodyColor, Offset(x + (24f + legSwing * 0.7f) * scale, groundY - 24f * scale), Size(14f * scale, 24f * scale), CornerRadius(if (skin.isBlockyDrako) 1f else 4f * scale))
            if (strokeW > 0f) drawRoundRect(outline, Offset(x + (24f + legSwing * 0.7f) * scale, groundY - 24f * scale), Size(14f * scale, 24f * scale), CornerRadius(if (skin.isBlockyDrako) 1f else 4f * scale), style = Stroke(2.6f * scale))

            // Dorsal spikes or Stego diamond plates!
            if (skin.hasPlates) {
                for (i in 0 until 4) {
                    val sy = groundY - (56f - i * 10f) * scale
                    val plate = Path().apply {
                        moveTo(x + 7f * scale, sy)
                        lineTo(x - 10f * scale, sy - 6f * scale)
                        lineTo(x - 2f * scale, sy - 16f * scale)
                        lineTo(x + 9f * scale, sy - 10f * scale)
                        close()
                    }
                    drawPath(plate, spineColor)
                    if (strokeW > 0f) drawPath(plate, outline, style = Stroke(2f * scale))
                }
            } else if (!skin.hasSail) {
                val backCount = if (skin.isBlockyDrako) 4 else 3
                for (i in 0 until backCount) {
                    val sy = groundY - (54f - i * 9f) * scale
                    val sp = Path().apply {
                        moveTo(x + 7f * scale, sy)
                        lineTo(x - (if (skin.isBlockyDrako) 9f else 2f) * scale, sy - 6f * scale)
                        lineTo(x + 7f * scale, sy - 10f * scale)
                        close()
                    }
                    drawPath(sp, spineColor)
                    if (strokeW > 0f) drawPath(sp, outline, style = Stroke(1.8f * scale))
                }
            }

            // Head (longer snout for Spino, blocky for Drakobloxxer)
            val headW = if (skin.isBlockyDrako) 42f else if (skin.hasSail) 44f else 36f
            val headH = if (skin.isBlockyDrako) 30f else 28f
            drawRoundRect(bodyColor, Offset(x + 18f * scale, groundY - (50f + headH) * scale), Size(headW * scale, headH * scale), CornerRadius(corner))
            if (strokeW > 0f) drawRoundRect(outline, Offset(x + 18f * scale, groundY - (50f + headH) * scale), Size(headW * scale, headH * scale), CornerRadius(corner), style = Stroke(strokeW))

            // Tricera-Aço Frill + Twin Curved Horns!
            if (skin.hasHorns && silhouetteColor == null) {
                val frill = Path().apply {
                    moveTo(x + 18f * scale, groundY - 78f * scale)
                    lineTo(x + 4f * scale, groundY - 92f * scale)
                    lineTo(x + 10f * scale, groundY - 62f * scale)
                    lineTo(x + 20f * scale, groundY - 62f * scale)
                    close()
                }
                drawPath(frill, shadeColor)
                drawPath(frill, outline, style = Stroke(2.2f * scale))
                val horn1 = Path().apply {
                    moveTo(x + 36f * scale, groundY - 78f * scale)
                    lineTo(x + 56f * scale, groundY - 92f * scale)
                    lineTo(x + 45f * scale, groundY - 74f * scale)
                    close()
                }
                drawPath(horn1, spineColor)
                drawPath(horn1, outline, style = Stroke(2f * scale))
                val noseHorn = Path().apply {
                    moveTo(x + 48f * scale, groundY - 69f * scale)
                    lineTo(x + 60f * scale, groundY - 78f * scale)
                    lineTo(x + 54f * scale, groundY - 66f * scale)
                    close()
                }
                drawPath(noseHorn, BrightGold)
                drawPath(noseHorn, outline, style = Stroke(1.8f * scale))
            }

            // Drakobloxxer jagged crest horns
            if (skin.isBlockyDrako) {
                val horn = Path().apply {
                    moveTo(x + 26f * scale, groundY - 80f * scale)
                    lineTo(x + 18f * scale, groundY - 95f * scale)
                    lineTo(x + 36f * scale, groundY - 80f * scale)
                    close()
                }
                drawPath(horn, spineColor)
                if (strokeW > 0f) drawPath(horn, outline, style = Stroke(2f * scale))
            }

            drawLine(InkOutline.copy(alpha = alpha), Offset(x + 34f * scale, groundY - 58f * scale), Offset(x + (18f + headW) * scale, groundY - 58f * scale), 2.5f * scale)
            val teethCount = if (skin.isBlockyDrako) 3 else 1
            for (t in 0 until teethCount) {
                val tx = x + (42f + t * 6f) * scale
                val tooth = Path().apply {
                    moveTo(tx, groundY - 58f * scale)
                    lineTo(tx + 3f * scale, groundY - 52f * scale)
                    lineTo(tx + 6f * scale, groundY - 58f * scale)
                    close()
                }
                drawPath(tooth, Color.White.copy(alpha = alpha))
            }

            if (skin.isBlockyDrako) {
                drawRect(Color(0xFFFF3D5E).copy(alpha = alpha), Offset(x + 38f * scale, groundY - 72f * scale), Size(14f * scale, 6f * scale))
                drawRect(BrightGold.copy(alpha = alpha), Offset(x + 46f * scale, groundY - 71f * scale), Size(4f * scale, 4f * scale))
            } else {
                drawCircle(Color.White.copy(alpha = alpha), 5.6f * scale, Offset(x + 42f * scale, groundY - 68f * scale))
                drawCircle(InkOutline.copy(alpha = alpha), 2.5f * scale, Offset(x + 44f * scale, groundY - 68f * scale))
            }

            if (crown) {
                val cPath = Path().apply {
                    val cx = x + 27f * scale
                    val cy = groundY - 78f * scale
                    moveTo(cx, cy); lineTo(cx - 2f * scale, cy - 15f * scale); lineTo(cx + 8f * scale, cy - 8f * scale)
                    lineTo(cx + 13f * scale, cy - 18f * scale); lineTo(cx + 18f * scale, cy - 8f * scale); lineTo(cx + 25f * scale, cy - 15f * scale)
                    lineTo(cx + 22f * scale, cy); close()
                }
                drawPath(cPath, BrightGold)
                drawPath(cPath, outline, style = Stroke(2.4f * scale))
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

private fun DrawScope.drawObstacle(
    obs: Obstacle,
    groundY: Float,
    scale: Float,
    animTime: Float,
    playerSheltered: Boolean,
) {
    val ox = obs.x * scale
    val ow = obs.width * scale
    val oh = obs.height * scale
    val oyTop = groundY - (obs.y + obs.height) * scale

    when (obs.kind) {
        ObstacleKind.CACTUS_SMALL, ObstacleKind.CACTUS_TALL -> {
            val cactusGreen = Color(0xFF2FA358)
            val cactusLight = Color(0xFF5DE085)
            drawRoundRect(cactusGreen, Offset(ox + ow * 0.25f, oyTop), Size(ow * 0.5f, oh), CornerRadius(8f * scale))
            drawRoundRect(cactusGreen, Offset(ox, oyTop + oh * 0.28f), Size(ow * 0.34f, oh * 0.28f), CornerRadius(6f * scale))
            drawRoundRect(cactusGreen, Offset(ox + ow * 0.66f, oyTop + oh * 0.18f), Size(ow * 0.34f, oh * 0.32f), CornerRadius(6f * scale))
            drawRoundRect(InkOutline, Offset(ox + ow * 0.25f, oyTop), Size(ow * 0.5f, oh), CornerRadius(8f * scale), style = Stroke(2.4f * scale))
            drawLine(cactusLight, Offset(ox + ow * 0.44f, oyTop + 10f * scale), Offset(ox + ow * 0.44f, oyTop + oh * 0.72f), 2.8f * scale)
        }
        ObstacleKind.CRACKED_ROCK -> {
            val path = Path().apply {
                moveTo(ox, groundY); lineTo(ox + ow * 0.12f, oyTop + oh * 0.25f); lineTo(ox + ow * 0.52f, oyTop)
                lineTo(ox + ow * 0.9f, oyTop + oh * 0.28f); lineTo(ox + ow, groundY); close()
            }
            drawPath(path, Color(0xFF7D6B68))
            drawPath(path, InkOutline, style = Stroke(3.2f * scale))
            // Glowing amber crack indicating Dash/Slam breakable!
            drawLine(WarmAmber, Offset(ox + ow * 0.5f, oyTop + oh * 0.08f), Offset(ox + ow * 0.35f, oyTop + oh * 0.52f), 4f * scale)
            drawLine(WarmAmber, Offset(ox + ow * 0.35f, oyTop + oh * 0.52f), Offset(ox + ow * 0.68f, oyTop + oh * 0.78f), 4f * scale)
        }
        ObstacleKind.TREE_TRUNK -> {
            // MASSIVE IMPASSABLE WALL OF 3 TOWERING ANCIENT TREES — Must DASH through!
            val trunkOffsets = listOf(0.06f, 0.38f, 0.68f)
            val trunkWidths = listOf(0.24f, 0.28f, 0.24f)
            val canopyHeights = listOf(0.32f, 0.12f, 0.26f)

            // Back trunks
            for (i in listOf(0, 2, 1)) {
                val tx = ox + ow * trunkOffsets[i]
                val tw = ow * trunkWidths[i]
                val topY = oyTop + oh * canopyHeights[i]
                drawRect(if (i == 1) BarkDark else Color(0xFF3E2417), Offset(tx, topY), Size(tw, groundY - topY))
                drawRect(BarkLight, Offset(tx + tw * 0.2f, topY), Size(tw * 0.22f, groundY - topY))
                drawRect(InkOutline, Offset(tx, topY), Size(tw, groundY - topY), style = Stroke(2.4f * scale))
            }

            // Lush towering layered canopies forming an unmistakable forest wall
            drawCircle(CanopyDark, ow * 0.44f, Offset(ox + ow * 0.18f, oyTop + oh * 0.26f))
            drawCircle(CanopyDark, ow * 0.44f, Offset(ox + ow * 0.84f, oyTop + oh * 0.24f))
            drawCircle(CanopyMid, ow * 0.52f, Offset(ox + ow * 0.50f, oyTop + oh * 0.14f))
            drawCircle(CanopyBright, ow * 0.34f, Offset(ox + ow * 0.36f, oyTop + oh * 0.08f))
            drawCircle(CanopyBright, ow * 0.28f, Offset(ox + ow * 0.68f, oyTop + oh * 0.18f))

            // Glowing Amber Breakable Fracture Lines on the lower trunks!
            val crackY = groundY - 58f * scale
            drawLine(BrightGold, Offset(ox + ow * 0.18f, crackY - 26f * scale), Offset(ox + ow * 0.46f, crackY + 4f * scale), 4.2f * scale)
            drawLine(BrightGold, Offset(ox + ow * 0.46f, crackY + 4f * scale), Offset(ox + ow * 0.28f, crackY + 34f * scale), 4.2f * scale)
            drawLine(WarmAmber, Offset(ox + ow * 0.78f, crackY - 18f * scale), Offset(ox + ow * 0.54f, crackY + 12f * scale), 4.2f * scale)
            drawLine(WarmAmber, Offset(ox + ow * 0.54f, crackY + 12f * scale), Offset(ox + ow * 0.82f, crackY + 38f * scale), 4.2f * scale)

            // Pulsing cyan forward DASH >> indicator arrows right at dino height!
            val pulse = 0.65f + 0.35f * sin(animTime * 12f).toFloat()
            val arrowColor = CyanEnergy.copy(alpha = pulse)
            val ay = groundY - 46f * scale
            for (k in 0 until 2) {
                val ax = ox - (34f - k * 14f) * scale
                drawLine(arrowColor, Offset(ax - 7f * scale, ay - 9f * scale), Offset(ax + 4f * scale, ay), 4f * scale, StrokeCap.Round)
                drawLine(arrowColor, Offset(ax - 7f * scale, ay + 9f * scale), Offset(ax + 4f * scale, ay), 4f * scale, StrokeCap.Round)
            }
        }
        ObstacleKind.FALLING_LOG -> {
            drawRoundRect(BarkDark, Offset(ox, oyTop), Size(ow, oh * 0.78f), CornerRadius(6f * scale))
            drawRoundRect(InkOutline, Offset(ox, oyTop), Size(ow, oh * 0.78f), CornerRadius(6f * scale), style = Stroke(2.4f * scale))
            drawLine(BarkLight, Offset(ox + 8f * scale, oyTop + oh * 0.28f), Offset(ox + ow - 8f * scale, oyTop + oh * 0.28f), 2.8f * scale)
            drawLine(BarkLight, Offset(ox + 16f * scale, oyTop + oh * 0.56f), Offset(ox + ow - 16f * scale, oyTop + oh * 0.56f), 2.2f * scale)
            val cy = oyTop + oh + 7f * scale
            drawLine(WarmAmber, Offset(ox + ow * 0.4f, cy), Offset(ox + ow * 0.5f, cy + 9f * scale), 3.4f * scale, StrokeCap.Round)
            drawLine(WarmAmber, Offset(ox + ow * 0.6f, cy), Offset(ox + ow * 0.5f, cy + 9f * scale), 3.4f * scale, StrokeCap.Round)
        }
        ObstacleKind.SPIKE_ARCH -> {
            drawRect(Color(0xFF47374F), Offset(ox, oyTop), Size(ow, oh * 0.55f))
            drawRect(InkOutline, Offset(ox, oyTop), Size(ow, oh * 0.55f), style = Stroke(2.4f * scale))
            val teeth = 7
            val tw = ow / teeth
            for (i in 0 until teeth) {
                val tx = ox + i * tw
                val tooth = Path().apply {
                    moveTo(tx, oyTop + oh * 0.52f)
                    lineTo(tx + tw * 0.5f, oyTop + oh)
                    lineTo(tx + tw, oyTop + oh * 0.52f)
                    close()
                }
                drawPath(tooth, LavaRed)
                drawPath(tooth, InkOutline, style = Stroke(1.8f * scale))
            }
            drawLine(Color(0xFFB56BFF).copy(alpha = 0.4f), Offset(ox, oyTop), Offset(ox, oyTop - 90f * scale), 2f * scale)
            drawLine(Color(0xFFB56BFF).copy(alpha = 0.4f), Offset(ox + ow, oyTop), Offset(ox + ow, oyTop - 90f * scale), 2f * scale)
        }
        ObstacleKind.SHELTER_ARCH -> {
            val roofY = groundY - 94f * scale
            val roofH = 26f * scale
            drawRect(Color(0xFF6B5349).copy(alpha = 0.55f), Offset(ox + 4f * scale, roofY + roofH), Size(14f * scale, groundY - (roofY + roofH)))
            drawRect(Color(0xFF6B5349).copy(alpha = 0.55f), Offset(ox + ow - 18f * scale, roofY + roofH), Size(14f * scale, groundY - (roofY + roofH)))
            drawRect(
                (if (playerSheltered) DinoGreen else WarmAmber).copy(alpha = if (playerSheltered) 0.25f else 0.12f),
                Offset(ox + 18f * scale, roofY + roofH),
                Size(ow - 36f * scale, groundY - (roofY + roofH)),
            )
            drawRoundRect(Color(0xFF9C7B63), Offset(ox - 6f * scale, roofY), Size(ow + 12f * scale, roofH), CornerRadius(6f * scale))
            drawRoundRect(if (playerSheltered) DinoGreen else InkOutline, Offset(ox - 6f * scale, roofY), Size(ow + 12f * scale, roofH), CornerRadius(6f * scale), style = Stroke(3.2f * scale))
            val midX = ox + ow * 0.5f
            val arrowCol = if (playerSheltered) DinoGreen else BrightGold
            drawLine(arrowCol, Offset(midX - 10f * scale, roofY + 8f * scale), Offset(midX, roofY + 18f * scale), 3.4f * scale, StrokeCap.Round)
            drawLine(arrowCol, Offset(midX + 10f * scale, roofY + 8f * scale), Offset(midX, roofY + 18f * scale), 3.4f * scale, StrokeCap.Round)
        }
        ObstacleKind.TAR_PIT -> {
            drawRoundRect(Color(0xFF1F1629), Offset(ox, groundY - 6f * scale), Size(ow, 16f * scale), CornerRadius(10f * scale))
            for (i in 0 until 3) {
                val br = (4f + abs(sin(animTime * 6f + i * 2f)).toFloat() * 4f) * scale
                drawCircle(Color(0xFF9E6BFF), br, Offset(ox + ow * (0.25f + i * 0.26f), groundY + 1f * scale), style = Stroke(2.2f * scale))
            }
        }
        ObstacleKind.BOUNCY_MUSHROOM -> {
            drawRect(Color(0xFFF5E6C8), Offset(ox + ow * 0.34f, oyTop + oh * 0.45f), Size(ow * 0.32f, oh * 0.55f))
            drawRect(InkOutline, Offset(ox + ow * 0.34f, oyTop + oh * 0.45f), Size(ow * 0.32f, oh * 0.55f), style = Stroke(2.4f * scale))
            drawOval(Color(0xFFFF4677), Offset(ox, oyTop), Size(ow, oh * 0.62f))
            drawOval(InkOutline, Offset(ox, oyTop), Size(ow, oh * 0.62f), style = Stroke(2.4f * scale))
            drawCircle(Color(0xFFFFF4DC), 5.5f * scale, Offset(ox + ow * 0.28f, oyTop + oh * 0.28f))
            drawCircle(Color(0xFFFFF4DC), 4.5f * scale, Offset(ox + ow * 0.72f, oyTop + oh * 0.24f))
            drawCircle(Color(0xFFFFF4DC), 4f * scale, Offset(ox + ow * 0.5f, oyTop + oh * 0.4f))
        }
        ObstacleKind.GROUND_CRACK -> {
            val crack = Path().apply {
                moveTo(ox, groundY)
                lineTo(ox + ow * 0.25f, groundY + 34f * scale)
                lineTo(ox + ow * 0.52f, groundY + 18f * scale)
                lineTo(ox + ow * 0.78f, groundY + 38f * scale)
                lineTo(ox + ow, groundY)
                close()
            }
            drawPath(crack, Color(0xFF1A080D))
            drawPath(crack, SolarOrange, style = Stroke(3.6f * scale))
            drawLine(WarmAmber, Offset(ox + ow * 0.15f, groundY), Offset(ox + ow * 0.32f, groundY - 22f * scale), 3f * scale)
            drawLine(WarmAmber, Offset(ox + ow * 0.85f, groundY), Offset(ox + ow * 0.68f, groundY - 22f * scale), 3f * scale)
        }
        ObstacleKind.LOW_PTERO, ObstacleKind.HIGH_PTERO -> {
            val pColor = if (obs.kind == ObstacleKind.LOW_PTERO) Color(0xFFFF6B47) else Color(0xFF9C6BFF)
            val flap = sin(animTime * 16f + obs.animOffset).toFloat() * 14f * scale
            val wing = Path().apply {
                moveTo(ox + ow * 0.42f, oyTop + oh * 0.52f)
                lineTo(ox + ow * 0.12f, oyTop + flap)
                lineTo(ox + ow * 0.76f, oyTop + oh * 0.35f + flap * 0.5f)
                close()
            }
            drawPath(wing, pColor)
            drawPath(wing, InkOutline, style = Stroke(2.2f * scale))
            drawOval(pColor, Offset(ox + ow * 0.22f, oyTop + oh * 0.34f), Size(ow * 0.62f, oh * 0.42f))
            val beak = Path().apply {
                moveTo(ox + ow * 0.25f, oyTop + oh * 0.44f); lineTo(ox, oyTop + oh * 0.56f); lineTo(ox + ow * 0.26f, oyTop + oh * 0.66f); close()
            }
            drawPath(beak, BrightGold)
            drawCircle(Color.White, 4f * scale, Offset(ox + ow * 0.34f, oyTop + oh * 0.5f))
            drawCircle(InkOutline, 1.8f * scale, Offset(ox + ow * 0.33f, oyTop + oh * 0.5f))
            if (obs.kind == ObstacleKind.LOW_PTERO) {
                val hintY = oyTop + oh + 8f * scale
                drawLine(BrightGold, Offset(ox + ow * 0.38f, hintY), Offset(ox + ow * 0.5f, hintY + 8f * scale), 3f * scale, StrokeCap.Round)
                drawLine(BrightGold, Offset(ox + ow * 0.62f, hintY), Offset(ox + ow * 0.5f, hintY + 8f * scale), 3f * scale, StrokeCap.Round)
            }
        }
        ObstacleKind.LASER_GATE -> {
            val cy = oyTop + oh * 0.5f
            drawLine(LavaRed.copy(alpha = 0.28f), Offset(ox, cy), Offset(ox + ow, cy), 22f * scale, StrokeCap.Round)
            drawLine(LavaRed, Offset(ox, cy), Offset(ox + ow, cy), 8f * scale, StrokeCap.Round, PathEffect.dashPathEffect(floatArrayOf(12f * scale, 6f * scale), animTime * 90f))
            drawCircle(Color(0xFF423152), 11f * scale, Offset(ox, cy)); drawCircle(BrightGold, 5f * scale, Offset(ox, cy))
            drawCircle(Color(0xFF423152), 11f * scale, Offset(ox + ow, cy)); drawCircle(BrightGold, 5f * scale, Offset(ox + ow, cy))
        }
        ObstacleKind.SHOCK_WAVE -> {
            val wPath = Path().apply {
                moveTo(ox, groundY); lineTo(ox + ow * 0.35f, oyTop); lineTo(ox + ow * 0.68f, oyTop + oh * 0.4f)
                lineTo(ox + ow, oyTop + oh * 0.1f); lineTo(ox + ow, groundY); close()
            }
            drawPath(wPath, SolarOrange)
            drawPath(wPath, BrightGold, style = Stroke(3f * scale))
        }
        ObstacleKind.STORM_ROCK -> {
            // Fast horizontal sandstone rock gust blocked by SHELTER_ARCH roofs!
            val cx = ox + ow * 0.5f
            val cy = oyTop + oh * 0.5f
            drawLine(Color(0xFFFFCE73).copy(alpha = 0.55f), Offset(cx + 10f * scale, cy), Offset(cx + 72f * scale, cy), 12f * scale, StrokeCap.Round)
            drawLine(Color(0xFFE69145).copy(alpha = 0.4f), Offset(cx + 14f * scale, cy - 10f * scale), Offset(cx + 58f * scale, cy - 10f * scale), 5f * scale, StrokeCap.Round)
            val rock = Path().apply {
                moveTo(ox, cy)
                lineTo(ox + ow * 0.25f, oyTop)
                lineTo(ox + ow * 0.78f, oyTop + oh * 0.12f)
                lineTo(ox + ow, cy + oh * 0.12f)
                lineTo(ox + ow * 0.7f, oyTop + oh)
                lineTo(ox + ow * 0.22f, oyTop + oh * 0.88f)
                close()
            }
            drawPath(rock, Color(0xFFC47A44))
            drawPath(rock, InkOutline, style = Stroke(2.8f * scale))
            drawCircle(Color(0xFFFFCE73), 6f * scale, Offset(ox + ow * 0.42f, oyTop + oh * 0.36f))
        }
    }
}

private fun DrawScope.drawBoss(boss: BossState, groundY: Float, scale: Float) {
    val bx = boss.x * GameEngine.WORLD_WIDTH * scale
    val byBottom = groundY - boss.y * scale
    val bodyCol = if (boss.hitFlash > 0.15f) Color.White else boss.type.primaryColor
    val accentCol = if (boss.hitFlash > 0.15f) WarmAmber else boss.type.accentColor
    val bob = sin(boss.animTime * (if (boss.phaseTwo) 11f else 5f)).toFloat() * 6f * scale
    val corner = if (boss.type == BossType.DRAKOBLOXXER) 2f * scale else 18f * scale

    // Subtle glowing aura behind boss
    drawCircle(accentCol.copy(alpha = if (boss.phaseTwo) 0.25f else 0.14f), 118f * scale, Offset(bx, byBottom - 78f * scale + bob))

    if (boss.telegraphTimer > 0f) {
        val alpha = 0.4f + 0.55f * abs(sin(boss.animTime * 28f))
        val warnY = when (boss.pendingAttack) {
            BossAttack.BEAM_HIGH -> groundY - 68f * scale
            BossAttack.FIREBALL_LOW, BossAttack.SHOCKWAVE_SLAM -> groundY - 26f * scale
            BossAttack.PARRY_ORB -> groundY - 48f * scale
            else -> groundY - 56f * scale
        }
        drawLine(
            (if (boss.pendingAttack == BossAttack.PARRY_ORB) CyanEnergy else LavaRed).copy(alpha = alpha),
            Offset(0f, warnY),
            Offset(bx - 40f * scale, warnY),
            if (boss.pendingAttack == BossAttack.PARRY_ORB) 5.5f * scale else 3.5f * scale,
            pathEffect = if (boss.pendingAttack == BossAttack.PARRY_ORB) null
            else PathEffect.dashPathEffect(floatArrayOf(18f * scale, 12f * scale), boss.animTime * 80f),
        )
    }

    val bodyW = 108f * scale
    val bodyH = 116f * scale
    drawRoundRect(bodyCol, Offset(bx - bodyW * 0.42f, byBottom - bodyH + bob), Size(bodyW, bodyH), CornerRadius(corner))
    drawRoundRect(accentCol, Offset(bx - bodyW * 0.42f, byBottom - bodyH + bob), Size(bodyW, bodyH), CornerRadius(corner), style = Stroke(3.6f * scale))

    drawRoundRect(bodyCol, Offset(bx - bodyW * 0.72f, byBottom - bodyH - 34f * scale + bob), Size(90f * scale, 62f * scale), CornerRadius(corner))
    drawRoundRect(accentCol, Offset(bx - bodyW * 0.72f, byBottom - bodyH - 34f * scale + bob), Size(90f * scale, 62f * scale), CornerRadius(corner), style = Stroke(3.6f * scale))

    when (boss.type) {
        BossType.DRAKOBLOXXER -> {
            for (i in 0 until 4) {
                val sx = bx - 30f * scale + i * 24f * scale
                val sy = byBottom - bodyH - 34f * scale + bob
                val sp = Path().apply {
                    moveTo(sx, sy); lineTo(sx + 10f * scale, sy - 30f * scale); lineTo(sx + 20f * scale, sy); close()
                }
                drawPath(sp, accentCol)
                drawPath(sp, InkOutline, style = Stroke(2.2f * scale))
            }
            for (t in 0 until 3) {
                val tx = bx - bodyW * 0.68f + t * 18f * scale
                val ty = byBottom - bodyH + 14f * scale + bob
                val tooth = Path().apply {
                    moveTo(tx, ty); lineTo(tx + 7f * scale, ty + 14f * scale); lineTo(tx + 14f * scale, ty); close()
                }
                drawPath(tooth, Color.White)
            }
        }
        BossType.MAMMOTH_COLOSSUS -> {
            val tusk = Path().apply {
                moveTo(bx - bodyW * 0.68f, byBottom - bodyH + 6f * scale + bob)
                quadraticTo(bx - bodyW * 1.15f, byBottom - bodyH + 40f * scale + bob, bx - bodyW * 1.05f, byBottom - bodyH - 18f * scale + bob)
            }
            drawPath(tusk, Color(0xFFFFF4E0), style = Stroke(11f * scale, cap = StrokeCap.Round))
            drawPath(tusk, InkOutline, style = Stroke(3f * scale, cap = StrokeCap.Round))
        }
        BossType.VELOCI_NINJA -> {
            val sash = Path().apply {
                moveTo(bx + 12f * scale, byBottom - bodyH - 14f * scale + bob)
                lineTo(bx + 76f * scale, byBottom - bodyH - 22f * scale + sin(boss.animTime * 14f).toFloat() * 14f * scale)
                lineTo(bx + 68f * scale, byBottom - bodyH - 6f * scale + bob)
                close()
            }
            drawPath(sash, DinoGreen)
        }
        BossType.TRICERA_BLITZ -> {
            val horn = Path().apply {
                moveTo(bx - bodyW * 0.65f, byBottom - bodyH - 18f * scale + bob)
                lineTo(bx - bodyW * 1.06f, byBottom - bodyH - 42f * scale + bob)
                lineTo(bx - bodyW * 0.55f, byBottom - bodyH + 6f * scale + bob)
                close()
            }
            drawPath(horn, BrightGold)
            drawPath(horn, InkOutline, style = Stroke(2.8f * scale))
        }
        BossType.PTERO_STORM -> {
            val wingFlap = sin(boss.animTime * 9f).toFloat() * 32f * scale
            val wing = Path().apply {
                moveTo(bx + 10f * scale, byBottom - 78f * scale + bob)
                lineTo(bx + 94f * scale, byBottom - 160f * scale + wingFlap)
                lineTo(bx + 66f * scale, byBottom - 35f * scale + bob)
                close()
            }
            drawPath(wing, bodyCol)
            drawPath(wing, accentCol, style = Stroke(3f * scale))
        }
        else -> {
            for (i in 0 until 3) {
                val sx = bx + (i * 22f - 10f) * scale
                val sy = byBottom - bodyH - 32f * scale + bob
                val sp = Path().apply {
                    moveTo(sx, sy); lineTo(sx + 10f * scale, sy - 22f * scale); lineTo(sx + 20f * scale, sy); close()
                }
                drawPath(sp, accentCol)
                drawPath(sp, InkOutline, style = Stroke(2.4f * scale))
            }
        }
    }

    // Glowing Visor Eye + Chest Core
    drawRoundRect(accentCol, Offset(bx - bodyW * 0.62f, byBottom - bodyH - 14f * scale + bob), Size(32f * scale, 11f * scale), CornerRadius(3f * scale))
    drawCircle(accentCol, 18f * scale, Offset(bx - 12f * scale, byBottom - 58f * scale + bob))
    drawCircle(Color.White, 8f * scale, Offset(bx - 12f * scale, byBottom - 58f * scale + bob))

    if (boss.staggerTimer > 0f) {
        drawOval(
            BrightGold,
            Offset(bx - 64f * scale, byBottom - bodyH - 56f * scale + bob),
            Size(72f * scale, 22f * scale),
            style = Stroke(4f * scale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), boss.animTime * 90f)),
        )
    }
}

private fun DrawScope.drawProjectile(p: Projectile, groundY: Float, scale: Float, animTime: Float) {
    val px = p.x * scale
    val py = groundY - p.y * scale
    val r = p.radius * scale

    when (p.kind) {
        ProjectileKind.BOSS_ORB_PARRY -> {
            val pulse = 1f + sin(animTime * 22f).toFloat() * 0.14f
            drawCircle(CyanEnergy.copy(alpha = 0.28f), r * 1.65f * pulse, Offset(px, py))
            drawCircle(Color.White, r * 1.0f * pulse, Offset(px, py))
            drawCircle(CyanEnergy, r * 1.15f * pulse, Offset(px, py), style = Stroke(4.5f * scale))
            drawCircle(BrightGold, r * 0.44f, Offset(px, py))
        }
        ProjectileKind.BOSS_FIREBALL -> {
            drawCircle(LavaRed.copy(alpha = 0.35f), r * 1.45f, Offset(px, py))
            drawCircle(SolarOrange, r * 1.05f, Offset(px, py))
            drawCircle(BrightGold, r * 0.45f, Offset(px + r * 0.2f, py))
        }
        ProjectileKind.PLAYER_BOLT -> {
            drawRoundRect(CyanEnergy, Offset(px - r * 1.4f, py - r * 0.5f), Size(r * 2.8f, r), CornerRadius(r * 0.5f))
            drawRoundRect(Color.White, Offset(px - r * 1.4f, py - r * 0.5f), Size(r * 2.8f, r), CornerRadius(r * 0.5f), style = Stroke(2f * scale))
        }
        ProjectileKind.PLAYER_COMET -> {
            drawCircle(Color(0xFFB56BFF).copy(alpha = 0.38f), r * 1.55f, Offset(px, py))
            drawCircle(WarmAmber, r * 1.05f, Offset(px, py))
            drawCircle(Color.White, r * 0.45f, Offset(px, py))
        }
        ProjectileKind.FIRE_EMBER -> {
            drawCircle(SolarOrange, r * 0.9f, Offset(px, py))
            drawCircle(BrightGold, r * 0.42f, Offset(px, py))
        }
    }
}

private fun DrawScope.drawAmberDiamond(cx: Float, cy: Float, r: Float, doubleRing: Boolean) {
    drawCircle(WarmAmber.copy(alpha = 0.24f), r * 1.4f, Offset(cx, cy))
    val path = Path().apply {
        moveTo(cx, cy - r * 1.15f); lineTo(cx + r * 0.85f, cy); lineTo(cx, cy + r * 1.15f); lineTo(cx - r * 0.85f, cy); close()
    }
    drawPath(path, WarmAmber)
    drawPath(path, InkOutline, style = Stroke(2f))
    val inner = Path().apply {
        moveTo(cx, cy - r * 0.55f); lineTo(cx + r * 0.42f, cy); lineTo(cx, cy + r * 0.55f); lineTo(cx - r * 0.42f, cy); close()
    }
    drawPath(inner, Color(0xFFFFF5CC))
    if (doubleRing) drawCircle(BrightGold, r * 1.55f, Offset(cx, cy), style = Stroke(2.4f))
}

private fun DrawScope.drawHeartShape(cx: Float, cy: Float, r: Float) {
    val path = Path().apply {
        moveTo(cx, cy + r * 0.85f)
        cubicTo(cx - r * 1.35f, cy + r * 0.1f, cx - r * 1.15f, cy - r * 1.1f, cx, cy - r * 0.3f)
        cubicTo(cx + r * 1.15f, cy - r * 1.1f, cx + r * 1.35f, cy + r * 0.1f, cx, cy + r * 0.85f)
        close()
    }
    drawPath(path, LavaRed)
    drawPath(path, Color.White, style = Stroke(2.2f))
}
