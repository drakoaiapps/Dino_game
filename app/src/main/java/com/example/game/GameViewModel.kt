package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = DinoRepository(application)
    val sound = SoundEngine(application)

    private val _screen = MutableStateFlow(AppScreen.MENU)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow(Difficulty.NORMAL)
    val selectedDifficulty: StateFlow<Difficulty> = _selectedDifficulty.asStateFlow()

    private val _selectedMode = MutableStateFlow(GameMode.CHAOS)
    val selectedMode: StateFlow<GameMode> = _selectedMode.asStateFlow()

    private val _saveData = MutableStateFlow(repo.load())
    val saveData: StateFlow<PlayerSaveData> = _saveData.asStateFlow()

    val engine = GameEngine(
        sound = sound,
        onRunFinished = ::handleRunFinished,
        onCardDiscovered = ::handleCardDiscovered,
        onTutorialCompleted = ::handleTutorialCompleted,
        onSecretMillionMeters = ::handleSecretMillionMeters,
    )

    val hud: StateFlow<GameHudState> = engine.hud

    init {
        val loaded = _saveData.value
        sound.soundEnabled = loaded.soundEnabled
        sound.hapticsEnabled = loaded.hapticsEnabled

        viewModelScope.launch {
            var last = System.nanoTime()
            while (isActive) {
                val now = System.nanoTime()
                val dt = ((now - last) / 1_000_000_000f).coerceIn(0.001f, 0.04f)
                last = now
                if (_screen.value == AppScreen.PLAYING) {
                    engine.update(dt)
                    delay(16L)
                } else {
                    delay(48L)
                }
            }
        }
    }

    fun selectDifficulty(diff: Difficulty) {
        _selectedDifficulty.value = diff
        sound.playAmber(2)
    }

    fun selectMode(mode: GameMode) {
        _selectedMode.value = mode
        sound.playAmber(3)
    }

    fun openScreen(target: AppScreen) {
        if (target == AppScreen.MENU) engine.returnToIdle()
        _screen.value = target
    }

    fun startRun() {
        startMode(_selectedMode.value)
    }

    fun startMode(mode: GameMode) {
        _selectedMode.value = mode
        var save = _saveData.value
        if (mode == GameMode.CHAOS && !save.tutorialCompleted && !save.introStorySeen) {
            _screen.value = AppScreen.STORY_INTRO
            return
        }
        if (mode == GameMode.AMBER_RUSH) {
            if (!save.canPlayAmberRushToday()) {
                sound.playHit()
                return
            }
            save = save.copy(lastAmberRushDay = ProgressionCatalog.todayKey())
            _saveData.value = save
            repo.save(save)
        }
        val shouldPlayTutorial = mode == GameMode.CHAOS && !save.tutorialCompleted
        engine.startRun(
            selectedDifficulty = if (mode == GameMode.CLASSIC) Difficulty.NORMAL else _selectedDifficulty.value,
            save = save,
            playTutorial = shouldPlayTutorial,
            selectedMode = mode,
        )
        _screen.value = AppScreen.PLAYING
    }

    fun startClassicRun() = startMode(GameMode.CLASSIC)

    fun retryRun() = startMode(engine.mode)

    fun startTutorial() {
        engine.startRun(
            selectedDifficulty = _selectedDifficulty.value,
            save = _saveData.value,
            playTutorial = true,
            selectedMode = GameMode.CHAOS,
        )
        _screen.value = AppScreen.PLAYING
    }

    fun skipTutorial() = engine.skipTutorial()

    private fun handleTutorialCompleted() {
        val current = _saveData.value
        if (!current.tutorialCompleted) {
            val updated = current.copy(tutorialCompleted = true, amber = current.amber + 25)
            _saveData.value = updated
            repo.save(updated)
        }
    }

    private fun handleSecretMillionMeters() {
        val current = _saveData.value
        val updated = current.copy(secretMillionMetersReached = true)
        _saveData.value = updated
        repo.save(updated)
        _screen.value = AppScreen.FUTURE_SECRET_ENDING
    }

    fun completeIntroStory() {
        val current = _saveData.value
        val updated = if (!current.introStorySeen) {
            current.copy(introStorySeen = true).also { repo.save(it) }
        } else current
        _saveData.value = updated
        if (!updated.tutorialCompleted) {
            startMode(GameMode.CHAOS)
        } else {
            _screen.value = AppScreen.MENU
        }
    }

    fun completeFutureSecretEnding() {
        val current = _saveData.value
        val updated = current.copy(secretMillionMetersReached = true)
        _saveData.value = updated
        repo.save(updated)
        _selectedMode.value = GameMode.FUTURE_3042
        sound.playBossDefeat()
        _screen.value = AppScreen.MENU
    }

    fun onJump() = engine.onJumpPressed()
    fun onDuckChanged(pressed: Boolean) = engine.onDuckChanged(pressed)
    fun onDash() = engine.onDashPressed()
    fun pauseGame() = engine.pause()
    fun resumeGame() = engine.resume()
    fun pickCard(card: CardDef) = engine.pickCard(card)

    fun toggleSound() {
        _saveData.update {
            val updated = it.copy(soundEnabled = !it.soundEnabled)
            sound.soundEnabled = updated.soundEnabled
            repo.save(updated)
            updated
        }
    }

    fun toggleHaptics() {
        _saveData.update {
            val updated = it.copy(hapticsEnabled = !it.hapticsEnabled)
            sound.hapticsEnabled = updated.hapticsEnabled
            repo.save(updated)
            updated
        }
    }

    fun buyUpgrade(upgrade: LabUpgrade) {
        val current = _saveData.value
        val level = current.upgradeLevels[upgrade.id] ?: 0
        if (level >= upgrade.maxLevel) return
        val cost = GameCatalog.upgradeCost(upgrade, level)
        if (current.amber < cost) return

        val nextMap = current.upgradeLevels.toMutableMap().apply { put(upgrade.id, level + 1) }
        val updated = current.copy(amber = current.amber - cost, upgradeLevels = nextMap)
        _saveData.value = updated
        repo.save(updated)
        sound.playCardPick()
    }

    fun unlockOrSelectSkin(skin: DinoSkin) {
        val current = _saveData.value
        if (skin.id in current.unlockedSkins) {
            val updated = current.copy(selectedSkin = skin.id)
            _saveData.value = updated
            repo.save(updated)
            sound.playAmber(6)
        } else {
            if (skin.isChristmasExclusive && !ChristmasEvent.isActive()) return
            if (current.amber >= skin.cost && current.christmasStars >= skin.christmasCost) {
                val updated = current.copy(
                    amber = current.amber - skin.cost,
                    christmasStars = current.christmasStars - skin.christmasCost,
                    unlockedSkins = current.unlockedSkins + skin.id,
                    selectedSkin = skin.id,
                )
                _saveData.value = updated
                repo.save(updated)
                sound.playBossDefeat()
            }
        }
    }

    fun unlockOrSelectCharacterSkin(dinoId: DinoSkinId, skin: CharacterSkinDef) {
        val current = _saveData.value
        val owned = current.isCharacterSkinUnlocked(dinoId, skin.id)
        if (owned) {
            val nextSelected = current.selectedCharacterSkin.toMutableMap().apply {
                put(dinoId, skin.id)
            }
            val updated = current.copy(selectedCharacterSkin = nextSelected)
            _saveData.value = updated
            repo.save(updated)
            sound.playAmber(5)
        } else if (!skin.digOnly &&
            (!skin.christmasOnly || ChristmasEvent.isActive()) &&
            (!skin.secretFutureOnly || current.secretMillionMetersReached) &&
            current.amber >= skin.cost &&
            current.christmasStars >= skin.christmasCost
        ) {
            val nextUnlockedMap = current.unlockedCharacterSkins.toMutableMap().apply {
                put(dinoId, (get(dinoId) ?: emptySet()) + skin.id)
            }
            val nextSelected = current.selectedCharacterSkin.toMutableMap().apply {
                put(dinoId, skin.id)
            }
            val updated = current.copy(
                amber = current.amber - skin.cost,
                christmasStars = current.christmasStars - skin.christmasCost,
                unlockedCharacterSkins = nextUnlockedMap,
                selectedCharacterSkin = nextSelected,
            )
            _saveData.value = updated
            repo.save(updated)
            sound.playCardPick()
        }
    }

    fun exportSaveCode(): String = repo.exportSaveCode(_saveData.value)

    fun importSaveCode(code: String): Boolean {
        val imported = repo.importSaveCode(code) ?: return false
        _saveData.value = imported
        sound.soundEnabled = imported.soundEnabled
        sound.hapticsEnabled = imported.hapticsEnabled
        sound.playCardPick()
        return true
    }

    fun exportSaveJson(): String = repo.exportSaveJson(_saveData.value)

    fun importSaveJson(raw: String): Boolean {
        val imported = repo.importSaveJson(raw) ?: return false
        _saveData.value = imported
        sound.soundEnabled = imported.soundEnabled
        sound.hapticsEnabled = imported.hapticsEnabled
        sound.playCardPick()
        return true
    }

    fun completeShellyEnding() {
        val current = _saveData.value
        if (!current.storyEndingSeen) {
            val updated = current.copy(
                storyEndingSeen = true,
                digUnlocked = true,
                fossilCoins = current.fossilCoins + 1,
                nextDigAvailableMs = 0L, // First dig immediately ready!
            )
            _saveData.value = updated
            repo.save(updated)
            sound.playBossDefeat()
        }
        _screen.value = AppScreen.DIG
    }

    /**
     * Executes a Fossil Excavation reward roll.
     * NOTE: bonusAmberFromMinigame comes strictly from the fun timing challenge
     * and does NOT affect rare drop odds!
     */
    fun performDig(useFossilCoin: Boolean, bonusAmberFromMinigame: Int): DigReward? {
        val current = _saveData.value
        val now = System.currentTimeMillis()
        val timerReady = now >= current.nextDigAvailableMs

        val consumeCoin = when {
            timerReady && !useFossilCoin -> false
            useFossilCoin && current.fossilCoins > 0 -> true
            timerReady -> false
            else -> return null
        }

        val unownedDigSkins = CharacterCatalog.digOnlySkins.filter {
            !current.isCharacterSkinUnlocked(it.dinoId, it.id)
        }
        val undiscoveredSecretCards = GameCatalog.secretDigCards.filter { it.id !in current.discoveredCards }
        val missingFossils = GameCatalog.fossils.filter { it.id !in current.collectedFossils }

        // Independent fixed rarity roll (never modified by timing minigame!)
        val roll = Random.nextInt(100)
        val reward: DigReward = when {
            roll < 20 && unownedDigSkins.isNotEmpty() -> {
                val chosen = unownedDigSkins.random()
                val dinoName = GameCatalog.skinMap[chosen.dinoId]?.name ?: chosen.dinoId.name
                DigReward.SkinFound(chosen, dinoName)
            }
            roll < 38 && undiscoveredSecretCards.isNotEmpty() -> {
                DigReward.SecretCardFound(undiscoveredSecretCards.random())
            }
            roll < 78 -> {
                val chosenFossil = if (missingFossils.isNotEmpty() && Random.nextFloat() < 0.72f) {
                    missingFossils.random()
                } else {
                    GameCatalog.fossils.random()
                }
                val isDup = chosenFossil.id in current.collectedFossils
                DigReward.FossilFound(
                    fossil = chosenFossil,
                    isDuplicate = isDup,
                    bonusAmber = if (isDup) chosenFossil.duplicateAmber else 25,
                )
            }
            else -> {
                DigReward.AmberTreasure(55 + Random.nextInt(41))
            }
        }

        var nextAmber = current.amber + bonusAmberFromMinigame.coerceAtLeast(0)
        var nextCharSkins = current.unlockedCharacterSkins
        var nextCards = current.discoveredCards
        var nextFossils = current.collectedFossils

        when (reward) {
            is DigReward.SkinFound -> {
                val updatedMap = nextCharSkins.toMutableMap()
                val dinoSet = updatedMap[reward.skin.dinoId] ?: emptySet()
                updatedMap[reward.skin.dinoId] = dinoSet + reward.skin.id
                nextCharSkins = updatedMap
            }
            is DigReward.SecretCardFound -> {
                nextCards = nextCards + reward.card.id
            }
            is DigReward.FossilFound -> {
                nextFossils = nextFossils + reward.fossil.id
                nextAmber += reward.bonusAmber
            }
            is DigReward.AmberTreasure -> {
                nextAmber += reward.amount
            }
        }

        val updated = current.copy(
            amber = nextAmber,
            unlockedCharacterSkins = nextCharSkins,
            discoveredCards = nextCards,
            collectedFossils = nextFossils,
            fossilCoins = if (consumeCoin) (current.fossilCoins - 1).coerceAtLeast(0) else current.fossilCoins,
            nextDigAvailableMs = if (consumeCoin) current.nextDigAvailableMs else now + GameCatalog.DIG_COOLDOWN_MS,
            totalDigs = current.totalDigs + 1,
        )
        _saveData.value = updated
        repo.save(updated)
        sound.playBossDefeat()
        return reward
    }

    fun awardDigPebbleAmber(amount: Int) {
        if (amount <= 0) return
        _saveData.update {
            val updated = it.copy(amber = it.amber + amount)
            repo.save(updated)
            updated
        }
        sound.playAmber(3)
    }

    fun claimMission(mission: MissionDef) {
        val current = _saveData.value
        if (mission.id in current.claimedMissions) return
        val prog = current.missionProgress[mission.id] ?: 0
        if (prog < mission.target) return
        val updated = current.copy(
            amber = current.amber + mission.rewardAmber,
            claimedMissions = current.claimedMissions + mission.id,
        )
        _saveData.value = updated
        repo.save(updated)
        sound.playCardPick()
    }

    fun buyOrEquipRelic(relic: RelicId) {
        val current = _saveData.value
        if (relic in current.unlockedRelics) {
            val updated = current.copy(equippedRelic = relic)
            _saveData.value = updated
            repo.save(updated)
            sound.playAmber(5)
        } else if ((!relic.christmasOnly || ChristmasEvent.isActive()) &&
            current.amber >= relic.cost &&
            current.christmasStars >= relic.christmasCost
        ) {
            val updated = current.copy(
                amber = current.amber - relic.cost,
                christmasStars = current.christmasStars - relic.christmasCost,
                unlockedRelics = current.unlockedRelics + relic,
                equippedRelic = relic,
            )
            _saveData.value = updated
            repo.save(updated)
            sound.playCardPick()
        }
    }

    fun claimDailyReward(): DailyRewardDef? {
        val current = _saveData.value
        if (!ProgressionCatalog.canClaimDaily(current)) return null
        val day = ProgressionCatalog.nextDailyDay(current)
        val reward = ProgressionCatalog.dailyRewards.firstOrNull { it.day == day }
            ?: ProgressionCatalog.dailyRewards.first()
        val decStars = if (ChristmasEvent.isActive()) 3 else 0
        val updated = current.copy(
            amber = current.amber + reward.amber,
            christmasStars = current.christmasStars + decStars,
            fossilCoins = current.fossilCoins + reward.fossilCoins,
            lastDailyClaimDay = ProgressionCatalog.todayKey(),
            dailyStreak = day,
        )
        _saveData.value = updated
        repo.save(updated)
        sound.playDailyGift()
        return reward
    }

    fun claimAchievement(ach: AchievementDef) {
        val current = _saveData.value
        if (ach.id in current.claimedAchievements) return
        if (ach.progress(current) < ach.target) return
        val updated = current.copy(
            amber = current.amber + ach.rewardAmber,
            fossilCoins = current.fossilCoins + ach.rewardFossilCoins,
            claimedAchievements = current.claimedAchievements + ach.id,
        )
        _saveData.value = updated
        repo.save(updated)
        sound.playAchievement()
    }

    private fun handleCardDiscovered(id: CardId) {
        val current = _saveData.value
        if (id in current.discoveredCards) return
        val updated = current.copy(discoveredCards = current.discoveredCards + id)
        _saveData.value = updated
        repo.save(updated)
    }

    private fun handleRunFinished(hud: GameHudState, discovered: Set<CardId>) {
        val current = _saveData.value
        val activeDinoId = engine.skin.id

        // Per-dino Mastery progress (unlocked strictly after Shelly's Future Ending!)
        var nextMasteryMap = current.masteryProgress
        var nextMasteredDinos = current.masteredDinos
        var unlockedMasterNow: String? = null

        if (current.storyEndingSeen) {
            val mutableMastery = current.masteryProgress.toMutableMap()
            val inner = (mutableMastery[activeDinoId] ?: emptyMap()).toMutableMap()
            inner[MasteryMetric.DISTANCE] = (inner[MasteryMetric.DISTANCE] ?: 0) + hud.distanceMeters
            inner[MasteryMetric.BOSSES] = (inner[MasteryMetric.BOSSES] ?: 0) + hud.bossesDefeated
            inner[MasteryMetric.DUCKS] = (inner[MasteryMetric.DUCKS] ?: 0) + hud.runDucks
            inner[MasteryMetric.PARRIES] = (inner[MasteryMetric.PARRIES] ?: 0) + hud.runParries
            inner[MasteryMetric.SMASH] = (inner[MasteryMetric.SMASH] ?: 0) + hud.runSlamBreaks
            inner[MasteryMetric.AMBER] = (inner[MasteryMetric.AMBER] ?: 0) + hud.amberEarned
            mutableMastery[activeDinoId] = inner
            nextMasteryMap = mutableMastery

            if (activeDinoId !in current.masteredDinos) {
                val missions = CharacterCatalog.masteryMissionsFor(activeDinoId)
                val allDone = missions.all { (inner[it.metric] ?: 0) >= it.target }
                if (allDone) {
                    nextMasteredDinos = current.masteredDinos + activeDinoId
                    unlockedMasterNow = engine.skin.name
                }
            }
        }

        if (hud.mode == GameMode.CLASSIC) {
            val updated = current.copy(
                amber = current.amber + hud.amberEarned,
                christmasStars = current.christmasStars + hud.christmasStarsEarned,
                classicBestScore = max(current.classicBestScore, hud.score),
                classicMaxDistance = max(current.classicMaxDistance, hud.distanceMeters),
                totalRuns = current.totalRuns + 1,
                masteryProgress = nextMasteryMap,
                masteredDinos = nextMasteredDinos,
            )
            _saveData.value = updated
            repo.save(updated)
            if (unlockedMasterNow != null) {
                engine.setNewlyMasteredDino(unlockedMasterNow)
                sound.playBossDefeat()
            }
            return
        }

        val nextProgress = current.missionProgress.toMutableMap()
        val newlyCompleted = mutableListOf<MissionDef>()

        GameCatalog.missions.forEach { m ->
            val oldVal = nextProgress[m.id] ?: 0
            val addVal = when (m.metric) {
                MissionMetric.DUCK_DODGE -> oldVal + hud.runDucks
                MissionMetric.NEAR_MISS -> oldVal + hud.runNearMisses
                MissionMetric.PARRY_ORB -> oldVal + hud.runParries
                MissionMetric.BOSS_KILL -> oldVal + hud.bossesDefeated
                MissionMetric.COMBO_REACH -> max(oldVal, hud.maxCombo)
                MissionMetric.AMBER_COLLECT -> oldVal + hud.amberEarned
                MissionMetric.SLAM_BREAK -> oldVal + hud.runSlamBreaks
                MissionMetric.DISTANCE_RUN -> max(oldVal, hud.distanceMeters)
            }
            nextProgress[m.id] = addVal
            if (oldVal < m.target && addVal >= m.target && m.id !in current.claimedMissions) {
                newlyCompleted.add(m)
            }
        }

        val nextBossKills = current.bossKillsByType.toMutableMap()
        hud.bossKillsThisRun.forEach { (bt, count) ->
            nextBossKills[bt] = (nextBossKills[bt] ?: 0) + count
        }

        val updated = current.copy(
            amber = current.amber + hud.amberEarned,
            christmasStars = current.christmasStars + hud.christmasStarsEarned,
            bestScore = max(current.bestScore, hud.score),
            bestScoreNormal = if (hud.mode == GameMode.CHAOS && hud.difficulty == Difficulty.NORMAL) max(current.bestScoreNormal, hud.score) else current.bestScoreNormal,
            bestScoreHard = if (hud.mode == GameMode.CHAOS && hud.difficulty == Difficulty.HARD) max(current.bestScoreHard, hud.score) else current.bestScoreHard,
            bestScoreChaos = if (hud.mode == GameMode.CHAOS && hud.difficulty == Difficulty.CHAOS) max(current.bestScoreChaos, hud.score) else current.bestScoreChaos,
            amberRushBest = if (hud.mode == GameMode.AMBER_RUSH) max(current.amberRushBest, hud.amberEarned) else current.amberRushBest,
            gauntletBestBosses = if (hud.mode == GameMode.BOSS_GAUNTLET) max(current.gauntletBestBosses, hud.bossesDefeated) else current.gauntletBestBosses,
            instinctBestScore = if (hud.mode == GameMode.ONE_HIT_DASH) max(current.instinctBestScore, hud.score) else current.instinctBestScore,
            turboBestScore = if (hud.mode == GameMode.DASH_SURGE) max(current.turboBestScore, hud.score) else current.turboBestScore,
            stormBestEvents = if (hud.mode == GameMode.STORM_SURVIVAL) max(current.stormBestEvents, hud.eventsSurvived) else current.stormBestEvents,
            skyBestScore = if (hud.mode == GameMode.HIGH_JUMP) max(current.skyBestScore, hud.score) else current.skyBestScore,
            christmasBestScore = if (hud.mode == GameMode.CHRISTMAS_BLITZ) max(current.christmasBestScore, hud.score) else current.christmasBestScore,
            futureBestScore = if (hud.mode == GameMode.FUTURE_3042) max(current.futureBestScore, hud.score) else current.futureBestScore,
            maxDistance = max(current.maxDistance, hud.distanceMeters),
            totalBossesDefeated = current.totalBossesDefeated + hud.bossesDefeated,
            totalRuns = current.totalRuns + 1,
            discoveredCards = current.discoveredCards + discovered,
            missionProgress = nextProgress,
            masteryProgress = nextMasteryMap,
            masteredDinos = nextMasteredDinos,
            bossKillsByType = nextBossKills,
            totalTreesSmashed = current.totalTreesSmashed + hud.runSlamBreaks,
            totalSlams = current.totalSlams + hud.runSlams,
            totalParries = current.totalParries + hud.runParries,
            totalDucks = current.totalDucks + hud.runDucks,
        )
        _saveData.value = updated
        repo.save(updated)
        if (newlyCompleted.isNotEmpty()) {
            engine.setCompletedMissions(newlyCompleted)
        }
        if (unlockedMasterNow != null) {
            engine.setNewlyMasteredDino(unlockedMasterNow)
            sound.playBossDefeat()
        }
    }
}
