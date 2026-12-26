package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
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
import com.example.game.Difficulty
import com.example.game.GameCatalog
import com.example.game.PlayerSaveData
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSlate
import com.example.ui.theme.CreamText
import com.example.ui.theme.CyanDash
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.DuskSurface
import com.example.ui.theme.EpicViolet
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SolarOrange

@Composable
fun HomeScreen(
    saveData: PlayerSaveData,
    selectedDifficulty: Difficulty,
    onSelectDifficulty: (Difficulty) -> Unit,
    onPlay: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onStartTutorial: () -> Unit = {},
) {
    val claimableMissions = GameCatalog.missions.count { m ->
        (saveData.missionProgress[m.id] ?: 0) >= m.target && m.id !in saveData.claimedMissions
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_dino_hero) else null
    var quoteIdx by remember { mutableIntStateOf(0) }
    val shellyQuote = GameCatalog.shellyLobbyQuotes[quoteIdx % GameCatalog.shellyLobbyQuotes.size]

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

                    // Top-left Amber badge
                    Surface(
                        color = ObsidianNight.copy(alpha = 0.80f),
                        border = BorderStroke(1.5.dp, AmberGold.copy(alpha = 0.85f)),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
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

                    // Bottom-left Title & Gesture Hint
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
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

                // Interactive Shelly (Dandy's World inspired fossil-shell shopkeeper) dialogue row!
                ShellyDialogueRow(
                    quote = shellyQuote,
                    label = "SHELLY • TOQUE PRA CONVERSAR",
                    avatarSize = 58.dp,
                    onClick = { quoteIdx++ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shelly_lobby_card"),
                )
            }

            // RIGHT PANEL: Audio/Stats + Difficulty + Giant PLAY + 2x2 Menu Tiles
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top Row: Stats + Tutorial Replay + Audio/Haptics toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatChip(Icons.Filled.EmojiEvents, "${saveData.bestScore}", AmberGold, Modifier.weight(1f))
                    StatChip(Icons.Rounded.LocalFireDepartment, "${saveData.totalBossesDefeated}", SolarOrange, Modifier.weight(0.75f))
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

                // Difficulty Pills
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
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = diff.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = if (selected) ObsidianNight else CreamText,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "${diff.amberMultiplier}x Âmbar",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = if (selected) ObsidianNight.copy(alpha = 0.78f) else MutedSand,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // Primary Giant PLAY Button
                Button(
                    onClick = onPlay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("play_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SolarOrange, contentColor = ObsidianNight),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_play),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                        ),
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
                            subtitle = "Melhorias",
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
                        MenuTile(
                            icon = Icons.Filled.Pets,
                            title = stringResource(R.string.btn_dinos),
                            subtitle = "${activeSkin.name} (${saveData.unlockedSkins.size}/${GameCatalog.skins.size})",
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
