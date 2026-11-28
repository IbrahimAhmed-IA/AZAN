package com.example.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.ActiveAdhanBanner
import com.example.ui.components.GovernoratePickerSheet
import com.example.ui.components.cairoTwilightBackground
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.QiblaAndAdhkarScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldContainer
import com.example.ui.theme.BrassGoldLight
import com.example.ui.theme.NightSurface
import com.example.ui.theme.SoftSlateText
import com.example.ui.viewmodel.MuezzinViewModel

private enum class MuezzinDestination(
    val route: String,
    val labelAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "المواقيت", Icons.Filled.Mosque, Icons.Outlined.Mosque),
    SPIRITUAL("spiritual", "القبلة والأذكار", Icons.Filled.Explore, Icons.Outlined.Explore),
    CALENDAR("calendar", "التقويم", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    SETTINGS("settings", "الإعدادات", Icons.Filled.Tune, Icons.Outlined.Tune)
}

@Composable
fun MuezzinApp(
    viewModel: MuezzinViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: MuezzinDestination.HOME.route

    var showGovernorateSheet by remember { mutableStateOf(false) }

    // Enforce authentic Arabic RTL layout regardless of device system language
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .cairoTwilightBackground(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                NavigationBar(
                    containerColor = NightSurface,
                    tonalElevation = 4.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    MuezzinDestination.entries.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.labelAr
                                )
                            },
                            label = {
                                Text(
                                    text = dest.labelAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BrassGoldLight,
                                selectedTextColor = BrassGoldLight,
                                indicatorColor = BrassGoldContainer,
                                unselectedIconColor = SoftSlateText,
                                unselectedTextColor = SoftSlateText
                            ),
                            modifier = Modifier.testTag("nav_${dest.route}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                ActiveAdhanBanner(
                    playbackState = uiState.playbackState,
                    onStop = viewModel::stopAudio
                )

                NavHost(
                    navController = navController,
                    startDestination = MuezzinDestination.HOME.route,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(MuezzinDestination.HOME.route) {
                        HomeScreen(
                            uiState = uiState,
                            onOpenGovernoratePicker = { showGovernorateSheet = true },
                            onSetSummerTime = viewModel::setSummerTime,
                            onTogglePrayerAdhan = viewModel::togglePrayerAdhan,
                            onTestAdhan = viewModel::testAdhan,
                            onTestPreAlert = viewModel::testPrePrayerAlert,
                            onStopAudio = viewModel::stopAudio,
                            onVolumeChange = viewModel::setVolume
                        )
                    }

                    composable(MuezzinDestination.SPIRITUAL.route) {
                        QiblaAndAdhkarScreen(
                            uiState = uiState,
                            onIncrementTasbih = viewModel::incrementTasbih,
                            onSelectTasbihPreset = viewModel::selectTasbihPreset,
                            onResetTasbih = viewModel::resetTasbihCurrent
                        )
                    }

                    composable(MuezzinDestination.CALENDAR.route) {
                        CalendarScreen(
                            uiState = uiState,
                            calculateSchedule = viewModel::calculateScheduleForDate
                        )
                    }

                    composable(MuezzinDestination.SETTINGS.route) {
                        SettingsScreen(
                            uiState = uiState,
                            onOpenGovernoratePicker = { showGovernorateSheet = true },
                            onSetSummerTime = viewModel::setSummerTime,
                            onSetUse24Hour = viewModel::setUse24HourFormat,
                            onAdjustPrayerOffset = viewModel::adjustPrayerOffset,
                            onResetAllOffsets = viewModel::resetAllOffsets,
                            onSetHijriOffset = viewModel::setHijriDayOffset,
                            onVolumeChange = viewModel::setVolume,
                            onSetPrePrayerMinutes = viewModel::setPrePrayerAlertMinutes,
                            onTestAdhan = viewModel::testAdhan,
                            onTestPreAlert = viewModel::testPrePrayerAlert,
                            onStopAudio = viewModel::stopAudio,
                            onCustomAudioPicked = viewModel::onCustomAudioPicked,
                            onRestoreDefaultAudio = viewModel::restoreDefaultAudio
                        )
                    }
                }
            }
        }

        if (showGovernorateSheet) {
            GovernoratePickerSheet(
                selectedGovernorateId = uiState.governorate.id,
                onSelect = { gov ->
                    viewModel.selectGovernorate(gov.id)
                    showGovernorateSheet = false
                },
                onDismiss = { showGovernorateSheet = false }
            )
        }
    }
}
