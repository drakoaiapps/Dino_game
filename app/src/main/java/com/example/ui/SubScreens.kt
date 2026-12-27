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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.game.CardRarity
import com.example.game.CharacterCatalog
import com.example.game.CharacterSkinDef
import com.example.game.ChristmasEvent
import com.example.game.DinoAbilities
import com.example.game.DinoPreviewCanvas
import com.example.game.DinoSkin
import com.example.game.DinoSkinId
import com.example.game.GameCatalog
import com.example.game.LabUpgrade
import com.example.game.MissionDef
import com.example.game.PlayerSaveData
import com.example.game.PowerPreviewCanvas
import com.example.game.RelicId
import com.example.game.UpgradeId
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
private fun SubScreenScaffold(
    title: String,
    subtitle: String,
    amber: Int,
    christmasStars: Int = 0,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    BackHandler { onBack() }
    val showStars = ChristmasEvent.isActive() || christmasStars > 0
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (showStars) {
                        Surface(
                            color = LavaCrimson.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, LavaCrimson.copy(alpha = 0.8f)),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = "Estrelas de Natal", tint = AmberGold, modifier = Modifier.size(15.dp))
                                Text("$christmasStars", style = MaterialTheme.typography.labelLarge, color = CreamText)
                            }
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
    onBuyOrEquipRelic: (RelicId) -> Unit = {},
    onBack: () -> Unit,
) {
    var shellyQuote by remember { mutableStateOf(GameCatalog.shellyShopWelcomeQuotes.first()) }
    var shellyHappy by remember { mutableStateOf(true) }
    var quoteSeq by remember { mutableIntStateOf(1) }
    var shopTab by remember { mutableIntStateOf(0) } // 0 = Melhorias, 1 = Relíquias

    val decActive = ChristmasEvent.isActive()
    val visibleRelics = remember(saveData.unlockedRelics, decActive) {
        RelicId.entries.filter { !it.christmasOnly || decActive || it in saveData.unlockedRelics }
    }

    SubScreenScaffold(
        title = "LOJA DA SHELLY",
        subtitle = "Melhorias & Relíquias Ancestrais",
        amber = saveData.amber,
        christmasStars = saveData.christmasStars,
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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilterPill(
                        label = "MELHORIAS (${GameCatalog.upgrades.size})",
                        selected = shopTab == 0,
                        color = AmberGold,
                        onClick = { shopTab = 0 },
                    )
                    FilterPill(
                        label = "RELÍQUIAS (${saveData.unlockedRelics.count { it != RelicId.NONE }}/${visibleRelics.size - 1})",
                        selected = shopTab == 1,
                        color = EpicViolet,
                        onClick = { shopTab = 1 },
                    )
                }
            }
            if (shopTab == 1) {
                items(visibleRelics, key = { it.name }) { relic ->
                    val owned = relic in saveData.unlockedRelics
                    val equipped = saveData.equippedRelic == relic
                    val seasonalBlocked = relic.christmasOnly && !decActive && !owned
                    val canAfford = !owned &&
                        !seasonalBlocked &&
                        saveData.amber >= relic.cost &&
                        saveData.christmasStars >= relic.christmasCost

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CardSlate,
                        border = BorderStroke(
                            width = if (equipped) 2.dp else 1.5.dp,
                            color = if (equipped) relic.accent else if (owned) DinoEmerald.copy(alpha = 0.55f) else CardBorder,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(relic.accent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (equipped) Icons.Filled.Check else Icons.Rounded.Stars,
                                    contentDescription = relic.title,
                                    tint = relic.accent,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(relic.title, style = MaterialTheme.typography.titleMedium, color = CreamText)
                                    Surface(
                                        color = relic.accent.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = relic.shortLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                            color = relic.accent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                    if (relic.christmasOnly) {
                                        Surface(
                                            color = LavaCrimson.copy(alpha = 0.24f),
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = "NATAL",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                                                color = AmberGold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                Text(relic.description, style = MaterialTheme.typography.bodyMedium, color = MutedSand)
                            }
                            Button(
                                onClick = {
                                    if (owned || canAfford) {
                                        onBuyOrEquipRelic(relic)
                                        shellyHappy = true
                                        shellyQuote = if (owned) {
                                            "Boa escolha! Equipando ${relic.title} pra sua próxima aventura!"
                                        } else {
                                            "Essa relíquia é raríssima! Cuide bem dela!"
                                        }
                                    } else {
                                        shellyHappy = false
                                        shellyQuote = GameCatalog.shellyNoAmberQuotes[quoteSeq % GameCatalog.shellyNoAmberQuotes.size]
                                        quoteSeq++
                                    }
                                },
                                enabled = !equipped && !seasonalBlocked,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (owned) DinoEmerald else if (canAfford) AmberGold else DuskSurface,
                                    contentColor = if (owned || canAfford) ObsidianNight else MutedSand,
                                    disabledContainerColor = relic.accent.copy(alpha = 0.22f),
                                    disabledContentColor = relic.accent,
                                ),
                                modifier = Modifier.testTag("relic_${relic.name.lowercase()}"),
                            ) {
                                when {
                                    equipped -> Text("EQUIPADA", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                                    owned -> Text("EQUIPAR", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                                    seasonalBlocked -> Text("DEZEMBRO", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                                    else -> {
                                        Icon(Icons.Rounded.Diamond, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (relic.christmasCost > 0) "${relic.cost} + ${relic.christmasCost}★" else "${relic.cost}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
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
}

@Composable
fun DinosScreen(
    saveData: PlayerSaveData,
    onUnlockOrSelect: (DinoSkin) -> Unit,
    onUnlockOrSelectCharacterSkin: (DinoSkinId, CharacterSkinDef) -> Unit = { _, _ -> },
    onBack: () -> Unit,
) {
    var detailModalDino by remember { mutableStateOf<DinoSkin?>(null) }
    val decActive = ChristmasEvent.isActive()
    val visibleDinos = remember(saveData.unlockedSkins, decActive) {
        GameCatalog.skins.filter { !it.isChristmasExclusive || decActive || it.id in saveData.unlockedSkins }
    }
    val totalSkinsOwned = remember(saveData.unlockedCharacterSkins) {
        CharacterCatalog.allSkins.count { saveData.isCharacterSkinUnlocked(it.dinoId, it.id) }
    }

    SubScreenScaffold(
        title = "DINOS, PODERES & SKINS",
        subtitle = "${saveData.unlockedSkins.size}/${visibleDinos.size} dinos • $totalSkinsOwned skins • ${saveData.masteredDinos.size} mestres",
        amber = saveData.amber,
        christmasStars = saveData.christmasStars,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (decActive) LavaCrimson.copy(alpha = 0.16f) else if (saveData.storyEndingSeen) AmberGold.copy(alpha = 0.14f) else CardSlate,
                    border = BorderStroke(
                        1.dp,
                        if (decActive) LavaCrimson else if (saveData.storyEndingSeen) AmberGold.copy(alpha = 0.65f) else EpicViolet.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = buildString {
                            append("Toque em qualquer dinossauro para abrir a prévia animada da Passiva e Habilidade 100% Fúria, Skins, História e Comprar/Equipar!")
                            if (decActive) append(" Evento de Dezembro ativo: ${ChristmasEvent.badgeText()}!")
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                        color = if (decActive) AmberGold else CreamText.copy(alpha = 0.92f),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            items(visibleDinos, key = { it.id.name }) { skin ->
                val unlocked = skin.id in saveData.unlockedSkins
                val selected = skin.id == saveData.selectedSkin
                val isMastered = skin.id in saveData.masteredDinos
                val activeCharSkin = CharacterCatalog.resolveSkin(saveData, skin.id)
                val ability = remember(skin.id) { DinoAbilities.get(skin.id) }
                val visibleCharSkins = CharacterCatalog.visibleSkinsFor(skin.id, saveData)
                val ownedSkinsCount = visibleCharSkins.count { saveData.isCharacterSkinUnlocked(skin.id, it.id) }
                val masteryMissions = CharacterCatalog.masteryMissionsFor(skin.id)
                val dinoProgress = saveData.masteryProgress[skin.id].orEmpty()
                val completedMasteryCount = masteryMissions.count { (dinoProgress[it.metric] ?: 0) >= it.target }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CardSlate,
                    border = BorderStroke(
                        width = if (isMastered || selected) 2.5.dp else 1.5.dp,
                        color = when {
                            isMastered -> AmberGold
                            selected -> activeCharSkin?.previewColor ?: skin.primary
                            skin.isChristmasExclusive -> LavaCrimson.copy(alpha = 0.7f)
                            else -> CardBorder
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { detailModalDino = skin }
                        .testTag("dino_card_${skin.id.name.lowercase()}"),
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
                            charSkin = activeCharSkin,
                            isMastered = isMastered,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ObsidianNight.copy(alpha = 0.65f)),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(skin.name, style = MaterialTheme.typography.headlineSmall, color = CreamText)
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
                                if (skin.isChristmasExclusive) {
                                    Surface(color = LavaCrimson, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "NATAL",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                                            color = CreamText,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                if (isMastered) {
                                    Surface(color = AmberGold, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "MESTRE",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                            color = ObsidianNight,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Passiva: ${ability.passiveTitle} • Fúria 100%: ${ability.furyTitle}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AmberGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = skin.perkLabel,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                                color = CreamText.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        selected -> DinoEmerald
                                        unlocked -> CyanDash.copy(alpha = 0.22f)
                                        else -> AmberGold.copy(alpha = 0.20f)
                                    },
                                    border = BorderStroke(1.dp, if (selected) DinoEmerald else if (unlocked) CyanDash else AmberGold),
                                ) {
                                    Text(
                                        text = when {
                                            selected -> "EQUIPADO"
                                            unlocked -> "LIBERADO"
                                            skin.christmasCost > 0 -> "${skin.cost} Â + ${skin.christmasCost} ★"
                                            else -> "${skin.cost} Â"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                                        color = if (selected) ObsidianNight else if (unlocked) CyanDash else AmberGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = EpicViolet.copy(alpha = 0.20f),
                                    border = BorderStroke(1.dp, EpicViolet.copy(alpha = 0.7f)),
                                ) {
                                    Text(
                                        text = "SKINS $ownedSkinsCount/${visibleCharSkins.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = CreamText,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    )
                                }
                                if (saveData.storyEndingSeen) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = AmberGold.copy(alpha = 0.16f),
                                    ) {
                                        Text(
                                            text = if (isMastered) "MESTRE 6/6" else "MAESTRIA $completedMasteryCount/6",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                            color = AmberGold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SolarOrange,
                                ) {
                                    Text(
                                        text = if (unlocked) "VER DETALHES & EQUIPAR" else "VER DETALHES & COMPRAR",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = ObsidianNight,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    detailModalDino?.let { dino ->
        DinoDetailModal(
            dino = dino,
            saveData = saveData,
            onUnlockOrSelect = onUnlockOrSelect,
            onUnlockOrSelectCharacterSkin = { cs -> onUnlockOrSelectCharacterSkin(dino.id, cs) },
            onDismiss = { detailModalDino = null },
        )
    }
}

@Composable
private fun DinoDetailModal(
    dino: DinoSkin,
    saveData: PlayerSaveData,
    onUnlockOrSelect: (DinoSkin) -> Unit,
    onUnlockOrSelectCharacterSkin: (CharacterSkinDef) -> Unit,
    onDismiss: () -> Unit,
) {
    var activeTab by remember(dino.id) { mutableIntStateOf(0) } // 0 = Poderes & História, 1 = Skins, 2 = Maestria
    val decActive = ChristmasEvent.isActive()
    val unlocked = dino.id in saveData.unlockedSkins
    val selected = dino.id == saveData.selectedSkin
    val isMastered = dino.id in saveData.masteredDinos
    val ability = remember(dino.id) { DinoAbilities.get(dino.id) }
    val activeCharSkin = CharacterCatalog.resolveSkin(saveData, dino.id)
    val activeSkinId = saveData.activeCharacterSkinId(dino.id)
    val visibleSkins = remember(dino.id, saveData.secretMillionMetersReached, saveData.unlockedCharacterSkins, decActive) {
        CharacterCatalog.visibleSkinsFor(dino.id, saveData)
    }
    val ownedSkinsCount = visibleSkins.count { saveData.isCharacterSkinUnlocked(dino.id, it.id) }
    val seasonalBlocked = !unlocked && dino.isChristmasExclusive && !decActive
    val canAffordDino = !unlocked &&
        !seasonalBlocked &&
        saveData.amber >= dino.cost &&
        saveData.christmasStars >= dino.christmasCost

    val masteryMissions = remember(dino.id) { CharacterCatalog.masteryMissionsFor(dino.id) }
    val perk = remember(dino.id) { CharacterCatalog.masteredPerkFor(dino.id) }
    val progress = saveData.masteryProgress[dino.id].orEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianNight.copy(alpha = 0.84f))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = DuskSurface,
                border = BorderStroke(2.dp, if (isMastered) AmberGold else dino.primary),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .widthIn(max = 860.dp),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            DinoPreviewCanvas(
                                skin = dino,
                                charSkin = activeCharSkin,
                                isMastered = isMastered,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianNight.copy(alpha = 0.72f)),
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(dino.name, style = MaterialTheme.typography.headlineSmall, color = CreamText)
                                    Surface(color = dino.primary.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = dino.speciesLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = dino.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                    if (isMastered) {
                                        Surface(color = AmberGold, shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                text = "MESTRE",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                color = ObsidianNight,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${dino.title} • Âmbar: ${saveData.amber}" +
                                        if (decActive || saveData.christmasStars > 0) " • ★ ${saveData.christmasStars}" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberGold,
                                    maxLines = 1,
                                )
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_dino_detail")) {
                            Icon(Icons.Filled.Close, contentDescription = "Fechar detalhes", tint = CreamText)
                        }
                    }

                    // Widescreen Split Body: Left = Live Video Preview + Buy/Equip CTA, Right = Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(262.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(0.95f),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            PowerPreviewCanvas(
                                skin = dino,
                                charSkin = activeCharSkin,
                                ability = ability,
                                isMastered = isMastered,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            )
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = CardSlate,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = dino.perkLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = CreamText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { onUnlockOrSelect(dino) },
                                enabled = unlocked || canAffordDino,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        selected -> DinoEmerald
                                        unlocked -> CyanDash
                                        canAffordDino -> AmberGold
                                        else -> CardSlate
                                    },
                                    contentColor = if (selected || unlocked || canAffordDino) ObsidianNight else MutedSand,
                                    disabledContainerColor = CardSlate,
                                    disabledContentColor = MutedSand,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("skin_${dino.id.name.lowercase()}"),
                            ) {
                                when {
                                    selected -> {
                                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("EQUIPADO", style = MaterialTheme.typography.labelLarge)
                                    }
                                    unlocked -> {
                                        Text("EQUIPAR PERSONAGEM", style = MaterialTheme.typography.labelLarge)
                                    }
                                    seasonalBlocked -> {
                                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("EXCLUSIVO DE DEZEMBRO", style = MaterialTheme.typography.labelLarge)
                                    }
                                    else -> {
                                        Icon(Icons.Rounded.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        val priceText = if (dino.christmasCost > 0) {
                                            "COMPRAR • ${dino.cost} Â + ${dino.christmasCost} ★"
                                        } else {
                                            "COMPRAR • ${dino.cost} ÂMBAR"
                                        }
                                        Text(priceText, style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp), maxLines = 1)
                                    }
                                }
                            }
                        }

                        // Right Panel: 3 Detail Tabs
                        Column(
                            modifier = Modifier.weight(1.15f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                DetailTabPill("PODERES & HISTÓRIA", activeTab == 0, CyanDash, Modifier.weight(1f)) { activeTab = 0 }
                                DetailTabPill("SKINS ($ownedSkinsCount/${visibleSkins.size})", activeTab == 1, EpicViolet, Modifier.weight(0.95f)) { activeTab = 1 }
                                DetailTabPill("MAESTRIA", activeTab == 2, AmberGold, Modifier.weight(0.85f)) { activeTab = 2 }
                            }

                            when (activeTab) {
                                0 -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Surface(
                                            color = CardSlate,
                                            border = BorderStroke(1.dp, CyanDash.copy(alpha = 0.65f)),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text("PASSIVA • ${ability.passiveTitle.uppercase()}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CyanDash)
                                                Text(ability.passiveDesc, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp), color = CreamText)
                                            }
                                        }
                                        Surface(
                                            color = CardSlate,
                                            border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.7f)),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text("HABILIDADE 100% FÚRIA • ${ability.furyTitle.uppercase()}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AmberGold)
                                                Text(ability.furyDesc, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp), color = CreamText)
                                            }
                                        }
                                        Surface(
                                            color = if (isMastered) DinoEmerald.copy(alpha = 0.14f) else ObsidianNight.copy(alpha = 0.55f),
                                            border = BorderStroke(1.dp, if (isMastered) DinoEmerald else CardBorder),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Icon(
                                                        imageVector = if (isMastered) Icons.Filled.AutoAwesome else Icons.Filled.Lock,
                                                        contentDescription = null,
                                                        tint = if (isMastered) DinoEmerald else MutedSand,
                                                        modifier = Modifier.size(15.dp),
                                                    )
                                                    Text(
                                                        text = if (isMastered) "HISTÓRIA DO PERSONAGEM" else "HISTÓRIA (BLOQUEADA • MAESTRIA)",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = if (isMastered) DinoEmerald else MutedSand,
                                                    )
                                                }
                                                Text(
                                                    text = if (isMastered) ability.loreStory else "Conclua todas as 6 missões de Maestria deste personagem para revelar a história secreta dele!",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                                                    color = if (isMastered) CreamText else MutedSand,
                                                )
                                            }
                                        }
                                    }
                                }

                                1 -> {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        visibleSkins.forEach { cs ->
                                            val skinOwned = saveData.isCharacterSkinUnlocked(dino.id, cs.id)
                                            val equipped = cs.id == activeSkinId
                                            val seasonalSkinBlocked = !skinOwned && cs.christmasOnly && !decActive
                                            val canBuySkin = !cs.digOnly &&
                                                !seasonalSkinBlocked &&
                                                saveData.amber >= cs.cost &&
                                                saveData.christmasStars >= cs.christmasCost
                                            val overridePreview = if (cs.id.endsWith("_original")) null else cs
                                            val tagColor = when {
                                                cs.digOnly -> EpicViolet
                                                cs.christmasOnly -> LavaCrimson
                                                cs.secretFutureOnly -> CyanDash
                                                cs.themeTag.contains("DANDY") -> Color(0xFFFF7EB6)
                                                cs.isMonochromeClassic -> Color(0xFFE6E6E6)
                                                cs.themeTag == "ORIGINAL" -> dino.primary
                                                else -> CyanDash
                                            }
                                            Surface(
                                                color = CardSlate,
                                                border = BorderStroke(if (equipped) 2.5.dp else 1.5.dp, if (equipped) DinoEmerald else tagColor.copy(alpha = 0.6f)),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.width(142.dp),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(8.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                                ) {
                                                    Surface(color = tagColor.copy(alpha = 0.22f), shape = RoundedCornerShape(6.dp)) {
                                                        Text(
                                                            text = cs.themeTag,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                                            color = tagColor,
                                                            maxLines = 1,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                        )
                                                    }
                                                    DinoPreviewCanvas(
                                                        skin = dino,
                                                        charSkin = overridePreview,
                                                        isMastered = isMastered,
                                                        modifier = Modifier
                                                            .size(66.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(ObsidianNight.copy(alpha = 0.72f)),
                                                    )
                                                    Text(
                                                        text = cs.name,
                                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                                        color = CreamText,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    Text(
                                                        text = cs.subtitle,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                                        color = MutedSand,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    Button(
                                                        onClick = { onUnlockOrSelectCharacterSkin(cs) },
                                                        enabled = skinOwned || canBuySkin,
                                                        shape = RoundedCornerShape(10.dp),
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = when {
                                                                equipped -> DinoEmerald
                                                                skinOwned -> CyanDash
                                                                cs.digOnly -> EpicViolet.copy(alpha = 0.4f)
                                                                else -> AmberGold
                                                            },
                                                            contentColor = ObsidianNight,
                                                            disabledContainerColor = ObsidianNight.copy(alpha = 0.6f),
                                                            disabledContentColor = if (cs.digOnly) EpicViolet else MutedSand,
                                                        ),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(48.dp)
                                                            .testTag("char_skin_${cs.id}"),
                                                    ) {
                                                        Text(
                                                            text = when {
                                                                equipped -> "USANDO"
                                                                skinOwned -> "EQUIPAR"
                                                                cs.digOnly -> "ESCAVAR"
                                                                seasonalSkinBlocked -> "DEZ."
                                                                cs.christmasCost > 0 -> "${cs.cost}Â+${cs.christmasCost}★"
                                                                else -> "${cs.cost} Â"
                                                            },
                                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp),
                                                            maxLines = 1,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                else -> {
                                    if (!saveData.storyEndingSeen) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Surface(
                                                color = CardSlate,
                                                border = BorderStroke(1.5.dp, EpicViolet),
                                                shape = RoundedCornerShape(16.dp),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(16.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = EpicViolet, modifier = Modifier.size(30.dp))
                                                    Text("MAESTRIAS BLOQUEADAS", style = MaterialTheme.typography.titleMedium, color = CreamText)
                                                    Text(
                                                        "Complete o Final da Shelly (libere todos os ${GameCatalog.regularSkins.size} dinos regulares e atinja 1.000.000 pts no Clássico e no Caos) para desbloquear as 6 missões difíceis de cada personagem!",
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                                                        color = MutedSand,
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Surface(
                                                color = (if (isMastered) DinoEmerald else AmberGold).copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Text(
                                                    text = "${perk.title}: ${perk.description}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                                    color = if (isMastered) DinoEmerald else AmberGold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                )
                                            }
                                            LazyColumn(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                items(masteryMissions, key = { it.metric.name }) { m ->
                                                    val cur = (progress[m.metric] ?: 0).coerceAtMost(m.target)
                                                    val done = cur >= m.target
                                                    Surface(
                                                        color = CardSlate,
                                                        border = BorderStroke(1.dp, if (done) DinoEmerald else CardBorder),
                                                        shape = RoundedCornerShape(12.dp),
                                                    ) {
                                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically,
                                                            ) {
                                                                Text(m.title, style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp), color = if (done) DinoEmerald else CreamText, modifier = Modifier.weight(1f))
                                                                Text(
                                                                    text = if (done) "FEITO!" else "$cur / ${m.target}",
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                                    color = if (done) DinoEmerald else AmberGold,
                                                                )
                                                            }
                                                            Spacer(Modifier.height(4.dp))
                                                            LinearProgressIndicator(
                                                                progress = { cur.toFloat() / m.target.coerceAtLeast(1) },
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .height(5.dp)
                                                                    .clip(RoundedCornerShape(999.dp)),
                                                                color = if (done) DinoEmerald else AmberGold,
                                                                trackColor = ObsidianNight.copy(alpha = 0.6f),
                                                            )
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
                }
            }
        }
    }
}

@Composable
private fun DetailTabPill(
    label: String,
    selected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (selected) color else CardSlate,
        border = BorderStroke(1.5.dp, if (selected) color else CardBorder),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = if (selected) ObsidianNight else CreamText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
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
