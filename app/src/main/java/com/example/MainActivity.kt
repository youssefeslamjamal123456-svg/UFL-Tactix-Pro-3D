package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.Localization
import com.example.core.NavTab
import com.example.ui.components.RoyalSidebar
import com.example.ui.components.SafeTabBoundary
import com.example.ui.components.ToastBanner
import com.example.ui.components.TopStatusBar
import com.example.ui.modals.GameModalsOverlay
import com.example.ui.screens.*
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalVoid
import com.example.ui.theme.UFLTactixTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prevHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching { gameViewModel.reportError("thread_${thread.name}", throwable) }
            prevHandler?.uncaughtException(thread, throwable)
        }
        runCatching {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.statusBars())
        }

        setContent {
            val state by gameViewModel.state.collectAsStateWithLifecycle()
            val activeMatch by gameViewModel.activeMatch.collectAsStateWithLifecycle()
            val toast by gameViewModel.toastMessage.collectAsStateWithLifecycle()
            val strings = remember(state.settings.language) { Localization.get(state.settings.language) }

            // Instant RTL/LTR direction flip across the whole app without restart
            CompositionLocalProvider(LocalLayoutDirection provides state.settings.language.layoutDirection) {
                UFLTactixTheme {
                    // Back navigation returns to Command tab or exits live match gracefully
                    BackHandler(enabled = activeMatch != null || state.activeTab != NavTab.COMMAND) {
                        if (activeMatch != null) {
                            gameViewModel.finishAndCloseMatch()
                        } else {
                            gameViewModel.selectTab(NavTab.COMMAND)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFF1F103C), RoyalDeep, RoyalVoid),
                                    radius = 1600f
                                )
                            )
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                    ) {
                        if (activeMatch != null) {
                            LiveMatchScreen(
                                match = activeMatch!!,
                                settings = state.settings,
                                strings = strings,
                                vm = gameViewModel
                            )
                        } else {
                            Row(modifier = Modifier.fillMaxSize()) {
                                // Fixed Landscape Sidebar (all 11 systems)
                                RoyalSidebar(
                                    activeTab = state.activeTab,
                                    strings = strings,
                                    onSelect = { gameViewModel.selectTab(it) }
                                )

                                // Main Content Column with Persistent Top Status Bar
                                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    TopStatusBar(
                                        state = state,
                                        strings = strings,
                                        onPlayMatch = { gameViewModel.openPreMatchBriefing() },
                                        onOpenNotifications = { gameViewModel.showNotifications.value = true },
                                        onToggleSound = { gameViewModel.toggleSound() },
                                        onNextWeek = { gameViewModel.advanceWeek() }
                                    )

                                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        SafeTabBoundary(
                                            tabName = state.activeTab.key,
                                            onError = { label, err -> gameViewModel.reportError(label, err) }
                                        ) {
                                            when (state.activeTab) {
                                                NavTab.COMMAND -> CommandScreen(state, strings, gameViewModel)
                                                NavTab.SQUAD -> SquadAndTacticsScreen(state, strings, gameViewModel)
                                                NavTab.MARKET -> TransferMarketScreen(state, strings, gameViewModel)
                                                NavTab.TRAINING -> TrainingAcademyScreen(state, strings, gameViewModel)
                                                NavTab.CLUB -> ClubFinanceScreen(state, strings, gameViewModel)
                                                NavTab.COMPETITIONS -> CompetitionsScreen(state, strings, gameViewModel)
                                                NavTab.TROPHIES -> TrophiesManagerScreen(state, strings, gameViewModel)
                                                NavTab.MEDIA -> MediaTechScreen(state, strings, gameViewModel)
                                                NavTab.TASKS -> ObjectivesScreen(state, strings, gameViewModel)
                                                NavTab.ASSETS -> AssetPacksScreen(state, strings, gameViewModel)
                                                NavTab.SETTINGS -> SettingsDiagnosticsScreen(state, strings, gameViewModel)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Modals overlay (only composed when active — zero blocking invisible backdrop!)
                        GameModalsOverlay(state = state, strings = strings, vm = gameViewModel)

                        // Royal Purple Toast overlay
                        ToastBanner(
                            message = toast,
                            modifier = Modifier.align(Alignment.TopCenter).padding(top = 56.dp)
                        )
                    }
                }
            }
        }
    }
}
