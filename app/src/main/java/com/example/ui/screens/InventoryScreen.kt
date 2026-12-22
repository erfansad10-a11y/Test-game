package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.GameUiState
import com.example.game.model.EquipSlot
import com.example.game.model.GameCatalog
import com.example.ui.components.RarityBadge
import com.example.ui.components.RoyalTopBar
import com.example.ui.components.tr
import com.example.ui.theme.*

@Composable
fun InventoryScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onBuyOrEquip: (String) -> Unit
) {
    BackHandler { onBack() }
    val isFa = state.save.isPersianRtl

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShahDarkBg)
    ) {
        RoyalTopBar(
            title = tr(isFa, "خزانه و تجهیزات", "Inventory & Gear"),
            save = state.save,
            onBack = onBack
        )

        // Equipped Summary Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ShahSurface)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EquippedSlotCard(Modifier.weight(1f), EquipSlot.WEAPON, state.save.equippedWeaponId, isFa)
            EquippedSlotCard(Modifier.weight(1f), EquipSlot.ARMOR, state.save.equippedArmorId, isFa)
            EquippedSlotCard(Modifier.weight(1f), EquipSlot.CHARM, state.save.equippedCharmId, isFa)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(GameCatalog.equipment, key = { it.id }) { item ->
                val owned = item.id in state.save.ownedEquipIds
                val equipped = item.id == state.save.equippedWeaponId ||
                    item.id == state.save.equippedArmorId ||
                    item.id == state.save.equippedCharmId
                val canAfford = state.save.gold >= item.priceGold && state.save.gems >= item.priceGems

                val bonuses = buildList {
                    if (item.damageBonusPct > 0f) add("+${(item.damageBonusPct * 100).toInt()}% ${tr(isFa, "آسیب", "DMG")}")
                    if (item.hpBonusPct > 0f) add("+${(item.hpBonusPct * 100).toInt()}% ${tr(isFa, "جان", "HP")}")
                    if (item.speedBonusPct > 0f) add("+${(item.speedBonusPct * 100).toInt()}% ${tr(isFa, "سرعت", "SPD")}")
                    if (item.goldBonusPct > 0f) add("+${(item.goldBonusPct * 100).toInt()}% ${tr(isFa, "طلا", "Gold")}")
                    if (item.defenseFlat > 0f) add("+${item.defenseFlat.toInt()} ${tr(isFa, "دفاع", "DEF")}")
                }.joinToString("  •  ")

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (equipped) ShahPersianBlue.copy(alpha = 0.72f) else ShahSurface, RoundedCornerShape(12.dp))
                        .border(
                            width = if (equipped) 1.5.dp else 1.dp,
                            color = if (equipped) ShahGold else Color(item.rarity.colorHex).copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val icon = when (item.slot) {
                        EquipSlot.WEAPON -> Icons.Default.Security
                        EquipSlot.ARMOR -> Icons.Default.Shield
                        EquipSlot.CHARM -> Icons.Default.AutoAwesome
                    }
                    Icon(icon, contentDescription = null, tint = Color(item.rarity.colorHex), modifier = Modifier.size(30.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(tr(isFa, item.nameFa, item.nameEn), style = MaterialTheme.typography.titleSmall, color = ShahIvory)
                            RarityBadge(item.rarity, isFa)
                        }
                        Text(bonuses, style = MaterialTheme.typography.labelSmall, color = ShahTurquoiseLight)
                    }
                    Button(
                        onClick = { onBuyOrEquip(item.id) },
                        enabled = equipped.not() && (owned || canAfford),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                equipped -> ShahSurfaceVariant
                                owned -> ShahTurquoise
                                else -> ShahGold
                            },
                            contentColor = if (equipped) ShahIvoryMuted else ShahDarkBg
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("equip_btn_${item.id}")
                    ) {
                        val label = when {
                            equipped -> tr(isFa, "مجهز", "Equipped")
                            owned -> tr(isFa, "استفاده", "Equip")
                            else -> "${item.priceGold}g" + if (item.priceGems > 0) "+${item.priceGems}💎" else ""
                        }
                        Text(label, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EquippedSlotCard(modifier: Modifier, slot: EquipSlot, equippedId: String?, isFa: Boolean) {
    val def = equippedId?.let { id -> GameCatalog.equipment.find { it.id == id } }
    Column(
        modifier = modifier
            .background(ShahDarkBg, RoundedCornerShape(10.dp))
            .border(1.dp, if (def != null) Color(def.rarity.colorHex) else ShahSurfaceBorder, RoundedCornerShape(10.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(tr(isFa, slot.titleFa, slot.titleEn), style = MaterialTheme.typography.labelSmall, color = ShahSandstone)
        Text(
            text = def?.let { tr(isFa, it.nameFa, it.nameEn) } ?: tr(isFa, "خالی", "Empty"),
            style = MaterialTheme.typography.labelMedium,
            color = if (def != null) ShahGoldLight else ShahIvoryMuted,
            maxLines = 1
        )
    }
}
