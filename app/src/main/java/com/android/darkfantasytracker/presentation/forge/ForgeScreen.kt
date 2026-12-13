package com.android.darkfantasytracker.presentation.forge

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.darkfantasytracker.core.theme.ColdGothicBackground
import com.android.darkfantasytracker.core.theme.DarkGraphiteSurface
import com.android.darkfantasytracker.core.theme.SlateBorderVariant
import org.koin.androidx.compose.koinViewModel

@Composable
fun ForgeScreen(
    viewModel: ForgeViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            // Message handled or cleared
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ColdGothicBackground)
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .border(1.dp, SlateBorderVariant, RoundedCornerShape(4.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkGraphiteSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Hardware,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "КУЗНИЦА ДУШ",
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Text(
                            text = "${uiState.hero?.gold ?: 0}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontFamily = FontFamily.Serif
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFA78BFA),
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Text(
                            text = "${uiState.hero?.shards ?: 0}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFA78BFA),
                            fontFamily = FontFamily.Serif
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        val relics = uiState.relics

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            item {
                ShopItemCard(
                    title = "Эликсир Ясного Разума",
                    description = "Расходное зелье. Мгновенно восстанавливает +30 Рассудка и снимает морок Психоза.",
                    priceText = "50 Золота",
                    isPurchased = false,
                    purchaseCount = relics.find { it.id == "ELIXIR" }?.purchaseCount ?: 0,
                    onBuy = { viewModel.buyRelic("ELIXIR") }
                )
            }
            item {
                val isPurchased = relics.find { it.id == "WHETSTONE" }?.isPurchased == true
                ShopItemCard(
                    title = "Ледяной Точильный Камень",
                    description = "Постоянная реликвия. Пассивно увеличивает урон от всех Обрядов и Контрактов на +15%.",
                    priceText = "150 Золота",
                    isPurchased = isPurchased,
                    onBuy = { viewModel.buyRelic("WHETSTONE") }
                )
            }
            item {
                val isPurchased = relics.find { it.id == "BOOTS" }?.isPurchased == true
                ShopItemCard(
                    title = "Сапоги Скитальца",
                    description = "Постоянная реликвия. Ускоряет снятие брони шагами (каждые 100 шагов снимают 1.25% брони вместо 1%).",
                    priceText = "200 Золота",
                    isPurchased = isPurchased,
                    onBuy = { viewModel.buyRelic("BOOTS") }
                )
            }
            item {
                val isPurchased = relics.find { it.id == "BLADE_ABYSS" }?.isPurchased == true
                ShopItemCard(
                    title = "Клинок Бездны",
                    description = "Постоянная реликвия. Увеличивает чистый урон от каждых 1000 шагов с 15 до 25 единиц.",
                    priceText = "3 Осколка",
                    isPurchased = isPurchased,
                    onBuy = { viewModel.buyRelic("BLADE_ABYSS") }
                )
            }
        }
    }
}

@Composable
private fun ShopItemCard(
    title: String,
    description: String,
    priceText: String,
    isPurchased: Boolean,
    purchaseCount: Int = 0,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (isPurchased) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                            .border(1.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(2.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "ВЫКОВАНО",
                            color = MaterialTheme.colorScheme.secondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                    }
                } else if (purchaseCount > 0) {
                    Text(
                        text = "Куплено: $purchaseCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Цена: $priceText",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )

                if (!isPurchased) {
                    Button(
                        onClick = onBuy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(3.dp),
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "КУПИТЬ",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    Button(
                        onClick = onBuy,
                        enabled = title.contains("Эликсир"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(3.dp),
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ЕЩЁ РАЗ",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
