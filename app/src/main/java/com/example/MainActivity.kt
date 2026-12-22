package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameViewModel
import com.example.game.model.ScreenRoute
import com.example.ui.screens.*
import com.example.ui.theme.ShahGold
import com.example.ui.theme.ShahIvory
import com.example.ui.theme.ShahPersianBlue
import com.example.ui.theme.ShahanshahTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge()
        configureImmersiveMode()

        setContent {
            ShahanshahTheme {
                ShahanshahApp()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) configureImmersiveMode()
    }

    private fun configureImmersiveMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

@Composable
fun ShahanshahApp(vm: GameViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val direction = if (state.save.isPersianRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    LaunchedEffect(state.statusToastFa, state.statusToastEn) {
        val msg = if (state.save.isPersianRtl) state.statusToastFa else state.statusToastEn
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (state.currentScreen) {
                ScreenRoute.MENU -> MainMenuScreen(
                    state = state,
                    onPlay = vm::startOrResumeBattle,
                    onNavigate = vm::navigateTo,
                    onClaimOffline = vm::claimOfflineIncome
                )
                ScreenRoute.BATTLE -> BattleScreen(
                    state = state,
                    onBackToMenu = { vm.navigateTo(ScreenRoute.MENU) },
                    onCastAbility = vm::activateHeroAbility,
                    onCycleSpeed = vm::cycleSpeed,
                    onTogglePause = vm::togglePause,
                    onNextWave = vm::nextWave,
                    onRetryWave = vm::retryWave,
                    onNavigate = vm::navigateTo
                )
                ScreenRoute.HEROES -> HeroesScreen(
                    state = state,
                    onBack = vm::navigateBack,
                    onSelectHero = vm::selectHero,
                    onUnlockHero = vm::unlockHero,
                    onUpgradeHero = vm::upgradeHero,
                    onToggleDeploy = vm::toggleDeployHero
                )
                ScreenRoute.CASTLE -> CastleUpgradeScreen(
                    state = state,
                    onBack = vm::navigateBack,
                    onUpgrade = vm::upgradeCastle
                )
                ScreenRoute.INVENTORY -> InventoryScreen(
                    state = state,
                    onBack = vm::navigateBack,
                    onBuyOrEquip = vm::buyOrEquipItem
                )
                ScreenRoute.MAP -> WorldMapScreen(
                    state = state,
                    onBack = vm::navigateBack,
                    onConquerTerritory = vm::conquerTerritory
                )
                ScreenRoute.MISSIONS -> MissionsScreen(
                    state = state,
                    missionProgress = vm::missionProgress,
                    achievementProgress = vm::achievementProgress,
                    onBack = vm::navigateBack,
                    onClaimMission = vm::claimMission,
                    onClaimAchievement = vm::claimAchievement
                )
                ScreenRoute.SETTINGS -> SettingsScreen(
                    state = state,
                    onBack = vm::navigateBack,
                    onToggleLanguage = { vm.updateSettings(isPersianRtl = it) },
                    onToggleSound = { vm.updateSettings(soundEnabled = it) },
                    onToggleShake = { vm.updateSettings(screenShakeEnabled = it) },
                    onSaveNow = vm::saveNow,
                    onResetProgress = vm::resetProgress
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp, start = 24.dp, end = 24.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = ShahPersianBlue,
                    contentColor = ShahIvory,
                    actionColor = ShahGold
                )
            }
        }
    }
}
