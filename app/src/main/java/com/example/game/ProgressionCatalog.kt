package com.example.game

import androidx.compose.ui.graphics.Color
import java.util.Calendar

enum class RelicId(
    val title: String,
    val shortLabel: String,
    val description: String,
    val cost: Int,
    val christmasCost: Int = 0,
    val christmasOnly: Boolean = false,
    val accent: Color,
) {
    NONE(
        title = "Sem Relíquia",
        shortLabel = "Nenhuma",
        description = "Jogue com os atributos normais do seu dinossauro.",
        cost = 0,
        accent = Color(0xFFB5A99A),
    ),
    AMBER_HEART(
        title = "Coração de Âmbar",
        shortLabel = "+1 Vida",
        description = "Começa com +1 Coração extra e ganha +20% de Âmbar em tudo.",
        cost = 640,
        accent = Color(0xFFFF4663),
    ),
    STORM_FEATHER(
        title = "Pena da Tormenta",
        shortLabel = "+1 Pulo",
        description = "-22% recarga do Dash e +1 pulo extra no ar!",
        cost = 820,
        accent = Color(0xFF2CE6FF),
    ),
    METEOR_RING(
        title = "Anel do Meteoro",
        shortLabel = "Slam 1.15s",
        description = "Tiros da Meteorada/Sísmico recarregam em 1.15s e causam +25% dano.",
        cost = 940,
        accent = Color(0xFFFFB830),
    ),
    GUARDIAN_SHELL(
        title = "Casco da Shelly",
        shortLabel = "Escudo+",
        description = "Começa toda corrida com Escudo ativo e recarrega +40% mais rápido.",
        cost = 1080,
        accent = Color(0xFF2CE58B),
    ),
    HUNTER_FANG(
        title = "Presa do Predador",
        shortLabel = "+40% Chefe",
        description = "+40% de dano contra Chefes e +30% Fúria por quebra ou esquiva.",
        cost = 1350,
        accent = Color(0xFFFF6B2B),
    ),
    CHRONO_COMPASS(
        title = "Bússola Temporal",
        shortLabel = "-10% Vel.",
        description = "Inimigos ficam 10% mais lentos e seu combo dura +2.0s!",
        cost = 1600,
        accent = Color(0xFFB56BFF),
    ),
    SLED_BELL_CORE(
        title = "Sino do Trenó Jurássico",
        shortLabel = "+Estrelas",
        description = "Relíquia de Dezembro: +35% Estrelas de Natal & Âmbar + Dash mais rápido!",
        cost = 450,
        christmasCost = 18,
        christmasOnly = true,
        accent = Color(0xFFFF3855),
    ),
    FROST_STAR(
        title = "Estrela Polar Pré-Histórica",
        shortLabel = "Gelo +1",
        description = "Relíquia de Dezembro: +1 Vida, Escudo inicial e +30% dano contra chefes!",
        cost = 650,
        christmasCost = 28,
        christmasOnly = true,
        accent = Color(0xFF38F8FF),
    ),
}

enum class AchievementCategory(val label: String) {
    COMBAT("COMBATE"),
    EXPLORE("DISTÂNCIA"),
    COLLECTION("COLEÇÃO"),
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val target: Int,
    val rewardAmber: Int,
    val rewardFossilCoins: Int = 0,
    val accent: Color,
    val progress: (PlayerSaveData) -> Int,
)

data class DailyRewardDef(
    val day: Int,
    val amber: Int,
    val fossilCoins: Int = 0,
    val label: String,
)

data class BossInfoEntry(
    val type: BossType,
    val signatureMoves: String,
    val tip: String,
)

object ProgressionCatalog {

    val dailyRewards: List<DailyRewardDef> = listOf(
        DailyRewardDef(1, amber = 40, label = "+40 Âmbar"),
        DailyRewardDef(2, amber = 65, label = "+65 Âmbar"),
        DailyRewardDef(3, amber = 90, label = "+90 Âmbar"),
        DailyRewardDef(4, amber = 120, label = "+120 Âmbar"),
        DailyRewardDef(5, amber = 150, label = "+150 Âmbar"),
        DailyRewardDef(6, amber = 200, label = "+200 Âmbar"),
        DailyRewardDef(7, amber = 350, fossilCoins = 1, label = "+350 Â + 1 Moeda"),
    )

    fun todayKey(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 10000 +
            (cal.get(Calendar.MONTH) + 1) * 100 +
            cal.get(Calendar.DAY_OF_MONTH)
    }

    fun yesterdayKey(): Int {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return cal.get(Calendar.YEAR) * 10000 +
            (cal.get(Calendar.MONTH) + 1) * 100 +
            cal.get(Calendar.DAY_OF_MONTH)
    }

    fun canClaimDaily(save: PlayerSaveData): Boolean = save.lastDailyClaimDay != todayKey()

    fun nextDailyDay(save: PlayerSaveData): Int {
        val yKey = yesterdayKey()
        return if (save.lastDailyClaimDay == yKey) {
            (save.dailyStreak % dailyRewards.size) + 1
        } else {
            1
        }
    }

    val bossBestiary: List<BossInfoEntry> = listOf(
        BossInfoEntry(
            type = BossType.REXO,
            signatureMoves = "Bola de magma baixa, onda sísmica da cauda, feixe ótico e Orbe Ciano.",
            tip = "Chefe equilibrado! Rebata o orbe ciano com Dash ou pulo para atordoá-lo.",
        ),
        BossInfoEntry(
            type = BossType.VELOCI_NINJA,
            signatureMoves = "Leque de shurikens, corte sombrio, kunais aéreas e Orbe Ciano.",
            tip = "Rebater a kunai brilhante no meio do leque devolve dano altíssimo!",
        ),
        BossInfoEntry(
            type = BossType.DILO_TOXIC,
            signatureMoves = "Arco ácido, jato venenoso, poça tóxica e Orbe Dourado explosivo!",
            tip = "Parry no Orbe Dourado gera onda expansiva, +8 Âmbar e +28 Fúria!",
        ),
        BossInfoEntry(
            type = BossType.TRICERA_BLITZ,
            signatureMoves = "Investida de chifres, catapulta de barris, pisão sísmico e Orbe Violeta.",
            tip = "Use o Orbe Violeta para disparar 3 estilhaços teleguiados!",
        ),
        BossInfoEntry(
            type = BossType.PTERO_STORM,
            signatureMoves = "Raios diagonais no seu rumo, grito sônico, rajada dupla e Orbe Ciano.",
            tip = "Observe o aviso azul no céu — todo raio passa na altura do salto ou deslize.",
        ),
        BossInfoEntry(
            type = BossType.STEGO_PRISM,
            signatureMoves = "Arco solar alto, placas giratórias, cristas no chão e Orbe Dourado.",
            tip = "Agache sob o Arco Solar e aproveite o Orbe Dourado para encher sua Fúria!",
        ),
        BossInfoEntry(
            type = BossType.DRAKOBLOXXER,
            signatureMoves = "Sopro de blocos, chuva de peças diagonais, onda dupla e Núcleo Dourado.",
            tip = "Lendário clássico! Guarde o Dash para atravessar combos e rebata o núcleo!",
        ),
        BossInfoEntry(
            type = BossType.MAMMOTH_COLOSSUS,
            signatureMoves = "Pisão glacial, pilares de gelo destrutíveis, nevasca e Orbe Violeta.",
            tip = "Quebre os pilares de gelo com Dash para ganhar Âmbar extra.",
        ),
        BossInfoEntry(
            type = BossType.SPINO_LEVIATHAN,
            signatureMoves = "Maremoto gigante, raios da vela dorsal, jato d'água e Orbe Abissal.",
            tip = "Guarde pulo duplo para superar o maremoto e agache sob o jato de pressão!",
        ),
        BossInfoEntry(
            type = BossType.CARNO_INFERNO,
            signatureMoves = "Investida de chifres em brasa, brasas duplas, cinzas diagonais e Orbe Dourado.",
            tip = "Velocidade feroz! Pule as cinzas inclinadas e acerte o Parry Dourado.",
        ),
        BossInfoEntry(
            type = BossType.ANKYLO_FORTRESS,
            signatureMoves = "Marretada sísmica dupla, pedregulhos blindados, laser de torre e Orbe Violeta.",
            tip = "O Orbe Violeta atravessa a armadura e reseta 50% do seu Dash!",
        ),
        BossInfoEntry(
            type = BossType.MECHA_ASTEROID,
            signatureMoves = "Barragem orbital mista, chuva de meteoros solares, Ômega Laser e Supernova.",
            tip = "Chefe supremo! Domine os 3 tipos de Parry (Ciano, Dourado e Violeta)!",
        ),
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef(
            id = "ach_first_run",
            title = "Primeiro Rugido",
            description = "Complete 1 corrida em qualquer modo.",
            category = AchievementCategory.EXPLORE,
            target = 1,
            rewardAmber = 30,
            accent = Color(0xFF2CE58B),
            progress = { it.totalRuns },
        ),
        AchievementDef(
            id = "ach_veteran_runs",
            title = "Corredor Ancestral",
            description = "Complete 20 corridas no total.",
            category = AchievementCategory.EXPLORE,
            target = 20,
            rewardAmber = 120,
            accent = Color(0xFF2CE6FF),
            progress = { it.totalRuns },
        ),
        AchievementDef(
            id = "ach_dist_1000",
            title = "Explorador Solar",
            description = "Alcance 1.000m em uma corrida no Caos.",
            category = AchievementCategory.EXPLORE,
            target = 1000,
            rewardAmber = 100,
            accent = Color(0xFFFFB830),
            progress = { it.maxDistance },
        ),
        AchievementDef(
            id = "ach_dist_5000",
            title = "Viajante das Eras",
            description = "Alcance 5.000m no modo Caos.",
            category = AchievementCategory.EXPLORE,
            target = 5000,
            rewardAmber = 280,
            rewardFossilCoins = 1,
            accent = Color(0xFFFF6B2B),
            progress = { it.maxDistance },
        ),
        AchievementDef(
            id = "ach_classic_1000",
            title = "Raiz do Clássico",
            description = "Alcance 1.000m no modo Clássico.",
            category = AchievementCategory.EXPLORE,
            target = 1000,
            rewardAmber = 110,
            accent = Color(0xFF2CE6FF),
            progress = { it.classicMaxDistance },
        ),
        AchievementDef(
            id = "ach_smash_25",
            title = "Demolidor Jurássico",
            description = "Quebre 25 muralhas ou pilhas de barris.",
            category = AchievementCategory.COMBAT,
            target = 25,
            rewardAmber = 90,
            accent = Color(0xFFFFB830),
            progress = { it.totalTreesSmashed },
        ),
        AchievementDef(
            id = "ach_slams_30",
            title = "Rei da Meteorada",
            description = "Execute 30 mergulhos (Meteorada).",
            category = AchievementCategory.COMBAT,
            target = 30,
            rewardAmber = 95,
            accent = Color(0xFFFF6B2B),
            progress = { it.totalSlams },
        ),
        AchievementDef(
            id = "ach_parry_15",
            title = "Reflexo de Diamante",
            description = "Rebata 15 orbes de chefes com Parry.",
            category = AchievementCategory.COMBAT,
            target = 15,
            rewardAmber = 130,
            accent = Color(0xFF2CE6FF),
            progress = { it.totalParries },
        ),
        AchievementDef(
            id = "ach_duck_40",
            title = "Sombra Rasteira",
            description = "Faça 40 esquivas agachado.",
            category = AchievementCategory.COMBAT,
            target = 40,
            rewardAmber = 85,
            accent = Color(0xFFB56BFF),
            progress = { it.totalDucks },
        ),
        AchievementDef(
            id = "ach_boss_5",
            title = "Caçador de Titãs",
            description = "Derrote 5 chefes no total.",
            category = AchievementCategory.COMBAT,
            target = 5,
            rewardAmber = 140,
            accent = Color(0xFFFF4663),
            progress = { it.totalBossesDefeated },
        ),
        AchievementDef(
            id = "ach_boss_drako",
            title = "Lenda do Drakobloxxer",
            description = "Derrote o Drakobloxxer pelo menos 1 vez.",
            category = AchievementCategory.COMBAT,
            target = 1,
            rewardAmber = 180,
            accent = Color(0xFFE8332E),
            progress = { it.bossKillsByType[BossType.DRAKOBLOXXER] ?: 0 },
        ),
        AchievementDef(
            id = "ach_boss_mecha",
            title = "Guardião Cósmico",
            description = "Derrote o Mecha-Asteroide pelo menos 1 vez.",
            category = AchievementCategory.COMBAT,
            target = 1,
            rewardAmber = 260,
            rewardFossilCoins = 1,
            accent = Color(0xFFFFC93C),
            progress = { it.bossKillsByType[BossType.MECHA_ASTEROID] ?: 0 },
        ),
        AchievementDef(
            id = "ach_boss_all",
            title = "Mestre do Bestiário",
            description = "Derrote todos os 12 tipos de chefes.",
            category = AchievementCategory.COMBAT,
            target = BossType.entries.size,
            rewardAmber = 550,
            rewardFossilCoins = 2,
            accent = Color(0xFFFFC93C),
            progress = { save -> BossType.entries.count { (save.bossKillsByType[it] ?: 0) > 0 } },
        ),
        AchievementDef(
            id = "ach_cards_20",
            title = "Arquivista de Cartas",
            description = "Descubra 20 cartas diferentes.",
            category = AchievementCategory.COLLECTION,
            target = 20,
            rewardAmber = 150,
            accent = Color(0xFFB56BFF),
            progress = { it.discoveredCards.size },
        ),
        AchievementDef(
            id = "ach_dinos_6",
            title = "Bando Jurássico",
            description = "Desbloqueie 6 dinossauros jogáveis.",
            category = AchievementCategory.COLLECTION,
            target = 6,
            rewardAmber = 180,
            accent = Color(0xFF2CE58B),
            progress = { it.unlockedSkins.size },
        ),
        AchievementDef(
            id = "ach_relics_3",
            title = "Colecionador de Relíquias",
            description = "Adquira 3 Relíquias na Loja da Shelly.",
            category = AchievementCategory.COLLECTION,
            target = 3,
            rewardAmber = 200,
            accent = Color(0xFFFFB830),
            progress = { save -> save.unlockedRelics.count { it != RelicId.NONE } },
        ),
    )
}
