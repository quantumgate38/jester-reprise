package com.wakgoxo7.sezhuh.presentation.app

import androidx.lifecycle.ViewModel
import com.wakgoxo7.sezhuh.core.navigation.Screen
import com.wakgoxo7.sezhuh.domain.model.RoundResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = ArrayDeque<Screen>()
    private var runCounter = 0

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun openRules() {
        push()
        _screen.value = Screen.Rules
    }

    fun startPerformance() {
        push()
        runCounter += 1
        _screen.value = Screen.Game(runCounter)
    }

    fun showResult(result: RoundResult) {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        _screen.value = Screen.GameOver(result)
    }

    fun replayPerformance() {
        backStack.clear()
        backStack.addLast(Screen.Menu)
        runCounter += 1
        _screen.value = Screen.Game(runCounter)
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _screen.value = previous
        return true
    }

    private fun push() {
        val current = _screen.value
        if (current != Screen.Splash) backStack.addLast(current)
    }
}
