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

    val scratchPath = remember { Path() }
    val skyBrushCache = remember {
        object {
            var biome: Biome? = null
            var height: Float = -1f
            var brush: Brush? = null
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

        val skyBrush = if (skyBrushCache.biome == biome && skyBrushCache.height == h && skyBrushCache.brush != null) {
            skyBrushCache.brush!!
        } else {
            Brush.verticalGradient(
                0f to biome.skyTop,
                0.55f to biome.skyMid,
                1f to biome.skyBottom,
            ).also {
                skyBrushCache.biome = biome
                skyBrushCache.height = h
                skyBrushCache.brush = it
            }
        }

        withTransform({ translate(shakeX, shakeY) }) {
            // 1. Rich Prehistoric Sky Gradient (cached)
            drawRect(brush = skyBrush, size = size)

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

            // 5. Parallax Prehistoric Mountains + Living Biome Atmosphere
            drawMountainLayer(scratchPath, w, groundPxY, scroll * 0.16f, biome.farMountain, h * 0.28f, w * 0.18f)
            drawMountainLayer(scratchPath, w, groundPxY, scroll * 0.34f, biome.nearMountain, h * 0.16f, w * 0.13f)
            drawBiomeAtmosphere(biome, scratchPath, w, h, groundPxY, scroll, engine.runAnimTime, scale)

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
            val swList = engine.shockwaves
            for (i in 0 until swList.size) {
                val sw = swList.getOrNull(i) ?: continue
                val alpha = (sw.life / sw.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = sw.color.copy(alpha = alpha * 0.9f),
                    radius = (sw.radius * scale).coerceAtLeast(0.5f),
                    center = Offset(sw.x * scale, groundPxY - sw.y * scale),
                    style = Stroke(width = (7f * alpha + 1.8f) * scale),
                )
            }

            // 9. Dash Afterimages
            val aiList = engine.afterimages
            for (i in 0 until aiList.size) {
                val ai = aiList.getOrNull(i) ?: continue
                drawDinoSprite(
                    x = ai.x * scale,
                    groundY = groundPxY - ai.y * scale,
                    scale = scale,
                    skin = engine.skin,
                    charSkin = engine.characterSkin,
                    animTime = engine.runAnimTime,
                    ducking = ai.ducking,
                    airborne = ai.y > 4f,
                    squashX = 1.15f,
                    squashY = if (ai.ducking) 0.72f else 0.9f,
                    alpha = ai.alpha * 0.48f,
                    silhouetteColor = ai.color,
                    outlineOverride = Color.Transparent,
                    overdrive = false,
                    shield = false,
                    crown = false,
                    isMastered = false,
                )
            }

            // 10. Ground-layer obstacles first (no list copy/filter allocation)
            val obsList = engine.obstacles
            for (i in 0 until obsList.size) {
                val obs = obsList.getOrNull(i) ?: continue
                if (obs.kind == ObstacleKind.TAR_PIT || obs.kind == ObstacleKind.GROUND_CRACK || obs.kind == ObstacleKind.SHELTER_ARCH) {
                    drawObstacle(obs, biome, scratchPath, groundPxY, scale, engine.runAnimTime, engine.isSheltered)
                }
            }

            // 11. Pickups
            val pkList = engine.pickups
            for (i in 0 until pkList.size) {
                val pk = pkList.getOrNull(i) ?: continue
                val px = pk.x * scale
                val bob = sin(pk.bobPhase).toFloat() * 6f * scale
                val py = groundPxY - pk.y * scale + bob
                when (pk.kind) {
                    PickupKind.HEART -> drawHeartShape(scratchPath, px, py, 14f * scale)
                    PickupKind.BIG_AMBER -> drawAmberDiamond(scratchPath, px, py, 17f * scale, doubleRing = true)
                    PickupKind.AMBER -> drawAmberDiamond(scratchPath, px, py, 11f * scale, doubleRing = false)
                    PickupKind.CHRISTMAS_STAR -> drawChristmasStar(scratchPath, px, py, 15f * scale, engine.runAnimTime)
                }
            }

            // 12. Foreground obstacles (biome-authentic Dash walls & double-jump barrel stacks)
            for (i in 0 until obsList.size) {
                val obs = obsList.getOrNull(i) ?: continue
                if (obs.kind != ObstacleKind.TAR_PIT && obs.kind != ObstacleKind.GROUND_CRACK && obs.kind != ObstacleKind.SHELTER_ARCH) {
                    drawObstacle(obs, biome, scratchPath, groundPxY, scale, engine.runAnimTime, false)
                }
            }

            // 13. Reworked Unique Bosses!
            engine.boss?.let { boss ->
                drawReworkedBoss(boss, scratchPath, groundPxY, scale)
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
                charSkin = engine.characterSkin,
                animTime = engine.runAnimTime,
                ducking = engine.isDucking,
                airborne = engine.dinoY > 4f,
                squashX = engine.squashX,
                squashY = engine.squashY,
                alpha = dinoAlpha,
                silhouetteColor = null,
                outlineOverride = null,
                overdrive = engine.isOverdrive,
                shield = engine.shieldReady,
                crown = hasCrown || engine.isMasteredRun,
                isMastered = engine.isMasteredRun,
                santaHat = biome == Biome.CHRISTMAS_SNOW || engine.skin.isChristmasExclusive,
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
            val projList = engine.projectiles
            for (i in 0 until projList.size) {
                val p = projList.getOrNull(i) ?: continue
                drawProjectile(p, groundPxY, scale, engine.runAnimTime)
            }

            // 16. Colorful Particles
            val ptList = engine.particles
            for (i in 0 until ptList.size) {
                val pt = ptList.getOrNull(i) ?: continue
                val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = pt.color.copy(alpha = alpha * 0.92f),
                    radius = (pt.size * scale * (0.35f + 0.65f * alpha)).coerceAtLeast(0.5f),
                    center = Offset(pt.x * scale, groundPxY - pt.y * scale),
                )
            }

            // 17. Crisp Outlined Comic Floating Popups
            val ftList = engine.floatingTexts
            for (i in 0 until ftList.size) {
                val ft = ftList.getOrNull(i) ?: continue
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

private fun DrawScope.drawMountainLayer(
    path: Path,
    width: Float,
    groundY: Float,
    offset: Float,
    color: Color,
    peakHeight: Float,
    segmentWidth: Float,
) {
    path.reset()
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


private fun DrawScope.drawObstacle(
    obs: Obstacle,
    biome: Biome,
    path: Path,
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
            path.reset()
            path.moveTo(ox, groundY); path.lineTo(ox + ow * 0.12f, oyTop + oh * 0.25f); path.lineTo(ox + ow * 0.52f, oyTop)
            path.lineTo(ox + ow * 0.9f, oyTop + oh * 0.28f); path.lineTo(ox + ow, groundY); path.close()
            drawPath(path, Color(0xFF7D6B68))
            drawPath(path, InkOutline, style = Stroke(3.2f * scale))
            drawLine(WarmAmber, Offset(ox + ow * 0.5f, oyTop + oh * 0.08f), Offset(ox + ow * 0.35f, oyTop + oh * 0.52f), 4f * scale)
            drawLine(WarmAmber, Offset(ox + ow * 0.35f, oyTop + oh * 0.52f), Offset(ox + ow * 0.68f, oyTop + oh * 0.78f), 4f * scale)
        }
        ObstacleKind.BARREL_STACK -> {
            // Double-jumpable OR Dash-breakable stack of biome-themed barrels/crates!
            val mainCol = when (biome) {
                Biome.FOREST, Biome.JUNGLE -> Color(0xFF8C532B)
                Biome.DESERT -> Color(0xFFC9874A)
                Biome.QUAKE -> Color(0xFF7C665A)
                Biome.VOLCANO -> Color(0xFF4F2B30)
                Biome.GLACIER -> Color(0xFF5FA7CF)
                Biome.COSMIC -> Color(0xFF4A3180)
                Biome.CHRISTMAS_SNOW -> Color(0xFFD93848)
                Biome.FUTURE_NEON -> Color(0xFF173A6E)
            }
            val bandCol = when (biome) {
                Biome.VOLCANO -> SolarOrange
                Biome.GLACIER -> Color(0xFFE0FAFF)
                Biome.COSMIC -> CyanEnergy
                Biome.CHRISTMAS_SNOW -> BrightGold
                Biome.FUTURE_NEON -> Color(0xFF38F8FF)
                else -> Color(0xFF2D252C)
            }
            val rowH = oh / 3f
            val unitW = ow * 0.48f
            val positions = listOf(
                Offset(ox, groundY - rowH),
                Offset(ox + ow - unitW, groundY - rowH),
                Offset(ox + (ow - unitW) * 0.5f, groundY - rowH * 2f),
                Offset(ox + (ow - unitW) * 0.5f, groundY - rowH * 3f),
            )
            for (pos in positions) {
                drawRoundRect(mainCol, pos, Size(unitW, rowH - 2f * scale), CornerRadius(6f * scale))
                drawRect(bandCol, Offset(pos.x, pos.y + rowH * 0.22f), Size(unitW, 4f * scale))
                drawRect(bandCol, Offset(pos.x, pos.y + rowH * 0.68f), Size(unitW, 4f * scale))
                drawRoundRect(InkOutline, pos, Size(unitW, rowH - 2f * scale), CornerRadius(6f * scale), style = Stroke(2.2f * scale))
            }
            // Double-jump hint arrows (↑↑) above stack + subtle dash >> hint on side
            val pulse = 0.65f + 0.35f * sin(animTime * 11f).toFloat()
            val midX = ox + ow * 0.5f
            for (k in 0 until 2) {
                val hy = oyTop - (12f + k * 11f) * scale
                drawLine(BrightGold.copy(alpha = pulse), Offset(midX - 7f * scale, hy + 5f * scale), Offset(midX, hy - 3f * scale), 3f * scale, StrokeCap.Round)
                drawLine(BrightGold.copy(alpha = pulse), Offset(midX + 7f * scale, hy + 5f * scale), Offset(midX, hy - 3f * scale), 3f * scale, StrokeCap.Round)
            }
        }
        ObstacleKind.TREE_TRUNK -> {
            // Massive impassable DASH wall themed per biome — trees ONLY in FOREST & JUNGLE!
            when (biome) {
                Biome.FOREST, Biome.JUNGLE -> {
                    val trunkOffsets = listOf(0.06f, 0.38f, 0.68f)
                    val trunkWidths = listOf(0.24f, 0.28f, 0.24f)
                    val canopyHeights = listOf(0.32f, 0.12f, 0.26f)
                    for (i in listOf(0, 2, 1)) {
                        val tx = ox + ow * trunkOffsets[i]
                        val tw = ow * trunkWidths[i]
                        val topY = oyTop + oh * canopyHeights[i]
                        drawRect(if (i == 1) BarkDark else Color(0xFF3E2417), Offset(tx, topY), Size(tw, groundY - topY))
                        drawRect(BarkLight, Offset(tx + tw * 0.2f, topY), Size(tw * 0.22f, groundY - topY))
                        drawRect(InkOutline, Offset(tx, topY), Size(tw, groundY - topY), style = Stroke(2.4f * scale))
                    }
                    drawCircle(CanopyDark, ow * 0.44f, Offset(ox + ow * 0.18f, oyTop + oh * 0.26f))
                    drawCircle(CanopyDark, ow * 0.44f, Offset(ox + ow * 0.84f, oyTop + oh * 0.24f))
                    drawCircle(CanopyMid, ow * 0.52f, Offset(ox + ow * 0.50f, oyTop + oh * 0.14f))
                    drawCircle(CanopyBright, ow * 0.34f, Offset(ox + ow * 0.36f, oyTop + oh * 0.08f))
                    drawCircle(CanopyBright, ow * 0.28f, Offset(ox + ow * 0.68f, oyTop + oh * 0.18f))
                }
                Biome.QUAKE -> {
                    // Collapsed ruined house & rubble mountain!
                    drawRect(Color(0xFF756258), Offset(ox + ow * 0.04f, oyTop + oh * 0.26f), Size(ow * 0.92f, oh * 0.74f))
                    drawRect(InkOutline, Offset(ox + ow * 0.04f, oyTop + oh * 0.26f), Size(ow * 0.92f, oh * 0.74f), style = Stroke(3f * scale))
                    // Tilted broken roof
                    path.reset()
                    path.moveTo(ox - ow * 0.12f, oyTop + oh * 0.34f)
                    path.lineTo(ox + ow * 0.48f, oyTop + oh * 0.04f)
                    path.lineTo(ox + ow * 1.1f, oyTop + oh * 0.28f)
                    path.lineTo(ox + ow * 0.96f, oyTop + oh * 0.40f)
                    path.lineTo(ox + ow * 0.04f, oyTop + oh * 0.42f)
                    path.close()
                    drawPath(path, Color(0xFF9C4735))
                    drawPath(path, InkOutline, style = Stroke(2.8f * scale))
                    // Broken windows
                    drawRect(Color(0xFF231819), Offset(ox + ow * 0.18f, oyTop + oh * 0.48f), Size(ow * 0.24f, oh * 0.14f))
                    drawRect(Color(0xFF231819), Offset(ox + ow * 0.58f, oyTop + oh * 0.54f), Size(ow * 0.24f, oh * 0.12f))
                    // Diagonal fallen beam
                    drawLine(BarkLight, Offset(ox, groundY - oh * 0.25f), Offset(ox + ow, groundY - oh * 0.08f), 11f * scale, StrokeCap.Round)
                }
                Biome.DESERT -> {
                    // Monumental sandstone temple pillar & obelisk wall
                    drawRect(Color(0xFFD99A52), Offset(ox + ow * 0.08f, oyTop + oh * 0.08f), Size(ow * 0.84f, oh * 0.92f))
                    drawRect(Color(0xFFA86A31), Offset(ox + ow * 0.08f, oyTop + oh * 0.08f), Size(ow * 0.24f, oh * 0.92f))
                    drawRect(Color(0xFFF3C87B), Offset(ox + ow * 0.02f, oyTop + oh * 0.04f), Size(ow * 0.96f, oh * 0.09f))
                    drawRect(InkOutline, Offset(ox + ow * 0.08f, oyTop + oh * 0.08f), Size(ow * 0.84f, oh * 0.92f), style = Stroke(2.8f * scale))
                    for (r in 0 until 4) {
                        val ry = oyTop + oh * (0.24f + r * 0.17f)
                        drawLine(Color(0xFF7B4820), Offset(ox + ow * 0.2f, ry), Offset(ox + ow * 0.8f, ry), 3f * scale)
                    }
                }
                Biome.VOLCANO -> {
                    // Obsidian basalt cliff with glowing lava veins
                    path.reset()
                    path.moveTo(ox, groundY)
                    path.lineTo(ox + ow * 0.08f, oyTop + oh * 0.14f)
                    path.lineTo(ox + ow * 0.44f, oyTop)
                    path.lineTo(ox + ow * 0.88f, oyTop + oh * 0.10f)
                    path.lineTo(ox + ow, groundY)
                    path.close()
                    drawPath(path, Color(0xFF2B181E))
                    drawPath(path, SolarOrange, style = Stroke(3.2f * scale))
                    drawLine(LavaRed, Offset(ox + ow * 0.28f, oyTop + oh * 0.22f), Offset(ox + ow * 0.56f, oyTop + oh * 0.65f), 5f * scale)
                }
                Biome.GLACIER -> {
                    // Towering glacier ice monolith
                    path.reset()
                    path.moveTo(ox, groundY)
                    path.lineTo(ox + ow * 0.14f, oyTop + oh * 0.14f)
                    path.lineTo(ox + ow * 0.52f, oyTop)
                    path.lineTo(ox + ow * 0.90f, oyTop + oh * 0.18f)
                    path.lineTo(ox + ow, groundY)
                    path.close()
                    drawPath(path, Color(0xFF6CD3F5))
                    drawPath(path, Color.White, style = Stroke(3.2f * scale))
                    drawLine(Color.White.copy(alpha = 0.7f), Offset(ox + ow * 0.34f, oyTop + oh * 0.12f), Offset(ox + ow * 0.22f, groundY - 24f * scale), 6f * scale)
                }
                Biome.COSMIC -> {
                    // Alien obsidian security vault wall
                    drawRoundRect(Color(0xFF26124A), Offset(ox + ow * 0.04f, oyTop + oh * 0.02f), Size(ow * 0.92f, oh * 0.98f), CornerRadius(8f * scale))
                    drawRoundRect(CyanEnergy, Offset(ox + ow * 0.04f, oyTop + oh * 0.02f), Size(ow * 0.92f, oh * 0.98f), CornerRadius(8f * scale), style = Stroke(3.4f * scale))
                    for (b in 0 until 4) {
                        val by = oyTop + oh * (0.18f + b * 0.20f)
                        drawLine(Color(0xFFB56BFF), Offset(ox + ow * 0.14f, by), Offset(ox + ow * 0.86f, by), 4.5f * scale)
                    }
                }
                Biome.CHRISTMAS_SNOW -> {
                    // Frosted Christmas Pine Tree Barrier with gift ribbons!
                    drawRect(BarkDark, Offset(ox + ow * 0.36f, oyTop + oh * 0.55f), Size(ow * 0.28f, oh * 0.45f))
                    path.reset()
                    path.moveTo(ox, oyTop + oh * 0.72f)
                    path.lineTo(ox + ow * 0.5f, oyTop)
                    path.lineTo(ox + ow, oyTop + oh * 0.72f)
                    path.close()
                    drawPath(path, Color(0xFF146B46))
                    drawPath(path, Color.White, style = Stroke(2.8f * scale))
                    drawCircle(LavaRed, 5.5f * scale, Offset(ox + ow * 0.36f, oyTop + oh * 0.45f))
                    drawCircle(BrightGold, 5.5f * scale, Offset(ox + ow * 0.62f, oyTop + oh * 0.54f))
                    drawCircle(BrightGold, 7.5f * scale, Offset(ox + ow * 0.5f, oyTop + 3f * scale))
                }
                Biome.FUTURE_NEON -> {
                    // 3042 Holographic Laser-Crate Barrier
                    drawRoundRect(Color(0xFF0A1E47), Offset(ox + ow * 0.04f, oyTop + oh * 0.02f), Size(ow * 0.92f, oh * 0.98f), CornerRadius(8f * scale))
                    drawRoundRect(Color(0xFFFF46D4), Offset(ox + ow * 0.04f, oyTop + oh * 0.02f), Size(ow * 0.92f, oh * 0.98f), CornerRadius(8f * scale), style = Stroke(3.2f * scale))
                    for (b in 0 until 4) {
                        val by = oyTop + oh * (0.18f + b * 0.20f)
                        drawLine(Color(0xFF38F8FF), Offset(ox + ow * 0.14f, by), Offset(ox + ow * 0.86f, by), 4.5f * scale)
                    }
                }
            }

            // Glowing Fracture Lines + Pulsing Cyan DASH >> Arrows (always clear readability!)
            val crackY = groundY - 58f * scale
            drawLine(BrightGold, Offset(ox + ow * 0.18f, crackY - 26f * scale), Offset(ox + ow * 0.46f, crackY + 4f * scale), 4.2f * scale)
            drawLine(BrightGold, Offset(ox + ow * 0.46f, crackY + 4f * scale), Offset(ox + ow * 0.28f, crackY + 34f * scale), 4.2f * scale)
            drawLine(WarmAmber, Offset(ox + ow * 0.78f, crackY - 18f * scale), Offset(ox + ow * 0.54f, crackY + 12f * scale), 4.2f * scale)
            drawLine(WarmAmber, Offset(ox + ow * 0.54f, crackY + 12f * scale), Offset(ox + ow * 0.82f, crackY + 38f * scale), 4.2f * scale)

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
                path.reset()
                path.moveTo(tx, oyTop + oh * 0.52f)
                path.lineTo(tx + tw * 0.5f, oyTop + oh)
                path.lineTo(tx + tw, oyTop + oh * 0.52f)
                path.close()
                drawPath(path, LavaRed)
                drawPath(path, InkOutline, style = Stroke(1.8f * scale))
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
            path.reset()
            path.moveTo(ox, groundY)
            path.lineTo(ox + ow * 0.25f, groundY + 34f * scale)
            path.lineTo(ox + ow * 0.52f, groundY + 18f * scale)
            path.lineTo(ox + ow * 0.78f, groundY + 38f * scale)
            path.lineTo(ox + ow, groundY)
            path.close()
            drawPath(path, Color(0xFF1A080D))
            drawPath(path, SolarOrange, style = Stroke(3.6f * scale))
            drawLine(WarmAmber, Offset(ox + ow * 0.15f, groundY), Offset(ox + ow * 0.32f, groundY - 22f * scale), 3f * scale)
            drawLine(WarmAmber, Offset(ox + ow * 0.85f, groundY), Offset(ox + ow * 0.68f, groundY - 22f * scale), 3f * scale)
        }
        ObstacleKind.LOW_PTERO, ObstacleKind.HIGH_PTERO -> {
            val pColor = if (obs.kind == ObstacleKind.LOW_PTERO) Color(0xFFFF6B47) else Color(0xFF9C6BFF)
            val flap = sin(animTime * 16f + obs.animOffset).toFloat() * 14f * scale
            path.reset()
            path.moveTo(ox + ow * 0.42f, oyTop + oh * 0.52f)
            path.lineTo(ox + ow * 0.12f, oyTop + flap)
            path.lineTo(ox + ow * 0.76f, oyTop + oh * 0.35f + flap * 0.5f)
            path.close()
            drawPath(path, pColor)
            drawPath(path, InkOutline, style = Stroke(2.2f * scale))
            drawOval(pColor, Offset(ox + ow * 0.22f, oyTop + oh * 0.34f), Size(ow * 0.62f, oh * 0.42f))
            path.reset()
            path.moveTo(ox + ow * 0.25f, oyTop + oh * 0.44f); path.lineTo(ox, oyTop + oh * 0.56f); path.lineTo(ox + ow * 0.26f, oyTop + oh * 0.66f); path.close()
            drawPath(path, BrightGold)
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
            path.reset()
            path.moveTo(ox, groundY); path.lineTo(ox + ow * 0.35f, oyTop); path.lineTo(ox + ow * 0.68f, oyTop + oh * 0.4f)
            path.lineTo(ox + ow, oyTop + oh * 0.1f); path.lineTo(ox + ow, groundY); path.close()
            drawPath(path, SolarOrange)
            drawPath(path, BrightGold, style = Stroke(3f * scale))
        }
        ObstacleKind.STORM_ROCK -> {
            // Fast horizontal sandstone rock gust blocked by SHELTER_ARCH roofs!
            val cx = ox + ow * 0.5f
            val cy = oyTop + oh * 0.5f
            drawLine(Color(0xFFFFCE73).copy(alpha = 0.55f), Offset(cx + 10f * scale, cy), Offset(cx + 72f * scale, cy), 12f * scale, StrokeCap.Round)
            drawLine(Color(0xFFE69145).copy(alpha = 0.4f), Offset(cx + 14f * scale, cy - 10f * scale), Offset(cx + 58f * scale, cy - 10f * scale), 5f * scale, StrokeCap.Round)
            path.reset()
            path.moveTo(ox, cy)
            path.lineTo(ox + ow * 0.25f, oyTop)
            path.lineTo(ox + ow * 0.78f, oyTop + oh * 0.12f)
            path.lineTo(ox + ow, cy + oh * 0.12f)
            path.lineTo(ox + ow * 0.7f, oyTop + oh)
            path.lineTo(ox + ow * 0.22f, oyTop + oh * 0.88f)
            path.close()
            drawPath(path, Color(0xFFC47A44))
            drawPath(path, InkOutline, style = Stroke(2.8f * scale))
            drawCircle(Color(0xFFFFCE73), 6f * scale, Offset(ox + ow * 0.42f, oyTop + oh * 0.36f))
        }
    }
}

private fun DrawScope.drawProjectile(p: Projectile, groundY: Float, scale: Float, animTime: Float) {
    val px = p.x * scale
    val py = groundY - p.y * scale
    val r = p.radius * scale

    when (p.kind) {
        ProjectileKind.BOSS_ORB_PARRY -> {
            val col = p.parryType.color
            val pulse = 1f + sin(animTime * 22f).toFloat() * 0.14f
            drawCircle(col.copy(alpha = 0.34f), r * 1.75f * pulse, Offset(px, py))
            drawCircle(Color.White, r * 1.0f * pulse, Offset(px, py))
            drawCircle(col, r * 1.18f * pulse, Offset(px, py), style = Stroke(4.8f * scale))
            when (p.parryType) {
                ParryType.CYAN_COUNTER -> {
                    drawLine(col, Offset(px - r * 0.7f, py), Offset(px + r * 0.7f, py), 3f * scale, StrokeCap.Round)
                    drawLine(col, Offset(px, py - r * 0.7f), Offset(px, py + r * 0.7f), 3f * scale, StrokeCap.Round)
                }
                ParryType.GOLD_BURST -> {
                    drawCircle(BrightGold, r * 0.56f, Offset(px, py))
                    drawCircle(WarmAmber, r * 1.48f * pulse, Offset(px, py), style = Stroke(2.2f * scale))
                }
                ParryType.VIOLET_SHARD -> {
                    drawCircle(Color(0xFFE9A8FF), r * 0.52f, Offset(px, py))
                    for (k in 0 until 3) {
                        val ang = animTime * 6f + k * 2.094f
                        drawCircle(col, 4f * scale, Offset(px + cos(ang) * r * 1.42f, py + sin(ang) * r * 1.42f))
                    }
                }
            }
        }
        ProjectileKind.BOSS_FIREBALL -> {
            val col = p.tint ?: SolarOrange
            drawCircle(col.copy(alpha = 0.35f), r * 1.5f, Offset(px, py))
            drawCircle(col, r * 1.05f, Offset(px, py))
            drawCircle(BrightGold, r * 0.45f, Offset(px + r * 0.2f, py))
        }
        ProjectileKind.PLAYER_BOLT -> {
            val col = p.tint ?: CyanEnergy
            drawRoundRect(col, Offset(px - r * 1.4f, py - r * 0.5f), Size(r * 2.8f, r), CornerRadius(r * 0.5f))
            drawRoundRect(Color.White, Offset(px - r * 1.4f, py - r * 0.5f), Size(r * 2.8f, r), CornerRadius(r * 0.5f), style = Stroke(2f * scale))
        }
        ProjectileKind.PLAYER_COMET -> {
            drawCircle(Color(0xFFB56BFF).copy(alpha = 0.38f), r * 1.55f, Offset(px, py))
            drawCircle(WarmAmber, r * 1.05f, Offset(px, py))
            drawCircle(Color.White, r * 0.45f, Offset(px, py))
        }
        ProjectileKind.FIRE_EMBER -> {
            drawCircle(p.tint ?: SolarOrange, r * 0.9f, Offset(px, py))
            drawCircle(BrightGold, r * 0.42f, Offset(px, py))
        }
    }
}

private fun DrawScope.drawChristmasStar(path: Path, cx: Float, cy: Float, r: Float, time: Float) {
    val pulse = 1f + sin(time * 8f).toFloat() * 0.1f
    drawCircle(BrightGold.copy(alpha = 0.28f), r * 1.5f * pulse, Offset(cx, cy))
    path.reset()
    val points = 10
    for (i in 0 until points) {
        val rad = if (i % 2 == 0) r * pulse else r * 0.45f * pulse
        val ang = -Math.PI / 2.0 + i * Math.PI / 5.0
        val px = cx + (cos(ang) * rad).toFloat()
        val py = cy + (sin(ang) * rad).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, BrightGold)
    drawPath(path, LavaRed, style = Stroke(2.2f))
    drawCircle(Color.White, r * 0.28f, Offset(cx, cy))
}

private fun DrawScope.drawAmberDiamond(path: Path, cx: Float, cy: Float, r: Float, doubleRing: Boolean) {
    drawCircle(WarmAmber.copy(alpha = 0.24f), r * 1.4f, Offset(cx, cy))
    path.reset()
    path.moveTo(cx, cy - r * 1.15f); path.lineTo(cx + r * 0.85f, cy); path.lineTo(cx, cy + r * 1.15f); path.lineTo(cx - r * 0.85f, cy); path.close()
    drawPath(path, WarmAmber)
    drawPath(path, InkOutline, style = Stroke(2f))
    path.reset()
    path.moveTo(cx, cy - r * 0.55f); path.lineTo(cx + r * 0.42f, cy); path.lineTo(cx, cy + r * 0.55f); path.lineTo(cx - r * 0.42f, cy); path.close()
    drawPath(path, Color(0xFFFFF5CC))
    if (doubleRing) drawCircle(BrightGold, r * 1.55f, Offset(cx, cy), style = Stroke(2.4f))
}

private fun DrawScope.drawHeartShape(path: Path, cx: Float, cy: Float, r: Float) {
    path.reset()
    path.moveTo(cx, cy + r * 0.85f)
    path.cubicTo(cx - r * 1.35f, cy + r * 0.1f, cx - r * 1.15f, cy - r * 1.1f, cx, cy - r * 0.3f)
    path.cubicTo(cx + r * 1.15f, cy - r * 1.1f, cx + r * 1.35f, cy + r * 0.1f, cx, cy + r * 0.85f)
    path.close()
    drawPath(path, LavaRed)
    drawPath(path, Color.White, style = Stroke(2.2f))
}
