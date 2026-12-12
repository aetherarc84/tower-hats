package com.fubrihi3.negrak.presentation.app

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fubrihi3.negrak.core.di.AppViewModelFactory
import com.fubrihi3.negrak.core.navigation.Screen
import com.fubrihi3.negrak.presentation.game.GameScreen
import com.fubrihi3.negrak.presentation.gameover.GameOverScreen
import com.fubrihi3.negrak.presentation.menu.MenuScreen
import com.fubrihi3.negrak.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            activity?.finish()
        }
    }
    AnimatedContent(
        targetState = screen,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = {
            fadeIn(animationSpec = tween(durationMillis = 320)) +
                scaleIn(initialScale = 0.96f) togetherWith
                fadeOut(animationSpec = tween(durationMillis = 240))
        }
    ) { target ->
        when (target) {
            is Screen.Splash -> SplashScreen(
                onFinished = appViewModel::onSplashFinished
            )

            is Screen.Menu -> MenuScreen(
                onPlay = appViewModel::openGame
            )

            is Screen.Game -> GameScreen(
                roundKey = target.roundKey,
                onMenu = appViewModel::openMenu,
                onGameOver = appViewModel::openGameOver
            )

            is Screen.GameOver -> GameOverScreen(
                result = target.result,
                onPlayAgain = appViewModel::openGame,
                onMenu = appViewModel::openMenu
            )
        }
    }
}
