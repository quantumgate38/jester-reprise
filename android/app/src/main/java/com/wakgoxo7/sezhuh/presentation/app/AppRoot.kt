package com.wakgoxo7.sezhuh.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wakgoxo7.sezhuh.core.di.ServiceLocator
import com.wakgoxo7.sezhuh.core.navigation.Screen
import com.wakgoxo7.sezhuh.presentation.game.GameRoute
import com.wakgoxo7.sezhuh.presentation.gameover.GameOverRoute
import com.wakgoxo7.sezhuh.presentation.menu.MenuRoute
import com.wakgoxo7.sezhuh.presentation.rules.RulesRoute
import com.wakgoxo7.sezhuh.presentation.splash.SplashRoute

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.factory())
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            (context as? Activity)?.finish()
        }
    }

    AnimatedContent(
        targetState = screen,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = {
            if (targetState is Screen.Game) {
                (slideInVertically(animationSpec = tween(380)) { full -> full / 6 } +
                    fadeIn(animationSpec = tween(380))) togetherWith
                    fadeOut(animationSpec = tween(260))
            } else {
                fadeIn(animationSpec = tween(420)) togetherWith fadeOut(animationSpec = tween(320))
            }
        },
        label = "rootScreen"
    ) { target ->
        when (target) {
            Screen.Splash -> SplashRoute(onFinished = appViewModel::openMenu)
            Screen.Menu -> MenuRoute(
                onPlay = appViewModel::startPerformance,
                onRules = appViewModel::openRules
            )
            Screen.Rules -> RulesRoute(onMenu = appViewModel::openMenu)
            is Screen.Game -> GameRoute(
                runId = target.runId,
                onLeave = appViewModel::openMenu,
                onFinished = appViewModel::showResult
            )
            is Screen.GameOver -> GameOverRoute(
                result = target.result,
                onPlayAgain = appViewModel::replayPerformance,
                onMenu = appViewModel::openMenu
            )
        }
    }
}
