package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.game.GameUiState
import com.example.ui.components.RoyalTopBar
import com.example.ui.components.tr
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onToggleLanguage: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleShake: (Boolean) -> Unit,
    onSaveNow: () -> Unit,
    onResetProgress: () -> Unit
) {
    BackHandler { onBack() }
    val isFa = state.save.isPersianRtl
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShahDarkBg)
    ) {
        RoyalTopBar(
            title = tr(isFa, "تنظیمات", "Settings"),
            save = state.save,
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SettingToggleRow(
                    title = tr(isFa, "زبان فارسی (راست‌به‌چپ)", "Persian Language (RTL)"),
                    subtitle = tr(isFa, "تغییر جهت و متن‌ها به فارسی یا انگلیسی", "Switch between Persian RTL and English LTR"),
                    checked = state.save.isPersianRtl,
                    testTag = "setting_rtl_switch",
                    onCheckedChange = onToggleLanguage
                )
            }
            item {
                SettingToggleRow(
                    title = tr(isFa, "افکت‌های صوتی", "Sound Effects"),
                    subtitle = tr(isFa, "صدای شلیک مهارت، پیروزی و ظهور دیو", "Audio cues for abilities, victories & bosses"),
                    checked = state.save.soundEnabled,
                    testTag = "setting_sound_switch",
                    onCheckedChange = onToggleSound
                )
            }
            item {
                SettingToggleRow(
                    title = tr(isFa, "لرزش تصویر نبرد", "Screen Shake"),
                    subtitle = tr(isFa, "لرزش هنگام ضربه‌های سنگین و شهاب‌سنگ", "Impact shake for heavy hits & meteors"),
                    checked = state.save.screenShakeEnabled,
                    testTag = "setting_shake_switch",
                    onCheckedChange = onToggleShake
                )
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ShahSurface, RoundedCornerShape(14.dp))
                        .border(1.dp, ShahSurfaceBorder, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(tr(isFa, "آمار امپراتوری", "Empire Stats"), style = MaterialTheme.typography.titleSmall, color = ShahGoldLight)
                    Text(
                        text = tr(
                            isFa,
                            "بالاترین موج: ${state.save.highestWave}  •  دشمنان شکست‌خورده: ${state.save.totalKills}  •  دیوهای شکست‌خورده: ${state.save.totalBossesDefeated}",
                            "Highest Wave: ${state.save.highestWave}  •  Kills: ${state.save.totalKills}  •  Bosses: ${state.save.totalBossesDefeated}"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ShahIvoryMuted
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onSaveNow,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_now_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = ShahTurquoise, contentColor = ShahDarkBg)
                        ) {
                            Text(tr(isFa, "ذخیره فوری", "Save Now"))
                        }
                        OutlinedButton(
                            onClick = { confirmReset = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reset_progress_button")
                        ) {
                            Text(tr(isFa, "بازنشانی", "Reset"), color = ShahCrimsonBright)
                        }
                    }
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = ShahSurface,
            title = { Text(tr(isFa, "بازنشانی کامل بازی؟", "Reset all progress?"), color = ShahCrimsonBright) },
            text = {
                Text(
                    tr(isFa, "تمام طلا، موج‌ها، قهرمانان و تجهیزات ذخیره شده پاک می‌شوند.", "All saved waves, gold, heroes, and equipment will be cleared."),
                    color = ShahIvory
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmReset = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ShahCrimsonBright, contentColor = ShahIvory)
                ) {
                    Text(tr(isFa, "بله، پاک شود", "Reset"))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text(tr(isFa, "انصراف", "Cancel"), color = ShahSandstone)
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ShahSurface, RoundedCornerShape(14.dp))
            .border(1.dp, ShahSurfaceBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = ShahIvory)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ShahIvoryMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
