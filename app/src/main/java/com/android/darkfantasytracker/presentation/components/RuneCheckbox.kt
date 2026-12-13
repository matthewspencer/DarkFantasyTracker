package com.android.darkfantasytracker.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.darkfantasytracker.core.theme.CoagulatedBlood
import com.android.darkfantasytracker.core.theme.DarkFantasyTrackerTheme
import com.android.darkfantasytracker.core.theme.DullBronze
import com.android.darkfantasytracker.core.theme.ObsidianBackground
import com.android.darkfantasytracker.core.theme.WroughtIronBorder

@Composable
fun RuneCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    runeSymbol: String = "ᚱ"
) {
    val borderColor by animateColorAsState(
        targetValue = if (checked) DullBronze else WroughtIronBorder,
        label = "runeBorderColor"
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (checked) CoagulatedBlood.copy(alpha = 0.4f) else ObsidianBackground,
        label = "runeBgColor"
    )
    val symbolColor by animateColorAsState(
        targetValue = if (checked) DullBronze else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
        label = "runeSymbolColor"
    )

    Box(
        modifier = modifier
            .size(30.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(3.dp))
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = runeSymbol,
            color = symbolColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF070709)
@Composable
fun RuneCheckboxPreview() {
    DarkFantasyTrackerTheme {
        Box(modifier = Modifier.size(60.dp), contentAlignment = Alignment.Center) {
            RuneCheckbox(checked = true, onCheckedChange = {})
        }
    }
}
