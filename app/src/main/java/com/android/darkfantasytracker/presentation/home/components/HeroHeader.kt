package com.android.darkfantasytracker.presentation.home.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.darkfantasytracker.core.theme.CoagulatedBlood
import com.android.darkfantasytracker.core.theme.DarkFantasyTrackerTheme
import com.android.darkfantasytracker.core.theme.DullBronze
import com.android.darkfantasytracker.core.theme.ObsidianBackground
import com.android.darkfantasytracker.core.theme.SlateSurface
import com.android.darkfantasytracker.core.theme.SteelMist
import com.android.darkfantasytracker.core.theme.WroughtIronBorder
import com.android.darkfantasytracker.domain.model.Hero
import com.android.darkfantasytracker.presentation.components.HpBar
import com.android.darkfantasytracker.presentation.components.SanityBar

@Composable
fun HeroHeader(
    hero: Hero?,
    onResetClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (hero == null) return

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .border(
                width = 1.dp,
                color = WroughtIronBorder,
                shape = RoundedCornerShape(4.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = DullBronze,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hero.name.uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${hero.characterClass} • Уровень ${hero.level}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DullBronze,
                        fontFamily = FontFamily.Serif
                    )
                }

                if (hero.isPsychosis) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(2.dp))
                            .background(CoagulatedBlood)
                            .border(1.dp, DullBronze, RoundedCornerShape(2.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "ПСИХОЗ",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                    }
                }

                if (onResetClick != null) {
                    IconButton(
                        onClick = onResetClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Сбросить путь",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val xpProgress = (hero.currentXp.toFloat() / hero.maxXp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            val animatedXp by animateFloatAsState(targetValue = xpProgress, label = "xpAnim")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ОПЫТ",
                    style = MaterialTheme.typography.labelMedium,
                    color = DullBronze,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = "${hero.currentXp} / ${hero.maxXp} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(ObsidianBackground)
                    .border(1.dp, WroughtIronBorder, RoundedCornerShape(1.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedXp)
                        .background(DullBronze)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            HpBar(currentHp = hero.currentHp, maxHp = hero.maxHp)
            Spacer(modifier = Modifier.height(6.dp))
            SanityBar(currentSanity = hero.sanity, maxSanity = 100)

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = DullBronze,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = "${hero.gold} Золота",
                        style = MaterialTheme.typography.labelMedium,
                        color = DullBronze,
                        fontFamily = FontFamily.Serif
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = SteelMist,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = "${hero.shards} Осколков",
                        style = MaterialTheme.typography.labelMedium,
                        color = SteelMist,
                        fontFamily = FontFamily.Serif
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF070709)
@Composable
fun HeroHeaderPreview() {
    DarkFantasyTrackerTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            HeroHeader(
                hero = Hero(
                    id = 1,
                    name = "Изгнанник",
                    characterClass = "Рыцарь Скверны",
                    level = 3,
                    currentXp = 180,
                    maxXp = 300,
                    currentHp = 85,
                    maxHp = 120,
                    sanity = 35,
                    gold = 250,
                    shards = 12,
                    isPsychosis = true
                ),
                onResetClick = {}
            )
        }
    }
}
