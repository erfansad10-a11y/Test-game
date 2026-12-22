package com.example.ui.battle

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.game.engine.GameEngine
import com.example.game.model.*
import com.example.ui.theme.*
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BattlefieldCanvas(
    battle: BattleSnapshot,
    modifier: Modifier = Modifier
) {
    // Load high-resolution illustrated transparent RGBA sprites once
    val castleOutpost = ImageBitmap.imageResource(R.drawable.sprite_castle_outpost)
    val castleCitadel = ImageBitmap.imageResource(R.drawable.img_castle_citadel)
    val castleArcherBmp = ImageBitmap.imageResource(R.drawable.sprite_castle_archer)

    val heroRostam = ImageBitmap.imageResource(R.drawable.sprite_hero_rostam)
    val heroArash = ImageBitmap.imageResource(R.drawable.sprite_hero_arash)
    val heroEsfandiar = ImageBitmap.imageResource(R.drawable.sprite_hero_esfandiar)
    val heroSimorgh = ImageBitmap.imageResource(R.drawable.sprite_hero_simorgh)
    val heroKaveh = ImageBitmap.imageResource(R.drawable.sprite_hero_kaveh)
    val heroZal = ImageBitmap.imageResource(R.drawable.sprite_hero_zal)

    val enemyRaider = ImageBitmap.imageResource(R.drawable.sprite_enemy_raider)
    val enemyArcher = ImageBitmap.imageResource(R.drawable.sprite_enemy_archer)
    val enemyLancer = ImageBitmap.imageResource(R.drawable.sprite_enemy_lancer)
    val enemyGolem = ImageBitmap.imageResource(R.drawable.sprite_enemy_golem)
    val enemyScorpion = ImageBitmap.imageResource(R.drawable.sprite_enemy_scorpion)
    val enemyDjinn = ImageBitmap.imageResource(R.drawable.sprite_enemy_djinn)
    val bossWhiteDiv = ImageBitmap.imageResource(R.drawable.sprite_boss_whitediv)
    val bossDragon = ImageBitmap.imageResource(R.drawable.sprite_boss_dragon)

    val bgRes = SpriteAtlas.backgroundForWave(battle.wave)

    val textPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    val flashFilter = remember { ColorFilter.tint(Color.White.copy(alpha = 0.72f), BlendMode.SrcAtop) }
    val frostFilter = remember { ColorFilter.tint(Color(0xFF56CCF2).copy(alpha = 0.45f), BlendMode.SrcAtop) }
    val hitCastleFilter = remember { ColorFilter.tint(Color(0xFFFF5A5F).copy(alpha = 0.36f), BlendMode.SrcAtop) }

    Box(modifier = modifier) {
        // Multi-biome high-resolution illustrated Persian background
        Image(
            painter = painterResource(id = bgRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / GameEngine.WORLD_WIDTH
            val sy = size.height / GameEngine.WORLD_HEIGHT
            val t = battle.animTime

            val shakeX = if (battle.screenShake > 0.2f) {
                (sin(t * 72f) * battle.screenShake).coerceIn(-10f, 10f)
            } else 0f
            val shakeY = if (battle.screenShake > 0.2f) {
                (cos(t * 58f) * battle.screenShake * 0.45f).coerceIn(-5f, 5f)
            } else 0f

            withTransform({
                translate(shakeX, shakeY)
                scale(sx, sy, Offset.Zero)
            }) {
                // 1. Subtle drifting atmosphere (clouds / desert motes / volcanic embers)
                drawAmbientAtmosphere(wave = battle.wave, time = t)

                // 2. Royal Banner Aura behind castle when Kaveh/Sohrab/Khosrow buff is active
                if (battle.castle.bannerTimer > 0f) {
                    val pulse = 0.28f + sin(t * 6f) * 0.08f
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(ShahGold.copy(alpha = pulse), Color.Transparent),
                            center = Offset(145f, 248f),
                            radius = 250f
                        ),
                        center = Offset(145f, 248f),
                        radius = 250f
                    )
                }

                // 3. Soft grounded castle contact shadow
                drawOval(
                    color = ShahDarkBg.copy(alpha = 0.52f),
                    topLeft = Offset(-12f, 396f),
                    size = Size(320f, 44f)
                )

                // 4. Evolving Multi-Floor Illustrated Persian Castle
                val isCitadel = battle.castleStage >= 3
                val castleBmp = if (isCitadel) castleCitadel else castleOutpost
                val castleW = when (battle.castleStage) {
                    1 -> 236f
                    2 -> 260f
                    3 -> 276f
                    4 -> 290f
                    else -> 304f
                }
                val aspect = castleBmp.height.toFloat() / castleBmp.width.toFloat()
                val castleH = (castleW * aspect).coerceAtMost(386f)
                val castleLeft = 6f
                val castleTop = (420f - castleH)

                // Stage 5 imperial golden halo behind Persepolis palace
                if (battle.castleStage >= 5) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(ShahGoldLight.copy(alpha = 0.26f), Color.Transparent),
                            center = Offset(castleLeft + castleW * 0.5f, castleTop + 90f),
                            radius = 185f
                        ),
                        center = Offset(castleLeft + castleW * 0.5f, castleTop + 90f),
                        radius = 185f
                    )
                }

                drawImage(
                    image = castleBmp,
                    dstOffset = IntOffset(castleLeft.roundToInt(), castleTop.roundToInt()),
                    dstSize = IntSize(castleW.roundToInt(), castleH.roundToInt()),
                    colorFilter = if (battle.castle.hitFlash > 0.15f) hitCastleFilter else null
                )

                // 5. Castle Rampart Archers (real illustrated archers shooting from the roof!)
                val archerCount = (2 + (battle.castleStage / 2)).coerceAtMost(4)
                val pullBounce = if (battle.castle.archerTimer < 0.18f) -3f else 0f
                for (i in 0 until archerCount) {
                    val ax = castleLeft + 88f + i * 38f
                    val ay = castleTop + (if (isCitadel) 34f else 28f)
                    val breath = sin(t * 3.2f + i) * 1.4f
                    drawImage(
                        image = castleArcherBmp,
                        dstOffset = IntOffset((ax - 22f + pullBounce).roundToInt(), (ay - 44f + breath).roundToInt()),
                        dstSize = IntSize(44, 54)
                    )
                }

                // 6. Deployed Illustrated Hero Sprites positioned on Castle Floors
                battle.heroSlots.forEachIndexed { idx, slot ->
                    val def = GameCatalog.heroById[slot.heroId] ?: return@forEachIndexed
                    val bmp = when (def.id) {
                        "rostam" -> heroRostam
                        "arash" -> heroArash
                        "esfandiar" -> heroEsfandiar
                        "simorgh" -> heroSimorgh
                        "kaveh" -> heroKaveh
                        "zal" -> heroZal
                        else -> when (def.heroClass) {
                            HeroClass.WARRIOR -> heroRostam
                            HeroClass.ARCHER, HeroClass.ASSASSIN -> heroArash
                            HeroClass.GUARDIAN -> heroEsfandiar
                            HeroClass.SUPPORT -> heroSimorgh
                            HeroClass.COMMANDER -> heroKaveh
                            HeroClass.MAGE, HeroClass.MYSTIC -> heroZal
                        }
                    }
                    val (hx, hy) = heroSlotPos(idx, isCitadel)
                    val ready = slot.cooldownRemaining <= 0f
                    val breath = if (def.id == "simorgh") sin(t * 5.2f + idx) * 5.5f else sin(t * 3.1f + idx * 0.9f) * 2.2f
                    val recoil = slot.recoilAnim * 7f
                    val drawSize = if (def.id == "simorgh") 72 else 62

                    // Subtle golden glow disc when active skill is ready
                    if (ready) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(def.accentHex).copy(alpha = 0.42f), Color.Transparent),
                                center = Offset(hx, hy - 2f),
                                radius = 32f
                            ),
                            center = Offset(hx, hy - 2f),
                            radius = 32f
                        )
                    }

                    // Keep sprite crisp aspect ratio
                    val spriteRatio = bmp.width.toFloat() / bmp.height.toFloat()
                    val dw = (drawSize * spriteRatio).roundToInt()
                    val dh = drawSize
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset((hx - dw / 2f + recoil).roundToInt(), (hy - dh / 2f + breath).roundToInt()),
                        dstSize = IntSize(dw, dh)
                    )
                }

                // 7. Esfandiar / Fereydun Turquoise Energy Shield Dome
                if (battle.castle.shieldHp > 0f && battle.castle.shieldTimer > 0f) {
                    drawCastleShield(t, battle.castle.shieldTimer)
                }

                // 8. Illustrated Enemies & Giant Mythical Bosses (Y-depth sorted)
                battle.enemies.sortedBy { it.y }.forEach { enemy ->
                    val bmp = when (enemy.def.visual) {
                        EnemyVisualKind.RAIDER, EnemyVisualKind.SHADOW -> enemyRaider
                        EnemyVisualKind.SHIELDBEARER, EnemyVisualKind.LANCER -> enemyLancer
                        EnemyVisualKind.NOMAD_ARCHER, EnemyVisualKind.FIRE_SHAMAN -> enemyArcher
                        EnemyVisualKind.WAR_RAM, EnemyVisualKind.STONE_GOLEM -> enemyGolem
                        EnemyVisualKind.CATAPHRACT -> enemyScorpion
                        EnemyVisualKind.DJINN -> enemyDjinn
                        EnemyVisualKind.BOSS_WHITE_DIV, EnemyVisualKind.BOSS_AKVAN, EnemyVisualKind.BOSS_BRASS_BULL ->
                            bossWhiteDiv
                        EnemyVisualKind.BOSS_ZAHHAK, EnemyVisualKind.BOSS_AFRASIAB, EnemyVisualKind.BOSS_AZHI_DAHAKA ->
                            bossDragon
                    }
                    val isFlying = enemy.def.visual == EnemyVisualKind.DJINN
                    val bob = if (isFlying) sin(t * 4.6f + enemy.uid) * 9f - 36f else abs(sin(enemy.walkPhase * 1.15f)) * -5.5f
                    val tilt = if (isFlying) sin(t * 3.5f + enemy.uid) * 4f else sin(enemy.walkPhase * 1.15f) * 3.2f
                    val baseH = when {
                        enemy.def.isBoss -> 148f
                        enemy.def.visual == EnemyVisualKind.STONE_GOLEM || enemy.def.visual == EnemyVisualKind.WAR_RAM -> 86f
                        enemy.def.visual == EnemyVisualKind.CATAPHRACT -> 72f
                        enemy.def.visual == EnemyVisualKind.LANCER -> 78f
                        enemy.def.visual == EnemyVisualKind.DJINN -> 84f
                        else -> 68f
                    }
                    val spriteRatio = bmp.width.toFloat() / bmp.height.toFloat()
                    val dw = (baseH * spriteRatio).roundToInt()
                    val dh = baseH.roundToInt()
                    val drawX = enemy.x - dw / 2f
                    val drawY = enemy.y - dh + bob

                    // Grounded contact shadow (smaller for flying djinn)
                    val shadowScale = if (isFlying) 0.58f else 0.85f
                    drawOval(
                        color = ShahDarkBg.copy(alpha = if (isFlying) 0.28f else 0.45f),
                        topLeft = Offset(enemy.x - dw * 0.4f * shadowScale, enemy.y - 8f),
                        size = Size(dw * 0.8f * shadowScale, 14f)
                    )

                    val filter = when {
                        enemy.hitFlash > 0.22f -> flashFilter
                        enemy.slowTimer > 0f -> frostFilter
                        else -> null
                    }

                    rotate(tilt, Offset(enemy.x, enemy.y - dh * 0.45f)) {
                        drawImage(
                            image = bmp,
                            dstOffset = IntOffset(drawX.roundToInt(), drawY.roundToInt()),
                            dstSize = IntSize(dw, dh),
                            colorFilter = filter
                        )
                    }

                    // Crisp Enemy / Boss Health Bar
                    val barW = if (enemy.def.isBoss) 96f else 44f
                    val barH = if (enemy.def.isBoss) 8f else 5f
                    val barTop = drawY - 12f
                    val hpRatio = (enemy.hp / enemy.maxHp).coerceIn(0f, 1f)
                    drawRoundRect(
                        color = ShahDarkBg.copy(alpha = 0.85f),
                        topLeft = Offset(enemy.x - barW / 2f - 1.5f, barTop - 1.5f),
                        size = Size(barW + 3f, barH + 3f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        color = if (enemy.def.isBoss) ShahGold else ShahCrimsonBright,
                        topLeft = Offset(enemy.x - barW / 2f, barTop),
                        size = Size(barW * hpRatio, barH),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }

                // 9. Crisp Projectiles with luminous trails
                battle.projectiles.forEach { proj ->
                    drawProjectile(proj)
                }

                // 10. Combat VFX (shockwaves, meteors, golden feathers, frost rings)
                battle.effects.forEach { ef ->
                    drawCombatEffect(ef)
                }

                // 11. Floating Damage, Crit, Shield & Gold Numbers
                battle.floatingNumbers.forEach { fn ->
                    val alpha = (1f - fn.age / fn.duration).coerceIn(0f, 1f)
                    textPaint.textSize = 23f * fn.scale
                    textPaint.color = android.graphics.Color.argb((alpha * 255).toInt(), 0x11, 0x13, 0x18)
                    drawContext.canvas.nativeCanvas.drawText(fn.text, fn.x + 2.2f, fn.y + 2.2f, textPaint)
                    val c = Color(fn.colorHex)
                    textPaint.color = android.graphics.Color.argb(
                        (alpha * 255).toInt(),
                        (c.red * 255).toInt(),
                        (c.green * 255).toInt(),
                        (c.blue * 255).toInt()
                    )
                    drawContext.canvas.nativeCanvas.drawText(fn.text, fn.x, fn.y, textPaint)
                }
            }
        }
    }
}

private fun heroSlotPos(slotIndex: Int, isCitadel: Boolean): Pair<Float, Float> {
    return if (isCitadel) {
        val slots = listOf(
            234f to 224f,
            148f to 224f,
            234f to 300f,
            148f to 300f,
            78f to 224f,
            78f to 300f,
            190f to 162f,
            106f to 162f
        )
        slots.getOrElse(slotIndex) { 150f to 240f }
    } else {
        val slots = listOf(
            188f to 260f,
            96f to 260f,
            188f to 326f,
            96f to 326f,
            142f to 198f,
            66f to 198f,
            210f to 198f,
            142f to 326f
        )
        slots.getOrElse(slotIndex) { 142f to 260f }
    }
}

private fun DrawScope.drawAmbientAtmosphere(wave: Int, time: Float) {
    val biome = ((wave - 1) / 5) % 4
    when (biome) {
        2 -> {
            // Volcanic glowing rising embers
            for (i in 0..14) {
                val px = ((i * 89f + time * (22f + (i % 4) * 8f)) % 1040f) - 20f
                val py = 460f - ((time * (42f + (i % 5) * 14f) + i * 67f) % 440f)
                val r = 2.2f + (i % 3) * 1.4f
                drawCircle(Color(0xFFFF8833).copy(alpha = 0.65f), r, Offset(px, py))
            }
        }
        1 -> {
            // Persian garden floating golden fireflies
            for (i in 0..11) {
                val px = ((i * 110f + sin(time * 0.9f + i) * 35f) % 980f) + 10f
                val py = 120f + (i % 5) * 58f + cos(time * 1.4f + i) * 14f
                val a = 0.35f + 0.35f * sin(time * 3.5f + i)
                drawCircle(ShahGoldLight.copy(alpha = a), 3.2f, Offset(px, py))
            }
        }
        else -> {
            // Soft sunlit dust motes drifting across the desert battlefield
            for (i in 0..10) {
                val px = ((1020f - (time * (26f + (i % 3) * 12f) + i * 104f) % 1040f))
                val py = 260f + (i % 4) * 36f + sin(time * 1.7f + i) * 8f
                drawCircle(ShahIvory.copy(alpha = 0.25f), 2.5f + (i % 2) * 1.5f, Offset(px, py))
            }
        }
    }
}

private fun DrawScope.drawCastleShield(time: Float, shieldTimer: Float) {
    val pulse = 0.20f + sin(time * 6f) * 0.06f
    drawArc(
        color = CombatShield.copy(alpha = pulse),
        startAngle = -88f,
        sweepAngle = 176f,
        useCenter = true,
        topLeft = Offset(38f, 36f),
        size = Size(288f, 408f)
    )
    drawArc(
        color = CombatShield.copy(alpha = 0.85f),
        startAngle = -88f,
        sweepAngle = 176f,
        useCenter = false,
        topLeft = Offset(38f, 36f),
        size = Size(288f, 408f),
        style = Stroke(width = 5f)
    )
}

private fun DrawScope.drawProjectile(p: Projectile) {
    val angleDeg = Math.toDegrees(atan2(p.vy.toDouble(), p.vx.toDouble())).toFloat()
    val color = Color(p.colorHex)
    when (p.kind) {
        ProjectileKind.ARROW, ProjectileKind.ENEMY_ARROW -> {
            rotate(angleDeg, Offset(p.x, p.y)) {
                drawLine(color.copy(alpha = 0.45f), Offset(p.x - 28f, p.y), Offset(p.x, p.y), strokeWidth = 2.5f)
                drawLine(color, Offset(p.x - 16f, p.y), Offset(p.x + 14f, p.y), strokeWidth = 3.5f)
                val tip = Path().apply {
                    moveTo(p.x + 20f, p.y)
                    lineTo(p.x + 11f, p.y - 4.5f)
                    lineTo(p.x + 11f, p.y + 4.5f)
                    close()
                }
                drawPath(tip, if (p.isCrit) ShahGoldLight else color)
            }
        }
        ProjectileKind.PIERCING_BEAM -> {
            drawLine(
                color = color.copy(alpha = 0.45f),
                start = Offset(p.x - 120f, p.y),
                end = Offset(p.x + 42f, p.y),
                strokeWidth = 26f
            )
            drawLine(
                color = ShahIvory,
                start = Offset(p.x - 102f, p.y),
                end = Offset(p.x + 44f, p.y),
                strokeWidth = 9f
            )
        }
        ProjectileKind.FIRE_ORB, ProjectileKind.METEOR -> {
            drawCircle(color.copy(alpha = 0.35f), p.radius * 0.55f, Offset(p.x, p.y))
            drawCircle(color, 13f, Offset(p.x, p.y))
            drawCircle(ShahGoldLight, 6f, Offset(p.x, p.y))
        }
        ProjectileKind.TURQUOISE_BOLT -> {
            rotate(angleDeg, Offset(p.x, p.y)) {
                drawRoundRect(color, Offset(p.x - 15f, p.y - 5f), Size(30f, 10f), CornerRadius(5f, 5f))
                drawCircle(ShahIvory, 5f, Offset(p.x + 12f, p.y))
            }
        }
        ProjectileKind.GOLDEN_SPEAR -> {
            rotate(angleDeg, Offset(p.x, p.y)) {
                drawLine(color.copy(alpha = 0.4f), Offset(p.x - 32f, p.y), Offset(p.x, p.y), strokeWidth = 4f)
                drawLine(color, Offset(p.x - 20f, p.y), Offset(p.x + 22f, p.y), strokeWidth = 5f)
            }
        }
    }
}

private fun DrawScope.drawCombatEffect(ef: CombatEffect) {
    val t = (ef.age / ef.duration).coerceIn(0f, 1f)
    val alpha = 1f - t
    val color = Color(ef.colorHex)
    when (ef.kind) {
        EffectKind.SHOCKWAVE, EffectKind.FROST_RING, EffectKind.SHIELD_PULSE, EffectKind.BANNER_AURA -> {
            val r = ef.maxRadius * (0.2f + t * 0.8f)
            drawCircle(
                color = color.copy(alpha = alpha * 0.9f),
                radius = r,
                center = Offset(ef.x, ef.y),
                style = Stroke(width = 10f * (1f - t * 0.6f))
            )
        }
        EffectKind.FIRE_BURST, EffectKind.GOLD_BURST -> {
            drawCircle(
                color = color.copy(alpha = alpha * 0.6f),
                radius = ef.maxRadius * (0.3f + t * 0.7f),
                center = Offset(ef.x, ef.y)
            )
        }
        EffectKind.HEAL_FEATHER -> {
            drawOval(
                color = color.copy(alpha = alpha),
                topLeft = Offset(ef.x - 7f, ef.y - t * 60f - 14f),
                size = Size(14f, 26f)
            )
        }
        EffectKind.SPARK, EffectKind.DEATH_DUST -> {
            drawCircle(
                color = color.copy(alpha = alpha * 0.75f),
                radius = ef.maxRadius * (0.35f + t * 0.65f),
                center = Offset(ef.x, ef.y)
            )
        }
    }
}
