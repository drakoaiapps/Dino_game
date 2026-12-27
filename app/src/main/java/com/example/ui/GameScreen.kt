package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.CardDef
import com.example.game.GameCanvas
import com.example.game.GameEngine
import com.example.game.GameHudState
import com.example.game.GameMode
import com.example.game.GamePhase
import com.example.game.TutorialStep
import com.example.game.WorldEventType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSlate
import com.example.ui.theme.CreamText
import com.example.ui.theme.CyanDash
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.DuskSurface
import com.example.ui.theme.EpicViolet
import com.example.ui.theme.LavaCrimson
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SolarOrange
import java.util.Locale
import kotlin.math.abs

@Composable
fun GameScreen(
    engine: GameEngine,
    hud: GameHudState,
    onJump: () -> Unit,
    onDuckChanged: (Boolean) -> Unit,
    onDash: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRetry: () -> Unit,
    onPickCard: (CardDef) -> Unit,
    onSkipTutorial: () -> Unit = {},
    onBackToMenu: () -> Unit,
) {
    BackHandler {
        when (hud.phase) {
            GamePhase.PLAYING -> onPause()
            GamePhase.PAUSED -> onResume()
            else -> onBackToMenu()
        }
    }

    val hudBg = ObsidianNight.copy(alpha = 0.72f)
    val hudBorder = AmberGold.copy(alpha = 0.42f)
    var lastTapUpTime by remember { mutableLongStateOf(0L) }
    val isClassic = hud.mode == GameMode.CLASSIC
    val dashReady = hud.dashCooldownSeconds <= 0.02f
    val dashLabel = when {
        dashReady && hud.superNovaReady -> "NOVA PRONTA"
        dashReady -> "DASH PRONTO"
        else -> String.format(Locale.US, "DASH %.1fs", hud.dashCooldownSeconds)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fullscreen Button-Free Gesture Surface + Vibrant Prehistoric Game Canvas
        GameCanvas(
            engine = engine,
            frameTick = hud.frameTick,
            modifier = Modifier
                .fillMaxSize()
                .testTag("game_gesture_surface")
                .pointerInput(hud.phase) {
                    if (hud.phase != GamePhase.PLAYING) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downTime = System.currentTimeMillis()
                        val startX = down.position.x
                        val startY = down.position.y

                        var actionTriggered = false
                        var duckHeld = false
                        var dashTriggeredOnDown = false

                        // Double-tap (2 quick clicks) triggers DASH immediately (Chaos mode only)!
                        if (!isClassic && downTime - lastTapUpTime <= 280L) {
                            dashTriggeredOnDown = true
                            actionTriggered = true
                            lastTapUpTime = 0L
                            onDash()
                        }

                        while (true) {
                            val event = awaitPointerEvent()
                            val active = event.changes.firstOrNull { it.id == down.id }
                            if (active == null || !active.pressed) {
                                if (duckHeld) {
                                    onDuckChanged(false)
                                } else if (!actionTriggered) {
                                    onJump()
                                    lastTapUpTime = System.currentTimeMillis()
                                } else if (!dashTriggeredOnDown) {
                                    lastTapUpTime = 0L
                                }
                                break
                            }

                            val dx = active.position.x - startX
                            val dy = active.position.y - startY

                            if (!actionTriggered) {
                                when {
                                    // Swipe right/forward -> DASH (Chaos mode only)
                                    !isClassic && dx > 34f && dx > abs(dy) * 1.05f -> {
                                        actionTriggered = true
                                        lastTapUpTime = 0L
                                        onDash()
                                    }
                                    // Swipe up -> JUMP
                                    dy < -24f && abs(dy) >= abs(dx) -> {
                                        actionTriggered = true
                                        lastTapUpTime = 0L
                                        onJump()
                                    }
                                    // Swipe down -> DUCK / FAST-FALL SLAM (Chaos mode only!)
                                    !isClassic && dy > 24f && abs(dy) >= abs(dx) -> {
                                        actionTriggered = true
                                        duckHeld = true
                                        lastTapUpTime = 0L
                                        onDuckChanged(true)
                                    }
                                }
                            }
                        }
                    }
                },
        )

        // Colorful High-Contrast Landscape Top HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Left: Score, Distance, Amber, Hearts & Shield
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        color = hudBg,
                        border = BorderStroke(1.5.dp, hudBorder),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = "%05d".format(hud.score),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                                    letterSpacing = 1.sp,
                                ),
                                color = CreamText,
                            )
                            Text(
                                text = "${hud.distanceMeters}m",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedSand,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Diamond,
                                    contentDescription = stringResource(R.string.label_amber),
                                    tint = AmberGold,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "${hud.amberEarned}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberGold,
                                )
                            }
                            if (hud.christmasStarsEarned > 0) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.Star,
                                        contentDescription = "Estrelas de Natal",
                                        tint = LavaCrimson,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "${hud.christmasStarsEarned}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CreamText,
                                    )
                                }
                            }
                        }
                    }

                    // Hearts & Shield inline
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(hud.maxHearts.coerceAtMost(7)) { idx ->
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = if (idx < hud.hearts) LavaCrimson else CreamText.copy(alpha = 0.22f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        if (hud.shieldReady) {
                            Spacer(Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = "Escudo ativo",
                                tint = CyanDash,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    AnimatedVisibility(visible = hud.combo >= 2, enter = scaleIn() + fadeIn(), exit = fadeOut()) {
                        Surface(
                            color = SolarOrange,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "x${hud.combo}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ObsidianNight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                // Right: Classic pill OR Dash Cooldown Timer Badge + Fury Bar + Pause
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (hud.isMasteredRun) {
                        Surface(
                            color = AmberGold,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "MESTRE",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = ObsidianNight,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            )
                        }
                    }
                    if (hud.equippedRelic != com.example.game.RelicId.NONE && hud.mode != GameMode.CLASSIC) {
                        Surface(
                            color = hud.equippedRelic.accent.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, hud.equippedRelic.accent),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = hud.equippedRelic.shortLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = hud.equippedRelic.accent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            )
                        }
                    }
                    when (hud.mode) {
                        GameMode.AMBER_RUSH -> {
                            val secs = hud.modeTimeRemainingSec.toInt().coerceAtLeast(0)
                            Surface(
                                color = if (secs <= 10) LavaCrimson.copy(alpha = 0.28f) else AmberGold.copy(alpha = 0.22f),
                                border = BorderStroke(1.5.dp, if (secs <= 10) LavaCrimson else AmberGold),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = "OURO • ${secs}s",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                    color = if (secs <= 10) LavaCrimson else AmberGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                        GameMode.BOSS_GAUNTLET -> {
                            Surface(
                                color = LavaCrimson.copy(alpha = 0.22f),
                                border = BorderStroke(1.5.dp, LavaCrimson),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = "ARENA • CHEFE ${hud.bossesDefeated + 1}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = LavaCrimson,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                )
                            }
                        }
                        GameMode.ONE_HIT_DASH -> {
                            Surface(
                                color = EpicViolet.copy(alpha = 0.24f),
                                border = BorderStroke(1.5.dp, EpicViolet),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = "INSTINTO • 3x",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = EpicViolet,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                )
                            }
                        }
                        else -> Unit
                    }
                    if (isClassic) {
                        Surface(
                            color = CyanDash.copy(alpha = 0.22f),
                            border = BorderStroke(1.5.dp, CyanDash),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = "MODO CLÁSSICO",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = CyanDash,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    } else {
                        Surface(
                            color = if (dashReady) (if (hud.superNovaReady) AmberGold.copy(alpha = 0.22f) else CyanDash.copy(alpha = 0.20f)) else hudBg,
                            border = BorderStroke(
                                1.5.dp,
                                if (dashReady) (if (hud.superNovaReady) AmberGold else CyanDash) else CardBorder,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("dash_cooldown_badge"),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(104.dp)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.Bolt,
                                        contentDescription = "Recarga do Dash",
                                        tint = if (dashReady) (if (hud.superNovaReady) AmberGold else CyanDash) else MutedSand,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = dashLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = if (dashReady) (if (hud.superNovaReady) AmberGold else CyanDash) else CreamText,
                                        maxLines = 1,
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                LinearProgressIndicator(
                                    progress = { hud.dashCooldownProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = if (dashReady) (if (hud.superNovaReady) AmberGold else CyanDash) else SolarOrange,
                                    trackColor = CreamText.copy(alpha = 0.16f),
                                )
                            }
                        }

                        // Compact Fury meter
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.width(86.dp),
                        ) {
                            Text(
                                text = if (hud.isOverdrive) "FÚRIA!" else "FÚRIA ${(hud.furyProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = if (hud.isOverdrive) AmberGold else CreamText,
                            )
                            Spacer(Modifier.height(2.dp))
                            LinearProgressIndicator(
                                progress = { hud.furyProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = if (hud.isOverdrive) AmberGold else SolarOrange,
                                trackColor = CreamText.copy(alpha = 0.2f),
                            )
                        }
                    }

                    Surface(
                        color = hudBg,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, hudBorder),
                    ) {
                        IconButton(
                            onClick = onPause,
                            modifier = Modifier.testTag("pause_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Pause,
                                contentDescription = stringResource(R.string.content_desc_pause),
                                tint = CreamText,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Boss HP bar OR sleek biome & distance-to-boss bar (hidden in Classic!)
            if (!isClassic && hud.bossActive) {
                Surface(
                    color = hudBg,
                    border = BorderStroke(2.dp, LavaCrimson),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .align(Alignment.CenterHorizontally),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = if (hud.bossStaggered) "${hud.bossName} • ATURDIDO!"
                                else if (hud.bossPhaseTwo) "${hud.bossName} • FASE 2" else hud.bossName,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (hud.bossStaggered) AmberGold else CreamText,
                            )
                            Text(
                                text = "${(hud.bossHpFraction * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberGold,
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { hud.bossHpFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = LavaCrimson,
                            trackColor = CreamText.copy(alpha = 0.2f),
                        )
                    }
                }
            } else if (!isClassic) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .align(Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${hud.biome.label} • Nv.${hud.dangerLevel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = CreamText.copy(alpha = 0.85f),
                    )
                    LinearProgressIndicator(
                        progress = { hud.bossProgress },
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = AmberGold,
                        trackColor = CreamText.copy(alpha = 0.22f),
                    )
                }
            }
            // Active 100% Fury Skill Pill
            AnimatedVisibility(
                visible = !isClassic && hud.isOverdrive && hud.activeFuryTitle.isNotEmpty(),
                enter = scaleIn() + fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Surface(
                    color = AmberGold,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Text(
                        text = "FÚRIA 100% • ${hud.activeFuryTitle.uppercase()}!",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = ObsidianNight,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                    )
                }
            }
        }

        // Boss Warning Banner
        AnimatedVisibility(
            visible = hud.bossWarningBanner && hud.phase == GamePhase.PLAYING,
            enter = scaleIn() + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Surface(
                color = ObsidianNight.copy(alpha = 0.94f),
                border = BorderStroke(2.5.dp, LavaCrimson),
                shape = RoundedCornerShape(14.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = LavaCrimson, modifier = Modifier.size(24.dp))
                    Column {
                        Text(stringResource(R.string.boss_incoming), style = MaterialTheme.typography.titleLarge, color = AmberGold)
                        Text(
                            "2x Toque / → Dash rebate orbes (Ciano • Ouro • Violeta)!",
                            style = MaterialTheme.typography.labelSmall,
                            color = CreamText,
                        )
                    }
                }
            }
        }

        // Boss Defeated Celebration Banner (during boss collapse animation)
        AnimatedVisibility(
            visible = hud.bossDefeatedBanner && hud.phase == GamePhase.PLAYING,
            enter = scaleIn(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Surface(
                color = ObsidianNight.copy(alpha = 0.94f),
                border = BorderStroke(2.5.dp, AmberGold),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "CHEFE DERROTADO!",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = AmberGold,
                    )
                    Text(
                        text = "Prepare-se para escolher sua carta...",
                        style = MaterialTheme.typography.labelSmall,
                        color = CreamText,
                    )
                }
            }
        }

        // Active World Event / Shelter Waiting Banner
        AnimatedVisibility(
            visible = hud.activeEvent != WorldEventType.NONE && hud.phase == GamePhase.PLAYING,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 66.dp),
        ) {
            val waitingShelter = hud.isSheltered && hud.shelterWaitRemaining > 0f
            val shelterProgress = if (waitingShelter) {
                1f - (hud.shelterWaitRemaining / hud.shelterWaitDuration.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
            } else {
                (hud.eventTimeRemaining / hud.eventDuration.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
            }
            Surface(
                color = if (hud.isSheltered) DinoEmerald else ObsidianNight.copy(alpha = 0.90f),
                border = BorderStroke(2.dp, if (hud.isSheltered) ObsidianNight else AmberGold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.widthIn(min = 240.dp, max = 380.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = when {
                            waitingShelter -> "AGUARDE NO ABRIGO! (${String.format(Locale.US, "%.1fs", hud.shelterWaitRemaining)})"
                            hud.isSheltered -> "PROTEGIDO NO ABRIGO!"
                            else -> hud.activeEvent.title
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (hud.isSheltered) ObsidianNight else AmberGold,
                    )
                    Text(
                        text = if (waitingShelter) "O evento termina ao concluir a espera!" else if (hud.isSheltered) "Fique no abrigo para encerrar o perigo!" else hud.activeEvent.instruction,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (hud.isSheltered) ObsidianNight.copy(alpha = 0.85f) else CreamText,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { shelterProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (hud.isSheltered) ObsidianNight else AmberGold,
                        trackColor = (if (hud.isSheltered) ObsidianNight else CreamText).copy(alpha = 0.25f),
                    )
                }
            }
        }

        // Interactive First-Time Tutorial Prompt Card
        AnimatedVisibility(
            visible = hud.tutorialStep != TutorialStep.NONE && hud.phase == GamePhase.PLAYING,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 64.dp),
        ) {
            Surface(
                color = ObsidianNight.copy(alpha = 0.92f),
                border = BorderStroke(2.5.dp, CyanDash),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.widthIn(min = 280.dp, max = 440.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = hud.tutorialStep.badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CyanDash,
                        )
                        Text(
                            text = hud.tutorialStep.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = AmberGold,
                        )
                        Text(
                            text = hud.tutorialStep.hint,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = CreamText,
                        )
                    }
                    if (hud.tutorialStep != TutorialStep.DONE) {
                        OutlinedButton(
                            onClick = onSkipTutorial,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyanDash.copy(alpha = 0.7f)),
                            modifier = Modifier.testTag("skip_tutorial_button"),
                        ) {
                            Text("PULAR", style = MaterialTheme.typography.labelSmall, color = CyanDash)
                        }
                    }
                }
            }
        }

        // Subtle auto-fading gesture guide for the opening meters (NO buttons!)
        AnimatedVisibility(
            visible = hud.phase == GamePhase.PLAYING && hud.tutorialStep == TutorialStep.NONE &&
                hud.activeEvent == WorldEventType.NONE && hud.distanceMeters < 45 && !hud.bossActive,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
        ) {
            Surface(
                color = hudBg,
                border = BorderStroke(1.dp, hudBorder),
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(
                    text = if (isClassic) "Toque ou ↑ para Pular!" else stringResource(R.string.hint_controls),
                    style = MaterialTheme.typography.labelSmall,
                    color = CreamText.copy(alpha = 0.9f),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                )
            }
        }

        // Widescreen Landscape 3-Column Card Draft Overlay (with anti-misclick delay & staggered reveal!)
        var draftUnlocked by remember { mutableStateOf(false) }
        var draftRevealed by remember { mutableStateOf(false) }
        LaunchedEffect(hud.phase) {
            if (hud.phase == GamePhase.DRAFT) {
                draftUnlocked = false
                draftRevealed = false
                delay(120L)
                draftRevealed = true
                delay(830L)
                draftUnlocked = true
            } else {
                draftUnlocked = false
                draftRevealed = false
            }
        }
        AnimatedVisibility(
            visible = hud.phase == GamePhase.DRAFT,
            enter = fadeIn(tween(260)) + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            ),
            exit = fadeOut(tween(180)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianNight.copy(alpha = 0.92f))
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (hud.bossesDefeated > 0) "CHEFE DERROTADO • ${hud.biome.label}" else "BÔNUS DE ONDA",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberGold,
                    )
                    Text(
                        text = stringResource(R.string.draft_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = CreamText,
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = if (draftUnlocked) DinoEmerald.copy(alpha = 0.18f) else AmberGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, if (draftUnlocked) DinoEmerald else AmberGold),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = if (draftUnlocked) "Escolha 1 carta!" else "Aguarde...",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (draftUnlocked) DinoEmerald else AmberGold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 860.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        hud.draftOptions.forEachIndexed { idx, card ->
                            val cardAlpha by animateFloatAsState(
                                targetValue = if (draftRevealed) (if (draftUnlocked) 1f else 0.78f) else 0f,
                                animationSpec = tween(durationMillis = 360, delayMillis = idx * 90),
                                label = "draft_card_alpha_$idx",
                            )
                            val cardOffsetY by animateFloatAsState(
                                targetValue = if (draftRevealed) 0f else 48f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                                label = "draft_card_y_$idx",
                            )
                            val cardScale by animateFloatAsState(
                                targetValue = if (draftRevealed) (if (draftUnlocked) 1f else 0.96f) else 0.85f,
                                animationSpec = tween(durationMillis = 300, delayMillis = idx * 80),
                                label = "draft_card_scale_$idx",
                            )
                            RogueliteCardItem(
                                card = card,
                                currentStacks = hud.activeCards[card.id] ?: 0,
                                onClick = { if (draftUnlocked) onPickCard(card) },
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer {
                                        alpha = cardAlpha
                                        translationY = cardOffsetY
                                        scaleX = cardScale
                                        scaleY = cardScale
                                    },
                                compact = false,
                            )
                        }
                    }
                }
            }
        }

        // Pause Overlay
        if (hud.phase == GamePhase.PAUSED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianNight.copy(alpha = 0.84f)),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = DuskSurface,
                    border = BorderStroke(2.dp, AmberGold),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.width(340.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(stringResource(R.string.paused_title), style = MaterialTheme.typography.headlineMedium, color = CreamText)
                        Spacer(Modifier.height(4.dp))
                        Text("Cartas ativas: ${hud.activeCards.values.sum()}", style = MaterialTheme.typography.bodyMedium, color = MutedSand)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onResume,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("resume_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SolarOrange, contentColor = ObsidianNight),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_resume), style = MaterialTheme.typography.labelLarge)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onRetry,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorder),
                            ) {
                                Text(stringResource(R.string.btn_retry), style = MaterialTheme.typography.labelSmall, color = CreamText)
                            }
                            OutlinedButton(
                                onClick = onBackToMenu,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorder),
                            ) {
                                Text(stringResource(R.string.btn_menu), style = MaterialTheme.typography.labelSmall, color = CreamText)
                            }
                        }
                    }
                }
            }
        }

        // Game Over Summary Overlay
        if (hud.phase == GamePhase.GAME_OVER) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianNight.copy(alpha = 0.88f))
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = DuskSurface,
                    border = BorderStroke(2.dp, AmberGold),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .widthIn(max = 620.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1.1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (hud.isNewRecord) {
                                Surface(color = AmberGold, shape = RoundedCornerShape(999.dp)) {
                                    Text(
                                        stringResource(R.string.new_record),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ObsidianNight,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                            Text(
                                stringResource(R.string.game_over_title),
                                style = MaterialTheme.typography.displayMedium,
                                color = LavaCrimson,
                            )
                            Text(
                                "${hud.score} PTS",
                                style = MaterialTheme.typography.headlineLarge,
                                color = AmberGold,
                            )
                            Spacer(Modifier.height(10.dp))
                            if (hud.mode == GameMode.AMBER_RUSH) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    SummaryStat("ÂMBAR TOTAL", "+${hud.amberEarned}", Modifier.weight(1f))
                                    SummaryStat("DIST.", "${hud.distanceMeters}m", Modifier.weight(1f))
                                    SummaryStat("COMBO", "x${hud.maxCombo}", Modifier.weight(1f))
                                }
                            } else if (isClassic) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    SummaryStat("ÂMBAR", "+${hud.amberEarned}", Modifier.weight(1f))
                                    SummaryStat("DIST. CLÁSS.", "${hud.distanceMeters}m", Modifier.weight(1f))
                                    SummaryStat("VEL. MÁX", "${hud.speedKmh} km/h", Modifier.weight(1f))
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    SummaryStat("ÂMBAR", "+${hud.amberEarned}", Modifier.weight(1f))
                                    SummaryStat("DIST.", "${hud.distanceMeters}m", Modifier.weight(1f))
                                    if (hud.christmasStarsEarned > 0) {
                                        SummaryStat("ESTRELAS ★", "+${hud.christmasStarsEarned}", Modifier.weight(1f))
                                    } else {
                                        SummaryStat("CHEFES", "${hud.bossesDefeated}", Modifier.weight(1f))
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    SummaryStat("COMBO", "x${hud.maxCombo}", Modifier.weight(1f))
                                    if (hud.mode == GameMode.STORM_SURVIVAL) {
                                        SummaryStat("EVENTOS", "${hud.eventsSurvived}", Modifier.weight(1f))
                                    } else {
                                        SummaryStat("ESQUIVAS", "${hud.runDucks}", Modifier.weight(1f))
                                    }
                                    SummaryStat("PARRIES", "${hud.runParries}", Modifier.weight(1f))
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(0.85f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            hud.newlyMasteredDinoName?.let { masteredName ->
                                Surface(
                                    color = AmberGold.copy(alpha = 0.24f),
                                    border = BorderStroke(2.dp, AmberGold),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("VERSÃO MESTRE LIBERADA!", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AmberGold)
                                        Text(
                                            "$masteredName agora tem coroa dourada e bônus extras!",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                            color = CreamText,
                                        )
                                    }
                                }
                            }
                            if (hud.completedMissionsThisRun.isNotEmpty()) {
                                Surface(
                                    color = CardSlate,
                                    border = BorderStroke(1.5.dp, DinoEmerald),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("MISSÕES PRONTAS!", style = MaterialTheme.typography.labelSmall, color = DinoEmerald)
                                        hud.completedMissionsThisRun.take(2).forEach { m ->
                                            Text(
                                                "• ${m.title}",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                                color = CreamText,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                            Button(
                                onClick = onRetry,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("retry_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SolarOrange, contentColor = ObsidianNight),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_retry), style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = onBackToMenu,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("menu_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.7f)),
                            ) {
                                Icon(Icons.Filled.Home, contentDescription = null, tint = CreamText)
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.btn_menu), style = MaterialTheme.typography.labelLarge, color = CreamText)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = CardSlate,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, CardBorder),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = CreamText, maxLines = 1, textAlign = TextAlign.Center)
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MutedSand, maxLines = 1)
        }
    }
}
