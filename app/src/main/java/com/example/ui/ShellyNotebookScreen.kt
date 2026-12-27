package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameCatalog
import com.example.game.NotebookEntry
import com.example.game.NotebookTab
import com.example.game.PlayerSaveData
import com.example.game.ShellyNotebookCatalog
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

@Composable
fun ShellyNotebookScreen(
    saveData: PlayerSaveData,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    var selectedTab by remember { mutableStateOf(NotebookTab.DINOS) }
    val fossilsUnlocked = saveData.storyEndingSeen
    val entries = remember(selectedTab) { ShellyNotebookCatalog.byTab(selectedTab) }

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("notebook_back_button")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = CreamText,
                        )
                    }
                    ShellyShopkeeperCanvas(sizeDp = 44.dp, moodHappy = true)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "CADERNO DA SHELLY",
                            style = MaterialTheme.typography.headlineMedium,
                            color = AmberGold,
                            maxLines = 1,
                        )
                        Text(
                            text = "Fatos reais da Paleontologia + Anotações de campo",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = MutedSand,
                            maxLines = 1,
                        )
                    }
                }
                Surface(
                    color = EpicViolet.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, EpicViolet),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, tint = EpicViolet, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (fossilsUnlocked) "3/3 SEÇÕES" else "2/3 SEÇÕES",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                            color = CreamText,
                        )
                    }
                }
            }

            // 3 Tabs Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NotebookTab.entries.forEach { tab ->
                    val active = selectedTab == tab
                    val isLockedTab = tab == NotebookTab.FOSSILS && !fossilsUnlocked
                    val tabColor = when (tab) {
                        NotebookTab.DINOS -> DinoEmerald
                        NotebookTab.PREHISTORY -> AmberGold
                        NotebookTab.FOSSILS -> if (isLockedTab) MutedSand else CyanDash
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedTab = tab }
                            .testTag("notebook_tab_${tab.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) tabColor else CardSlate,
                        border = BorderStroke(1.5.dp, if (active) tabColor else CardBorder),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        ) {
                            if (isLockedTab) {
                                Icon(
                                    Icons.Filled.Lock,
                                    contentDescription = "Bloqueado",
                                    tint = if (active) ObsidianNight else MutedSand,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                            }
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                                color = if (active) ObsidianNight else if (isLockedTab) MutedSand else CreamText,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (selectedTab == NotebookTab.FOSSILS && !fossilsUnlocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        color = DuskSurface,
                        border = BorderStroke(2.dp, EpicViolet),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.widthIn(max = 560.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = EpicViolet, modifier = Modifier.size(44.dp))
                            Text(
                                text = "SEÇÃO DE FÓSSEIS BLOQUEADA",
                                style = MaterialTheme.typography.headlineSmall,
                                color = CreamText,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Esta parte do caderno guarda os segredos da pesquisa de campo da Shelly!\n" +
                                    "Complete o Final da Shelly (libere os ${GameCatalog.regularSkins.size} dinos regulares e alcance 1.000.000 pts no Clássico e no Caos) para desbloquear!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSand,
                                textAlign = TextAlign.Center,
                            )
                            Surface(
                                color = ObsidianNight.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                val regOwned = GameCatalog.regularSkins.count { it.id in saveData.unlockedSkins }
                                Text(
                                    text = "Progresso: Dinos $regOwned/${GameCatalog.regularSkins.size} • Clássico ${saveData.classicBestScore}/1M • Caos ${saveData.bestScore}/1M",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AmberGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(entries, key = { it.id }) { entry ->
                        NotebookEntryCard(
                            entry = entry,
                            dinoCataloged = entry.dinoId?.let { it in saveData.unlockedSkins } ?: true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotebookEntryCard(
    entry: NotebookEntry,
    dinoCataloged: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardSlate,
        border = BorderStroke(1.5.dp, entry.accent.copy(alpha = 0.65f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CreamText,
                    )
                    Text(
                        text = entry.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = entry.accent,
                    )
                }
                if (entry.dinoId != null) {
                    Surface(
                        color = if (dinoCataloged) DinoEmerald.copy(alpha = 0.22f) else DuskSurface,
                        border = BorderStroke(1.dp, if (dinoCataloged) DinoEmerald else CardBorder),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = if (dinoCataloged) "DESBLOQUEADO" else "NA NATUREZA",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = if (dinoCataloged) DinoEmerald else MutedSand,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Surface(
                color = ObsidianNight.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = entry.realFact,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                    color = CreamText.copy(alpha = 0.94f),
                    modifier = Modifier.padding(10.dp),
                )
            }

            Surface(
                color = entry.accent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, entry.accent.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = entry.accent, modifier = Modifier.size(16.dp))
                    Text(
                        text = entry.shellyNote,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium),
                        color = CreamText,
                    )
                }
            }
        }
    }
}
