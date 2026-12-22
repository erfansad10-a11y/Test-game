package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.audio.SoundEffects
import com.example.game.data.GameDatabase
import com.example.game.data.GameRepository
import com.example.game.engine.GameEngine
import com.example.game.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class GameUiState(
    val isLoaded: Boolean = false,
    val currentScreen: ScreenRoute = ScreenRoute.MENU,
    val backStack: List<ScreenRoute> = emptyList(),
    val save: SaveState = GameCatalog.createInitialSaveState(),
    val battle: BattleSnapshot = GameEngine().snapshot(),
    val selectedHeroId: String? = null,
    val offlineIncomeGold: Long = 0L,
    val statusToastFa: String? = null,
    val statusToastEn: String? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(GameDatabase.getInstance(application).saveSlotDao())
    private val engine = GameEngine()
    private val soundEffects = SoundEffects()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var gameLoopJob: Job? = null
    private var autoSaveAccumSec: Float = 0f

    init {
        viewModelScope.launch {
            val loaded = repository.loadSave()
            val offline = if (loaded != null) {
                engine.loadSave(loaded)
                engine.computeOfflineIncomeGold(System.currentTimeMillis())
            } else {
                0L
            }
            pushState(isLoaded = true, offlineIncome = offline)
            startLoop()
        }
    }

    private fun startLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            var lastNs = System.nanoTime()
            while (isActive) {
                delay(16L) // ~60 FPS tick
                val nowNs = System.nanoTime()
                val dt = ((nowNs - lastNs) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.06f)
                lastNs = nowNs

                val screen = _uiState.value.currentScreen
                if (screen == ScreenRoute.BATTLE) {
                    engine.step(dt)
                    drainEvents()
                    autoSaveAccumSec += dt
                    if (autoSaveAccumSec >= 10f) {
                        autoSaveAccumSec = 0f
                        saveNow()
                    }
                    pushState()
                }
            }
        }
    }

    private fun drainEvents() {
        var shouldSave = false
        while (engine.pendingEvents.isNotEmpty()) {
            val ev = engine.pendingEvents.removeAt(0)
            soundEffects.play(ev, engine.save.soundEnabled)
            if (ev == GameEngine.EngineEvent.WAVE_VICTORY || ev == GameEngine.EngineEvent.DEFEAT) {
                shouldSave = true
            }
        }
        if (shouldSave) saveNow()
    }

    private fun pushState(isLoaded: Boolean = _uiState.value.isLoaded, offlineIncome: Long = _uiState.value.offlineIncomeGold) {
        _uiState.update {
            it.copy(
                isLoaded = isLoaded,
                save = engine.save,
                battle = engine.snapshot(),
                offlineIncomeGold = offlineIncome
            )
        }
    }

    fun navigateTo(route: ScreenRoute) {
        _uiState.update { state ->
            if (state.currentScreen == route) return@update state
            val stack = if (route == ScreenRoute.MENU) emptyList() else state.backStack + state.currentScreen
            state.copy(currentScreen = route, backStack = stack, selectedHeroId = null)
        }
        if (route == ScreenRoute.BATTLE && engine.phase == BattlePhase.PREPARING) {
            engine.startWave(engine.save.currentWave)
            pushState()
        }
    }

    fun navigateBack() {
        _uiState.update { state ->
            if (state.selectedHeroId != null) {
                return@update state.copy(selectedHeroId = null)
            }
            if (state.backStack.isEmpty()) {
                state.copy(currentScreen = ScreenRoute.MENU)
            } else {
                state.copy(currentScreen = state.backStack.last(), backStack = state.backStack.dropLast(1))
            }
        }
    }

    fun startOrResumeBattle() {
        if (engine.phase == BattlePhase.PREPARING || engine.phase == BattlePhase.DEFEAT) {
            engine.startWave(engine.save.currentWave)
        } else if (engine.phase == BattlePhase.WAVE_VICTORY) {
            engine.proceedToNextWave()
        }
        navigateTo(ScreenRoute.BATTLE)
        pushState()
    }

    fun activateHeroAbility(heroId: String) {
        if (engine.activateHeroAbility(heroId)) {
            drainEvents()
            pushState()
        }
    }

    fun cycleSpeed() {
        engine.speedMultiplier = when (engine.speedMultiplier) {
            1 -> 2
            2 -> 3
            else -> 1
        }
        pushState()
    }

    fun togglePause() {
        engine.isPaused = !engine.isPaused
        pushState()
    }

    fun nextWave() {
        engine.proceedToNextWave()
        drainEvents()
        pushState()
        saveNow()
    }

    fun retryWave() {
        engine.retryWave()
        drainEvents()
        pushState()
    }

    fun selectHero(heroId: String?) {
        _uiState.update { it.copy(selectedHeroId = heroId) }
    }

    fun upgradeCastle(category: UpgradeCategory) {
        if (engine.upgradeCastle(category)) {
            drainEvents()
            pushState()
            saveNow()
            toast("ارتقا با موفقیت انجام شد", "Castle upgraded!")
        } else {
            toast("طلای کافی ندارید یا به حداکثر رسیده‌اید", "Not enough gold or max level")
        }
    }

    fun unlockHero(heroId: String) {
        if (engine.unlockHero(heroId)) {
            drainEvents()
            pushState()
            saveNow()
            val def = GameCatalog.heroById[heroId]
            toast("${def?.nameFa ?: "قهرمان"} به سپاه پیوست!", "${def?.nameEn ?: "Hero"} joined!")
        } else {
            toast("منابع کافی نیست", "Insufficient gold or gems")
        }
    }

    fun upgradeHero(heroId: String) {
        if (engine.upgradeHero(heroId)) {
            drainEvents()
            pushState()
            saveNow()
        } else {
            toast("طلای کافی نیست", "Not enough gold")
        }
    }

    fun toggleDeployHero(heroId: String) {
        if (engine.toggleDeployHero(heroId)) {
            pushState()
            saveNow()
        } else {
            toast("ظرفیت جایگاه‌ها پر است یا حداقل ۱ قهرمان لازم است", "Slots full or min 1 hero required")
        }
    }

    fun buyOrEquipItem(equipId: String) {
        if (engine.buyOrEquipItem(equipId)) {
            drainEvents()
            pushState()
            saveNow()
            toast("تجهیزات مجهز شد", "Equipment equipped")
        } else {
            toast("منابع کافی نیست", "Not enough resources")
        }
    }

    fun conquerTerritory(territoryId: String) {
        if (engine.conquerTerritory(territoryId)) {
            drainEvents()
            pushState()
            saveNow()
            toast("سرزمین فتح شد!", "Territory conquered!")
        } else {
            toast("ابتدا به موج مورد نیاز برسید", "Reach the required wave first")
        }
    }

    fun claimMission(missionId: String) {
        if (engine.claimMission(missionId)) {
            drainEvents()
            pushState()
            saveNow()
            toast("پاداش مأموریت دریافت شد", "Mission reward claimed!")
        }
    }

    fun claimAchievement(achId: String) {
        if (engine.claimAchievement(achId)) {
            drainEvents()
            pushState()
            saveNow()
            toast("پاداش دستاورد دریافت شد", "Achievement reward claimed!")
        }
    }

    fun claimOfflineIncome() {
        val amount = _uiState.value.offlineIncomeGold
        if (amount > 0L) {
            engine.claimOfflineIncome(amount)
            drainEvents()
            pushState(offlineIncome = 0L)
            saveNow()
            toast("+$amount طلا دریافت شد", "+$amount gold claimed")
        }
    }

    fun updateSettings(isPersianRtl: Boolean? = null, soundEnabled: Boolean? = null, screenShakeEnabled: Boolean? = null) {
        engine.updateSettings(
            isPersianRtl = isPersianRtl ?: engine.save.isPersianRtl,
            soundEnabled = soundEnabled ?: engine.save.soundEnabled,
            screenShakeEnabled = screenShakeEnabled ?: engine.save.screenShakeEnabled
        )
        pushState()
        saveNow()
    }

    fun missionProgress(def: MissionDef): Int = engine.missionProgress(def)
    fun achievementProgress(def: AchievementDef): Int = engine.achievementProgress(def)

    fun saveNow() {
        val snapshot = engine.save
        engine.markSavedTimestamp(System.currentTimeMillis())
        viewModelScope.launch {
            repository.persistSave(snapshot)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            val fresh = repository.resetSave()
            engine.loadSave(fresh)
            pushState(offlineIncome = 0L)
            toast("پیشرفت بازی بازنشانی شد", "Progress reset")
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(statusToastFa = null, statusToastEn = null) }
    }

    private fun toast(fa: String, en: String) {
        _uiState.update { it.copy(statusToastFa = fa, statusToastEn = en) }
    }

    override fun onCleared() {
        super.onCleared()
        soundEffects.release()
    }
}
