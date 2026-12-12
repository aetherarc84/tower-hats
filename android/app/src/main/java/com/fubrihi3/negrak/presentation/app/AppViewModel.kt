package com.fubrihi3.negrak.presentation.app

import androidx.lifecycle.ViewModel
import com.fubrihi3.negrak.core.navigation.Screen
import com.fubrihi3.negrak.domain.model.TowerResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val current = MutableStateFlow<Screen>(Screen.Splash)

    val screen: StateFlow<Screen> = current.asStateFlow()

    private val backStack = mutableListOf<Screen>()

    private var roundKey = 0

    fun onSplashFinished() {
        if (current.value is Screen.Splash) {
            backStack.clear()
            current.value = Screen.Menu
        }
    }

    fun openGame() {
        pushCurrent()
        roundKey += 1
        current.value = Screen.Game(roundKey)
    }

    fun openGameOver(result: TowerResult) {
        backStack.clear()
        backStack.add(Screen.Menu)
        current.value = Screen.GameOver(result)
    }

    fun openMenu() {
        backStack.clear()
        current.value = Screen.Menu
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        current.value = previous
        return true
    }

    private fun pushCurrent() {
        val screenNow = current.value
        if (screenNow !is Screen.Splash) {
            backStack.add(screenNow)
        }
    }
}
