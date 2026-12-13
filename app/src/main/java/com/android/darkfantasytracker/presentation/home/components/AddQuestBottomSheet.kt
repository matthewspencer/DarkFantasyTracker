package com.android.darkfantasytracker.presentation.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.android.darkfantasytracker.core.theme.CoagulatedBlood
import com.android.darkfantasytracker.core.theme.DullBronze
import com.android.darkfantasytracker.core.theme.ObsidianBackground
import com.android.darkfantasytracker.core.theme.SlateSurface
import com.android.darkfantasytracker.core.theme.WroughtIronBorder
import com.android.darkfantasytracker.domain.model.QuestDifficulty
import com.android.darkfantasytracker.domain.model.QuestType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddQuestBottomSheet(
    sheetState: SheetState,
    onDismissRequest: () -> Unit,
    onAddQuest: (title: String, description: String, type: QuestType, difficulty: QuestDifficulty) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(QuestType.DAILY_RITUAL) }
    var selectedDifficulty by remember { mutableStateOf(QuestDifficulty.MEDIUM) }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = SlateSurface,
        shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Text(
                text = "НАЧЕРТАТЬ НОВЫЙ ОБРЯД",
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = DullBronze
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название обряда", fontFamily = FontFamily.Serif) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(3.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DullBronze,
                    unfocusedBorderColor = WroughtIronBorder,
                    focusedLabelColor = DullBronze
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание и суровость", fontFamily = FontFamily.Serif) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(3.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DullBronze,
                    unfocusedBorderColor = WroughtIronBorder,
                    focusedLabelColor = DullBronze
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "ТИП ОБРЯДА",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Serif,
                color = DullBronze
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuestTypeChip(
                    text = "Ритуал",
                    selected = selectedType == QuestType.DAILY_RITUAL,
                    onClick = { selectedType = QuestType.DAILY_RITUAL },
                    modifier = Modifier.weight(1f)
                )
                QuestTypeChip(
                    text = "Контракт",
                    selected = selectedType == QuestType.BOUNTY,
                    onClick = { selectedType = QuestType.BOUNTY },
                    modifier = Modifier.weight(1f)
                )
                QuestTypeChip(
                    text = "Скверна",
                    selected = selectedType == QuestType.CORRUPTION,
                    onClick = { selectedType = QuestType.CORRUPTION },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "СЛОЖНОСТЬ",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Serif,
                color = DullBronze
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuestTypeChip(
                    text = "Лёгкая",
                    selected = selectedDifficulty == QuestDifficulty.EASY,
                    onClick = { selectedDifficulty = QuestDifficulty.EASY },
                    modifier = Modifier.weight(1f)
                )
                QuestTypeChip(
                    text = "Средняя",
                    selected = selectedDifficulty == QuestDifficulty.MEDIUM,
                    onClick = { selectedDifficulty = QuestDifficulty.MEDIUM },
                    modifier = Modifier.weight(1f)
                )
                QuestTypeChip(
                    text = "Суровая",
                    selected = selectedDifficulty == QuestDifficulty.HARD,
                    onClick = { selectedDifficulty = QuestDifficulty.HARD },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAddQuest(title, description, selectedType, selectedDifficulty)
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoagulatedBlood,
                    disabledContainerColor = Color(0xFF241515)
                ),
                shape = RoundedCornerShape(3.dp)
            ) {
                Text(
                    text = "ПРИНЯТЬ ОБРЯД",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun QuestTypeChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(3.dp))
            .background(if (selected) CoagulatedBlood.copy(alpha = 0.5f) else ObsidianBackground)
            .border(
                width = 1.dp,
                color = if (selected) DullBronze else WroughtIronBorder,
                shape = RoundedCornerShape(3.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Serif,
            color = if (selected) DullBronze else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
