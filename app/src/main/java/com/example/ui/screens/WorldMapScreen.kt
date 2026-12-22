package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.GameUiState
import com.example.R
import com.example.game.model.GameCatalog
import com.example.game.model.TerritoryDef
import com.example.ui.components.RoyalTopBar
import com.example.ui.components.tr
import com.example.ui.theme.*

@Composable
fun WorldMapScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onConquerTerritory: (String) -> Unit
) {
    BackHandler { onBack() }
    val isFa = state.save.isPersianRtl
    var selected by remember { mutableStateOf<TerritoryDef?>(GameCatalog.territories.first()) }
    val totalHourlyGold = state.save.conqueredTerritoryIds.sumOf { id ->
        GameCatalog.territories.find { it.id == id }?.goldPerHour ?: 0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShahDarkBg)
    ) {
        RoyalTopBar(
            title = tr(isFa, "نقشه امپراتوری پارس", "Persian Empire Map"),
            save = state.save,
            onBack = onBack
        )

        // Interactive Map Canvas using generated cartography image
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val mapW = maxWidth
            val mapH = maxHeight

            Image(
                painter = painterResource(id = R.drawable.img_world_map),
                contentDescription = "Persian Empire Map",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Passive empire yield badge
            Text(
                text = tr(
                    isFa,
                    "فتح شده: ${state.save.conqueredTerritoryIds.size}/${GameCatalog.territories.size}  •  +$totalHourlyGold طلا/ساعت",
                    "Conquered: ${state.save.conqueredTerritoryIds.size}/${GameCatalog.territories.size}  •  +$totalHourlyGold g/hr"
                ),
                style = MaterialTheme.typography.labelMedium,
                color = ShahGoldLight,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .background(ShahDarkBg.copy(alpha = 0.82f), RoundedCornerShape(12.dp))
                    .border(1.dp, ShahGold, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )

            // 8 Interactive Territory Pins
            GameCatalog.territories.forEach { terr ->
                val conquered = terr.id in state.save.conqueredTerritoryIds
                val unlocked = state.save.highestWave >= terr.requiredWave
                val isSelected = selected?.id == terr.id

                Column(
                    modifier = Modifier
                        .offset(
                            x = (mapW * terr.normX - 30.dp).coerceIn(4.dp, mapW - 64.dp),
                            y = (mapH * terr.normY - 28.dp).coerceIn(36.dp, mapH - 68.dp)
                        )
                        .minimumInteractiveComponentSize()
                        .clickable { selected = terr }
                        .testTag("territory_pin_${terr.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 38.dp else 32.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    conquered -> ShahGold
                                    unlocked -> ShahTurquoise
                                    else -> ShahDarkBg.copy(alpha = 0.88f)
                                }
                            )
                            .border(
                                width = if (isSelected) 2.5.dp else 1.5.dp,
                                color = if (isSelected) ShahIvory else ShahGoldLight,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (unlocked || conquered) Icons.Default.Flag else Icons.Default.Lock,
                            contentDescription = terr.nameEn,
                            tint = if (conquered || unlocked) ShahDarkBg else ShahSandstone,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = tr(isFa, terr.nameFa, terr.nameEn),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ShahIvory,
                        modifier = Modifier
                            .background(ShahDarkBg.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }

        // Bottom Selected Territory Detail Bar
        val terr = selected
        if (terr != null) {
            val conquered = terr.id in state.save.conqueredTerritoryIds
            val unlocked = state.save.highestWave >= terr.requiredWave
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ShahSurface)
                    .border(1.dp, ShahGold.copy(alpha = 0.4f))
                    .navigationBarsPadding()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = tr(isFa, terr.nameFa, terr.nameEn),
                        style = MaterialTheme.typography.titleMedium,
                        color = ShahGoldLight
                    )
                    Text(
                        text = tr(
                            isFa,
                            "نیاز: موج ${terr.requiredWave}  •  +${terr.goldPerHour} طلا/ساعت  •  پاداش: ${terr.rewardGems}💎 ${terr.rewardKnowledge}📖 ${terr.rewardRelics}✨",
                            "Req: Wave ${terr.requiredWave}  •  +${terr.goldPerHour} g/hr  •  +${terr.rewardGems}💎 ${terr.rewardKnowledge}📖 ${terr.rewardRelics}✨"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ShahIvoryMuted
                    )
                }
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = { onConquerTerritory(terr.id) },
                    enabled = !conquered && unlocked,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("conquer_territory_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (conquered) ShahSurfaceVariant else ShahGold,
                        contentColor = ShahDarkBg
                    )
                ) {
                    Text(
                        text = when {
                            conquered -> tr(isFa, "فتح شد", "Owned")
                            unlocked -> tr(isFa, "فتح سرزمین", "Conquer")
                            else -> tr(isFa, "موج ${terr.requiredWave}", "Wave ${terr.requiredWave}")
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
