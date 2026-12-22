package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.GameUiState
import com.example.game.model.AchievementDef
import com.example.game.model.GameCatalog
import com.example.game.model.MissionDef
import com.example.ui.components.RoyalTopBar
import com.example.ui.components.tr
import com.example.ui.theme.*

@Composable
fun MissionsScreen(
    state: GameUiState,
    missionProgress: (MissionDef) -> Int,
    achievementProgress: (AchievementDef) -> Int,
    onBack: () -> Unit,
    onClaimMission: (String) -> Unit,
    onClaimAchievement: (String) -> Unit
) {
    BackHandler { onBack() }
    val isFa = state.save.isPersianRtl
    var tab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShahDarkBg)
    ) {
        RoyalTopBar(
            title = tr(isFa, "مأموریت‌ها و دستاوردها", "Missions & Achievements"),
            save = state.save,
            onBack = onBack
        )

        SecondaryTabRow(
            selectedTabIndex = tab,
            containerColor = ShahSurface,
            contentColor = ShahGoldLight
        ) {
            Tab(
                selected = tab == 0,
                onClick = { tab = 0 },
                text = { Text(tr(isFa, "مأموریت‌های روزانه", "Daily Missions")) }
            )
            Tab(
                selected = tab == 1,
                onClick = { tab = 1 },
                text = { Text(tr(isFa, "دستاوردها", "Achievements")) }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (tab == 0) {
                items(GameCatalog.missions, key = { it.id }) { m ->
                    val prog = missionProgress(m)
                    val claimed = m.id in state.save.claimedMissionIds
                    val ready = prog >= m.target && !claimed
                    QuestCard(
                        title = tr(isFa, m.titleFa, m.titleEn),
                        rewardText = "${m.rewardGold}g  •  ${m.rewardGems}💎  •  ${m.rewardKnowledge}📖",
                        progress = prog.coerceAtMost(m.target),
                        target = m.target,
                        claimed = claimed,
                        ready = ready,
                        isFa = isFa,
                        testTag = "claim_mission_${m.id}",
                        onClaim = { onClaimMission(m.id) }
                    )
                }
            } else {
                items(GameCatalog.achievements, key = { it.id }) { a ->
                    val prog = achievementProgress(a)
                    val claimed = a.id in state.save.claimedAchievementIds
                    val ready = prog >= a.target && !claimed
                    QuestCard(
                        title = tr(isFa, a.titleFa, a.titleEn),
                        rewardText = "${a.rewardGems}💎  •  ${a.rewardRelics}✨",
                        progress = prog.coerceAtMost(a.target),
                        target = a.target,
                        claimed = claimed,
                        ready = ready,
                        isFa = isFa,
                        testTag = "claim_ach_${a.id}",
                        onClaim = { onClaimAchievement(a.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestCard(
    title: String,
    rewardText: String,
    progress: Int,
    target: Int,
    claimed: Boolean,
    ready: Boolean,
    isFa: Boolean,
    testTag: String,
    onClaim: () -> Unit
) {
    val ratio = if (target > 0) (progress.toFloat() / target).coerceIn(0f, 1f) else 0f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ShahSurface, RoundedCornerShape(14.dp))
            .border(1.dp, if (ready) ShahGold else ShahSurfaceBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = ShahIvory)
            Text(rewardText, style = MaterialTheme.typography.labelSmall, color = ShahGoldLight)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (ready || claimed) CombatHeal else ShahTurquoise,
                    trackColor = ShahDarkBg
                )
                Text("$progress/$target", style = MaterialTheme.typography.labelSmall, color = ShahIvoryMuted)
            }
        }
        Button(
            onClick = onClaim,
            enabled = ready,
            modifier = Modifier
                .height(48.dp)
                .testTag(testTag),
            colors = ButtonDefaults.buttonColors(
                containerColor = when {
                    claimed -> ShahSurfaceVariant
                    ready -> ShahGold
                    else -> ShahPersianBlue
                },
                contentColor = if (ready) ShahDarkBg else ShahIvoryMuted
            )
        ) {
            Text(
                text = when {
                    claimed -> tr(isFa, "دریافت شد", "Claimed")
                    ready -> tr(isFa, "دریافت", "Claim")
                    else -> tr(isFa, "ناتمام", "Locked")
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}
