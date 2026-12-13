package com.android.darkfantasytracker.presentation.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.darkfantasytracker.core.theme.DarkFantasyTrackerTheme
import com.android.darkfantasytracker.core.theme.DeepObsidianBackground
import com.android.darkfantasytracker.domain.model.ContractTier
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel

@Composable
fun OnboardingIntroScreen(
    onOnboardingFinished: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) {
            onOnboardingFinished()
        }
    }

    OnboardingIntroContent(
        currentStep = uiState.currentStep,
        selectedTier = uiState.selectedTier,
        onNextStep = { viewModel.onEvent(OnboardingUiEvent.NextStep) },
        onPreviousStep = { viewModel.onEvent(OnboardingUiEvent.PreviousStep) },
        onSelectTier = { tier -> viewModel.onEvent(OnboardingUiEvent.SelectTier(tier)) },
        onComplete = { viewModel.onEvent(OnboardingUiEvent.CompleteOnboarding) },
        modifier = modifier
    )
}

@Composable
private fun OnboardingIntroContent(
    currentStep: Int,
    selectedTier: ContractTier,
    onNextStep: () -> Unit,
    onPreviousStep: () -> Unit,
    onSelectTier: (ContractTier) -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepObsidianBackground)
    ) {
        // NES CRT Scanlines Overlay
        NesScanlinesOverlay()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            // Top Bar: Step Progress & Back Navigation
            OnboardingTopBar(
                currentStep = currentStep,
                onPreviousStep = onPreviousStep
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Step Content Animated Transition
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { width -> width } + fadeIn(tween(400)))
                            .togetherWith(slideOutHorizontally { width -> -width } + fadeOut(tween(400)))
                    } else {
                        (slideInHorizontally { width -> -width } + fadeIn(tween(400)))
                            .togetherWith(slideOutHorizontally { width -> width } + fadeOut(tween(400)))
                    }.using(SizeTransform(clip = false))
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "stepTransition"
            ) { step ->
                when (step) {
                    0 -> StepIntroScene()
                    1 -> StepRulesScene()
                    2 -> StepInactionPriceScene()
                    3 -> StepPaceSelectionScene(
                        selectedTier = selectedTier,
                        onSelectTier = onSelectTier
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Action Button
            Button(
                onClick = {
                    if (currentStep < 3) {
                        onNextStep()
                    } else {
                        onComplete()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(3.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary)
            ) {
                Text(
                    text = if (currentStep < 3) "ДАЛЕЕ" else "ПРИНЕСТИ КЛЯТВУ",
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun OnboardingTopBar(
    currentStep: Int,
    onPreviousStep: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (currentStep > 0) {
            IconButton(
                onClick = onPreviousStep,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        } else {
            Spacer(modifier = Modifier.width(36.dp))
        }

        Spacer(modifier = Modifier.width(12.dp))

        // 4 Segment Progress Bar
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0..3) {
                val isActive = i <= currentStep
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(
                            if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(36.dp))
    }
}

@Composable
private fun StepIntroScene() {
    val isInPreview = LocalInspectionMode.current
    val fullText = "Тьма не прощает пустых обещаний. Чтобы не стать её добычей — выйди на охоту за собственными демонами."
    var typedCharCount by remember { mutableIntStateOf(if (isInPreview) fullText.length else 0) }
    var startEyesAnimation by remember { mutableStateOf(isInPreview) }

    LaunchedEffect(isInPreview) {
        if (!isInPreview) {
            startEyesAnimation = true
            delay(500)
            while (typedCharCount < fullText.length) {
                typedCharCount++
                delay(35)
            }
        }
    }

    val eyesFadeInAlpha by animateFloatAsState(
        targetValue = if (startEyesAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 2200),
        label = "eyesFadeIn"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                if (typedCharCount < fullText.length) {
                    typedCharCount = fullText.length
                }
            }
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PixelMonsterEyes(alpha = eyesFadeInAlpha)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "«" + fullText.take(typedCharCount) + "»",
            fontSize = 19.sp,
            lineHeight = 28.sp,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            color = Color(0xFFF4F7FA),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
private fun StepRulesScene() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "ПРАВИЛА ОХОТЫ",
            fontSize = 24.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF4F7FA),
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        PixelSwordAndShieldCanvas()

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f), RoundedCornerShape(4.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .size(32.dp)
                        .padding(end = 12.dp)
                )
                Column {
                    Text(
                        text = "1. ДВИЖЕНИЕ (ШАГИ)",
                        fontSize = 19.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Каждые 100 шагов за день снимают 1% брони чудовища. Каждые 1000 шагов наносят чистый урон.",
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        color = Color(0xFFF4F7FA)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(4.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Assignment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(32.dp)
                        .padding(end = 12.dp)
                )
                Column {
                    Text(
                        text = "2. ОБРЯДЫ И КОНТРАКТЫ",
                        fontSize = 19.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Выполнение ваших дневных задач вонзает клинок в сокрушённую броню и уничтожает HP монстра.",
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        color = Color(0xFFF4F7FA)
                    )
                }
            }
        }
    }
}

@Composable
private fun StepInactionPriceScene() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "ЦЕНА БЕЗДЕЙСТВИЯ",
            fontSize = 24.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        PixelSkullCanvas()

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "«Если ты бездействуешь — демон питается твоей слабостью. Падение Рассудка до нуля погрузит тебя в Психоз и вдвое замедлит твой рост.»",
                    fontSize = 18.sp,
                    lineHeight = 26.sp,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFFF4F7FA)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Потеря Рассудка",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "От пропущенных дней и скверны",
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Морок Психоза",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Штраф -50% к опыту при 0 Рассудка",
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StepPaceSelectionScene(
    selectedTier: ContractTier,
    onSelectTier: (ContractTier) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "ВЫБОР ТЕМПА ОХОТЫ",
            fontSize = 24.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF4F7FA),
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Как часто ты готов встречать своего демона?",
            fontSize = 17.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        PaceCardOption(
            title = "Разведка",
            subtitle = "3 дня • 400 HP",
            description = "Короткие вылазки для плотного графика",
            isSelected = selectedTier == ContractTier.SCOUT,
            onClick = { onSelectTier(ContractTier.SCOUT) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        PaceCardOption(
            title = "Осада",
            subtitle = "5 дней • 700 HP",
            description = "Испытание на рабочую неделю",
            isSelected = selectedTier == ContractTier.ELITE,
            onClick = { onSelectTier(ContractTier.ELITE) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        PaceCardOption(
            title = "Владыка Бездны",
            subtitle = "7 дней • 1050 HP",
            description = "Долгая охота за великую награду",
            isSelected = selectedTier == ContractTier.BOSS,
            onClick = { onSelectTier(ContractTier.BOSS) }
        )
    }
}

@Composable
private fun PixelMonsterEyes(alpha: Float) {
    val infiniteTransition = rememberInfiniteTransition(label = "eyeGlow")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseGlow"
    )

    val currentAlpha = (alpha * pulseGlow).coerceIn(0f, 1f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Canvas(
        modifier = Modifier.size(width = 240.dp, height = 70.dp)
    ) {
        val pixelSize = 8.dp.toPx()
        val eyeWidthPixels = 7
        val eyeHeightPixels = 5

        val leftEyeX = (size.width / 4f) - (eyeWidthPixels * pixelSize / 2f)
        val eyeY = (size.height / 2f) - (eyeHeightPixels * pixelSize / 2f)
        val rightEyeX = (size.width * 3f / 4f) - (eyeWidthPixels * pixelSize / 2f)

        fun drawSingleEye(startX: Float) {
            drawRect(
                color = primaryColor.copy(alpha = 0.25f * currentAlpha),
                topLeft = Offset(startX - pixelSize, eyeY - pixelSize),
                size = Size((eyeWidthPixels + 2) * pixelSize, (eyeHeightPixels + 2) * pixelSize)
            )

            for (row in 0 until eyeHeightPixels) {
                for (col in 0 until eyeWidthPixels) {
                    if ((row == 0 && col == 0) || (row == 0 && col == eyeWidthPixels - 1) ||
                        (row == eyeHeightPixels - 1 && col == 0) || (row == eyeHeightPixels - 1 && col == eyeWidthPixels - 1)
                    ) {
                        continue
                    }
                    drawRect(
                        color = primaryColor.copy(alpha = currentAlpha),
                        topLeft = Offset(startX + col * pixelSize, eyeY + row * pixelSize),
                        size = Size(pixelSize, pixelSize)
                    )
                }
            }

            drawRect(
                color = secondaryColor.copy(alpha = currentAlpha),
                topLeft = Offset(startX + 3 * pixelSize, eyeY + 2 * pixelSize),
                size = Size(pixelSize, pixelSize)
            )
            drawRect(
                color = Color.White.copy(alpha = currentAlpha),
                topLeft = Offset(startX + 4 * pixelSize, eyeY + 1 * pixelSize),
                size = Size(pixelSize, pixelSize)
            )
        }

        drawSingleEye(leftEyeX)
        drawSingleEye(rightEyeX)
    }
}

@Composable
private fun PixelSwordAndShieldCanvas() {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Canvas(
        modifier = Modifier.size(width = 160.dp, height = 80.dp)
    ) {
        val pixelSize = 6.dp.toPx()
        val centerX = size.width / 2f
        val centerY = size.height / 2f

        drawRect(
            color = secondaryColor,
            topLeft = Offset(centerX - 6 * pixelSize, centerY - 5 * pixelSize),
            size = Size(12 * pixelSize, 10 * pixelSize)
        )
        drawRect(
            color = Color.Black.copy(alpha = 0.3f),
            topLeft = Offset(centerX - 4 * pixelSize, centerY - 3 * pixelSize),
            size = Size(8 * pixelSize, 6 * pixelSize)
        )

        for (i in -6..6) {
            drawRect(
                color = primaryColor,
                topLeft = Offset(centerX + i * pixelSize, centerY + i * pixelSize),
                size = Size(pixelSize, pixelSize)
            )
        }
    }
}

@Composable
private fun PixelSkullCanvas() {
    val primaryColor = MaterialTheme.colorScheme.primary

    Canvas(
        modifier = Modifier.size(width = 140.dp, height = 80.dp)
    ) {
        val pixelSize = 6.dp.toPx()
        val centerX = size.width / 2f
        val centerY = size.height / 2f

        drawRect(
            color = primaryColor.copy(alpha = 0.85f),
            topLeft = Offset(centerX - 5 * pixelSize, centerY - 5 * pixelSize),
            size = Size(10 * pixelSize, 8 * pixelSize)
        )
        drawRect(
            color = Color.Black,
            topLeft = Offset(centerX - 3 * pixelSize, centerY - 2 * pixelSize),
            size = Size(2 * pixelSize, 2 * pixelSize)
        )
        drawRect(
            color = Color.Black,
            topLeft = Offset(centerX + 1 * pixelSize, centerY - 2 * pixelSize),
            size = Size(2 * pixelSize, 2 * pixelSize)
        )
        drawRect(
            color = primaryColor,
            topLeft = Offset(centerX - 3 * pixelSize, centerY + 3 * pixelSize),
            size = Size(6 * pixelSize, 2 * pixelSize)
        )
    }
}

@Composable
private fun PaceCardOption(
    title: String,
    subtitle: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val bgColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(width = if (isSelected) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title.uppercase(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = Color(0xFFF4F7FA)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = subtitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary,
                        fontFamily = FontFamily.Serif
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NesScanlinesOverlay() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val scanlineHeight = 4.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawRect(
                color = Color.Black.copy(alpha = 0.15f),
                topLeft = Offset(0f, y),
                size = Size(size.width, scanlineHeight / 2f)
            )
            y += scanlineHeight
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF08090B)
@Composable
fun OnboardingIntroScreenPreview() {
    DarkFantasyTrackerTheme {
        OnboardingIntroContent(
            currentStep = 0,
            selectedTier = ContractTier.SCOUT,
            onNextStep = {},
            onPreviousStep = {},
            onSelectTier = {},
            onComplete = {}
        )
    }
}
