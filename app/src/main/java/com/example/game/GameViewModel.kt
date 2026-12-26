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

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = DinoRepository(application)
    val sound = SoundEngine(application)

    private val _screen = MutableStateFlow(AppScreen.MENU)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow(Difficulty.NORMAL)
    val selectedDifficulty: StateFlow<Difficulty> = _selectedDifficulty.asStateFlow()

    private val _saveData = MutableStateFlow(repo.load())
    val saveData: StateFlow<PlayerSaveData> = _saveData.asStateFlow()

    val engine = GameEngine(
        sound = sound,
        onRunFinished = ::handleRunFinished,
        onCardDiscovered = ::handleCardDiscovered,
        onTutorialCompleted = ::handleTutorialCompleted,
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
                    delay(12L)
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

    fun openScreen(target: AppScreen) {
        if (target == AppScreen.MENU) engine.returnToIdle()
        _screen.value = target
    }

    fun startRun() {
        val save = _saveData.value
        engine.startRun(_selectedDifficulty.value, save, playTutorial = !save.tutorialCompleted)
        _screen.value = AppScreen.PLAYING
    }

    fun startTutorial() {
        engine.startRun(_selectedDifficulty.value, _saveData.value, playTutorial = true)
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
        } else if (current.amber >= skin.cost) {
            val updated = current.copy(
                amber = current.amber - skin.cost,
                unlockedSkins = current.unlockedSkins + skin.id,
                selectedSkin = skin.id,
            )
            _saveData.value = updated
            repo.save(updated)
            sound.playBossDefeat()
        }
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

    private fun handleCardDiscovered(id: CardId) {
        val current = _saveData.value
        if (id in current.discoveredCards) return
        val updated = current.copy(discoveredCards = current.discoveredCards + id)
        _saveData.value = updated
        repo.save(updated)
    }

    private fun handleRunFinished(hud: GameHudState, discovered: Set<CardId>) {
        val current = _saveData.value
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

        val updated = current.copy(
            amber = current.amber + hud.amberEarned,
            bestScore = max(current.bestScore, hud.score),
            bestScoreNormal = if (hud.difficulty == Difficulty.NORMAL) max(current.bestScoreNormal, hud.score) else current.bestScoreNormal,
            bestScoreHard = if (hud.difficulty == Difficulty.HARD) max(current.bestScoreHard, hud.score) else current.bestScoreHard,
            bestScoreChaos = if (hud.difficulty == Difficulty.CHAOS) max(current.bestScoreChaos, hud.score) else current.bestScoreChaos,
            maxDistance = max(current.maxDistance, hud.distanceMeters),
            totalBossesDefeated = current.totalBossesDefeated + hud.bossesDefeated,
            totalRuns = current.totalRuns + 1,
            discoveredCards = current.discoveredCards + discovered,
            missionProgress = nextProgress,
        )
        _saveData.value = updated
        repo.save(updated)
        if (newlyCompleted.isNotEmpty()) {
            engine.setCompletedMissions(newlyCompleted)
        }
    }
}
