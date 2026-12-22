package com.example.game.data

import com.example.game.model.GameCatalog
import com.example.game.model.SaveState
import com.example.game.model.UpgradeCategory
import org.json.JSONArray
import org.json.JSONObject

object SaveSerializer {

    fun encode(save: SaveState): String {
        val obj = JSONObject().apply {
            put("version", 1)
            put("gold", save.gold)
            put("gems", save.gems)
            put("knowledge", save.knowledge)
            put("relics", save.relics)
            put("currentWave", save.currentWave)
            put("highestWave", save.highestWave)
            put("upgradeLevels", JSONObject().apply {
                save.upgradeLevels.forEach { (k, v) -> put(k.name, v) }
            })
            put("ownedHeroIds", JSONArray(save.ownedHeroIds.toList()))
            put("heroLevels", JSONObject().apply {
                save.heroLevels.forEach { (k, v) -> put(k, v) }
            })
            put("formationHeroIds", JSONArray(save.formationHeroIds))
            put("ownedEquipIds", JSONArray(save.ownedEquipIds.toList()))
            put("equippedWeaponId", save.equippedWeaponId ?: JSONObject.NULL)
            put("equippedArmorId", save.equippedArmorId ?: JSONObject.NULL)
            put("equippedCharmId", save.equippedCharmId ?: JSONObject.NULL)
            put("conqueredTerritoryIds", JSONArray(save.conqueredTerritoryIds.toList()))
            put("claimedAchievementIds", JSONArray(save.claimedAchievementIds.toList()))
            put("claimedMissionIds", JSONArray(save.claimedMissionIds.toList()))
            put("totalKills", save.totalKills)
            put("totalAbilitiesUsed", save.totalAbilitiesUsed)
            put("totalCastleUpgrades", save.totalCastleUpgrades)
            put("totalBossesDefeated", save.totalBossesDefeated)
            put("isPersianRtl", save.isPersianRtl)
            put("soundEnabled", save.soundEnabled)
            put("screenShakeEnabled", save.screenShakeEnabled)
            put("lastSavedTimestampMs", save.lastSavedTimestampMs)
        }
        return obj.toString()
    }

    fun decode(json: String?): SaveState {
        if (json.isNullOrBlank()) return GameCatalog.createInitialSaveState()
        return runCatching {
            val obj = JSONObject(json)
            val upgrades = mutableMapOf<UpgradeCategory, Int>()
            val upObj = obj.optJSONObject("upgradeLevels")
            UpgradeCategory.entries.forEach { cat ->
                upgrades[cat] = upObj?.optInt(cat.name, 1)?.coerceIn(1, 200) ?: 1
            }

            val heroLevels = mutableMapOf<String, Int>()
            val hlObj = obj.optJSONObject("heroLevels")
            if (hlObj != null) {
                val keys = hlObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    heroLevels[key] = hlObj.optInt(key, 1).coerceIn(1, 200)
                }
            }

            fun readStringList(name: String): List<String> {
                val arr = obj.optJSONArray(name) ?: return emptyList()
                return (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
            }

            fun readNullableString(name: String): String? {
                if (!obj.has(name) || obj.isNull(name)) return null
                return obj.optString(name).takeIf { it.isNotBlank() }
            }

            SaveState(
                gold = obj.optLong("gold", 480L).coerceAtLeast(0L),
                gems = obj.optInt("gems", 40).coerceAtLeast(0),
                knowledge = obj.optInt("knowledge", 15).coerceAtLeast(0),
                relics = obj.optInt("relics", 2).coerceAtLeast(0),
                currentWave = obj.optInt("currentWave", 1).coerceAtLeast(1),
                highestWave = obj.optInt("highestWave", 1).coerceAtLeast(1),
                upgradeLevels = upgrades,
                ownedHeroIds = readStringList("ownedHeroIds").toSet(),
                heroLevels = heroLevels,
                formationHeroIds = readStringList("formationHeroIds"),
                ownedEquipIds = readStringList("ownedEquipIds").toSet(),
                equippedWeaponId = readNullableString("equippedWeaponId"),
                equippedArmorId = readNullableString("equippedArmorId"),
                equippedCharmId = readNullableString("equippedCharmId"),
                conqueredTerritoryIds = readStringList("conqueredTerritoryIds").toSet(),
                claimedAchievementIds = readStringList("claimedAchievementIds").toSet(),
                claimedMissionIds = readStringList("claimedMissionIds").toSet(),
                totalKills = obj.optInt("totalKills", 0).coerceAtLeast(0),
                totalAbilitiesUsed = obj.optInt("totalAbilitiesUsed", 0).coerceAtLeast(0),
                totalCastleUpgrades = obj.optInt("totalCastleUpgrades", 0).coerceAtLeast(0),
                totalBossesDefeated = obj.optInt("totalBossesDefeated", 0).coerceAtLeast(0),
                isPersianRtl = obj.optBoolean("isPersianRtl", true),
                soundEnabled = obj.optBoolean("soundEnabled", true),
                screenShakeEnabled = obj.optBoolean("screenShakeEnabled", true),
                lastSavedTimestampMs = obj.optLong("lastSavedTimestampMs", 0L).coerceAtLeast(0L)
            )
        }.getOrElse {
            GameCatalog.createInitialSaveState()
        }
    }
}
