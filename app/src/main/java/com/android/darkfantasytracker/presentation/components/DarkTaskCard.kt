package com.android.darkfantasytracker.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.darkfantasytracker.core.theme.CoagulatedBlood
import com.android.darkfantasytracker.core.theme.ColdAshText
import com.android.darkfantasytracker.core.theme.DarkFantasyTrackerTheme
import com.android.darkfantasytracker.core.theme.DullBronze
import com.android.darkfantasytracker.core.theme.SlateSurface
import com.android.darkfantasytracker.core.theme.WroughtIronBorder

@Composable
fun DarkTaskCard(
    title: String,
    description: String?,
    rewardText: String?,
    penaltyText: String?,
    isCompleted: Boolean,
    onToggleCompleted: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    runeSymbol: String = "ᚦ"
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .border(
                width = 1.dp,
                color = if (isCompleted) WroughtIronBorder else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(3.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RuneCheckbox(
                checked = isCompleted,
                onCheckedChange = onToggleCompleted,
                runeSymbol = runeSymbol
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    color = if (isCompleted) ColdAshText else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    fontWeight = FontWeight.SemiBold
                )
                if (!description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColdAshText
                    )
                }
                if (!rewardText.isNullOrBlank() || !penaltyText.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row {
                        if (!rewardText.isNullOrBlank()) {
                            Text(
                                text = "Награда: $rewardText",
                                style = MaterialTheme.typography.labelSmall,
                                color = DullBronze,
                                fontFamily = FontFamily.Serif
                            )
                        }
                        if (!rewardText.isNullOrBlank() && !penaltyText.isNullOrBlank()) {
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                        if (!penaltyText.isNullOrBlank()) {
                            Text(
                                text = "Кара: $penaltyText",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoagulatedBlood,
                                fontFamily = FontFamily.Serif
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF070709)
@Composable
fun DarkTaskCardPreview() {
    DarkFantasyTrackerTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            DarkTaskCard(
                title = "Изгнание Древнего Ужаса",
                description = "Завершить ежедневный ритуал фокусировки и записать 3 выполненных обряда.",
                rewardText = "+150 Золота, +20 HP",
                penaltyText = "-15 Рассудка",
                isCompleted = false,
                onToggleCompleted = {}
            )
            Spacer(modifier = Modifier.height(10.dp))
            DarkTaskCard(
                title = "Очищение Фолианта",
                description = "Прочитать 20 страниц древнего фолианта знаний.",
                rewardText = "+50 Золота",
                penaltyText = null,
                isCompleted = true,
                onToggleCompleted = {}
            )
        }
    }
}
