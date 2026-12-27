package com.example.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CreamText
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.CyanDash
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Looping animated mini-video demonstration showing both the dino's Passive and 100% Fury Skill.
 */
@Composable
fun PowerPreviewCanvas(
    skin: DinoSkin,
    charSkin: CharacterSkinDef?,
    ability: DinoAbilityDef,
    isMastered: Boolean,
    modifier: Modifier = Modifier,
) {
    var animTime by remember(skin.id) { mutableFloatStateOf(0f) }

    LaunchedEffect(skin.id) {
        while (true) {
            delay(16L)
            animTime += 0.016f
        }
    }

    // 6-second cycle: 0..3s = PASSIVA in action, 3..6s = HABILIDADE 100% FÚRIA
    val cycle = animTime % 6f
    val isFuryPhase = cycle >= 3f
    val phaseT = (cycle % 3f) / 3f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp),
        shape = RoundedCornerShape(16.dp),
        color = ObsidianNight,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            if (isFuryPhase) listOf(Color(0xFF2B122C), Color(0xFF14081A))
                            else listOf(Color(0xFF102A3A), Color(0xFF0A1624)),
                        ),
                    ),
            ) {
                val w = size.width
                val h = size.height
                val groundY = h * 0.80f
                val s = (h / 180f).coerceAtLeast(0.62f)
                val scroll = animTime * 210f

                // Ground grid line
                drawRect(Color(0xFF1D3342), Offset(0f, groundY), Size(w, h - groundY))
                drawLine(
                    if (isFuryPhase) AmberGold else CyanDash,
                    Offset(0f, groundY),
                    Offset(w, groundY),
                    3f * s,
                )
                for (i in 0 until 10) {
                    val gx = ((i * 64f - scroll) % w + w) % w
                    drawLine(
                        Color.White.copy(alpha = 0.16f),
                        Offset(gx, groundY + 8f * s),
                        Offset(gx + 18f * s, groundY + 8f * s),
                        2f * s,
                    )
                }

                val dinoX = w * 0.22f
                val demoDuck = !isFuryPhase && ability.previewStyle == PowerPreviewStyle.LOW_CARAPACE
                val demoJump = if (!isFuryPhase && (ability.previewStyle == PowerPreviewStyle.STORM_FLIGHT || ability.previewStyle == PowerPreviewStyle.CRANIAL_METEOR)) {
                    abs(sin(phaseT * 3.14159f)) * 42f * s
                } else 0f

                // Demo hazard or projectile reaction depending on style & phase
                if (!isFuryPhase) {
                    when (ability.previewStyle) {
                        PowerPreviewStyle.HORN_SMASH -> {
                            val wallX = w * (0.85f - phaseT * 0.72f)
                            if (wallX > dinoX + 46f * s) {
                                drawRoundRect(Color(0xFF8C532B), Offset(wallX, groundY - 64f * s), Size(28f * s, 64f * s), CornerRadius(6f * s))
                            } else {
                                // Shattered wood burst!
                                for (p in 0 until 6) {
                                    val px = dinoX + 58f * s + (p - 2) * 14f * phaseT * s
                                    val py = groundY - 38f * s - abs(sin(p * 1.4f)) * 28f * s
                                    drawCircle(AmberGold, 4.5f * s, Offset(px, py))
                                }
                            }
                        }
                        PowerPreviewStyle.LOW_CARAPACE -> {
                            val beamX = w * (0.9f - phaseT * 0.9f)
                            drawRoundRect(Color(0xFFFF4663), Offset(beamX, groundY - 64f * s), Size(54f * s, 14f * s), CornerRadius(6f * s))
                        }
                        PowerPreviewStyle.AMBER_PULSE, PowerPreviewStyle.CHRISTMAS_GIFT -> {
                            for (a in 0 until 4) {
                                val angle = animTime * 2f + a * 1.5f
                                val ax = w * 0.65f - phaseT * (w * 0.35f) + cos(angle) * 14f
                                val ay = groundY - 34f * s + sin(angle) * 14f
                                drawCircle(if (ability.previewStyle == PowerPreviewStyle.CHRISTMAS_GIFT) Color(0xFFFFD84D) else AmberGold, 6f * s, Offset(ax, ay))
                            }
                        }
                        PowerPreviewStyle.ACID_SPIT, PowerPreviewStyle.BLOCK_BREATH, PowerPreviewStyle.COSMIC_COMET, PowerPreviewStyle.SPIKE_COUNTER -> {
                            val px = dinoX + 68f * s + phaseT * (w * 0.56f)
                            val py = groundY - 44f * s
                            val shotCol = when (ability.previewStyle) {
                                PowerPreviewStyle.ACID_SPIT -> Color(0xFF9BFF38)
                                PowerPreviewStyle.COSMIC_COMET -> Color(0xFFB56BFF)
                                PowerPreviewStyle.BLOCK_BREATH -> Color(0xFFFF6B2B)
                                else -> CyanDash
                            }
                            drawCircle(shotCol, 8f * s, Offset(px, py))
                            drawCircle(Color.White, 3.5f * s, Offset(px, py))
                        }
                        else -> {
                            val orbX = w * 0.72f
                            drawCircle(skin.accent.copy(alpha = 0.25f), 26f * s + sin(animTime * 8f) * 4f, Offset(orbX, groundY - 42f * s))
                            drawCircle(skin.accent, 11f * s, Offset(orbX, groundY - 42f * s))
                        }
                    }
                } else {
                    // 100% FURY phase showcase: radial ring + burst projectiles!
                    val pulseR = (26f + phaseT * 110f) * s
                    drawCircle(
                        AmberGold.copy(alpha = (1f - phaseT) * 0.85f),
                        pulseR,
                        Offset(dinoX + 26f * s, groundY - 34f * s),
                        style = Stroke(4.5f * s),
                    )
                    for (k in -1..2) {
                        val shotX = dinoX + 58f * s + phaseT * (w * 0.68f)
                        val shotY = groundY - (34f + k * 14f) * s
                        drawCircle(skin.accent, 7f * s, Offset(shotX, shotY))
                        drawCircle(Color.White, 3f * s, Offset(shotX, shotY))
                    }
                }

                // Draw Mini Target Boss / Dummy on far right
                val dummyX = w * 0.84f
                val dummyFlash = isFuryPhase && phaseT > 0.45f
                drawRoundRect(
                    if (dummyFlash) Color.White else Color(0xFF42304C),
                    Offset(dummyX, groundY - 62f * s),
                    Size(36f * s, 62f * s),
                    CornerRadius(8f * s),
                )
                drawCircle(
                    if (dummyFlash) Color(0xFFFF4663) else AmberGold,
                    5f * s,
                    Offset(dummyX + 10f * s, groundY - 44f * s),
                )

                // Draw the dinosaur sprite itself!
                drawDinoSprite(
                    x = dinoX,
                    groundY = groundY - demoJump,
                    scale = s * 0.92f,
                    skin = skin,
                    charSkin = charSkin,
                    animTime = animTime,
                    ducking = demoDuck,
                    airborne = demoJump > 4f,
                    squashX = 1f,
                    squashY = 1f,
                    alpha = 1f,
                    silhouetteColor = null,
                    outlineOverride = null,
                    overdrive = isFuryPhase,
                    shield = ability.previewStyle == PowerPreviewStyle.LOW_CARAPACE || ability.previewStyle == PowerPreviewStyle.FROST_NOVA,
                    crown = isMastered,
                    isMastered = isMastered,
                )
            }

            // Live overlay badge + step indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = (if (isFuryPhase) AmberGold else CyanDash).copy(alpha = 0.22f),
                ) {
                    Text(
                        text = if (isFuryPhase) "▶ HABILIDADE 100% FÚRIA: ${ability.furyTitle.uppercase()}" else "▶ PASSIVA: ${ability.passiveTitle.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = if (isFuryPhase) AmberGold else CyanDash,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DinoEmerald.copy(alpha = 0.2f),
                ) {
                    Text(
                        text = "PRÉVIA AO VIVO",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = CreamText,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = if (isFuryPhase) "Fúria 100%: Ativa ${ability.furyTitle}!" else ability.passiveDesc,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CreamText.copy(alpha = 0.92f),
                    maxLines = 1,
                )
            }
        }
    }
}
