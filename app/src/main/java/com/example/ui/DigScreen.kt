package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CharacterCatalog
import com.example.game.DigReward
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
import com.example.ui.theme.LavaCrimson
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SolarOrange
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

private enum class DigStage {
    IDLE,
    GRID,
    TIMING,
    REWARD,
}

private enum class DigTool {
    PICKAXE,
    BRUSH,
}

@Composable
fun DigScreen(
    saveData: PlayerSaveData,
    onPerformDig: (useFossilCoin: Boolean, bonusAmberFromMinigame: Int) -> DigReward?,
    onPebbleAmber: (Int) -> Unit,
    onBack: () -> Unit,
    onWatchEnding: () -> Unit,
) {
    BackHandler { onBack() }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val remainingMs = (saveData.nextDigAvailableMs - nowMs).coerceAtLeast(0L)
    val timerReady = remainingMs == 0L

    var stage by remember { mutableStateOf(DigStage.IDLE) }
    var useCoinForCurrentDig by remember { mutableStateOf(false) }
    var activeTool by remember { mutableStateOf(DigTool.PICKAXE) }
    var fossilIndex by remember { mutableIntStateOf(Random.nextInt(9)) }
    val rockHp = remember { mutableStateListOf(2, 2, 2, 2, 2, 2, 2, 2, 2) }
    var cleanProgress by remember { mutableIntStateOf(0) } // 0..2
    var statusTip by remember { mutableStateOf("Use a Picareta para achar o brilho dourado!") }

    // Fun timing minigame (EXTRA coins only — NEVER alters rare item drop rates!)
    var markerPos by remember { mutableFloatStateOf(0.1f) }
    var markerDir by remember { mutableFloatStateOf(1f) }
    var targetCenter by remember { mutableFloatStateOf(0.55f) }
    var timingBonusWon by remember { mutableIntStateOf(0) }
    var lastReward by remember { mutableStateOf<DigReward?>(null) }

    LaunchedEffect(stage) {
        if (stage == DigStage.TIMING) {
            targetCenter = 0.28f + Random.nextFloat() * 0.44f
            markerPos = 0.05f
            markerDir = 1f
            while (stage == DigStage.TIMING) {
                delay(16L)
                markerPos += markerDir * 0.022f
                if (markerPos >= 0.96f) {
                    markerPos = 0.96f
                    markerDir = -1f
                } else if (markerPos <= 0.04f) {
                    markerPos = 0.04f
                    markerDir = 1f
                }
            }
        }
    }

    fun startExcavation(usingCoin: Boolean) {
        useCoinForCurrentDig = usingCoin
        activeTool = DigTool.PICKAXE
        fossilIndex = Random.nextInt(9)
        for (i in 0 until 9) rockHp[i] = 2
        cleanProgress = 0
        timingBonusWon = 0
        lastReward = null
        statusTip = "Quebre as pedras com a Picareta para achar o fóssil!"
        stage = DigStage.GRID
    }

    val digSkinsOwned = CharacterCatalog.digOnlySkins.count { saveData.isCharacterSkinUnlocked(it.dinoId, it.id) }
    val secretCardsOwned = GameCatalog.secretDigCards.count { it.id in saveData.discoveredCards }
    val fossilsOwned = saveData.collectedFossils.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF3E261C), Color(0xFF211528), ObsidianNight)))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp)) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("dig_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = CreamText)
                    }
                    Column {
                        Text("ESCAVAÇÃO DA SHELLY", style = MaterialTheme.typography.headlineSmall, color = AmberGold)
                        Text(
                            "A cada 1 hora • Fósseis, Skins e Cartas Secretas!",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSand,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = EpicViolet.copy(alpha = 0.22f),
                        border = BorderStroke(1.5.dp, EpicViolet),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = "Moedas de Fóssil", tint = EpicViolet, modifier = Modifier.size(16.dp))
                            Text("${saveData.fossilCoins}", style = MaterialTheme.typography.labelLarge, color = CreamText)
                        }
                    }
                    Surface(
                        color = AmberGold.copy(alpha = 0.20f),
                        border = BorderStroke(1.5.dp, AmberGold),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Diamond, contentDescription = "Âmbar", tint = AmberGold, modifier = Modifier.size(16.dp))
                            Text("${saveData.amber}", style = MaterialTheme.typography.labelLarge, color = AmberGold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // LEFT: Interactive Excavation Minigame Area
                Surface(
                    color = DuskSurface.copy(alpha = 0.90f),
                    border = BorderStroke(2.dp, AmberGold.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight(),
                ) {
                    if (!saveData.digUnlocked) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = AmberGold, modifier = Modifier.size(44.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("ESCAVAÇÃO BLOQUEADA", style = MaterialTheme.typography.headlineSmall, color = CreamText)
                            Spacer(Modifier.height(6.dp))
                            val regularOwned = GameCatalog.regularSkins.count { it.id in saveData.unlockedSkins }
                            Text(
                                "Complete a pesquisa secreta da Shelly:\n" +
                                    "• Dinos regulares: $regularOwned/${GameCatalog.regularSkins.size}\n" +
                                    "• Clássico: ${saveData.classicBestScore} / 1.000.000 pts\n" +
                                    "• Caos: ${saveData.bestScore} / 1.000.000 pts",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSand,
                                textAlign = TextAlign.Center,
                            )
                            if (saveData.canTriggerShellyEnding()) {
                                Spacer(Modifier.height(14.dp))
                                Button(
                                    onClick = onWatchEnding,
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianNight),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text("VER FINAL DA SHELLY!", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    } else {
                        AnimatedContent(
                            targetState = stage,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "dig_stage",
                        ) { cur ->
                            when (cur) {
                                DigStage.IDLE -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(
                                            imageVector = if (timerReady) Icons.Filled.Construction else Icons.Filled.Schedule,
                                            contentDescription = null,
                                            tint = if (timerReady) DinoEmerald else AmberGold,
                                            modifier = Modifier.size(44.dp),
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = if (timerReady) "ESCAVAÇÃO PRONTA!" else "PRÓXIMA EM ${formatCooldown(remainingMs)}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = if (timerReady) DinoEmerald else AmberGold,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "1) Cave a rocha com Picareta e limpe com Pincel.\n2) Acerte a barra dourada pra ganhar +Âmbar extra!",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                            color = MutedSand,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(Modifier.height(14.dp))
                                        if (timerReady) {
                                            Button(
                                                onClick = { startExcavation(usingCoin = false) },
                                                colors = ButtonDefaults.buttonColors(containerColor = DinoEmerald, contentColor = ObsidianNight),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth(0.75f)
                                                    .height(50.dp)
                                                    .testTag("start_free_dig_button"),
                                            ) {
                                                Text("COMEÇAR A CAVAR!", style = MaterialTheme.typography.labelLarge)
                                            }
                                        }
                                        if (saveData.fossilCoins > 0) {
                                            Spacer(Modifier.height(8.dp))
                                            OutlinedButton(
                                                onClick = { startExcavation(usingCoin = true) },
                                                border = BorderStroke(1.5.dp, EpicViolet),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth(0.75f)
                                                    .height(48.dp)
                                                    .testTag("start_coin_dig_button"),
                                            ) {
                                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = EpicViolet, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("CAVAR COM 1 MOEDA (${saveData.fossilCoins})", color = CreamText, style = MaterialTheme.typography.labelLarge)
                                            }
                                        }
                                    }
                                }

                                DigStage.GRID -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            ToolChip(
                                                label = "PICARETA",
                                                selected = activeTool == DigTool.PICKAXE,
                                                color = SolarOrange,
                                                icon = Icons.Filled.Construction,
                                                onClick = { activeTool = DigTool.PICKAXE },
                                                modifier = Modifier.weight(1f),
                                            )
                                            ToolChip(
                                                label = "PINCEL",
                                                selected = activeTool == DigTool.BRUSH,
                                                color = CyanDash,
                                                icon = Icons.Filled.Brush,
                                                onClick = { activeTool = DigTool.BRUSH },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }

                                        Text(
                                            text = statusTip,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AmberGold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                        )

                                        // 3x3 Interactive Rock Grid
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            for (r in 0 until 3) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    for (c in 0 until 3) {
                                                        val idx = r * 3 + c
                                                        val hp = rockHp[idx]
                                                        val isFossil = idx == fossilIndex
                                                        val tileColor = when {
                                                            hp == 0 && isFossil -> AmberGold.copy(alpha = 0.30f)
                                                            hp == 0 -> Color(0xFF281D1A)
                                                            hp == 1 -> Color(0xFF7D523A)
                                                            else -> Color(0xFF5A3B2B)
                                                        }
                                                        val borderColor = when {
                                                            hp == 0 && isFossil -> AmberGold
                                                            hp == 0 -> CardBorder.copy(alpha = 0.3f)
                                                            else -> Color(0xFFA06E4B)
                                                        }
                                                        Surface(
                                                            modifier = Modifier
                                                                .size(width = 88.dp, height = 60.dp)
                                                                .clip(RoundedCornerShape(12.dp))
                                                                .clickable {
                                                                    if (hp > 0) {
                                                                        val dmg = if (activeTool == DigTool.PICKAXE) 1 else 0
                                                                        if (dmg == 0) {
                                                                            statusTip = "Use a PICARETA pra quebrar a pedra!"
                                                                        } else {
                                                                            rockHp[idx] = (hp - dmg).coerceAtLeast(0)
                                                                            if (rockHp[idx] == 0) {
                                                                                if (isFossil) {
                                                                                    activeTool = DigTool.BRUSH
                                                                                    statusTip = "ACHOU! Troque/clique com o PINCEL (2x)!"
                                                                                } else {
                                                                                    if (Random.nextFloat() < 0.45f) {
                                                                                        onPebbleAmber(2)
                                                                                        statusTip = "Pedrinha de Âmbar +2! Continue cavando!"
                                                                                    } else {
                                                                                        statusTip = "Só poeira... procure em outro bloco!"
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    } else if (isFossil) {
                                                                        if (activeTool != DigTool.BRUSH) {
                                                                            statusTip = "Use o PINCEL pra não quebrar o fóssil!"
                                                                        } else {
                                                                            cleanProgress++
                                                                            if (cleanProgress >= 2) {
                                                                                stage = DigStage.TIMING
                                                                            } else {
                                                                                statusTip = "Quase limpo! Pincele mais 1 vez!"
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                                .testTag("dig_tile_$idx"),
                                                            color = tileColor,
                                                            border = BorderStroke(if (hp == 0 && isFossil) 2.5.dp else 1.5.dp, borderColor),
                                                            shape = RoundedCornerShape(12.dp),
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Text(
                                                                    text = when {
                                                                        hp == 0 && isFossil && cleanProgress == 0 -> "FÓSSIL!"
                                                                        hp == 0 && isFossil -> "LIMPAR ${cleanProgress}/2"
                                                                        hp == 0 -> "·"
                                                                        hp == 1 -> "RACHADO"
                                                                        else -> "ROCHA"
                                                                    },
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                                                                    color = if (hp == 0 && isFossil) AmberGold else CreamText.copy(alpha = 0.85f),
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                DigStage.TIMING -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Text("MINIGAME BÔNUS!", style = MaterialTheme.typography.headlineSmall, color = AmberGold)
                                        Text(
                                            "Acerte o centro dourado para ganhar +Âmbar extra!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CreamText,
                                            textAlign = TextAlign.Center,
                                        )
                                        Text(
                                            "(Apenas bônus de moedas — não muda a chance de raros!)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanDash,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(Modifier.height(16.dp))

                                        // Timing Track
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.92f)
                                                .height(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(ObsidianNight),
                                        ) {
                                            // Target golden zone
                                            val zoneStart = (targetCenter - 0.11f).coerceIn(0f, 0.78f)
                                            Row(modifier = Modifier.fillMaxSize()) {
                                                if (zoneStart > 0f) Spacer(Modifier.weight(zoneStart))
                                                Box(
                                                    modifier = Modifier
                                                        .weight(0.22f)
                                                        .fillMaxHeight()
                                                        .background(DinoEmerald.copy(alpha = 0.55f)),
                                                )
                                                val tail = (1f - zoneStart - 0.22f).coerceAtLeast(0.01f)
                                                Spacer(Modifier.weight(tail))
                                            }
                                            // Moving needle
                                            Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                                                if (markerPos > 0.01f) Spacer(Modifier.weight(markerPos))
                                                Box(
                                                    modifier = Modifier
                                                        .width(10.dp)
                                                        .fillMaxHeight()
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(AmberGold),
                                                )
                                                val right = (1f - markerPos).coerceAtLeast(0.01f)
                                                Spacer(Modifier.weight(right))
                                            }
                                        }

                                        Spacer(Modifier.height(18.dp))
                                        Button(
                                            onClick = {
                                                val dist = abs(markerPos - targetCenter)
                                                val bonus = when {
                                                    dist <= 0.11f -> 35
                                                    dist <= 0.22f -> 15
                                                    else -> 5
                                                }
                                                timingBonusWon = bonus
                                                lastReward = onPerformDig(useCoinForCurrentDig, bonus)
                                                stage = DigStage.REWARD
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianNight),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth(0.7f)
                                                .height(50.dp)
                                                .testTag("dig_timing_hit_button"),
                                        ) {
                                            Text("ACERTAR!", style = MaterialTheme.typography.headlineSmall)
                                        }
                                    }
                                }

                                DigStage.REWARD -> {
                                    val r = lastReward
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        val headline = when (r) {
                                            is DigReward.SkinFound -> "NOVA SKIN EXCLUSIVA!"
                                            is DigReward.SecretCardFound -> "CARTA SECRETA!"
                                            is DigReward.FossilFound -> if (r.isDuplicate) "FÓSSIL REPETIDO!" else "NOVO FÓSSIL!"
                                            is DigReward.AmberTreasure -> "TESOURO DE ÂMBAR!"
                                            null -> "ESCAVAÇÃO CONCLUÍDA"
                                        }
                                        val detail = when (r) {
                                            is DigReward.SkinFound -> "${r.skin.name} (${r.dinoName})\nAgora disponível em DINOS → SKINS!"
                                            is DigReward.SecretCardFound -> "${r.card.title}\n${r.card.statText}"
                                            is DigReward.FossilFound -> "${r.fossil.name} (+${r.bonusAmber} Âmbar)\n${r.fossil.description}"
                                            is DigReward.AmberTreasure -> "+${r.amount} Âmbar brilhante!"
                                            null -> ""
                                        }
                                        val accent = when (r) {
                                            is DigReward.SkinFound -> EpicViolet
                                            is DigReward.SecretCardFound -> CyanDash
                                            is DigReward.FossilFound -> r.fossil.color
                                            else -> AmberGold
                                        }
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(44.dp))
                                        Spacer(Modifier.height(6.dp))
                                        Text(headline, style = MaterialTheme.typography.headlineSmall, color = accent, textAlign = TextAlign.Center)
                                        Spacer(Modifier.height(6.dp))
                                        Text(detail, style = MaterialTheme.typography.bodyMedium, color = CreamText, textAlign = TextAlign.Center)
                                        Spacer(Modifier.height(8.dp))
                                        Surface(color = DinoEmerald.copy(alpha = 0.2f), shape = RoundedCornerShape(999.dp)) {
                                            Text(
                                                "Bônus do minigame: +$timingBonusWon Âmbar!",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = DinoEmerald,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            )
                                        }
                                        Spacer(Modifier.height(14.dp))
                                        Button(
                                            onClick = { stage = DigStage.IDLE },
                                            colors = ButtonDefaults.buttonColors(containerColor = SolarOrange, contentColor = ObsidianNight),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Text("CONTINUAR", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // RIGHT: Museum Collection Counters + Shelly Bubble
                Column(
                    modifier = Modifier
                        .weight(0.85f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ShellyDialogueRow(
                        quote = if (saveData.digUnlocked) {
                            "Volte a cada 1 hora! Tem fósseis, skins exclusivas e cartas secretas do futuro!"
                        } else {
                            "Libere os ${GameCatalog.regularSkins.size} dinos regulares e faça 1.000.000 pts no Clássico e no Caos!"
                        },
                        label = "SHELLY • MUSEU DO FUTURO",
                        avatarSize = 48.dp,
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CollectionBadge("FÓSSEL", "$fossilsOwned/${GameCatalog.fossils.size}", AmberGold, Modifier.weight(1f))
                        CollectionBadge("SKINS", "$digSkinsOwned/${CharacterCatalog.digOnlySkins.size}", EpicViolet, Modifier.weight(1f))
                        CollectionBadge("CARTAS", "$secretCardsOwned/${GameCatalog.secretDigCards.size}", CyanDash, Modifier.weight(1f))
                    }

                    Surface(
                        color = CardSlate,
                        border = BorderStroke(1.dp, CardBorder),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(GameCatalog.fossils, key = { it.id }) { f ->
                                val owned = f.id in saveData.collectedFossils
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ObsidianNight.copy(alpha = 0.45f))
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(if (owned) f.color else MutedSand.copy(alpha = 0.25f)),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (owned) f.name else "Fóssil Misterioso",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (owned) CreamText else MutedSand,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = if (owned) f.era else "Cave para descobrir",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = MutedSand.copy(alpha = 0.8f),
                                        )
                                    }
                                    if (owned) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Coletado", tint = DinoEmerald, modifier = Modifier.size(16.dp))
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
private fun ToolChip(
    label: String,
    selected: Boolean,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = if (selected) color.copy(alpha = 0.25f) else CardSlate,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) color else CardBorder),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Icon(icon, contentDescription = label, tint = if (selected) color else MutedSand, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp), color = if (selected) color else MutedSand)
        }
    }
}

@Composable
private fun CollectionBadge(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = CreamText)
        }
    }
}

private fun formatCooldown(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}
