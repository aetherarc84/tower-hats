package com.fubrihi3.negrak.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.fubrihi3.negrak.data.sample.SampleData
import com.fubrihi3.negrak.domain.usecase.GenerateTowerUseCase
import com.fubrihi3.negrak.domain.usecase.ResolvePlacementUseCase
import com.fubrihi3.negrak.domain.usecase.SaveTowerResultUseCase
import com.fubrihi3.negrak.presentation.app.AppViewModel
import com.fubrihi3.negrak.presentation.game.GameViewModel
import com.fubrihi3.negrak.presentation.gameover.GameOverViewModel
import com.fubrihi3.negrak.presentation.menu.MenuViewModel
import com.fubrihi3.negrak.presentation.splash.SplashViewModel

object AppViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repository = ServiceLocator.progressRepository
        val viewModel: ViewModel = when (modelClass) {
            AppViewModel::class.java -> AppViewModel()
            SplashViewModel::class.java -> SplashViewModel()
            MenuViewModel::class.java -> MenuViewModel(repository)
            GameOverViewModel::class.java -> GameOverViewModel(repository)
            GameViewModel::class.java -> GameViewModel(
                progressRepository = repository,
                generateTower = GenerateTowerUseCase(SampleData.friends.size),
                resolvePlacement = ResolvePlacementUseCase(),
                saveTowerResult = SaveTowerResultUseCase(repository)
            )

            else -> throw IllegalArgumentException(modelClass.name)
        }
        return viewModel as T
    }
}
