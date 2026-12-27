package com.example.game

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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val BossInk = Color(0xFF1A1026)
private val BossAmber = Color(0xFFFFB830)
private val BossGold = Color(0xFFFFDF73)
private val BossRed = Color(0xFFFF4663)
private val BossCyan = Color(0xFF2CE6FF)
private val BossGreen = Color(0xFF2CE58B)
private val BossOrange = Color(0xFFFF6B2B)

fun DrawScope.drawReworkedBoss(
    boss: BossState,
    path: Path,
    groundY: Float,
    scale: Float,
) {
    val bx = boss.x * GameEngine.WORLD_WIDTH * scale
    val byBottom = groundY - boss.y * scale
    val deathT = if (boss.isDying) boss.deathProgress.coerceIn(0f, 1f) else 0f
    val deathFlash = boss.isDying && (sin(boss.animTime * 46f) > 0f)
    val bodyCol = if (boss.hitFlash > 0.15f || deathFlash) Color.White else boss.type.primaryColor
    val accentCol = if (boss.hitFlash > 0.15f || deathFlash) BossRed else boss.type.accentColor
    val bob = if (boss.isDying) 0f else sin(boss.animTime * (if (boss.phaseTwo) 11f else 5.2f)).toFloat() * 5.5f * scale

    // Ground contact shadow (except pure flyers fade it softer)
    val baseShadowAlpha = if (boss.type == BossType.PTERO_STORM || boss.type == BossType.MECHA_ASTEROID) 0.16f else 0.34f
    val shadowAlpha = baseShadowAlpha * (1f - deathT * 0.85f)
    drawOval(
        color = Color.Black.copy(alpha = shadowAlpha),
        topLeft = Offset(bx - 76f * scale, groundY - 8f * scale),
        size = Size(152f * scale, 18f * scale),
    )

    // Phase aura behind boss (fades during defeat)
    if (!boss.isDying) {
        drawCircle(
            color = accentCol.copy(alpha = if (boss.phaseTwo) 0.28f else 0.13f),
            radius = (if (boss.phaseTwo) 128f else 110f) * scale,
            center = Offset(bx, byBottom - 82f * scale + bob),
        )
    }

    // Attack-specific visual telegraph (hidden once defeated)
    if (!boss.isDying && boss.telegraphTimer > 0f) {
        drawBossTelegraph(boss, bx, byBottom, groundY, scale)
    }

    val shakeX = if (boss.isDying) sin(boss.animTime * 55f).toFloat() * 11f * scale * (1f - deathT * 0.4f) else 0f
    val sinkY = if (boss.isDying) deathT * 118f * scale else 0f
    val tiltDeg = if (boss.isDying) deathT * 28f else 0f
    val bodyAlpha = (1f - deathT * 0.72f).coerceIn(0.2f, 1f)

    withTransform({
        translate(left = shakeX, top = sinkY)
        if (boss.isDying) {
            rotate(degrees = tiltDeg, pivot = Offset(bx, byBottom - 56f * scale))
        }
    }) {
        val drawBodyCol = bodyCol.copy(alpha = bodyAlpha)
        val drawAccentCol = accentCol.copy(alpha = bodyAlpha)
        when (boss.type) {
            BossType.REXO -> drawRexoBoss(bx, byBottom + bob, scale, drawBodyCol, drawAccentCol, boss.animTime, boss.phaseTwo, path)
            BossType.VELOCI_NINJA -> drawVelociNinjaBoss(bx, byBottom + bob, scale, drawBodyCol, drawAccentCol, boss.animTime, boss.phaseTwo, path)
            BossType.DILO_TOXIC -> drawDiloToxicBoss(bx, byBottom + bob, scale, drawBodyCol, drawAccentCol, boss.animTime, boss.phaseTwo, path)
            BossType.TRICERA_BLITZ -> drawTriceraBlitzBoss(bx, byBottom + bob, scale, drawBodyCol, drawAccentCol, boss.animTime, boss.phaseTwo, path)
            BossType.PTERO_STORM -> drawPteroStormBoss(bx, byBottom + bob, scale, drawBodyCol, drawAccentCol, boss.animTime, boss.phaseTwo, path)
            BossType.STEGO_PRISM -> drawStegoPrismBoss(bx, byBottom + bob, scale, drawBodyCol, drawAccentCol, boss.animTime, boss.phaseTwo, path)
            BossType.DRAKOBLOXXER -> drawDrakobloxxerBoss(bx, byBottom + bob, scale, drawBodyCol, drawAccentCol, boss.animTime, boss.phaseTwo, path)
            BossType.MAMMOTH_COLOSSUS -> drawMammothColossusBoss(bx, byBottom + bob, scale, drawBodyCol, drawAccentCol, boss.animTime, boss.phaseTwo, path)
            BossType.SPINO_LEVIATHAN -> drawSpinoLeviathanBoss(bx, byBottom + bob, scale, drawBodyCol, drawAccentCol, boss.animTime, boss.phaseTwo, path)
            BossType.CARNO_INFERNO -> drawCarnoInfernoBoss(bx, byBottom + bob, scale, drawBodyCol, drawAccentCol, boss.animTime, boss.phaseTwo, path)
            BossType.ANKYLO_FORTRESS -> drawAnkyloFortressBoss(bx, byBottom + bob, scale, drawBodyCol, drawAccentCol, boss.animTime, boss.phaseTwo, path)
            BossType.MECHA_ASTEROID -> drawMechaAsteroidBoss(bx, byBottom + bob, scale, drawBodyCol, drawAccentCol, boss.animTime, boss.phaseTwo, path)
        }
        if (ChristmasEvent.isActive() && !boss.isDying) {
            val hx = bx - 44f * scale
            val hy = byBottom + bob - 156f * scale
            path.reset()
            path.moveTo(hx, hy); path.lineTo(hx + 22f * scale, hy - 34f * scale); path.lineTo(hx + 44f * scale, hy); path.close()
            drawPath(path, BossRed)
            drawRoundRect(Color.White, Offset(hx - 4f * scale, hy - 6f * scale), Size(52f * scale, 10f * scale), CornerRadius(5f * scale))
            drawCircle(Color.White, 7f * scale, Offset(hx + 22f * scale, hy - 36f * scale))
        }
    }

    // Expanding fiery explosion rings while boss collapses
    if (boss.isDying) {
        val center = Offset(bx + shakeX, byBottom - 76f * scale + sinkY * 0.45f)
        for (i in 0 until 3) {
            val phase = ((deathT * 2.2f + i * 0.34f) % 1f)
            val ringRadius = (26f + phase * 155f) * scale
            val ringAlpha = (1f - phase).coerceIn(0f, 1f) * 0.85f
            val ringColor = if (i % 2 == 0) BossGold else BossOrange
            drawCircle(
                color = ringColor.copy(alpha = ringAlpha),
                radius = ringRadius,
                center = center,
                style = Stroke(width = (8f * (1f - phase) + 2f) * scale),
            )
        }
    } else if (boss.staggerTimer > 0f) {
        // Stagger halo stars when hit by explosive parry
        drawOval(
            BossGold,
            Offset(bx - 64f * scale, byBottom - 182f * scale + bob),
            Size(84f * scale, 24f * scale),
            style = Stroke(4f * scale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), boss.animTime * 95f)),
        )
    }
}

private fun DrawScope.drawBossTelegraph(
    boss: BossState,
    bx: Float,
    byBottom: Float,
    groundY: Float,
    scale: Float,
) {
    val alpha = 0.45f + 0.52f * abs(sin(boss.animTime * 28f))
    val dash = PathEffect.dashPathEffect(floatArrayOf(16f * scale, 10f * scale), boss.animTime * 95f)
    when (boss.pendingAttack) {
        BossAttack.REXO_OPTIC_BEAM, BossAttack.DILO_SPIT_STREAM, BossAttack.PTERO_SONIC_SCREECH,
        BossAttack.STEGO_SOLAR_ARCH, BossAttack.MAMMOTH_BLIZZARD_GUST, BossAttack.SPINO_HYDRO_BEAM,
        BossAttack.ANKYLO_SHELL_LASER, BossAttack.MECHA_OMEGA_LASER -> {
            val y = groundY - 68f * scale
            drawLine(BossRed.copy(alpha = alpha), Offset(0f, y), Offset(bx - 42f * scale, y), 5f * scale, pathEffect = dash)
        }
        BossAttack.REXO_CYAN_ORB, BossAttack.NINJA_CYAN_KUNAI, BossAttack.PTERO_STORM_PARRY_ORB, BossAttack.SPINO_ABYSS_ORB -> {
            val y = groundY - 48f * scale
            drawLine(ParryType.CYAN_COUNTER.color.copy(alpha = alpha), Offset(0f, y), Offset(bx - 42f * scale, y), 6f * scale)
        }
        BossAttack.DILO_GOLD_BILE_ORB, BossAttack.STEGO_GOLD_ORB, BossAttack.DRAKO_GOLD_CORE_ORB, BossAttack.CARNO_GOLD_ORB -> {
            val y = groundY - 52f * scale
            drawLine(ParryType.GOLD_BURST.color.copy(alpha = alpha), Offset(0f, y), Offset(bx - 42f * scale, y), 6.5f * scale)
        }
        BossAttack.TRICERA_VIOLET_ORB, BossAttack.MAMMOTH_VIOLET_ORB, BossAttack.ANKYLO_VIOLET_ORB -> {
            val y = groundY - 54f * scale
            drawLine(ParryType.VIOLET_SHARD.color.copy(alpha = alpha), Offset(0f, y), Offset(bx - 42f * scale, y), 6.5f * scale)
        }
        BossAttack.NINJA_SHURIKEN_FAN, BossAttack.SPINO_SAIL_BOLTS, BossAttack.STEGO_PLATE_VOLLEY -> {
            for (angle in listOf(-14f, 0f, 14f)) {
                val endY = groundY - 62f * scale + angle * 4.5f * scale
                drawLine(BossGreen.copy(alpha = alpha), Offset(bx - 45f * scale, groundY - 62f * scale), Offset(bx - 320f * scale, endY), 3.5f * scale, pathEffect = dash)
            }
        }
        BossAttack.PTERO_LIGHTNING_STRIKE, BossAttack.DRAKO_STUD_RAIN, BossAttack.CARNO_CINDER_RAIN,
        BossAttack.MECHA_METEOR_SHOWER, BossAttack.NINJA_SMOKE_LEAP, BossAttack.DILO_VENOM_LOB -> {
            // Diagonal rays sweeping squarely toward player's lane!
            val targetBaseX = GameEngine.DINO_BASE_X * scale
            val col = when (boss.pendingAttack) {
                BossAttack.PTERO_LIGHTNING_STRIKE -> BossCyan
                BossAttack.DILO_VENOM_LOB -> BossGreen
                else -> BossOrange
            }
            for (i in 0 until 3) {
                val landX = targetBaseX + (i * 120f) * scale
                drawLine(col.copy(alpha = alpha), Offset(landX + 220f * scale, 0f), Offset(landX, groundY - 12f * scale), 4.5f * scale, pathEffect = dash)
            }
        }
        BossAttack.TRICERA_BARREL_CATAPULT, BossAttack.MAMMOTH_ICE_PILLAR, BossAttack.ANKYLO_ARMOR_BOULDER -> {
            val arcY = groundY - 115f * scale
            drawLine(BossAmber.copy(alpha = alpha), Offset(bx - 45f * scale, arcY), Offset(bx - 260f * scale, groundY - 25f * scale), 4.5f * scale, pathEffect = dash)
        }
        BossAttack.DRAKO_BLOCK_BREATH, BossAttack.CARNO_EMBER_VOLLEY -> {
            drawLine(BossOrange.copy(alpha = alpha), Offset(0f, groundY - 26f * scale), Offset(bx - 40f * scale, groundY - 26f * scale), 5.5f * scale)
            drawLine(BossGold.copy(alpha = alpha * 0.75f), Offset(0f, groundY - 82f * scale), Offset(bx - 40f * scale, groundY - 82f * scale), 3.8f * scale)
        }
        BossAttack.MECHA_ORBIT_BARRAGE -> {
            drawCircle(BossGold.copy(alpha = alpha * 0.6f), 115f * scale, Offset(bx, byBottom - 85f * scale), style = Stroke(5f * scale))
        }
        BossAttack.NINJA_SHADOW_SLASH, BossAttack.TRICERA_HORN_CHARGE, BossAttack.CARNO_BULL_RUSH -> {
            val y = groundY - 46f * scale
            drawLine(BossGreen.copy(alpha = alpha), Offset(0f, y), Offset(bx - 30f * scale, y), 7f * scale)
        }
        else -> {
            val y = groundY - 26f * scale
            drawLine(BossRed.copy(alpha = alpha), Offset(0f, y), Offset(bx - 40f * scale, y), 4.5f * scale, pathEffect = dash)
        }
    }
}

/** 1. REXO MECÂNICO — Heavy steel robotic T-Rex with furnace chest & hinged jaw */
private fun DrawScope.drawRexoBoss(bx: Float, by: Float, s: Float, body: Color, accent: Color, t: Float, p2: Boolean, path: Path) {
    val stomp = sin(t * 7f).toFloat() * 7f * s
    // Mechanical articulated tail
    path.reset()
    path.moveTo(bx + 36f * s, by - 72f * s)
    path.lineTo(bx + 112f * s, by - 92f * s + sin(t * 5f).toFloat() * 10f * s)
    path.lineTo(bx + 102f * s, by - 58f * s)
    path.lineTo(bx + 34f * s, by - 36f * s)
    path.close()
    drawPath(path, body)
    drawPath(path, BossInk, style = Stroke(2.8f * s))
    // Exhaust pipe on back
    drawRoundRect(Color(0xFF2B2230), Offset(bx + 16f * s, by - 146f * s), Size(18f * s, 38f * s), CornerRadius(4f * s))
    drawCircle(accent.copy(alpha = 0.7f), 9f * s, Offset(bx + 25f * s, by - 152f * s - abs(sin(t * 9f).toFloat()) * 14f * s))
    // Heavy piston legs
    drawRoundRect(Color(0xFF332636), Offset(bx - 24f * s, by - 46f * s + stomp), Size(28f * s, 46f * s - stomp), CornerRadius(6f * s))
    drawRoundRect(Color(0xFF2A1D2D), Offset(bx + 12f * s, by - 44f * s - stomp), Size(30f * s, 44f * s + stomp), CornerRadius(6f * s))
    drawRoundRect(accent, Offset(bx - 30f * s, by - 12f * s), Size(38f * s, 12f * s), CornerRadius(4f * s))
    // Armored torso
    drawRoundRect(body, Offset(bx - 42f * s, by - 122f * s), Size(92f * s, 82f * s), CornerRadius(14f * s))
    drawRoundRect(accent, Offset(bx - 42f * s, by - 122f * s), Size(92f * s, 82f * s), CornerRadius(14f * s), style = Stroke(3.2f * s))
    // Furnace chest grate
    drawRoundRect(Color(0xFF1F1218), Offset(bx - 30f * s, by - 92f * s), Size(44f * s, 32f * s), CornerRadius(6f * s))
    for (g in 0 until 3) {
        drawRect(accent, Offset(bx - 24f * s + g * 12f * s, by - 88f * s), Size(7f * s, 24f * s))
    }
    // Mechanical jaw & head
    val jawOpen = (if (p2) 8f else 4f) * s + abs(sin(t * 6f).toFloat()) * 7f * s
    drawRoundRect(body, Offset(bx - 88f * s, by - 156f * s), Size(96f * s, 46f * s), CornerRadius(10f * s))
    drawRoundRect(Color(0xFF362436), Offset(bx - 84f * s, by - 110f * s + jawOpen), Size(72f * s, 18f * s), CornerRadius(5f * s))
    drawRoundRect(accent, Offset(bx - 88f * s, by - 156f * s), Size(96f * s, 46f * s), CornerRadius(10f * s), style = Stroke(3f * s))
    // Steel teeth
    for (k in 0 until 4) {
        val tx = bx - 80f * s + k * 14f * s
        path.reset()
        path.moveTo(tx, by - 110f * s); path.lineTo(tx + 5f * s, by - 99f * s); path.lineTo(tx + 10f * s, by - 110f * s); path.close()
        drawPath(path, Color.White)
    }
    // Glowing visor eye
    drawRoundRect(if (p2) BossRed else accent, Offset(bx - 74f * s, by - 142f * s), Size(32f * s, 12f * s), CornerRadius(3f * s))
    drawCircle(Color.White, 4f * s, Offset(bx - 64f * s, by - 136f * s))
}

/** 2. VELOCI-NINJA — Sleek crouched cyber-raptor with flowing emerald scarf & twin tail blades */
private fun DrawScope.drawVelociNinjaBoss(bx: Float, by: Float, s: Float, body: Color, accent: Color, t: Float, p2: Boolean, path: Path) {
    val sway = sin(t * 11f).toFloat() * 14f * s
    // Flowing twin ninja scarf tails
    path.reset()
    path.moveTo(bx + 8f * s, by - 104f * s)
    path.lineTo(bx + 98f * s, by - 122f * s + sway)
    path.lineTo(bx + 92f * s, by - 96f * s + sway * 0.7f)
    path.close()
    drawPath(path, accent)
    path.reset()
    path.moveTo(bx + 12f * s, by - 98f * s)
    path.lineTo(bx + 78f * s, by - 78f * s - sway * 0.6f)
    path.lineTo(bx + 70f * s, by - 64f * s - sway * 0.4f)
    path.close()
    drawPath(path, accent.copy(alpha = 0.85f))
    // Razor sickle tail
    path.reset()
    path.moveTo(bx + 24f * s, by - 58f * s)
    path.lineTo(bx + 96f * s, by - 46f * s)
    path.lineTo(bx + 114f * s, by - 66f * s)
    path.lineTo(bx + 82f * s, by - 28f * s)
    path.close()
    drawPath(path, body)
    drawPath(path, accent, style = Stroke(2.4f * s))
    // Agile crouching raptor legs
    val leg = sin(t * 14f).toFloat() * 12f * s
    drawLine(body, Offset(bx - 6f * s, by - 44f * s), Offset(bx - 24f * s + leg, by - 4f * s), 16f * s, StrokeCap.Round)
    drawLine(body, Offset(bx + 18f * s, by - 44f * s), Offset(bx + 10f * s - leg, by - 4f * s), 16f * s, StrokeCap.Round)
    // Sleek angled raptor torso
    withTransform({ rotate(-18f, pivot = Offset(bx, by - 70f * s)) }) {
        drawRoundRect(body, Offset(bx - 40f * s, by - 98f * s), Size(86f * s, 52f * s), CornerRadius(24f * s))
        drawRoundRect(accent, Offset(bx - 40f * s, by - 98f * s), Size(86f * s, 52f * s), CornerRadius(24f * s), style = Stroke(2.6f * s))
    }
    // Katana / scythe forearm
    path.reset()
    path.moveTo(bx - 30f * s, by - 68f * s)
    path.lineTo(bx - 92f * s, by - 56f * s)
    path.lineTo(bx - 76f * s, by - 44f * s)
    path.lineTo(bx - 24f * s, by - 58f * s)
    path.close()
    drawPath(path, Color(0xFFEAFEFF))
    drawPath(path, accent, style = Stroke(2f * s))
    // Narrow raptor head with headband
    path.reset()
    path.moveTo(bx - 96f * s, by - 102f * s)
    path.lineTo(bx - 34f * s, by - 134f * s)
    path.lineTo(bx + 18f * s, by - 118f * s)
    path.lineTo(bx + 8f * s, by - 88f * s)
    path.lineTo(bx - 78f * s, by - 84f * s)
    path.close()
    drawPath(path, body)
    drawPath(path, BossInk, style = Stroke(2.6f * s))
    // Headband & glowing slit visor
    drawRect(accent, Offset(bx - 46f * s, by - 122f * s), Size(60f * s, 10f * s))
    drawLine(if (p2) BossRed else BossCyan, Offset(bx - 68f * s, by - 104f * s), Offset(bx - 38f * s, by - 108f * s), 5.5f * s, StrokeCap.Round)
}

/** 3. TRICERA-BLITZ — Massive quadruped armored triceratops with giant frill & 3 crimson horns */
private fun DrawScope.drawTriceraBlitzBoss(bx: Float, by: Float, s: Float, body: Color, accent: Color, t: Float, p2: Boolean, path: Path) {
    val stomp = sin(t * 6f).toFloat() * 5f * s
    // 4 heavy armored legs
    for (lx in listOf(-42f, -10f, 26f, 52f)) {
        val off = if (lx < 10f) stomp else -stomp
        drawRoundRect(Color(0xFF28172A), Offset(bx + lx * s, by - 46f * s + off), Size(22f * s, 46f * s - off), CornerRadius(6f * s))
        drawRect(accent, Offset(bx + lx * s, by - 10f * s), Size(22f * s, 10f * s))
    }
    // Bulky quadruped body with spiked back plates
    drawRoundRect(body, Offset(bx - 48f * s, by - 108f * s), Size(122f * s, 72f * s), CornerRadius(24f * s))
    drawRoundRect(accent, Offset(bx - 48f * s, by - 108f * s), Size(122f * s, 72f * s), CornerRadius(24f * s), style = Stroke(3.2f * s))
    for (i in 0 until 4) {
        val px = bx - 8f * s + i * 20f * s
        path.reset()
        path.moveTo(px, by - 108f * s); path.lineTo(px + 9f * s, by - 128f * s); path.lineTo(px + 18f * s, by - 108f * s); path.close()
        drawPath(path, accent)
    }
    // Giant scalloped shield frill
    path.reset()
    path.moveTo(bx - 42f * s, by - 46f * s)
    path.lineTo(bx - 22f * s, by - 154f * s)
    path.lineTo(bx - 6f * s, by - 166f * s)
    path.lineTo(bx + 6f * s, by - 146f * s)
    path.lineTo(bx + 8f * s, by - 78f * s)
    path.close()
    drawPath(path, Color(0xFF562344))
    drawPath(path, accent, style = Stroke(3.8f * s))
    // Broad horned snout
    drawRoundRect(body, Offset(bx - 96f * s, by - 110f * s), Size(68f * s, 56f * s), CornerRadius(14f * s))
    drawRoundRect(BossInk, Offset(bx - 96f * s, by - 110f * s), Size(68f * s, 56f * s), CornerRadius(14f * s), style = Stroke(2.8f * s))
    // 2 huge brow horns + 1 nose horn
    path.reset()
    path.moveTo(bx - 52f * s, by - 108f * s)
    path.lineTo(bx - 128f * s, by - 146f * s)
    path.lineTo(bx - 48f * s, by - 88f * s)
    path.close()
    drawPath(path, if (p2) BossGold else Color(0xFFFFE9CF))
    drawPath(path, BossInk, style = Stroke(2.6f * s))
    path.reset()
    path.moveTo(bx - 88f * s, by - 84f * s)
    path.lineTo(bx - 116f * s, by - 110f * s)
    path.lineTo(bx - 76f * s, by - 72f * s)
    path.close()
    drawPath(path, accent)
    // Glowing eye
    drawCircle(if (p2) BossGold else accent, 7f * s, Offset(bx - 68f * s, by - 90f * s))
    drawCircle(Color.White, 3f * s, Offset(bx - 70f * s, by - 91f * s))
}

/** 4. PTERO-TORMENTA — Soaring storm pterosaur with huge flapping lightning membrane wings */
private fun DrawScope.drawPteroStormBoss(bx: Float, by: Float, s: Float, body: Color, accent: Color, t: Float, p2: Boolean, path: Path) {
    val flap = sin(t * (if (p2) 13f else 8.5f)).toFloat() * 44f * s
    // Far wing
    path.reset()
    path.moveTo(bx - 10f * s, by - 68f * s)
    path.lineTo(bx + 78f * s, by - 148f * s - flap * 0.7f)
    path.lineTo(bx + 42f * s, by - 50f * s)
    path.close()
    drawPath(path, body.copy(alpha = 0.78f))
    drawPath(path, accent, style = Stroke(2.6f * s))
    // Near massive flapping wing
    path.reset()
    path.moveTo(bx - 2f * s, by - 62f * s)
    path.lineTo(bx + 112f * s, by - 156f * s + flap)
    path.lineTo(bx + 94f * s, by - 78f * s + flap * 0.6f)
    path.lineTo(bx + 54f * s, by - 46f * s)
    path.close()
    drawPath(path, body)
    drawPath(path, accent, style = Stroke(3.4f * s))
    // Lightning vein along wing
    drawLine(BossGold, Offset(bx + 10f * s, by - 64f * s), Offset(bx + 90f * s, by - 134f * s + flap * 0.85f), 3f * s)
    // Torso & talons
    drawOval(body, Offset(bx - 40f * s, by - 92f * s), Size(80f * s, 44f * s))
    drawOval(accent, Offset(bx - 40f * s, by - 92f * s), Size(80f * s, 44f * s), style = Stroke(2.8f * s))
    drawLine(BossGold, Offset(bx + 18f * s, by - 54f * s), Offset(bx + 8f * s, by - 26f * s), 5f * s, StrokeCap.Round)
    drawLine(BossGold, Offset(bx + 30f * s, by - 54f * s), Offset(bx + 24f * s, by - 26f * s), 5f * s, StrokeCap.Round)
    // Sharp aerodynamic crest & long electric beak
    path.reset()
    path.moveTo(bx - 16f * s, by - 98f * s)
    path.lineTo(bx + 54f * s, by - 128f * s)
    path.lineTo(bx - 4f * s, by - 78f * s)
    path.close()
    drawPath(path, body)
    drawPath(path, accent, style = Stroke(2.6f * s))
    path.reset()
    path.moveTo(bx - 24f * s, by - 94f * s)
    path.lineTo(bx - 118f * s, by - 72f * s)
    path.lineTo(bx - 24f * s, by - 64f * s)
    path.close()
    drawPath(path, BossGold)
    drawPath(path, BossInk, style = Stroke(2.4f * s))
    // Glowing electric eye
    drawCircle(accent, 8f * s, Offset(bx - 30f * s, by - 82f * s))
    drawCircle(Color.White, 3.5f * s, Offset(bx - 32f * s, by - 83f * s))
}

/** 5. DRAKOBLOXXER — Iconic classic blocky red & gold Roblox dragon-dinosaur with crisp studs */
private fun DrawScope.drawDrakobloxxerBoss(bx: Float, by: Float, s: Float, body: Color, accent: Color, t: Float, p2: Boolean, path: Path) {
    val stomp = sin(t * 7.5f).toFloat() * 6f * s
    val brightRed = if (body == Color.White) Color.White else Color(0xFFE8332E)
    val darkBlock = if (body == Color.White) Color.White else Color(0xFF9C1A1B)
    // Segmented blocky tail
    for (seg in 0 until 4) {
        val sx = bx + (34f + seg * 20f) * s
        val sy = by - (54f + seg * 6f) * s + sin(t * 6f + seg).toFloat() * 6f * s
        val sz = (24f - seg * 3.5f) * s
        drawRect(if (seg % 2 == 0) brightRed else darkBlock, Offset(sx, sy), Size(sz, sz))
        drawRect(BossInk, Offset(sx, sy), Size(sz, sz), style = Stroke(2.4f * s))
        // Yellow spike stud on top
        path.reset()
        path.moveTo(sx + 2f * s, sy); path.lineTo(sx + sz * 0.5f, sy - 11f * s); path.lineTo(sx + sz - 2f * s, sy); path.close()
        drawPath(path, accent)
    }
    // Blocky legs
    drawRect(darkBlock, Offset(bx - 28f * s, by - 48f * s + stomp), Size(28f * s, 48f * s - stomp))
    drawRect(BossInk, Offset(bx - 28f * s, by - 48f * s + stomp), Size(28f * s, 48f * s - stomp), style = Stroke(2.8f * s))
    drawRect(brightRed, Offset(bx + 8f * s, by - 46f * s - stomp), Size(28f * s, 46f * s + stomp))
    drawRect(BossInk, Offset(bx + 8f * s, by - 46f * s - stomp), Size(28f * s, 46f * s + stomp), style = Stroke(2.8f * s))
    // Main cube torso with classic Roblox belly plates
    drawRect(brightRed, Offset(bx - 42f * s, by - 116f * s), Size(86f * s, 72f * s))
    drawRect(BossInk, Offset(bx - 42f * s, by - 116f * s), Size(86f * s, 72f * s), style = Stroke(3.2f * s))
    drawRect(accent.copy(alpha = 0.9f), Offset(bx - 42f * s, by - 96f * s), Size(24f * s, 48f * s))
    drawRect(BossInk, Offset(bx - 42f * s, by - 96f * s), Size(24f * s, 48f * s), style = Stroke(2f * s))
    // Crisp square jaw & blocky head
    val jaw = (if (p2) 10f else 5f) * s + abs(sin(t * 7f).toFloat()) * 6f * s
    drawRect(brightRed, Offset(bx - 92f * s, by - 166f * s), Size(102f * s, 50f * s))
    drawRect(BossInk, Offset(bx - 92f * s, by - 166f * s), Size(102f * s, 50f * s), style = Stroke(3.2f * s))
    drawRect(darkBlock, Offset(bx - 88f * s, by - 116f * s + jaw), Size(74f * s, 20f * s))
    drawRect(BossInk, Offset(bx - 88f * s, by - 116f * s + jaw), Size(74f * s, 20f * s), style = Stroke(2.8f * s))
    // Classic golden dorsal spikes row
    for (i in 0 until 4) {
        val spx = bx - 84f * s + i * 24f * s
        path.reset()
        path.moveTo(spx, by - 166f * s); path.lineTo(spx + 10f * s, by - 196f * s); path.lineTo(spx + 20f * s, by - 166f * s); path.close()
        drawPath(path, accent)
        drawPath(path, BossInk, style = Stroke(2.4f * s))
    }
    // White blocky teeth
    for (k in 0 until 4) {
        drawRect(Color.White, Offset(bx - 84f * s + k * 16f * s, by - 116f * s), Size(9f * s, 11f * s))
    }
    // Fierce glowing square yellow eyes
    drawRect(if (p2) Color.White else BossGold, Offset(bx - 76f * s, by - 150f * s), Size(22f * s, 15f * s))
    drawRect(BossInk, Offset(bx - 76f * s, by - 150f * s), Size(22f * s, 15f * s), style = Stroke(2.2f * s))
    drawRect(BossInk, Offset(bx - 72f * s, by - 146f * s), Size(7f * s, 7f * s))
}

/** 6. MAMUTE-COLOSSO — Towering shaggy tundra mammoth with giant curved ivory tusks & frost crown */
private fun DrawScope.drawMammothColossusBoss(bx: Float, by: Float, s: Float, body: Color, accent: Color, t: Float, p2: Boolean, path: Path) {
    val stomp = sin(t * 4.5f).toFloat() * 5f * s
    // Massive pillar legs
    for (lx in listOf(-36f, 2f, 36f)) {
        val off = if (lx == 2f) -stomp else stomp
        drawRoundRect(Color(0xFF28374E), Offset(bx + lx * s, by - 58f * s + off), Size(32f * s, 58f * s - off), CornerRadius(8f * s))
        drawRect(accent, Offset(bx + lx * s, by - 12f * s), Size(32f * s, 12f * s))
    }
    // Towering arched shaggy fur body
    drawOval(body, Offset(bx - 56f * s, by - 166f * s), Size(146f * s, 122f * s))
    drawOval(accent.copy(alpha = 0.7f), Offset(bx - 56f * s, by - 166f * s), Size(146f * s, 122f * s), style = Stroke(3.2f * s))
    // Frozen crystal spikes along shoulder hump
    for (i in 0 until 4) {
        val cx = bx - 22f * s + i * 24f * s
        path.reset()
        path.moveTo(cx, by - 152f * s); path.lineTo(cx + 10f * s, by - 188f * s); path.lineTo(cx + 22f * s, by - 150f * s); path.close()
        drawPath(path, if (p2) BossCyan else accent)
        drawPath(path, BossInk, style = Stroke(2.2f * s))
    }
    // Head dome + shaggy bangs
    drawCircle(body, 48f * s, Offset(bx - 48f * s, by - 124f * s))
    drawCircle(BossInk, 48f * s, Offset(bx - 48f * s, by - 124f * s), style = Stroke(3f * s))
    // Swinging muscular trunk
    val trunkSwing = sin(t * 5.2f).toFloat() * 14f * s
    path.reset()
    path.moveTo(bx - 80f * s, by - 124f * s)
    path.quadraticTo(bx - 122f * s, by - 92f * s, bx - 106f * s + trunkSwing, by - 44f * s)
    drawPath(path, body, style = Stroke(22f * s, cap = StrokeCap.Round))
    drawPath(path, BossInk, style = Stroke(4f * s, cap = StrokeCap.Round))
    // Enormous sweeping curved ivory tusks
    path.reset()
    path.moveTo(bx - 70f * s, by - 108f * s)
    path.quadraticTo(bx - 142f * s, by - 78f * s, bx - 128f * s, by - 152f * s)
    drawPath(path, Color(0xFFFFF8E8), style = Stroke(12f * s, cap = StrokeCap.Round))
    drawPath(path, BossInk, style = Stroke(2.8f * s, cap = StrokeCap.Round))
    // Glowing tundra eye
    drawCircle(accent, 7f * s, Offset(bx - 64f * s, by - 134f * s))
    drawCircle(Color.White, 3f * s, Offset(bx - 66f * s, by - 135f * s))
}

/** 7. MECHA-ASTEROIDE — Colossal floating cosmic orb surrounded by rotating asteroid shields & twin plasma cannons */
private fun DrawScope.drawMechaAsteroidBoss(bx: Float, by: Float, s: Float, body: Color, accent: Color, t: Float, p2: Boolean, path: Path) {
    val cy = by - 94f * s
    // Outer rotating energy ring
    drawCircle(accent.copy(alpha = 0.25f), 96f * s, Offset(bx, cy), style = Stroke(12f * s))
    drawCircle(accent, 88f * s, Offset(bx, cy), style = Stroke(3.4f * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f * s, 14f * s), t * 90f)))
    // 4 orbiting armored asteroid shields
    val orbitCount = if (p2) 5 else 4
    for (i in 0 until orbitCount) {
        val ang = t * (if (p2) 2.5f else 1.7f) + i * (6.28318f / orbitCount)
        val ox = bx + cos(ang) * 88f * s
        val oy = cy + sin(ang) * 76f * s
        drawCircle(body, 17f * s, Offset(ox, oy))
        drawCircle(accent, 17f * s, Offset(ox, oy), style = Stroke(2.6f * s))
        drawCircle(BossGold, 6f * s, Offset(ox, oy))
    }
    // Twin forward plasma cannons
    drawRoundRect(Color(0xFF3E2B6E), Offset(bx - 96f * s, cy - 36f * s), Size(54f * s, 20f * s), CornerRadius(6f * s))
    drawRoundRect(Color(0xFF3E2B6E), Offset(bx - 96f * s, cy + 16f * s), Size(54f * s, 20f * s), CornerRadius(6f * s))
    drawCircle(BossCyan, 9f * s, Offset(bx - 96f * s, cy - 26f * s))
    drawCircle(BossCyan, 9f * s, Offset(bx - 96f * s, cy + 26f * s))
    // Armored asteroid core sphere
    path.reset()
    for (k in 0 until 8) {
        val a = k * (6.28318f / 8f)
        val r = (if (k % 2 == 0) 64f else 56f) * s
        val px = bx + cos(a) * r
        val py = cy + sin(a) * r
        if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, body)
    drawPath(path, accent, style = Stroke(4f * s))
    // Blazing solar core eye
    drawCircle(if (p2) BossRed else BossOrange, 26f * s, Offset(bx - 12f * s, cy))
    drawCircle(BossGold, 16f * s, Offset(bx - 14f * s, cy))
    drawCircle(Color.White, 7f * s, Offset(bx - 16f * s, cy))
}

/** 8. DILO-ÁCIDO — Venom-frilled agile dilophosaurus with glowing acid sacs */
private fun DrawScope.drawDiloToxicBoss(bx: Float, by: Float, s: Float, body: Color, accent: Color, t: Float, p2: Boolean, path: Path) {
    val sway = sin(t * 9f).toFloat() * 10f * s
    // Whip-like tail
    path.reset()
    path.moveTo(bx + 24f * s, by - 58f * s); path.lineTo(bx + 106f * s, by - 76f * s + sway); path.lineTo(bx + 24f * s, by - 36f * s); path.close()
    drawPath(path, body); drawPath(path, BossInk, style = Stroke(2.4f * s))
    drawRoundRect(Color(0xFF143520), Offset(bx - 20f * s, by - 46f * s), Size(20f * s, 46f * s), CornerRadius(6f * s))
    drawRoundRect(body, Offset(bx + 10f * s, by - 46f * s), Size(20f * s, 46f * s), CornerRadius(6f * s))
    drawRoundRect(body, Offset(bx - 36f * s, by - 102f * s), Size(74f * s, 60f * s), CornerRadius(18f * s))
    // Massive glowing flared toxic frill!
    val frillPulse = 1f + abs(sin(t * 10f).toFloat()) * (if (p2) 0.28f else 0.16f)
    drawOval(accent, Offset(bx - 58f * s, by - 164f * s), Size(56f * s * frillPulse, 74f * s * frillPulse))
    drawOval(BossInk, Offset(bx - 58f * s, by - 164f * s), Size(56f * s * frillPulse, 74f * s * frillPulse), style = Stroke(3f * s))
    drawRoundRect(body, Offset(bx - 88f * s, by - 150f * s), Size(56f * s, 34f * s), CornerRadius(12f * s))
    drawOval(accent, Offset(bx - 76f * s, by - 166f * s), Size(32f * s, 20f * s))
    drawCircle(Color.White, 7f * s, Offset(bx - 72f * s, by - 134f * s))
    drawCircle(BossInk, 3f * s, Offset(bx - 74f * s, by - 134f * s))
}

/** 9. ESTEGO-PRISMA — Giant crystal-plated stegosaurus shooting rainbow prisms */
private fun DrawScope.drawStegoPrismBoss(bx: Float, by: Float, s: Float, body: Color, accent: Color, t: Float, p2: Boolean, path: Path) {
    val stomp = sin(t * 5.5f).toFloat() * 5f * s
    for (lx in listOf(-38f, -6f, 28f, 54f)) {
        drawRoundRect(Color(0xFF2E184A), Offset(bx + lx * s, by - 44f * s + (if (lx < 10f) stomp else -stomp)), Size(20f * s, 44f * s), CornerRadius(5f * s))
    }
    // 5 luminous prism plates along arch
    for (i in 0 until 5) {
        val px = bx - 46f * s + i * 24f * s
        val col = if (i % 2 == 0) accent else BossCyan
        path.reset()
        path.moveTo(px, by - 102f * s); path.lineTo(px + 12f * s, by - (154f + (i % 2) * 14f) * s); path.lineTo(px + 24f * s, by - 102f * s); path.close()
        drawPath(path, col); drawPath(path, BossInk, style = Stroke(2.4f * s))
    }
    drawOval(body, Offset(bx - 56f * s, by - 114f * s), Size(134f * s, 74f * s))
    drawOval(accent, Offset(bx - 56f * s, by - 114f * s), Size(134f * s, 74f * s), style = Stroke(3f * s))
    drawRoundRect(body, Offset(bx - 96f * s, by - 98f * s), Size(52f * s, 34f * s), CornerRadius(12f * s))
    drawCircle(if (p2) BossGold else BossCyan, 7f * s, Offset(bx - 76f * s, by - 82f * s))
}

/** 10. ESPINO-ABISSAL — Colossal oceanic spinosaurus with towering glowing hydro-sail */
private fun DrawScope.drawSpinoLeviathanBoss(bx: Float, by: Float, s: Float, body: Color, accent: Color, t: Float, p2: Boolean, path: Path) {
    val sway = sin(t * 7f).toFloat() * 10f * s
    // Giant fin sail
    path.reset()
    path.moveTo(bx - 36f * s, by - 108f * s)
    path.quadraticTo(bx + 12f * s, by - 216f * s, bx + 54f * s, by - 94f * s)
    path.close()
    drawPath(path, accent); drawPath(path, BossInk, style = Stroke(3.2f * s))
    // Paddle tail
    path.reset()
    path.moveTo(bx + 36f * s, by - 64f * s); path.lineTo(bx + 126f * s, by - 82f * s + sway); path.lineTo(bx + 120f * s, by - 36f * s + sway); path.close()
    drawPath(path, body); drawPath(path, accent, style = Stroke(2.4f * s))
    drawRoundRect(body, Offset(bx - 42f * s, by - 114f * s), Size(92f * s, 68f * s), CornerRadius(18f * s))
    drawRoundRect(Color(0xFF0A2838), Offset(bx - 22f * s, by - 46f * s), Size(24f * s, 46f * s), CornerRadius(6f * s))
    drawRoundRect(body, Offset(bx + 14f * s, by - 46f * s), Size(24f * s, 46f * s), CornerRadius(6f * s))
    // Crocodilian long snout
    drawRoundRect(body, Offset(bx - 108f * s, by - 144f * s), Size(86f * s, 32f * s), CornerRadius(10f * s))
    drawRoundRect(BossInk, Offset(bx - 108f * s, by - 144f * s), Size(86f * s, 32f * s), CornerRadius(10f * s), style = Stroke(2.8f * s))
    drawCircle(if (p2) BossGold else BossCyan, 7.5f * s, Offset(bx - 64f * s, by - 130f * s))
}

/** 11. CARNO-INFERNO — Blazing crimson bull-horned speed predator */
private fun DrawScope.drawCarnoInfernoBoss(bx: Float, by: Float, s: Float, body: Color, accent: Color, t: Float, p2: Boolean, path: Path) {
    val dashTilt = sin(t * 12f).toFloat() * 6f * s
    drawRoundRect(Color(0xFF3A0D0D), Offset(bx - 18f * s, by - 48f * s), Size(22f * s, 48f * s), CornerRadius(6f * s))
    drawRoundRect(body, Offset(bx + 14f * s, by - 48f * s), Size(22f * s, 48f * s), CornerRadius(6f * s))
    drawRoundRect(body, Offset(bx - 44f * s, by - 118f * s + dashTilt * 0.4f), Size(86f * s, 72f * s), CornerRadius(16f * s))
    drawRoundRect(accent, Offset(bx - 44f * s, by - 118f * s + dashTilt * 0.4f), Size(86f * s, 72f * s), CornerRadius(16f * s), style = Stroke(3.2f * s))
    drawRoundRect(body, Offset(bx - 92f * s, by - 156f * s), Size(68f * s, 48f * s), CornerRadius(14f * s))
    // Giant sweeping bull horns
    path.reset()
    path.moveTo(bx - 52f * s, by - 154f * s); path.lineTo(bx - 92f * s, by - 196f * s); path.lineTo(bx - 36f * s, by - 150f * s); path.close()
    drawPath(path, BossGold); drawPath(path, BossInk, style = Stroke(2.4f * s))
    drawCircle(if (p2) Color.White else BossGold, 8f * s, Offset(bx - 70f * s, by - 134f * s))
}

/** 12. ANQUILO-FORTALEZA — Massive spiked iron fortress ankylosaur with turret & wrecking club */
private fun DrawScope.drawAnkyloFortressBoss(bx: Float, by: Float, s: Float, body: Color, accent: Color, t: Float, p2: Boolean, path: Path) {
    val clubSwing = sin(t * 7f).toFloat() * 14f * s
    // Giant spiked wrecking ball tail
    drawLine(body, Offset(bx + 52f * s, by - 42f * s), Offset(bx + 124f * s, by - 58f * s + clubSwing), 14f * s, StrokeCap.Round)
    drawCircle(accent, 22f * s, Offset(bx + 126f * s, by - 58f * s + clubSwing))
    drawCircle(BossInk, 22f * s, Offset(bx + 126f * s, by - 58f * s + clubSwing), style = Stroke(3f * s))
    // Armored shell dome + fortress turret
    drawOval(body, Offset(bx - 56f * s, by - 116f * s), Size(146f * s, 84f * s))
    drawOval(accent, Offset(bx - 56f * s, by - 116f * s), Size(146f * s, 84f * s), style = Stroke(3.6f * s))
    drawRoundRect(Color(0xFF2B221E), Offset(bx - 24f * s, by - 144f * s), Size(56f * s, 32f * s), CornerRadius(8f * s))
    drawRoundRect(Color(0xFF2B221E), Offset(bx - 76f * s, by - 134f * s), Size(58f * s, 14f * s), CornerRadius(4f * s))
    drawCircle(if (p2) BossRed else BossCyan, 6f * s, Offset(bx - 76f * s, by - 127f * s))
    // Horned face
    drawRoundRect(body, Offset(bx - 96f * s, by - 82f * s), Size(58f * s, 44f * s), CornerRadius(10f * s))
    drawCircle(accent, 7f * s, Offset(bx - 76f * s, by - 64f * s))
}
