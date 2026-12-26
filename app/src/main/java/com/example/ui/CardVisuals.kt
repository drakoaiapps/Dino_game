package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.DoubleArrow
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CardDef
import com.example.game.CardId
import com.example.ui.theme.CreamText
import com.example.ui.theme.ObsidianNight

fun cardIcon(id: CardId): ImageVector = when (id) {
    CardId.DOUBLE_JUMP_PLUS -> Icons.Rounded.RocketLaunch
    CardId.WIND_BOOTS -> Icons.Filled.Speed
    CardId.AMBER_MAGNET -> Icons.Filled.AutoAwesome
    CardId.GOLDEN_AMBER -> Icons.Rounded.Diamond
    CardId.THICK_HIDE -> Icons.Filled.Favorite
    CardId.AGILE_DUCK -> Icons.Filled.Compress
    CardId.OBSIDIAN_SHIELD -> Icons.Filled.Shield
    CardId.METEOR_WAVE -> Icons.Rounded.Waves
    CardId.DASH_BLADE -> Icons.Filled.DoubleArrow
    CardId.EXPLOSIVE_PARRY -> Icons.Filled.SyncAlt
    CardId.ETERNAL_FURY -> Icons.Filled.Whatshot
    CardId.FIRE_TRAIL -> Icons.Filled.LocalFireDepartment
    CardId.ANCESTRAL_COMET -> Icons.Filled.Flare
    CardId.GHOST_BODY -> Icons.Filled.VisibilityOff
    CardId.SEISMIC_BOUNCE -> Icons.Filled.Bolt
    CardId.SABER_NOVA -> Icons.Filled.Star
    CardId.PHOENIX_REVIVE -> Icons.Filled.LocalFireDepartment
    CardId.REX_SOVEREIGNTY -> Icons.Filled.Star
    CardId.LUMBERJACK_DASH -> Icons.Filled.DoubleArrow
    CardId.SHELTER_BUNKER -> Icons.Filled.Shield
    CardId.QUAKE_ABSORBER -> Icons.Rounded.Waves
    CardId.BOUNCE_MASTERY -> Icons.Rounded.RocketLaunch
    CardId.TURBO_SLIDE -> Icons.Filled.Compress
    CardId.DRAKO_BREATH -> Icons.Filled.LocalFireDepartment
    CardId.METEOR_WARD -> Icons.Filled.Flare
    CardId.BONE_TURRET -> Icons.Filled.Bolt
    CardId.STORM_PARRY -> Icons.Filled.SyncAlt
    CardId.ECHO_CLONE -> Icons.Filled.VisibilityOff
    CardId.TAR_RUNNER -> Icons.Filled.Speed
    CardId.GREED_ECLIPSE -> Icons.Rounded.Diamond
    CardId.IRON_SCALES -> Icons.Filled.Shield
    CardId.CATACLYSM_NOVA -> Icons.Filled.Whatshot
    CardId.SHELLY_CHRONO -> Icons.Filled.Speed
    CardId.FOSSIL_ECHO -> Icons.Filled.AutoAwesome
    CardId.FUTURE_SHIELD -> Icons.Filled.Shield
    CardId.QUANTUM_DASH -> Icons.Filled.DoubleArrow
    CardId.VAMPIRE_FANG -> Icons.Filled.Favorite
    CardId.COMBO_FRENZY -> Icons.Filled.Speed
    CardId.DOUBLE_CRIT -> Icons.Filled.Bolt
    CardId.BARREL_GOLD -> Icons.Rounded.Diamond
    CardId.BOSS_HUNTER -> Icons.Filled.Whatshot
    CardId.AIR_SURGE -> Icons.Rounded.Waves
}

@Composable
fun RogueliteCardItem(
    card: CardDef,
    currentStacks: Int,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    discovered: Boolean = true,
    compact: Boolean = false,
) {
    val accent = if (discovered) card.rarity.accent else Color(0xFF564B73)
    val bgBrush = Brush.verticalGradient(
        if (discovered) listOf(card.rarity.bgTop, card.rarity.bgBottom)
        else listOf(Color(0xFF231C35), Color(0xFF191326)),
    )

    Surface(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onClick() }
                        .testTag("card_${card.id.name.lowercase()}")
                } else {
                    Modifier
                },
            ),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (discovered) 2.dp else 1.dp, accent.copy(alpha = if (discovered) 0.9f else 0.45f)),
        color = Color.Transparent,
        tonalElevation = 6.dp,
    ) {
        Box(
            modifier = Modifier
                .background(bgBrush)
                .padding(horizontal = if (compact) 12.dp else 14.dp, vertical = if (compact) 12.dp else 14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = if (compact) Alignment.Start else Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = if (card.secretFromDig && discovered) Color(0xFFFFC93C).copy(alpha = 0.25f) else accent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = when {
                                !discovered && card.secretFromDig -> "SECRETA • ESCAVAÇÃO"
                                !discovered -> "BLOQUEADA"
                                card.secretFromDig -> "SECRETA • ${card.rarity.label}"
                                else -> card.rarity.label
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (card.secretFromDig) Color(0xFFFFC93C) else accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                    if (currentStacks > 0) {
                        Surface(
                            color = accent,
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = "Nv.$currentStacks",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ObsidianNight,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(if (compact) 8.dp else 10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (compact) 40.dp else 46.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = cardIcon(card.id),
                            contentDescription = card.title,
                            tint = accent,
                            modifier = Modifier.size(if (compact) 22.dp else 26.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (discovered) card.title else "Carta Misteriosa",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = if (compact) 14.sp else 16.sp,
                            ),
                            color = CreamText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (discovered) card.tag else "DESCUBRA NA CORRIDA",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent.copy(alpha = 0.9f),
                            maxLines = 1,
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (discovered) card.description else "Jogue mais corridas e derrote chefes para liberar esta carta.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CreamText.copy(alpha = 0.86f),
                    maxLines = if (compact) 3 else 3,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (discovered) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = ObsidianNight.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = card.statText,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }
    }
}
