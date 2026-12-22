package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiState
import com.example.R
import com.example.game.model.GameCatalog
import com.example.game.model.ScreenRoute
import com.example.ui.components.ResourceStrip
import com.example.ui.components.tr
import com.example.ui.theme.*

@Composable
fun MainMenuScreen(
    state: GameUiState,
    onPlay: () -> Unit,
    onNavigate: (ScreenRoute) -> Unit,
    onClaimOffline: () -> Unit
) {
    val isFa = state.save.isPersianRtl
    val castleStage = GameCatalog.castleStageForSave(state.save)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ShahDarkBg)
    ) {
        // Full-bleed 16:9 landscape Persepolis artwork
        Image(
            painter = painterResource(id = R.drawable.img_menu_banner),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Subtle atmospheric gradient preserving full scenic castle view
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to ShahDarkBg.copy(alpha = 0.80f),
                        0.52f to ShahDarkBg.copy(alpha = 0.28f),
                        1f to ShahDarkBg.copy(alpha = 0.68f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top HUD bar: Resources + Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ResourceStrip(save = state.save, compact = false)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.offlineIncomeGold > 0L) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ShahPersianBlue.copy(alpha = 0.94f))
                                .border(1.dp, ShahGold, RoundedCornerShape(12.dp))
                                .clickable(onClick = onClaimOffline)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("claim_offline_banner"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = ShahGoldLight, modifier = Modifier.size(16.dp))
                            Text(
                                text = tr(isFa, "آفلاین: +${state.offlineIncomeGold} طلا", "Offline: +${state.offlineIncomeGold}g"),
                                style = MaterialTheme.typography.labelLarge,
                                color = ShahGoldLight
                            )
                        }
                    }
                    IconButton(
                        onClick = { onNavigate(ScreenRoute.SETTINGS) },
                        modifier = Modifier
                            .background(ShahDarkBg.copy(alpha = 0.78f), RoundedCornerShape(12.dp))
                            .testTag("menu_settings_button")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = ShahGold)
                    }
                }
            }

            // Landscape Split Hero Area: Title + Play CTA | Compact Side Menu Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Start Side: Royal Crest, Title, Play Button
                Column(
                    modifier = Modifier.widthIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "شاهنشاه",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ShahGoldLight
                    )
                    Text(
                        text = "SHAHANSHAH",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 18.sp,
                            letterSpacing = 6.sp
                        ),
                        color = ShahSandstone
                    )
                    Text(
                        text = tr(
                            isFa,
                            "موج ${state.save.currentWave}  •  دژ سطح $castleStage  •  ${state.save.ownedHeroIds.size}/۲۴ قهرمان",
                            "Wave ${state.save.currentWave}  •  Stage $castleStage  •  ${state.save.ownedHeroIds.size}/24 Heroes"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = ShahIvory,
                        modifier = Modifier
                            .background(ShahDarkBg.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onPlay,
                        modifier = Modifier
                            .width(240.dp)
                            .height(52.dp)
                            .testTag("play_battle_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShahGold,
                            contentColor = ShahDarkBg
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = tr(
                                isFa,
                                if (state.save.currentWave > 1) "ادامه نبرد (موج ${state.save.currentWave})" else "شروع نبرد",
                                if (state.save.currentWave > 1) "Continue (W${state.save.currentWave})" else "Start Battle"
                            ),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                // End Side: 2-Column Landscape Game Navigation Panel
                Column(
                    modifier = Modifier.width(236.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MenuTile(Modifier.weight(1f), Icons.Default.Groups, tr(isFa, "قهرمانان", "Heroes"), ShahTurquoise, "menu_heroes") {
                            onNavigate(ScreenRoute.HEROES)
                        }
                        MenuTile(Modifier.weight(1f), Icons.Default.Castle, tr(isFa, "دژ", "Castle"), ShahGold, "menu_castle") {
                            onNavigate(ScreenRoute.CASTLE)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MenuTile(Modifier.weight(1f), Icons.Default.Inventory2, tr(isFa, "تجهیزات", "Gear"), ShahSandstone, "menu_inventory") {
                            onNavigate(ScreenRoute.INVENTORY)
                        }
                        MenuTile(Modifier.weight(1f), Icons.Default.Public, tr(isFa, "نقشه", "Map"), ShahTurquoiseLight, "menu_map") {
                            onNavigate(ScreenRoute.MAP)
                        }
                    }
                    MenuTile(
                        Modifier.fillMaxWidth(),
                        Icons.Default.EmojiEvents,
                        tr(isFa, "مأموریت‌ها و دستاوردها", "Missions & Achievements"),
                        ShahCrimsonBright,
                        "menu_missions"
                    ) {
                        onNavigate(ScreenRoute.MISSIONS)
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuTile(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(ShahSurface.copy(alpha = 0.90f))
            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = ShahIvory,
            maxLines = 1
        )
    }
}
