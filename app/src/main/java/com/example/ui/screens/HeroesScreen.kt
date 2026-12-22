package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.GameUiState
import com.example.game.model.*
import com.example.ui.components.HeroPortrait
import com.example.ui.components.RarityBadge
import com.example.ui.components.RoyalTopBar
import com.example.ui.components.tr
import com.example.ui.theme.*

@Composable
fun HeroesScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onSelectHero: (String?) -> Unit,
    onUnlockHero: (String) -> Unit,
    onUpgradeHero: (String) -> Unit,
    onToggleDeploy: (String) -> Unit
) {
    BackHandler { onBack() }
    val isFa = state.save.isPersianRtl
    val maxSlots = GameCatalog.maxHeroSlotsForLevel(state.save.upgradeLevels[UpgradeCategory.HERO_CAPACITY] ?: 1)
    var filterClass by remember { mutableStateOf<HeroClass?>(null) }

    val filtered = remember(filterClass, state.save.ownedHeroIds, state.save.formationHeroIds) {
        GameCatalog.heroes
            .filter { filterClass == null || it.heroClass == filterClass }
            .sortedWith(
                compareByDescending<HeroDef> { it.id in state.save.formationHeroIds }
                    .thenByDescending { it.id in state.save.ownedHeroIds }
                    .thenByDescending { it.rarity.ordinal }
            )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShahDarkBg)
    ) {
        RoyalTopBar(
            title = tr(isFa, "تالار قهرمانان (۲۴)", "Heroes (24)"),
            save = state.save,
            onBack = onBack
        )

        // Deployed Formation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ShahSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = tr(
                    isFa,
                    "آرایش نبرد\n${state.save.formationHeroIds.size}/$maxSlots",
                    "Formation\n${state.save.formationHeroIds.size}/$maxSlots"
                ),
                style = MaterialTheme.typography.labelMedium,
                color = ShahGoldLight
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(maxSlots) { slotIdx ->
                    val heroId = state.save.formationHeroIds.getOrNull(slotIdx)
                    val hero = heroId?.let { GameCatalog.heroById[it] }
                    if (hero != null) {
                        Box(
                            modifier = Modifier
                                .clickable { onSelectHero(hero.id) }
                                .testTag("formation_slot_$slotIdx")
                        ) {
                            HeroPortrait(hero = hero, size = 46.dp)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(ShahSurfaceVariant, RoundedCornerShape(10.dp))
                                .border(1.dp, ShahSurfaceBorder, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+", color = ShahIvoryMuted)
                        }
                    }
                }
            }
        }

        // Class Filter Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item {
                FilterChip(
                    selected = filterClass == null,
                    onClick = { filterClass = null },
                    label = { Text(tr(isFa, "همه", "All"), style = MaterialTheme.typography.labelMedium) }
                )
            }
            items(HeroClass.entries) { hc ->
                FilterChip(
                    selected = filterClass == hc,
                    onClick = { filterClass = if (filterClass == hc) null else hc },
                    label = { Text(tr(isFa, hc.titleFa, hc.titleEn), style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        // 24 Hero Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { hero ->
                val owned = hero.id in state.save.ownedHeroIds
                val deployed = hero.id in state.save.formationHeroIds
                val lv = state.save.heroLevels[hero.id] ?: 1

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when {
                                deployed -> ShahPersianBlue.copy(alpha = 0.85f)
                                owned -> ShahSurface
                                else -> ShahSurfaceVariant.copy(alpha = 0.6f)
                            }
                        )
                        .border(
                            width = if (deployed) 1.5.dp else 1.dp,
                            color = when {
                                deployed -> ShahGold
                                owned -> Color(hero.rarity.colorHex).copy(alpha = 0.5f)
                                else -> ShahSurfaceBorder
                            },
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectHero(hero.id) }
                        .padding(8.dp)
                        .testTag("hero_card_${hero.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box {
                        HeroPortrait(hero = hero, size = 50.dp)
                        if (!owned) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(ShahDarkBg.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = ShahSandstone, modifier = Modifier.size(20.dp))
                            }
                        } else if (deployed) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Deployed",
                                tint = ShahGoldLight,
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = tr(isFa, hero.nameFa, hero.nameEn),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (owned) ShahIvory else ShahIvoryMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        RarityBadge(hero.rarity, isFa)
                        Text(
                            text = if (owned) {
                                tr(isFa, "سطح $lv • ${hero.heroClass.titleFa}", "Lv.$lv • ${hero.heroClass.titleEn}")
                            } else {
                                "${hero.unlockGoldCost}g" + if (hero.unlockGemCost > 0) " + ${hero.unlockGemCost}💎" else ""
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (owned) ShahGoldLight else ShahSandstone,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    // Hero Detail Dialog
    val selected = state.selectedHeroId?.let { GameCatalog.heroById[it] }
    if (selected != null) {
        HeroDetailDialog(
            hero = selected,
            save = state.save,
            onDismiss = { onSelectHero(null) },
            onUnlock = { onUnlockHero(selected.id) },
            onUpgrade = { onUpgradeHero(selected.id) },
            onToggleDeploy = { onToggleDeploy(selected.id) }
        )
    }
}

@Composable
private fun HeroDetailDialog(
    hero: HeroDef,
    save: SaveState,
    onDismiss: () -> Unit,
    onUnlock: () -> Unit,
    onUpgrade: () -> Unit,
    onToggleDeploy: () -> Unit
) {
    val isFa = save.isPersianRtl
    val owned = hero.id in save.ownedHeroIds
    val deployed = hero.id in save.formationHeroIds
    val lv = save.heroLevels[hero.id] ?: 1
    val dmg = GameCatalog.heroDamageAtLevel(hero, lv)
    val hp = GameCatalog.heroHpAtLevel(hero, lv)
    val upCost = GameCatalog.heroUpgradeCost(hero, lv)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ShahSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeroPortrait(hero = hero, size = 56.dp)
                Column {
                    Text(tr(isFa, hero.nameFa, hero.nameEn), style = MaterialTheme.typography.headlineSmall, color = ShahGoldLight)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        RarityBadge(hero.rarity, isFa)
                        Text(tr(isFa, hero.heroClass.titleFa, hero.heroClass.titleEn), style = MaterialTheme.typography.labelMedium, color = ShahIvoryMuted)
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ShahDarkBg, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatCell(tr(isFa, "سطح", "Lv"), "$lv")
                    StatCell(tr(isFa, "آسیب", "DMG"), "${dmg.toInt()}")
                    StatCell(tr(isFa, "جان", "HP"), "${hp.toInt()}")
                    StatCell(tr(isFa, "سرعت", "SPD"), "${hero.attackSpeed}/s")
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ShahPersianBlue.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = tr(isFa, "فعال: ${hero.activeNameFa} (${hero.cooldownSec.toInt()}ث)", "Active: ${hero.activeNameEn} (${hero.cooldownSec.toInt()}s)"),
                        style = MaterialTheme.typography.labelLarge,
                        color = ShahGoldLight
                    )
                    Text(
                        text = tr(isFa, hero.activeDescFa, hero.activeDescEn),
                        style = MaterialTheme.typography.bodySmall,
                        color = ShahIvory
                    )
                }

                Text(
                    text = tr(isFa, "منفعل: ${hero.passiveFa}", "Passive: ${hero.passiveEn}"),
                    style = MaterialTheme.typography.bodySmall,
                    color = ShahTurquoiseLight
                )
            }
        },
        confirmButton = {
            if (!owned) {
                Button(
                    onClick = onUnlock,
                    enabled = save.gold >= hero.unlockGoldCost && save.gems >= hero.unlockGemCost,
                    colors = ButtonDefaults.buttonColors(containerColor = ShahGold, contentColor = ShahDarkBg),
                    modifier = Modifier.testTag("hero_unlock_button")
                ) {
                    val costLabel = "${hero.unlockGoldCost}g" + if (hero.unlockGemCost > 0) " + ${hero.unlockGemCost}💎" else ""
                    Text(tr(isFa, "جذب ($costLabel)", "Recruit ($costLabel)"))
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onToggleDeploy,
                        modifier = Modifier.testTag("hero_deploy_toggle_button")
                    ) {
                        Text(
                            text = if (deployed) tr(isFa, "برداشتن", "Remove") else tr(isFa, "اعزام", "Deploy"),
                            color = ShahTurquoiseLight
                        )
                    }
                    Button(
                        onClick = onUpgrade,
                        enabled = save.gold >= upCost,
                        colors = ButtonDefaults.buttonColors(containerColor = ShahGold, contentColor = ShahDarkBg),
                        modifier = Modifier.testTag("hero_upgrade_button")
                    ) {
                        Text(tr(isFa, "ارتقا ($upCost)", "Upgrade ($upCost)"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr(isFa, "بستن", "Close"), color = ShahSandstone)
            }
        }
    )
}

@Composable
private fun StatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = ShahGoldLight)
        Text(label, style = MaterialTheme.typography.labelSmall, color = ShahIvoryMuted)
    }
}
