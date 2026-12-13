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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.darkfantasytracker.core.theme.DarkFantasyTrackerTheme
import com.android.darkfantasytracker.domain.engine.BattleEngine
import com.android.darkfantasytracker.domain.model.ContractStatus
import com.android.darkfantasytracker.domain.model.ContractTier
import com.android.darkfantasytracker.domain.model.MonsterContract

@Composable
fun BattleCard(
    contract: MonsterContract?,
    stepsToday: Int,
    onSelectContract: (ContractTier) -> Unit,
    modifier: Modifier = Modifier
) {
    if (contract == null || contract.status == ContractStatus.FAILED) {
        ContractSelectionCard(
            onSelectContract = onSelectContract,
            modifier = modifier
        )
    } else {
        when (contract.status) {
            ContractStatus.ACTIVE -> ActiveContractCard(
                contract = contract,
                stepsToday = stepsToday,
                modifier = modifier
            )
            ContractStatus.CAMP_REST -> CampRestCard(
                contract = contract,
                modifier = modifier
            )
            ContractStatus.FAILED -> ContractSelectionCard(
                onSelectContract = onSelectContract,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun ActiveContractCard(
    contract: MonsterContract,
    stepsToday: Int,
    modifier: Modifier = Modifier
) {
    val effectiveArmor = BattleEngine.calculateEffectiveArmor(stepsToday, contract.baseArmorPercent)
    val stepsForZeroArmor = BattleEngine.calculateStepsForZeroArmor(stepsToday, contract.baseArmorPercent)
    val taskEfficiency = 100 - effectiveArmor
    val todayEpoch = BattleEngine.getCurrentEpochDay()
    val remainingDays = (contract.startDateEpochDay + contract.durationDays - todayEpoch).coerceAtLeast(0)

    val hpProgress = (contract.currentHp.toFloat() / contract.maxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animatedHp by animateFloatAsState(targetValue = hpProgress, label = "monsterHp")

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                    )
                ),
                shape = RoundedCornerShape(4.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                    imageVector = Icons.Default.BugReport,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = contract.name.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${contract.tier.title} • Осталось: $remainingDays дн.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontFamily = FontFamily.Serif
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f), RoundedCornerShape(2.dp))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .height(14.dp)
                    )
                    Text(
                        text = "$effectiveArmor%",
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ЗДОРОВЬЕ ВРАГА",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = "${contract.currentHp} / ${contract.maxHp} HP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(2.dp))
                    .padding(1.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedHp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(MaterialTheme.colorScheme.primary)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Эффективность атак: $taskEfficiency%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = if (stepsForZeroArmor > 0) "Ещё $stepsForZeroArmor шагов до 0% брони" else "Броня сокрушена!",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontFamily = FontFamily.Serif
                )
            }
        }
    }
}

@Composable
private fun CampRestCard(
    contract: MonsterContract,
    modifier: Modifier = Modifier
) {
    val todayEpoch = BattleEngine.getCurrentEpochDay()
    val remainingDays = (contract.startDateEpochDay + contract.durationDays - todayEpoch).coerceAtLeast(0)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(4.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(end = 12.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ПРИВАЛ У КОСТРА",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Враг «${contract.name}» повержен! Режим отдыха (осталось $remainingDays дн.)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Бонус: +20% золота и +5 рассудка за обряды",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontFamily = FontFamily.Serif
                )
            }
        }
    }
}

@Composable
private fun ContractSelectionCard(
    onSelectContract: (ContractTier) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = "ВЫБОР НОВОГО КОНТРАКТА",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Прошлый контракт завершен. Выберите цель для охоты:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ContractOptionButton(
                    tier = ContractTier.SCOUT,
                    onClick = { onSelectContract(ContractTier.SCOUT) },
                    modifier = Modifier.weight(1f)
                )
                ContractOptionButton(
                    tier = ContractTier.ELITE,
                    onClick = { onSelectContract(ContractTier.ELITE) },
                    modifier = Modifier.weight(1f)
                )
                ContractOptionButton(
                    tier = ContractTier.BOSS,
                    onClick = { onSelectContract(ContractTier.BOSS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ContractOptionButton(
    tier: ContractTier,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ),
        shape = RoundedCornerShape(3.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = tier.title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
            Text(
                text = "${tier.durationDays}дн • ${tier.maxHp}HP",
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF08090B)
@Composable
fun BattleCardPreview() {
    DarkFantasyTrackerTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            BattleCard(
                contract = MonsterContract(
                    id = 1,
                    name = "Костяной Голем",
                    tier = ContractTier.ELITE,
                    maxHp = 700,
                    currentHp = 420,
                    baseArmorPercent = 80,
                    startDateEpochDay = BattleEngine.getCurrentEpochDay(),
                    durationDays = 5,
                    status = ContractStatus.ACTIVE,
                    goldReward = 200
                ),
                stepsToday = 4500,
                onSelectContract = {}
            )
        }
    }
}
