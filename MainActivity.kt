package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GameViewModel
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RecordsBottomSheet
import com.example.ui.screens.RosterScreen
import com.example.ui.screens.UpgradesScreen
import com.example.ui.theme.DeepAsphalt
import com.example.ui.theme.FlashCrimson
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.SpeedGold
import com.example.ui.theme.SpeedforceTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class AppDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Главная", Icons.Rounded.Home, Icons.Outlined.Home, "tab_home"),
    UPGRADES("Прокачка", Icons.Rounded.Bolt, Icons.Outlined.Bolt, "tab_upgrades"),
    ROSTER("Герои", Icons.Rounded.Groups, Icons.Outlined.Groups, "tab_roster")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpeedforceTheme {
                SpeedforceApp()
            }
        }
    }
}

@Composable
private fun SpeedforceApp(
    viewModel: GameViewModel = viewModel()
) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val recentRuns by viewModel.recentRuns.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    var isPlaying by rememberSaveable { mutableStateOf(false) }
    var showRecordsSheet by rememberSaveable { mutableStateOf(false) }

    if (isPlaying) {
        GameScreen(
            progress = progress,
            soundEffects = viewModel.soundEffects,
            onRunFinished = { summary, onResult ->
                viewModel.recordRun(summary, onResult)
            },
            onExitToHome = {
                isPlaying = false
                currentTab = AppDestination.HOME
            },
            onOpenUpgrades = {
                isPlaying = false
                currentTab = AppDestination.UPGRADES
            },
            onOpenRoster = {
                isPlaying = false
                currentTab = AppDestination.ROSTER
            }
        )
    } else {
        if (currentTab != AppDestination.HOME) {
            BackHandler { currentTab = AppDestination.HOME }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MidnightVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                NavigationBar(
                    containerColor = DeepAsphalt,
                    contentColor = TextPrimary
                ) {
                    AppDestination.entries.forEach { dest ->
                        val selected = currentTab == dest
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = dest },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = {
                                Text(
                                    text = dest.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MidnightVoid,
                                selectedTextColor = SpeedGold,
                                indicatorColor = SpeedGold,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    AppDestination.HOME -> HomeScreen(
                        progress = progress,
                        recentRuns = recentRuns,
                        onStartRun = { isPlaying = true },
                        onToggleSound = viewModel::toggleSound,
                        onOpenRecords = { showRecordsSheet = true },
                        onOpenRoster = { currentTab = AppDestination.ROSTER },
                        onOpenUpgrades = { currentTab = AppDestination.UPGRADES }
                    )

                    AppDestination.UPGRADES -> UpgradesScreen(
                        progress = progress,
                        onBuyUpgrade = viewModel::buyUpgrade
                    )

                    AppDestination.ROSTER -> RosterScreen(
                        progress = progress,
                        onSelectSpeedster = viewModel::selectSpeedster,
                        onBuySpeedster = viewModel::buySpeedster
                    )
                }
            }
        }

        if (showRecordsSheet) {
            RecordsBottomSheet(
                progress = progress,
                recentRuns = recentRuns,
                onDismiss = { showRecordsSheet = false }
            )
        }
    }
}
