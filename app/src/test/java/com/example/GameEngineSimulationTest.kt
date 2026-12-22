package com.example

import com.example.game.engine.GameEngine
import com.example.game.model.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class GameEngineSimulationTest {

    @Test
    fun catalogHasRequiredContentCounts() {
        assertEquals("Must have exactly 24 Persian heroes", 24, GameCatalog.heroes.size)
        assertEquals("Must have at least 10 enemy types", 10, GameCatalog.regularEnemies.size)
        assertEquals("Must have at least 6 bosses", 6, GameCatalog.bosses.size)
        assertTrue(GameCatalog.heroById.containsKey("rostam"))
        assertTrue(GameCatalog.heroById.containsKey("arash"))
        assertTrue(GameCatalog.heroById.containsKey("esfandiar"))
        assertTrue(GameCatalog.heroById.containsKey("simorgh"))
        assertTrue(GameCatalog.heroById.containsKey("kaveh"))
        assertTrue(GameCatalog.heroById.containsKey("jamshid"))
        assertTrue(GameCatalog.heroById.containsKey("iraj"))
    }

    @Test
    fun combatLoopArchersAbilitiesAndGoldWork() {
        val engine = GameEngine(GameCatalog.createInitialSaveState(), Random(7))
        val initialGold = engine.save.gold
        engine.startWave(1)

        var sawProjectile = false
        var sawEnemy = false
        var sawAbility = false
        val dt = 0.05f

        for (step in 0 until 1200) {
            engine.step(dt)
            val snap = engine.snapshot()
            if (snap.enemies.isNotEmpty()) sawEnemy = true
            if (snap.projectiles.isNotEmpty()) sawProjectile = true
            if (snap.enemies.isNotEmpty() && !sawAbility) {
                assertTrue(engine.activateHeroAbility("rostam"))
                assertTrue(engine.activateHeroAbility("arash"))
                assertTrue(engine.activateHeroAbility("esfandiar"))
                assertTrue(engine.activateHeroAbility("simorgh"))
                assertTrue(engine.activateHeroAbility("kaveh"))
                sawAbility = true
            }
            if (snap.phase == BattlePhase.WAVE_VICTORY) break
        }

        assertTrue("Enemies must spawn", sawEnemy)
        assertTrue("Archers/heroes must fire projectiles", sawProjectile)
        assertTrue("Hero abilities must activate", sawAbility)
        assertEquals("Wave 1 should clear", BattlePhase.WAVE_VICTORY, engine.phase)
        assertTrue("Gold must increase after defeating wave", engine.save.gold > initialGold)
        assertTrue("Kills must be tracked", engine.save.totalKills > 0)
        assertTrue("Abilities used must be tracked", engine.save.totalAbilitiesUsed >= 5)
    }

    @Test
    fun simulateThirtyWavesWithBossEncountersAndProgression() {
        val engine = GameEngine(GameCatalog.createInitialSaveState(), Random(123))
        var bossesSeen = 0
        var clearedWaves = 0

        for (wave in 1..30) {
            engine.startWave(wave)
            var waveSawBoss = false
            var steps = 0
            while (engine.phase == BattlePhase.FIGHTING && steps < 4000) {
                // Cast every ready hero ability during combat
                for (slot in engine.snapshot().heroSlots) {
                    if (slot.cooldownRemaining <= 0f && engine.snapshot().enemies.isNotEmpty()) {
                        engine.activateHeroAbility(slot.heroId)
                    }
                }
                engine.step(0.05f)
                if (engine.snapshot().activeBossNameEn != null) {
                    waveSawBoss = true
                }
                steps++
            }

            if (wave % 10 == 0) {
                assertTrue("Boss must spawn on wave $wave", waveSawBoss)
                bossesSeen++
            }

            assertEquals(
                "Wave $wave should be cleared (hp=${engine.snapshot().castle.hp}, enemies=${engine.snapshot().enemies.size}, spawn=${engine.snapshot().enemiesRemainingToSpawn})",
                BattlePhase.WAVE_VICTORY,
                engine.phase
            )
            clearedWaves++

            // Spend earned gold realistically between waves like a real player
            var spent = true
            var safety = 0
            while (spent && safety < 25) {
                spent = false
                safety++
                if (engine.upgradeCastle(UpgradeCategory.ARCHER_DAMAGE)) spent = true
                if (engine.upgradeCastle(UpgradeCategory.CASTLE_HP)) spent = true
                if (engine.upgradeCastle(UpgradeCategory.ARCHER_SPEED)) spent = true
                if (engine.upgradeCastle(UpgradeCategory.DEFENSE_POWER)) spent = true
                if (engine.upgradeCastle(UpgradeCategory.GOLD_PRODUCTION)) spent = true
                if (engine.upgradeCastle(UpgradeCategory.HERO_CAPACITY)) spent = true
                for (heroId in engine.save.formationHeroIds) {
                    if (engine.upgradeHero(heroId)) spent = true
                }
            }
            // Also recruit Jamshid when affordable
            engine.unlockHero("jamshid")
            // Claim ready missions/achievements
            GameCatalog.missions.forEach { engine.claimMission(it.id) }
            GameCatalog.achievements.forEach { engine.claimAchievement(it.id) }
            GameCatalog.territories.forEach { engine.conquerTerritory(it.id) }
        }

        assertEquals("Must clear all 30 simulated waves", 30, clearedWaves)
        assertEquals("Must encounter all 3 boss waves (10, 20, 30)", 3, bossesSeen)
        assertTrue("Castle should evolve to high stage", GameCatalog.castleStageForSave(engine.save) >= 4)
        assertTrue("Total bosses defeated should be 3", engine.save.totalBossesDefeated >= 3)
        assertTrue("Territories should be conquered", engine.save.conqueredTerritoryIds.isNotEmpty())
        assertTrue("Missions should be claimed", engine.save.claimedMissionIds.isNotEmpty())
    }

    @Test
    fun heroDeployEquipmentAndOfflineIncomeWork() {
        val engine = GameEngine(GameCatalog.createInitialSaveState())
        // Unlock a new hero
        assertTrue(engine.unlockHero("mani"))
        assertTrue("mani" in engine.save.ownedHeroIds)

        // Cannot drop below 1 deployed hero
        engine.toggleDeployHero("kaveh")
        assertFalse("kaveh" in engine.save.formationHeroIds)
        assertTrue(engine.toggleDeployHero("mani"))
        assertTrue("mani" in engine.save.formationHeroIds)

        // Buy & equip armor
        assertTrue(engine.buyOrEquipItem("eq_leather_wall"))
        assertEquals("eq_leather_wall", engine.save.equippedArmorId)

        // Offline income after 2 hours
        engine.markSavedTimestamp(1_000_000L)
        val offlineGold = engine.computeOfflineIncomeGold(1_000_000L + 2L * 3600L * 1000L)
        assertTrue("Offline income should be positive after 2h", offlineGold > 100L)
    }
}
