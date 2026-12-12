package com.fubrihi3.negrak.core.navigation

import com.fubrihi3.negrak.domain.model.TowerResult

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data class Game(val roundKey: Int) : Screen

    data class GameOver(val result: TowerResult) : Screen
}
