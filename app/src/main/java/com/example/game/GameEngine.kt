package com.example.game

import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class GameEngine(
    private val sound: SoundEngine,
    private val onRunFinished: (GameHudState, Set<CardId>) -> Unit,
    private val onCardDiscovered: (CardId) -> Unit,
    private val onTutorialCompleted: () -> Unit = {},
    private val onSecretMillionMeters: () -> Unit = {},
) {
    companion object {
        const val WORLD_WIDTH = 1000f
        const val DINO_BASE_X = 185f
        const val DINO_STAND_W = 54f
        const val DINO_STAND_H = 74f
        const val DINO_DUCK_W = 74f
        const val DINO_DUCK_H = 38f
        private const val GRAVITY = 2650f
        private const val JUMP_VEL = 960f
        private const val DOUBLE_JUMP_VEL = 880f
        private const val SLAM_VEL = -1680f
        private const val SLAM_SHOT_COOLDOWN_SEC = 2.0f
        private const val FIRE_TRAIL_COOLDOWN_SEC = 2.0f
        private const val SHELTER_WAIT_DURATION = 2.2f
        private const val MAX_PARTICLES = 72
        private const val MAX_FLOATING_TEXTS = 14
        private const val MAX_PROJECTILES = 28
        private const val MAX_AFTERIMAGES = 12
        private const val MAX_SHOCKWAVES = 8
        private const val MAX_PICKUPS = 40
    }

    private val _hud = MutableStateFlow(GameHudState())
    val hud: StateFlow<GameHudState> = _hud.asStateFlow()

    var phase: GamePhase = GamePhase.IDLE
        private set
    var mode: GameMode = GameMode.CHAOS
        private set
    var difficulty: Difficulty = Difficulty.NORMAL
        private set
    var skin: DinoSkin = GameCatalog.skins.first()
        private set
    var characterSkin: CharacterSkinDef? = null
        private set
    var isMasteredRun: Boolean = false
        private set
    var masteredPerk: MasteredPerkDef? = null
        private set
    var modeTimeRemainingSec: Float = 0f
        private set
    var newlyMasteredDinoName: String? = null
        private set
    var activeRelic: RelicId = RelicId.NONE
        private set
    var biome: Biome = Biome.DESERT
        private set

    // Dino physical state
    var dinoX: Float = DINO_BASE_X
    var dinoY: Float = 0f
    var dinoVy: Float = 0f
    var isDucking: Boolean = false
    var isSlamming: Boolean = false
    var isSheltered: Boolean = false
    var duckHoldDuration: Float = 0f
    var dashTimer: Float = 0f
    var dashCooldownTimer: Float = 0f
    var dashCount: Int = 0
    var invulnTimer: Float = 0f
    var ghostTimer: Float = 0f
    var ghostCooldown: Float = 0f
    var tarSlowTimer: Float = 0f
    var runAnimTime: Float = 0f
    var squashX: Float = 1f
    var squashY: Float = 1f
    var hitstopTimer: Float = 0f
    var shakeIntensity: Float = 0f
    var screenFlashAlpha: Float = 0f
    var screenFlashColor: Color = Color.White

    // Jump ergonomics
    private var jumpsUsed: Int = 0
    private var coyoteTimer: Float = 0f
    private var jumpBufferTimer: Float = 0f
    private var duckHeld: Boolean = false

    // World & progression
    var worldScroll: Float = 0f
    var currentSpeed: Float = 430f
    var distanceFloat: Float = 0f
    var scoreFloat: Float = 0f
    var amberEarned: Int = 0
    var christmasStarsEarned: Int = 0
    var combo: Int = 0
    var maxCombo: Int = 0
    var comboDecayTimer: Float = 0f

    // Health, Shield, Overdrive
    var hearts: Int = 3
    var maxHearts: Int = 3
    var shieldReady: Boolean = false
    var shieldRechargeTimer: Float = 0f
    var fury: Float = 0f
    var isOverdrive: Boolean = false
    var overdriveTimer: Float = 0f
    var activeFuryTitle: String = ""
    var spinoAutoParryTimer: Float = 0f
    var phoenixUsed: Boolean = false

    // World Events
    var activeEvent: WorldEventType = WorldEventType.NONE
        private set
    private var eventTimeRemaining: Float = 0f
    private var eventHazardTimer: Float = 0f
    private var eventShelterTimer: Float = 0f
    private var shelterWaitRemaining: Float = 0f
    var eventsSurvived: Int = 0
    private var nextEventDistance: Float = 135f
    private var preEclipseBiome: Biome? = null
    private var lastEventIndex: Int = -1

    // Tutorial State
    var tutorialStep: TutorialStep = TutorialStep.NONE
        private set
    private var tutorialTimer: Float = 0f
    private var tutorialDoneTimer: Float = 0f

    // Run metrics
    var runDucks: Int = 0
    var runNearMisses: Int = 0
    var runParries: Int = 0
    var runSlamBreaks: Int = 0
    var runSlams: Int = 0
    var bossesDefeated: Int = 0
    private val bossKillsThisRun = mutableMapOf<BossType, Int>()
    private var nextMilestoneMeters: Int = 500
    var dangerLevel: Int = 1
    var isNewRecord: Boolean = false
    private var prevBestForDiff: Int = 0
    private var nextDraftDistance: Float = 95f
    private var nextBossDistance: Float = 245f
    private var lastBossEndDistance: Float = 0f
    private var bossWarningTimer: Float = 0f
    private var bossDefeatedBannerTimer: Float = 0f
    private var bossDeathTimer: Float = 0f
    private var bossDeathBurstAccum: Float = 0f
    private var bossRotation: List<BossType> = BossType.entries
    private val recentPatterns = ArrayDeque<Int>(3)

    // Auto card & passive timers
    private var cometTimer: Float = 4.2f
    private var drakoBreathTimer: Float = 3.0f
    private var boneTurretTimer: Float = 2.2f
    private var autoBoltTimer: Float = 2.0f
    private var passiveAcidTimer: Float = 3.2f
    private var christmasStarTimer: Float = 2.6f
    private var slamShotCooldownTimer: Float = 0f
    private var fireTrailCooldown: Float = 0f
    private var echoTimer: Float = 0f
    private var spawnTimer: Float = 1.2f
    private var amberSpawnTimer: Float = 1.8f
    private var idSeq: Long = 1L

    // Cards & upgrades
    private val activeCards = mutableMapOf<CardId, Int>()
    private val discoveredThisRun = mutableSetOf<CardId>()
    private var draftOptions: List<CardDef> = emptyList()
    private var saveSnapshot: PlayerSaveData = PlayerSaveData()
    private var runFinalized: Boolean = false
    private var secretEndingTriggered: Boolean = false
    private var completedMissionsThisRun: List<MissionDef> = emptyList()

    // Active entities
    val obstacles = mutableListOf<Obstacle>()
    val projectiles = mutableListOf<Projectile>()
    val pickups = mutableListOf<Pickup>()
    val particles = mutableListOf<Particle>()
    val floatingTexts = mutableListOf<FloatingText>()
    val afterimages = mutableListOf<Afterimage>()
    val shockwaves = mutableListOf<Shockwave>()
    var boss: BossState? = null
        private set

    // Reusable scratch lists to avoid per-frame allocations & ConcurrentModificationException
    private val obsScratch = mutableListOf<Obstacle>()
    private val projScratch = mutableListOf<Projectile>()
    private val pickupScratch = mutableListOf<Pickup>()

    private var frameTick: Long = 0L
    private var hudEmitAccum: Float = 0f

    fun startRun(
        selectedDifficulty: Difficulty,
        save: PlayerSaveData,
        playTutorial: Boolean = false,
        selectedMode: GameMode = GameMode.CHAOS,
    ) {
        saveSnapshot = save
        mode = selectedMode
        difficulty = selectedDifficulty
        skin = GameCatalog.skinMap[save.selectedSkin] ?: GameCatalog.skins.first()
        characterSkin = CharacterCatalog.resolveSkin(save, skin.id)
        isMasteredRun = skin.id in save.masteredDinos
        masteredPerk = if (isMasteredRun) CharacterCatalog.masteredPerkFor(skin.id) else null
        newlyMasteredDinoName = null
        activeRelic = if (mode == GameMode.CLASSIC) RelicId.NONE else save.equippedRelic
        biome = when (selectedMode) {
            GameMode.CHRISTMAS_BLITZ -> Biome.CHRISTMAS_SNOW
            GameMode.FUTURE_3042 -> Biome.FUTURE_NEON
            else -> Biome.FOREST
        }
        preEclipseBiome = null
        prevBestForDiff = when (mode) {
            GameMode.CLASSIC -> save.classicBestScore
            GameMode.AMBER_RUSH -> save.amberRushBest
            GameMode.BOSS_GAUNTLET -> save.gauntletBestBosses
            GameMode.ONE_HIT_DASH -> save.instinctBestScore
            GameMode.DASH_SURGE -> save.turboBestScore
            GameMode.STORM_SURVIVAL -> save.stormBestEvents
            GameMode.HIGH_JUMP -> save.skyBestScore
            GameMode.CHRISTMAS_BLITZ -> save.christmasBestScore
            GameMode.FUTURE_3042 -> save.futureBestScore
            GameMode.CHAOS -> when (difficulty) {
                Difficulty.NORMAL -> save.bestScoreNormal
                Difficulty.HARD -> save.bestScoreHard
                Difficulty.CHAOS -> save.bestScoreChaos
            }
        }

        // Boss progression by difficulty tier: easier bosses early, harder legends the farther you go!
        val tier1 = BossType.entries.filter { it.tier == 1 }.shuffled()
        val tier2 = BossType.entries.filter { it.tier == 2 }.shuffled()
        val tier3 = BossType.entries.filter { it.tier == 3 }.shuffled()
        val tier4 = BossType.entries.filter { it.tier == 4 }
        bossRotation = tier1 + tier2 + tier3 + tier4
        recentPatterns.clear()

        activeCards.clear()
        discoveredThisRun.clear()
        if (mode != GameMode.CLASSIC) {
            skin.starterCard?.let {
                activeCards[it] = 1
                discoveredThisRun.add(it)
                onCardDiscovered(it)
            }
            skin.bonusStarterCard?.let {
                activeCards[it] = (activeCards[it] ?: 0) + 1
                discoveredThisRun.add(it)
                onCardDiscovered(it)
            }
        }

        if (mode == GameMode.BOSS_GAUNTLET) {
            // Grant 2 free starter bonus cards immediately for the boss arena!
            val pool = GameCatalog.cards.filter { !it.secretFromDig || it.id in save.discoveredCards }.shuffled()
            pool.take(2).forEach { def ->
                activeCards[def.id] = (activeCards[def.id] ?: 0) + 1
                discoveredThisRun.add(def.id)
                onCardDiscovered(def.id)
            }
        }

        val vitalityBonus = if (mode == GameMode.CLASSIC || mode == GameMode.ONE_HIT_DASH) 0 else (save.upgradeLevels[UpgradeId.VITALITY] ?: 0)
        val masteryHearts = if (mode == GameMode.CLASSIC || mode == GameMode.ONE_HIT_DASH) 0 else (masteredPerk?.extraHearts ?: 0)
        val relicHearts = if (mode == GameMode.CLASSIC || mode == GameMode.ONE_HIT_DASH || (activeRelic != RelicId.AMBER_HEART && activeRelic != RelicId.FROST_STAR)) 0 else 1
        maxHearts = when (mode) {
            GameMode.CLASSIC, GameMode.ONE_HIT_DASH -> 1
            else -> difficulty.baseHearts + skin.extraHeart + vitalityBonus + masteryHearts + relicHearts
        }
        hearts = maxHearts
        shieldReady = mode != GameMode.CLASSIC && mode != GameMode.ONE_HIT_DASH &&
            (difficulty.startShield || cardCount(CardId.OBSIDIAN_SHIELD) > 0 || cardCount(CardId.FUTURE_SHIELD) > 0 ||
                activeRelic == RelicId.GUARDIAN_SHELL || activeRelic == RelicId.FROST_STAR || skin.id == DinoSkinId.FROST_REX)
        shieldRechargeTimer = 0f
        phoenixUsed = false

        dinoX = DINO_BASE_X
        dinoY = 0f
        dinoVy = 0f
        isDucking = false
        duckHeld = false
        duckHoldDuration = 0f
        isSlamming = false
        isSheltered = false
        dashTimer = 0f
        dashCooldownTimer = 0f
        dashCount = 0
        invulnTimer = 0.6f
        ghostTimer = 0f
        ghostCooldown = 0f
        tarSlowTimer = 0f
        echoTimer = 0f
        slamShotCooldownTimer = 0f
        fireTrailCooldown = 0f
        jumpsUsed = 0
        coyoteTimer = 0f
        jumpBufferTimer = 0f
        squashX = 1f
        squashY = 1f
        hitstopTimer = 0f
        shakeIntensity = 0f
        screenFlashAlpha = 0f

        worldScroll = 0f
        currentSpeed = when {
            mode == GameMode.CLASSIC -> 340f
            mode == GameMode.ONE_HIT_DASH -> 530f
            mode == GameMode.AMBER_RUSH -> 480f
            mode == GameMode.DASH_SURGE -> 490f
            mode == GameMode.STORM_SURVIVAL -> 425f
            mode == GameMode.HIGH_JUMP -> 435f
            mode == GameMode.CHRISTMAS_BLITZ -> 445f
            mode == GameMode.FUTURE_3042 -> 525f
            playTutorial && mode == GameMode.CHAOS -> 335f
            else -> difficulty.baseSpeed
        }
        distanceFloat = 0f
        scoreFloat = 0f
        amberEarned = 0
        christmasStarsEarned = 0
        combo = 0
        maxCombo = 0
        comboDecayTimer = 0f
        fury = 0f
        isOverdrive = false
        overdriveTimer = 0f
        activeFuryTitle = ""
        spinoAutoParryTimer = 0f
        modeTimeRemainingSec = if (mode == GameMode.AMBER_RUSH) 45f else 0f

        activeEvent = WorldEventType.NONE
        eventTimeRemaining = 0f
        eventHazardTimer = 0f
        eventShelterTimer = 0f
        shelterWaitRemaining = 0f
        eventsSurvived = 0
        nextEventDistance = when (mode) {
            GameMode.CLASSIC, GameMode.AMBER_RUSH, GameMode.BOSS_GAUNTLET -> Float.MAX_VALUE
            GameMode.STORM_SURVIVAL -> 48f
            else -> 128f
        }

        tutorialStep = if (playTutorial && mode == GameMode.CHAOS) TutorialStep.JUMP else TutorialStep.NONE
        tutorialTimer = 0.5f
        tutorialDoneTimer = 0f

        runDucks = 0
        runNearMisses = 0
        runParries = 0
        runSlamBreaks = 0
        runSlams = 0
        bossesDefeated = 0
        bossKillsThisRun.clear()
        nextMilestoneMeters = 500
        dangerLevel = 1
        isNewRecord = false
        nextDraftDistance = when (mode) {
            GameMode.CLASSIC, GameMode.AMBER_RUSH, GameMode.BOSS_GAUNTLET -> Float.MAX_VALUE
            else -> 90f
        }
        nextBossDistance = when (mode) {
            GameMode.CLASSIC, GameMode.AMBER_RUSH -> Float.MAX_VALUE
            GameMode.BOSS_GAUNTLET -> 12f
            GameMode.STORM_SURVIVAL -> 360f
            else -> 245f
        }
        lastBossEndDistance = 0f
        bossWarningTimer = 0f
        bossDefeatedBannerTimer = 0f
        bossDeathTimer = 0f
        bossDeathBurstAccum = 0f
        cometTimer = 4.2f
        drakoBreathTimer = 3.0f
        boneTurretTimer = 2.2f
        autoBoltTimer = 2.0f
        passiveAcidTimer = 3.2f
        christmasStarTimer = if (mode == GameMode.CHRISTMAS_BLITZ) 2.2f else 4.2f
        spawnTimer = 1.1f
        amberSpawnTimer = if (mode == GameMode.AMBER_RUSH) 1.05f else 1.4f
        runFinalized = false
        secretEndingTriggered = false
        completedMissionsThisRun = emptyList()

        obstacles.clear()
        projectiles.clear()
        pickups.clear()
        particles.clear()
        floatingTexts.clear()
        afterimages.clear()
        shockwaves.clear()
        boss = null
        draftOptions = emptyList()

        phase = GamePhase.PLAYING
        emitHud(force = true)
    }

    fun skipTutorial() {
        if (tutorialStep != TutorialStep.NONE) {
            completeTutorial()
        }
    }

    private fun completeTutorial() {
        tutorialStep = TutorialStep.NONE
        obstacles.clear()
        projectiles.clear()
        activeEvent = WorldEventType.NONE
        eventTimeRemaining = 0f
        addAmberValue(25)
        distanceFloat = 0f
        scoreFloat = 0f
        nextDraftDistance = 95f
        nextEventDistance = 132f
        nextBossDistance = 245f
        spawnTimer = 1.0f
        onTutorialCompleted()
        spawnFloatingText(dinoX + 60f, 120f, "+25 ÂMBAR!", Color(0xFFFFC93C), 1.3f)
        emitHud(force = true)
    }

    fun setCompletedMissions(list: List<MissionDef>) {
        completedMissionsThisRun = list
        emitHud(force = true)
    }

    fun setNewlyMasteredDino(name: String) {
        newlyMasteredDinoName = name
        emitHud(force = true)
    }

    fun pause() {
        if (phase == GamePhase.PLAYING) {
            phase = GamePhase.PAUSED
            duckHeld = false
            emitHud(force = true)
        }
    }

    fun resume() {
        if (phase == GamePhase.PAUSED) {
            phase = GamePhase.PLAYING
            emitHud(force = true)
        }
    }

    fun returnToIdle() {
        phase = GamePhase.IDLE
        duckHeld = false
        boss = null
        tutorialStep = TutorialStep.NONE
        activeEvent = WorldEventType.NONE
        emitHud(force = true)
    }

    fun pickCard(card: CardDef) {
        if (phase != GamePhase.DRAFT) return
        activeCards[card.id] = (activeCards[card.id] ?: 0) + 1
        discoveredThisRun.add(card.id)
        onCardDiscovered(card.id)
        sound.playCardPick()

        when (card.id) {
            CardId.THICK_HIDE -> {
                maxHearts += 1
                hearts = (hearts + 1).coerceAtMost(maxHearts)
            }
            CardId.OBSIDIAN_SHIELD -> {
                shieldReady = true
                shieldRechargeTimer = 0f
            }
            CardId.PHOENIX_REVIVE -> phoenixUsed = false
            CardId.GREED_ECLIPSE -> triggerEvent(WorldEventType.INK_ECLIPSE)
            else -> Unit
        }

        spawnFloatingText(dinoX + 20f, dinoY + 95f, "+ ${card.title.uppercase()}!", card.rarity.accent, 1.2f)
        burstParticles(dinoX + 25f, dinoY + 45f, 18, card.rarity.accent, 340f)
        draftOptions = emptyList()
        invulnTimer = max(invulnTimer, 0.9f)
        phase = GamePhase.PLAYING
        emitHud(force = true)
    }

    fun onJumpPressed() {
        if (phase != GamePhase.PLAYING) return
        jumpBufferTimer = 0.13f
    }

    fun onDuckChanged(pressed: Boolean) {
        if (phase != GamePhase.PLAYING || mode == GameMode.CLASSIC) {
            duckHeld = false
            isSlamming = false
            return
        }
        val wasHeld = duckHeld
        duckHeld = pressed
        if (pressed && !wasHeld) {
            // Classic instant Meteorada with NO cooldown on the dive itself!
            if (dinoY > 20f && !isSlamming) {
                isSlamming = true
                dinoVy = SLAM_VEL
                squashX = 0.68f
                squashY = 1.42f
                sound.playDuck()
                spawnFloatingText(dinoX, dinoY + 60f, "MERGULHO!", Color(0xFFFFB830), 1.05f)
            } else if (dinoY <= 5f) {
                sound.playDuck()
                squashX = 1.32f
                squashY = 0.64f
                val ghostLevel = cardCount(CardId.GHOST_BODY)
                if (ghostLevel > 0 && ghostCooldown <= 0f) {
                    ghostTimer = 0.55f + 0.15f * (ghostLevel - 1)
                    ghostCooldown = max(3.2f, 6.5f - ghostLevel * 0.9f)
                    spawnFloatingText(dinoX, dinoY + 75f, "FANTASMA!", Color(0xFFB56BFF), 1.05f)
                    burstParticles(dinoX + 20f, 25f, 12, Color(0xFFB56BFF), 220f)
                }
            }
        }
    }

    fun onDashPressed() {
        if (phase != GamePhase.PLAYING || mode == GameMode.CLASSIC) return
        if (dashCooldownTimer > 0f || dashTimer > 0f) return

        dashCount += 1
        val saberLevel = cardCount(CardId.SABER_NOVA)
        val isSuperNova = saberLevel > 0 && dashCount % (if (saberLevel >= 2) 2 else 3) == 0

        val quantumBonus = cardCount(CardId.QUANTUM_DASH) * 0.35f
        dashTimer = if (isSuperNova) 0.34f else 0.25f
        dashCooldownTimer = computeDashCooldown()
        invulnTimer = max(invulnTimer, dashTimer + 0.08f + quantumBonus)
        if (isSlamming) isSlamming = false
        dinoVy = max(dinoVy, 0f)
        squashX = 1.38f
        squashY = 0.72f
        sound.playDash(isSuperNova)

        if (cardCount(CardId.ECHO_CLONE) > 0) {
            echoTimer = 0.65f + cardCount(CardId.ECHO_CLONE) * 0.18f
        }

        if (isSuperNova) {
            shakeIntensity = 18f
            screenFlashAlpha = 0.45f
            screenFlashColor = Color(0xFFFFD84D)
            addShockwaveSafe(Shockwave(dinoX + 30f, dinoY + 35f, 15f, 520f, Color(0xFFFFD84D), 0.45f, 0.45f))
            spawnFloatingText(dinoX + 40f, dinoY + 100f, "SUPER NOVA!", Color(0xFFFFD84D), 1.4f)
            obstacles.forEach { obs ->
                if (!obs.dead && obs.x > dinoX - 60f && obs.kind != ObstacleKind.SHELTER_ARCH) {
                    obs.dead = true
                    runSlamBreaks++
                    addAmberValue(2)
                    burstParticles(obs.x + obs.width / 2f, obs.y + obs.height / 2f, 8, Color(0xFFFFB830), 360f)
                }
            }
            boss?.let { damageBoss(36f * damageMultiplier(), "NOVA!") }
        }

        val bladeLevel = cardCount(CardId.DASH_BLADE)
        if (bladeLevel > 0 || isSuperNova) {
            addProjectileSafe(
                Projectile(
                    id = idSeq++,
                    kind = ProjectileKind.PLAYER_BOLT,
                    x = dinoX + 60f,
                    y = dinoY + 34f,
                    vx = 980f,
                    vy = 0f,
                    radius = if (isSuperNova) 24f else 17f,
                    damage = (9f + bladeLevel * 5f) * damageMultiplier(),
                    life = 1.6f,
                ),
            )
        }

        burstParticles(dinoX, dinoY + 30f, 12, Color(0xFF2CE6FF), 280f)
    }

    fun update(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.045f)
        if (phase != GamePhase.PLAYING) {
            if (phase == GamePhase.IDLE) {
                runAnimTime += dt
                worldScroll += 150f * dt
                frameTick++
                hudEmitAccum += dt
                if (hudEmitAccum > 0.05f) {
                    hudEmitAccum = 0f
                    emitHud(force = false)
                }
            }
            return
        }

        screenFlashAlpha = max(0f, screenFlashAlpha - dt * 2.4f)
        shakeIntensity = max(0f, shakeIntensity - dt * 42f)

        if (hitstopTimer > 0f) {
            hitstopTimer = max(0f, hitstopTimer - dt)
            frameTick++
            emitHud(force = false)
            return
        }

        runAnimTime += dt

        // Timers
        invulnTimer = max(0f, invulnTimer - dt)
        ghostTimer = max(0f, ghostTimer - dt)
        ghostCooldown = max(0f, ghostCooldown - dt)
        dashCooldownTimer = max(0f, dashCooldownTimer - dt)
        jumpBufferTimer = max(0f, jumpBufferTimer - dt)
        tarSlowTimer = max(0f, tarSlowTimer - dt)
        echoTimer = max(0f, echoTimer - dt)
        slamShotCooldownTimer = max(0f, slamShotCooldownTimer - dt)
        fireTrailCooldown = max(0f, fireTrailCooldown - dt)
        bossWarningTimer = max(0f, bossWarningTimer - dt)
        bossDefeatedBannerTimer = max(0f, bossDefeatedBannerTimer - dt)

        // Shield recharge (accelerated by Guardião de Eventos, Cúpula do Futuro, or Casco da Shelly!)
        val shieldCards = cardCount(CardId.OBSIDIAN_SHIELD) + cardCount(CardId.FUTURE_SHIELD) +
            if (activeRelic == RelicId.GUARDIAN_SHELL) 1 else 0
        if (mode != GameMode.CLASSIC && mode != GameMode.ONE_HIT_DASH && shieldCards > 0 && !shieldReady) {
            val rechargeMax = max(6f, 16f - (shieldCards - 1) * 3f)
            val eventWardMult = if (activeEvent != WorldEventType.NONE && cardCount(CardId.METEOR_WARD) > 0) {
                1f + 0.65f * cardCount(CardId.METEOR_WARD)
            } else 1f
            val futureMult = if (cardCount(CardId.FUTURE_SHIELD) > 0) 1.8f else 1f
            val relicShellMult = if (activeRelic == RelicId.GUARDIAN_SHELL) 1.40f else 1f
            shieldRechargeTimer += dt * eventWardMult * futureMult * relicShellMult
            if (shieldRechargeTimer >= rechargeMax) {
                shieldRechargeTimer = 0f
                shieldReady = true
                spawnFloatingText(dinoX, dinoY + 86f, "ESCUDO!", Color(0xFF2CE6FF), 1.05f)
            }
        }

        // Overdrive & passive aura timers
        spinoAutoParryTimer = max(0f, spinoAutoParryTimer - dt)
        if (isOverdrive) {
            overdriveTimer -= dt
            fury = max(0f, (overdriveTimer / overdriveDuration()) * 100f)
            if (spinoAutoParryTimer > 0f) {
                projScratch.clear()
                projScratch.addAll(projectiles)
                for (i in projScratch.indices) {
                    val p = projScratch[i]
                    if (!p.dead && p.kind == ProjectileKind.BOSS_ORB_PARRY && abs(p.x - dinoX) < 130f) {
                        reflectOrb(p)
                    }
                }
            }
            if (overdriveTimer <= 0f) {
                isOverdrive = false
                activeFuryTitle = ""
                fury = 0f
            }
        }

        if (combo > 0) {
            comboDecayTimer -= dt
            if (comboDecayTimer <= 0f) combo = 0
        }

        // Speed calculation: Classic increases VERY gently and caps at a fair 580f!
        dangerLevel = 1 + (distanceFloat / 190f).toInt()
        val chronoCardScale = 1f - (cardCount(CardId.SHELLY_CHRONO) * 0.10f).coerceAtMost(0.25f)
        val relicSpeedScale = if (activeRelic == RelicId.CHRONO_COMPASS) 0.90f else 1f
        val chronoScale = chronoCardScale * relicSpeedScale
        val chaosCap = when (difficulty) {
            Difficulty.NORMAL -> 740f
            Difficulty.HARD -> 820f
            Difficulty.CHAOS -> 910f
        }
        val baseTarget = when {
            mode == GameMode.CLASSIC -> (340f + distanceFloat * 0.22f).coerceAtMost(580f)
            mode == GameMode.AMBER_RUSH -> (440f + distanceFloat * 0.14f).coerceAtMost(600f)
            mode == GameMode.ONE_HIT_DASH -> ((510f + distanceFloat * 0.36f).coerceAtMost(880f)) * chronoScale
            mode == GameMode.DASH_SURGE -> ((490f + distanceFloat * 0.36f).coerceAtMost(840f)) * chronoScale
            mode == GameMode.STORM_SURVIVAL -> ((425f + distanceFloat * 0.28f).coerceAtMost(690f)) * chronoScale
            mode == GameMode.HIGH_JUMP -> ((435f + distanceFloat * 0.30f).coerceAtMost(730f)) * chronoScale
            mode == GameMode.CHRISTMAS_BLITZ -> ((445f + distanceFloat * 0.32f).coerceAtMost(760f)) * chronoScale
            mode == GameMode.FUTURE_3042 -> ((525f + distanceFloat * 0.38f).coerceAtMost(900f)) * chronoScale
            tutorialStep != TutorialStep.NONE -> 335f
            else -> ((difficulty.baseSpeed + distanceFloat * 0.34f * difficulty.speedScale).coerceAtMost(chaosCap)) * chronoScale
        }
        val overdriveBoost = if (isOverdrive) 1.15f else 1.0f
        val duckBoost = if (isDucking && dinoY <= 2f) {
            duckHoldDuration += dt
            var b = 1.06f
            if (duckHoldDuration > 0.45f && cardCount(CardId.TURBO_SLIDE) > 0) b += 0.16f
            if (activeEvent == WorldEventType.GALE_STORM) b += 0.14f
            b
        } else {
            duckHoldDuration = 0f
            1.0f
        }
        val dashBoost = if (dashTimer > 0f) 1.65f else 1.0f
        val galePenalty = if (activeEvent == WorldEventType.GALE_STORM && !isDucking) 0.88f else 1.0f
        val tarPenalty = if (tarSlowTimer > 0f && cardCount(CardId.TAR_RUNNER) == 0) {
            if (skin.id == DinoSkinId.SPINO_THUNDER) 1.12f else 0.72f
        } else 1.0f

        currentSpeed += (baseTarget - currentSpeed) * (dt * (if (mode == GameMode.CLASSIC) 1.8f else 3f))
        val effSpeed = currentSpeed * overdriveBoost * duckBoost * dashBoost * galePenalty * tarPenalty
        val worldAdvanceSpeed = if (isSheltered && shelterWaitRemaining > 0f) effSpeed * 0.14f else effSpeed
        worldScroll += worldAdvanceSpeed * dt

        // Handle Interactive Tutorial mode cleanly
        if (tutorialStep != TutorialStep.NONE) {
            updateTutorial(dt, effSpeed)
            updateDinoPhysics(dt, effSpeed)
            updateObstacles(dt, worldAdvanceSpeed)
            updateEffects(dt)
            frameTick++
            hudEmitAccum += dt
            if (hudEmitAccum >= 0.04f) {
                hudEmitAccum = 0f
                emitHud(force = false)
            }
            return
        }

        // Amber Rush 45s countdown timer (nerfed & 1x/day)
        if (mode == GameMode.AMBER_RUSH) {
            modeTimeRemainingSec = (modeTimeRemainingSec - dt).coerceAtLeast(0f)
            if (modeTimeRemainingSec <= 0f) {
                spawnFloatingText(dinoX + 40f, dinoY + 120f, "TEMPO ESGOTADO!", Color(0xFFFFC93C), 1.4f)
                triggerGameOver()
                return
            }
        }

        // Real Run Distance & Score
        val distDelta = (worldAdvanceSpeed * dt) / 28f
        distanceFloat += distDelta
        if (!secretEndingTriggered && distanceFloat >= GameCatalog.SECRET_TIME_MACHINE_METERS) {
            secretEndingTriggered = true
            runFinalized = true
            sound.playBossDefeat()
            onRunFinished(buildHudSnapshot(), discoveredThisRun.toSet())
            phase = GamePhase.IDLE
            duckHeld = false
            onSecretMillionMeters()
            emitHud(force = true)
            return
        }
        if (distanceFloat >= nextMilestoneMeters) {
            val milestone = nextMilestoneMeters
            nextMilestoneMeters += 500
            addAmberValue(15)
            sound.playMilestone()
            burstParticles(dinoX + 35f, dinoY + 95f, 16, Color(0xFFFFC93C), 320f)
            addShockwaveSafe(Shockwave(dinoX + 30f, dinoY + 45f, 12f, 210f, Color(0xFFFFC93C), 0.42f, 0.42f))
            spawnFloatingText(dinoX + 55f, dinoY + 135f, "MARCO ${milestone}m! +15", Color(0xFFFFC93C), 1.32f)
        }
        val modeScoreMult = when (mode) {
            GameMode.ONE_HIT_DASH -> 3f
            GameMode.FUTURE_3042 -> 1.5f
            GameMode.CHRISTMAS_BLITZ -> 1.25f
            else -> 1f
        }
        val scoreMult = if (mode == GameMode.CLASSIC) 1f else {
            (1f + combo * 0.08f) * difficulty.scoreMultiplier * modeScoreMult *
                (if (isOverdrive) 2f else 1f) *
                (if (duckHoldDuration > 0.45f && cardCount(CardId.TURBO_SLIDE) > 0) 1.25f else 1f)
        }
        scoreFloat += distDelta * 10f * scoreMult
        val compareVal = when (mode) {
            GameMode.BOSS_GAUNTLET -> bossesDefeated
            GameMode.AMBER_RUSH -> amberEarned
            GameMode.STORM_SURVIVAL -> eventsSurvived
            else -> scoreFloat.toInt()
        }
        if (compareVal > prevBestForDiff && prevBestForDiff > 0 && !isNewRecord) {
            isNewRecord = true
            spawnFloatingText(dinoX + 30f, dinoY + 120f, "NOVO RECORDE!", Color(0xFFFFC93C), 1.3f)
        }

        // Mode-specific Card Drafts, World Events, and Bosses
        when (mode) {
            GameMode.CHAOS, GameMode.ONE_HIT_DASH, GameMode.DASH_SURGE,
            GameMode.STORM_SURVIVAL, GameMode.HIGH_JUMP, GameMode.CHRISTMAS_BLITZ,
            GameMode.FUTURE_3042 -> {
                if (boss == null && distanceFloat >= nextDraftDistance && bossesDefeated == 0) {
                    nextDraftDistance = Float.MAX_VALUE
                    triggerCardDraft()
                    return
                }
                if (boss == null && activeEvent == WorldEventType.NONE && distanceFloat >= nextEventDistance) {
                    val events = if (mode == GameMode.STORM_SURVIVAL) {
                        listOf(WorldEventType.EARTHQUAKE, WorldEventType.SANDSTORM_ROCKS, WorldEventType.GALE_STORM, WorldEventType.FOSSIL_STAMPEDE)
                    } else {
                        WorldEventType.entries.filter { it != WorldEventType.NONE }
                    }
                    var idx = Random.nextInt(events.size)
                    if (idx == lastEventIndex) idx = (idx + 1) % events.size
                    lastEventIndex = idx
                    triggerEvent(events[idx])
                    nextEventDistance = if (mode == GameMode.STORM_SURVIVAL) {
                        distanceFloat + 28f + Random.nextFloat() * 18f
                    } else {
                        distanceFloat + 165f + Random.nextFloat() * 45f
                    }
                }
                updateWorldEvent(dt)
                if (boss == null && activeEvent == WorldEventType.NONE && distanceFloat >= nextBossDistance) {
                    spawnBoss()
                }
            }
            GameMode.BOSS_GAUNTLET -> {
                if (boss == null && distanceFloat >= nextBossDistance) {
                    spawnBoss()
                }
            }
            GameMode.CLASSIC, GameMode.AMBER_RUSH -> Unit
        }

        updateDinoPhysics(dt, effSpeed)

        // Fair Spawning with Spatial Gap Validation
        if (mode == GameMode.CLASSIC) {
            spawnTimer -= dt
            if (spawnTimer <= 0f) {
                val interval = (1.68f - (currentSpeed - 340f) / 700f).coerceAtLeast(1.05f)
                if (spawnClassicObstacle()) {
                    spawnTimer = interval * (0.90f + Random.nextFloat() * 0.28f)
                } else {
                    spawnTimer = 0.25f
                }
            }
        } else if (mode == GameMode.AMBER_RUSH) {
            spawnTimer -= dt
            if (spawnTimer <= 0f) {
                val spawnX = WORLD_WIDTH + 90f
                if (canSpawnAt(spawnX, max(500f, currentSpeed * 0.95f))) {
                    val roll = Random.nextFloat()
                    when {
                        roll < 0.20f -> {
                            obstacles.add(Obstacle(idSeq++, ObstacleKind.BOUNCY_MUSHROOM, spawnX, 0f, 64f, 42f))
                            for (i in 0 until 3) {
                                addPickupSafe(Pickup(idSeq++, PickupKind.AMBER, spawnX + 130f + i * 58f, 200f + sin(i * 0.8f) * 24f, 1, bobPhase = i * 0.4f))
                            }
                        }
                        roll < 0.48f -> obstacles.add(Obstacle(idSeq++, ObstacleKind.BARREL_STACK, spawnX, 0f, 76f, 152f, destructible = true))
                        roll < 0.76f -> obstacles.add(Obstacle(idSeq++, ObstacleKind.CACTUS_SMALL, spawnX, 0f, 40f, 56f))
                        else -> obstacles.add(Obstacle(idSeq++, ObstacleKind.FALLING_LOG, spawnX, 48f, 118f, 40f))
                    }
                    spawnTimer = 1.35f + Random.nextFloat() * 0.45f
                } else {
                    spawnTimer = 0.25f
                }
            }
        } else if (boss == null) {
            spawnTimer -= dt
            if (spawnTimer <= 0f) {
                val baseInterval = (1.64f - dangerLevel * 0.07f).coerceAtLeast(0.95f) / difficulty.speedScale
                if (spawnObstaclePattern()) {
                    spawnTimer = baseInterval * (0.90f + Random.nextFloat() * 0.28f)
                } else {
                    spawnTimer = 0.24f
                }
            }
        } else {
            updateBoss(dt)
        }

        if (boss?.isDying != true) {
            amberSpawnTimer -= dt
            if (amberSpawnTimer <= 0f) {
                spawnAmberArc()
                amberSpawnTimer = when {
                    mode == GameMode.AMBER_RUSH -> 1.15f + Random.nextFloat() * 0.40f
                    mode == GameMode.CLASSIC -> 2.5f + Random.nextFloat() * 1.1f
                    activeEvent == WorldEventType.INK_ECLIPSE -> 1.15f + Random.nextFloat() * 1.1f
                    else -> 1.95f + Random.nextFloat() * 1.1f
                }
            }

            if (mode != GameMode.CLASSIC) updateAutoCardAttacks(dt)
            if (mode != GameMode.CLASSIC && (mode == GameMode.CHRISTMAS_BLITZ || ChristmasEvent.isActive())) {
                christmasStarTimer -= dt
                if (christmasStarTimer <= 0f) {
                    val starBonusRate = if (skin.id == DinoSkinId.RENO_CERATOPS || skin.id == DinoSkinId.FROST_REX) 0.72f else 1f
                    christmasStarTimer = (if (mode == GameMode.CHRISTMAS_BLITZ) 2.2f else 4.2f) * starBonusRate
                    val starVal = if (skin.id == DinoSkinId.RENO_CERATOPS || activeRelic == RelicId.SLED_BELL_CORE) 2 else 1
                    addPickupSafe(Pickup(idSeq++, PickupKind.CHRISTMAS_STAR, WORLD_WIDTH + 60f, 80f + Random.nextFloat() * 95f, starVal, bobPhase = Random.nextFloat() * 3f))
                }
            }
        }

        updateObstacles(dt, worldAdvanceSpeed)
        updateProjectiles(dt)
        updatePickups(dt, worldAdvanceSpeed)
        updateEffects(dt)

        frameTick++
        hudEmitAccum += dt
        if (hudEmitAccum >= 0.04f) {
            hudEmitAccum = 0f
            emitHud(force = false)
        }
    }

    private fun updateTutorial(dt: Float, effSpeed: Float) {
        if (tutorialStep == TutorialStep.DONE) {
            tutorialDoneTimer -= dt
            if (tutorialDoneTimer <= 0f) {
                completeTutorial()
            }
            return
        }

        // Keep an obstacle always arriving for the current lesson step
        val hasRelevant = obstacles.any { !it.dead && it.x > dinoX - 100f }
        if (!hasRelevant) {
            tutorialTimer -= dt
            if (tutorialTimer <= 0f) {
                when (tutorialStep) {
                    TutorialStep.JUMP -> {
                        obstacles.add(Obstacle(idSeq++, ObstacleKind.CACTUS_SMALL, WORLD_WIDTH + 20f, 0f, 40f, 54f))
                    }
                    TutorialStep.DUCK -> {
                        obstacles.add(Obstacle(idSeq++, ObstacleKind.FALLING_LOG, WORLD_WIDTH + 20f, 48f, 118f, 40f))
                    }
                    TutorialStep.DASH -> {
                        dashCooldownTimer = 0f
                        obstacles.add(Obstacle(idSeq++, ObstacleKind.TREE_TRUNK, WORLD_WIDTH + 20f, 0f, 104f, 270f, destructible = true))
                    }
                    TutorialStep.SHELTER -> {
                        obstacles.add(Obstacle(idSeq++, ObstacleKind.SHELTER_ARCH, WORLD_WIDTH + 20f, 0f, 240f, 58f))
                        obstacles.add(Obstacle(idSeq++, ObstacleKind.STORM_ROCK, WORLD_WIDTH + 160f, 76f, 58f, 44f))
                    }
                    else -> Unit
                }
                tutorialTimer = 0.55f
            }
        }
    }

    private fun triggerEvent(type: WorldEventType) {
        activeEvent = type
        eventTimeRemaining = type.durationSec
        eventHazardTimer = 1.0f
        eventShelterTimer = 0.6f
        shakeIntensity = if (type == WorldEventType.EARTHQUAKE || type == WorldEventType.FOSSIL_STAMPEDE) 11f else 5f
        sound.playBossWarn()
        if (type == WorldEventType.INK_ECLIPSE) {
            preEclipseBiome = biome
            biome = Biome.COSMIC
        }
        emitHud(force = true)
    }

    private fun rightmostHazardRightEdge(): Float {
        var maxX = -1000f
        for (obs in obstacles) {
            if (!obs.dead && obs.kind != ObstacleKind.STORM_ROCK) {
                val r = obs.x + obs.width
                if (r > maxX) maxX = r
            }
        }
        return maxX
    }

    private fun canSpawnAt(spawnX: Float, minGap: Float): Boolean {
        val lastRight = rightmostHazardRightEdge()
        return lastRight < spawnX - minGap
    }

    private fun ensureDashReadyForTreeWall() {
        // Never trap the player in front of an impassable wall of trees with a long dash cooldown!
        if (dashCooldownTimer > 0.12f) {
            dashCooldownTimer = 0.12f
        }
    }

    private fun updateWorldEvent(dt: Float) {
        if (activeEvent == WorldEventType.NONE) return
        val canHideInShelter = activeEvent == WorldEventType.EARTHQUAKE || activeEvent == WorldEventType.SANDSTORM_ROCKS
        if (canHideInShelter && isSheltered) {
            if (shelterWaitRemaining <= 0f) {
                shelterWaitRemaining = SHELTER_WAIT_DURATION
            } else {
                shelterWaitRemaining -= dt
                if (shelterWaitRemaining <= 0f) {
                    shelterWaitRemaining = 0f
                    eventsSurvived += 1
                    addAmberValue(15)
                    addFury(25f)
                    addCombo(2, 3.5f)
                    sound.playBossDefeat()
                    spawnFloatingText(dinoX + 20f, 134f, "TEMPESTADE PASSOU! +15", Color(0xFF2CE58B), 1.25f)
                    if (cardCount(CardId.SHELTER_BUNKER) > 0) {
                        val bonus = 12 * cardCount(CardId.SHELTER_BUNKER)
                        addAmberValue(bonus)
                    }
                    activeEvent = WorldEventType.NONE
                    obstacles.filter { it.kind == ObstacleKind.STORM_ROCK || it.kind == ObstacleKind.GROUND_CRACK }.forEach { it.dead = true }
                    if (tutorialStep == TutorialStep.SHELTER) {
                        tutorialStep = TutorialStep.DONE
                        tutorialDoneTimer = 1.6f
                    }
                    return
                }
            }
        } else {
            shelterWaitRemaining = 0f
        }

        eventTimeRemaining -= dt
        if (eventTimeRemaining <= 0f) {
            if (activeEvent == WorldEventType.INK_ECLIPSE && preEclipseBiome != null) {
                biome = preEclipseBiome!!
                preEclipseBiome = null
            }
            eventsSurvived += 1
            if (cardCount(CardId.SHELTER_BUNKER) > 0) {
                val bonus = 12 * cardCount(CardId.SHELTER_BUNKER)
                addAmberValue(bonus)
                spawnFloatingText(dinoX + 30f, 125f, "BUNKER +$bonus!", Color(0xFFFFB830), 1.2f)
            }
            activeEvent = WorldEventType.NONE
            shelterWaitRemaining = 0f
            return
        }

        val spawnX = WORLD_WIDTH + 50f
        val safeGap = max(470f, currentSpeed * 0.85f)

        when (activeEvent) {
            WorldEventType.EARTHQUAKE -> {
                shakeIntensity = max(shakeIntensity, 4.5f + sin(runAnimTime * 16f).toFloat() * 3f)
                eventShelterTimer -= dt
                if (eventShelterTimer <= 0f && canSpawnAt(spawnX, 340f)) {
                    eventShelterTimer = 5.0f
                    obstacles.add(Obstacle(idSeq++, ObstacleKind.SHELTER_ARCH, spawnX, 0f, 220f, 56f))
                }
                eventHazardTimer -= dt
                if (eventHazardTimer <= 0f && canSpawnAt(spawnX, safeGap)) {
                    eventHazardTimer = 1.9f
                    obstacles.add(Obstacle(idSeq++, ObstacleKind.GROUND_CRACK, spawnX, 0f, 76f, 28f))
                }
            }
            WorldEventType.SANDSTORM_ROCKS -> {
                // Blowing amber sand dust particles across the sky
                if (Random.nextFloat() < 0.65f && particles.size < MAX_PARTICLES) {
                    particles.add(
                        Particle(WORLD_WIDTH + 10f, 20f + Random.nextFloat() * 240f, -860f, -20f + Random.nextFloat() * 45f, 4.5f, Color(0xFFFFCE73), 0.72f, 0.72f, 0f),
                    )
                }
                eventShelterTimer -= dt
                if (eventShelterTimer <= 0f && canSpawnAt(spawnX, 320f)) {
                    eventShelterTimer = 4.3f
                    obstacles.add(Obstacle(idSeq++, ObstacleKind.SHELTER_ARCH, spawnX, 0f, 240f, 58f))
                }
                eventHazardTimer -= dt
                if (eventHazardTimer <= 0f) {
                    eventHazardTimer = 2.0f
                    val rockY = 74f + Random.nextFloat() * 28f
                    obstacles.add(Obstacle(idSeq++, ObstacleKind.STORM_ROCK, spawnX + 30f, rockY, 58f, 42f))
                }
            }
            WorldEventType.FOSSIL_STAMPEDE -> {
                shakeIntensity = max(shakeIntensity, 3.8f + abs(sin(runAnimTime * 11f).toFloat()) * 2.4f)
                eventHazardTimer -= dt
                if (eventHazardTimer <= 0f && canSpawnAt(spawnX, safeGap)) {
                    eventHazardTimer = 1.8f
                    if (Random.nextFloat() < 0.38f) {
                        ensureDashReadyForTreeWall()
                        obstacles.add(Obstacle(idSeq++, ObstacleKind.TREE_TRUNK, spawnX, 0f, 104f, 270f, destructible = true))
                    } else {
                        obstacles.add(Obstacle(idSeq++, ObstacleKind.SHOCK_WAVE, spawnX, 0f, 58f, 54f))
                    }
                }
            }
            WorldEventType.GALE_STORM -> {
                if (Random.nextFloat() < 0.6f && particles.size < MAX_PARTICLES) {
                    particles.add(
                        Particle(WORLD_WIDTH + 10f, 20f + Random.nextFloat() * 260f, -920f, -30f + Random.nextFloat() * 60f, 4f, Color(0xFF9AF5FF), 0.7f, 0.7f, 0f),
                    )
                }
                eventHazardTimer -= dt
                if (eventHazardTimer <= 0f && canSpawnAt(spawnX, safeGap)) {
                    eventHazardTimer = 1.95f
                    obstacles.add(Obstacle(idSeq++, ObstacleKind.FALLING_LOG, spawnX, 48f, 118f, 38f))
                }
            }
            WorldEventType.INK_ECLIPSE -> {
                eventHazardTimer -= dt
                if (eventHazardTimer <= 0f && canSpawnAt(spawnX, safeGap + 60f)) {
                    eventHazardTimer = 2.15f
                    ensureDashReadyForTreeWall()
                    obstacles.add(Obstacle(idSeq++, ObstacleKind.TREE_TRUNK, spawnX, 0f, 104f, 270f, destructible = true))
                }
            }
            WorldEventType.NONE -> Unit
        }
    }

    private fun updateDinoPhysics(dt: Float, effSpeed: Float) {
        if (dashTimer > 0f) {
            dashTimer = max(0f, dashTimer - dt)
            dinoX += (DINO_BASE_X + 95f - dinoX) * min(1f, dt * 16f)
            if (Random.nextFloat() < 0.72f) {
                addAfterimageSafe(Afterimage(dinoX, dinoY, isDucking, 0.55f, characterSkin?.accentOverride ?: skin.accent))
            }
        } else {
            dinoX += (DINO_BASE_X - dinoX) * min(1f, dt * 7f)
        }

        if (dinoY <= 1f) {
            coyoteTimer = 0.11f
            jumpsUsed = 0
        } else {
            coyoteTimer = max(0f, coyoteTimer - dt)
        }

        val relicAirJump = if (activeRelic == RelicId.STORM_FEATHER) 1 else 0
        val modeAirJump = if (mode == GameMode.HIGH_JUMP) 3 else 0
        val spinoJump = if (mode != GameMode.CLASSIC && skin.id == DinoSkinId.SPINO_THUNDER) 1 else 0
        val maxJumps = if (mode == GameMode.CLASSIC) 1 else 2 + cardCount(CardId.DOUBLE_JUMP_PLUS) + relicAirJump + modeAirJump + spinoJump
        val gravityEff = if (mode == GameMode.HIGH_JUMP) GRAVITY * 0.72f else GRAVITY
        if (jumpBufferTimer > 0f) {
            if (coyoteTimer > 0f) {
                dinoVy = JUMP_VEL
                jumpsUsed = 1
                coyoteTimer = 0f
                jumpBufferTimer = 0f
                isSlamming = false
                isDucking = false
                squashX = 0.76f
                squashY = 1.30f
                sound.playJump(doubleJump = false)
                burstParticles(dinoX + 20f, 4f, 6, biome.groundAccent, 180f)
                spawnFireTrailEmber()
            } else if (jumpsUsed < maxJumps) {
                dinoVy = DOUBLE_JUMP_VEL
                jumpsUsed += 1
                jumpBufferTimer = 0f
                isSlamming = false
                squashX = 0.78f
                squashY = 1.26f
                sound.playJump(doubleJump = true)
                addShockwaveSafe(Shockwave(dinoX + 25f, dinoY + 12f, 8f, 62f, Color(0xFF2CE6FF), 0.25f, 0.25f))
                burstParticles(dinoX + 20f, dinoY + 6f, 8, Color(0xFF2CE6FF), 210f)
                spawnFireTrailEmber()
                // VELOCE 100% Fury passive extra slash per jump
                if (isOverdrive && skin.id == DinoSkinId.VELOCE) {
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 52f, dinoY + 34f, 1060f, 0f, 15f, 15f * damageMultiplier(), life = 1.5f, tint = Color(0xFF2CE6FF)))
                }
                // AIR_SURGE: double jump creates a pulse that auto-parries nearby orbs!
                val surgeLevel = cardCount(CardId.AIR_SURGE)
                if (surgeLevel > 0) {
                    val surgeRadius = 115f + (surgeLevel - 1) * 45f
                    addShockwaveSafe(Shockwave(dinoX + 28f, dinoY + 28f, 16f, surgeRadius, Color(0xFF39F0FF), 0.34f, 0.34f))
                    projScratch.clear()
                    projScratch.addAll(projectiles)
                    for (i in projScratch.indices) {
                        val p = projScratch[i]
                        if (!p.dead && p.kind == ProjectileKind.BOSS_ORB_PARRY) {
                            val dx = p.x - (dinoX + 25f)
                            val dy = p.y - (dinoY + 32f)
                            if (sqrt(dx * dx + dy * dy) <= surgeRadius) {
                                reflectOrb(p)
                            }
                        }
                    }
                }
            }
        }

        if (dashTimer <= 0f || dinoY > 2f) {
            if (dashTimer <= 0f) dinoVy -= gravityEff * dt
            dinoY += dinoVy * dt
            if (dinoY <= 0f) {
                dinoY = 0f
                val wasSlamming = isSlamming
                dinoVy = 0f
                isSlamming = false
                if (wasSlamming) onSlamImpact()
                else {
                    squashX = 1.22f
                    squashY = 0.80f
                }
            }
        }

        isDucking = mode != GameMode.CLASSIC && duckHeld && dinoY <= 5f && dashTimer <= 0f

        val targetSX = if (isDucking) 1.24f else 1f
        val targetSY = if (isDucking) 0.70f else 1f
        squashX += (targetSX - squashX) * min(1f, dt * 15f)
        squashY += (targetSY - squashY) * min(1f, dt * 15f)

        if (dinoY <= 1f && Random.nextFloat() < (if (isDucking) 0.5f else 0.18f) && particles.size < MAX_PARTICLES) {
            particles.add(
                Particle(
                    x = dinoX - 6f + Random.nextFloat() * 14f,
                    y = 2f + Random.nextFloat() * 5f,
                    vx = -effSpeed * 0.35f - Random.nextFloat() * 60f,
                    vy = 45f + Random.nextFloat() * 90f,
                    size = if (isDucking) 6f else 4.5f,
                    color = biome.groundAccent,
                    life = 0.28f,
                    maxLife = 0.28f,
                    gravity = 220f,
                ),
            )
        }
    }

    private fun updateAutoCardAttacks(dt: Float) {
        val cometCards = cardCount(CardId.ANCESTRAL_COMET)
        if (cometCards > 0 && boss != null) {
            cometTimer -= dt
            if (cometTimer <= 0f) {
                cometTimer = max(3.2f, 5.8f - (cometCards - 1) * 0.7f)
                val b = boss!!
                addProjectileSafe(
                    Projectile(
                        id = idSeq++,
                        kind = ProjectileKind.PLAYER_COMET,
                        x = b.x * WORLD_WIDTH - 140f,
                        y = 520f,
                        vx = 280f,
                        vy = -780f,
                        radius = 22f,
                        damage = (14f + cometCards * 7f) * damageMultiplier(),
                        life = 2.5f,
                    ),
                )
            }
        }

        val drakoLevel = cardCount(CardId.DRAKO_BREATH)
        if (drakoLevel > 0) {
            drakoBreathTimer -= dt
            if (drakoBreathTimer <= 0f) {
                drakoBreathTimer = max(2.6f, 4.0f - (drakoLevel - 1) * 0.4f)
                val count = if (drakoLevel >= 3) 2 else 1
                repeat(count) { i ->
                    addProjectileSafe(
                        Projectile(
                            id = idSeq++,
                            kind = ProjectileKind.PLAYER_BOLT,
                            x = dinoX + 58f,
                            y = dinoY + 42f + i * 16f,
                            vx = 920f + i * 70f,
                            vy = if (i == 0) 0f else -25f,
                            radius = 15f,
                            damage = (8f + drakoLevel * 4f) * damageMultiplier(),
                            life = 1.6f,
                        ),
                    )
                }
            }
        }

        val turretLevel = cardCount(CardId.BONE_TURRET)
        if (turretLevel > 0 && (boss != null || obstacles.any { !it.dead && it.kind == ObstacleKind.CRACKED_ROCK && it.x > dinoX })) {
            boneTurretTimer -= dt
            if (boneTurretTimer <= 0f) {
                boneTurretTimer = max(1.8f, 3.0f - (turretLevel - 1) * 0.4f)
                addProjectileSafe(
                    Projectile(
                        id = idSeq++,
                        kind = ProjectileKind.PLAYER_BOLT,
                        x = dinoX + 20f,
                        y = dinoY + 95f,
                        vx = 990f,
                        vy = -45f,
                        radius = 10f,
                        damage = (7f + turretLevel * 4f) * damageMultiplier(),
                        life = 1.5f,
                    ),
                )
            }
        }

        if (skin.id == DinoSkinId.DILO) {
            passiveAcidTimer -= dt
            if (passiveAcidTimer <= 0f) {
                passiveAcidTimer = 3.2f
                addProjectileSafe(
                    Projectile(
                        id = idSeq++,
                        kind = ProjectileKind.PLAYER_BOLT,
                        x = dinoX + 52f,
                        y = dinoY + 46f,
                        vx = 910f,
                        vy = -25f,
                        radius = 12f,
                        damage = 9f * damageMultiplier(),
                        life = 1.4f,
                        tint = Color(0xFF9BFF38),
                    ),
                )
            }
        }
    }

    private fun onSlamImpact() {
        if (mode == GameMode.CLASSIC) return
        // Normal dive/slam always works instantly with NO cooldown!
        runSlams++
        squashX = 1.45f
        squashY = 0.56f
        shakeIntensity = 12f
        sound.playSlam()
        val meteorLevel = cardCount(CardId.METEOR_WAVE)
        val waveRadius = 155f + meteorLevel * 45f
        addShockwaveSafe(Shockwave(dinoX + 25f, 4f, 12f, waveRadius, Color(0xFFFFB830), 0.36f, 0.36f))
        burstParticles(dinoX + 25f, 4f, 12, Color(0xFFFFB830), 320f)

        obsScratch.clear()
        obsScratch.addAll(obstacles)
        for (i in obsScratch.indices) {
            val obs = obsScratch[i]
            if (!obs.dead && obs.kind != ObstacleKind.SHELTER_ARCH && abs(obs.x - dinoX) < waveRadius) {
                // Giant biome walls & barrel stacks require Dash/Super Nova/Overdrive!
                val isWallOrStack = obs.kind == ObstacleKind.TREE_TRUNK || obs.kind == ObstacleKind.BARREL_STACK
                if (!isWallOrStack && (obs.destructible || meteorLevel > 0 || isOverdrive)) {
                    onObstacleSmashed(obs)
                } else if (isWallOrStack && isOverdrive) {
                    onObstacleSmashed(obs)
                }
            }
        }

        projScratch.clear()
        projScratch.addAll(projectiles)
        for (i in projScratch.indices) {
            val p = projScratch[i]
            if (!p.dead && p.kind == ProjectileKind.BOSS_ORB_PARRY && abs(p.x - dinoX) < waveRadius) {
                reflectOrb(p)
            }
        }

        // ONLY the shot/projectile part of Meteorada & Sísmico has a cooldown!
        if (slamShotCooldownTimer <= 0f) {
            var firedAnyShot = false
            if (meteorLevel > 0 && boss != null) {
                firedAnyShot = true
                addProjectileSafe(
                    Projectile(
                        id = idSeq++,
                        kind = ProjectileKind.PLAYER_BOLT,
                        x = dinoX + 45f,
                        y = 26f,
                        vx = 920f,
                        vy = 0f,
                        radius = 17f,
                        damage = (10f + meteorLevel * 6f) * damageMultiplier(),
                        life = 1.5f,
                    ),
                )
            }

            val seismicLevel = cardCount(CardId.SEISMIC_BOUNCE)
            if (seismicLevel > 0) {
                firedAnyShot = true
                val count = min(2, 1 + (seismicLevel - 1))
                for (i in 0 until count) {
                    addProjectileSafe(
                        Projectile(
                            id = idSeq++,
                            kind = ProjectileKind.PLAYER_BOLT,
                            x = dinoX + 40f,
                            y = 30f + i * 24f,
                            vx = 860f + i * 80f,
                            vy = if (count == 1) 0f else (i - 0.5f) * 90f,
                            radius = 12f,
                            damage = (7f + seismicLevel * 3.5f) * damageMultiplier(),
                            life = 1.4f,
                        ),
                    )
                }
                spawnFloatingText(dinoX + 30f, 82f, "SÍSMICO!", Color(0xFFFFB830), 1.15f)
            }
            if (firedAnyShot) {
                slamShotCooldownTimer = if (activeRelic == RelicId.METEOR_RING) 1.15f else SLAM_SHOT_COOLDOWN_SEC
            }
        }
    }

    private fun onObstacleSmashed(obs: Obstacle) {
        obs.dead = true
        runSlamBreaks++
        addCombo(if (mode == GameMode.DASH_SURGE) 2 else 1, 2.5f)
        val lumber = cardCount(CardId.LUMBERJACK_DASH)
        val barrelGold = if (obs.kind == ObstacleKind.BARREL_STACK) cardCount(CardId.BARREL_GOLD) else 0
        val isBigWall = obs.kind == ObstacleKind.TREE_TRUNK
        val bonus = (if (isBigWall) 4 else if (obs.kind == ObstacleKind.BARREL_STACK) 3 else 2) + lumber * 5 + barrelGold * 8
        addAmberValue(bonus)
        addFury(8f + barrelGold * 10f)
        if (lumber > 0) {
            dashCooldownTimer *= 0.55f
        } else if (mode == GameMode.DASH_SURGE) {
            dashCooldownTimer *= 0.70f
        }
        val smashColor = if (isBigWall) {
            when (biome) {
                Biome.FOREST, Biome.JUNGLE -> Color(0xFF39C66B)
                Biome.QUAKE -> Color(0xFFA67F59)
                Biome.DESERT -> Color(0xFFFFCE73)
                Biome.VOLCANO -> Color(0xFFFF6B2B)
                Biome.GLACIER, Biome.CHRISTMAS_SNOW -> Color(0xFF9AF5FF)
                Biome.COSMIC -> Color(0xFFB56BFF)
                Biome.FUTURE_NEON -> Color(0xFF38F8FF)
            }
        } else {
            Color(0xFFFFB830)
        }
        val smashLabel = when {
            isBigWall && (biome == Biome.FOREST || biome == Biome.JUNGLE) -> "DERRUBOU! +$bonus"
            isBigWall && biome == Biome.QUAKE -> "DEMOLIU! +$bonus"
            isBigWall -> "ATRAVESSOU! +$bonus"
            obs.kind == ObstacleKind.BARREL_STACK -> "QUEBROU! +$bonus"
            else -> "QUEBROU!"
        }
        burstParticles(obs.x + obs.width / 2f, obs.y + obs.height / 2f, 12, smashColor, 340f)
        spawnFloatingText(
            obs.x + obs.width * 0.3f,
            (obs.y + min(obs.height, 145f)) + 16f,
            smashLabel,
            if (isBigWall) Color(0xFFFFD15C) else Color(0xFFFFB830),
            1.15f,
        )
    }

    private fun spawnFireTrailEmber() {
        val level = cardCount(CardId.FIRE_TRAIL)
        if (level <= 0 || fireTrailCooldown > 0f) return
        fireTrailCooldown = FIRE_TRAIL_COOLDOWN_SEC
        addProjectileSafe(
            Projectile(
                id = idSeq++,
                kind = ProjectileKind.FIRE_EMBER,
                x = dinoX + 38f,
                y = dinoY + 26f,
                vx = 700f,
                vy = 0f,
                radius = 12f,
                damage = (6f + level * 3.5f) * damageMultiplier(),
                life = 1.4f,
            ),
        )
    }

    /**
     * Classic Chrome-Dino mode spawner: ONLY clean jumpable ground cacti & stone blocks!
     * NO birds/pteros, NO overhanging hazards, NO unjumpable walls.
     */
    private fun spawnClassicObstacle(): Boolean {
        val spawnX = WORLD_WIDTH + 60f
        val minGap = max(460f, currentSpeed * 0.92f)
        if (!canSpawnAt(spawnX, minGap)) return false

        when (Random.nextInt(4)) {
            0 -> obstacles.add(Obstacle(idSeq++, ObstacleKind.CACTUS_SMALL, spawnX, 0f, 40f, 54f))
            1 -> obstacles.add(Obstacle(idSeq++, ObstacleKind.CACTUS_TALL, spawnX, 0f, 48f, 78f))
            2 -> obstacles.add(Obstacle(idSeq++, ObstacleKind.CRACKED_ROCK, spawnX, 0f, 54f, 50f, destructible = false))
            else -> {
                // Classic double cactus cluster (easy single jump!)
                obstacles.add(Obstacle(idSeq++, ObstacleKind.CACTUS_SMALL, spawnX, 0f, 38f, 52f))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.CACTUS_SMALL, spawnX + 42f, 0f, 36f, 62f))
            }
        }
        return true
    }

    private fun spawnObstaclePattern(): Boolean {
        val spawnX = WORLD_WIDTH + 90f
        val wallSpawnX = WORLD_WIDTH + 180f
        // Enforce generous fair minimum horizontal gap scaled to speed so Chaos is always reactable
        val minGap = max(520f, currentSpeed * 1.08f)
        if (!canSpawnAt(spawnX, minGap)) return false

        // Pick a non-repetitive pattern (avoids last 2 patterns!)
        val pool = (0..12).filter { it !in recentPatterns }
        val pattern = pool.random()
        recentPatterns.addLast(pattern)
        if (recentPatterns.size > 2) recentPatterns.removeFirst()

        when (pattern) {
            0 -> {
                if (!canSpawnAt(wallSpawnX, max(640f, currentSpeed * 1.28f))) return false
                ensureDashReadyForTreeWall()
                obstacles.add(Obstacle(idSeq++, ObstacleKind.TREE_TRUNK, wallSpawnX, 0f, 112f, 270f, destructible = true))
                spawnTimer += 0.50f
            }
            1 -> obstacles.add(Obstacle(idSeq++, ObstacleKind.CRACKED_ROCK, spawnX, 0f, 60f, 56f, destructible = true))
            2 -> obstacles.add(Obstacle(idSeq++, ObstacleKind.FALLING_LOG, spawnX, 48f, 122f, 40f))
            3 -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.SPIKE_ARCH, spawnX, 48f, 176f, 38f))
                spawnTimer += 0.36f
            }
            4 -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.BOUNCY_MUSHROOM, spawnX, 0f, 64f, 42f))
                // High sky amber reward line!
                for (i in 0 until 4) {
                    addPickupSafe(Pickup(idSeq++, PickupKind.BIG_AMBER, spawnX + 130f + i * 60f, 210f + sin(i * 0.8f) * 28f, 3, bobPhase = i * 0.5f))
                }
                spawnTimer += 0.45f
            }
            5 -> obstacles.add(Obstacle(idSeq++, ObstacleKind.TAR_PIT, spawnX, 0f, 120f, 14f))
            6 -> obstacles.add(Obstacle(idSeq++, ObstacleKind.LOW_PTERO, spawnX, 48f, 76f, 42f, animOffset = Random.nextFloat() * 6f))
            7 -> obstacles.add(Obstacle(idSeq++, ObstacleKind.LASER_GATE, spawnX, 50f, 96f, 38f))
            8 -> {
                // Fair combo: Jump cactus -> generous gap -> Smash biome giant wall!
                if (!canSpawnAt(wallSpawnX, max(640f, currentSpeed * 1.28f))) return false
                val comboGap = max(620f, currentSpeed * 1.15f)
                obstacles.add(Obstacle(idSeq++, ObstacleKind.CACTUS_SMALL, wallSpawnX, 0f, 40f, 58f))
                ensureDashReadyForTreeWall()
                obstacles.add(Obstacle(idSeq++, ObstacleKind.TREE_TRUNK, wallSpawnX + comboGap, 0f, 112f, 270f, destructible = true))
                spawnTimer += 1.05f
            }
            9 -> {
                // Fair combo: Duck log -> generous gap -> Jump tall cactus!
                val comboGap = max(540f, currentSpeed * 0.98f)
                obstacles.add(Obstacle(idSeq++, ObstacleKind.FALLING_LOG, spawnX, 48f, 118f, 40f))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.CACTUS_TALL, spawnX + comboGap, 0f, 48f, 82f))
                spawnTimer += 0.92f
            }
            10 -> {
                // Double-jump OR Dash through barrel/crate stack!
                if (!canSpawnAt(wallSpawnX, max(640f, currentSpeed * 1.28f))) return false
                obstacles.add(Obstacle(idSeq++, ObstacleKind.BARREL_STACK, wallSpawnX, 0f, 76f, 152f, destructible = true))
                spawnTimer += 0.52f
            }
            11 -> {
                if (!canSpawnAt(wallSpawnX, max(640f, currentSpeed * 1.28f))) return false
                val comboGap = max(620f, currentSpeed * 1.15f)
                obstacles.add(Obstacle(idSeq++, ObstacleKind.CACTUS_SMALL, wallSpawnX, 0f, 40f, 54f))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.BARREL_STACK, wallSpawnX + comboGap, 0f, 76f, 152f, destructible = true))
                spawnTimer += 1.0f
            }
            else -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.CACTUS_TALL, spawnX, 0f, 48f, 82f))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.HIGH_PTERO, spawnX + 360f, 168f, 72f, 40f))
                spawnTimer += 0.45f
            }
        }
        return true
    }

    private fun spawnAmberArc() {
        val startX = WORLD_WIDTH + 60f
        val isRush = mode == GameMode.AMBER_RUSH
        val count = if (isRush) 3 else if (activeEvent == WorldEventType.INK_ECLIPSE || Random.nextFloat() < 0.4f) 5 else 3
        val lowArc = Random.nextFloat() < (if (isRush) 0.45f else 0.45f)
        for (i in 0 until count) {
            val t = i.toFloat() / max(1, count - 1)
            val y = if (lowArc) 26f else 42f + sin(t * kotlin.math.PI).toFloat() * (if (isRush) 115f else 105f)
            val isBig = if (isRush) false else (i == count / 2 && Random.nextFloat() < 0.35f)
            addPickupSafe(
                Pickup(
                    id = idSeq++,
                    kind = if (isBig) PickupKind.BIG_AMBER else PickupKind.AMBER,
                    x = startX + i * 52f,
                    y = y,
                    value = if (isBig) 3 else 1,
                    bobPhase = i * 0.6f,
                ),
            )
        }
        if (hearts < maxHearts && Random.nextFloat() < 0.14f) {
            addPickupSafe(Pickup(idSeq++, PickupKind.HEART, startX + 140f, 130f, 1, bobPhase = 1.2f))
        }
    }

    private fun spawnBoss() {
        // Strictly escalates by tier as player defeats more bosses & goes farther!
        val type = if (bossesDefeated < bossRotation.size) {
            bossRotation[bossesDefeated]
        } else {
            // Far late-game: high-tier elites only (Tier 3 & 4)!
            val elites = BossType.entries.filter { it.tier >= 3 }
            elites[(bossesDefeated - bossRotation.size) % elites.size]
        }
        val distScale = 1f + (distanceFloat / 1800f).coerceAtMost(2.5f) * 0.25f
        val hpMult = difficulty.bossHpMult * (1f + bossesDefeated * 0.28f) * distScale
        val maxHp = type.baseHp * hpMult
        boss = BossState(
            type = type,
            level = bossesDefeated + 1,
            hp = maxHp,
            maxHp = maxHp,
            x = 1.25f,
            y = when (type) {
                BossType.PTERO_STORM -> 120f
                BossType.MECHA_ASTEROID -> 70f
                else -> 0f
            },
            attackCooldown = 1.4f,
        )
        bossWarningTimer = 2.1f
        autoBoltTimer = 1.9f
        cometTimer = 2.4f
        obstacles.clear()
        sound.playBossWarn()
        shakeIntensity = 14f

        if (cardCount(CardId.REX_SOVEREIGNTY) > 0) activateOverdrive()
    }

    private fun updateBoss(dt: Float) {
        val b = boss ?: return
        b.animTime += dt
        b.hitFlash = max(0f, b.hitFlash - dt * 5f)
        if (b.isDying) {
            bossDeathTimer -= dt
            bossDeathBurstAccum += dt
            b.deathProgress = ((2.1f - bossDeathTimer) / 2.1f).coerceIn(0f, 1f)
            val bx = b.x * WORLD_WIDTH
            if (bossDeathBurstAccum >= 0.18f) {
                bossDeathBurstAccum = 0f
                val ox = bx + (Random.nextFloat() - 0.5f) * 130f
                val oy = b.y + 40f + Random.nextFloat() * 115f
                burstParticles(ox, oy, 10, if (Random.nextBoolean()) Color(0xFFFFD15C) else Color(0xFFFF6B2B), 380f)
                addShockwaveSafe(Shockwave(ox, oy, 10f, 150f, Color(0xFFFFB830), 0.35f, 0.35f))
                shakeIntensity = max(shakeIntensity, 10f)
            }
            if (bossDeathTimer <= 0f) {
                onBossDefeated(b)
            }
            return
        }
        b.entryProgress = min(1f, b.entryProgress + dt * 0.9f)
        val targetX = when (b.type) {
            BossType.VELOCI_NINJA -> 0.74f + sin(b.animTime * 3.1f).toFloat() * 0.09f
            BossType.MAMMOTH_COLOSSUS -> 0.82f + sin(b.animTime * 0.9f).toFloat() * 0.02f
            BossType.MECHA_ASTEROID -> 0.78f + sin(b.animTime * 1.9f).toFloat() * 0.05f
            else -> 0.80f + sin(b.animTime * 1.4f).toFloat() * 0.03f
        }
        b.x += (targetX - b.x) * min(1f, dt * 3.5f)
        if (b.type == BossType.PTERO_STORM) {
            b.y = 115f + sin(b.animTime * 2.4f).toFloat() * 48f
        } else if (b.type == BossType.MECHA_ASTEROID) {
            b.y = 65f + sin(b.animTime * 2.1f).toFloat() * 34f
        }

        if (!b.phaseTwo && b.hp <= b.maxHp * 0.5f) {
            b.phaseTwo = true
            shakeIntensity = 16f
            screenFlashAlpha = 0.35f
            screenFlashColor = Color(0xFFFF4663)
            sound.playBossWarn()
            spawnFloatingText(b.x * WORLD_WIDTH - 40f, b.y + 185f, "FASE 2: FÚRIA!", Color(0xFFFF4663), 1.35f)
        }

        if (b.staggerTimer > 0f) {
            b.staggerTimer -= dt
            return
        }

        autoBoltTimer -= dt
        if (autoBoltTimer <= 0f) {
            autoBoltTimer = if (isOverdrive) 1.0f else 1.85f
            addProjectileSafe(
                Projectile(
                    id = idSeq++,
                    kind = ProjectileKind.PLAYER_BOLT,
                    x = dinoX + 46f,
                    y = dinoY + 34f,
                    vx = 920f,
                    vy = (b.y + 70f - (dinoY + 34f)) * 1.2f,
                    radius = 12f,
                    damage = (8f + (if (isOverdrive) 5f else 0f)) * damageMultiplier(),
                    life = 1.6f,
                ),
            )
        }

        if (b.telegraphTimer > 0f) {
            b.telegraphTimer -= dt
            if (b.telegraphTimer <= 0f) executeBossAttack(b)
            return
        }

        b.attackCooldown -= dt
        if (b.attackCooldown <= 0f) {
            val cycle: List<BossAttack> = when (b.type) {
                BossType.REXO -> listOf(
                    BossAttack.REXO_MAGMA_BALL,
                    BossAttack.REXO_TAIL_SHOCK,
                    BossAttack.REXO_CYAN_ORB,
                    BossAttack.REXO_OPTIC_BEAM,
                )
                BossType.VELOCI_NINJA -> listOf(
                    BossAttack.NINJA_SHURIKEN_FAN,
                    BossAttack.NINJA_SHADOW_SLASH,
                    BossAttack.NINJA_SMOKE_LEAP,
                    BossAttack.NINJA_CYAN_KUNAI,
                )
                BossType.DILO_TOXIC -> listOf(
                    BossAttack.DILO_VENOM_LOB,
                    BossAttack.DILO_SPIT_STREAM,
                    BossAttack.DILO_GOLD_BILE_ORB,
                    BossAttack.DILO_TOXIC_WAVE,
                )
                BossType.TRICERA_BLITZ -> listOf(
                    BossAttack.TRICERA_HORN_CHARGE,
                    BossAttack.TRICERA_BARREL_CATAPULT,
                    BossAttack.TRICERA_QUAKE_STOMP,
                    BossAttack.TRICERA_VIOLET_ORB,
                )
                BossType.PTERO_STORM -> listOf(
                    BossAttack.PTERO_LIGHTNING_STRIKE,
                    BossAttack.PTERO_SONIC_SCREECH,
                    BossAttack.PTERO_WING_GUST,
                    BossAttack.PTERO_STORM_PARRY_ORB,
                )
                BossType.STEGO_PRISM -> listOf(
                    BossAttack.STEGO_SOLAR_ARCH,
                    BossAttack.STEGO_PLATE_VOLLEY,
                    BossAttack.STEGO_GOLD_ORB,
                    BossAttack.STEGO_SPIKE_LINE,
                )
                BossType.DRAKOBLOXXER -> listOf(
                    BossAttack.DRAKO_BLOCK_BREATH,
                    BossAttack.DRAKO_STUD_RAIN,
                    BossAttack.DRAKO_GOLD_CORE_ORB,
                    BossAttack.DRAKO_FLAME_SWEEP,
                )
                BossType.MAMMOTH_COLOSSUS -> listOf(
                    BossAttack.MAMMOTH_GLACIAL_SLAM,
                    BossAttack.MAMMOTH_ICE_PILLAR,
                    BossAttack.MAMMOTH_BLIZZARD_GUST,
                    BossAttack.MAMMOTH_VIOLET_ORB,
                )
                BossType.SPINO_LEVIATHAN -> listOf(
                    BossAttack.SPINO_TIDAL_WAVE,
                    BossAttack.SPINO_SAIL_BOLTS,
                    BossAttack.SPINO_ABYSS_ORB,
                    BossAttack.SPINO_HYDRO_BEAM,
                )
                BossType.CARNO_INFERNO -> listOf(
                    BossAttack.CARNO_BULL_RUSH,
                    BossAttack.CARNO_EMBER_VOLLEY,
                    BossAttack.CARNO_CINDER_RAIN,
                    BossAttack.CARNO_GOLD_ORB,
                )
                BossType.ANKYLO_FORTRESS -> listOf(
                    BossAttack.ANKYLO_MACE_SLAM,
                    BossAttack.ANKYLO_ARMOR_BOULDER,
                    BossAttack.ANKYLO_SHELL_LASER,
                    BossAttack.ANKYLO_VIOLET_ORB,
                )
                BossType.MECHA_ASTEROID -> listOf(
                    BossAttack.MECHA_ORBIT_BARRAGE,
                    BossAttack.MECHA_METEOR_SHOWER,
                    BossAttack.MECHA_OMEGA_LASER,
                    BossAttack.MECHA_SUPERNOVA_RING,
                )
            }
            b.pendingAttack = cycle[b.attackIndex % cycle.size]
            b.attackIndex += 1
            val tierSpeed = (1f - (b.type.tier - 1) * 0.05f).coerceAtLeast(0.75f)
            b.telegraphTimer = (if (b.phaseTwo) 0.58f else 0.78f) * tierSpeed
            b.attackCooldown = (if (b.phaseTwo) 1.38f else 1.92f) * tierSpeed
        }
    }

    private fun spawnTargetedAerialDrop(
        bx: Float,
        i: Int,
        radius: Float,
        tint: Color,
        parryable: Boolean = false,
        parryType: ParryType = ParryType.CYAN_COUNTER,
    ) {
        // Compute starting (x, y) so diagonal velocity sweeps cleanly across DINO_BASE_X at playable jump/duck height (52..104f)!
        val vy = -540f * difficulty.speedScale
        val vx = -260f * difficulty.speedScale
        val startY = 400f + i * 38f
        val targetH = 52f + (i % 3) * 26f
        val tFlight = (startY - targetH) / (-vy)
        val spawnX = (DINO_BASE_X + (-vx) * tFlight + i * 24f).coerceAtMost(bx + 120f)
        addProjectileSafe(
            Projectile(
                id = idSeq++,
                kind = if (parryable) ProjectileKind.BOSS_ORB_PARRY else ProjectileKind.BOSS_FIREBALL,
                x = spawnX,
                y = startY,
                vx = vx,
                vy = vy,
                radius = radius,
                life = 2.6f,
                tint = tint,
                parryType = parryType,
            ),
        )
    }

    private fun executeBossAttack(b: BossState) {
        val bx = b.x * WORLD_WIDTH - 45f
        val spd = difficulty.speedScale
        val accent = b.type.accentColor
        when (b.pendingAttack) {
            // REXO
            BossAttack.REXO_MAGMA_BALL -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx, 26f, -620f * spd, 0f, 20f, life = 3f, tint = accent))
            }
            BossAttack.REXO_TAIL_SHOCK -> {
                shakeIntensity = 11f
                obstacles.add(Obstacle(idSeq++, ObstacleKind.SHOCK_WAVE, bx, 0f, 54f, 54f))
            }
            BossAttack.REXO_CYAN_ORB -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 48f, -470f * spd, 0f, 25f, life = 4f, tint = ParryType.CYAN_COUNTER.color, parryType = ParryType.CYAN_COUNTER))
            }
            BossAttack.REXO_OPTIC_BEAM -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.LASER_GATE, bx + 20f, 50f, 118f, 38f))
            }

            // VELOCI_NINJA
            BossAttack.NINJA_SHURIKEN_FAN -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx, 24f, -650f * spd, 0f, 14f, life = 3f, tint = Color(0xFF2CE58B)))
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx + 40f, 118f, -620f * spd, -22f, 14f, life = 3f, tint = Color(0xFF2CE58B)))
            }
            BossAttack.NINJA_SHADOW_SLASH -> {
                shakeIntensity = 9f
                obstacles.add(Obstacle(idSeq++, ObstacleKind.SHOCK_WAVE, bx - 30f, 0f, 56f, 54f))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.LOW_PTERO, bx + 250f, 48f, 76f, 42f))
            }
            BossAttack.NINJA_SMOKE_LEAP -> {
                repeat(2) { i -> spawnTargetedAerialDrop(bx, i, 16f, Color(0xFF2CE58B)) }
            }
            BossAttack.NINJA_CYAN_KUNAI -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 50f, -590f * spd, 0f, 23f, life = 3.5f, tint = ParryType.CYAN_COUNTER.color, parryType = ParryType.CYAN_COUNTER))
            }

            // DILO_TOXIC
            BossAttack.DILO_VENOM_LOB -> {
                repeat(3) { i -> spawnTargetedAerialDrop(bx, i, 16f, Color(0xFF9BFF38)) }
            }
            BossAttack.DILO_SPIT_STREAM -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.SPIKE_ARCH, bx + 20f, 48f, 148f, 38f))
            }
            BossAttack.DILO_GOLD_BILE_ORB -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 50f, -500f * spd, 0f, 25f, life = 4f, tint = ParryType.GOLD_BURST.color, parryType = ParryType.GOLD_BURST))
            }
            BossAttack.DILO_TOXIC_WAVE -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.TAR_PIT, bx, 0f, 118f, 14f))
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx + 220f, 26f, -600f * spd, 0f, 18f, life = 3.5f, tint = Color(0xFF9BFF38)))
            }

            // TRICERA_BLITZ
            BossAttack.TRICERA_HORN_CHARGE -> {
                shakeIntensity = 12f
                obstacles.add(Obstacle(idSeq++, ObstacleKind.SHOCK_WAVE, bx, 0f, 58f, 56f))
            }
            BossAttack.TRICERA_BARREL_CATAPULT -> {
                shakeIntensity = 8f
                obstacles.add(Obstacle(idSeq++, ObstacleKind.BARREL_STACK, max(bx + 20f, dinoX + 580f), 0f, 74f, 148f, destructible = true))
            }
            BossAttack.TRICERA_QUAKE_STOMP -> {
                shakeIntensity = 11f
                obstacles.add(Obstacle(idSeq++, ObstacleKind.GROUND_CRACK, bx, 0f, 80f, 28f))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.CRACKED_ROCK, bx + 320f, 0f, 56f, 52f, destructible = true))
            }
            BossAttack.TRICERA_VIOLET_ORB -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 52f, -510f * spd, 0f, 25f, life = 4f, tint = ParryType.VIOLET_SHARD.color, parryType = ParryType.VIOLET_SHARD))
            }

            // PTERO_STORM
            BossAttack.PTERO_LIGHTNING_STRIKE -> {
                repeat(3) { i -> spawnTargetedAerialDrop(bx, i, 18f, Color(0xFF39F0FF)) }
            }
            BossAttack.PTERO_SONIC_SCREECH -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.LASER_GATE, bx + 10f, 50f, 118f, 38f))
            }
            BossAttack.PTERO_WING_GUST -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.LOW_PTERO, bx + 80f, 48f, 76f, 42f))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.HIGH_PTERO, bx + 360f, 165f, 72f, 40f))
            }
            BossAttack.PTERO_STORM_PARRY_ORB -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 48f, -530f * spd, 0f, 25f, life = 4f, tint = ParryType.CYAN_COUNTER.color, parryType = ParryType.CYAN_COUNTER))
            }

            // STEGO_PRISM
            BossAttack.STEGO_SOLAR_ARCH -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.LASER_GATE, bx + 15f, 50f, 128f, 38f))
            }
            BossAttack.STEGO_PLATE_VOLLEY -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx, 26f, -610f * spd, 0f, 16f, life = 3.2f, tint = Color(0xFFFF59D6)))
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx + 200f, 58f, -590f * spd, 0f, 16f, life = 3.5f, tint = Color(0xFFFF59D6)))
            }
            BossAttack.STEGO_GOLD_ORB -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 50f, -520f * spd, 0f, 25f, life = 4f, tint = ParryType.GOLD_BURST.color, parryType = ParryType.GOLD_BURST))
            }
            BossAttack.STEGO_SPIKE_LINE -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.CACTUS_SMALL, bx, 0f, 44f, 56f))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.CACTUS_TALL, bx + 340f, 0f, 48f, 80f))
            }

            // DRAKOBLOXXER
            BossAttack.DRAKO_BLOCK_BREATH -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx, 26f, -620f * spd, 0f, 20f, life = 3.2f, tint = Color(0xFFFFBE2E)))
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx + 320f, 28f, -600f * spd, 0f, 20f, life = 3.8f, tint = Color(0xFFFF4663)))
            }
            BossAttack.DRAKO_STUD_RAIN -> {
                repeat(3) { i -> spawnTargetedAerialDrop(bx, i, 19f, Color(0xFFFFBE2E)) }
            }
            BossAttack.DRAKO_GOLD_CORE_ORB -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 50f, -530f * spd, 0f, 25f, life = 4f, tint = ParryType.GOLD_BURST.color, parryType = ParryType.GOLD_BURST))
            }
            BossAttack.DRAKO_FLAME_SWEEP -> {
                shakeIntensity = 10f
                obstacles.add(Obstacle(idSeq++, ObstacleKind.FALLING_LOG, bx, 48f, 118f, 40f))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.SHOCK_WAVE, bx + 320f, 0f, 56f, 54f))
            }

            // MAMMOTH_COLOSSUS
            BossAttack.MAMMOTH_GLACIAL_SLAM -> {
                shakeIntensity = 14f
                obstacles.add(Obstacle(idSeq++, ObstacleKind.SHOCK_WAVE, bx, 0f, 58f, 56f))
            }
            BossAttack.MAMMOTH_ICE_PILLAR -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.BARREL_STACK, max(bx + 20f, dinoX + 580f), 0f, 76f, 148f, destructible = true))
            }
            BossAttack.MAMMOTH_BLIZZARD_GUST -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.STORM_ROCK, bx + 40f, 68f, 58f, 42f))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.LASER_GATE, bx + 280f, 50f, 112f, 38f))
            }
            BossAttack.MAMMOTH_VIOLET_ORB -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 52f, -500f * spd, 0f, 25f, life = 4f, tint = ParryType.VIOLET_SHARD.color, parryType = ParryType.VIOLET_SHARD))
            }

            // SPINO_LEVIATHAN
            BossAttack.SPINO_TIDAL_WAVE -> {
                shakeIntensity = 12f
                obstacles.add(Obstacle(idSeq++, ObstacleKind.SHOCK_WAVE, bx, 0f, 62f, 60f))
            }
            BossAttack.SPINO_SAIL_BOLTS -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx, 26f, -640f * spd, 0f, 16f, life = 3.2f, tint = Color(0xFF2CE6FF)))
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx + 180f, 92f, -620f * spd, -18f, 16f, life = 3.4f, tint = Color(0xFF2CE6FF)))
            }
            BossAttack.SPINO_ABYSS_ORB -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 50f, -540f * spd, 0f, 25f, life = 4f, tint = ParryType.CYAN_COUNTER.color, parryType = ParryType.CYAN_COUNTER))
            }
            BossAttack.SPINO_HYDRO_BEAM -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.LASER_GATE, bx + 15f, 50f, 128f, 38f))
            }

            // CARNO_INFERNO
            BossAttack.CARNO_BULL_RUSH -> {
                shakeIntensity = 13f
                obstacles.add(Obstacle(idSeq++, ObstacleKind.SHOCK_WAVE, bx, 0f, 58f, 56f))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.CRACKED_ROCK, bx + 320f, 0f, 56f, 52f, destructible = true))
            }
            BossAttack.CARNO_EMBER_VOLLEY -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx, 24f, -650f * spd, 0f, 18f, life = 3.2f, tint = Color(0xFFFF882B)))
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx + 260f, 24f, -650f * spd, 0f, 18f, life = 3.6f, tint = Color(0xFFFF4663)))
            }
            BossAttack.CARNO_CINDER_RAIN -> {
                repeat(3) { i -> spawnTargetedAerialDrop(bx, i, 19f, Color(0xFFFF882B)) }
            }
            BossAttack.CARNO_GOLD_ORB -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 50f, -550f * spd, 0f, 25f, life = 4f, tint = ParryType.GOLD_BURST.color, parryType = ParryType.GOLD_BURST))
            }

            // ANKYLO_FORTRESS
            BossAttack.ANKYLO_MACE_SLAM -> {
                shakeIntensity = 15f
                obstacles.add(Obstacle(idSeq++, ObstacleKind.GROUND_CRACK, bx, 0f, 82f, 30f))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.SHOCK_WAVE, bx + 300f, 0f, 56f, 56f))
            }
            BossAttack.ANKYLO_ARMOR_BOULDER -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx, 28f, -590f * spd, 0f, 22f, life = 3.5f, tint = Color(0xFFFFD84D)))
            }
            BossAttack.ANKYLO_SHELL_LASER -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.SPIKE_ARCH, bx + 15f, 48f, 160f, 38f))
            }
            BossAttack.ANKYLO_VIOLET_ORB -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 52f, -520f * spd, 0f, 25f, life = 4f, tint = ParryType.VIOLET_SHARD.color, parryType = ParryType.VIOLET_SHARD))
            }

            // MECHA_ASTEROID
            BossAttack.MECHA_ORBIT_BARRAGE -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 48f, -540f * spd, 0f, 24f, life = 4f, tint = ParryType.CYAN_COUNTER.color, parryType = ParryType.CYAN_COUNTER))
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_FIREBALL, bx + 220f, 24f, -640f * spd, 0f, 19f, life = 4f, tint = Color(0xFFB56BFF)))
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx + 440f, 52f, -540f * spd, 0f, 24f, life = 4.2f, tint = ParryType.VIOLET_SHARD.color, parryType = ParryType.VIOLET_SHARD))
            }
            BossAttack.MECHA_METEOR_SHOWER -> {
                repeat(3) { i -> spawnTargetedAerialDrop(bx, i, 22f, Color(0xFFFF6B2B)) }
            }
            BossAttack.MECHA_OMEGA_LASER -> {
                obstacles.add(Obstacle(idSeq++, ObstacleKind.LASER_GATE, bx + 10f, 50f, 134f, 38f))
            }
            BossAttack.MECHA_SUPERNOVA_RING -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.BOSS_ORB_PARRY, bx, 50f, -560f * spd, 0f, 26f, life = 4f, tint = ParryType.GOLD_BURST.color, parryType = ParryType.GOLD_BURST))
                obstacles.add(Obstacle(idSeq++, ObstacleKind.SHOCK_WAVE, bx + 280f, 0f, 58f, 58f))
            }

            BossAttack.NONE -> Unit
        }
        b.pendingAttack = BossAttack.NONE
    }

    private fun damageBoss(amount: Float, label: String? = null) {
        val b = boss ?: return
        if (b.isDying) return
        val hunterMult = 1f + cardCount(CardId.BOSS_HUNTER) * 0.22f +
            (if (activeRelic == RelicId.HUNTER_FANG) 0.40f else 0f) +
            (if (activeRelic == RelicId.FROST_STAR) 0.30f else 0f)
        val dinoBossMult = when (skin.id) {
            DinoSkinId.GIGA -> 1.25f
            DinoSkinId.DRAKOBLOXXER -> 1.20f
            DinoSkinId.THERI_CLAW -> 1.15f
            else -> 1f
        }
        var dmg = (if (b.staggerTimer > 0f) amount * 1.45f else amount) * hunterMult * dinoBossMult
        val critLevel = cardCount(CardId.DOUBLE_CRIT)
        val isCrit = critLevel > 0 && Random.nextFloat() < (0.25f * critLevel).coerceAtMost(0.65f)
        if (isCrit) {
            dmg *= 2f
            sound.playCrit()
        } else {
            sound.playBossHit()
        }
        b.hp -= dmg
        b.hitFlash = 1f
        val bx = b.x * WORLD_WIDTH
        burstParticles(bx - 10f, b.y + 80f, if (isCrit) 12 else 7, if (isCrit) Color(0xFFFFD84D) else b.type.accentColor, 260f)
        when {
            isCrit -> spawnFloatingText(bx - 24f, b.y + 165f, "CRÍTICO! -${dmg.toInt()}", Color(0xFFFFD84D), 1.32f)
            label != null -> spawnFloatingText(bx - 20f, b.y + 155f, "$label -${dmg.toInt()}", Color(0xFFFFD15C), 1.15f)
        }
        if (b.hp <= 0f) startBossDeath(b)
    }

    private fun startBossDeath(b: BossState) {
        if (b.isDying) return
        b.hp = 0f
        b.isDying = true
        b.deathProgress = 0f
        b.telegraphTimer = 0f
        b.pendingAttack = BossAttack.NONE
        bossDeathTimer = 2.1f
        bossDeathBurstAccum = 0.2f
        bossDefeatedBannerTimer = 2.2f
        invulnTimer = max(invulnTimer, 3.0f)
        obstacles.forEach { it.dead = true }
        projectiles.forEach { it.dead = true }
        obstacles.clear()
        projectiles.clear()
        hitstopTimer = 0.08f
        shakeIntensity = 22f
        screenFlashAlpha = 0.55f
        screenFlashColor = Color(0xFFFFD15C)
        sound.playBossDefeat()
        val bx = b.x * WORLD_WIDTH
        burstParticles(bx, b.y + 90f, 28, Color(0xFFFFB830), 500f)
        addShockwaveSafe(Shockwave(bx, b.y + 90f, 20f, 380f, Color(0xFFFFD15C), 0.55f, 0.55f))
        spawnFloatingText(bx - 30f, b.y + 165f, "DERROTADO!", Color(0xFFFFD15C), 1.45f)
    }

    private fun onBossDefeated(b: BossState) {
        val bx = b.x * WORLD_WIDTH
        boss = null
        bossesDefeated += 1
        bossKillsThisRun[b.type] = (bossKillsThisRun[b.type] ?: 0) + 1
        lastBossEndDistance = distanceFloat
        if (mode == GameMode.BOSS_GAUNTLET) {
            nextBossDistance = distanceFloat + 28f
            nextEventDistance = Float.MAX_VALUE
        } else {
            nextBossDistance = distanceFloat + 285f
            nextEventDistance = distanceFloat + 115f
        }
        bossDefeatedBannerTimer = 2.2f
        hitstopTimer = 0.08f
        shakeIntensity = 22f
        screenFlashAlpha = 0.55f
        screenFlashColor = Color(0xFFFFD15C)
        sound.playBossDefeat()

        burstParticles(bx, b.y + 90f, 34, Color(0xFFFFB830), 520f)
        addShockwaveSafe(Shockwave(bx, b.y + 90f, 20f, 380f, Color(0xFFFFD15C), 0.55f, 0.55f))

        val hunterBonus = cardCount(CardId.BOSS_HUNTER) * 20
        val vampireStacks = cardCount(CardId.VAMPIRE_FANG)
        var vampAmber = 0
        if (vampireStacks > 0) {
            repeat(vampireStacks) {
                if (hearts < maxHearts) hearts++ else vampAmber += 25
            }
        }
        val bossAmber = (35 + bossesDefeated * 18) + hunterBonus + vampAmber + (if (skin.id == DinoSkinId.REXI) 12 else 0)
        addAmberValue(bossAmber)
        scoreFloat += 1500f * bossesDefeated * difficulty.scoreMultiplier
        addFury(if (skin.id == DinoSkinId.REXI) 52f else 40f)
        if (mode == GameMode.CHRISTMAS_BLITZ || ChristmasEvent.isActive()) {
            val bonusStars = if (skin.id == DinoSkinId.RENO_CERATOPS || activeRelic == RelicId.SLED_BELL_CORE) 2 else 1
            christmasStarsEarned += bonusStars
        }
        obstacles.forEach { it.dead = true }
        projectiles.forEach { it.dead = true }
        obstacles.clear()
        projectiles.clear()

        if (mode == GameMode.CHRISTMAS_BLITZ) {
            biome = Biome.CHRISTMAS_SNOW
        } else if (mode == GameMode.FUTURE_3042) {
            biome = Biome.FUTURE_NEON
        } else {
            val normalBiomes = listOf(Biome.FOREST, Biome.DESERT, Biome.QUAKE, Biome.JUNGLE, Biome.VOLCANO, Biome.GLACIER, Biome.COSMIC)
            biome = normalBiomes[bossesDefeated % normalBiomes.size]
        }
        val vampTag = if (vampireStacks > 0 && vampAmber == 0) " • +$vampireStacks❤" else ""
        spawnFloatingText(dinoX + 60f, 175f, "+$bossAmber ÂMBAR$vampTag • ${biome.label}", Color(0xFFFFC93C), 1.2f)
        triggerCardDraft()
    }

    private fun triggerCardDraft() {
        val pool = GameCatalog.cards.filter { def ->
            (activeCards[def.id] ?: 0) < def.maxStacks &&
                (!def.secretFromDig || def.id in saveSnapshot.discoveredCards)
        }.ifEmpty { GameCatalog.cards.filter { !it.secretFromDig || it.id in saveSnapshot.discoveredCards } }
        val picks = mutableListOf<CardDef>()
        val candidates = pool.toMutableList()
        repeat(3) {
            if (candidates.isEmpty()) return@repeat
            val chosen = weightedPick(candidates)
            picks.add(chosen)
            candidates.remove(chosen)
        }
        draftOptions = picks
        phase = GamePhase.DRAFT
        duckHeld = false
        emitHud(force = true)
    }

    private fun weightedPick(candidates: List<CardDef>): CardDef {
        val total = candidates.sumOf { it.rarity.weight }
        if (total <= 0) return candidates.first()
        var r = Random.nextInt(total)
        for (c in candidates) {
            r -= c.rarity.weight
            if (r < 0) return c
        }
        return candidates.first()
    }

    private fun updateObstacles(dt: Float, effSpeed: Float) {
        val dinoBox = currentDinoBox()

        val isAnkyloLowGlobal = mode != GameMode.CLASSIC && skin.id == DinoSkinId.ANKYLO_IRON
        // First detect if player is safely sheltered beneath any SHELTER_ARCH while ducking (or Ankylo low profile)!
        isSheltered = false
        obstacles.forEach { obs ->
            if (!obs.dead && obs.kind == ObstacleKind.SHELTER_ARCH) {
                val under = dinoBox.right > obs.x + 10f && dinoBox.left < obs.x + obs.width - 10f
                if (under && (isDucking || (isAnkyloLowGlobal && dinoY <= 8f))) {
                    isSheltered = true
                    if (cardCount(CardId.SHELTER_BUNKER) > 0) addFury(18f * dt)
                }
            }
        }

        obsScratch.clear()
        obsScratch.addAll(obstacles)
        for (idx in obsScratch.indices) {
            val obs = obsScratch[idx]
            if (phase != GamePhase.PLAYING) break
            if (obs.dead) continue

            if (obs.kind == ObstacleKind.STORM_ROCK) {
                // Fast horizontal sandstone gust during Tempestade de Pedras (even while player waits inside shelter!)
                obs.x -= max(effSpeed, currentSpeed) * 1.24f * dt
                // Safe shatter if hits a shelter roof while player is crouched beneath!
                val hitsShelterRoof = obstacles.any { sh ->
                    !sh.dead && sh.kind == ObstacleKind.SHELTER_ARCH &&
                        obs.x < sh.x + sh.width && obs.x + obs.width > sh.x &&
                        obs.y < 118f
                }
                if (hitsShelterRoof && isSheltered && obs.x < dinoX + 110f) {
                    obs.dead = true
                    shakeIntensity = 6f
                    burstParticles(obs.x + obs.width / 2f, obs.y + 16f, 14, Color(0xFFFFCE73), 300f)
                    addCombo(2, 3.2f)
                    addAmberValue(5)
                    addFury(16f)
                    sound.playParry()
                    spawnFloatingText(dinoX + 20f, 122f, "PROTEGIDO! +5", Color(0xFF2CE58B), 1.18f)
                    if (tutorialStep == TutorialStep.SHELTER) {
                        tutorialStep = TutorialStep.DONE
                        tutorialDoneTimer = 1.6f
                        sound.playBossDefeat()
                    }
                    continue
                }
            } else {
                val speedMult = when (obs.kind) {
                    ObstacleKind.LOW_PTERO -> 1.12f
                    ObstacleKind.SHOCK_WAVE -> 1.22f
                    else -> 1.0f
                }
                obs.x -= effSpeed * speedMult * dt
            }

            if (obs.x + obs.width < -140f) {
                obs.dead = true
                continue
            }

            val isAnkyloLow = mode != GameMode.CLASSIC && skin.id == DinoSkinId.ANKYLO_IRON
            // Special non-damaging world objects
            if (obs.kind == ObstacleKind.SHELTER_ARCH) {
                // Only hurt if standing tall and hitting the roof edge (Anquilo is low enough to walk straight under!)
                if (!isDucking && !isAnkyloLow && dinoBox.overlaps(Box4(obs.x + 8f, 56f, obs.x + obs.width - 8f, 96f))) {
                    if (tutorialStep == TutorialStep.NONE && invulnTimer <= 0f && dashTimer <= 0f) {
                        dinoVy = -180f
                        spawnFloatingText(dinoX, dinoY + 90f, "ABAIXA ↓!", Color(0xFFFFB830), 1.0f)
                    }
                }
                continue
            }

            if (obs.kind == ObstacleKind.BOUNCY_MUSHROOM) {
                if (dinoBox.overlaps(Box4(obs.x + 4f, 0f, obs.x + obs.width - 4f, obs.height))) {
                    dinoVy = JUMP_VEL * (1.28f + cardCount(CardId.BOUNCE_MASTERY) * 0.12f)
                    jumpsUsed = 0
                    isSlamming = false
                    squashX = 0.7f
                    squashY = 1.38f
                    sound.playJump(doubleJump = true)
                    addShockwaveSafe(Shockwave(obs.x + obs.width / 2f, 20f, 10f, 140f, Color(0xFF2CE58B), 0.35f, 0.35f))
                    spawnFloatingText(obs.x, 96f, "BOING!", Color(0xFF2CE58B), 1.2f)
                    if (cardCount(CardId.BOUNCE_MASTERY) > 0) {
                        for (otherIdx in obstacles.indices) {
                            val other = obstacles[otherIdx]
                            if (!other.dead && other.destructible && other.kind != ObstacleKind.TREE_TRUNK && other.kind != ObstacleKind.BARREL_STACK && abs(other.x - obs.x) < 260f) {
                                onObstacleSmashed(other)
                            }
                        }
                    }
                }
                continue
            }

            if (obs.kind == ObstacleKind.TAR_PIT) {
                if (dinoY <= 6f && dinoBox.overlaps(Box4(obs.x + 6f, 0f, obs.x + obs.width - 6f, 16f))) {
                    tarSlowTimer = 0.45f
                }
                continue
            }

            // Guarantee Dash readiness when a giant wall is approaching (for non-Tricera dinos)
            val isTriceraAutoSmash = mode != GameMode.CLASSIC && skin.id == DinoSkinId.TRICERA_STEEL
            if (!isTriceraAutoSmash && mode != GameMode.CLASSIC && obs.kind == ObstacleKind.TREE_TRUNK &&
                obs.x > dinoX && obs.x < dinoX + currentSpeed * 0.55f && dashCooldownTimer > 0f
            ) {
                dashCooldownTimer = 0f
            }

            // Standard collision check
            val obsBox = Box4(obs.x + 8f, obs.y + 4f, obs.x + obs.width - 8f, obs.y + obs.height - 6f)
            val isOverhangingHazard = obs.kind == ObstacleKind.FALLING_LOG || obs.kind == ObstacleKind.SPIKE_ARCH ||
                obs.kind == ObstacleKind.LOW_PTERO || obs.kind == ObstacleKind.LASER_GATE
            if (obsBox.overlaps(dinoBox)) {
                if (isSheltered && obs.kind == ObstacleKind.STORM_ROCK) continue
                // Anquilo-Clava passes safely underneath overhanging obstacles without needing to crouch!
                if (isAnkyloLow && isOverhangingHazard && dinoY <= 8f) {
                    if (!obs.passed) {
                        obs.passed = true
                        runDucks++
                        addCombo(1, 2.8f)
                        addFury(9f)
                        sound.playNearMiss()
                        spawnFloatingText(dinoX + 8f, dinoY + 72f, "BAIXINHO!", Color(0xFFFFB830), 0.98f)
                    }
                    continue
                }
                val isWallOrStack = obs.kind == ObstacleKind.TREE_TRUNK || obs.kind == ObstacleKind.BARREL_STACK
                val triceraHornBreak = isTriceraAutoSmash && (isWallOrStack || obs.kind == ObstacleKind.CRACKED_ROCK)
                if (triceraHornBreak) {
                    onObstacleSmashed(obs)
                    spawnFloatingText(obs.x + obs.width * 0.3f, (obs.y + min(obs.height, 120f)) + 38f, "CHIFRADA!", Color(0xFF4F8BFF), 1.15f)
                    hitstopTimer = 0.03f
                    shakeIntensity = 9f
                } else if (dashTimer > 0f || echoTimer > 0f || isOverdrive || (isSlamming && obs.destructible && !isWallOrStack)) {
                    onObstacleSmashed(obs)
                    hitstopTimer = 0.03f
                    shakeIntensity = 8f
                    if (tutorialStep == TutorialStep.DASH && obs.kind == ObstacleKind.TREE_TRUNK) {
                        tutorialStep = TutorialStep.SHELTER
                        obstacles.forEach { it.dead = true }
                        obstacles.clear()
                        tutorialTimer = 0.45f
                        sound.playCardPick()
                    }
                } else if (ghostTimer > 0f) {
                    if (!obs.passed) {
                        obs.passed = true
                        addCombo(1, 2.5f)
                        spawnFloatingText(dinoX, dinoY + 84f, "FASE!", Color(0xFFB56BFF), 0.95f)
                    }
                } else if (tutorialStep != TutorialStep.NONE) {
                    // Safe bounce-back in tutorial (never die!)
                    obs.dead = true
                    if (obs.kind == ObstacleKind.TREE_TRUNK) dashCooldownTimer = 0f
                    spawnFloatingText(dinoX, dinoY + 95f, "TENTE DE NOVO!", Color(0xFFFFB830), 1.05f)
                } else if (invulnTimer <= 0f) {
                    obs.dead = true
                    takeDamage()
                }
            } else if (!obs.passed && obs.x + obs.width < dinoBox.left) {
                obs.passed = true
                // Advance tutorial smoothly when obstacle passed cleanly!
                if (tutorialStep == TutorialStep.JUMP && obs.kind == ObstacleKind.CACTUS_SMALL) {
                    tutorialStep = TutorialStep.DUCK
                    tutorialTimer = 0.4f
                    sound.playCardPick()
                } else if (tutorialStep == TutorialStep.DUCK && obs.kind == ObstacleKind.FALLING_LOG && isDucking) {
                    tutorialStep = TutorialStep.DASH
                    tutorialTimer = 0.4f
                    sound.playCardPick()
                } else if (tutorialStep == TutorialStep.SHELTER && obs.kind == ObstacleKind.STORM_ROCK && isSheltered) {
                    tutorialStep = TutorialStep.DONE
                    tutorialDoneTimer = 1.6f
                    sound.playBossDefeat()
                }

                val isDuckHazard = isOverhangingHazard
                val agileBonus = cardCount(CardId.AGILE_DUCK)
                if (isDuckHazard && (isDucking || (isAnkyloLow && dinoY <= 8f))) {
                    runDucks++
                    addCombo(2, 3.2f)
                    addFury(11f + agileBonus * 3.5f)
                    sound.playNearMiss()
                    spawnFloatingText(dinoX + 10f, dinoY + 72f, "ESQUIVA! +2", Color(0xFFF2F2F0), 1.0f)
                } else if (obs.kind == ObstacleKind.GROUND_CRACK && cardCount(CardId.QUAKE_ABSORBER) > 0) {
                    addFury(14f)
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 50f, dinoY + 35f, 920f, 0f, 14f, 16f, life = 1.4f))
                } else {
                    val gap = abs(dinoBox.bottom - obsBox.top)
                    if (gap < 76f + agileBonus * 14f) {
                        runNearMisses++
                        addCombo(1, 2.8f)
                        addFury(8f + agileBonus * 2.5f)
                        sound.playNearMiss()
                        spawnFloatingText(dinoX + 12f, dinoY + 90f, "RASPÃO!", Color(0xFF2CE6FF), 0.98f)
                    }
                }
                val fossilEcho = cardCount(CardId.FOSSIL_ECHO)
                if (fossilEcho > 0 && tutorialStep == TutorialStep.NONE) {
                    addAmberValue(3 * fossilEcho)
                    spawnFloatingText(dinoX + 20f, dinoY + 110f, "+${3 * fossilEcho} ECO", Color(0xFFFFC93C), 0.9f)
                }
            }
        }
        obstacles.removeAll { it.dead }
    }

    private fun updateProjectiles(dt: Float) {
        val dinoBox = currentDinoBox()
        projScratch.clear()
        projScratch.addAll(projectiles)
        obsScratch.clear()
        obsScratch.addAll(obstacles)
        for (i in projScratch.indices) {
            val p = projScratch[i]
            if (phase != GamePhase.PLAYING) break
            p.life -= dt
            if (p.dead || p.life <= 0f) {
                p.dead = true
                continue
            }

            if (p.kind == ProjectileKind.PLAYER_COMET && boss != null) {
                val b = boss!!
                val tx = b.x * WORLD_WIDTH
                val ty = b.y + 80f
                val dx = tx - p.x
                val dy = ty - p.y
                val len = max(1f, sqrt(dx * dx + dy * dy))
                p.vx += (dx / len * 1100f - p.vx) * min(1f, dt * 6f)
                p.vy += (dy / len * 1100f - p.vy) * min(1f, dt * 6f)
            }

            p.x += p.vx * dt
            p.y += p.vy * dt

            if (p.x < -120f || p.x > WORLD_WIDTH + 180f) {
                p.dead = true
                continue
            }

            when (p.kind) {
                ProjectileKind.BOSS_ORB_PARRY -> {
                    val pBox = Box4(p.x - p.radius, p.y - p.radius, p.x + p.radius, p.y + p.radius)
                    if (pBox.overlaps(dinoBox)) {
                        if (dashTimer > 0f || isOverdrive || isSlamming || dinoVy > 80f) reflectOrb(p)
                        else if (ghostTimer <= 0f && invulnTimer <= 0f) {
                            p.dead = true
                            takeDamage()
                        }
                    }
                }
                ProjectileKind.BOSS_FIREBALL -> {
                    val pBox = Box4(p.x - p.radius + 5f, p.y - p.radius + 5f, p.x + p.radius - 5f, p.y + p.radius - 5f)
                    if (pBox.overlaps(dinoBox)) {
                        if (dashTimer > 0f || isOverdrive || ghostTimer > 0f) {
                            p.dead = true
                            burstParticles(p.x, p.y, 10, Color(0xFFFF6B2B), 240f)
                        } else if (invulnTimer <= 0f) {
                            p.dead = true
                            takeDamage()
                        }
                    }
                }
                ProjectileKind.PLAYER_BOLT, ProjectileKind.PLAYER_COMET, ProjectileKind.FIRE_EMBER -> {
                    for (j in obsScratch.indices) {
                        val obs = obsScratch[j]
                        // Projectiles can break CRACKED_ROCK, NEVER giant biome walls or BARREL_STACK!
                        if (!obs.dead && obs.destructible && obs.kind != ObstacleKind.TREE_TRUNK && obs.kind != ObstacleKind.BARREL_STACK &&
                            p.x + p.radius > obs.x && p.x - p.radius < obs.x + obs.width &&
                            p.y + p.radius > obs.y && p.y - p.radius < obs.y + obs.height
                        ) {
                            onObstacleSmashed(obs)
                        }
                    }
                    boss?.let { b ->
                        val bx = b.x * WORLD_WIDTH
                        val bBox = Box4(bx - 75f, b.y, bx + 95f, b.y + 175f)
                        if (p.x + p.radius > bBox.left && p.x - p.radius < bBox.right &&
                            p.y + p.radius > bBox.bottom && p.y - p.radius < bBox.top
                        ) {
                            p.dead = true
                            damageBoss(p.damage, if (p.kind == ProjectileKind.PLAYER_COMET) "COMETA!" else null)
                        }
                    }
                }
            }
        }
        projectiles.removeAll { it.dead || it.life <= 0f }
    }

    private fun reflectOrb(p: Projectile) {
        val parryBonus = cardCount(CardId.EXPLOSIVE_PARRY)
        val pType = p.parryType
        p.dead = true
        runParries++
        addCombo(3, 3.8f)
        val extraFury = if (pType == ParryType.GOLD_BURST) 28f else 18f
        addFury(extraFury + parryBonus * 14f)
        hitstopTimer = 0.055f
        shakeIntensity = 12f
        sound.playParry()
        addShockwaveSafe(Shockwave(p.x, p.y, 10f, 145f, pType.color, 0.34f, 0.34f))
        burstParticles(p.x, p.y, 14, pType.color, 340f)
        spawnFloatingText(p.x, p.y + 42f, "${pType.label}!!", pType.color, 1.35f)

        val b = boss
        val targetVy = if (b != null) (b.y + 90f - p.y) * 1.4f else 0f
        val baseDmg = when (pType) {
            ParryType.CYAN_COUNTER -> 28f
            ParryType.GOLD_BURST -> 24f
            ParryType.VIOLET_SHARD -> 18f
        }
        val dmg = (baseDmg + parryBonus * 16f) * damageMultiplier()
        addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, p.x + 12f, p.y, 1080f, targetVy, 24f, dmg, life = 1.8f, tint = pType.color))

        when (pType) {
            ParryType.CYAN_COUNTER -> {
                if (b != null) b.staggerTimer = max(b.staggerTimer, 0.72f)
            }
            ParryType.GOLD_BURST -> {
                addAmberValue(8)
                obstacles.forEach { if (!it.dead && it.kind != ObstacleKind.SHELTER_ARCH && abs(it.x - p.x) < 220f) onObstacleSmashed(it) }
            }
            ParryType.VIOLET_SHARD -> {
                dashCooldownTimer *= 0.45f
                repeat(2) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, p.x + 10f, p.y + (i - 0.5f) * 44f, 1060f, (i - 0.5f) * 140f, 15f, dmg * 0.55f, life = 1.6f, tint = pType.color))
                }
            }
        }

        if (skin.id == DinoSkinId.KENTO) {
            // Kento passive counter-spikes
            addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 50f, dinoY + 42f, 1020f, 45f, 14f, 14f * damageMultiplier(), life = 1.5f, tint = Color(0xFFFFB830)))
        }

        if (cardCount(CardId.STORM_PARRY) > 0) {
            dashCooldownTimer = 0f
            repeat(2) { i ->
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, p.x + 10f, p.y + (i - 0.5f) * 44f, 1040f, 0f, 16f, dmg * 0.6f, life = 1.6f))
            }
        }
        if (b != null && parryBonus > 0) b.staggerTimer = max(b.staggerTimer, 0.65f)
    }

    private fun updatePickups(dt: Float, effSpeed: Float) {
        val magnetLvl = (saveSnapshot.upgradeLevels[UpgradeId.MAGNET_CORE] ?: 0) + cardCount(CardId.AMBER_MAGNET) * 2
        val magnetRadius = (if (isOverdrive) 340f else 115f) + magnetLvl * 48f
        val dinoCenterX = dinoX + 26f
        val dinoCenterY = dinoY + (if (isDucking) 20f else 36f)

        pickupScratch.clear()
        pickupScratch.addAll(pickups)
        for (idx in pickupScratch.indices) {
            val pk = pickupScratch[idx]
            if (phase != GamePhase.PLAYING) break
            if (pk.collected) continue
            pk.bobPhase += dt * 4f
            val dx = dinoCenterX - pk.x
            val dy = dinoCenterY - pk.y
            val dist = sqrt(dx * dx + dy * dy)
            if (dist < magnetRadius) {
                val pull = 840f
                pk.x += (dx / max(1f, dist)) * pull * dt
                pk.y += (dy / max(1f, dist)) * pull * dt
            } else {
                pk.x -= effSpeed * dt
            }

            if (pk.x < -80f) {
                pk.collected = true
                continue
            }

            if (dist < 44f) {
                pk.collected = true
                when (pk.kind) {
                    PickupKind.HEART -> {
                        if (hearts < maxHearts) {
                            hearts++
                            spawnFloatingText(pk.x, pk.y + 30f, "+1 VIDA", Color(0xFFFF4663), 1.15f)
                        } else {
                            addAmberValue(8)
                            spawnFloatingText(pk.x, pk.y + 30f, "+8 ÂMBAR", Color(0xFFFFC93C), 1.0f)
                        }
                        sound.playAmber(10)
                    }
                    PickupKind.CHRISTMAS_STAR -> {
                        christmasStarsEarned += pk.value
                        addAmberValue(pk.value * 4)
                        addFury(10f)
                        sound.playAchievement()
                        burstParticles(pk.x, pk.y, 10, Color(0xFFFFE56B), 240f)
                        spawnFloatingText(pk.x, pk.y + 34f, "+${pk.value} ★ NATAL", Color(0xFFFFE56B), 1.15f)
                    }
                    else -> {
                        addAmberValue(pk.value)
                        addCombo(0, 2.2f)
                        addFury(if (pk.kind == PickupKind.BIG_AMBER) 7f else 3f)
                        sound.playAmber(combo)
                        burstParticles(pk.x, pk.y, 5, Color(0xFFFFB830), 170f)
                    }
                }
            }
        }
        pickups.removeAll { it.collected }
    }

    private fun takeDamage() {
        if (shieldReady) {
            shieldReady = false
            shieldRechargeTimer = 0f
            invulnTimer = 1.15f + cardCount(CardId.IRON_SCALES) * 0.45f
            hitstopTimer = 0.06f
            shakeIntensity = 14f
            screenFlashAlpha = 0.38f
            screenFlashColor = Color(0xFF2CE6FF)
            sound.playShieldBreak()
            addShockwaveSafe(Shockwave(dinoX + 25f, dinoY + 35f, 12f, 180f, Color(0xFF2CE6FF), 0.35f, 0.35f))
            spawnFloatingText(dinoX, dinoY + 95f, "ESCUDO QUEBROU!", Color(0xFF2CE6FF), 1.15f)
            if (skin.id == DinoSkinId.KENTO) {
                repeat(2) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 46f, dinoY + 26f + i * 24f, 1040f, 0f, 14f, 16f * damageMultiplier(), life = 1.4f, tint = Color(0xFFFFB830)))
                }
            }
            return
        }

        hearts -= 1
        combo = 0
        hitstopTimer = 0.08f
        shakeIntensity = 20f
        screenFlashAlpha = 0.45f
        screenFlashColor = Color(0xFFFF4663)
        invulnTimer = 1.4f + cardCount(CardId.IRON_SCALES) * 0.6f
        sound.playHit()
        burstParticles(dinoX + 24f, dinoY + 35f, 18, Color(0xFFFF4663), 320f)

        if (hearts <= 0) {
            if (cardCount(CardId.PHOENIX_REVIVE) > 0 && !phoenixUsed) {
                phoenixUsed = true
                hearts = min(maxHearts, 2)
                shieldReady = true
                invulnTimer = 3.0f
                obstacles.forEach { it.dead = true }
                projectiles.forEach { it.dead = true }
                obstacles.clear()
                projectiles.clear()
                screenFlashAlpha = 0.65f
                screenFlashColor = Color(0xFFFF8C2B)
                addShockwaveSafe(Shockwave(dinoX + 25f, dinoY + 40f, 20f, 480f, Color(0xFFFFB830), 0.5f, 0.5f))
                spawnFloatingText(dinoX + 20f, dinoY + 120f, "FÊNIX RENASCEU!", Color(0xFFFFC93C), 1.35f)
                sound.playOverdrive()
                return
            }
            triggerGameOver()
        }
    }

    private fun triggerGameOver() {
        phase = GamePhase.GAME_OVER
        duckHeld = false
        sound.playGameOver()
        if (!runFinalized) {
            runFinalized = true
            onRunFinished(buildHudSnapshot(), discoveredThisRun.toSet())
        }
        emitHud(force = true)
    }

    private fun addAmberValue(base: Int) {
        val cardMult = 1f + cardCount(CardId.GOLDEN_AMBER) * 0.35f
        val greedMult = if (cardCount(CardId.GREED_ECLIPSE) > 0) 2f else 1f
        val eclipseMult = if (activeEvent == WorldEventType.INK_ECLIPSE) 2f else 1f
        val modeAmberMult = when (mode) {
            GameMode.ONE_HIT_DASH -> 2f
            GameMode.AMBER_RUSH -> 0.6f
            else -> 1f
        }
        val masteryMult = 1f + (masteredPerk?.amberBonus ?: 0f)
        val relicAmberMult = when (activeRelic) {
            RelicId.AMBER_HEART -> 1.20f
            RelicId.SLED_BELL_CORE -> 1.35f
            else -> 1f
        }
        val upgradeMult = 1f + (saveSnapshot.upgradeLevels[UpgradeId.AMBER_FORTUNE] ?: 0) * 0.20f
        val gain = max(1, (base * difficulty.amberMultiplier * (1f + skin.amberBonus) * cardMult * greedMult * eclipseMult * modeAmberMult * masteryMult * relicAmberMult * upgradeMult).toInt())
        amberEarned += gain
        scoreFloat += gain * 15f
    }

    private fun addCombo(delta: Int, refreshSeconds: Float) {
        combo += delta
        if (combo > maxCombo) maxCombo = combo
        val relicComboBonus = if (activeRelic == RelicId.CHRONO_COMPASS) 2.0f else 0f
        comboDecayTimer = max(comboDecayTimer, refreshSeconds + relicComboBonus)
    }

    private fun addFury(base: Float) {
        if (isOverdrive) return
        val frenzyMult = if (combo >= 10 && cardCount(CardId.COMBO_FRENZY) > 0) 0.20f * cardCount(CardId.COMBO_FRENZY) else 0f
        val relicFuryMult = if (activeRelic == RelicId.HUNTER_FANG) 0.30f else 0f
        val dinoFuryMult = if (skin.id == DinoSkinId.DIMETRO) 0.22f else 0f
        val mult = 1f + cardCount(CardId.ETERNAL_FURY) * 0.25f + (saveSnapshot.upgradeLevels[UpgradeId.FURY_IGNITION] ?: 0) * 0.16f + frenzyMult + relicFuryMult + dinoFuryMult
        fury = (fury + base * mult).coerceAtMost(100f)
        if (fury >= 100f) activateOverdrive()
    }

    private fun activateOverdrive() {
        val ability = DinoAbilities.get(skin.id)
        isOverdrive = true
        overdriveTimer = overdriveDuration()
        activeFuryTitle = ability.furyTitle
        fury = 100f
        screenFlashAlpha = 0.38f
        screenFlashColor = skin.accent
        shakeIntensity = 13f
        sound.playOverdrive()
        addShockwaveSafe(Shockwave(dinoX + 25f, dinoY + 40f, 12f, 280f, skin.accent, 0.4f, 0.4f))
        spawnFloatingText(dinoX + 10f, dinoY + 118f, "${ability.furyTitle.uppercase()}!", skin.accent, 1.35f)

        // Unique 100% Fury Skill per Dinosaur
        when (skin.id) {
            DinoSkinId.REXI -> {
                projectiles.filter { it.kind == ProjectileKind.BOSS_FIREBALL }.forEach { it.dead = true }
                repeat(3) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 54f, dinoY + 28f + i * 24f, 1020f, (i - 1) * 40f, 18f, 16f * damageMultiplier(), life = 1.6f, tint = Color(0xFFFFD84D)))
                }
            }
            DinoSkinId.DRAKOBLOXXER -> {
                repeat(5) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 54f, dinoY + 34f, 960f, (i - 2) * 90f, 15f, 11f * damageMultiplier(), life = 1.6f, tint = Color(0xFFFF4663)))
                }
            }
            DinoSkinId.VELOCE -> {
                dashCooldownTimer = 0f
                repeat(2) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 52f, dinoY + 26f + i * 28f, 1120f, 0f, 15f, 15f * damageMultiplier(), life = 1.5f, tint = Color(0xFF2CE6FF)))
                }
            }
            DinoSkinId.TRICERA_STEEL -> {
                shieldReady = true
                obstacles.forEach { if (!it.dead && it.kind != ObstacleKind.SHELTER_ARCH && it.x > dinoX) onObstacleSmashed(it) }
            }
            DinoSkinId.BRACHI -> {
                if (hearts < maxHearts) {
                    hearts++
                    spawnFloatingText(dinoX, dinoY + 145f, "+1 VIDA!", Color(0xFF2CE58B), 1.2f)
                } else {
                    addAmberValue(25)
                    spawnFloatingText(dinoX, dinoY + 145f, "+25 ÂMBAR!", Color(0xFFFFC93C), 1.2f)
                }
                shieldReady = true
            }
            DinoSkinId.STEGO_SOLAR -> {
                repeat(4) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.FIRE_EMBER, dinoX + 40f + i * 16f, dinoY + 55f + i * 18f, 920f, (i - 1.5f) * 70f, 16f, 14f * damageMultiplier(), life = 1.7f, tint = Color(0xFFFF8C2B)))
                }
            }
            DinoSkinId.SPINO_THUNDER -> {
                spinoAutoParryTimer = 6.0f
                addShockwaveSafe(Shockwave(dinoX + 25f, dinoY + 40f, 20f, 360f, Color(0xFF39F0FF), 0.45f, 0.45f))
            }
            DinoSkinId.ANKYLO_IRON -> {
                shieldReady = true
                addShockwaveSafe(Shockwave(dinoX + 35f, dinoY + 30f, 20f, 380f, Color(0xFFFFB830), 0.45f, 0.45f))
                boss?.let { damageBoss(32f * damageMultiplier(), "MARRETA!") }
            }
            DinoSkinId.PARA_ECHO -> {
                repeat(8) { i ->
                    addPickupSafe(Pickup(idSeq++, PickupKind.BIG_AMBER, dinoX + 220f + i * 62f, 52f + (i % 3) * 44f, 3, bobPhase = i * 0.4f))
                }
            }
            DinoSkinId.CARNO_BLAZE -> {
                addCombo(4, 4.0f)
                repeat(4) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.FIRE_EMBER, dinoX + 55f + i * 28f, dinoY + 32f, 1020f, 0f, 18f, 13f * damageMultiplier(), life = 1.6f, tint = Color(0xFFFF6B2B)))
                }
            }
            DinoSkinId.THERI_CLAW -> {
                repeat(4) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 58f, dinoY + 24f + i * 16f, 1060f, (i - 1.5f) * 65f, 17f, 14f * damageMultiplier(), life = 1.6f, tint = Color(0xFFFF4663)))
                }
            }
            DinoSkinId.PACHY_RAM -> {
                addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 54f, dinoY + 40f, 1000f, 0f, 26f, 34f * damageMultiplier(), life = 1.7f, tint = Color(0xFF2CE6FF)))
            }
            DinoSkinId.ASTRO -> {
                repeat(3) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_COMET, WORLD_WIDTH * (0.45f + i * 0.14f), 490f + i * 35f, 240f, -720f, 22f, 20f * damageMultiplier(), life = 2.4f, tint = Color(0xFFB56BFF)))
                }
            }
            DinoSkinId.DILO -> {
                repeat(5) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 52f, dinoY + 36f, 950f, (i - 2) * 85f, 13f, 11f * damageMultiplier(), life = 1.6f, tint = Color(0xFF9BFF38)))
                }
            }
            DinoSkinId.DIMETRO -> {
                projectiles.filter { it.kind == ProjectileKind.BOSS_FIREBALL }.forEach { it.dead = true }
                repeat(3) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.FIRE_EMBER, dinoX + 50f, dinoY + 30f + i * 20f, 920f, 0f, 16f, 14f * damageMultiplier(), life = 1.6f, tint = Color(0xFFFFA038)))
                }
            }
            DinoSkinId.KENTO -> {
                repeat(5) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 48f, dinoY + 34f, 1040f, (i - 2) * 75f, 14f, 12f * damageMultiplier(), life = 1.6f, tint = Color(0xFFFFB830)))
                }
            }
            DinoSkinId.GIGA -> {
                obstacles.forEach { if (!it.dead && it.kind != ObstacleKind.SHELTER_ARCH) onObstacleSmashed(it) }
                repeat(4) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 60f, dinoY + 26f + i * 20f, 1050f, 0f, 18f, 16f * damageMultiplier(), life = 1.6f, tint = Color(0xFFFF4663)))
                }
            }
            DinoSkinId.RENO_CERATOPS -> {
                repeat(4) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 52f, dinoY + 34f, 960f, (i - 1.5f) * 80f, 17f, 14f * damageMultiplier(), life = 1.6f, tint = Color(0xFFFFD84D)))
                }
                addPickupSafe(Pickup(idSeq++, PickupKind.CHRISTMAS_STAR, dinoX + 260f, 95f, 2))
                addAmberValue(15)
            }
            DinoSkinId.FROST_REX -> {
                shieldReady = true
                projectiles.filter { it.kind == ProjectileKind.BOSS_FIREBALL }.forEach { it.dead = true }
                repeat(4) { i ->
                    addProjectileSafe(Projectile(idSeq++, ProjectileKind.PLAYER_BOLT, dinoX + 56f, dinoY + 26f + i * 20f, 990f, (i - 1.5f) * 60f, 17f, 14f * damageMultiplier(), life = 1.7f, tint = Color(0xFF9AF5FF)))
                }
            }
        }

        if (cardCount(CardId.CATACLYSM_NOVA) > 0) {
            obstacles.forEach { if (!it.dead && it.kind != ObstacleKind.SHELTER_ARCH) onObstacleSmashed(it) }
            boss?.let { damageBoss(it.maxHp * 0.22f, "CATACLISMA!") }
        }
    }

    private fun overdriveDuration(): Float = 5.0f + cardCount(CardId.ETERNAL_FURY) * 1.5f

    private fun computeDashCooldown(): Float {
        if (mode == GameMode.ONE_HIT_DASH || mode == GameMode.DASH_SURGE) return 0.55f
        val wind = cardCount(CardId.WIND_BOOTS)
        val engine = saveSnapshot.upgradeLevels[UpgradeId.DASH_ENGINE] ?: 0
        val masteryDash = masteredPerk?.dashBonus ?: 0f
        var cd = 2.05f * (1f - skin.dashBonus - masteryDash).coerceAtLeast(0.45f)
        repeat(wind) { cd *= 0.78f }
        cd *= (1f - engine * 0.09f)
        if (activeRelic == RelicId.STORM_FEATHER) cd *= 0.78f
        if (activeRelic == RelicId.SLED_BELL_CORE) cd *= 0.84f
        if (combo >= 10 && cardCount(CardId.COMBO_FRENZY) > 0) cd *= 0.75f
        if (isOverdrive) cd *= 0.55f
        return cd.coerceAtLeast(0.45f)
    }

    private fun damageMultiplier(): Float =
        1f + cardCount(CardId.REX_SOVEREIGNTY) * 0.28f + (masteredPerk?.damageBonus ?: 0f) +
            (if (skin.id == DinoSkinId.PACHY_RAM) 0.10f else 0f) +
            (if (activeRelic == RelicId.METEOR_RING) 0.25f else 0f) +
            (if (isOverdrive) 0.35f else 0f)

    private fun cardCount(id: CardId): Int = activeCards[id] ?: 0

    private fun currentDinoBox(): Box4 {
        return if (isDucking) {
            Box4(dinoX + 4f, dinoY, dinoX + DINO_DUCK_W - 6f, dinoY + DINO_DUCK_H)
        } else {
            Box4(dinoX + 8f, dinoY + 4f, dinoX + DINO_STAND_W - 8f, dinoY + DINO_STAND_H - 6f)
        }
    }

    private fun updateEffects(dt: Float) {
        val pIter = particles.iterator()
        while (pIter.hasNext()) {
            val pt = pIter.next()
            pt.life -= dt
            if (pt.life <= 0f) {
                pIter.remove()
                continue
            }
            pt.vy -= pt.gravity * dt
            pt.x += pt.vx * dt
            pt.y += pt.vy * dt
            if (pt.y < 0f && pt.vy < 0f) {
                pt.y = 0f
                pt.vy *= -0.35f
            }
        }

        val tIter = floatingTexts.iterator()
        while (tIter.hasNext()) {
            val ft = tIter.next()
            ft.life -= dt
            if (ft.life <= 0f) {
                tIter.remove()
                continue
            }
            ft.y += ft.vy * dt
        }

        for (i in afterimages.indices.reversed()) {
            val cur = afterimages[i]
            val na = cur.alpha - dt * 2.5f
            if (na <= 0f) afterimages.removeAt(i) else afterimages[i] = cur.copy(alpha = na)
        }

        for (i in shockwaves.indices.reversed()) {
            val sw = shockwaves[i]
            sw.life -= dt
            if (sw.life <= 0f) shockwaves.removeAt(i)
            else sw.radius = sw.maxRadius * (0.15f + 0.85f * (1f - sw.life / sw.maxLife))
        }
    }

    private fun addProjectileSafe(p: Projectile) {
        if (projectiles.size >= MAX_PROJECTILES) {
            val evictIdx = projectiles.indexOfFirst {
                it.kind != ProjectileKind.BOSS_ORB_PARRY && it.kind != ProjectileKind.BOSS_FIREBALL
            }
            if (evictIdx >= 0) projectiles.removeAt(evictIdx)
            else return
        }
        projectiles.add(p)
    }

    private fun addShockwaveSafe(sw: Shockwave) {
        if (shockwaves.size >= MAX_SHOCKWAVES) shockwaves.removeAt(0)
        shockwaves.add(sw)
    }

    private fun addAfterimageSafe(ai: Afterimage) {
        if (afterimages.size >= MAX_AFTERIMAGES) afterimages.removeAt(0)
        afterimages.add(ai)
    }

    private fun addPickupSafe(pk: Pickup) {
        if (pickups.size >= MAX_PICKUPS) pickups.removeAt(0)
        pickups.add(pk)
    }

    private fun burstParticles(x: Float, y: Float, count: Int, color: Color, speed: Float) {
        val available = MAX_PARTICLES - particles.size
        val toSpawn = if (available > 0) min(count, available) else {
            val evict = min(count / 2, particles.size)
            repeat(evict) { if (particles.isNotEmpty()) particles.removeAt(0) }
            evict
        }
        repeat(toSpawn) {
            val angle = Random.nextFloat() * kotlin.math.PI.toFloat() * 2f
            val spd = speed * (0.35f + Random.nextFloat() * 0.75f)
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * spd,
                    vy = sin(angle) * spd + 120f,
                    size = 4f + Random.nextFloat() * 5.5f,
                    color = color,
                    life = 0.35f + Random.nextFloat() * 0.3f,
                    maxLife = 0.65f,
                ),
            )
        }
    }

    private fun spawnFloatingText(x: Float, y: Float, text: String, color: Color, scale: Float) {
        if (floatingTexts.size >= MAX_FLOATING_TEXTS) floatingTexts.removeAt(0)
        floatingTexts.add(
            FloatingText(x.coerceIn(70f, WORLD_WIDTH - 140f), y, 62f, text, color, 0.9f, 0.9f, scale),
        )
    }

    private fun buildHudSnapshot(): GameHudState {
        val cdMax = computeDashCooldown()
        val dashProg = (1f - (dashCooldownTimer / max(0.01f, cdMax))).coerceIn(0f, 1f)
        val shieldCards = cardCount(CardId.OBSIDIAN_SHIELD) + cardCount(CardId.FUTURE_SHIELD)
        val shieldRechargeMax = max(6f, 16f - max(0, shieldCards - 1) * 3f)
        val bossProg = if (boss != null) 1f else {
            ((distanceFloat - lastBossEndDistance) / max(1f, nextBossDistance - lastBossEndDistance)).coerceIn(0f, 1f)
        }
        val saberLevel = cardCount(CardId.SABER_NOVA)
        val superNovaNext = saberLevel > 0 && ((dashCount + 1) % (if (saberLevel >= 2) 2 else 3) == 0)

        return GameHudState(
            phase = phase,
            mode = mode,
            difficulty = difficulty,
            biome = biome,
            score = scoreFloat.toInt(),
            distanceMeters = distanceFloat.toInt(),
            amberEarned = amberEarned,
            christmasStarsEarned = christmasStarsEarned,
            combo = combo,
            maxCombo = maxCombo,
            hearts = hearts,
            maxHearts = maxHearts,
            shieldReady = shieldReady,
            shieldRechargeProgress = if (shieldCards > 0 && !shieldReady) (shieldRechargeTimer / shieldRechargeMax).coerceIn(0f, 1f) else 0f,
            furyProgress = (fury / 100f).coerceIn(0f, 1f),
            isOverdrive = isOverdrive,
            activeFuryTitle = if (isOverdrive) activeFuryTitle else "",
            dashCooldownProgress = dashProg,
            dashCooldownSeconds = dashCooldownTimer.coerceAtLeast(0f),
            dashCharges = dashCount,
            superNovaReady = superNovaNext,
            phoenixAvailable = cardCount(CardId.PHOENIX_REVIVE) > 0 && !phoenixUsed,
            ghostReady = cardCount(CardId.GHOST_BODY) > 0 && ghostCooldown <= 0f,
            bossesDefeated = bossesDefeated,
            bossProgress = bossProg,
            bossActive = boss != null,
            bossName = boss?.type?.displayName ?: "",
            bossSubtitle = boss?.type?.subtitle ?: "",
            bossHpFraction = boss?.let { (it.hp / it.maxHp).coerceIn(0f, 1f) } ?: 0f,
            bossPhaseTwo = boss?.phaseTwo == true,
            bossStaggered = (boss?.staggerTimer ?: 0f) > 0f,
            bossWarningBanner = bossWarningTimer > 0f,
            bossDefeatedBanner = bossDefeatedBannerTimer > 0f,
            speedKmh = (currentSpeed / 11f).toInt(),
            dangerLevel = dangerLevel,
            activeCards = activeCards.toMap(),
            draftOptions = draftOptions,
            isNewRecord = isNewRecord,
            runDucks = runDucks,
            runNearMisses = runNearMisses,
            runParries = runParries,
            runSlamBreaks = runSlamBreaks,
            completedMissionsThisRun = completedMissionsThisRun,
            activeEvent = activeEvent,
            eventTimeRemaining = eventTimeRemaining,
            eventDuration = activeEvent.durationSec.coerceAtLeast(1f),
            isSheltered = isSheltered,
            shelterWaitRemaining = shelterWaitRemaining,
            shelterWaitDuration = SHELTER_WAIT_DURATION,
            eventsSurvived = eventsSurvived,
            tutorialStep = tutorialStep,
            activeCardsCount = activeCards.values.sum(),
            modeTimeRemainingSec = modeTimeRemainingSec,
            isMasteredRun = isMasteredRun,
            newlyMasteredDinoName = newlyMasteredDinoName,
            bossKillsThisRun = bossKillsThisRun.toMap(),
            runSlams = runSlams,
            equippedRelic = activeRelic,
            secretTimeMachineTriggered = secretEndingTriggered,
            frameTick = frameTick,
        )
    }

    private fun emitHud(force: Boolean) {
        if (force || phase == GamePhase.PLAYING || phase == GamePhase.IDLE) {
            _hud.value = buildHudSnapshot()
        }
    }

    private data class Box4(val left: Float, val bottom: Float, val right: Float, val top: Float) {
        fun overlaps(other: Box4): Boolean =
            left < other.right && right > other.left && bottom < other.top && top > other.bottom
    }
}
