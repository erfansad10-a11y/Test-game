package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiState
import com.example.game.model.*
import com.example.ui.battle.BattlefieldCanvas
import com.example.ui.components.HeroPortrait
import com.example.ui.components.ResourceStrip
import com.example.ui.components.tr
import com.example.ui.theme.*

@Composable
fun BattleScreen(
    state: GameUiState,
    onBackToMenu: () -> Unit,
    onCastAbility: (String) -> Unit,
    onCycleSpeed: () -> Unit,
    onTogglePause: () -> Unit,
    onNextWave: () -> Unit,
    onRetryWave: () -> Unit,
    onNavigate: (ScreenRoute) -> Unit
) {
    BackHandler { onBackToMenu() }

    val isFa = state.save.isPersianRtl
    val battle = state.battle

    // Full-screen landscape battlefield with sleek floating Grow Castle style HUD
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ShahDarkBg)
    ) {
        // 1. EDGE-TO-EDGE ILLUSTRATED BATTLEFIELD
        BattlefieldCanvas(
            battle = battle,
            modifier = Modifier.fillMaxSize()
        )

        // 2. COMPACT FLOATING TOP HUD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(ShahDarkBg.copy(alpha = 0.72f), Color.Transparent)
                    )
                )
                .displayCutoutPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Castle HP + Mana + Stage
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Castle HP bar
                    Box(
                        modifier = Modifier
                            .width(126.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(ShahDarkBg.copy(alpha = 0.85f))
                            .border(1.dp, ShahGold.copy(alpha = 0.7f), RoundedCornerShape(7.dp))
                    ) {
                        val hpRatio = (battle.castle.hp / battle.castle.maxHp).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(hpRatio)
                                .background(if (hpRatio > 0.35f) CombatHeal else ShahCrimsonBright)
                        )
                        if (battle.castle.shieldHp > 0f) {
                            val sr = (battle.castle.shieldHp / battle.castle.maxHp).coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(sr)
                                    .background(CombatShield.copy(alpha = 0.75f))
                            )
                        }
                        Text(
                            text = "${battle.castle.hp.toInt()}/${battle.castle.maxHp.toInt()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = ShahIvory,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    // Stage badge
                    Text(
                        text = tr(isFa, "دژ ${battle.castleStage}", "S${battle.castleStage}"),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ShahGoldLight,
                        modifier = Modifier
                            .background(ShahPersianBlue.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                            .border(1.dp, ShahGold.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Blue Mana Bar (Grow Castle style)
                Box(
                    modifier = Modifier
                        .width(126.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(ShahDarkBg.copy(alpha = 0.85f))
                        .border(1.dp, CombatShield.copy(alpha = 0.6f), RoundedCornerShape(5.dp))
                ) {
                    val manaRatio = (battle.castle.mana / battle.castle.maxMana).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(manaRatio)
                            .background(
                                Brush.horizontalGradient(listOf(ShahPersianBlueLight, CombatShield))
                            )
                    )
                }
            }

            // Center: Wave Pill & Boss Health Bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            if (battle.isBossWave) ShahCrimson.copy(alpha = 0.94f) else ShahPersianBlue.copy(alpha = 0.9f),
                            RoundedCornerShape(16.dp)
                        )
                        .border(1.5.dp, if (battle.isBossWave) ShahGoldLight else ShahGold, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = tr(
                            isFa,
                            if (battle.isBossWave) "دیو • موج ${battle.wave}" else "موج ${battle.wave}",
                            if (battle.isBossWave) "BOSS • WAVE ${battle.wave}" else "WAVE ${battle.wave}"
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ShahGoldLight
                    )
                    Text(
                        text = "${battle.defeatedInWave}/${battle.totalWaveEnemies}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ShahIvory.copy(alpha = 0.88f)
                    )
                }

                if (battle.activeBossNameEn != null) {
                    Box(
                        modifier = Modifier
                            .width(210.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(ShahDarkBg.copy(alpha = 0.9f))
                            .border(1.dp, ShahGold, RoundedCornerShape(7.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(battle.activeBossHpRatio)
                                .background(
                                    Brush.horizontalGradient(listOf(ShahCrimson, ShahCrimsonBright, ShahGold))
                                )
                        )
                        Text(
                            text = tr(isFa, battle.activeBossNameFa ?: "", battle.activeBossNameEn),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = ShahIvory,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }

            // Right: Resources + Speed/Pause + Menu/Settings
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ResourceStrip(save = state.save, compact = true)
                HudIconButton(
                    text = "${battle.speedMultiplier}x",
                    active = battle.speedMultiplier > 1,
                    testTag = "speed_toggle_button",
                    onClick = onCycleSpeed
                )
                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier
                        .background(
                            if (battle.isPaused) ShahGold else ShahDarkBg.copy(alpha = 0.78f),
                            RoundedCornerShape(10.dp)
                        )
                        .testTag("pause_toggle_button")
                ) {
                    Icon(
                        imageVector = if (battle.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = "Pause",
                        tint = if (battle.isPaused) ShahDarkBg else ShahIvory,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { onNavigate(ScreenRoute.SETTINGS) },
                    modifier = Modifier
                        .background(ShahDarkBg.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                        .testTag("battle_settings_button")
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = ShahSandstone, modifier = Modifier.size(20.dp))
                }
                IconButton(
                    onClick = onBackToMenu,
                    modifier = Modifier
                        .background(ShahDarkBg.copy(alpha = 0.78f), RoundedCornerShape(10.dp))
                        .testTag("battle_menu_button")
                ) {
                    Icon(Icons.Default.Home, contentDescription = "Menu", tint = ShahGold, modifier = Modifier.size(20.dp))
                }
            }
        }

        // 3. FLOATING WAVE / BOSS BANNER
        val bannerText = tr(isFa, battle.battleBannerTextFa ?: "", battle.battleBannerTextEn ?: "")
        androidx.compose.animation.AnimatedVisibility(
            visible = bannerText.isNotEmpty() && battle.phase == BattlePhase.FIGHTING,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 64.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        if (battle.isBossWave) ShahCrimson.copy(alpha = 0.92f) else ShahDarkBg.copy(alpha = 0.84f),
                        RoundedCornerShape(12.dp)
                    )
                    .border(1.5.dp, ShahGold, RoundedCornerShape(12.dp))
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(bannerText, style = MaterialTheme.typography.titleMedium, color = ShahGoldLight)
            }
        }

        // 4. COMPACT FLOATING BOTTOM BAR (Grow Castle Hero Deck + Quick Nav Pills)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, ShahDarkBg.copy(alpha = 0.88f))
                    )
                )
                .displayCutoutPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left quick upgrade/management cluster
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                CompactNavChip(Icons.Default.Castle, tr(isFa, "دژ", "Castle"), "nav_castle") { onNavigate(ScreenRoute.CASTLE) }
                CompactNavChip(Icons.Default.Groups, tr(isFa, "قهرمان", "Heroes"), "nav_heroes") { onNavigate(ScreenRoute.HEROES) }
            }

            // Center Hero Active Skill Portrait Deck
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(battle.heroSlots, key = { it.heroId }) { slot ->
                    val hero = GameCatalog.heroById[slot.heroId] ?: return@items
                    HeroSkillCard(
                        hero = hero,
                        slot = slot,
                        isPersian = isFa,
                        onClick = { onCastAbility(hero.id) }
                    )
                }
            }

            // Right quick world/gear/quests cluster
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                CompactNavChip(Icons.Default.Inventory2, tr(isFa, "تجهیزات", "Gear"), "nav_inventory") { onNavigate(ScreenRoute.INVENTORY) }
                CompactNavChip(Icons.Default.Public, tr(isFa, "نقشه", "Map"), "nav_map") { onNavigate(ScreenRoute.MAP) }
                CompactNavChip(Icons.Default.EmojiEvents, tr(isFa, "مأموریت", "Quests"), "nav_missions") { onNavigate(ScreenRoute.MISSIONS) }
            }
        }

        // 5. VICTORY / DEFEAT OVERLAYS
        if (battle.phase == BattlePhase.WAVE_VICTORY) {
            OutcomeOverlay(
                title = tr(isFa, "پیروزی در موج ${battle.wave}!", "Wave ${battle.wave} Cleared!"),
                subtitle = "+${battle.lastWaveRewardGold} ${tr(isFa, "طلا", "Gold")}  •  +${battle.lastWaveRewardGems} ${tr(isFa, "الماس", "Gems")}  •  +${battle.lastWaveRewardKnowledge} ${tr(isFa, "دانش", "Lore")}",
                accent = ShahGold,
                buttonLabel = tr(isFa, "موج بعدی (${battle.wave + 1})", "Next Wave (${battle.wave + 1})"),
                testTag = "next_wave_button",
                onAction = onNextWave
            )
        }

        if (battle.phase == BattlePhase.DEFEAT) {
            OutcomeOverlay(
                title = tr(isFa, "دژ سقوط کرد!", "Castle Fallen"),
                subtitle = tr(isFa, "دژ و قهرمانان را ارتقا دهید و دوباره بجنگید", "Upgrade your castle & heroes, then retry!"),
                accent = ShahCrimsonBright,
                buttonLabel = tr(isFa, "تلاش دوباره", "Retry Wave"),
                testTag = "retry_wave_button",
                onAction = onRetryWave
            )
        }
    }
}

@Composable
private fun HudIconButton(
    text: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (active) ShahTurquoise else ShahDarkBg.copy(alpha = 0.82f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, if (active) ShahGoldLight else ShahSurfaceBorder, RoundedCornerShape(10.dp))
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (active) ShahDarkBg else ShahIvory
            )
        }
    }
}

@Composable
private fun HeroSkillCard(
    hero: HeroDef,
    slot: HeroSlotRuntime,
    isPersian: Boolean,
    onClick: () -> Unit
) {
    val ready = slot.cooldownRemaining <= 0f
    val ratio = if (slot.maxCooldown > 0f) (slot.cooldownRemaining / slot.maxCooldown).coerceIn(0f, 1f) else 0f
    val accent = Color(hero.accentHex)
    val rarityColor = Color(hero.rarity.colorHex)

    Column(
        modifier = Modifier
            .width(66.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (ready) ShahPersianBlue.copy(alpha = 0.94f) else ShahDarkBg.copy(alpha = 0.88f))
            .border(
                width = if (ready) 2.dp else 1.dp,
                color = if (ready) rarityColor else ShahSurfaceBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(enabled = ready, onClick = onClick)
            .padding(3.dp)
            .testTag("hero_skill_${hero.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            HeroPortrait(hero = hero, size = 50.dp, showBorder = false)
            if (!ready) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .background(ShahDarkBg.copy(alpha = 0.72f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = String.format("%.0f", slot.cooldownRemaining),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ShahIvory
                    )
                }
            }
        }
        Text(
            text = tr(isPersian, hero.nameFa, hero.nameEn),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = if (ready) ShahGoldLight else ShahIvoryMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(ShahDarkBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(1f - ratio)
                    .background(if (ready) accent else ShahTurquoise)
            )
        }
    }
}

@Composable
private fun CompactNavChip(
    icon: ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .widthIn(min = 52.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(ShahDarkBg.copy(alpha = 0.84f))
            .border(1.dp, ShahGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = ShahGold, modifier = Modifier.size(19.dp))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = ShahIvory, maxLines = 1)
    }
}

@Composable
private fun BoxScope.OutcomeOverlay(
    title: String,
    subtitle: String,
    accent: Color,
    buttonLabel: String,
    testTag: String,
    onAction: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ShahDarkBg.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 300.dp, max = 420.dp)
                .background(ShahSurface.copy(alpha = 0.96f), RoundedCornerShape(18.dp))
                .border(2.dp, accent, RoundedCornerShape(18.dp))
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = accent, textAlign = TextAlign.Center)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = ShahIvory, textAlign = TextAlign.Center)
            Button(
                onClick = onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(testTag),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ShahDarkBg)
            ) {
                Text(buttonLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
