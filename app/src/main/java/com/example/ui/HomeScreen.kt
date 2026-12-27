package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.LocalFireDepartment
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.AppScreen
import com.example.game.ChristmasEvent
import com.example.game.DailyRewardDef
import com.example.game.Difficulty
import com.example.game.GameCatalog
import com.example.game.GameMode
import com.example.game.PlayerSaveData
import com.example.game.ProgressionCatalog
import com.example.game.RelicId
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

@Composable
fun HomeScreen(
    saveData: PlayerSaveData,
    selectedDifficulty: Difficulty,
    selectedMode: GameMode = GameMode.CHAOS,
    onSelectDifficulty: (Difficulty) -> Unit,
    onSelectMode: (GameMode) -> Unit = {},
    onPlay: () -> Unit,
    onPlayClassic: () -> Unit = {},
    onNavigate: (AppScreen) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onStartTutorial: () -> Unit = {},
    onExportSaveCode: () -> String = { "" },
    onImportSaveCode: (String) -> Boolean = { false },
    onExportSaveJson: () -> String = { "" },
    onImportSaveJson: (String) -> Boolean = { false },
    onClaimDailyReward: () -> DailyRewardDef? = { null },
) {
    val claimableMissions = GameCatalog.missions.count { m ->
        (saveData.missionProgress[m.id] ?: 0) >= m.target && m.id !in saveData.claimedMissions
    }
    val claimableAchievements = remember(saveData) {
        ProgressionCatalog.achievements.count { ach ->
            ach.id !in saveData.claimedAchievements && ach.progress(saveData) >= ach.target
        }
    }
    val dailyReady = remember(saveData.lastDailyClaimDay) { ProgressionCatalog.canClaimDaily(saveData) }
    val decActive = remember { ChristmasEvent.isActive() }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_dino_hero) else null
    var quoteIdx by remember { mutableIntStateOf(0) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showDailyDialog by remember { mutableStateOf(false) }
    val shellyQuote = GameCatalog.shellyLobbyQuotes[quoteIdx % GameCatalog.shellyLobbyQuotes.size]
    val endingReady = saveData.canTriggerShellyEnding() && !saveData.storyEndingSeen
    val digReadyNow = saveData.digUnlocked && System.currentTimeMillis() >= saveData.nextDigAvailableMs
    val regularOwned = remember(saveData.unlockedSkins) {
        GameCatalog.regularSkins.count { it.id in saveData.unlockedSkins }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF281A45), ObsidianNight)),
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // LEFT PANEL: Vibrant Prehistoric Hero + Shelly Shopkeeper Corner
            Column(
                modifier = Modifier
                    .weight(1.08f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(DuskSurface),
                ) {
                    AsyncImage(
                        model = R.drawable.img_dino_hero,
                        contentDescription = stringResource(R.string.content_desc_hero),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to ObsidianNight.copy(alpha = 0.52f),
                                    0.45f to Color.Transparent,
                                    1f to ObsidianNight.copy(alpha = 0.90f),
                                ),
                            ),
                    )

                    // Top-left Amber badge + Christmas Stars + active Relic chip
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = ObsidianNight.copy(alpha = 0.80f),
                            border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.85f)),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                                Text("${saveData.amber}", style = MaterialTheme.typography.labelLarge, color = AmberGold)
                            }
                        }
                        if (decActive || saveData.christmasStars > 0) {
                            Surface(
                                color = ObsidianNight.copy(alpha = 0.80f),
                                border = BorderStroke(1.5.dp, LavaCrimson),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Filled.Star, contentDescription = "Estrelas de Natal", tint = AmberGold, modifier = Modifier.size(14.dp))
                                    Text("${saveData.christmasStars}", style = MaterialTheme.typography.labelLarge, color = CreamText)
                                }
                            }
                        }
                        if (saveData.equippedRelic != RelicId.NONE) {
                            Surface(
                                color = ObsidianNight.copy(alpha = 0.80f),
                                border = BorderStroke(1.2.dp, saveData.equippedRelic.accent),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = saveData.equippedRelic.shortLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = saveData.equippedRelic.accent,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }

                    // Top-right Daily Gift & Trophies/Bestiary quick pills
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { showDailyDialog = true }
                                .testTag("daily_gift_button"),
                            color = if (dailyReady) AmberGold else ObsidianNight.copy(alpha = 0.80f),
                            border = BorderStroke(1.5.dp, AmberGold),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    Icons.Filled.CardGiftcard,
                                    contentDescription = "Presente Diário",
                                    tint = if (dailyReady) ObsidianNight else AmberGold,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = if (dailyReady) "PRESENTE!" else "DIÁRIO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                    color = if (dailyReady) ObsidianNight else CreamText,
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { onNavigate(AppScreen.TROPHIES) }
                                .testTag("nav_trophies"),
                            color = if (claimableAchievements > 0) EpicViolet else ObsidianNight.copy(alpha = 0.80f),
                            border = BorderStroke(1.5.dp, if (claimableAchievements > 0) AmberGold else EpicViolet),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    Icons.Filled.MenuBook,
                                    contentDescription = "Troféus e Bestiário",
                                    tint = if (claimableAchievements > 0) ObsidianNight else EpicViolet,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = if (claimableAchievements > 0) "TROFÉUS ($claimableAchievements!)" else "BESTIÁRIO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                    color = if (claimableAchievements > 0) ObsidianNight else CreamText,
                                )
                            }
                        }
                    }

                    // Bottom-left Title & Gesture Hint
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = AmberGold,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.subtitle_offline),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    color = ObsidianNight,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                            if (decActive) {
                                Surface(
                                    color = LavaCrimson,
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = "NATAL • ${ChristmasEvent.badgeText()}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                        color = CreamText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = stringResource(R.string.app_name).uppercase(),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp, letterSpacing = 1.2.sp),
                            color = CreamText,
                        )
                        Text(
                            text = stringResource(R.string.hint_controls),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSand,
                            maxLines = 2,
                        )
                    }
                }

                // Interactive Shelly + Caderno da Shelly quick button!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ShellyDialogueRow(
                        quote = shellyQuote,
                        label = if (saveData.storyEndingSeen) "SHELLY • DO FUTURO" else "SHELLY • TOQUE PRA CONVERSAR",
                        avatarSize = 52.dp,
                        onClick = { quoteIdx++ },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shelly_lobby_card"),
                    )
                    Surface(
                        modifier = Modifier
                            .height(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onNavigate(AppScreen.NOTEBOOK) }
                            .testTag("nav_notebook"),
                        shape = RoundedCornerShape(14.dp),
                        color = EpicViolet.copy(alpha = 0.24f),
                        border = BorderStroke(1.5.dp, EpicViolet),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Filled.MenuBook, contentDescription = "Caderno da Shelly", tint = AmberGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "CADERNO",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = CreamText,
                            )
                        }
                    }
                }

                // Shelly's Future Story / Fossil Excavation Entry Banner
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            when {
                                endingReady -> onNavigate(AppScreen.STORY_ENDING)
                                saveData.digUnlocked -> onNavigate(AppScreen.DIG)
                                else -> onNavigate(AppScreen.DIG)
                            }
                        }
                        .testTag("shelly_story_dig_banner"),
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        endingReady -> AmberGold.copy(alpha = 0.24f)
                        digReadyNow -> DinoEmerald.copy(alpha = 0.20f)
                        else -> CardSlate
                    },
                    border = BorderStroke(
                        width = if (endingReady || digReadyNow) 2.dp else 1.dp,
                        color = when {
                            endingReady -> AmberGold
                            digReadyNow -> DinoEmerald
                            else -> EpicViolet.copy(alpha = 0.65f)
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (saveData.digUnlocked) Icons.Filled.Construction else Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = when {
                                endingReady -> AmberGold
                                digReadyNow -> DinoEmerald
                                else -> EpicViolet
                            },
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    endingReady -> "VER FINAL DA SHELLY!"
                                    saveData.digUnlocked && digReadyNow -> "ESCAVAÇÃO PRONTA!"
                                    saveData.digUnlocked -> "ESCAVAÇÃO DE FÓSSEIS"
                                    else -> "SEGREDO DA SHELLY"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                color = if (endingReady) AmberGold else if (digReadyNow) DinoEmerald else CreamText,
                                maxLines = 1,
                            )
                            Text(
                                text = when {
                                    endingReady -> "Toque para ver a história e ganhar +1 Moeda!"
                                    saveData.digUnlocked -> "Fósseis ${saveData.collectedFossils.size}/${GameCatalog.fossils.size} • Moedas: ${saveData.fossilCoins}"
                                    else -> "Dinos $regularOwned/${GameCatalog.regularSkins.size} • Cláss. ${saveData.classicBestScore}/1M pts • Caos ${saveData.bestScore}/1M pts"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = MutedSand,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // RIGHT PANEL: Audio/Stats + Difficulty + Giant PLAY + 2x2 Menu Tiles
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top Row: Stats + Backup + Intro Replay + Tutorial Replay + Audio/Haptics toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatChip(Icons.Filled.EmojiEvents, "${saveData.bestScore}", AmberGold, Modifier.weight(1f))
                    StatChip(Icons.Rounded.LocalFireDepartment, "${saveData.totalBossesDefeated}", SolarOrange, Modifier.weight(0.62f))
                    IconButton(onClick = { showBackupDialog = true }, modifier = Modifier.testTag("backup_button")) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = "Backup do Save",
                            tint = AmberGold,
                        )
                    }
                    IconButton(onClick = { onNavigate(AppScreen.STORY_INTRO) }, modifier = Modifier.testTag("intro_story_button")) {
                        Icon(
                            imageVector = Icons.Filled.Movie,
                            contentDescription = "História Inicial",
                            tint = EpicViolet,
                        )
                    }
                    IconButton(onClick = onStartTutorial, modifier = Modifier.testTag("tutorial_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "Tutorial",
                            tint = CyanDash,
                        )
                    }
                    IconButton(onClick = onToggleSound, modifier = Modifier.testTag("toggle_sound_button")) {
                        Icon(
                            imageVector = if (saveData.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                            contentDescription = stringResource(R.string.content_desc_sound),
                            tint = if (saveData.soundEnabled) CreamText else MutedSand.copy(alpha = 0.45f),
                        )
                    }
                    IconButton(onClick = onToggleHaptics, modifier = Modifier.testTag("toggle_haptics_button")) {
                        Icon(
                            imageVector = Icons.Filled.Vibration,
                            contentDescription = stringResource(R.string.content_desc_haptics),
                            tint = if (saveData.hapticsEnabled) DinoEmerald else MutedSand.copy(alpha = 0.45f),
                        )
                    }
                }

                // Multi-Mode Selector Row (including Dec Christmas & Secret Future 3042 when unlocked!)
                val visibleModes = remember(decActive, saveData.secretMillionMetersReached) {
                    GameMode.entries.filter {
                        (it != GameMode.CHRISTMAS_BLITZ || decActive) &&
                            (it != GameMode.FUTURE_3042 || saveData.secretMillionMetersReached)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    visibleModes.forEach { m ->
                        val active = m == selectedMode
                        val bestText = when (m) {
                            GameMode.CHAOS -> "Rec: ${saveData.bestScore}"
                            GameMode.CLASSIC -> "${saveData.classicBestScore} pts"
                            GameMode.AMBER_RUSH -> if (saveData.canPlayAmberRushToday()) "1x/DIA • PRONTO" else "HOJE: FEITO"
                            GameMode.BOSS_GAUNTLET -> "Rec: ${saveData.gauntletBestBosses} chefes"
                            GameMode.ONE_HIT_DASH -> "Rec: ${saveData.instinctBestScore}"
                            GameMode.DASH_SURGE -> "Rec: ${saveData.turboBestScore}"
                            GameMode.STORM_SURVIVAL -> "Rec: ${saveData.stormBestEvents} ev."
                            GameMode.HIGH_JUMP -> "Rec: ${saveData.skyBestScore}"
                            GameMode.CHRISTMAS_BLITZ -> "Rec: ${saveData.christmasBestScore}"
                            GameMode.FUTURE_3042 -> "Rec: ${saveData.futureBestScore}"
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectMode(m) }
                                .testTag("mode_${m.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) m.accent else CardSlate,
                            border = BorderStroke(if (active) 2.dp else 1.dp, if (active) m.accent else CardBorder),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = m.shortLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                    color = if (active) ObsidianNight else CreamText,
                                    maxLines = 1,
                                )
                                Text(
                                    text = bestText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                    color = if (active) ObsidianNight.copy(alpha = 0.8f) else MutedSand,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // Difficulty Pills (Chaos & Boss Arena) OR Mode Description Banner
                if (selectedMode == GameMode.CHAOS || selectedMode == GameMode.BOSS_GAUNTLET) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Difficulty.entries.forEach { diff ->
                            val selected = diff == selectedDifficulty
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectDifficulty(diff) }
                                    .testTag("diff_${diff.id}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) diff.accent else CardSlate,
                                border = BorderStroke(1.5.dp, if (selected) diff.accent else CardBorder),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = diff.label,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                        color = if (selected) ObsidianNight else CreamText,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = "${diff.amberMultiplier}x Âmbar",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                        color = if (selected) ObsidianNight.copy(alpha = 0.78f) else MutedSand,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        color = selectedMode.accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, selectedMode.accent.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "${selectedMode.label}: ${selectedMode.subtitle}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = selectedMode.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        )
                    }
                }

                // Primary Launch Button for the selected mode!
                val isAmberRushLocked = selectedMode == GameMode.AMBER_RUSH && !saveData.canPlayAmberRushToday()
                Button(
                    onClick = { if (selectedMode == GameMode.CLASSIC) onPlayClassic() else onPlay() },
                    enabled = !isAmberRushLocked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("play_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = selectedMode.accent,
                        contentColor = ObsidianNight,
                        disabledContainerColor = CardSlate,
                        disabledContentColor = MutedSand,
                    ),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isAmberRushLocked) "VOLTE AMANHÃ (1x/DIA)" else "JOGAR ${selectedMode.shortLabel}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                        ),
                        maxLines = 1,
                    )
                }

                // 2x2 Navigation Grid
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MenuTile(
                            icon = Icons.Filled.Style,
                            title = stringResource(R.string.btn_cards),
                            subtitle = "${saveData.discoveredCards.size}/${GameCatalog.cards.size}",
                            accent = EpicViolet,
                            onClick = { onNavigate(AppScreen.CARDS) },
                            modifier = Modifier.weight(1f).testTag("nav_cards"),
                        )
                        MenuTile(
                            icon = Icons.Filled.Build,
                            title = "LOJA SHELLY",
                            subtitle = "Melhorias & Relíquias",
                            accent = AmberGold,
                            onClick = { onNavigate(AppScreen.SHOP) },
                            modifier = Modifier.weight(1f).testTag("nav_shop"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val activeSkin = GameCatalog.skinMap[saveData.selectedSkin] ?: GameCatalog.skins.first()
                        val visibleDinosCount = GameCatalog.skins.count { !it.isChristmasExclusive || decActive || it.id in saveData.unlockedSkins }
                        MenuTile(
                            icon = Icons.Filled.Pets,
                            title = stringResource(R.string.btn_dinos),
                            subtitle = "${activeSkin.name} (${saveData.unlockedSkins.size}/$visibleDinosCount)",
                            accent = CyanDash,
                            onClick = { onNavigate(AppScreen.DINOS) },
                            modifier = Modifier.weight(1f).testTag("nav_dinos"),
                        )
                        MenuTile(
                            icon = Icons.Filled.TaskAlt,
                            title = stringResource(R.string.btn_missions),
                            subtitle = if (claimableMissions > 0) "$claimableMissions pronto!" else "Desafios",
                            accent = DinoEmerald,
                            badgeCount = claimableMissions,
                            onClick = { onNavigate(AppScreen.MISSIONS) },
                            modifier = Modifier.weight(1f).testTag("nav_missions"),
                        )
                    }
                }
            }
        }
    }

    if (showBackupDialog) {
        BackupDialog(
            onExportCode = onExportSaveCode,
            onImportCode = onImportSaveCode,
            onExportJson = onExportSaveJson,
            onImportJson = onImportSaveJson,
            onDismiss = { showBackupDialog = false },
        )
    }

    if (showDailyDialog) {
        DailyRewardDialog(
            saveData = saveData,
            onClaim = onClaimDailyReward,
            onDismiss = { showDailyDialog = false },
        )
    }
}

@Composable
private fun StatChip(icon: ImageVector, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = CardSlate,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = CreamText, maxLines = 1)
        }
    }
}

@Composable
private fun MenuTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        color = CardSlate,
        border = BorderStroke(1.5.dp, if (badgeCount > 0) accent else CardBorder),
        shape = RoundedCornerShape(14.dp),
    ) {
        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = CreamText, maxLines = 1)
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (badgeCount > 0) accent else MutedSand,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "$badgeCount",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = ObsidianNight,
                    )
                }
            }
        }
    }
}
