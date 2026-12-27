package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameCatalog
import com.example.game.StorySlide
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CreamText
import com.example.ui.theme.CyanDash
import com.example.ui.theme.DuskSurface
import com.example.ui.theme.EpicViolet
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SolarOrange
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IntroStoryScreen(
    onFinish: () -> Unit,
    onBack: () -> Unit,
) {
    StoryCutsceneScreen(
        slides = GameCatalog.introStorySlides,
        finishLabel = "COMEÇAR!",
        rewardBannerText = "Caderno da Shelly disponível no Lobby!",
        showRewardBanner = true,
        onFinish = onFinish,
        onBack = onBack,
    )
}

@Composable
fun StoryEndingScreen(
    alreadySeen: Boolean,
    onFinish: () -> Unit,
    onBack: () -> Unit,
) {
    StoryCutsceneScreen(
        slides = GameCatalog.shellyEndingSlides,
        finishLabel = "IR PARA ESCAVAÇÃO!",
        rewardBannerText = "+1 Moeda de Fóssil • Escavação, Fósseis & Maestrias liberados!",
        showRewardBanner = !alreadySeen,
        onFinish = onFinish,
        onBack = onBack,
    )
}

@Composable
fun FutureSecretEndingScreen(
    onFinish: () -> Unit,
    onBack: () -> Unit,
) {
    StoryCutsceneScreen(
        slides = GameCatalog.futureSecretEndingSlides,
        finishLabel = "EXPLORAR FUTURO 3042!",
        rewardBannerText = "Modo FUTURO 3042 & Skins Cibernéticas 3042 desbloqueados!",
        showRewardBanner = true,
        onFinish = onFinish,
        onBack = onBack,
    )
}

@Composable
fun StoryCutsceneScreen(
    slides: List<StorySlide>,
    finishLabel: String,
    rewardBannerText: String,
    showRewardBanner: Boolean,
    onFinish: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var index by remember(slides) { mutableIntStateOf(0) }
    val slide = slides[index]
    val isLast = index == slides.lastIndex

    val inf = rememberInfiniteTransition(label = "portal")
    val portalRot by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "portal_rot",
    )
    val pulse by inf.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1700), RepeatMode.Reverse),
        label = "portal_pulse",
    )

    val bgColors = if (slide.isFutureScene) {
        listOf(Color(0xFF0E1B42), Color(0xFF281259), ObsidianNight)
    } else {
        listOf(Color(0xFF1B3A32), Color(0xFF2E1E40), ObsidianNight)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(bgColors))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Animated stars & glowing futuristic time portal backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.28f
            val cy = h * 0.52f

            // Ambient twinkling stars
            for (i in 0 until 32) {
                val sx = ((i * 197 + 43) % 1000) / 1000f * w
                val sy = ((i * 313 + 71) % 1000) / 1000f * h
                val alpha = 0.25f + 0.45f * sin(portalRot * 0.04f + i).toFloat().coerceAtLeast(0f)
                drawCircle(
                    color = if (i % 3 == 0) CyanDash.copy(alpha = alpha) else AmberGold.copy(alpha = alpha * 0.85f),
                    radius = if (i % 4 == 0) 3.5f else 2f,
                    center = Offset(sx, sy),
                )
            }

            if (slide.isFutureScene) {
                val baseR = h * 0.36f * pulse
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(CyanDash.copy(alpha = 0.38f), EpicViolet.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = baseR * 1.45f,
                    ),
                    radius = baseR * 1.45f,
                    center = Offset(cx, cy),
                )
                rotate(portalRot, pivot = Offset(cx, cy)) {
                    drawCircle(
                        color = CyanDash.copy(alpha = 0.72f),
                        radius = baseR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 6f),
                    )
                    for (k in 0 until 8) {
                        val a = Math.toRadians((k * 45).toDouble())
                        val px = cx + cos(a).toFloat() * baseR
                        val py = cy + sin(a).toFloat() * baseR
                        drawCircle(color = if (k % 2 == 0) AmberGold else CyanDash, radius = 6f, center = Offset(px, py))
                    }
                }
                rotate(-portalRot * 1.5f, pivot = Offset(cx, cy)) {
                    drawCircle(
                        color = EpicViolet.copy(alpha = 0.82f),
                        radius = baseR * 0.74f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 5f),
                    )
                }
            }
        }

        // Top close button
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .testTag("story_close_button"),
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Fechar história", tint = CreamText)
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            // Left: Shelly inside time portal
            Box(
                modifier = Modifier.weight(0.85f),
                contentAlignment = Alignment.Center,
            ) {
                ShellyShopkeeperCanvas(
                    sizeDp = 128.dp,
                    moodHappy = true,
                )
            }

            // Right: Story Dialogue Box
            Surface(
                color = DuskSurface.copy(alpha = 0.92f),
                border = BorderStroke(2.dp, if (slide.isFutureScene) CyanDash else AmberGold),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1.35f),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = (if (slide.isFutureScene) CyanDash else AmberGold).copy(alpha = 0.22f),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = slide.speaker,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                                color = if (slide.isFutureScene) CyanDash else AmberGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(slides.size) { i ->
                                Box(
                                    modifier = Modifier
                                        .size(width = if (i == index) 20.dp else 8.dp, height = 8.dp)
                                        .clip(CircleShape)
                                        .background(if (i == index) AmberGold else MutedSand.copy(alpha = 0.35f)),
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = slide,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "story_slide",
                    ) { s ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = s.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (s.isFutureScene) CyanDash else AmberGold,
                            )
                            Text(
                                text = s.text,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                color = CreamText,
                            )
                        }
                    }

                    if (isLast && showRewardBanner) {
                        Surface(
                            color = AmberGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.5.dp, AmberGold),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = AmberGold, modifier = Modifier.size(20.dp))
                                Text(
                                    text = rewardBannerText,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = AmberGold,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (isLast) onFinish() else index++
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLast) AmberGold else SolarOrange,
                            contentColor = ObsidianNight,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("story_next_button"),
                    ) {
                        Text(
                            text = if (isLast) finishLabel else "PRÓXIMO",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        }
    }
}
