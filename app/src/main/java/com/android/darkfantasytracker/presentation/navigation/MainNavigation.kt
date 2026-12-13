package com.android.darkfantasytracker.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.darkfantasytracker.core.theme.DarkGraphiteSurface
import com.android.darkfantasytracker.presentation.bestiary.BestiaryScreen
import com.android.darkfantasytracker.presentation.exile.ExileScreen
import com.android.darkfantasytracker.presentation.forge.ForgeScreen
import com.android.darkfantasytracker.presentation.home.HomeScreen
import kotlinx.coroutines.launch

@Composable
fun MainNavigation(
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val screens = listOf(
        Screen.Hunt,
        Screen.Forge,
        Screen.Bestiary,
        Screen.Exile
    )
    val pagerState = rememberPagerState(pageCount = { screens.size })
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            Column {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outline
                )
                IceGothicBottomBar(
                    selectedIndex = pagerState.currentPage,
                    screens = screens,
                    onTabSelected = { index ->
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { page ->
            when (page) {
                0 -> HomeScreen()
                1 -> ForgeScreen()
                2 -> BestiaryScreen()
                3 -> ExileScreen(onResetProgress = onResetProgress)
            }
        }
    }
}

@Composable
private fun IceGothicBottomBar(
    selectedIndex: Int,
    screens: List<Screen>,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
            .height(64.dp)
            .background(DarkGraphiteSurface),
        containerColor = DarkGraphiteSurface,
        tonalElevation = 0.dp
    ) {
        screens.forEachIndexed { index, screen ->
            val selected = selectedIndex == index
            val activeColor = MaterialTheme.colorScheme.secondary
            val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

            NavigationBarItem(
                icon = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .height(2.dp)
                                    .width(28.dp)
                                    .background(activeColor)
                            )
                        }
                        Icon(
                            imageVector = screen.icon,
                            contentDescription = screen.title
                        )
                    }
                },
                label = {
                    Text(
                        text = screen.title,
                        fontFamily = FontFamily.Serif,
                        fontSize = 11.sp
                    )
                },
                selected = selected,
                onClick = {
                    onTabSelected(index)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = activeColor,
                    selectedTextColor = activeColor,
                    unselectedIconColor = inactiveColor,
                    unselectedTextColor = inactiveColor,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}
