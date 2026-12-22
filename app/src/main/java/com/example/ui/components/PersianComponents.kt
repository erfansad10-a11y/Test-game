package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonetizationOn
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.HeroDef
import com.example.game.model.SaveState
import com.example.ui.battle.SpriteAtlas
import com.example.ui.theme.*

fun formatCompact(value: Long): String = when {
    value >= 1_000_000L -> String.format("%.1fM", value / 1_000_000.0)
    value >= 10_000L -> String.format("%.1fK", value / 1_000.0)
    else -> value.toString()
}

fun tr(isFa: Boolean, fa: String, en: String): String = if (isFa) fa else en

@Composable
fun ResourcePill(
    icon: ImageVector,
    tint: Color,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(ShahDarkBg.copy(alpha = 0.84f), RoundedCornerShape(16.dp))
            .border(1.dp, tint.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = ShahIvory,
            maxLines = 1
        )
    }
}

@Composable
fun ResourceStrip(save: SaveState, compact: Boolean = false, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ResourcePill(Icons.Default.MonetizationOn, CombatGold, formatCompact(save.gold))
        ResourcePill(Icons.Default.Diamond, ShahTurquoiseLight, save.gems.toString())
        if (!compact) {
            ResourcePill(Icons.Default.MenuBook, ShahSandstone, save.knowledge.toString())
            ResourcePill(Icons.Default.AutoAwesome, ShahGoldLight, save.relics.toString())
        }
    }
}

@Composable
fun RoyalTopBar(
    title: String,
    save: SaveState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(ShahPersianBlue.copy(alpha = 0.96f), ShahDarkBg.copy(alpha = 0.95f))
                )
            )
            .displayCutoutPadding()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("top_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = ShahGold
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
            color = ShahGoldLight,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )
        ResourceStrip(save = save, compact = false)
        trailing()
    }
}

/**
 * High-resolution illustrated hero portrait rendered from real transparent PNG sprites
 * matching the exact characters fighting on the battlefield.
 */
@Composable
fun HeroPortrait(
    hero: HeroDef,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    showBorder: Boolean = true
) {
    val accent = Color(hero.accentHex)
    val secondary = Color(hero.secondaryHex)
    val rarityColor = Color(hero.rarity.colorHex)
    val spriteRes = SpriteAtlas.heroSpriteRes(hero)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.42f), secondary.copy(alpha = 0.92f), ShahDarkBg)
                )
            )
            .then(
                if (showBorder) Modifier.border(1.5.dp, rarityColor.copy(alpha = 0.92f), RoundedCornerShape(10.dp))
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = spriteRes),
            contentDescription = hero.nameEn,
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun RarityBadge(rarity: com.example.game.model.Rarity, isPersian: Boolean) {
    val c = Color(rarity.colorHex)
    Box(
        modifier = Modifier
            .background(c.copy(alpha = 0.22f), RoundedCornerShape(6.dp))
            .border(1.dp, c.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 1.dp)
    ) {
        Text(
            text = tr(isPersian, rarity.titleFa, rarity.titleEn),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = c
        )
    }
}
