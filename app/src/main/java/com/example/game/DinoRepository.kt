package com.example.game

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject

class DinoRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): PlayerSaveData {
        val raw = prefs.getString(KEY_SAVE, null) ?: return PlayerSaveData()
        return parseJson(raw) ?: PlayerSaveData()
    }

    fun save(data: PlayerSaveData) {
        prefs.edit().putString(KEY_SAVE, toJsonString(data)).apply()
    }

    fun exportSaveJson(data: PlayerSaveData): String = toJsonString(data)

    fun importSaveJson(raw: String): PlayerSaveData? {
        val parsed = parseJson(raw) ?: return null
        save(parsed)
        return parsed
    }

    fun exportSaveCode(data: PlayerSaveData): String {
        val jsonBytes = toJsonString(data).toByteArray(Charsets.UTF_8)
        return "DINO2:" + Base64.encodeToString(jsonBytes, Base64.NO_WRAP)
    }

    fun importSaveCode(code: String): PlayerSaveData? {
        val trimmed = code.trim()
        val jsonStr = runCatching {
            if (trimmed.startsWith("DINO2:")) {
                val payload = trimmed.removePrefix("DINO2:").trim()
                String(Base64.decode(payload, Base64.DEFAULT), Charsets.UTF_8)
            } else {
                trimmed
            }
        }.getOrNull() ?: return null
        return importSaveJson(jsonStr)
    }

    private fun parseJson(raw: String): PlayerSaveData? = runCatching {
        val json = JSONObject(raw)
        val unlocked = mutableSetOf(DinoSkinId.REXI)
        json.optJSONArray("unlockedSkins")?.let { arr ->
            for (i in 0 until arr.length()) {
                DinoSkinId.entries.firstOrNull { it.name == arr.optString(i) }
                    ?.let { unlocked.add(it) }
            }
        }
        val selected = DinoSkinId.entries.firstOrNull {
            it.name == json.optString("selectedSkin", DinoSkinId.REXI.name)
        } ?: DinoSkinId.REXI

        val unlockedVisuals = mutableSetOf(VisualSkinId.ORIGINAL)
        json.optJSONArray("unlockedVisualSkins")?.let { arr ->
            for (i in 0 until arr.length()) {
                VisualSkinId.entries.firstOrNull { it.name == arr.optString(i) }
                    ?.let { unlockedVisuals.add(it) }
            }
        }
        val selectedVisual = VisualSkinId.entries.firstOrNull {
            it.name == json.optString("selectedVisualSkin", VisualSkinId.ORIGINAL.name)
        } ?: VisualSkinId.ORIGINAL

        val unlockedCharSkins = mutableMapOf<DinoSkinId, Set<String>>()
        json.optJSONObject("unlockedCharacterSkins")?.let { obj ->
            DinoSkinId.entries.forEach { dinoId ->
                obj.optJSONArray(dinoId.name)?.let { arr ->
                    val set = mutableSetOf<String>()
                    for (i in 0 until arr.length()) set.add(arr.optString(i))
                    if (set.isNotEmpty()) unlockedCharSkins[dinoId] = set
                }
            }
        }

        val selectedCharSkins = mutableMapOf<DinoSkinId, String>()
        json.optJSONObject("selectedCharacterSkin")?.let { obj ->
            DinoSkinId.entries.forEach { dinoId ->
                val v = obj.optString(dinoId.name, "")
                if (v.isNotEmpty()) selectedCharSkins[dinoId] = v
            }
        }

        val masteryMap = mutableMapOf<DinoSkinId, Map<MasteryMetric, Int>>()
        json.optJSONObject("masteryProgress")?.let { obj ->
            DinoSkinId.entries.forEach { dinoId ->
                obj.optJSONObject(dinoId.name)?.let { mObj ->
                    val inner = mutableMapOf<MasteryMetric, Int>()
                    MasteryMetric.entries.forEach { metric ->
                        val v = mObj.optInt(metric.name, 0)
                        if (v > 0) inner[metric] = v
                    }
                    if (inner.isNotEmpty()) masteryMap[dinoId] = inner
                }
            }
        }

        val mastered = mutableSetOf<DinoSkinId>()
        json.optJSONArray("masteredDinos")?.let { arr ->
            for (i in 0 until arr.length()) {
                DinoSkinId.entries.firstOrNull { it.name == arr.optString(i) }
                    ?.let { mastered.add(it) }
            }
        }

        val upgrades = mutableMapOf<UpgradeId, Int>()
        json.optJSONObject("upgradeLevels")?.let { obj ->
            UpgradeId.entries.forEach { id ->
                val lvl = obj.optInt(id.name, 0)
                if (lvl > 0) upgrades[id] = lvl
            }
        }

        val discovered = mutableSetOf(
            CardId.DOUBLE_JUMP_PLUS,
            CardId.WIND_BOOTS,
            CardId.AMBER_MAGNET,
        )
        json.optJSONArray("discoveredCards")?.let { arr ->
            for (i in 0 until arr.length()) {
                CardId.entries.firstOrNull { it.name == arr.optString(i) }
                    ?.let { discovered.add(it) }
            }
        }

        val missionProgress = mutableMapOf<String, Int>()
        json.optJSONObject("missionProgress")?.let { obj ->
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                missionProgress[k] = obj.optInt(k, 0)
            }
        }

        val claimed = mutableSetOf<String>()
        json.optJSONArray("claimedMissions")?.let { arr ->
            for (i in 0 until arr.length()) {
                claimed.add(arr.optString(i))
            }
        }

        val fossils = mutableSetOf<String>()
        json.optJSONArray("collectedFossils")?.let { arr ->
            for (i in 0 until arr.length()) {
                fossils.add(arr.optString(i))
            }
        }

        val unlockedRelics = mutableSetOf(RelicId.NONE)
        json.optJSONArray("unlockedRelics")?.let { arr ->
            for (i in 0 until arr.length()) {
                RelicId.entries.firstOrNull { it.name == arr.optString(i) }
                    ?.let { unlockedRelics.add(it) }
            }
        }
        val equippedRelic = RelicId.entries.firstOrNull {
            it.name == json.optString("equippedRelic", RelicId.NONE.name)
        } ?: RelicId.NONE

        val bossKills = mutableMapOf<BossType, Int>()
        json.optJSONObject("bossKillsByType")?.let { obj ->
            BossType.entries.forEach { bt ->
                val count = obj.optInt(bt.name, 0)
                if (count > 0) bossKills[bt] = count
            }
        }

        val claimedAchs = mutableSetOf<String>()
        json.optJSONArray("claimedAchievements")?.let { arr ->
            for (i in 0 until arr.length()) {
                claimedAchs.add(arr.optString(i))
            }
        }

        PlayerSaveData(
            amber = json.optInt("amber", 0),
            christmasStars = json.optInt("christmasStars", 0),
            bestScore = json.optInt("bestScore", 0),
            bestScoreNormal = json.optInt("bestScoreNormal", 0),
            bestScoreHard = json.optInt("bestScoreHard", 0),
            bestScoreChaos = json.optInt("bestScoreChaos", 0),
            classicBestScore = json.optInt("classicBestScore", 0),
            classicMaxDistance = json.optInt("classicMaxDistance", 0),
            amberRushBest = json.optInt("amberRushBest", 0),
            gauntletBestBosses = json.optInt("gauntletBestBosses", 0),
            instinctBestScore = json.optInt("instinctBestScore", 0),
            turboBestScore = json.optInt("turboBestScore", 0),
            stormBestEvents = json.optInt("stormBestEvents", 0),
            skyBestScore = json.optInt("skyBestScore", 0),
            christmasBestScore = json.optInt("christmasBestScore", 0),
            futureBestScore = json.optInt("futureBestScore", 0),
            maxDistance = json.optInt("maxDistance", 0),
            totalBossesDefeated = json.optInt("totalBossesDefeated", 0),
            totalRuns = json.optInt("totalRuns", 0),
            unlockedSkins = unlocked,
            selectedSkin = if (selected in unlocked) selected else DinoSkinId.REXI,
            unlockedVisualSkins = unlockedVisuals,
            selectedVisualSkin = if (selectedVisual in unlockedVisuals) selectedVisual else VisualSkinId.ORIGINAL,
            unlockedCharacterSkins = unlockedCharSkins,
            selectedCharacterSkin = selectedCharSkins,
            masteryProgress = masteryMap,
            masteredDinos = mastered,
            upgradeLevels = upgrades,
            discoveredCards = discovered,
            missionProgress = missionProgress,
            claimedMissions = claimed,
            soundEnabled = json.optBoolean("soundEnabled", true),
            hapticsEnabled = json.optBoolean("hapticsEnabled", true),
            tutorialCompleted = json.optBoolean("tutorialCompleted", false),
            introStorySeen = json.optBoolean("introStorySeen", false),
            storyEndingSeen = json.optBoolean("storyEndingSeen", false),
            secretMillionMetersReached = json.optBoolean("secretMillionMetersReached", false),
            digUnlocked = json.optBoolean("digUnlocked", false),
            fossilCoins = json.optInt("fossilCoins", 0),
            nextDigAvailableMs = json.optLong("nextDigAvailableMs", 0L),
            collectedFossils = fossils,
            totalDigs = json.optInt("totalDigs", 0),
            unlockedRelics = unlockedRelics,
            equippedRelic = if (equippedRelic in unlockedRelics) equippedRelic else RelicId.NONE,
            lastDailyClaimDay = json.optInt("lastDailyClaimDay", 0),
            dailyStreak = json.optInt("dailyStreak", 0),
            bossKillsByType = bossKills,
            totalTreesSmashed = json.optInt("totalTreesSmashed", 0),
            totalSlams = json.optInt("totalSlams", 0),
            totalParries = json.optInt("totalParries", 0),
            totalDucks = json.optInt("totalDucks", 0),
            claimedAchievements = claimedAchs,
            lastAmberRushDay = json.optInt("lastAmberRushDay", 0),
        )
    }.getOrNull()

    private fun toJsonString(data: PlayerSaveData): String = JSONObject().apply {
        put("amber", data.amber)
        put("christmasStars", data.christmasStars)
        put("bestScore", data.bestScore)
        put("bestScoreNormal", data.bestScoreNormal)
        put("bestScoreHard", data.bestScoreHard)
        put("bestScoreChaos", data.bestScoreChaos)
        put("classicBestScore", data.classicBestScore)
        put("classicMaxDistance", data.classicMaxDistance)
        put("amberRushBest", data.amberRushBest)
        put("gauntletBestBosses", data.gauntletBestBosses)
        put("instinctBestScore", data.instinctBestScore)
        put("turboBestScore", data.turboBestScore)
        put("stormBestEvents", data.stormBestEvents)
        put("skyBestScore", data.skyBestScore)
        put("christmasBestScore", data.christmasBestScore)
        put("futureBestScore", data.futureBestScore)
        put("maxDistance", data.maxDistance)
        put("totalBossesDefeated", data.totalBossesDefeated)
        put("totalRuns", data.totalRuns)
        put("unlockedSkins", JSONArray(data.unlockedSkins.map { it.name }))
        put("selectedSkin", data.selectedSkin.name)
        put("unlockedVisualSkins", JSONArray(data.unlockedVisualSkins.map { it.name }))
        put("selectedVisualSkin", data.selectedVisualSkin.name)
        put(
            "unlockedCharacterSkins",
            JSONObject().apply {
                data.unlockedCharacterSkins.forEach { (dinoId, set) ->
                    put(dinoId.name, JSONArray(set.toList()))
                }
            },
        )
        put(
            "selectedCharacterSkin",
            JSONObject().apply {
                data.selectedCharacterSkin.forEach { (dinoId, skinId) ->
                    put(dinoId.name, skinId)
                }
            },
        )
        put(
            "masteryProgress",
            JSONObject().apply {
                data.masteryProgress.forEach { (dinoId, inner) ->
                    put(
                        dinoId.name,
                        JSONObject().apply {
                            inner.forEach { (metric, v) -> put(metric.name, v) }
                        },
                    )
                }
            },
        )
        put("masteredDinos", JSONArray(data.masteredDinos.map { it.name }))
        put(
            "upgradeLevels",
            JSONObject().apply {
                data.upgradeLevels.forEach { (k, v) -> put(k.name, v) }
            },
        )
        put("discoveredCards", JSONArray(data.discoveredCards.map { it.name }))
        put(
            "missionProgress",
            JSONObject().apply {
                data.missionProgress.forEach { (k, v) -> put(k, v) }
            },
        )
        put("claimedMissions", JSONArray(data.claimedMissions.toList()))
        put("soundEnabled", data.soundEnabled)
        put("hapticsEnabled", data.hapticsEnabled)
        put("tutorialCompleted", data.tutorialCompleted)
        put("introStorySeen", data.introStorySeen)
        put("storyEndingSeen", data.storyEndingSeen)
        put("secretMillionMetersReached", data.secretMillionMetersReached)
        put("digUnlocked", data.digUnlocked)
        put("fossilCoins", data.fossilCoins)
        put("nextDigAvailableMs", data.nextDigAvailableMs)
        put("collectedFossils", JSONArray(data.collectedFossils.toList()))
        put("totalDigs", data.totalDigs)
        put("unlockedRelics", JSONArray(data.unlockedRelics.map { it.name }))
        put("equippedRelic", data.equippedRelic.name)
        put("lastDailyClaimDay", data.lastDailyClaimDay)
        put("dailyStreak", data.dailyStreak)
        put(
            "bossKillsByType",
            JSONObject().apply {
                data.bossKillsByType.forEach { (bt, count) -> put(bt.name, count) }
            },
        )
        put("totalTreesSmashed", data.totalTreesSmashed)
        put("totalSlams", data.totalSlams)
        put("totalParries", data.totalParries)
        put("totalDucks", data.totalDucks)
        put("claimedAchievements", JSONArray(data.claimedAchievements.toList()))
        put("lastAmberRushDay", data.lastAmberRushDay)
    }.toString()

    companion object {
        private const val PREFS_NAME = "dino_caos_offline_save"
        private const val KEY_SAVE = "save_v1"
    }
}
