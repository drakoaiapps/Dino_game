package com.example.game

import androidx.compose.ui.graphics.Color

enum class AppScreen {
    MENU,
    PLAYING,
    CARDS,
    SHOP,
    DINOS,
    MISSIONS,
    DIG,
    STORY_ENDING,
    TROPHIES,
}

enum class GameMode(val label: String, val shortLabel: String, val subtitle: String, val accent: Color) {
    CHAOS("CAOS / DIFICULDADE", "CAOS", "Cartas, chefes e eventos", Color(0xFFFF7A2E)),
    CLASSIC("CLÁSSICO", "CLÁSSICO", "Só pulo • vel. suave", Color(0xFF2CE6FF)),
    AMBER_RUSH("CORRIDA DO OURO", "OURO 1x/D", "45s • 1x por dia • Âmbar reduzido", Color(0xFFFFC93C)),
    BOSS_GAUNTLET("ARENA DE CHEFES", "ARENA", "Chefes seguidos + 2 cartas", Color(0xFFFF4663)),
    ONE_HIT_DASH("MODO INSTINTO", "INSTINTO", "1 vida • Dash 0.55s • 3x pts", Color(0xFFB56BFF)),
}

enum class GamePhase {
    IDLE,
    PLAYING,
    DRAFT,
    PAUSED,
    GAME_OVER,
}

enum class Difficulty(
    val id: String,
    val label: String,
    val subtitle: String,
    val baseSpeed: Float,
    val speedScale: Float,
    val baseHearts: Int,
    val startShield: Boolean,
    val amberMultiplier: Float,
    val scoreMultiplier: Float,
    val bossHpMult: Float,
    val accent: Color,
) {
    NORMAL(
        id = "normal",
        label = "NORMAL",
        subtitle = "3 vidas • ritmo equilibrado",
        baseSpeed = 430f,
        speedScale = 1.0f,
        baseHearts = 3,
        startShield = false,
        amberMultiplier = 1.0f,
        scoreMultiplier = 1.0f,
        bossHpMult = 1.0f,
        accent = Color(0xFF2CE58B),
    ),
    HARD(
        id = "hard",
        label = "DIFÍCIL",
        subtitle = "2 vidas • +50% âmbar",
        baseSpeed = 475f,
        speedScale = 1.10f,
        baseHearts = 2,
        startShield = false,
        amberMultiplier = 1.5f,
        scoreMultiplier = 1.4f,
        bossHpMult = 1.3f,
        accent = Color(0xFFFFB830),
    ),
    CHAOS(
        id = "chaos",
        label = "CAOS",
        subtitle = "1 vida + escudo • +120% âmbar",
        baseSpeed = 515f,
        speedScale = 1.20f,
        baseHearts = 1,
        startShield = true,
        amberMultiplier = 2.2f,
        scoreMultiplier = 2.0f,
        bossHpMult = 1.65f,
        accent = Color(0xFFFF4663),
    ),
}

enum class Biome(
    val label: String,
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val sunColor: Color,
    val farMountain: Color,
    val nearMountain: Color,
    val groundTop: Color,
    val groundBody: Color,
    val groundAccent: Color,
    val isDark: Boolean = true,
) {
    FOREST(
        label = "FLORESTA ANTIGA",
        skyTop = Color(0xFF10302B),
        skyMid = Color(0xFF287556),
        skyBottom = Color(0xFFA2DF8C),
        sunColor = Color(0xFFFFF4AE),
        farMountain = Color(0xFF1C5A46),
        nearMountain = Color(0xFF123D30),
        groundTop = Color(0xFF47B868),
        groundBody = Color(0xFF3E291C),
        groundAccent = Color(0xFF9BFF95),
        isDark = true,
    ),
    DESERT(
        label = "DESERTO SOLAR",
        skyTop = Color(0xFF2C1949),
        skyMid = Color(0xFFB34C3E),
        skyBottom = Color(0xFFFBB15D),
        sunColor = Color(0xFFFFE58A),
        farMountain = Color(0xFF7B3544),
        nearMountain = Color(0xFF56232F),
        groundTop = Color(0xFFE69145),
        groundBody = Color(0xFF5F2B1D),
        groundAccent = Color(0xFFFFCE73),
        isDark = true,
    ),
    QUAKE(
        label = "RUÍNAS DO TREMOR",
        skyTop = Color(0xFF2A2128),
        skyMid = Color(0xFF6B4C3B),
        skyBottom = Color(0xFFD69F63),
        sunColor = Color(0xFFFFDCA0),
        farMountain = Color(0xFF523931),
        nearMountain = Color(0xFF382722),
        groundTop = Color(0xFFA67F59),
        groundBody = Color(0xFF423125),
        groundAccent = Color(0xFFFFD18A),
        isDark = true,
    ),
    JUNGLE(
        label = "SELVA JURÁSSICA",
        skyTop = Color(0xFF0E2C36),
        skyMid = Color(0xFF1A5E58),
        skyBottom = Color(0xFF75C680),
        sunColor = Color(0xFFE6FF9C),
        farMountain = Color(0xFF124540),
        nearMountain = Color(0xFF0C2E2B),
        groundTop = Color(0xFF39A96B),
        groundBody = Color(0xFF1B3B2B),
        groundAccent = Color(0xFF8CFF9E),
        isDark = true,
    ),
    VOLCANO(
        label = "CALDERA OBSIDIANA",
        skyTop = Color(0xFF1E0B16),
        skyMid = Color(0xFF631724),
        skyBottom = Color(0xFFDC4F23),
        sunColor = Color(0xFFFFA040),
        farMountain = Color(0xFF3B111A),
        nearMountain = Color(0xFF240B12),
        groundTop = Color(0xFF4C232A),
        groundBody = Color(0xFF1B0C10),
        groundAccent = Color(0xFFFF6E30),
        isDark = true,
    ),
    GLACIER(
        label = "ERA GLACIAL",
        skyTop = Color(0xFF102042),
        skyMid = Color(0xFF1F4E7E),
        skyBottom = Color(0xFF84E0F5),
        sunColor = Color(0xFFE5FCFF),
        farMountain = Color(0xFF1D3F69),
        nearMountain = Color(0xFF142A48),
        groundTop = Color(0xFFA2ECFF),
        groundBody = Color(0xFF24476B),
        groundAccent = Color(0xFFFFFFFF),
        isDark = true,
    ),
    COSMIC(
        label = "ABISMO CÓSMICO",
        skyTop = Color(0xFF0D0820),
        skyMid = Color(0xFF2B1659),
        skyBottom = Color(0xFF6C2E94),
        sunColor = Color(0xFFFFD35C),
        farMountain = Color(0xFF1F0E40),
        nearMountain = Color(0xFF130829),
        groundTop = Color(0xFF5D3AA3),
        groundBody = Color(0xFF1A0D33),
        groundAccent = Color(0xFF2CE6FF),
        isDark = true,
    ),
}

enum class CardRarity(
    val label: String,
    val accent: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val weight: Int,
) {
    COMMON(
        label = "COMUM",
        accent = Color(0xFF5FE89D),
        bgTop = Color(0xFF1D3F35),
        bgBottom = Color(0xFF152923),
        weight = 52,
    ),
    RARE(
        label = "RARA",
        accent = Color(0xFF45D8FF),
        bgTop = Color(0xFF163A55),
        bgBottom = Color(0xFF112335),
        weight = 30,
    ),
    EPIC(
        label = "ÉPICA",
        accent = Color(0xFFC27BFF),
        bgTop = Color(0xFF39205B),
        bgBottom = Color(0xFF221338),
        weight = 13,
    ),
    LEGENDARY(
        label = "LENDÁRIA",
        accent = Color(0xFFFFC93C),
        bgTop = Color(0xFF553A0E),
        bgBottom = Color(0xFF2D1D08),
        weight = 5,
    ),
}

enum class CardId {
    DOUBLE_JUMP_PLUS,
    WIND_BOOTS,
    AMBER_MAGNET,
    GOLDEN_AMBER,
    THICK_HIDE,
    AGILE_DUCK,
    OBSIDIAN_SHIELD,
    METEOR_WAVE,
    DASH_BLADE,
    EXPLOSIVE_PARRY,
    ETERNAL_FURY,
    FIRE_TRAIL,
    ANCESTRAL_COMET,
    GHOST_BODY,
    SEISMIC_BOUNCE,
    SABER_NOVA,
    PHOENIX_REVIVE,
    REX_SOVEREIGNTY,
    LUMBERJACK_DASH,
    SHELTER_BUNKER,
    QUAKE_ABSORBER,
    BOUNCE_MASTERY,
    TURBO_SLIDE,
    DRAKO_BREATH,
    METEOR_WARD,
    BONE_TURRET,
    STORM_PARRY,
    ECHO_CLONE,
    TAR_RUNNER,
    GREED_ECLIPSE,
    IRON_SCALES,
    CATACLYSM_NOVA,
    // 4 Secret Cards unlocked via Shelly's Fossil Dig Minigame!
    SHELLY_CHRONO,
    FOSSIL_ECHO,
    FUTURE_SHIELD,
    QUANTUM_DASH,
    // 6 Expansão Jurássica Mega Cards!
    VAMPIRE_FANG,
    COMBO_FRENZY,
    DOUBLE_CRIT,
    BARREL_GOLD,
    BOSS_HUNTER,
    AIR_SURGE,
}

data class CardDef(
    val id: CardId,
    val title: String,
    val tag: String,
    val description: String,
    val statText: String,
    val rarity: CardRarity,
    val maxStacks: Int = 5,
    val secretFromDig: Boolean = false,
)

enum class DinoBodyShape {
    THEROPOD,
    DRAKOBLOXXER,
    TRICERATOPS,
    BRACHIOSAURUS,
    STEGOSAURUS,
    SPINOSAURUS,
    ANKYLOSAURUS,
    PARASAUROLOPHUS,
    CARNOTAURUS,
    THERIZINOSAURUS,
    PACHYCEPHALOSAURUS,
    ALLOSAURUS,
}

enum class DinoSkinId {
    REXI,
    DRAKOBLOXXER,
    VELOCE,
    TRICERA_STEEL,
    BRACHI,
    STEGO_SOLAR,
    SPINO_THUNDER,
    ANKYLO_IRON,
    PARA_ECHO,
    CARNO_BLAZE,
    THERI_CLAW,
    PACHY_RAM,
    ASTRO,
}

data class DinoSkin(
    val id: DinoSkinId,
    val name: String,
    val speciesLabel: String,
    val title: String,
    val perkLabel: String,
    val cost: Int,
    val primary: Color,
    val secondary: Color,
    val belly: Color,
    val accent: Color,
    val bodyShape: DinoBodyShape = DinoBodyShape.THEROPOD,
    val starterCard: CardId? = null,
    val bonusStarterCard: CardId? = null,
    val amberBonus: Float = 0f,
    val dashBonus: Float = 0f,
    val extraHeart: Int = 0,
    val isBlockyDrako: Boolean = false,
    val hasHorns: Boolean = false,
    val hasSail: Boolean = false,
    val hasPlates: Boolean = false,
)

enum class VisualSkinId {
    ORIGINAL,
    GOLDEN_AMBER,
    NEON_CYBER,
    ARCTIC_FROST,
    EMERALD_TOXIC,
    MAGMA_CORE,
    FOSSIL_BONE,
    GALAXY_FUTURE,
}

data class CharacterSkinDef(
    val id: String,
    val dinoId: DinoSkinId,
    val name: String,
    val themeTag: String,
    val subtitle: String,
    val cost: Int,
    val digOnly: Boolean,
    val primaryOverride: Color?,
    val secondaryOverride: Color?,
    val bellyOverride: Color?,
    val accentOverride: Color?,
    val outlineOverride: Color? = null,
    val previewColor: Color,
    val isMonochromeClassic: Boolean = false,
)

enum class MasteryMetric(val label: String) {
    DISTANCE("Distância total (m)"),
    BOSSES("Derrotar chefes"),
    DUCKS("Esquivas agachado"),
    PARRIES("Rebater orbes (Parry)"),
    SMASH("Quebrar árvores/pedras"),
    AMBER("Coletar Âmbar"),
}

data class MasteryMissionDef(
    val metric: MasteryMetric,
    val title: String,
    val target: Int,
)

data class MasteredPerkDef(
    val title: String,
    val description: String,
    val extraHearts: Int = 1,
    val dashBonus: Float = 0.15f,
    val amberBonus: Float = 0.25f,
    val damageBonus: Float = 0.20f,
)

data class FossilDef(
    val id: String,
    val name: String,
    val era: String,
    val description: String,
    val color: Color,
    val duplicateAmber: Int,
)

data class StorySlide(
    val speaker: String,
    val title: String,
    val text: String,
    val isFutureScene: Boolean = false,
)

sealed class DigReward {
    data class FossilFound(val fossil: FossilDef, val isDuplicate: Boolean, val bonusAmber: Int) : DigReward()
    data class SecretCardFound(val card: CardDef) : DigReward()
    data class SkinFound(val skin: CharacterSkinDef, val dinoName: String) : DigReward()
    data class AmberTreasure(val amount: Int) : DigReward()
}

enum class UpgradeId {
    VITALITY,
    DASH_ENGINE,
    MAGNET_CORE,
    AMBER_FORTUNE,
    FURY_IGNITION,
}

data class LabUpgrade(
    val id: UpgradeId,
    val title: String,
    val description: String,
    val maxLevel: Int,
    val baseCost: Int,
    val costStep: Int,
    val bonusPerLevel: String,
)

enum class MissionMetric {
    DUCK_DODGE,
    NEAR_MISS,
    PARRY_ORB,
    BOSS_KILL,
    COMBO_REACH,
    AMBER_COLLECT,
    SLAM_BREAK,
    DISTANCE_RUN,
}

data class MissionDef(
    val id: String,
    val title: String,
    val metric: MissionMetric,
    val target: Int,
    val rewardAmber: Int,
)

data class PlayerSaveData(
    val amber: Int = 0,
    val bestScore: Int = 0,
    val bestScoreNormal: Int = 0,
    val bestScoreHard: Int = 0,
    val bestScoreChaos: Int = 0,
    val classicBestScore: Int = 0,
    val classicMaxDistance: Int = 0,
    val amberRushBest: Int = 0,
    val gauntletBestBosses: Int = 0,
    val instinctBestScore: Int = 0,
    val maxDistance: Int = 0,
    val totalBossesDefeated: Int = 0,
    val totalRuns: Int = 0,
    val unlockedSkins: Set<DinoSkinId> = setOf(DinoSkinId.REXI),
    val selectedSkin: DinoSkinId = DinoSkinId.REXI,
    // Legacy shared skins kept strictly for smooth migration of older saves
    val unlockedVisualSkins: Set<VisualSkinId> = setOf(VisualSkinId.ORIGINAL),
    val selectedVisualSkin: VisualSkinId = VisualSkinId.ORIGINAL,
    // Per-character skins (each dinosaur owns its own unique skins!)
    val unlockedCharacterSkins: Map<DinoSkinId, Set<String>> = emptyMap(),
    val selectedCharacterSkin: Map<DinoSkinId, String> = emptyMap(),
    // Character Mastery (unlocked after completing Shelly's future ending!)
    val masteryProgress: Map<DinoSkinId, Map<MasteryMetric, Int>> = emptyMap(),
    val masteredDinos: Set<DinoSkinId> = emptySet(),
    val upgradeLevels: Map<UpgradeId, Int> = emptyMap(),
    val discoveredCards: Set<CardId> = setOf(CardId.DOUBLE_JUMP_PLUS, CardId.WIND_BOOTS, CardId.AMBER_MAGNET),
    val missionProgress: Map<String, Int> = emptyMap(),
    val claimedMissions: Set<String> = emptySet(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val tutorialCompleted: Boolean = false,
    // Shelly's Future Story & Fossil Dig Minigame state
    val storyEndingSeen: Boolean = false,
    val digUnlocked: Boolean = false,
    val fossilCoins: Int = 0,
    val nextDigAvailableMs: Long = 0L,
    val collectedFossils: Set<String> = emptySet(),
    val totalDigs: Int = 0,
    // Relics, Daily Streak, Boss Bestiary & Achievements
    val unlockedRelics: Set<RelicId> = setOf(RelicId.NONE),
    val equippedRelic: RelicId = RelicId.NONE,
    val lastDailyClaimDay: Int = 0,
    val dailyStreak: Int = 0,
    val bossKillsByType: Map<BossType, Int> = emptyMap(),
    val totalTreesSmashed: Int = 0,
    val totalSlams: Int = 0,
    val totalParries: Int = 0,
    val totalDucks: Int = 0,
    val claimedAchievements: Set<String> = emptySet(),
    val lastAmberRushDay: Int = 0,
) {
    fun allDinosUnlocked(): Boolean = GameCatalog.skins.all { it.id in unlockedSkins }
    fun canTriggerShellyEnding(): Boolean =
        allDinosUnlocked() && classicMaxDistance >= GameCatalog.ENDING_TARGET_METERS && maxDistance >= GameCatalog.ENDING_TARGET_METERS
    fun canPlayAmberRushToday(): Boolean = lastAmberRushDay != ProgressionCatalog.todayKey()
    fun isCharacterSkinUnlocked(dinoId: DinoSkinId, skinId: String): Boolean {
        if (skinId.endsWith("_original")) return true
        return skinId in (unlockedCharacterSkins[dinoId] ?: emptySet())
    }
    fun activeCharacterSkinId(dinoId: DinoSkinId): String =
        selectedCharacterSkin[dinoId] ?: "${dinoId.name.lowercase()}_original"
}

enum class WorldEventType(
    val title: String,
    val instruction: String,
    val durationSec: Float,
) {
    NONE("", "", 0f),
    EARTHQUAKE(
        title = "TERREMOTO!",
        instruction = "Pule rachaduras ou abaixe no ABRIGO!",
        durationSec = 10.5f,
    ),
    SANDSTORM_ROCKS(
        title = "TEMPESTADE DE PEDRAS!",
        instruction = "Entre no ABRIGO e segure ↓ para se proteger!",
        durationSec = 10.5f,
    ),
    FOSSIL_STAMPEDE(
        title = "ESTOURO DA MANADA!",
        instruction = "Pule as ondas e quebre a muralha de árvores!",
        durationSec = 10.0f,
    ),
    GALE_STORM(
        title = "VENTANIA JURÁSSICA!",
        instruction = "Agache para ganhar turbo contra o vento!",
        durationSec = 9.5f,
    ),
    INK_ECLIPSE(
        title = "ECLIPSE DE ÂMBAR!",
        instruction = "2x Âmbar • Quebre florestas e totens!",
        durationSec = 10.0f,
    ),
}

enum class TutorialStep(
    val badge: String,
    val title: String,
    val hint: String,
) {
    NONE("", "", ""),
    JUMP("PASSO 1/4", "TOQUE OU ↑", "Pule sobre o cacto!"),
    DUCK("PASSO 2/4", "↓ E SEGURE", "Fique agachado até passar o tronco!"),
    DASH("PASSO 3/4", "2x TOQUE OU →", "Quebre a muralha de árvores com DASH!"),
    SHELTER("PASSO 4/4", "ABRIGO + ↓", "Segure ↓ sob a pedra na tempestade!"),
    DONE("PRONTO!", "BOA CAÇADA!", "+25 Âmbar de bônus!"),
}

enum class BossType(
    val displayName: String,
    val subtitle: String,
    val primaryColor: Color,
    val accentColor: Color,
    val baseHp: Float,
    val tier: Int,
) {
    REXO(
        displayName = "REXO MECÂNICO",
        subtitle = "Tirano de Magma • Nv.1",
        primaryColor = Color(0xFF4B3749),
        accentColor = Color(0xFFFF6D2B),
        baseHp = 135f,
        tier = 1,
    ),
    VELOCI_NINJA(
        displayName = "VELOCI-NINJA",
        subtitle = "Lâmina Esmeralda • Nv.1",
        primaryColor = Color(0xFF1A473B),
        accentColor = Color(0xFF2CE58B),
        baseHp = 165f,
        tier = 1,
    ),
    TRICERA_BLITZ(
        displayName = "TRICERA-BLITZ",
        subtitle = "Colosso de Obsidiana • Nv.2",
        primaryColor = Color(0xFF3B223B),
        accentColor = Color(0xFFFF4663),
        baseHp = 210f,
        tier = 2,
    ),
    PTERO_STORM(
        displayName = "PTERO-TORMENTA",
        subtitle = "Rei dos Relâmpagos • Nv.2",
        primaryColor = Color(0xFF1E5D6D),
        accentColor = Color(0xFF39F0FF),
        baseHp = 185f,
        tier = 2,
    ),
    DRAKOBLOXXER(
        displayName = "DRAKOBLOXXER",
        subtitle = "Dragão Clássico de Blocos • Nv.3",
        primaryColor = Color(0xFFE02B2B),
        accentColor = Color(0xFFFFBE2E),
        baseHp = 235f,
        tier = 3,
    ),
    MAMMOTH_COLOSSUS(
        displayName = "MAMUTE-COLOSSO",
        subtitle = "Titã da Nevasca • Nv.3",
        primaryColor = Color(0xFF334A6B),
        accentColor = Color(0xFFA2ECFF),
        baseHp = 265f,
        tier = 3,
    ),
    MECHA_ASTEROID(
        displayName = "MECHA-ASTEROIDE",
        subtitle = "Núcleo Solar • Nv.4",
        primaryColor = Color(0xFF291A52),
        accentColor = Color(0xFFFFC93C),
        baseHp = 320f,
        tier = 4,
    ),
}

enum class ObstacleKind {
    CACTUS_SMALL,
    CACTUS_TALL,
    CRACKED_ROCK,
    TREE_TRUNK,
    BARREL_STACK,
    FALLING_LOG,
    SPIKE_ARCH,
    SHELTER_ARCH,
    TAR_PIT,
    BOUNCY_MUSHROOM,
    LOW_PTERO,
    HIGH_PTERO,
    LASER_GATE,
    SHOCK_WAVE,
    STORM_ROCK,
    GROUND_CRACK,
}

data class Obstacle(
    val id: Long,
    val kind: ObstacleKind,
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float,
    val destructible: Boolean = false,
    var passed: Boolean = false,
    var nearMissed: Boolean = false,
    var telegraphTimer: Float = 0f,
    var animOffset: Float = 0f,
    var dead: Boolean = false,
)

enum class ProjectileKind {
    BOSS_ORB_PARRY,
    BOSS_FIREBALL,
    PLAYER_BOLT,
    PLAYER_COMET,
    FIRE_EMBER,
}

data class Projectile(
    val id: Long,
    val kind: ProjectileKind,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    val damage: Float = 0f,
    var dead: Boolean = false,
    var life: Float = 5f,
    val tint: Color? = null,
)

enum class PickupKind {
    AMBER,
    BIG_AMBER,
    HEART,
}

data class Pickup(
    val id: Long,
    val kind: PickupKind,
    var x: Float,
    var y: Float,
    val value: Int,
    var collected: Boolean = false,
    var bobPhase: Float = 0f,
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var color: Color,
    var life: Float,
    var maxLife: Float,
    var gravity: Float = 900f,
)

data class FloatingText(
    var x: Float,
    var y: Float,
    var vy: Float,
    val text: String,
    val color: Color,
    var life: Float,
    var maxLife: Float,
    val scale: Float = 1f,
)

data class Afterimage(
    val x: Float,
    val y: Float,
    val ducking: Boolean,
    val alpha: Float,
    val color: Color,
)

data class Shockwave(
    var x: Float,
    var y: Float,
    var radius: Float,
    var maxRadius: Float,
    val color: Color,
    var life: Float,
    var maxLife: Float,
)

data class BossState(
    val type: BossType,
    val level: Int,
    var hp: Float,
    val maxHp: Float,
    var x: Float,
    var y: Float,
    var attackCooldown: Float = 1.6f,
    var telegraphTimer: Float = 0f,
    var pendingAttack: BossAttack = BossAttack.NONE,
    var phaseTwo: Boolean = false,
    var hitFlash: Float = 0f,
    var staggerTimer: Float = 0f,
    var entryProgress: Float = 0f,
    var animTime: Float = 0f,
    var attackIndex: Int = 0,
    var isDying: Boolean = false,
    var deathProgress: Float = 0f,
)

enum class BossAttack {
    NONE,
    FIREBALL_LOW,
    BEAM_HIGH,
    PARRY_ORB,
    SHOCKWAVE_SLAM,
    STAMPEDE_CHARGE,
    DOUBLE_BARRAGE,
    SHURIKEN_FAN,
    DASH_SLASH,
    BARREL_TOSS,
    LIGHTNING_RAIN,
    FIRE_VOLLEY,
    ORBIT_BARRAGE,
    METEOR_BARRAGE,
}

data class GameHudState(
    val phase: GamePhase = GamePhase.IDLE,
    val mode: GameMode = GameMode.CHAOS,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val biome: Biome = Biome.DESERT,
    val score: Int = 0,
    val distanceMeters: Int = 0,
    val amberEarned: Int = 0,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val hearts: Int = 3,
    val maxHearts: Int = 3,
    val shieldReady: Boolean = false,
    val shieldRechargeProgress: Float = 0f,
    val furyProgress: Float = 0f,
    val isOverdrive: Boolean = false,
    val dashCooldownProgress: Float = 1f,
    val dashCooldownSeconds: Float = 0f,
    val dashCharges: Int = 0,
    val superNovaReady: Boolean = false,
    val phoenixAvailable: Boolean = false,
    val ghostReady: Boolean = false,
    val bossesDefeated: Int = 0,
    val bossProgress: Float = 0f,
    val bossActive: Boolean = false,
    val bossName: String = "",
    val bossSubtitle: String = "",
    val bossHpFraction: Float = 0f,
    val bossPhaseTwo: Boolean = false,
    val bossStaggered: Boolean = false,
    val bossWarningBanner: Boolean = false,
    val bossDefeatedBanner: Boolean = false,
    val speedKmh: Int = 30,
    val dangerLevel: Int = 1,
    val activeCards: Map<CardId, Int> = emptyMap(),
    val draftOptions: List<CardDef> = emptyList(),
    val isNewRecord: Boolean = false,
    val runDucks: Int = 0,
    val runNearMisses: Int = 0,
    val runParries: Int = 0,
    val runSlamBreaks: Int = 0,
    val completedMissionsThisRun: List<MissionDef> = emptyList(),
    val activeEvent: WorldEventType = WorldEventType.NONE,
    val eventTimeRemaining: Float = 0f,
    val eventDuration: Float = 1f,
    val isSheltered: Boolean = false,
    val tutorialStep: TutorialStep = TutorialStep.NONE,
    val activeCardsCount: Int = 0,
    val modeTimeRemainingSec: Float = 0f,
    val isMasteredRun: Boolean = false,
    val newlyMasteredDinoName: String? = null,
    val bossKillsThisRun: Map<BossType, Int> = emptyMap(),
    val runSlams: Int = 0,
    val equippedRelic: RelicId = RelicId.NONE,
    val frameTick: Long = 0L,
)
