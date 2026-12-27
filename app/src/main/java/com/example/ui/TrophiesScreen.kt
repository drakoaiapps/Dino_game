package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.AchievementCategory
import com.example.game.AchievementDef
import com.example.game.BossInfoEntry
import com.example.game.BossState
import com.example.game.BossType
import com.example.game.GameEngine
import com.example.game.PlayerSaveData
import com.example.game.ProgressionCatalog
import com.example.game.drawReworkedBoss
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
import kotlin.math.min

@Composable
fun TrophiesScreen(
    saveData: PlayerSaveData,
    onClaimAchievement: (AchievementDef) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Conquistas, 1 = Bestiário
    var selectedCat by remember { mutableStateOf<AchievementCategory?>(null) }

    val claimableCount = remember(saveData) {
        ProgressionCatalog.achievements.count { ach ->
            ach.id !in saveData.claimedAchievements && ach.progress(saveData) >= ach.target
        }
    }
    val bossesDiscovered = remember(saveData.bossKillsByType) {
        BossType.entries.count { (saveData.bossKillsByType[it] ?: 0) > 0 }
    }
    val filteredAchs = remember(selectedCat, saveData) {
        val base = if (selectedCat == null) ProgressionCatalog.achievements
        else ProgressionCatalog.achievements.filter { it.category == selectedCat }
        base.sortedBy { ach ->
            when {
                ach.id !in saveData.claimedAchievements && ach.progress(saveData) >= ach.target -> 0
                ach.id !in saveData.claimedAchievements -> 1
                else -> 2
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF281A45), ObsidianNight)))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
                .align(Alignment.TopCenter)
                .navigationBarsPadding(),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("trophies_back_button")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.content_desc_back),
                            tint = CreamText,
                        )
                    }
                    Column {
                        Text(
                            text = "TROFÉUS & BESTIÁRIO",
                            style = MaterialTheme.typography.headlineMedium,
                            color = CreamText,
                            maxLines = 1,
                        )
                        Text(
                            text = "Conquistas ${saveData.claimedAchievements.size}/${ProgressionCatalog.achievements.size} • Chefes $bossesDiscovered/${BossType.entries.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSand,
                            maxLines = 1,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = EpicViolet.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, EpicViolet.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = EpicViolet, modifier = Modifier.size(14.dp))
                            Text("${saveData.fossilCoins}", style = MaterialTheme.typography.labelLarge, color = CreamText)
                        }
                    }
                    Surface(
                        color = AmberGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                            Text("${saveData.amber}", style = MaterialTheme.typography.labelLarge, color = AmberGold)
                        }
                    }
                }
            }

            // Tab switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedTab = 0 }
                        .testTag("tab_achievements"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selectedTab == 0) AmberGold else CardSlate,
                    border = BorderStroke(1.5.dp, if (selectedTab == 0) AmberGold else CardBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = if (selectedTab == 0) ObsidianNight else AmberGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (claimableCount > 0) "CONQUISTAS ($claimableCount!)" else "CONQUISTAS",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedTab == 0) ObsidianNight else CreamText,
                            maxLines = 1,
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedTab = 1 }
                        .testTag("tab_bestiary"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selectedTab == 1) LavaCrimson else CardSlate,
                    border = BorderStroke(1.5.dp, if (selectedTab == 1) LavaCrimson else CardBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = if (selectedTab == 1) ObsidianNight else LavaCrimson,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "BESTIÁRIO ($bossesDiscovered/${BossType.entries.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedTab == 1) ObsidianNight else CreamText,
                            maxLines = 1,
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                // Category filter pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TrophyFilterChip("TODAS", selectedCat == null, CreamText) { selectedCat = null }
                    AchievementCategory.entries.forEach { cat ->
                        val col = when (cat) {
                            AchievementCategory.COMBAT -> LavaCrimson
                            AchievementCategory.EXPLORE -> CyanDash
                            AchievementCategory.COLLECTION -> AmberGold
                        }
                        TrophyFilterChip(cat.label, selectedCat == cat, col) { selectedCat = cat }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(filteredAchs, key = { it.id }) { ach ->
                        AchievementRowCard(
                            ach = ach,
                            current = ach.progress(saveData).coerceAtMost(ach.target),
                            claimed = ach.id in saveData.claimedAchievements,
                            onClaim = { onClaimAchievement(ach) },
                        )
                    }
                }
            } else {
                // Animated live previews of all 12 reworked bosses!
                val animTransition = rememberInfiniteTransition(label = "bestiaryAnim")
                val animTime by animTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 6.28318f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 3600, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart,
                    ),
                    label = "bossLoop",
                )
                val scratchPath = remember { Path() }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(ProgressionCatalog.bossBestiary, key = { it.type.name }) { entry ->
                        BossBestiaryCard(
                            entry = entry,
                            kills = saveData.bossKillsByType[entry.type] ?: 0,
                            animTime = animTime,
                            scratchPath = scratchPath,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrophyFilterChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(999.dp),
        color = if (selected) accent.copy(alpha = 0.25f) else CardSlate,
        border = BorderStroke(1.5.dp, if (selected) accent else CardBorder),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
            color = if (selected) accent else MutedSand,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        )
    }
}

@Composable
private fun AchievementRowCard(
    ach: AchievementDef,
    current: Int,
    claimed: Boolean,
    onClaim: () -> Unit,
) {
    val ready = current >= ach.target && !claimed
    val fraction = (current.toFloat() / ach.target.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSlate,
        border = BorderStroke(
            width = if (ready) 2.dp else 1.2.dp,
            color = when {
                ready -> AmberGold
                claimed -> DinoEmerald.copy(alpha = 0.55f)
                else -> CardBorder
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background((if (claimed) DinoEmerald else ach.accent).copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (claimed) Icons.Filled.CheckCircle else Icons.Filled.EmojiEvents,
                    contentDescription = ach.title,
                    tint = if (claimed) DinoEmerald else ach.accent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = ach.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = CreamText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                        color = ach.accent.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = ach.category.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                            color = ach.accent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = ach.description,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = MutedSand,
                    maxLines = 2,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (claimed) DinoEmerald else ach.accent,
                        trackColor = ObsidianNight.copy(alpha = 0.65f),
                    )
                    Text(
                        text = "$current/${ach.target}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (ready) AmberGold else MutedSand,
                    )
                }
            }
            when {
                claimed -> {
                    Surface(
                        color = DinoEmerald.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = "PAGO",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = DinoEmerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        )
                    }
                }
                ready -> {
                    Button(
                        onClick = onClaim,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianNight),
                        modifier = Modifier.testTag("claim_${ach.id}"),
                    ) {
                        Text(
                            text = buildString {
                                append("+${ach.rewardAmber}Â")
                                if (ach.rewardFossilCoins > 0) append(" +${ach.rewardFossilCoins}🪙")
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                            maxLines = 1,
                        )
                    }
                }
                else -> {
                    Surface(
                        color = DuskSurface,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = buildString {
                                append("+${ach.rewardAmber}Â")
                                if (ach.rewardFossilCoins > 0) append("\n+${ach.rewardFossilCoins}🪙")
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = AmberGold.copy(alpha = 0.8f),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BossBestiaryCard(
    entry: BossInfoEntry,
    kills: Int,
    animTime: Float,
    scratchPath: Path,
) {
    val type = entry.type
    val defeated = kills > 0
    val tierColor = when (type.tier) {
        1 -> DinoEmerald
        2 -> CyanDash
        3 -> SolarOrange
        else -> AmberGold
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardSlate,
        border = BorderStroke(1.5.dp, if (defeated) type.accentColor.copy(alpha = 0.85f) else CardBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Live animated boss Canvas preview!
            Box(
                modifier = Modifier
                    .size(width = 132.dp, height = 108.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1F1436), type.primaryColor.copy(alpha = 0.45f)),
                        ),
                    ),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val scale = min(size.width / 235f, size.height / 215f)
                    val groundY = size.height * 0.86f
                    val centerXNormalized = (size.width * 0.52f) / (GameEngine.WORLD_WIDTH * scale)
                    val hoverY = when (type) {
                        BossType.PTERO_STORM -> 36f
                        BossType.MECHA_ASTEROID -> 28f
                        else -> 0f
                    }
                    val previewState = BossState(
                        type = type,
                        level = type.tier,
                        hp = type.baseHp,
                        maxHp = type.baseHp,
                        x = centerXNormalized,
                        y = hoverY,
                        animTime = animTime,
                        phaseTwo = defeated && type.tier >= 3,
                    )
                    drawReworkedBoss(previewState, scratchPath, groundY, scale)
                }
                Surface(
                    color = ObsidianNight.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                ) {
                    Text(
                        text = "NV.${type.tier}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = tierColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = type.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (defeated) CreamText else type.accentColor,
                            maxLines = 1,
                        )
                        Text(
                            text = type.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSand,
                        )
                    }
                    Surface(
                        color = if (defeated) DinoEmerald.copy(alpha = 0.22f) else DuskSurface,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, if (defeated) DinoEmerald else CardBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                if (defeated) Icons.Rounded.LocalFireDepartment else Icons.Filled.Shield,
                                contentDescription = null,
                                tint = if (defeated) DinoEmerald else MutedSand,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "$kills",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (defeated) DinoEmerald else MutedSand,
                            )
                        }
                    }
                }
                Text(
                    text = "Ataques: ${entry.signatureMoves}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                    color = CreamText.copy(alpha = 0.9f),
                )
                Surface(
                    color = ObsidianNight.copy(alpha = 0.48f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Dica: ${entry.tip}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = AmberGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}
