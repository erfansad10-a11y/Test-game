package com.example.game.model

enum class ScreenRoute {
    MENU,
    BATTLE,
    HEROES,
    CASTLE,
    INVENTORY,
    MAP,
    MISSIONS,
    SETTINGS
}

enum class HeroClass(val titleFa: String, val titleEn: String) {
    WARRIOR("جنگجو", "Warrior"),
    ARCHER("کماندار", "Archer"),
    GUARDIAN("نگهبان", "Guardian"),
    MAGE("جادوگر", "Mage"),
    SUPPORT("پشتیبان", "Support"),
    COMMANDER("فرمانده", "Commander"),
    ASSASSIN("نهان‌کار", "Assassin"),
    MYSTIC("عارف", "Mystic")
}

enum class Rarity(val titleFa: String, val titleEn: String, val colorHex: Long) {
    COMMON("معمولی", "Common", 0xFFC6A77B),
    RARE("کمیاب", "Rare", 0xFF269D98),
    EPIC("حماسی", "Epic", 0xFF9D6FE6),
    LEGENDARY("افسانه‌ای", "Legendary", 0xFFE86A33),
    MYTHIC("اسطوره‌ای", "Mythic", 0xFFD6AD55)
}

enum class AbilityType {
    SHOCKWAVE,
    PIERCING_ARROW,
    CASTLE_SHIELD,
    HEAL_SUPPORT,
    DAMAGE_BANNER,
    RESOURCE_SURGE,
    FIRE_STORM,
    FREEZE_MIST
}

enum class UpgradeCategory(val titleFa: String, val titleEn: String, val descFa: String, val descEn: String) {
    CASTLE_HP("استحکام دژ", "Castle Health", "افزایش جان دژ", "Boosts max castle HP"),
    ARCHER_DAMAGE("قدرت کمانداران", "Archer Damage", "افزایش آسیب تیرهای دژ", "Boosts castle archer damage"),
    ARCHER_SPEED("سرعت تیراندازی", "Archer Speed", "کاهش زمان بین تیرها", "Faster archer fire rate"),
    HERO_CAPACITY("ظرفیت قهرمانان", "Hero Capacity", "باز کردن جایگاه قهرمان", "Unlocks battle hero slots"),
    DEFENSE_POWER("قدرت دفاعی", "Defensive Power", "کاهش آسیب دشمنان", "Reduces incoming damage"),
    GOLD_PRODUCTION("تولید طلا", "Gold Production", "درآمد طلای بیشتر", "More wave & offline gold")
}

enum class EquipSlot(val titleFa: String, val titleEn: String) {
    WEAPON("سلاح", "Weapon"),
    ARMOR("زره", "Armor"),
    CHARM("نشان", "Charm")
}

enum class EnemyVisualKind {
    RAIDER,
    SHIELDBEARER,
    NOMAD_ARCHER,
    SHADOW,
    LANCER,
    FIRE_SHAMAN,
    WAR_RAM,
    STONE_GOLEM,
    CATAPHRACT,
    DJINN,
    BOSS_ZAHHAK,
    BOSS_WHITE_DIV,
    BOSS_AKVAN,
    BOSS_AFRASIAB,
    BOSS_BRASS_BULL,
    BOSS_AZHI_DAHAKA
}

data class HeroDef(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val heroClass: HeroClass,
    val rarity: Rarity,
    val baseHp: Float,
    val baseDamage: Float,
    val attackSpeed: Float, // attacks per second
    val passiveFa: String,
    val passiveEn: String,
    val activeNameFa: String,
    val activeNameEn: String,
    val activeDescFa: String,
    val activeDescEn: String,
    val abilityType: AbilityType,
    val cooldownSec: Float,
    val baseUpgradeCost: Int,
    val unlockGemCost: Int,
    val unlockGoldCost: Int,
    val accentHex: Long,
    val secondaryHex: Long,
    val startsOwned: Boolean = false
)

data class EnemyDef(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val visual: EnemyVisualKind,
    val baseHp: Float,
    val speed: Float, // world units per second
    val damage: Float,
    val attackRange: Float,
    val attackCooldown: Float,
    val goldReward: Int,
    val isRanged: Boolean = false,
    val isBoss: Boolean = false,
    val primaryHex: Long,
    val accentHex: Long,
    val scale: Float = 1f
)

data class EquipmentDef(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val slot: EquipSlot,
    val rarity: Rarity,
    val damageBonusPct: Float = 0f,
    val hpBonusPct: Float = 0f,
    val speedBonusPct: Float = 0f,
    val goldBonusPct: Float = 0f,
    val defenseFlat: Float = 0f,
    val priceGold: Int = 250,
    val priceGems: Int = 0
)

data class TerritoryDef(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val requiredWave: Int,
    val normX: Float, // 0..1 on world map
    val normY: Float, // 0..1 on world map
    val goldPerHour: Int,
    val rewardGems: Int,
    val rewardKnowledge: Int,
    val rewardRelics: Int
)

data class MissionDef(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val target: Int,
    val rewardGold: Int,
    val rewardGems: Int,
    val rewardKnowledge: Int,
    val kind: MissionKind
)

enum class MissionKind {
    KILL_ENEMIES,
    CLEAR_WAVES,
    USE_ABILITIES,
    UPGRADE_CASTLE,
    DEFEAT_BOSS
}

data class AchievementDef(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val target: Int,
    val rewardGems: Int,
    val rewardRelics: Int,
    val kind: AchievementKind
)

enum class AchievementKind {
    REACH_WAVE,
    TOTAL_KILLS,
    OWN_HEROES,
    CONQUER_TERRITORIES,
    CASTLE_STAGE
}

// Runtime battlefield entities
data class EnemyEntity(
    val uid: Long,
    val def: EnemyDef,
    val x: Float,
    val y: Float,
    val hp: Float,
    val maxHp: Float,
    val attackTimer: Float = 0f,
    val hitFlash: Float = 0f,
    val slowTimer: Float = 0f,
    val knockbackVx: Float = 0f,
    val walkPhase: Float = 0f
)

enum class ProjectileKind {
    ARROW,
    PIERCING_BEAM,
    FIRE_ORB,
    TURQUOISE_BOLT,
    GOLDEN_SPEAR,
    ENEMY_ARROW,
    METEOR
}

data class Projectile(
    val uid: Long,
    val kind: ProjectileKind,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val gravity: Float,
    val damage: Float,
    val isCrit: Boolean = false,
    val isEnemy: Boolean = false,
    val pierceLeft: Int = 1,
    val hitUids: Set<Long> = emptySet(),
    val targetY: Float = 392f,
    val radius: Float = 14f,
    val colorHex: Long = 0xFFD6AD55
)

enum class EffectKind {
    SHOCKWAVE,
    SPARK,
    HEAL_FEATHER,
    SHIELD_PULSE,
    BANNER_AURA,
    FIRE_BURST,
    FROST_RING,
    GOLD_BURST,
    DEATH_DUST
}

data class CombatEffect(
    val uid: Long,
    val kind: EffectKind,
    val x: Float,
    val y: Float,
    val age: Float,
    val duration: Float,
    val maxRadius: Float = 60f,
    val colorHex: Long = 0xFFD6AD55
)

data class FloatingNumber(
    val uid: Long,
    val text: String,
    val x: Float,
    val y: Float,
    val age: Float,
    val duration: Float = 0.85f,
    val colorHex: Long = 0xFFEFE6D4,
    val scale: Float = 1f
)

data class HeroSlotRuntime(
    val slotIndex: Int,
    val heroId: String,
    val cooldownRemaining: Float = 0f,
    val maxCooldown: Float = 10f,
    val attackTimer: Float = 0f,
    val recoilAnim: Float = 0f
)

enum class BattlePhase {
    PREPARING,
    FIGHTING,
    WAVE_VICTORY,
    DEFEAT
}

data class CastleState(
    val hp: Float,
    val maxHp: Float,
    val mana: Float = 100f,
    val maxMana: Float = 100f,
    val shieldHp: Float = 0f,
    val shieldTimer: Float = 0f,
    val bannerTimer: Float = 0f,
    val resourceSurgeTimer: Float = 0f,
    val archerTimer: Float = 0f,
    val hitFlash: Float = 0f
)

data class BattleSnapshot(
    val phase: BattlePhase,
    val wave: Int,
    val isBossWave: Boolean,
    val activeBossNameFa: String?,
    val activeBossNameEn: String?,
    val activeBossHpRatio: Float,
    val enemiesRemainingToSpawn: Int,
    val totalWaveEnemies: Int,
    val defeatedInWave: Int,
    val castle: CastleState,
    val castleStage: Int,
    val heroSlots: List<HeroSlotRuntime>,
    val enemies: List<EnemyEntity>,
    val projectiles: List<Projectile>,
    val effects: List<CombatEffect>,
    val floatingNumbers: List<FloatingNumber>,
    val speedMultiplier: Int,
    val isPaused: Boolean,
    val screenShake: Float,
    val animTime: Float = 0f,
    val lastWaveRewardGold: Int = 0,
    val lastWaveRewardGems: Int = 0,
    val lastWaveRewardKnowledge: Int = 0,
    val lastWaveRewardRelics: Int = 0,
    val battleBannerTextFa: String? = null,
    val battleBannerTextEn: String? = null,
    val battleBannerTimer: Float = 0f
)

data class SaveState(
    val gold: Long = 450L,
    val gems: Int = 35,
    val knowledge: Int = 15,
    val relics: Int = 2,
    val currentWave: Int = 1,
    val highestWave: Int = 1,
    val upgradeLevels: Map<UpgradeCategory, Int> = UpgradeCategory.entries.associateWith { 1 },
    val ownedHeroIds: Set<String> = emptySet(),
    val heroLevels: Map<String, Int> = emptyMap(),
    val formationHeroIds: List<String> = emptyList(),
    val ownedEquipIds: Set<String> = setOf("eq_bronze_bow"),
    val equippedWeaponId: String? = "eq_bronze_bow",
    val equippedArmorId: String? = null,
    val equippedCharmId: String? = null,
    val conqueredTerritoryIds: Set<String> = emptySet(),
    val claimedAchievementIds: Set<String> = emptySet(),
    val claimedMissionIds: Set<String> = emptySet(),
    val totalKills: Int = 0,
    val totalAbilitiesUsed: Int = 0,
    val totalCastleUpgrades: Int = 0,
    val totalBossesDefeated: Int = 0,
    val isPersianRtl: Boolean = true,
    val soundEnabled: Boolean = true,
    val screenShakeEnabled: Boolean = true,
    val lastSavedTimestampMs: Long = 0L
)
