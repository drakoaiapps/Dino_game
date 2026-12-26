package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Stars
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.game.CardRarity
import com.example.game.DinoPreviewCanvas
import com.example.game.DinoSkin
import com.example.game.GameCatalog
import com.example.game.LabUpgrade
import com.example.game.MissionDef
import com.example.game.PlayerSaveData
import com.example.game.UpgradeId
import com.example.game.VisualSkinDef
import com.example.game.VisualSkinId
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSlate
import com.example.ui.theme.CreamText
import com.example.ui.theme.CyanDash
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.DuskSurface
import com.example.ui.theme.LavaCrimson
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SolarOrange

@Composable
private fun SubScreenScaffold(
    title: String,
    subtitle: String,
    amber: Int,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    BackHandler { onBack() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF281A45), ObsidianNight)),
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .align(Alignment.TopCenter)
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.content_desc_back),
                            tint = CreamText,
                        )
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = CreamText,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSand,
                        )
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
                        Text("$amber", style = MaterialTheme.typography.labelLarge, color = AmberGold)
                    }
                }
            }
            content()
        }
    }
}

@Composable
fun CardsScreen(
    saveData: PlayerSaveData,
    onBack: () -> Unit,
) {
    var selectedRarity by remember { mutableStateOf<CardRarity?>(null) }
    val filtered = remember(selectedRarity) {
        if (selectedRarity == null) GameCatalog.cards
        else GameCatalog.cards.filter { it.rarity == selectedRarity }
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_boss_emblem) else null

    SubScreenScaffold(
        title = "CARTAS",
        subtitle = "${saveData.discoveredCards.size}/${GameCatalog.cards.size} descobertas",
        amber = saveData.amber,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7f)
                        .clip(RoundedCornerShape(18.dp)),
                ) {
                    AsyncImage(
                        model = R.drawable.img_boss_emblem,
                        contentDescription = stringResource(R.string.content_desc_boss),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ObsidianNight.copy(alpha = 0.88f), ObsidianNight.copy(alpha = 0.2f)),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(16.dp),
                    ) {
                        Text(
                            text = "MONTE SEU CAOS",
                            style = MaterialTheme.typography.titleLarge,
                            color = AmberGold,
                        )
                        Text(
                            text = "Combine cartas entre chefes para criar sinergias absurdas!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CreamText,
                            maxLines = 2,
                        )
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterPill(
                        label = "TODAS",
                        selected = selectedRarity == null,
                        color = CreamText,
                        onClick = { selectedRarity = null },
                    )
                    CardRarity.entries.forEach { rarity ->
                        FilterPill(
                            label = rarity.label,
                            selected = selectedRarity == rarity,
                            color = rarity.accent,
                            onClick = { selectedRarity = rarity },
                        )
                    }
                }
            }
            items(filtered, key = { it.id.name }) { card ->
                RogueliteCardItem(
                    card = card,
                    currentStacks = 0,
                    onClick = null,
                    discovered = card.id in saveData.discoveredCards,
                    compact = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(999.dp),
        color = if (selected) color.copy(alpha = 0.25f) else CardSlate,
        border = BorderStroke(1.5.dp, if (selected) color else CardBorder),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
            color = if (selected) color else MutedSand,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        )
    }
}

@Composable
fun ShopScreen(
    saveData: PlayerSaveData,
    onBuyUpgrade: (LabUpgrade) -> Unit,
    onBack: () -> Unit,
) {
    var shellyQuote by remember { mutableStateOf(GameCatalog.shellyShopWelcomeQuotes.first()) }
    var shellyHappy by remember { mutableStateOf(true) }
    var quoteSeq by remember { mutableStateOf(1) }

    SubScreenScaffold(
        title = "LOJA DA SHELLY",
        subtitle = "Melhorias permanentes offline",
        amber = saveData.amber,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                ShellyDialogueRow(
                    quote = shellyQuote,
                    label = "SHELLY • MERCADORA DE FÓSSEIS",
                    moodHappy = shellyHappy,
                    avatarSize = 72.dp,
                    onClick = {
                        shellyHappy = true
                        shellyQuote = GameCatalog.shellyShopWelcomeQuotes[quoteSeq % GameCatalog.shellyShopWelcomeQuotes.size]
                        quoteSeq++
                    },
                    modifier = Modifier.fillMaxWidth().testTag("shelly_shop_banner"),
                )
            }
            items(GameCatalog.upgrades, key = { it.id.name }) { up ->
                val level = saveData.upgradeLevels[up.id] ?: 0
                val isMax = level >= up.maxLevel
                val cost = GameCatalog.upgradeCost(up, level)
                val canAfford = saveData.amber >= cost && !isMax

                val icon = when (up.id) {
                    UpgradeId.VITALITY -> Icons.Filled.Favorite
                    UpgradeId.DASH_ENGINE -> Icons.Filled.Bolt
                    UpgradeId.MAGNET_CORE -> Icons.Rounded.Stars
                    UpgradeId.AMBER_FORTUNE -> Icons.Rounded.Diamond
                    UpgradeId.FURY_IGNITION -> Icons.Filled.Whatshot
                }
                val accent = when (up.id) {
                    UpgradeId.VITALITY -> LavaCrimson
                    UpgradeId.DASH_ENGINE -> CyanDash
                    UpgradeId.MAGNET_CORE -> DinoEmerald
                    UpgradeId.AMBER_FORTUNE -> AmberGold
                    UpgradeId.FURY_IGNITION -> SolarOrange
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardSlate,
                    border = BorderStroke(1.5.dp, if (isMax) DinoEmerald.copy(alpha = 0.6f) else CardBorder),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(icon, contentDescription = up.title, tint = accent, modifier = Modifier.size(26.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(up.title, style = MaterialTheme.typography.titleLarge, color = CreamText)
                                Text(up.description, style = MaterialTheme.typography.bodyMedium, color = MutedSand)
                            }
                            Surface(
                                color = accent.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = up.bonusPerLevel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                repeat(up.maxLevel) { idx ->
                                    Box(
                                        modifier = Modifier
                                            .size(width = 22.dp, height = 8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (idx < level) accent else ObsidianNight.copy(alpha = 0.6f)),
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    if (canAfford) {
                                        onBuyUpgrade(up)
                                        shellyHappy = true
                                        shellyQuote = GameCatalog.shellyBuyQuotes[quoteSeq % GameCatalog.shellyBuyQuotes.size]
                                        quoteSeq++
                                    } else if (!isMax) {
                                        shellyHappy = false
                                        shellyQuote = GameCatalog.shellyNoAmberQuotes[quoteSeq % GameCatalog.shellyNoAmberQuotes.size]
                                        quoteSeq++
                                    }
                                },
                                enabled = !isMax,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (canAfford) AmberGold else DuskSurface,
                                    contentColor = if (canAfford) ObsidianNight else MutedSand,
                                    disabledContainerColor = DinoEmerald.copy(alpha = 0.25f),
                                    disabledContentColor = DinoEmerald,
                                ),
                                modifier = Modifier.testTag("buy_${up.id.name.lowercase()}"),
                            ) {
                                if (isMax) {
                                    Text("MÁXIMO", style = MaterialTheme.typography.labelLarge)
                                } else {
                                    Icon(Icons.Rounded.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("$cost", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DinosScreen(
    saveData: PlayerSaveData,
    onUnlockOrSelect: (DinoSkin) -> Unit,
    onUnlockOrSelectVisualSkin: (VisualSkinDef) -> Unit = {},
    onBack: () -> Unit,
) {
    val activeVisual = GameCatalog.visualSkinMap[saveData.selectedVisualSkin]?.takeIf { it.id != VisualSkinId.ORIGINAL }

    SubScreenScaffold(
        title = "DINOS & SKINS",
        subtitle = "${saveData.unlockedSkins.size}/${GameCatalog.skins.size} espécies • ${saveData.unlockedVisualSkins.size}/${GameCatalog.visualSkins.size} skins",
        amber = saveData.amber,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Horizontal Cosmetic Skins Bar (previewed live on ALL 13 dinosaurs!)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "SKINS (USE EM QUALQUER DINO)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                        color = AmberGold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GameCatalog.visualSkins.forEach { vs ->
                            val owned = vs.id in saveData.unlockedVisualSkins
                            val eq = vs.id == saveData.selectedVisualSkin
                            val canBuy = !vs.digOnly && saveData.amber >= vs.cost
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = owned || canBuy) { onUnlockOrSelectVisualSkin(vs) }
                                    .testTag("visual_skin_${vs.id.name.lowercase()}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (eq) vs.previewColor.copy(alpha = 0.24f) else CardSlate,
                                border = BorderStroke(
                                    width = if (eq) 2.5.dp else 1.dp,
                                    color = if (eq) vs.previewColor else if (vs.digOnly && !owned) Color(0xFFB56BFF).copy(alpha = 0.55f) else CardBorder,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(vs.previewColor),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (!owned) {
                                            Icon(Icons.Filled.Lock, contentDescription = null, tint = ObsidianNight, modifier = Modifier.size(12.dp))
                                        } else if (eq) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = ObsidianNight, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = vs.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (eq) CreamText else CreamText.copy(alpha = 0.85f),
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = when {
                                                eq -> "EQUIPADA"
                                                owned -> "USAR"
                                                vs.digOnly -> "ESCAVAÇÃO"
                                                else -> "${vs.cost} Âmbar"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = when {
                                                eq -> DinoEmerald
                                                vs.digOnly && !owned -> Color(0xFFC27BFF)
                                                else -> AmberGold
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(GameCatalog.skins, key = { it.id.name }) { skin ->
                val unlocked = skin.id in saveData.unlockedSkins
                val selected = skin.id == saveData.selectedSkin
                val canAfford = saveData.amber >= skin.cost

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CardSlate,
                    border = BorderStroke(
                        width = if (selected) 2.5.dp else 1.5.dp,
                        color = if (selected) (activeVisual?.previewColor ?: skin.primary) else CardBorder,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DinoPreviewCanvas(
                            skin = skin,
                            visualSkin = activeVisual,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ObsidianNight.copy(alpha = 0.65f)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(skin.name, style = MaterialTheme.typography.headlineMedium, color = CreamText)
                                Surface(
                                    color = skin.primary.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = skin.speciesLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = skin.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(skin.title, style = MaterialTheme.typography.labelSmall, color = skin.primary)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                skin.perkLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CreamText.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { onUnlockOrSelect(skin) },
                                enabled = unlocked || canAfford,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) DinoEmerald else if (unlocked) CyanDash else AmberGold,
                                    contentColor = ObsidianNight,
                                ),
                                modifier = Modifier.testTag("skin_${skin.id.name.lowercase()}"),
                            ) {
                                when {
                                    selected -> {
                                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("EQUIPADO", style = MaterialTheme.typography.labelLarge)
                                    }
                                    unlocked -> {
                                        Text("EQUIPAR", style = MaterialTheme.typography.labelLarge)
                                    }
                                    else -> {
                                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${skin.cost} Âmbar", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MissionsScreen(
    saveData: PlayerSaveData,
    onClaim: (MissionDef) -> Unit,
    onBack: () -> Unit,
) {
    SubScreenScaffold(
        title = "MISSÕES",
        subtitle = "Complete desafios offline para ganhar Âmbar",
        amber = saveData.amber,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(GameCatalog.missions, key = { it.id }) { m ->
                val prog = (saveData.missionProgress[m.id] ?: 0).coerceAtMost(m.target)
                val claimed = m.id in saveData.claimedMissions
                val ready = prog >= m.target && !claimed

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardSlate,
                    border = BorderStroke(
                        if (ready) 2.dp else 1.dp,
                        if (ready) DinoEmerald else if (claimed) CardBorder.copy(alpha = 0.5f) else CardBorder,
                    ),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = m.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (claimed) MutedSand else CreamText,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = AmberGold.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = "+${m.rewardAmber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberGold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                LinearProgressIndicator(
                                    progress = { prog.toFloat() / m.target },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = if (claimed) MutedSand else if (ready) DinoEmerald else CyanDash,
                                    trackColor = ObsidianNight.copy(alpha = 0.6f),
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "$prog / ${m.target}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSand,
                                )
                            }
                            Button(
                                onClick = { onClaim(m) },
                                enabled = ready,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DinoEmerald,
                                    contentColor = ObsidianNight,
                                ),
                                modifier = Modifier.testTag("claim_${m.id}"),
                            ) {
                                Text(
                                    text = when {
                                        claimed -> "FEITO"
                                        ready -> "RESGATAR"
                                        else -> "EM CURSO"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
