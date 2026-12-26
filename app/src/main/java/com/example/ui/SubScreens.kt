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
import com.example.game.DinoPreviewCanvas
import com.example.game.DinoSkin
import com.example.game.DinoSkinId
import com.example.game.GameCatalog
import com.example.game.LabUpgrade
import com.example.game.MissionDef
import com.example.game.PlayerSaveData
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
    onBuyOrEquipRelic: (RelicId) -> Unit = {},
    onBack: () -> Unit,
) {
    var shellyQuote by remember { mutableStateOf(GameCatalog.shellyShopWelcomeQuotes.first()) }
    var shellyHappy by remember { mutableStateOf(true) }
    var quoteSeq by remember { mutableIntStateOf(1) }
    var shopTab by remember { mutableIntStateOf(0) } // 0 = Melhorias, 1 = Relíquias

    SubScreenScaffold(
        title = "LOJA DA SHELLY",
        subtitle = "Melhorias & Relíquias Ancestrais",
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
                        label = "RELÍQUIAS (${saveData.unlockedRelics.count { it != RelicId.NONE }}/${RelicId.entries.size - 1})",
                        selected = shopTab == 1,
                        color = EpicViolet,
                        onClick = { shopTab = 1 },
                    )
                }
            }
            if (shopTab == 1) {
                items(RelicId.entries, key = { it.name }) { relic ->
                    val owned = relic in saveData.unlockedRelics
                    val equipped = saveData.equippedRelic == relic
                    val canAfford = saveData.amber >= relic.cost && !owned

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
                                enabled = !equipped,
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
                                    else -> {
                                        Icon(Icons.Rounded.Diamond, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${relic.cost}", style = MaterialTheme.typography.labelLarge)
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
    var skinsModalDino by remember { mutableStateOf<DinoSkin?>(null) }
    var masteryModalDino by remember { mutableStateOf<DinoSkin?>(null) }
    val totalSkinsOwned = remember(saveData.unlockedCharacterSkins) {
        CharacterCatalog.allSkins.count { saveData.isCharacterSkinUnlocked(it.dinoId, it.id) }
    }

    SubScreenScaffold(
        title = "DINOS, SKINS & MAESTRIA",
        subtitle = "${saveData.unlockedSkins.size}/${GameCatalog.skins.size} dinos • $totalSkinsOwned/${CharacterCatalog.allSkins.size} skins • ${saveData.masteredDinos.size} mestres",
        amber = saveData.amber,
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
                    color = if (saveData.storyEndingSeen) AmberGold.copy(alpha = 0.14f) else CardSlate,
                    border = BorderStroke(1.dp, if (saveData.storyEndingSeen) AmberGold.copy(alpha = 0.65f) else EpicViolet.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (saveData.storyEndingSeen) {
                            "MAESTRIA LIBERADA! Complete as 6 missões difíceis de cada dino para desbloquear sua Versão Mestre com coroa dourada e poderes extras!"
                        } else {
                            "Cada dinossauro agora tem 5 SKINS próprias (Clássico P&B, Dandy's World, Arcade e Escavação). Termine o Final da Shelly para liberar as Maestrias!"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                        color = if (saveData.storyEndingSeen) AmberGold else CreamText.copy(alpha = 0.9f),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            items(GameCatalog.skins, key = { it.id.name }) { skin ->
                val unlocked = skin.id in saveData.unlockedSkins
                val selected = skin.id == saveData.selectedSkin
                val canAfford = saveData.amber >= skin.cost
                val isMastered = skin.id in saveData.masteredDinos
                val activeCharSkin = CharacterCatalog.resolveSkin(saveData, skin.id)
                val dinoSkinsList = CharacterCatalog.skinsFor(skin.id)
                val ownedSkinsCount = dinoSkinsList.count { saveData.isCharacterSkinUnlocked(skin.id, it.id) }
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
                            else -> CardBorder
                        },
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
                            charSkin = activeCharSkin,
                            isMastered = isMastered,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ObsidianNight.copy(alpha = 0.65f)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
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
                                text = activeCharSkin?.let { "${skin.title} • Skin: ${it.name}" } ?: skin.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = activeCharSkin?.previewColor ?: skin.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                skin.perkLabel,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = CreamText.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = { onUnlockOrSelect(skin) },
                                    enabled = unlocked || canAfford,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (selected) DinoEmerald else if (unlocked) CyanDash else AmberGold,
                                        contentColor = ObsidianNight,
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("skin_${skin.id.name.lowercase()}"),
                                ) {
                                    when {
                                        selected -> {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("EQUIPADO", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                                        }
                                        unlocked -> Text("EQUIPAR", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                                        else -> {
                                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("${skin.cost}", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                                        }
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { skinsModalDino = skin }
                                        .testTag("open_skins_${skin.id.name.lowercase()}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = EpicViolet.copy(alpha = 0.22f),
                                    border = BorderStroke(1.5.dp, EpicViolet),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                    ) {
                                        Text(
                                            text = "SKINS ($ownedSkinsCount/${dinoSkinsList.size})",
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                            color = CreamText,
                                            maxLines = 1,
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { masteryModalDino = skin }
                                        .testTag("open_mastery_${skin.id.name.lowercase()}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isMastered -> AmberGold.copy(alpha = 0.28f)
                                        saveData.storyEndingSeen -> SolarOrange.copy(alpha = 0.20f)
                                        else -> ObsidianNight.copy(alpha = 0.5f)
                                    },
                                    border = BorderStroke(
                                        1.5.dp,
                                        when {
                                            isMastered -> AmberGold
                                            saveData.storyEndingSeen -> SolarOrange
                                            else -> CardBorder
                                        },
                                    ),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        if (!saveData.storyEndingSeen) {
                                            Icon(Icons.Filled.Lock, contentDescription = null, tint = MutedSand, modifier = Modifier.size(14.dp))
                                        }
                                        Text(
                                            text = if (isMastered) "MESTRE 6/6"
                                            else if (saveData.storyEndingSeen) "MAESTRIA ($completedMasteryCount/6)"
                                            else "MAESTRIA",
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                            color = when {
                                                isMastered -> AmberGold
                                                saveData.storyEndingSeen -> CreamText
                                                else -> MutedSand
                                            },
                                            maxLines = 1,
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

    skinsModalDino?.let { dino ->
        CharacterSkinsModal(
            dino = dino,
            saveData = saveData,
            onSelectOrBuy = { cs -> onUnlockOrSelectCharacterSkin(dino.id, cs) },
            onDismiss = { skinsModalDino = null },
        )
    }

    masteryModalDino?.let { dino ->
        CharacterMasteryModal(
            dino = dino,
            saveData = saveData,
            onDismiss = { masteryModalDino = null },
        )
    }
}

@Composable
private fun CharacterSkinsModal(
    dino: DinoSkin,
    saveData: PlayerSaveData,
    onSelectOrBuy: (CharacterSkinDef) -> Unit,
    onDismiss: () -> Unit,
) {
    val skins = remember(dino.id) { CharacterCatalog.skinsFor(dino.id) }
    val activeId = saveData.activeCharacterSkinId(dino.id)
    val isMastered = dino.id in saveData.masteredDinos

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianNight.copy(alpha = 0.78f))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = DuskSurface,
                border = BorderStroke(2.dp, EpicViolet),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 720.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("SKINS • ${dino.name.uppercase()}", style = MaterialTheme.typography.headlineSmall, color = CreamText)
                            Text("Skins exclusivas deste personagem • Âmbar: ${saveData.amber}", style = MaterialTheme.typography.labelSmall, color = AmberGold)
                        }
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = CardSlate, contentColor = CreamText),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("FECHAR", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        skins.forEach { cs ->
                            val owned = saveData.isCharacterSkinUnlocked(dino.id, cs.id)
                            val equipped = cs.id == activeId
                            val canBuy = !cs.digOnly && saveData.amber >= cs.cost
                            val overridePreview = if (cs.id.endsWith("_original")) null else cs
                            val tagColor = when {
                                cs.digOnly -> EpicViolet
                                cs.themeTag.contains("DANDY") -> Color(0xFFFF7EB6)
                                cs.isMonochromeClassic -> Color(0xFFE6E6E6)
                                cs.themeTag == "ORIGINAL" -> dino.primary
                                else -> CyanDash
                            }
                            Surface(
                                color = CardSlate,
                                border = BorderStroke(if (equipped) 2.5.dp else 1.5.dp, if (equipped) DinoEmerald else tagColor.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.width(156.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Surface(color = tagColor.copy(alpha = 0.22f), shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = cs.themeTag,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                                            color = tagColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                    DinoPreviewCanvas(
                                        skin = dino,
                                        charSkin = overridePreview,
                                        isMastered = isMastered,
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ObsidianNight.copy(alpha = 0.72f)),
                                    )
                                    Text(
                                        text = cs.name,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                        color = CreamText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = cs.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = MutedSand,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Button(
                                        onClick = { onSelectOrBuy(cs) },
                                        enabled = owned || canBuy,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = when {
                                                equipped -> DinoEmerald
                                                owned -> CyanDash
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
                                                owned -> "EQUIPAR"
                                                cs.digOnly -> "ESCAVAR"
                                                else -> "${cs.cost} Â"
                                            },
                                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                            maxLines = 1,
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

@Composable
private fun CharacterMasteryModal(
    dino: DinoSkin,
    saveData: PlayerSaveData,
    onDismiss: () -> Unit,
) {
    val unlocked = saveData.storyEndingSeen
    val isMastered = dino.id in saveData.masteredDinos
    val missions = remember(dino.id) { CharacterCatalog.masteryMissionsFor(dino.id) }
    val perk = remember(dino.id) { CharacterCatalog.masteredPerkFor(dino.id) }
    val progress = saveData.masteryProgress[dino.id].orEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianNight.copy(alpha = 0.80f))
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = DuskSurface,
                border = BorderStroke(2.dp, if (isMastered) AmberGold else SolarOrange),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 720.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DinoPreviewCanvas(
                                skin = dino,
                                charSkin = CharacterCatalog.resolveSkin(saveData, dino.id),
                                isMastered = true,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianNight.copy(alpha = 0.7f)),
                            )
                            Column {
                                Text(
                                    text = "MAESTRIA • ${dino.name.uppercase()}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = AmberGold,
                                )
                                Text(
                                    text = "${perk.title} — ${perk.description}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isMastered) DinoEmerald else CreamText.copy(alpha = 0.88f),
                                    maxLines = 2,
                                )
                            }
                        }
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = CardSlate, contentColor = CreamText),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("FECHAR", style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp))
                        }
                    }

                    if (!unlocked) {
                        Surface(
                            color = CardSlate,
                            border = BorderStroke(1.5.dp, EpicViolet),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = EpicViolet, modifier = Modifier.size(34.dp))
                                Text("MAESTRIAS BLOQUEADAS", style = MaterialTheme.typography.titleLarge, color = CreamText)
                                Text(
                                    "Complete o Final da Shelly (libere todos os 13 dinos + corra 1.000.000m no Clássico e no Caos) para desbloquear as 6 missões difíceis de cada personagem!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSand,
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(missions, key = { it.metric.name }) { m ->
                                val cur = (progress[m.metric] ?: 0).coerceAtMost(m.target)
                                val done = cur >= m.target
                                Surface(
                                    color = CardSlate,
                                    border = BorderStroke(1.dp, if (done) DinoEmerald else CardBorder),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(m.title, style = MaterialTheme.typography.labelMedium, color = if (done) DinoEmerald else CreamText, modifier = Modifier.weight(1f))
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
                                                .height(6.dp)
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
