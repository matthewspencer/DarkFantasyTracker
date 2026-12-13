package com.android.darkfantasytracker.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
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
import com.android.darkfantasytracker.core.theme.DarkFantasyTrackerTheme
import com.android.darkfantasytracker.core.theme.DullBronze
import com.android.darkfantasytracker.core.theme.ObsidianBackground
import com.android.darkfantasytracker.core.theme.SteelMist
import com.android.darkfantasytracker.core.theme.WroughtIronBorder

@Composable
fun SanityBar(
    currentSanity: Int,
    maxSanity: Int,
    modifier: Modifier = Modifier,
    label: String = "РАССУДОК"
) {
    val progress = (currentSanity.toFloat() / maxSanity.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "sanityProgress")

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Psychology,
                contentDescription = null,
                tint = SteelMist,
                modifier = Modifier.padding(end = 6.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = DullBronze,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "$currentSanity / $maxSanity",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = FontFamily.Serif
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(ObsidianBackground)
                .border(1.dp, WroughtIronBorder, RoundedCornerShape(2.dp))
                .padding(1.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(RoundedCornerShape(1.dp))
                    .background(SteelMist)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF070709)
@Composable
fun SanityBarPreview() {
    DarkFantasyTrackerTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            SanityBar(currentSanity = 42, maxSanity = 100)
        }
    }
}
