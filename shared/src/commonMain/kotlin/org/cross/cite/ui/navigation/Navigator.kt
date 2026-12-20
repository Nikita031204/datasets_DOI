package org.cross.cite.ui.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.cross.cite.Screen
import org.cross.cite.platform.BrowserAddress

class Navigator {
    private val address = BrowserAddress()
    private val first = address.initial() ?: Screen.List
    private val _backStack = MutableStateFlow(if (first == Screen.List) listOf(Screen.List) else listOf(Screen.List, first))
    val backStack = _backStack.asStateFlow()
    private val stop = address.observe { screen ->
        val current = _backStack.value
        val index = current.indexOfLast { it == screen }
        _backStack.value = if (index >= 0) current.take(index + 1) else listOf(Screen.List, screen)
    }
    fun open(screen: Screen) {
        if (_backStack.value.last() == screen) return
        _backStack.value = _backStack.value + screen
        address.show(screen)
    }
    fun back() {
        if (_backStack.value.size > 1) {
            _backStack.value = _backStack.value.dropLast(1)
            address.back(_backStack.value.last())
        }
    }
    fun close() = stop()
}
