package com.example.game.engine

import com.example.game.model.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin deterministic tower-defense combat & economy engine.
 * Decoupled from Android/Compose so waves can be simulated directly in JVM tests.
 */
class GameEngine(
    initialSave: SaveState = GameCatalog.createInitialSaveState(),
    private val rng: Random = Random(42)
) {
    companion object {
        const val WORLD_WIDTH = 1000f
        const val WORLD_HEIGHT = 480f
        const val CASTLE_EDGE_X = 278f
        const val GROUND_Y = 408f
        const val SPAWN_X = 1045f
        const val ARCHER_ORIGIN_X = 224f
        const val ARCHER_ORIGIN_Y = 128f
    }

    enum class EngineEvent {
        ARROW_SHOT,
        ENEMY_HIT,
        ENEMY_DEATH,
        ABILITY_CAST,
        BOSS_SPAWN,
        WAVE_VICTORY,
        DEFEAT,
        UPGRADE,
        GOLD_GAIN
    }

    var save: SaveState = validateSave(initialSave)
        private set

    var phase: BattlePhase = BattlePhase.PREPARING
        private set

    var speedMultiplier: Int = 1
    var isPaused: Boolean = false

    private var nextUid: Long = 1L
    private fun uid(): Long = nextUid++

    private val enemies = mutableListOf<EnemyEntity>()
    private val projectiles = mutableListOf<Projectile>()
    private val effects = mutableListOf<CombatEffect>()
    private val floatingNumbers = mutableListOf<FloatingNumber>()
    private val heroSlots = mutableListOf<HeroSlotRuntime>()
    private val spawnQueue = mutableListOf<EnemyDef>()
    private var spawnTimer: Float = 0f
    private var totalWaveEnemies: Int = 0
    private var defeatedInWave: Int = 0
    private var victoryHoldTimer: Float = 0f
    private var screenShake: Float = 0f
    private var bannerTextFa: String? = null
    private var bannerTextEn: String? = null
    private var bannerTimer: Float = 0f
    private var animTime: Float = 0f

    private var lastRewardGold: Int = 0
    private var lastRewardGems: Int = 0
    private var lastRewardKnowledge: Int = 0
    private var lastRewardRelics: Int = 0

    private var castle = CastleState(hp = computeCastleMaxHp(), maxHp = computeCastleMaxHp())

    val pendingEvents = mutableListOf<EngineEvent>()

    init {
        syncHeroSlots()
        resetCastleHp()
    }

    fun validateSave(raw: SaveState): SaveState {
        val validHeroes = GameCatalog.heroById.keys
        val owned = raw.ownedHeroIds.filter { it in validHeroes }.toMutableSet()
        if (owned.isEmpty()) {
            GameCatalog.heroes.filter { it.startsOwned }.forEach { owned.add(it.id) }
        }
        val upgradeLevels = UpgradeCategory.entries.associateWith {
            (raw.upgradeLevels[it] ?: 1).coerceIn(1, 200)
        }
        val maxSlots = GameCatalog.maxHeroSlotsForLevel(upgradeLevels[UpgradeCategory.HERO_CAPACITY] ?: 1)
        val formation = raw.formationHeroIds.filter { it in owned }.distinct().take(maxSlots)
            .ifEmpty { owned.take(maxSlots) }
        val heroLevels = owned.associateWith { (raw.heroLevels[it] ?: 1).coerceIn(1, 200) }
        val validEquip = GameCatalog.equipment.map { it.id }.toSet()
        val ownedEquip = raw.ownedEquipIds.filter { it in validEquip }.toSet().ifEmpty { setOf("eq_bronze_bow") }
        val safeWave = raw.currentWave.coerceAtLeast(1)
        return raw.copy(
            gold = raw.gold.coerceAtLeast(0L),
            gems = raw.gems.coerceAtLeast(0),
            knowledge = raw.knowledge.coerceAtLeast(0),
            relics = raw.relics.coerceAtLeast(0),
            currentWave = safeWave,
            highestWave = max(safeWave, raw.highestWave),
            upgradeLevels = upgradeLevels,
            ownedHeroIds = owned,
            heroLevels = heroLevels,
            formationHeroIds = formation,
            ownedEquipIds = ownedEquip,
            equippedWeaponId = raw.equippedWeaponId?.takeIf { it in ownedEquip },
            equippedArmorId = raw.equippedArmorId?.takeIf { it in ownedEquip },
            equippedCharmId = raw.equippedCharmId?.takeIf { it in ownedEquip }
        )
    }

    fun loadSave(newSave: SaveState) {
        save = validateSave(newSave)
        syncHeroSlots()
        resetCastleHp()
        enemies.clear()
        projectiles.clear()
        effects.clear()
        floatingNumbers.clear()
        spawnQueue.clear()
        phase = BattlePhase.PREPARING
    }

    fun getEquipmentStats(): EquipTotals {
        val equipped = listOfNotNull(save.equippedWeaponId, save.equippedArmorId, save.equippedCharmId)
            .mapNotNull { id -> GameCatalog.equipment.find { it.id == id } }
        var dmg = 0f
        var hp = 0f
        var spd = 0f
        var gold = 0f
        var def = 0f
        for (e in equipped) {
            dmg += e.damageBonusPct
            hp += e.hpBonusPct
            spd += e.speedBonusPct
            gold += e.goldBonusPct
            def += e.defenseFlat
        }
        return EquipTotals(dmg, hp, spd, gold, def)
    }

    data class EquipTotals(
        val damagePct: Float,
        val hpPct: Float,
        val speedPct: Float,
        val goldPct: Float,
        val defenseFlat: Float
    )

    fun computeCastleMaxHp(): Float {
        val lv = save.upgradeLevels[UpgradeCategory.CASTLE_HP] ?: 1
        val eq = getEquipmentStats()
        return (1000f + (lv - 1) * 260f) * (1f + eq.hpPct)
    }

    fun computeArcherDamage(): Float {
        val lv = save.upgradeLevels[UpgradeCategory.ARCHER_DAMAGE] ?: 1
        val eq = getEquipmentStats()
        val kavehAura = if ("kaveh" in save.formationHeroIds) 1.08f else 1f
        val khosrowAura = if ("kay_khosrow" in save.formationHeroIds) 1.10f else 1f
        val bannerBoost = if (castle.bannerTimer > 0f) 1.45f else 1f
        return (26f + (lv - 1) * 8.5f) * (1f + eq.damagePct) * kavehAura * khosrowAura * bannerBoost
    }

    fun computeArcherCooldown(): Float {
        val lv = save.upgradeLevels[UpgradeCategory.ARCHER_SPEED] ?: 1
        val eq = getEquipmentStats()
        val baseCd = 0.62f / (1f + (lv - 1) * 0.08f)
        return (baseCd / (1f + eq.speedPct)).coerceAtLeast(0.16f)
    }

    fun computeDefenseReduction(): Float {
        val lv = save.upgradeLevels[UpgradeCategory.DEFENSE_POWER] ?: 1
        val eq = getEquipmentStats()
        val esfandiarBonus = if ("esfandiar" in save.formationHeroIds) 0.10f else 0f
        return (0.04f * (lv - 1) + eq.defenseFlat * 0.015f + esfandiarBonus).coerceAtMost(0.68f)
    }

    fun computeGoldMultiplier(): Float {
        val lv = save.upgradeLevels[UpgradeCategory.GOLD_PRODUCTION] ?: 1
        val eq = getEquipmentStats()
        val jamshidBonus = if ("jamshid" in save.formationHeroIds) 0.15f else 0f
        val surge = if (castle.resourceSurgeTimer > 0f) 1.65f else 1f
        return (1f + (lv - 1) * 0.14f + eq.goldPct + jamshidBonus) * surge
    }

    fun computeHeroDamage(heroId: String): Float {
        val def = GameCatalog.heroById[heroId] ?: return 0f
        val lv = save.heroLevels[heroId] ?: 1
        val eq = getEquipmentStats()
        val kavehAura = if ("kaveh" in save.formationHeroIds) 1.08f else 1f
        val khosrowAura = if ("kay_khosrow" in save.formationHeroIds) 1.10f else 1f
        val bannerBoost = if (castle.bannerTimer > 0f) 1.45f else 1f
        return GameCatalog.heroDamageAtLevel(def, lv) * (1f + eq.damagePct * 0.6f) * kavehAura * khosrowAura * bannerBoost
    }

    fun computeCastleMaxMana(): Float {
        val lv = save.upgradeLevels[UpgradeCategory.DEFENSE_POWER] ?: 1
        return 120f + (lv - 1) * 15f
    }

    fun resetCastleHp() {
        val maxHp = computeCastleMaxHp()
        val maxMana = computeCastleMaxMana()
        castle = castle.copy(
            hp = maxHp,
            maxHp = maxHp,
            mana = maxMana,
            maxMana = maxMana,
            shieldHp = 0f,
            shieldTimer = 0f,
            hitFlash = 0f
        )
    }

    fun syncHeroSlots() {
        val oldMap = heroSlots.associateBy { it.heroId }
        heroSlots.clear()
        save.formationHeroIds.forEachIndexed { idx, heroId ->
            val def = GameCatalog.heroById[heroId] ?: return@forEachIndexed
            val prev = oldMap[heroId]
            heroSlots.add(
                HeroSlotRuntime(
                    slotIndex = idx,
                    heroId = heroId,
                    cooldownRemaining = prev?.cooldownRemaining ?: 0f,
                    maxCooldown = def.cooldownSec,
                    attackTimer = prev?.attackTimer ?: (0.2f * idx),
                    recoilAnim = 0f
                )
            )
        }
    }

    fun startWave(waveNumber: Int = save.currentWave) {
        val targetWave = waveNumber.coerceAtLeast(1)
        save = save.copy(currentWave = targetWave)
        enemies.clear()
        projectiles.clear()
        effects.clear()
        floatingNumbers.clear()
        spawnQueue.clear()
        resetCastleHp()
        castle = castle.copy(bannerTimer = 0f, resourceSurgeTimer = 0f, archerTimer = 0.1f)
        heroSlots.replaceAll { it.copy(cooldownRemaining = 0f, attackTimer = 0.2f + it.slotIndex * 0.08f, recoilAnim = 0f) }

        val count = 7 + (targetWave * 1.6f).toInt().coerceAtMost(32)
        val unlockedPool = unlockedEnemyPoolForWave(targetWave)
        repeat(count) {
            spawnQueue.add(unlockedPool[rng.nextInt(unlockedPool.size)])
        }

        val isBossWave = targetWave % 10 == 0
        if (isBossWave) {
            val bossIndex = ((targetWave / 10) - 1) % GameCatalog.bosses.size
            val boss = GameCatalog.bosses[bossIndex]
            spawnQueue.add(spawnQueue.size / 2, boss)
            bannerTextFa = "⚠ ظهور دیو بزرگ: ${boss.nameFa} ⚠"
            bannerTextEn = "⚠ BOSS: ${boss.nameEn} ⚠"
            bannerTimer = 3.2f
            pendingEvents.add(EngineEvent.BOSS_SPAWN)
        } else {
            bannerTextFa = "موج $targetWave آغاز شد"
            bannerTextEn = "Wave $targetWave"
            bannerTimer = 1.8f
        }

        totalWaveEnemies = spawnQueue.size
        defeatedInWave = 0
        spawnTimer = 0.35f
        phase = BattlePhase.FIGHTING
        victoryHoldTimer = 0f
    }

    private fun unlockedEnemyPoolForWave(wave: Int): List<EnemyDef> {
        val count = when {
            wave <= 2 -> 2
            wave <= 5 -> 4
            wave <= 9 -> 6
            wave <= 14 -> 8
            else -> GameCatalog.regularEnemies.size
        }
        return GameCatalog.regularEnemies.take(count)
    }

    fun step(rawDt: Float) {
        val dtClamped = rawDt.coerceIn(0f, 0.08f)
        if (isPaused || phase == BattlePhase.PREPARING || phase == BattlePhase.DEFEAT) {
            // Still decay banner / visual flash gently
            bannerTimer = max(0f, bannerTimer - dtClamped)
            return
        }

        val dt = dtClamped * speedMultiplier.coerceIn(1, 3)

        // Timers & continuous animation clock
        animTime += dt
        bannerTimer = max(0f, bannerTimer - dtClamped)
        screenShake = max(0f, screenShake - dtClamped * 28f)
        val manaRegen = 11f + (save.upgradeLevels[UpgradeCategory.DEFENSE_POWER] ?: 1) * 0.9f
        castle = castle.copy(
            mana = min(castle.maxMana, castle.mana + manaRegen * dt),
            hitFlash = max(0f, castle.hitFlash - dt * 4f),
            shieldTimer = max(0f, castle.shieldTimer - dt),
            shieldHp = if (castle.shieldTimer - dt <= 0f) 0f else castle.shieldHp,
            bannerTimer = max(0f, castle.bannerTimer - dt),
            resourceSurgeTimer = max(0f, castle.resourceSurgeTimer - dt)
        )

        // Simorgh passive gentle castle regen
        if ("simorgh" in save.formationHeroIds && castle.hp < castle.maxHp) {
            castle = castle.copy(hp = min(castle.maxHp, castle.hp + castle.maxHp * 0.008f * dt))
        }

        if (phase == BattlePhase.WAVE_VICTORY) {
            updateEffectsAndNumbers(dtClamped)
            victoryHoldTimer -= dtClamped
            return
        }

        // 1. Spawn enemies
        if (spawnQueue.isNotEmpty()) {
            spawnTimer -= dt
            if (spawnTimer <= 0f) {
                val def = spawnQueue.removeAt(0)
                spawnEnemy(def)
                spawnTimer = (1.15f - save.currentWave * 0.014f).coerceIn(0.42f, 1.15f)
            }
        }

        // 2. Castle Archers auto-attack
        val archerCd = computeArcherCooldown()
        var archerTimer = castle.archerTimer - dt
        if (archerTimer <= 0f && enemies.isNotEmpty()) {
            val target = findPrimaryTarget()
            if (target != null) {
                fireCastleArrow(target)
                archerTimer = archerCd
            }
        }
        castle = castle.copy(archerTimer = archerTimer)

        // 3. Heroes passive auto-attack & cooldown ticking
        for (i in heroSlots.indices) {
            val slot = heroSlots[i]
            val def = GameCatalog.heroById[slot.heroId] ?: continue
            val newCd = max(0f, slot.cooldownRemaining - dt)
            var atkTimer = slot.attackTimer - dt
            var recoil = max(0f, slot.recoilAnim - dt * 5f)
            if (atkTimer <= 0f && enemies.isNotEmpty()) {
                val target = findPrimaryTarget(preferBack = def.heroClass == HeroClass.ARCHER || def.heroClass == HeroClass.MAGE)
                if (target != null) {
                    fireHeroProjectile(slot.slotIndex, def, target)
                    atkTimer = (1f / def.attackSpeed).coerceAtLeast(0.4f)
                    recoil = 1f
                }
            }
            heroSlots[i] = slot.copy(cooldownRemaining = newCd, attackTimer = atkTimer, recoilAnim = recoil)
        }

        // 4. Update enemies (movement & attacks against castle)
        updateEnemies(dt)

        // 5. Update projectiles & collisions
        updateProjectiles(dt)

        // 6. Clean up dead enemies & award gold
        cleanupDeadEnemies()

        // 7. Update visual effects & floating numbers
        updateEffectsAndNumbers(dt)

        // 8. Check wave victory / defeat
        if (castle.hp <= 0f) {
            castle = castle.copy(hp = 0f)
            phase = BattlePhase.DEFEAT
            pendingEvents.add(EngineEvent.DEFEAT)
        } else if (spawnQueue.isEmpty() && enemies.isEmpty()) {
            onWaveCleared()
        }
    }

    private fun spawnEnemy(def: EnemyDef) {
        val wave = save.currentWave
        val hpScale = if (def.isBoss) {
            1f + (wave - 10).coerceAtLeast(0) * 0.14f + (wave / 10) * 0.35f
        } else {
            1f + (wave - 1) * 0.22f + (wave * wave) * 0.006f
        }
        val maxHp = def.baseHp * hpScale
        val laneOffset = if (def.isBoss) 0f else (rng.nextFloat() * 24f - 12f)
        enemies.add(
            EnemyEntity(
                uid = uid(),
                def = def,
                x = SPAWN_X,
                y = GROUND_Y + laneOffset,
                hp = maxHp,
                maxHp = maxHp,
                walkPhase = rng.nextFloat() * 6.28f
            )
        )
    }

    private fun findPrimaryTarget(preferBack: Boolean = false): EnemyEntity? {
        if (enemies.isEmpty()) return null
        return if (preferBack) {
            enemies.maxByOrNull { if (it.def.isBoss) it.x + 120f else it.x }
        } else {
            enemies.minByOrNull { it.x }
        }
    }

    private fun fireCastleArrow(target: EnemyEntity) {
        val dmgBase = computeArcherDamage()
        val critChance = if ("arash" in save.formationHeroIds) 0.20f else 0.08f
        val isCrit = rng.nextFloat() < critChance
        val dmg = if (isCrit) dmgBase * 1.85f else dmgBase
        val dx = (target.x - ARCHER_ORIGIN_X).coerceAtLeast(60f)
        val flightTime = (dx / 590f).coerceIn(0.28f, 0.95f)
        val gravity = 460f
        val vx = (target.x - target.def.speed * flightTime * 0.45f - ARCHER_ORIGIN_X) / flightTime
        val vy = (target.y - 26f - ARCHER_ORIGIN_Y - 0.5f * gravity * flightTime * flightTime) / flightTime

        // Fire twin arrow on castle stage 3+
        val volley = if (GameCatalog.castleStageForSave(save) >= 3) 2 else 1
        repeat(volley) { idx ->
            projectiles.add(
                Projectile(
                    uid = uid(),
                    kind = ProjectileKind.ARROW,
                    x = ARCHER_ORIGIN_X,
                    y = ARCHER_ORIGIN_Y + idx * 14f,
                    vx = vx + idx * 18f,
                    vy = vy - idx * 24f,
                    gravity = gravity,
                    damage = if (idx == 0) dmg else dmg * 0.65f,
                    isCrit = isCrit,
                    colorHex = if (isCrit) 0xFFFFD166 else 0xFFEFE6D4,
                    targetY = target.y
                )
            )
        }
        pendingEvents.add(EngineEvent.ARROW_SHOT)
    }

    private fun fireHeroProjectile(slotIndex: Int, def: HeroDef, target: EnemyEntity) {
        val (ox, oy) = heroSlotWorldPos(slotIndex)
        val baseDmg = computeHeroDamage(def.id)
        val critChance = if (def.heroClass == HeroClass.ARCHER || def.heroClass == HeroClass.ASSASSIN) 0.22f else 0.10f
        val isCrit = rng.nextFloat() < critChance
        val dmg = if (isCrit) baseDmg * 1.8f else baseDmg

        val kind = when (def.heroClass) {
            HeroClass.MAGE -> ProjectileKind.FIRE_ORB
            HeroClass.MYSTIC, HeroClass.SUPPORT -> ProjectileKind.TURQUOISE_BOLT
            HeroClass.WARRIOR, HeroClass.GUARDIAN, HeroClass.COMMANDER -> ProjectileKind.GOLDEN_SPEAR
            HeroClass.ARCHER, HeroClass.ASSASSIN -> ProjectileKind.ARROW
        }
        val dx = target.x - ox
        val dy = (target.y - 26f) - oy
        val dist = max(1f, hypot(dx, dy))
        val speed = when (kind) {
            ProjectileKind.FIRE_ORB -> 430f
            ProjectileKind.TURQUOISE_BOLT -> 470f
            ProjectileKind.GOLDEN_SPEAR -> 520f
            else -> 610f
        }
        val gravity = if (kind == ProjectileKind.ARROW || kind == ProjectileKind.GOLDEN_SPEAR) 180f else 0f
        val flightTime = dist / speed
        projectiles.add(
            Projectile(
                uid = uid(),
                kind = kind,
                x = ox + 16f,
                y = oy - 6f,
                vx = dx / flightTime,
                vy = (dy - 0.5f * gravity * flightTime * flightTime) / flightTime,
                gravity = gravity,
                damage = dmg,
                isCrit = isCrit,
                pierceLeft = if (kind == ProjectileKind.FIRE_ORB) 2 else 1,
                colorHex = def.accentHex,
                targetY = target.y,
                radius = 18f
            )
        )
    }

    fun activateHeroAbility(heroId: String): Boolean {
        if (phase != BattlePhase.FIGHTING || isPaused) return false
        val idx = heroSlots.indexOfFirst { it.heroId == heroId }
        if (idx < 0) return false
        val slot = heroSlots[idx]
        if (slot.cooldownRemaining > 0f) return false
        val def = GameCatalog.heroById[heroId] ?: return false

        val power = computeHeroDamage(heroId)
        val (ox, oy) = heroSlotWorldPos(idx)

        when (def.abilityType) {
            AbilityType.SHOCKWAVE -> {
                val range = 520f
                val dmg = power * 3.8f
                for (i in enemies.indices) {
                    val e = enemies[i]
                    if (e.x <= CASTLE_EDGE_X + range) {
                        val mult = if (def.id == "rostam" && (e.def.isBoss || e.def.baseHp >= 200f)) 1.35f else 1f
                        enemies[i] = e.copy(
                            hp = e.hp - dmg * mult,
                            hitFlash = 1f,
                            knockbackVx = if (e.def.isBoss) 95f else 220f
                        )
                        spawnFloatingNumber(
                            "-${(dmg * mult).toInt()}", e.x, e.y - 42f, 0xFFFFD166, 1.25f
                        )
                    }
                }
                effects.add(CombatEffect(uid(), EffectKind.SHOCKWAVE, CASTLE_EDGE_X + 60f, GROUND_Y - 12f, 0f, 0.55f, 420f, def.accentHex))
                screenShake = 12f
            }

            AbilityType.PIERCING_ARROW -> {
                val dmg = power * 4.4f
                projectiles.add(
                    Projectile(
                        uid = uid(),
                        kind = ProjectileKind.PIERCING_BEAM,
                        x = ox + 20f,
                        y = GROUND_Y - 38f,
                        vx = 920f,
                        vy = 0f,
                        gravity = 0f,
                        damage = dmg,
                        isCrit = true,
                        pierceLeft = 99,
                        radius = 36f,
                        colorHex = def.accentHex
                    )
                )
                effects.add(CombatEffect(uid(), EffectKind.SPARK, ox + 24f, GROUND_Y - 38f, 0f, 0.35f, 65f, def.accentHex))
                screenShake = 6f
            }

            AbilityType.CASTLE_SHIELD -> {
                val shieldAmount = castle.maxHp * 0.38f + power * 4f
                castle = castle.copy(
                    shieldHp = castle.shieldHp + shieldAmount,
                    shieldTimer = 8.5f
                )
                effects.add(CombatEffect(uid(), EffectKind.SHIELD_PULSE, CASTLE_EDGE_X - 40f, GROUND_Y - 105f, 0f, 0.7f, 220f, 0xFF56CCF2))
                spawnFloatingNumber("+${shieldAmount.toInt()} سپر", CASTLE_EDGE_X - 30f, 150f, 0xFF56CCF2, 1.15f)
            }

            AbilityType.HEAL_SUPPORT -> {
                val healAmount = castle.maxHp * 0.28f + power * 3.5f
                castle = castle.copy(hp = min(castle.maxHp, castle.hp + healAmount))
                repeat(6) { k ->
                    effects.add(
                        CombatEffect(
                            uid(), EffectKind.HEAL_FEATHER,
                            80f + k * 34f, 150f + (k % 2) * 50f,
                            0f, 0.9f, 38f, 0xFF4ADE80
                        )
                    )
                }
                spawnFloatingNumber("+${healAmount.toInt()}", CASTLE_EDGE_X - 60f, 130f, 0xFF4ADE80, 1.25f)
            }

            AbilityType.DAMAGE_BANNER -> {
                castle = castle.copy(bannerTimer = 9f)
                effects.add(CombatEffect(uid(), EffectKind.BANNER_AURA, CASTLE_EDGE_X - 80f, 140f, 0f, 0.85f, 200f, 0xFFD6AD55))
                spawnFloatingNumber("+45% آسیب", CASTLE_EDGE_X - 50f, 115f, 0xFFD6AD55, 1.2f)
            }

            AbilityType.RESOURCE_SURGE -> {
                val bonusGold = (65 + save.currentWave * 28)
                val bonusKnow = 3
                save = save.copy(gold = save.gold + bonusGold, knowledge = save.knowledge + bonusKnow)
                castle = castle.copy(resourceSurgeTimer = 10f)
                effects.add(CombatEffect(uid(), EffectKind.GOLD_BURST, CASTLE_EDGE_X - 60f, 180f, 0f, 0.8f, 180f, 0xFFF5C84C))
                spawnFloatingNumber("+$bonusGold طلا", CASTLE_EDGE_X - 40f, 125f, 0xFFF5C84C, 1.25f)
                pendingEvents.add(EngineEvent.GOLD_GAIN)
            }

            AbilityType.FIRE_STORM -> {
                val dmg = power * 3.1f
                repeat(5) { idx ->
                    val tx = if (enemies.isNotEmpty()) {
                        enemies[idx % enemies.size].x + rng.nextFloat() * 40f - 20f
                    } else {
                        480f + idx * 95f
                    }
                    projectiles.add(
                        Projectile(
                            uid = uid(),
                            kind = ProjectileKind.METEOR,
                            x = tx - 90f,
                            y = -30f - idx * 35f,
                            vx = 180f,
                            vy = 620f,
                            gravity = 240f,
                            damage = dmg,
                            isCrit = true,
                            radius = 70f,
                            colorHex = 0xFFFF6B35,
                            targetY = GROUND_Y
                        )
                    )
                }
                screenShake = 9f
            }

            AbilityType.FREEZE_MIST -> {
                val dmg = power * 2.1f
                for (i in enemies.indices) {
                    val e = enemies[i]
                    enemies[i] = e.copy(hp = e.hp - dmg, slowTimer = 5.5f, hitFlash = 0.8f)
                    spawnFloatingNumber("-${dmg.toInt()}", e.x, e.y - 38f, 0xFF56CCF2, 1.0f)
                }
                effects.add(CombatEffect(uid(), EffectKind.FROST_RING, 620f, GROUND_Y - 12f, 0f, 0.7f, 380f, 0xFF42C4BE))
            }
        }

        heroSlots[idx] = slot.copy(cooldownRemaining = def.cooldownSec, recoilAnim = 1f)
        save = save.copy(totalAbilitiesUsed = save.totalAbilitiesUsed + 1)
        pendingEvents.add(EngineEvent.ABILITY_CAST)
        return true
    }

    private fun updateEnemies(dt: Float) {
        val defReduction = computeDefenseReduction()
        for (i in enemies.indices) {
            var e = enemies[i]
            if (e.hp <= 0f) continue

            val slowFactor = if (e.slowTimer > 0f) 0.45f else 1f
            var nx = e.x
            var kb = e.knockbackVx

            if (kb > 2f) {
                nx = min(WORLD_WIDTH + 10f, nx + kb * dt)
                kb *= (1f - min(1f, dt * 6f))
            } else {
                kb = 0f
                val stopX = CASTLE_EDGE_X + e.def.attackRange
                if (nx > stopX) {
                    nx = max(stopX, nx - e.def.speed * slowFactor * dt)
                }
            }

            var atkTimer = e.attackTimer - dt
            val stopX = CASTLE_EDGE_X + e.def.attackRange
            if (nx <= stopX + 4f && atkTimer <= 0f) {
                val waveScale = 1f + (save.currentWave - 1) * 0.14f
                val rawDmg = e.def.damage * waveScale * (1f - defReduction)
                if (e.def.isRanged) {
                    val tx = CASTLE_EDGE_X - 30f
                    val dx = tx - nx
                    val flight = (kotlin.math.abs(dx) / 360f).coerceIn(0.3f, 0.9f)
                    projectiles.add(
                        Projectile(
                            uid = uid(),
                            kind = ProjectileKind.ENEMY_ARROW,
                            x = nx,
                            y = e.y - 26f,
                            vx = dx / flight,
                            vy = -120f,
                            gravity = 280f,
                            damage = rawDmg,
                            isEnemy = true,
                            colorHex = 0xFFFF6B6B
                        )
                    )
                } else {
                    damageCastle(rawDmg)
                }
                atkTimer = e.def.attackCooldown
            }

            enemies[i] = e.copy(
                x = nx,
                attackTimer = atkTimer,
                hitFlash = max(0f, e.hitFlash - dt * 5f),
                slowTimer = max(0f, e.slowTimer - dt),
                knockbackVx = kb,
                walkPhase = e.walkPhase + dt * e.def.speed * slowFactor * 0.18f
            )
        }
    }

    private fun damageCastle(amount: Float) {
        var remaining = amount
        if (castle.shieldHp > 0f) {
            val absorbed = min(castle.shieldHp, remaining)
            castle = castle.copy(shieldHp = castle.shieldHp - absorbed)
            remaining -= absorbed
        }
        if (remaining > 0f) {
            castle = castle.copy(hp = max(0f, castle.hp - remaining), hitFlash = 0.85f)
            screenShake = max(screenShake, 4.5f)
            spawnFloatingNumber("-${remaining.toInt()}", CASTLE_EDGE_X - 24f, GROUND_Y - 120f, 0xFFFF6B6B, 0.9f)
        }
    }

    private fun updateProjectiles(dt: Float) {
        val iterator = projectiles.listIterator()
        while (iterator.hasNext()) {
            var p = iterator.next()
            val nx = p.x + p.vx * dt
            val nvy = p.vy + p.gravity * dt
            val ny = p.y + nvy * dt
            p = p.copy(x = nx, y = ny, vy = nvy)

            if (p.isEnemy) {
                if (nx <= CASTLE_EDGE_X) {
                    damageCastle(p.damage)
                    effects.add(CombatEffect(uid(), EffectKind.SPARK, nx, ny, 0f, 0.25f, 22f, 0xFFFF6B6B))
                    iterator.remove()
                } else if (ny > GROUND_Y + 30f || nx < -40f) {
                    iterator.remove()
                } else {
                    iterator.set(p)
                }
                continue
            }

            // Meteor ground splash
            if (p.kind == ProjectileKind.METEOR && ny >= p.targetY) {
                effects.add(CombatEffect(uid(), EffectKind.FIRE_BURST, nx, p.targetY - 12f, 0f, 0.5f, p.radius, 0xFFFF6B35))
                for (i in enemies.indices) {
                    val e = enemies[i]
                    if (kotlin.math.abs(e.x - nx) <= p.radius + 18f) {
                        enemies[i] = e.copy(hp = e.hp - p.damage, hitFlash = 1f)
                        spawnFloatingNumber("-${p.damage.toInt()}", e.x, e.y - 38f, 0xFFFF8833, 1.15f)
                    }
                }
                screenShake = max(screenShake, 6f)
                iterator.remove()
                continue
            }

            // Check enemy hits
            var pierceLeft = p.pierceLeft
            val hitSet = p.hitUids.toMutableSet()
            var hitAny = false
            for (i in enemies.indices) {
                val e = enemies[i]
                if (e.hp <= 0f || e.uid in hitSet) continue
                val hitRadius = p.radius + (if (e.def.isBoss) 38f else 22f * e.def.scale)
                val ey = e.y - (if (e.def.isBoss) 52f else 26f)
                val hitDist = if (p.kind == ProjectileKind.PIERCING_BEAM) {
                    kotlin.math.abs(e.x - nx)
                } else {
                    hypot(e.x - nx, ey - ny)
                }
                if (hitDist <= hitRadius) {
                    hitSet.add(e.uid)
                    enemies[i] = e.copy(hp = e.hp - p.damage, hitFlash = 1f)
                    effects.add(CombatEffect(uid(), EffectKind.SPARK, e.x, ey, 0f, 0.2f, 20f, p.colorHex))
                    spawnFloatingNumber(
                        if (p.isCrit) "${p.damage.toInt()}!" else "${p.damage.toInt()}",
                        e.x + rng.nextFloat() * 14f - 7f,
                        ey - 20f,
                        if (p.isCrit) 0xFFFFD166 else 0xFFEFE6D4,
                        if (p.isCrit) 1.15f else 0.9f
                    )
                    hitAny = true
                    pierceLeft--
                    if (pierceLeft <= 0) break
                }
            }
            if (hitAny) pendingEvents.add(EngineEvent.ENEMY_HIT)

            if (pierceLeft <= 0 || nx > WORLD_WIDTH + 80f || ny > GROUND_Y + 40f || ny < -300f) {
                iterator.remove()
            } else {
                iterator.set(p.copy(pierceLeft = pierceLeft, hitUids = hitSet))
            }
        }
    }

    private fun cleanupDeadEnemies() {
        val goldMult = computeGoldMultiplier()
        val it = enemies.iterator()
        while (it.hasNext()) {
            val e = it.next()
            if (e.hp <= 0f) {
                val reward = (e.def.goldReward * (1f + (save.currentWave - 1) * 0.11f) * goldMult).toInt()
                save = save.copy(
                    gold = save.gold + reward,
                    totalKills = save.totalKills + 1,
                    totalBossesDefeated = save.totalBossesDefeated + if (e.def.isBoss) 1 else 0
                )
                defeatedInWave++
                effects.add(
                    CombatEffect(
                        uid(),
                        if (e.def.isBoss) EffectKind.FIRE_BURST else EffectKind.DEATH_DUST,
                        e.x, e.y - 24f, 0f,
                        if (e.def.isBoss) 0.7f else 0.4f,
                        if (e.def.isBoss) 110f else 36f,
                        e.def.accentHex
                    )
                )
                spawnFloatingNumber("+$reward", e.x, e.y - 46f, 0xFFF5C84C, if (e.def.isBoss) 1.4f else 0.92f)
                pendingEvents.add(EngineEvent.ENEMY_DEATH)
                it.remove()
            }
        }
    }

    private fun onWaveCleared() {
        val wave = save.currentWave
        val isBoss = wave % 10 == 0
        val goldMult = computeGoldMultiplier()
        val waveGold = ((70 + wave * 32) * goldMult * if (isBoss) 2.2f else 1f).toInt()
        val waveGems = if (isBoss) 18 else if (wave % 5 == 0) 6 else 1
        val waveKnowledge = (if ("zal" in save.formationHeroIds) 3 else 1) + if (isBoss) 8 else 1
        val waveRelics = if (isBoss) 2 else 0

        lastRewardGold = waveGold
        lastRewardGems = waveGems
        lastRewardKnowledge = waveKnowledge
        lastRewardRelics = waveRelics

        save = save.copy(
            gold = save.gold + waveGold,
            gems = save.gems + waveGems,
            knowledge = save.knowledge + waveKnowledge,
            relics = save.relics + waveRelics,
            highestWave = max(save.highestWave, wave + 1)
        )
        bannerTextFa = if (isBoss) "پیروزی بزرگ! دیو شکست خورد" else "موج $wave پاکسازی شد!"
        bannerTextEn = if (isBoss) "Boss Defeated!" else "Wave $wave Cleared!"
        bannerTimer = 2.6f
        victoryHoldTimer = 1.6f
        phase = BattlePhase.WAVE_VICTORY
        pendingEvents.add(EngineEvent.WAVE_VICTORY)
    }

    fun proceedToNextWave() {
        startWave(save.currentWave + 1)
    }

    fun retryWave() {
        startWave(save.currentWave)
    }

    private fun updateEffectsAndNumbers(dt: Float) {
        val eIt = effects.listIterator()
        while (eIt.hasNext()) {
            val ef = eIt.next()
            val nAge = ef.age + dt
            if (nAge >= ef.duration) eIt.remove() else eIt.set(ef.copy(age = nAge))
        }
        val fIt = floatingNumbers.listIterator()
        while (fIt.hasNext()) {
            val fn = fIt.next()
            val nAge = fn.age + dt
            if (nAge >= fn.duration) fIt.remove() else fIt.set(fn.copy(age = nAge, y = fn.y - dt * 36f))
        }
    }

    private fun spawnFloatingNumber(text: String, x: Float, y: Float, colorHex: Long, scale: Float = 1f) {
        if (floatingNumbers.size > 48) floatingNumbers.removeAt(0)
        floatingNumbers.add(FloatingNumber(uid(), text, x, y, 0f, 0.85f, colorHex, scale))
    }

    // Castle hero slot world coordinates aligned to the multi-floor Persian castle balconies
    fun heroSlotWorldPos(slotIndex: Int): Pair<Float, Float> {
        val positions = listOf(
            234f to 222f,
            152f to 222f,
            234f to 300f,
            152f to 300f,
            92f to 222f,
            92f to 300f,
            196f to 162f,
            122f to 162f
        )
        return positions.getOrElse(slotIndex) { 160f to 240f }
    }

    // Upgrade & Progression actions
    fun upgradeCastle(category: UpgradeCategory): Boolean {
        val current = save.upgradeLevels[category] ?: 1
        if (category == UpgradeCategory.HERO_CAPACITY && current >= 4) return false
        val cost = GameCatalog.upgradeCost(category, current)
        if (save.gold < cost) return false
        val newLevels = save.upgradeLevels.toMutableMap().apply { put(category, current + 1) }
        save = save.copy(
            gold = save.gold - cost,
            upgradeLevels = newLevels,
            totalCastleUpgrades = save.totalCastleUpgrades + 1
        )
        val newMaxHp = computeCastleMaxHp()
        val hpGain = max(0f, newMaxHp - castle.maxHp)
        castle = castle.copy(maxHp = newMaxHp, hp = min(newMaxHp, castle.hp + hpGain))
        pendingEvents.add(EngineEvent.UPGRADE)
        return true
    }

    fun unlockHero(heroId: String): Boolean {
        if (heroId in save.ownedHeroIds) return false
        val def = GameCatalog.heroById[heroId] ?: return false
        if (save.gold < def.unlockGoldCost || save.gems < def.unlockGemCost) return false
        val maxSlots = GameCatalog.maxHeroSlotsForLevel(save.upgradeLevels[UpgradeCategory.HERO_CAPACITY] ?: 1)
        val newOwned = save.ownedHeroIds + heroId
        val newLevels = save.heroLevels + (heroId to 1)
        val newFormation = if (save.formationHeroIds.size < maxSlots) {
            save.formationHeroIds + heroId
        } else {
            save.formationHeroIds
        }
        save = save.copy(
            gold = save.gold - def.unlockGoldCost,
            gems = save.gems - def.unlockGemCost,
            ownedHeroIds = newOwned,
            heroLevels = newLevels,
            formationHeroIds = newFormation
        )
        syncHeroSlots()
        pendingEvents.add(EngineEvent.UPGRADE)
        return true
    }

    fun upgradeHero(heroId: String): Boolean {
        if (heroId !in save.ownedHeroIds) return false
        val def = GameCatalog.heroById[heroId] ?: return false
        val lv = save.heroLevels[heroId] ?: 1
        val cost = GameCatalog.heroUpgradeCost(def, lv)
        if (save.gold < cost) return false
        save = save.copy(
            gold = save.gold - cost,
            heroLevels = save.heroLevels + (heroId to (lv + 1))
        )
        pendingEvents.add(EngineEvent.UPGRADE)
        return true
    }

    fun toggleDeployHero(heroId: String): Boolean {
        if (heroId !in save.ownedHeroIds) return false
        val maxSlots = GameCatalog.maxHeroSlotsForLevel(save.upgradeLevels[UpgradeCategory.HERO_CAPACITY] ?: 1)
        val current = save.formationHeroIds
        val updated = if (heroId in current) {
            if (current.size <= 1) return false // Always keep at least 1 hero defending
            current - heroId
        } else {
            if (current.size >= maxSlots) return false
            current + heroId
        }
        save = save.copy(formationHeroIds = updated)
        syncHeroSlots()
        return true
    }

    fun buyOrEquipItem(equipId: String): Boolean {
        val def = GameCatalog.equipment.find { it.id == equipId } ?: return false
        if (equipId !in save.ownedEquipIds) {
            if (save.gold < def.priceGold || save.gems < def.priceGems) return false
            save = save.copy(
                gold = save.gold - def.priceGold,
                gems = save.gems - def.priceGems,
                ownedEquipIds = save.ownedEquipIds + equipId
            )
        }
        save = when (def.slot) {
            EquipSlot.WEAPON -> save.copy(equippedWeaponId = equipId)
            EquipSlot.ARMOR -> save.copy(equippedArmorId = equipId)
            EquipSlot.CHARM -> save.copy(equippedCharmId = equipId)
        }
        val newMaxHp = computeCastleMaxHp()
        castle = castle.copy(maxHp = newMaxHp, hp = min(newMaxHp, castle.hp))
        pendingEvents.add(EngineEvent.UPGRADE)
        return true
    }

    fun conquerTerritory(territoryId: String): Boolean {
        val def = GameCatalog.territories.find { it.id == territoryId } ?: return false
        if (territoryId in save.conqueredTerritoryIds) return false
        if (save.highestWave < def.requiredWave) return false
        save = save.copy(
            conqueredTerritoryIds = save.conqueredTerritoryIds + territoryId,
            gems = save.gems + def.rewardGems,
            knowledge = save.knowledge + def.rewardKnowledge,
            relics = save.relics + def.rewardRelics
        )
        pendingEvents.add(EngineEvent.GOLD_GAIN)
        return true
    }

    fun missionProgress(def: MissionDef): Int = when (def.kind) {
        MissionKind.KILL_ENEMIES -> save.totalKills
        MissionKind.CLEAR_WAVES -> save.highestWave
        MissionKind.USE_ABILITIES -> save.totalAbilitiesUsed
        MissionKind.UPGRADE_CASTLE -> save.totalCastleUpgrades
        MissionKind.DEFEAT_BOSS -> save.totalBossesDefeated
    }

    fun claimMission(missionId: String): Boolean {
        val def = GameCatalog.missions.find { it.id == missionId } ?: return false
        if (missionId in save.claimedMissionIds) return false
        if (missionProgress(def) < def.target) return false
        save = save.copy(
            gold = save.gold + def.rewardGold,
            gems = save.gems + def.rewardGems,
            knowledge = save.knowledge + def.rewardKnowledge,
            claimedMissionIds = save.claimedMissionIds + missionId
        )
        pendingEvents.add(EngineEvent.GOLD_GAIN)
        return true
    }

    fun achievementProgress(def: AchievementDef): Int = when (def.kind) {
        AchievementKind.REACH_WAVE -> save.highestWave
        AchievementKind.TOTAL_KILLS -> save.totalKills
        AchievementKind.OWN_HEROES -> save.ownedHeroIds.size
        AchievementKind.CONQUER_TERRITORIES -> save.conqueredTerritoryIds.size
        AchievementKind.CASTLE_STAGE -> GameCatalog.castleStageForSave(save)
    }

    fun claimAchievement(achId: String): Boolean {
        val def = GameCatalog.achievements.find { it.id == achId } ?: return false
        if (achId in save.claimedAchievementIds) return false
        if (achievementProgress(def) < def.target) return false
        save = save.copy(
            gems = save.gems + def.rewardGems,
            relics = save.relics + def.rewardRelics,
            claimedAchievementIds = save.claimedAchievementIds + achId
        )
        pendingEvents.add(EngineEvent.GOLD_GAIN)
        return true
    }

    fun computeOfflineIncomeGold(nowMs: Long): Long {
        if (save.lastSavedTimestampMs <= 0L || nowMs <= save.lastSavedTimestampMs) return 0L
        val elapsedSec = ((nowMs - save.lastSavedTimestampMs) / 1000L).coerceAtMost(8L * 3600L)
        if (elapsedSec < 30L) return 0L
        val territoryGoldPerHour = save.conqueredTerritoryIds.sumOf { id ->
            GameCatalog.territories.find { it.id == id }?.goldPerHour ?: 0
        }
        val basePerHour = 180 + (save.upgradeLevels[UpgradeCategory.GOLD_PRODUCTION] ?: 1) * 90 + territoryGoldPerHour
        return ((basePerHour * elapsedSec) / 3600L).coerceAtLeast(10L)
    }

    fun claimOfflineIncome(amount: Long) {
        if (amount > 0L) {
            save = save.copy(gold = save.gold + amount)
            pendingEvents.add(EngineEvent.GOLD_GAIN)
        }
    }

    fun updateSettings(
        isPersianRtl: Boolean = save.isPersianRtl,
        soundEnabled: Boolean = save.soundEnabled,
        screenShakeEnabled: Boolean = save.screenShakeEnabled
    ) {
        save = save.copy(
            isPersianRtl = isPersianRtl,
            soundEnabled = soundEnabled,
            screenShakeEnabled = screenShakeEnabled
        )
    }

    fun markSavedTimestamp(nowMs: Long) {
        save = save.copy(lastSavedTimestampMs = nowMs)
    }

    fun snapshot(): BattleSnapshot {
        val activeBoss = enemies.firstOrNull { it.def.isBoss }
        return BattleSnapshot(
            phase = phase,
            wave = save.currentWave,
            isBossWave = save.currentWave % 10 == 0,
            activeBossNameFa = activeBoss?.def?.nameFa,
            activeBossNameEn = activeBoss?.def?.nameEn,
            activeBossHpRatio = if (activeBoss != null && activeBoss.maxHp > 0f) {
                (activeBoss.hp / activeBoss.maxHp).coerceIn(0f, 1f)
            } else 0f,
            enemiesRemainingToSpawn = spawnQueue.size,
            totalWaveEnemies = max(1, totalWaveEnemies),
            defeatedInWave = defeatedInWave,
            castle = castle,
            castleStage = GameCatalog.castleStageForSave(save),
            heroSlots = heroSlots.toList(),
            enemies = enemies.toList(),
            projectiles = projectiles.toList(),
            effects = effects.toList(),
            floatingNumbers = floatingNumbers.toList(),
            speedMultiplier = speedMultiplier,
            isPaused = isPaused,
            screenShake = if (save.screenShakeEnabled) screenShake else 0f,
            animTime = animTime,
            lastWaveRewardGold = lastRewardGold,
            lastWaveRewardGems = lastRewardGems,
            lastWaveRewardKnowledge = lastRewardKnowledge,
            lastWaveRewardRelics = lastRewardRelics,
            battleBannerTextFa = if (bannerTimer > 0f) bannerTextFa else null,
            battleBannerTextEn = if (bannerTimer > 0f) bannerTextEn else null,
            battleBannerTimer = bannerTimer
        )
    }
}
