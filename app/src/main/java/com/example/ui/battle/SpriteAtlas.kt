package com.example.ui.battle

import androidx.annotation.DrawableRes
import com.example.R
import com.example.game.model.EnemyVisualKind
import com.example.game.model.HeroClass
import com.example.game.model.HeroDef

/**
 * Central mapping of all illustrated PNG/JPG assets for heroes, enemies,
 * bosses, castle evolution stages, and battlefield biomes.
 */
object SpriteAtlas {

    @DrawableRes
    fun heroSpriteRes(hero: HeroDef): Int = when (hero.id) {
        "rostam" -> R.drawable.sprite_hero_rostam
        "arash" -> R.drawable.sprite_hero_arash
        "esfandiar" -> R.drawable.sprite_hero_esfandiar
        "simorgh" -> R.drawable.sprite_hero_simorgh
        "kaveh" -> R.drawable.sprite_hero_kaveh
        "zal" -> R.drawable.sprite_hero_zal
        // Secondary heroes mapped cleanly to their matching illustrated archetype sprite
        // with distinct class framing & accent aura on battlefield/portraits
        else -> when (hero.heroClass) {
            HeroClass.WARRIOR -> R.drawable.sprite_hero_rostam
            HeroClass.ARCHER -> R.drawable.sprite_hero_arash
            HeroClass.GUARDIAN -> R.drawable.sprite_hero_esfandiar
            HeroClass.SUPPORT -> R.drawable.sprite_hero_simorgh
            HeroClass.COMMANDER -> R.drawable.sprite_hero_kaveh
            HeroClass.MAGE, HeroClass.MYSTIC -> R.drawable.sprite_hero_zal
            HeroClass.ASSASSIN -> R.drawable.sprite_hero_arash
        }
    }

    @DrawableRes
    fun heroSpriteResById(heroId: String, heroClass: HeroClass): Int = when (heroId) {
        "rostam" -> R.drawable.sprite_hero_rostam
        "arash" -> R.drawable.sprite_hero_arash
        "esfandiar" -> R.drawable.sprite_hero_esfandiar
        "simorgh" -> R.drawable.sprite_hero_simorgh
        "kaveh" -> R.drawable.sprite_hero_kaveh
        "zal" -> R.drawable.sprite_hero_zal
        else -> when (heroClass) {
            HeroClass.WARRIOR -> R.drawable.sprite_hero_rostam
            HeroClass.ARCHER, HeroClass.ASSASSIN -> R.drawable.sprite_hero_arash
            HeroClass.GUARDIAN -> R.drawable.sprite_hero_esfandiar
            HeroClass.SUPPORT -> R.drawable.sprite_hero_simorgh
            HeroClass.COMMANDER -> R.drawable.sprite_hero_kaveh
            HeroClass.MAGE, HeroClass.MYSTIC -> R.drawable.sprite_hero_zal
        }
    }

    @DrawableRes
    fun enemySpriteRes(kind: EnemyVisualKind): Int = when (kind) {
        EnemyVisualKind.RAIDER, EnemyVisualKind.SHADOW -> R.drawable.sprite_enemy_raider
        EnemyVisualKind.SHIELDBEARER, EnemyVisualKind.LANCER -> R.drawable.sprite_enemy_lancer
        EnemyVisualKind.NOMAD_ARCHER, EnemyVisualKind.FIRE_SHAMAN -> R.drawable.sprite_enemy_archer
        EnemyVisualKind.WAR_RAM, EnemyVisualKind.STONE_GOLEM -> R.drawable.sprite_enemy_golem
        EnemyVisualKind.CATAPHRACT -> R.drawable.sprite_enemy_scorpion
        EnemyVisualKind.DJINN -> R.drawable.sprite_enemy_djinn
        EnemyVisualKind.BOSS_WHITE_DIV, EnemyVisualKind.BOSS_AKVAN, EnemyVisualKind.BOSS_BRASS_BULL ->
            R.drawable.sprite_boss_whitediv
        EnemyVisualKind.BOSS_ZAHHAK, EnemyVisualKind.BOSS_AFRASIAB, EnemyVisualKind.BOSS_AZHI_DAHAKA ->
            R.drawable.sprite_boss_dragon
    }

    @DrawableRes
    fun castleSpriteRes(stage: Int): Int =
        if (stage <= 2) R.drawable.sprite_castle_outpost else R.drawable.img_castle_citadel

    @DrawableRes
    fun backgroundForWave(wave: Int): Int = when (((wave - 1) / 5) % 4) {
        0 -> R.drawable.img_battle_desert
        1 -> R.drawable.img_battle_garden
        2 -> R.drawable.img_battle_volcanic
        else -> R.drawable.img_battle_bg
    }

    fun hasUniquePortrait(heroId: String): Boolean =
        heroId in setOf("rostam", "arash", "esfandiar", "simorgh", "kaveh", "zal")
}
