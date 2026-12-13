package com.android.darkfantasytracker.presentation.exile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.android.darkfantasytracker.core.theme.ColdGothicBackground
import com.android.darkfantasytracker.core.theme.DarkGraphiteSurface
import com.android.darkfantasytracker.core.theme.SlateBorderVariant
import com.android.darkfantasytracker.presentation.home.components.HeroHeader
import org.koin.androidx.compose.koinViewModel

@Composable
fun ExileScreen(
    onResetProgress: () -> Unit,
    viewModel: ExileViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColdGothicBackground)
            .padding(16.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            item {
                HeroHeader(
                    hero = uiState.hero,
                    onResetClick = { viewModel.showResetDialog() }
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .border(1.dp, SlateBorderVariant, RoundedCornerShape(4.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkGraphiteSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "ВЫКОВАННЫЕ РЕЛИКВИИ",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val purchasedRelics = uiState.relics.filter { it.isPurchased || it.purchaseCount > 0 }
                        if (purchasedRelics.isEmpty()) {
                            Text(
                                text = "У вас пока нет выкованных артефактов. Посетите Кузницу Душ.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                purchasedRelics.forEach { relic ->
                                    val relicName = when (relic.id) {
                                        "WHETSTONE" -> "Ледяной Точильный Камень (+15% урон задач)"
                                        "BOOTS" -> "Сапоги Скитальца (+25% скорость брони шагов)"
                                        "BLADE_ABYSS" -> "Клинок Бездны (25 урона от 1000 шагов)"
                                        "ELIXIR" -> "Эликсир Ясного Разума (Куплено порций: ${relic.purchaseCount})"
                                        else -> relic.id
                                    }
                                    Text(
                                        text = "• $relicName",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontFamily = FontFamily.Serif
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .border(1.dp, SlateBorderVariant, RoundedCornerShape(4.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkGraphiteSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "СТАТИСТИКА ИЗГНАННИКА",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatItem(label = "Выполнено обрядов", value = "${uiState.completedQuestsCount}")
                            StatItem(label = "Всего золота", value = "${uiState.hero?.gold ?: 0}")
                            StatItem(label = "Осколки Бездны", value = "${uiState.hero?.shards ?: 0}")
                        }
                    }
                }
            }
        }

        if (uiState.isResetDialogVisible) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissResetDialog() },
                containerColor = MaterialTheme.colorScheme.surface,
                title = {
                    Text(
                        text = "СБРОСИТЬ ПУТЬ?",
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                text = {
                    Text(
                        text = "Вы уверены? Весь прогресс, уровень, золото и контракты будут стёрты навсегда!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.confirmReset(onResetProgress)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(3.dp)
                    ) {
                        Text("СБРОСИТЬ", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { viewModel.dismissResetDialog() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("ОТМЕНА", fontFamily = FontFamily.Serif)
                    }
                }
            )
        }
    }
}

@Composable
private fun StatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            fontFamily = FontFamily.Serif
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
