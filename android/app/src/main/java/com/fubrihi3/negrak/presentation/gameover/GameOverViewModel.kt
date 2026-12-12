package com.fubrihi3.negrak.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fubrihi3.negrak.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class GameOverViewModel(progressRepository: ProgressRepository) : ViewModel() {

    val state: StateFlow<GameOverUiState> = progressRepository.progress
        .map { progress ->
            GameOverUiState(
                towersBuilt = progress.towersBuilt,
                friendsWaved = progress.friendsWaved,
                bestFloors = progress.bestFloors
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = GameOverUiState()
        )
}
