package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.game.GameUiState
import com.example.game.model.GameCatalog
import com.example.game.model.UpgradeCategory
import com.example.ui.battle.SpriteAtlas
import com.example.ui.components.RoyalTopBar
import com.example.ui.components.tr
import com.example.ui.theme.*

@Composable
fun CastleUpgradeScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onUpgrade: (UpgradeCategory) -> Unit
) {
    BackHandler { onBack() }
    val isFa = state.save.isPersianRtl
    val stage = GameCatalog.castleStageForSave(state.save)
    val maxSlots = GameCatalog.maxHeroSlotsForLevel(state.save.upgradeLevels[UpgradeCategory.HERO_CAPACITY] ?: 1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShahDarkBg)
    ) {
        RoyalTopBar(
            title = tr(isFa, "ارتقای دژ هخامنشی", "Castle Upgrades"),
            save = state.save,
            onBack = onBack
        )

        // Landscape 2-Pane Split: Live Illustrated Castle Preview | Upgrade List
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .displayCutoutPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Pane: Real Illustrated Castle Evolution Preview
            Column(
                modifier = Modifier
                    .width(230.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(listOf(ShahPersianBlue.copy(alpha = 0.72f), ShahDarkBg)),
                        RoundedCornerShape(14.dp)
                    )
                    .border(1.5.dp, ShahGold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(isFa, "دژ مرحله $stage از ۵", "Stage $stage / 5"),
                    style = MaterialTheme.typography.titleMedium,
                    color = ShahGoldLight
                )
                Image(
                    painter = painterResource(id = SpriteAtlas.castleSpriteRes(stage)),
                    contentDescription = "Persian Castle",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 4.dp),
                    contentScale = ContentScale.Fit
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (s in 1..5) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (s <= stage) ShahGold else ShahSurfaceVariant)
                        )
                    }
                }
                Text(
                    text = tr(isFa, "ظرفیت قهرمان: $maxSlots", "Hero Slots: $maxSlots / 8"),
                    style = MaterialTheme.typography.labelMedium,
                    color = ShahTurquoiseLight,
                    textAlign = TextAlign.Center
                )
            }

            // Right Pane: 6 Castle Upgrades
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(UpgradeCategory.entries) { cat ->
                    val lv = state.save.upgradeLevels[cat] ?: 1
                    val isMax = cat == UpgradeCategory.HERO_CAPACITY && lv >= 4
                    val cost = GameCatalog.upgradeCost(cat, lv)
                    val canAfford = state.save.gold >= cost && !isMax

                    val (icon, statText) = when (cat) {
                        UpgradeCategory.CASTLE_HP -> Icons.Default.Favorite to "${1000 + (lv - 1) * 260} → ${1000 + lv * 260}"
                        UpgradeCategory.ARCHER_DAMAGE -> Icons.Default.GpsFixed to "${(26 + (lv - 1) * 8.5f).toInt()} → ${(26 + lv * 8.5f).toInt()}"
                        UpgradeCategory.ARCHER_SPEED -> Icons.Default.Speed to "${String.format("%.2f", 0.62f / (1f + (lv - 1) * 0.08f))}s → ${String.format("%.2f", 0.62f / (1f + lv * 0.08f))}s"
                        UpgradeCategory.HERO_CAPACITY -> Icons.Default.Groups to "$maxSlots → ${(maxSlots + 1).coerceAtMost(8)}"
                        UpgradeCategory.DEFENSE_POWER -> Icons.Default.Shield to "${(lv - 1) * 4}% → ${lv * 4}%"
                        UpgradeCategory.GOLD_PRODUCTION -> Icons.Default.MonetizationOn to "+${(lv - 1) * 14}% → +${lv * 14}%"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ShahSurface, RoundedCornerShape(12.dp))
                            .border(1.dp, ShahSurfaceBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(ShahPersianBlue, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = ShahGold, modifier = Modifier.size(22.dp))
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${tr(isFa, cat.titleFa, cat.titleEn)}  •  ${tr(isFa, "سطح $lv", "Lv.$lv")}",
                                style = MaterialTheme.typography.titleSmall,
                                color = ShahIvory
                            )
                            Text(
                                text = if (isMax) tr(isFa, "حداکثر ظرفیت", "MAX") else "${tr(isFa, cat.descFa, cat.descEn)}  ($statText)",
                                style = MaterialTheme.typography.labelSmall,
                                color = ShahTurquoiseLight
                            )
                        }

                        Button(
                            onClick = { onUpgrade(cat) },
                            enabled = canAfford,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("upgrade_${cat.name.lowercase()}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isMax) ShahSurfaceVariant else ShahGold,
                                contentColor = ShahDarkBg
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (isMax) tr(isFa, "تکمیل", "MAX") else "$cost", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
