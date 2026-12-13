package com.android.darkfantasytracker.presentation.home

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.android.darkfantasytracker.core.theme.CoagulatedBlood
import com.android.darkfantasytracker.core.theme.DullBronze
import com.android.darkfantasytracker.core.theme.ObsidianBackground
import com.android.darkfantasytracker.core.theme.SlateSurface
import com.android.darkfantasytracker.domain.model.Quest
import com.android.darkfantasytracker.domain.model.QuestDifficulty
import com.android.darkfantasytracker.domain.model.QuestType
import com.android.darkfantasytracker.presentation.components.DarkTaskCard
import com.android.darkfantasytracker.presentation.home.components.AddQuestBottomSheet
import com.android.darkfantasytracker.presentation.home.components.BattleCard
import com.android.darkfantasytracker.presentation.home.components.ChronicleBanner
import com.android.darkfantasytracker.presentation.home.components.HeroHeader
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onResetProgress: (() -> Unit)? = null,
    viewModel: HomeViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onEvent(HomeUiEvent.SyncSteps)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val activityPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.onEvent(HomeUiEvent.CheckPermissions)
    }

    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) {
        viewModel.onEvent(HomeUiEvent.CheckPermissions)
    }

    Box(modifier = modifier.fillMaxSize().background(ObsidianBackground)) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { viewModel.onEvent(HomeUiEvent.ShowAddDialog) },
                    containerColor = SlateSurface,
                    contentColor = DullBronze,
                    shape = RoundedCornerShape(3.dp),
                    modifier = Modifier.border(1.dp, CoagulatedBlood, RoundedCornerShape(3.dp))
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Добавить обряд")
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 14.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                HeroHeader(
                    hero = uiState.hero,
                    onResetClick = { viewModel.onEvent(HomeUiEvent.ShowResetDialog) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                BattleCard(
                    contract = uiState.contract,
                    stepsToday = uiState.stepsToday,
                    onSelectContract = { tier ->
                        viewModel.onEvent(HomeUiEvent.SelectContract(tier))
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                AutomaticStepStatusBar(
                    stepsToday = uiState.stepsToday,
                    isPermissionGranted = uiState.isStepPermissionGranted,
                    onRequestPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                        } else {
                            healthPermissionLauncher.launch(setOf(HealthPermission.getReadPermission(StepsRecord::class)))
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                QuestTabs(
                    selectedTab = uiState.selectedTab,
                    onTabSelected = { viewModel.onEvent(HomeUiEvent.SelectTab(it)) }
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.filteredQuests.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "В этой секции нет активных обрядов...\nТьма безмолвствует.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontFamily = FontFamily.Serif
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(
                            items = uiState.filteredQuests,
                            key = { it.id }
                        ) { quest ->
                            QuestItem(
                                quest = quest,
                                onToggleCompleted = { isCompleted ->
                                    viewModel.onEvent(HomeUiEvent.ToggleQuest(quest.id, isCompleted))
                                },
                                onDelete = {
                                    viewModel.onEvent(HomeUiEvent.DeleteQuest(quest.id))
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                ChronicleBanner(text = uiState.chronicleLog)

                Spacer(modifier = Modifier.height(10.dp))
            }

            if (uiState.isAddDialogVisible) {
                AddQuestBottomSheet(
                    sheetState = sheetState,
                    onDismissRequest = { viewModel.onEvent(HomeUiEvent.DismissAddDialog) },
                    onAddQuest = { title, description, type, difficulty ->
                        viewModel.onEvent(HomeUiEvent.AddQuest(title, description, type, difficulty))
                    }
                )
            }

            if (uiState.isResetDialogVisible) {
                AlertDialog(
                    onDismissRequest = { viewModel.onEvent(HomeUiEvent.DismissResetDialog) },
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
                                viewModel.onEvent(HomeUiEvent.ConfirmResetProgress)
                                onResetProgress?.invoke()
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
                            onClick = { viewModel.onEvent(HomeUiEvent.DismissResetDialog) },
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

        // Vignette Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.05f))
                    )
                )
        )
    }
}

@Composable
private fun AutomaticStepStatusBar(
    stepsToday: Int,
    isPermissionGranted: Boolean,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(3.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(end = 6.dp)
            )
            Text(
                text = "Шаги за день: $stepsToday",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
        }

        if (!isPermissionGranted) {
            Button(
                onClick = onRequestPermission,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(2.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.height(28.dp)
            ) {
                Text(
                    text = "Разрешить доступ к шагам",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun QuestItem(
    quest: Quest,
    onToggleCompleted: (Boolean) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rewardText = when (quest.type) {
        QuestType.DAILY_RITUAL, QuestType.BOUNTY -> {
            val xp = when (quest.difficulty) {
                QuestDifficulty.EASY -> "+25 XP"
                QuestDifficulty.MEDIUM -> "+50 XP"
                QuestDifficulty.HARD -> "+100 XP"
            }
            val gold = when (quest.difficulty) {
                QuestDifficulty.EASY -> "+10 Золота"
                QuestDifficulty.MEDIUM -> "+25 Золота"
                QuestDifficulty.HARD -> "+50 Золота"
            }
            "$xp, $gold"
        }
        QuestType.CORRUPTION -> null
    }

    val penaltyText = when (quest.type) {
        QuestType.DAILY_RITUAL, QuestType.BOUNTY -> null
        QuestType.CORRUPTION -> {
            when (quest.difficulty) {
                QuestDifficulty.EASY -> "-10 HP, -15 Рассудка"
                QuestDifficulty.MEDIUM -> "-20 HP, -25 Рассудка"
                QuestDifficulty.HARD -> "-35 HP, -40 Рассудка"
            }
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        DarkTaskCard(
            title = quest.title,
            description = quest.description.ifBlank { null },
            rewardText = rewardText,
            penaltyText = penaltyText,
            isCompleted = quest.isCompleted,
            onToggleCompleted = onToggleCompleted,
            runeSymbol = when (quest.type) {
                QuestType.DAILY_RITUAL -> "ᚱ"
                QuestType.BOUNTY -> "ᚦ"
                QuestType.CORRUPTION -> "ᚼ"
            }
        )

        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Удалить обряд",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
        }
    }
}

@Composable
private fun QuestTabs(
    selectedTab: QuestType,
    onTabSelected: (QuestType) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        QuestType.DAILY_RITUAL to "РИТУАЛЫ",
        QuestType.BOUNTY to "КОНТРАКТЫ",
        QuestType.CORRUPTION to "СКВЕРНА"
    )
    val selectedIndex = tabs.indexOfFirst { it.first == selectedTab }.coerceAtLeast(0)

    TabRow(
        selectedTabIndex = selectedIndex,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp)),
        containerColor = SlateSurface,
        contentColor = DullBronze,
        indicator = { tabPositions ->
            if (selectedIndex < tabPositions.size) {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                    color = CoagulatedBlood,
                    height = 2.dp
                )
            }
        }
    ) {
        tabs.forEachIndexed { index, (type, title) ->
            Tab(
                selected = selectedIndex == index,
                onClick = { onTabSelected(type) },
                text = {
                    Text(
                        text = title,
                        fontFamily = FontFamily.Serif,
                        fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedIndex == index) DullBronze else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )
        }
    }
}
