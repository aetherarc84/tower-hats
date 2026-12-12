package com.fubrihi3.negrak.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fubrihi3.negrak.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MenuViewModel(private val progressRepository: ProgressRepository) : ViewModel() {

    val state: StateFlow<MenuUiState> = progressRepository.progress
        .map { progress ->
            MenuUiState(
                towersBuilt = progress.towersBuilt,
                friendsWaved = progress.friendsWaved,
                bestFloors = progress.bestFloors,
                bigHelper = progress.bigHelper
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = MenuUiState()
        )

    fun onBigHelperChanged(enabled: Boolean) {
        progressRepository.setBigHelper(enabled)
    }
}
