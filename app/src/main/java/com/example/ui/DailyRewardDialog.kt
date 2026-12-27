package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.game.ChristmasEvent
import com.example.game.DailyRewardDef
import com.example.game.PlayerSaveData
import com.example.game.ProgressionCatalog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardSlate
import com.example.ui.theme.CreamText
import com.example.ui.theme.DinoEmerald
import com.example.ui.theme.DuskSurface
import com.example.ui.theme.EpicViolet
import com.example.ui.theme.MutedSand
import com.example.ui.theme.ObsidianNight

@Composable
fun DailyRewardDialog(
    saveData: PlayerSaveData,
    onClaim: () -> DailyRewardDef?,
    onDismiss: () -> Unit,
) {
    val canClaim = ProgressionCatalog.canClaimDaily(saveData)
    val nextDay = ProgressionCatalog.nextDailyDay(saveData)
    var justClaimed by remember { mutableStateOf<DailyRewardDef?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .widthIn(max = 620.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = CardSlate,
            border = BorderStroke(2.dp, AmberGold.copy(alpha = 0.85f)),
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(DuskSurface, ObsidianNight)))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = AmberGold, modifier = Modifier.size(26.dp))
                        Column {
                            Text(
                                text = "PRESENTE DIÁRIO DA SHELLY",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = AmberGold,
                            )
                            Text(
                                text = "Sequência de 7 dias • Volte todo dia para mais Âmbar!",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSand,
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("daily_close_button")) {
                        Icon(Icons.Filled.Close, contentDescription = "Fechar", tint = CreamText)
                    }
                }

                val decBonus = if (ChristmasEvent.isActive()) " + 3 ★ de Natal!" else ""
                ShellyDialogueRow(
                    quote = when {
                        justClaimed != null -> "Ebaaa! Aqui está seu presente: ${justClaimed!!.label}$decBonus Volte amanhã!"
                        canClaim -> "Separei uma surpresa especial de fósseis pra sua corrida de hoje!$decBonus"
                        else -> "Você já pegou o presente de hoje! Descanse e volte amanhã!"
                    },
                    label = "SHELLY • PRESENTE DIÁRIO",
                    moodHappy = true,
                    avatarSize = 48.dp,
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ProgressionCatalog.dailyRewards.forEach { r ->
                        val claimedAlready = if (canClaim) r.day < nextDay else r.day <= saveData.dailyStreak
                        val isTodayTarget = canClaim && r.day == nextDay
                        val isBigDay = r.fossilCoins > 0

                        Surface(
                            modifier = Modifier.width(82.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isTodayTarget -> AmberGold.copy(alpha = 0.24f)
                                claimedAlready -> DinoEmerald.copy(alpha = 0.16f)
                                isBigDay -> EpicViolet.copy(alpha = 0.20f)
                                else -> CardSlate
                            },
                            border = BorderStroke(
                                width = if (isTodayTarget) 2.2.dp else 1.2.dp,
                                color = when {
                                    isTodayTarget -> AmberGold
                                    claimedAlready -> DinoEmerald
                                    isBigDay -> EpicViolet
                                    else -> CardBorder
                                },
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "DIA ${r.day}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    color = if (isTodayTarget) AmberGold else MutedSand,
                                )
                                Box(
                                    modifier = Modifier.height(24.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (claimedAlready) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = DinoEmerald, modifier = Modifier.size(22.dp))
                                    } else {
                                        Icon(
                                            if (isBigDay) Icons.Filled.CardGiftcard else Icons.Rounded.Diamond,
                                            contentDescription = null,
                                            tint = if (isBigDay) EpicViolet else AmberGold,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = if (isBigDay) "+${r.amber}Â\n+1🪙" else "+${r.amber}Â",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = if (claimedAlready) DinoEmerald else CreamText,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                Button(
                    onClick = {
                        if (canClaim) {
                            val res = onClaim()
                            if (res != null) justClaimed = res
                        } else {
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("claim_daily_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canClaim) AmberGold else DinoEmerald,
                        contentColor = ObsidianNight,
                    ),
                ) {
                    Text(
                        text = if (canClaim) "RESGATAR DIA $nextDay!" else "VOLTAR AO LOBBY",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}
