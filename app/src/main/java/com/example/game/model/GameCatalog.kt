package com.example.game.model

object GameCatalog {

    val heroes: List<HeroDef> = listOf(
        HeroDef(
            id = "rostam",
            nameFa = "رستم",
            nameEn = "Rostam",
            heroClass = HeroClass.WARRIOR,
            rarity = Rarity.MYTHIC,
            baseHp = 950f, baseDamage = 48f, attackSpeed = 0.85f,
            passiveFa = "+۱۸٪ آسیب در برابر دیوها", passiveEn = "+18% dmg vs bosses & brutes",
            activeNameFa = "موج تهمتن", activeNameEn = "Rostam's Shockwave",
            activeDescFa = "موج لرزه‌گیر که دشمنان نزدیک را آسیب می‌زند و پس می‌راند.",
            activeDescEn = "Powerful shockwave damaging and knocking back enemies.",
            abilityType = AbilityType.SHOCKWAVE, cooldownSec = 9f,
            baseUpgradeCost = 80, unlockGemCost = 0, unlockGoldCost = 0,
            accentHex = 0xFFD6AD55, secondaryHex = 0xFF8C2937, startsOwned = true
        ),
        HeroDef(
            id = "arash",
            nameFa = "آرش",
            nameEn = "Arash",
            heroClass = HeroClass.ARCHER,
            rarity = Rarity.MYTHIC,
            baseHp = 520f, baseDamage = 44f, attackSpeed = 1.25f,
            passiveFa = "+۱۵٪ شانس ضربه حیاتی", passiveEn = "+15% critical hit chance",
            activeNameFa = "تیر کمانگیر", activeNameEn = "Piercing Arrow",
            activeDescFa = "تیری آتشین و دوربرد که از تمام دشمنان می‌گذرد.",
            activeDescEn = "Long-range blazing arrow piercing every enemy.",
            abilityType = AbilityType.PIERCING_ARROW, cooldownSec = 8f,
            baseUpgradeCost = 75, unlockGemCost = 0, unlockGoldCost = 0,
            accentHex = 0xFF269D98, secondaryHex = 0xFFD6AD55, startsOwned = true
        ),
        HeroDef(
            id = "esfandiar",
            nameFa = "اسفندیار",
            nameEn = "Esfandiar",
            heroClass = HeroClass.GUARDIAN,
            rarity = Rarity.LEGENDARY,
            baseHp = 1100f, baseDamage = 32f, attackSpeed = 0.78f,
            passiveFa = "رویین‌تنی: +۱۰٪ کاهش آسیب دژ", passiveEn = "Invulnerable aura: -10% castle dmg",
            activeNameFa = "سپر رویین‌تن", activeNameEn = "Bronze Shield",
            activeDescFa = "سپری موقت و نیرومند برای محافظت از دژ می‌سازد.",
            activeDescEn = "Grants a strong temporary shield for the castle.",
            abilityType = AbilityType.CASTLE_SHIELD, cooldownSec = 13f,
            baseUpgradeCost = 75, unlockGemCost = 0, unlockGoldCost = 0,
            accentHex = 0xFF56CCF2, secondaryHex = 0xFF173C63, startsOwned = true
        ),
        HeroDef(
            id = "simorgh",
            nameFa = "سیمرغ",
            nameEn = "Simorgh",
            heroClass = HeroClass.SUPPORT,
            rarity = Rarity.MYTHIC,
            baseHp = 680f, baseDamage = 30f, attackSpeed = 1.0f,
            passiveFa = "احیای آرام جان دژ", passiveEn = "Slowly regenerates castle HP",
            activeNameFa = "پرِ سیمرغ", activeNameEn = "Golden Feather",
            activeDescFa = "جان دژ را بازیابی کرده و نور شفا می‌فرستد.",
            activeDescEn = "Restores castle health with golden feathers.",
            abilityType = AbilityType.HEAL_SUPPORT, cooldownSec = 12f,
            baseUpgradeCost = 80, unlockGemCost = 0, unlockGoldCost = 0,
            accentHex = 0xFF4ADE80, secondaryHex = 0xFFD6AD55, startsOwned = true
        ),
        HeroDef(
            id = "kaveh",
            nameFa = "کاوه",
            nameEn = "Kaveh",
            heroClass = HeroClass.COMMANDER,
            rarity = Rarity.LEGENDARY,
            baseHp = 780f, baseDamage = 36f, attackSpeed = 0.9f,
            passiveFa = "+۸٪ آسیب همه‌ی هم‌رزمان", passiveEn = "+8% allied damage aura",
            activeNameFa = "درفش کاویانی", activeNameEn = "Royal Banner",
            activeDescFa = "درفش را برافراشته و آسیب همه‌ی نیروها را بالا می‌برد.",
            activeDescEn = "Raises Derafsh Kaviani boosting all allied damage.",
            abilityType = AbilityType.DAMAGE_BANNER, cooldownSec = 14f,
            baseUpgradeCost = 75, unlockGemCost = 0, unlockGoldCost = 0,
            accentHex = 0xFFC23B4E, secondaryHex = 0xFFD6AD55, startsOwned = true
        ),
        HeroDef(
            id = "jamshid",
            nameFa = "جمشید",
            nameEn = "Jamshid",
            heroClass = HeroClass.COMMANDER,
            rarity = Rarity.MYTHIC,
            baseHp = 720f, baseDamage = 34f, attackSpeed = 0.95f,
            passiveFa = "+۱۵٪ طلای موج‌ها", passiveEn = "+15% wave gold gain",
            activeNameFa = "جام جم", activeNameEn = "Royal Bounty",
            activeDescFa = "تولید طلا و دانش را موقتاً افزایش می‌دهد.",
            activeDescEn = "Surges resource generation & grants instant gold.",
            abilityType = AbilityType.RESOURCE_SURGE, cooldownSec = 15f,
            baseUpgradeCost = 90, unlockGemCost = 15, unlockGoldCost = 400,
            accentHex = 0xFFF5C84C, secondaryHex = 0xFF173C63
        ),
        HeroDef(
            id = "sohrab",
            nameFa = "سهراب",
            nameEn = "Sohrab",
            heroClass = HeroClass.WARRIOR,
            rarity = Rarity.EPIC,
            baseHp = 760f, baseDamage = 40f, attackSpeed = 1.05f,
            passiveFa = "سرعت حمله بالا در خط دفاع", passiveEn = "Agile warrior strike speed",
            activeNameFa = "خیزش جوانی", activeNameEn = "Valor Banner",
            activeDescFa = "آسیب نیروها را با فریاد نبرد افزایش می‌دهد.",
            activeDescEn = "Inspires all defenders with bonus damage.",
            abilityType = AbilityType.DAMAGE_BANNER, cooldownSec = 12f,
            baseUpgradeCost = 65, unlockGemCost = 0, unlockGoldCost = 500,
            accentHex = 0xFFE86A33, secondaryHex = 0xFFC6A77B
        ),
        HeroDef(
            id = "zal",
            nameFa = "زال",
            nameEn = "Zal",
            heroClass = HeroClass.MYSTIC,
            rarity = Rarity.LEGENDARY,
            baseHp = 610f, baseDamage = 34f, attackSpeed = 1.0f,
            passiveFa = "دانش باستانی بیشتر", passiveEn = "Grants bonus knowledge each wave",
            activeNameFa = "نیایش سپید", activeNameEn = "White Blessing",
            activeDescFa = "با ندای سپید جان دژ را درمان می‌کند.",
            activeDescEn = "Mends the castle with ancient wisdom.",
            abilityType = AbilityType.HEAL_SUPPORT, cooldownSec = 11f,
            baseUpgradeCost = 70, unlockGemCost = 10, unlockGoldCost = 550,
            accentHex = 0xFFEFE6D4, secondaryHex = 0xFF269D98
        ),
        HeroDef(
            id = "fereydun",
            nameFa = "فریدون",
            nameEn = "Fereydun",
            heroClass = HeroClass.GUARDIAN,
            rarity = Rarity.MYTHIC,
            baseHp = 1050f, baseDamage = 45f, attackSpeed = 0.8f,
            passiveFa = "گرز گاوسر ضد دیو", passiveEn = "Ox-headed mace power",
            activeNameFa = "حصار فریدون", activeNameEn = "Royal Aegis",
            activeDescFa = "سپری بزرگ از فرّه ایزدی گرداگرد دژ می‌کشد.",
            activeDescEn = "Surrounds the fortress in a massive shield.",
            abilityType = AbilityType.CASTLE_SHIELD, cooldownSec = 14f,
            baseUpgradeCost = 95, unlockGemCost = 20, unlockGoldCost = 850,
            accentHex = 0xFFD6AD55, secondaryHex = 0xFF173C63
        ),
        HeroDef(
            id = "siavash",
            nameFa = "سیاوش",
            nameEn = "Siavash",
            heroClass = HeroClass.MAGE,
            rarity = Rarity.EPIC,
            baseHp = 580f, baseDamage = 42f, attackSpeed = 1.05f,
            passiveFa = "تیرهای آتشین پاک", passiveEn = "Hurls purifying fire orbs",
            activeNameFa = "آذرخش پاکی", activeNameEn = "Sacred Firestorm",
            activeDescFa = "بارانی از شهاب‌های آتشین بر سر دشمنان می‌ریزد.",
            activeDescEn = "Rains fiery meteors across enemy ranks.",
            abilityType = AbilityType.FIRE_STORM, cooldownSec = 11f,
            baseUpgradeCost = 70, unlockGemCost = 12, unlockGoldCost = 600,
            accentHex = 0xFFFF6B35, secondaryHex = 0xFFD6AD55
        ),
        HeroDef(
            id = "bijan",
            nameFa = "بیژن",
            nameEn = "Bijan",
            heroClass = HeroClass.ASSASSIN,
            rarity = Rarity.RARE,
            baseHp = 540f, baseDamage = 38f, attackSpeed = 1.35f,
            passiveFa = "ضربه‌های تند و پیاپی", passiveEn = "Rapid shadow strikes",
            activeNameFa = "مه البرز", activeNameEn = "Alborz Frost Mist",
            activeDescFa = "سرعت دشمنان را کم کرده و آسیب می‌زند.",
            activeDescEn = "Chills and slows all enemies on the field.",
            abilityType = AbilityType.FREEZE_MIST, cooldownSec = 11f,
            baseUpgradeCost = 55, unlockGemCost = 0, unlockGoldCost = 380,
            accentHex = 0xFF42C4BE, secondaryHex = 0xFF173C63
        ),
        HeroDef(
            id = "giv",
            nameFa = "گیو",
            nameEn = "Giv",
            heroClass = HeroClass.ARCHER,
            rarity = Rarity.RARE,
            baseHp = 560f, baseDamage = 31f, attackSpeed = 1.2f,
            passiveFa = "نشانه دقیق روی دشمنان سریع", passiveEn = "Tracks swift raiders accurately",
            activeNameFa = "پیکان رهایی", activeNameEn = "Swift Piercer",
            activeDescFa = "تیر شکافنده سریع به سوی صف دشمن شلیک می‌کند.",
            activeDescEn = "Fires a swift piercing bolt through enemies.",
            abilityType = AbilityType.PIERCING_ARROW, cooldownSec = 9f,
            baseUpgradeCost = 50, unlockGemCost = 0, unlockGoldCost = 350,
            accentHex = 0xFF269D98, secondaryHex = 0xFFEFE6D4
        ),
        HeroDef(
            id = "gordafarid",
            nameFa = "گردآفرید",
            nameEn = "Gordafarid",
            heroClass = HeroClass.ARCHER,
            rarity = Rarity.EPIC,
            baseHp = 600f, baseDamage = 39f, attackSpeed = 1.3f,
            passiveFa = "دفاع بی‌باکانه از برج", passiveEn = "Fearless rampart marksman",
            activeNameFa = "تیر دژبان", activeNameEn = "Fortress Lance",
            activeDescFa = "تیری نیرومند صف دشمنان را می‌شکافد.",
            activeDescEn = "Launches a piercing arrow down the entire lane.",
            abilityType = AbilityType.PIERCING_ARROW, cooldownSec = 8.5f,
            baseUpgradeCost = 68, unlockGemCost = 10, unlockGoldCost = 520,
            accentHex = 0xFFC23B4E, secondaryHex = 0xFF269D98
        ),
        HeroDef(
            id = "kay_khosrow",
            nameFa = "کیخسرو",
            nameEn = "Kay Khosrow",
            heroClass = HeroClass.COMMANDER,
            rarity = Rarity.MYTHIC,
            baseHp = 840f, baseDamage = 46f, attackSpeed = 0.92f,
            passiveFa = "فرماندهی سلطنتی +۱۰٪ آسیب", passiveEn = "Royal command: +10% squad dmg",
            activeNameFa = "فرمان شاهی", activeNameEn = "Sovereign Decree",
            activeDescFa = "همه‌ی قهرمانان و کمانداران را برای نبرد برمی‌انگیزد.",
            activeDescEn = "Empowers all defenders with massive damage boost.",
            abilityType = AbilityType.DAMAGE_BANNER, cooldownSec = 13f,
            baseUpgradeCost = 95, unlockGemCost = 22, unlockGoldCost = 900,
            accentHex = 0xFFD6AD55, secondaryHex = 0xFF269D98
        ),
        HeroDef(
            id = "houshang",
            nameFa = "هوشنگ",
            nameEn = "Houshang",
            heroClass = HeroClass.MAGE,
            rarity = Rarity.RARE,
            baseHp = 540f, baseDamage = 33f, attackSpeed = 0.95f,
            passiveFa = "کشف آتش و آهن", passiveEn = "Forges stronger gold income",
            activeNameFa = "شراره گنج", activeNameEn = "Forge Bounty",
            activeDescFa = "طلای فوری تولید کرده و درآمد را افزایش می‌دهد.",
            activeDescEn = "Grants instant gold and boosts wave yield.",
            abilityType = AbilityType.RESOURCE_SURGE, cooldownSec = 14f,
            baseUpgradeCost = 52, unlockGemCost = 0, unlockGoldCost = 360,
            accentHex = 0xFFF5A623, secondaryHex = 0xFF8C2937
        ),
        HeroDef(
            id = "bahman",
            nameFa = "بهمن",
            nameEn = "Bahman",
            heroClass = HeroClass.WARRIOR,
            rarity = Rarity.EPIC,
            baseHp = 860f, baseDamage = 43f, attackSpeed = 0.88f,
            passiveFa = "مقاومت بالا در برابر موج‌ها", passiveEn = "High frontline impact",
            activeNameFa = "غرش کیانی", activeNameEn = "Kayanian Quake",
            activeDescFa = "موج ضربه‌ای سنگین دشمنان را به عقب می‌راند.",
            activeDescEn = "Sends enemies flying back with a shockwave.",
            abilityType = AbilityType.SHOCKWAVE, cooldownSec = 10f,
            baseUpgradeCost = 66, unlockGemCost = 8, unlockGoldCost = 480,
            accentHex = 0xFFD6AD55, secondaryHex = 0xFF173C63
        ),
        HeroDef(
            id = "iraj",
            nameFa = "ایرج",
            nameEn = "Iraj",
            heroClass = HeroClass.MYSTIC,
            rarity = Rarity.RARE,
            baseHp = 590f, baseDamage = 35f, attackSpeed = 1.0f,
            passiveFa = "نور مهر در برابر تاریکی", passiveEn = "Radiant bolts pierce shadows",
            activeNameFa = "آتش مهر", activeNameEn = "Solar Rain",
            activeDescFa = "گلوله‌های نورانی آتشین بر میدان می‌بارد.",
            activeDescEn = "Calls down blazing solar fire across foes.",
            abilityType = AbilityType.FIRE_STORM, cooldownSec = 11.5f,
            baseUpgradeCost = 54, unlockGemCost = 0, unlockGoldCost = 390,
            accentHex = 0xFFF0D28A, secondaryHex = 0xFF269D98
        ),
        HeroDef(
            id = "mani",
            nameFa = "مانی",
            nameEn = "Mani",
            heroClass = HeroClass.SUPPORT,
            rarity = Rarity.COMMON,
            baseHp = 500f, baseDamage = 24f, attackSpeed = 1.05f,
            passiveFa = "نگارگری و دانش بیشتر", passiveEn = "Extra knowledge from waves",
            activeNameFa = "گنجینه دانش", activeNameEn = "Scroll of Wealth",
            activeDescFa = "طلا و دانش را برای ارتقا افزایش می‌دهد.",
            activeDescEn = "Generates bonus gold and knowledge.",
            abilityType = AbilityType.RESOURCE_SURGE, cooldownSec = 13f,
            baseUpgradeCost = 42, unlockGemCost = 0, unlockGoldCost = 220,
            accentHex = 0xFFC6A77B, secondaryHex = 0xFF269D98
        ),
        HeroDef(
            id = "bahar",
            nameFa = "بهار",
            nameEn = "Bahar",
            heroClass = HeroClass.SUPPORT,
            rarity = Rarity.RARE,
            baseHp = 560f, baseDamage = 27f, attackSpeed = 1.08f,
            passiveFa = "نسیم بهاری شفابخش", passiveEn = "Gentle restorative breeze",
            activeNameFa = "باران بهار", activeNameEn = "Spring Renewal",
            activeDescFa = "دژ را با طراوت بهاری درمان می‌کند.",
            activeDescEn = "Heals castle walls with renewal energy.",
            abilityType = AbilityType.HEAL_SUPPORT, cooldownSec = 10.5f,
            baseUpgradeCost = 48, unlockGemCost = 0, unlockGoldCost = 320,
            accentHex = 0xFF4ADE80, secondaryHex = 0xFF269D98
        ),
        HeroDef(
            id = "tur",
            nameFa = "تور",
            nameEn = "Tur",
            heroClass = HeroClass.GUARDIAN,
            rarity = Rarity.COMMON,
            baseHp = 790f, baseDamage = 26f, attackSpeed = 0.8f,
            passiveFa = "سپر آهنین مرزها", passiveEn = "Sturdy frontier defense",
            activeNameFa = "سد سنگین", activeNameEn = "Iron Bulwark",
            activeDescFa = "سپر دفاعی کوتاه اما محکم ایجاد می‌کند.",
            activeDescEn = "Deploys a sturdy protective shield.",
            abilityType = AbilityType.CASTLE_SHIELD, cooldownSec = 12f,
            baseUpgradeCost = 44, unlockGemCost = 0, unlockGoldCost = 240,
            accentHex = 0xFF8A99AD, secondaryHex = 0xFF8C2937
        ),
        HeroDef(
            id = "siamak",
            nameFa = "سیامک",
            nameEn = "Siamak",
            heroClass = HeroClass.WARRIOR,
            rarity = Rarity.COMMON,
            baseHp = 650f, baseDamage = 30f, attackSpeed = 0.95f,
            passiveFa = "شجاعت نخستین شاهزادگان", passiveEn = "Bold first strike damage",
            activeNameFa = "آتشکده نخست", activeNameEn = "First Flame",
            activeDescFa = "شعله‌های آتش بر سر صف نخست می‌ریزد.",
            activeDescEn = "Calls a volley of embers on enemies.",
            abilityType = AbilityType.FIRE_STORM, cooldownSec = 10.5f,
            baseUpgradeCost = 40, unlockGemCost = 0, unlockGoldCost = 200,
            accentHex = 0xFFE86A33, secondaryHex = 0xFFD6AD55
        ),
        HeroDef(
            id = "garsivaz",
            nameFa = "گرسیوز",
            nameEn = "Garsivaz",
            heroClass = HeroClass.ASSASSIN,
            rarity = Rarity.EPIC,
            baseHp = 590f, baseDamage = 44f, attackSpeed = 1.28f,
            passiveFa = "ضربه غافلگیرکننده قدرتمند", passiveEn = "High ambush crit multiplier",
            activeNameFa = "تندباد تیغ", activeNameEn = "Blade Tempest",
            activeDescFa = "موجی برنده صف دشمنان را درهم می‌کوبد.",
            activeDescEn = "Unleashes a violent shockwave slash.",
            abilityType = AbilityType.SHOCKWAVE, cooldownSec = 9.5f,
            baseUpgradeCost = 64, unlockGemCost = 8, unlockGoldCost = 470,
            accentHex = 0xFF9D6FE6, secondaryHex = 0xFF8C2937
        ),
        HeroDef(
            id = "paridokht",
            nameFa = "پریدخت",
            nameEn = "Paridokht",
            heroClass = HeroClass.MYSTIC,
            rarity = Rarity.LEGENDARY,
            baseHp = 620f, baseDamage = 38f, attackSpeed = 1.15f,
            passiveFa = "جادوی فیروزه‌ای محافظ", passiveEn = "Mystic turquoise blessing",
            activeNameFa = "افسون فیروزه", activeNameEn = "Turquoise Grace",
            activeDescFa = "جان دژ را به سرعت احیا می‌کند.",
            activeDescEn = "Restores substantial castle vitality.",
            abilityType = AbilityType.HEAL_SUPPORT, cooldownSec = 11.5f,
            baseUpgradeCost = 78, unlockGemCost = 14, unlockGoldCost = 680,
            accentHex = 0xFF269D98, secondaryHex = 0xFF9D6FE6
        ),
        HeroDef(
            id = "gorgsaar",
            nameFa = "گرگسار",
            nameEn = "Gorgsaar",
            heroClass = HeroClass.ASSASSIN,
            rarity = Rarity.EPIC,
            baseHp = 640f, baseDamage = 41f, attackSpeed = 1.22f,
            passiveFa = "شکار در یخبندان", passiveEn = "Deals extra dmg to slowed foes",
            activeNameFa = "سرمای توران", activeNameEn = "Turan Chill",
            activeDescFa = "همه دشمنان را یخ‌زده و کند می‌کند.",
            activeDescEn = "Freezes and slows enemy movement speed.",
            abilityType = AbilityType.FREEZE_MIST, cooldownSec = 10f,
            baseUpgradeCost = 66, unlockGemCost = 10, unlockGoldCost = 540,
            accentHex = 0xFF56CCF2, secondaryHex = 0xFF28303E
        )
    )

    val heroById: Map<String, HeroDef> = heroes.associateBy { it.id }

    // 10 Regular Enemy Types
    val regularEnemies: List<EnemyDef> = listOf(
        EnemyDef(
            id = "raider", nameFa = "غارتگر بیابان", nameEn = "Desert Raider",
            visual = EnemyVisualKind.RAIDER, baseHp = 58f, speed = 56f,
            damage = 9f, attackRange = 18f, attackCooldown = 1.25f, goldReward = 14,
            primaryHex = 0xFFA67B51, accentHex = 0xFF8C2937, scale = 0.95f
        ),
        EnemyDef(
            id = "shieldbearer", nameFa = "سپربدار تورانی", nameEn = "Shieldbearer",
            visual = EnemyVisualKind.SHIELDBEARER, baseHp = 118f, speed = 40f,
            damage = 12f, attackRange = 18f, attackCooldown = 1.5f, goldReward = 22,
            primaryHex = 0xFF5E6B7A, accentHex = 0xFFD6AD55, scale = 1.05f
        ),
        EnemyDef(
            id = "nomad_archer", nameFa = "کماندار صحرا", nameEn = "Nomad Archer",
            visual = EnemyVisualKind.NOMAD_ARCHER, baseHp = 52f, speed = 48f,
            damage = 10f, attackRange = 220f, attackCooldown = 2.0f, goldReward = 19,
            isRanged = true, primaryHex = 0xFF7B4A3A, accentHex = 0xFFC6A77B, scale = 0.95f
        ),
        EnemyDef(
            id = "shadow", nameFa = "سایه‌رو", nameEn = "Shadow Stalker",
            visual = EnemyVisualKind.SHADOW, baseHp = 68f, speed = 82f,
            damage = 14f, attackRange = 16f, attackCooldown = 0.95f, goldReward = 24,
            primaryHex = 0xFF3A354F, accentHex = 0xFF9D6FE6, scale = 0.95f
        ),
        EnemyDef(
            id = "lancer", nameFa = "نیزه‌دار آهنین", nameEn = "Iron Lancer",
            visual = EnemyVisualKind.LANCER, baseHp = 140f, speed = 50f,
            damage = 16f, attackRange = 26f, attackCooldown = 1.35f, goldReward = 28,
            primaryHex = 0xFF6B7785, accentHex = 0xFFC23B4E, scale = 1.1f
        ),
        EnemyDef(
            id = "fire_shaman", nameFa = "جادوگر آتش", nameEn = "Fire Shaman",
            visual = EnemyVisualKind.FIRE_SHAMAN, baseHp = 92f, speed = 42f,
            damage = 18f, attackRange = 260f, attackCooldown = 2.2f, goldReward = 32,
            isRanged = true, primaryHex = 0xFF8C2937, accentHex = 0xFFFF8833, scale = 1.0f
        ),
        EnemyDef(
            id = "war_ram", nameFa = "دژکوب چوبی", nameEn = "Siege Ram",
            visual = EnemyVisualKind.WAR_RAM, baseHp = 260f, speed = 32f,
            damage = 34f, attackRange = 22f, attackCooldown = 2.3f, goldReward = 44,
            primaryHex = 0xFF6B4F35, accentHex = 0xFFD6AD55, scale = 1.25f
        ),
        EnemyDef(
            id = "stone_golem", nameFa = "غول سنگی", nameEn = "Stone Golem",
            visual = EnemyVisualKind.STONE_GOLEM, baseHp = 310f, speed = 28f,
            damage = 28f, attackRange = 22f, attackCooldown = 2.1f, goldReward = 50,
            primaryHex = 0xFF6D7075, accentHex = 0xFF269D98, scale = 1.3f
        ),
        EnemyDef(
            id = "cataphract", nameFa = "سوار زره‌پوش", nameEn = "Armored Cataphract",
            visual = EnemyVisualKind.CATAPHRACT, baseHp = 220f, speed = 64f,
            damage = 22f, attackRange = 24f, attackCooldown = 1.25f, goldReward = 46,
            primaryHex = 0xFF47525E, accentHex = 0xFFD6AD55, scale = 1.22f
        ),
        EnemyDef(
            id = "djinn", nameFa = "جن طوفان", nameEn = "Storm Djinn",
            visual = EnemyVisualKind.DJINN, baseHp = 155f, speed = 72f,
            damage = 20f, attackRange = 190f, attackCooldown = 1.75f, goldReward = 42,
            isRanged = true, primaryHex = 0xFF269D98, accentHex = 0xFF42C4BE, scale = 1.1f
        )
    )

    // 6 Mythical Bosses (appear every 10 waves)
    val bosses: List<EnemyDef> = listOf(
        EnemyDef(
            id = "boss_zahhak_herald", nameFa = "قاصد ضحاک", nameEn = "Zahhak's Herald",
            visual = EnemyVisualKind.BOSS_ZAHHAK, baseHp = 1250f, speed = 27f,
            damage = 38f, attackRange = 36f, attackCooldown = 1.8f, goldReward = 260,
            isBoss = true, primaryHex = 0xFF4F1D29, accentHex = 0xFFD6AD55, scale = 1.75f
        ),
        EnemyDef(
            id = "boss_white_div", nameFa = "دیو سپید مازندران", nameEn = "White Div",
            visual = EnemyVisualKind.BOSS_WHITE_DIV, baseHp = 1950f, speed = 25f,
            damage = 46f, attackRange = 40f, attackCooldown = 1.75f, goldReward = 380,
            isBoss = true, primaryHex = 0xFFDCE2E8, accentHex = 0xFF269D98, scale = 1.9f
        ),
        EnemyDef(
            id = "boss_akvan", nameFa = "اکوان دیو", nameEn = "Akvan Div",
            visual = EnemyVisualKind.BOSS_AKVAN, baseHp = 2600f, speed = 30f,
            damage = 52f, attackRange = 40f, attackCooldown = 1.6f, goldReward = 500,
            isBoss = true, primaryHex = 0xFF3E2F5B, accentHex = 0xFFE86A33, scale = 1.85f
        ),
        EnemyDef(
            id = "boss_afrasiab", nameFa = "طلایه افراسیاب", nameEn = "Afrasiab's Vanguard",
            visual = EnemyVisualKind.BOSS_AFRASIAB, baseHp = 3300f, speed = 32f,
            damage = 58f, attackRange = 38f, attackCooldown = 1.5f, goldReward = 620,
            isBoss = true, primaryHex = 0xFF1E2D3D, accentHex = 0xFFC23B4E, scale = 1.85f
        ),
        EnemyDef(
            id = "boss_brass_bull", nameFa = "گاو رویین سیستان", nameEn = "Brass Bull",
            visual = EnemyVisualKind.BOSS_BRASS_BULL, baseHp = 4200f, speed = 26f,
            damage = 66f, attackRange = 38f, attackCooldown = 1.7f, goldReward = 760,
            isBoss = true, primaryHex = 0xFF9C7A33, accentHex = 0xFFFF6B35, scale = 2.0f
        ),
        EnemyDef(
            id = "boss_azhi_dahaka", nameFa = "اژی‌دهاک", nameEn = "Azhi Dahaka",
            visual = EnemyVisualKind.BOSS_AZHI_DAHAKA, baseHp = 5400f, speed = 24f,
            damage = 78f, attackRange = 44f, attackCooldown = 1.6f, goldReward = 980,
            isBoss = true, primaryHex = 0xFF7A1C28, accentHex = 0xFF42C4BE, scale = 2.1f
        )
    )

    val equipment: List<EquipmentDef> = listOf(
        EquipmentDef("eq_bronze_bow", "کمان مفرغی", "Bronze Bow", EquipSlot.WEAPON, Rarity.COMMON, damageBonusPct = 0.08f, priceGold = 0),
        EquipmentDef("eq_steel_arrows", "تیرهای پولادین", "Steel Arrows", EquipSlot.WEAPON, Rarity.RARE, damageBonusPct = 0.16f, speedBonusPct = 0.05f, priceGold = 380),
        EquipmentDef("eq_arash_string", "زه کمان آرش", "String of Arash", EquipSlot.WEAPON, Rarity.EPIC, damageBonusPct = 0.28f, speedBonusPct = 0.12f, priceGold = 820),
        EquipmentDef("eq_royal_quiver", "تیردان هخامنشی", "Royal Quiver", EquipSlot.WEAPON, Rarity.LEGENDARY, damageBonusPct = 0.42f, speedBonusPct = 0.18f, priceGold = 1400, priceGems = 12),

        EquipmentDef("eq_leather_wall", "پوشش چرمین", "Leather Rampart", EquipSlot.ARMOR, Rarity.COMMON, hpBonusPct = 0.10f, defenseFlat = 2f, priceGold = 240),
        EquipmentDef("eq_bronze_gate", "دروازه مفرغی", "Bronze Gate", EquipSlot.ARMOR, Rarity.RARE, hpBonusPct = 0.20f, defenseFlat = 4f, priceGold = 520),
        EquipmentDef("eq_stone_bastion", "باروی تخت‌جمشید", "Persepolis Bastion", EquipSlot.ARMOR, Rarity.EPIC, hpBonusPct = 0.34f, defenseFlat = 7f, priceGold = 980),
        EquipmentDef("eq_immortal_plate", "زره گارد جاویدان", "Immortal Plate", EquipSlot.ARMOR, Rarity.MYTHIC, hpBonusPct = 0.50f, defenseFlat = 11f, priceGold = 1600, priceGems = 16),

        EquipmentDef("eq_cypress_seal", "مهر سرو", "Cypress Seal", EquipSlot.CHARM, Rarity.COMMON, goldBonusPct = 0.12f, priceGold = 260),
        EquipmentDef("eq_turquoise_eye", "نگین فیروزه", "Turquoise Charm", EquipSlot.CHARM, Rarity.RARE, goldBonusPct = 0.24f, speedBonusPct = 0.06f, priceGold = 560),
        EquipmentDef("eq_simorgh_plume", "پر زرین سیمرغ", "Simorgh Plume", EquipSlot.CHARM, Rarity.EPIC, hpBonusPct = 0.14f, damageBonusPct = 0.14f, goldBonusPct = 0.20f, priceGold = 1100),
        EquipmentDef("eq_farr_crown", "نشان فرّه ایزدی", "Signet of Farr", EquipSlot.CHARM, Rarity.MYTHIC, damageBonusPct = 0.22f, hpBonusPct = 0.22f, goldBonusPct = 0.35f, priceGold = 1800, priceGems = 20)
    )

    val territories: List<TerritoryDef> = listOf(
        TerritoryDef("persepolis", "تخت‌جمشید", "Persepolis", 1, 0.56f, 0.66f, 120, 10, 5, 1),
        TerritoryDef("susa", "شوش", "Susa", 3, 0.47f, 0.58f, 180, 12, 6, 1),
        TerritoryDef("pasargadae", "پاسارگاد", "Pasargadae", 6, 0.59f, 0.55f, 250, 15, 8, 1),
        TerritoryDef("ecbatana", "هگمتانه", "Ecbatana", 10, 0.47f, 0.42f, 340, 20, 10, 2),
        TerritoryDef("ray", "ری", "Ray", 15, 0.56f, 0.37f, 440, 22, 12, 2),
        TerritoryDef("sistan", "سیستان", "Sistan", 20, 0.72f, 0.62f, 580, 28, 15, 2),
        TerritoryDef("mazandaran", "مازندران", "Mazandaran", 25, 0.54f, 0.26f, 740, 32, 18, 3),
        TerritoryDef("bactria", "بلخ", "Bactria", 30, 0.77f, 0.38f, 960, 45, 25, 4)
    )

    val missions: List<MissionDef> = listOf(
        MissionDef("m_kills_25", "دفع ۲۵ دشمن", "Defeat 25 enemies", 25, 260, 8, 4, MissionKind.KILL_ENEMIES),
        MissionDef("m_wave_5", "فتح موج ۵", "Reach wave 5", 5, 320, 12, 6, MissionKind.CLEAR_WAVES),
        MissionDef("m_abilities_10", "۱۰ بار استفاده از مهارت", "Use 10 hero abilities", 10, 240, 8, 5, MissionKind.USE_ABILITIES),
        MissionDef("m_upgrade_5", "۵ ارتقای دژ", "Upgrade castle 5 times", 5, 300, 10, 5, MissionKind.UPGRADE_CASTLE),
        MissionDef("m_boss_1", "شکست ۱ دیو بزرگ", "Defeat 1 boss", 1, 600, 20, 12, MissionKind.DEFEAT_BOSS)
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("ach_wave_10", "نگهبان تخت‌جمشید (موج ۱۰)", "Reach Wave 10", 10, 25, 2, AchievementKind.REACH_WAVE),
        AchievementDef("ach_wave_20", "سردار پارس (موج ۲۰)", "Reach Wave 20", 20, 40, 3, AchievementKind.REACH_WAVE),
        AchievementDef("ach_wave_30", "شاهنشاه جاویدان (موج ۳۰)", "Reach Wave 30", 30, 65, 5, AchievementKind.REACH_WAVE),
        AchievementDef("ach_kills_100", "صد شکار نبرد", "Defeat 100 enemies", 100, 20, 1, AchievementKind.TOTAL_KILLS),
        AchievementDef("ach_kills_500", "پانصد شکار نبرد", "Defeat 500 enemies", 500, 50, 3, AchievementKind.TOTAL_KILLS),
        AchievementDef("ach_heroes_8", "گردآوری ۸ قهرمان", "Own 8 heroes", 8, 30, 2, AchievementKind.OWN_HEROES),
        AchievementDef("ach_map_4", "فتح ۴ سرزمین", "Conquer 4 territories", 4, 35, 3, AchievementKind.CONQUER_TERRITORIES),
        AchievementDef("ach_stage_5", "تکامل کامل دژ (سطح ۵)", "Reach Castle Stage 5", 5, 45, 4, AchievementKind.CASTLE_STAGE)
    )

    fun createInitialSaveState(): SaveState {
        val starters = heroes.filter { it.startsOwned }.map { it.id }
        return SaveState(
            gold = 480L,
            gems = 40,
            knowledge = 15,
            relics = 2,
            currentWave = 1,
            highestWave = 1,
            upgradeLevels = UpgradeCategory.entries.associateWith { 1 },
            ownedHeroIds = starters.toSet(),
            heroLevels = starters.associateWith { 1 },
            formationHeroIds = starters.take(5),
            ownedEquipIds = setOf("eq_bronze_bow"),
            equippedWeaponId = "eq_bronze_bow",
            lastSavedTimestampMs = 0L
        )
    }

    fun maxHeroSlotsForLevel(capacityLevel: Int): Int =
        (4 + capacityLevel).coerceIn(5, 8)

    fun castleStageForSave(save: SaveState): Int {
        val hpLv = save.upgradeLevels[UpgradeCategory.CASTLE_HP] ?: 1
        val defLv = save.upgradeLevels[UpgradeCategory.DEFENSE_POWER] ?: 1
        val atkLv = save.upgradeLevels[UpgradeCategory.ARCHER_DAMAGE] ?: 1
        val total = hpLv + defLv + atkLv
        return when {
            total >= 26 -> 5
            total >= 18 -> 4
            total >= 12 -> 3
            total >= 7 -> 2
            else -> 1
        }
    }

    fun upgradeCost(category: UpgradeCategory, currentLevel: Int): Int {
        return when (category) {
            UpgradeCategory.CASTLE_HP -> (85 * Math.pow(1.38, (currentLevel - 1).toDouble())).toInt()
            UpgradeCategory.ARCHER_DAMAGE -> (90 * Math.pow(1.40, (currentLevel - 1).toDouble())).toInt()
            UpgradeCategory.ARCHER_SPEED -> (110 * Math.pow(1.44, (currentLevel - 1).toDouble())).toInt()
            UpgradeCategory.HERO_CAPACITY -> (420 * Math.pow(2.2, (currentLevel - 1).toDouble())).toInt()
            UpgradeCategory.DEFENSE_POWER -> (95 * Math.pow(1.38, (currentLevel - 1).toDouble())).toInt()
            UpgradeCategory.GOLD_PRODUCTION -> (105 * Math.pow(1.42, (currentLevel - 1).toDouble())).toInt()
        }
    }

    fun heroUpgradeCost(def: HeroDef, level: Int): Int =
        (def.baseUpgradeCost * Math.pow(1.34, (level - 1).toDouble())).toInt()

    fun heroDamageAtLevel(def: HeroDef, level: Int): Float =
        def.baseDamage * (1f + (level - 1) * 0.20f)

    fun heroHpAtLevel(def: HeroDef, level: Int): Float =
        def.baseHp * (1f + (level - 1) * 0.16f)
}
