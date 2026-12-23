package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.RunRecordEntity
import com.example.data.model.PlayerProgressState
import com.example.data.model.UpgradeType
import com.example.data.repository.GameRepository
import com.example.game.RunSummary
import com.example.util.SoundEffects
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(AppDatabase.getInstance(application).gameDao())
    val soundEffects = SoundEffects()

    val progress: StateFlow<PlayerProgressState> = repository.progressFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlayerProgressState()
        )

    val recentRuns: StateFlow<List<RunRecordEntity>> = repository.recentRunsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun recordRun(summary: RunSummary, onResult: (Boolean) -> Unit) {
        val currentSpeedsterId = progress.value.selectedSpeedsterId
        viewModelScope.launch {
            val isNewRecord = repository.recordRun(
                distanceMeters = summary.distanceMeters,
                coinsEarned = summary.coinsEarned,
                maxSpeedKmh = summary.maxSpeedKmh,
                speedsterId = currentSpeedsterId
            )
            onResult(isNewRecord)
        }
    }

    fun buyUpgrade(type: UpgradeType) {
        viewModelScope.launch {
            val success = repository.buyUpgrade(type)
            if (success) soundEffects.playPurchase(progress.value.soundEnabled)
        }
    }

    fun buySpeedster(speedsterId: String) {
        viewModelScope.launch {
            val success = repository.buySpeedster(speedsterId)
            if (success) soundEffects.playPurchase(progress.value.soundEnabled)
        }
    }

    fun selectSpeedster(speedsterId: String) {
        viewModelScope.launch {
            val success = repository.selectSpeedster(speedsterId)
            if (success) soundEffects.playLaneShift(progress.value.soundEnabled)
        }
    }

    fun toggleSound() {
        viewModelScope.launch {
            repository.toggleSound()
        }
    }

    override fun onCleared() {
        soundEffects.release()
        super.onCleared()
    }
}
