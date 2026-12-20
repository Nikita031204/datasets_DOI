@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package org.cross.cite.platform

import org.cross.cite.Screen
private fun currentHash(): String = js("window.location.hash")
private fun encode(value: String): String = js("encodeURIComponent(value)")
private fun decode(value: String): String = js("decodeURIComponent(value)")
private fun updateAddress(path: String, replace: Boolean): Unit = js("{ if (replace) history.replaceState(null, '', path); else history.pushState({ doiCatalog: true }, '', path); }")
private fun subscribe(callback: () -> Unit): Unit = js("window.addEventListener('popstate', callback)")
private fun unsubscribe(callback: () -> Unit): Unit = js("window.removeEventListener('popstate', callback)")
private fun hasPreviousScreen(): Boolean = js("Boolean(history.state && history.state.doiCatalog)")
private fun browserBack(): Unit = js("history.back()")
actual class BrowserAddress actual constructor() {
    actual fun initial(): Screen? = try {
        val hash = currentHash().removePrefix("#")
        when {
            hash.startsWith("/doi/") -> Screen.Detail(decode(hash.removePrefix("/doi/")))
            hash == "/favorites" -> Screen.Favorites
            else -> Screen.List
        }
    } catch (_: Throwable) { Screen.List }
    actual fun show(screen: Screen, replace: Boolean) {
        val path = when (screen) {
            Screen.List -> "#/"
            Screen.Favorites -> "#/favorites"
            is Screen.Detail -> "#/doi/${encode(screen.doi)}"
        }
        if (currentHash() != path) updateAddress(path, replace)
    }
    actual fun back(screen: Screen) {
        if (hasPreviousScreen()) browserBack() else show(screen, replace = true)
    }
    actual fun observe(onChange: (Screen) -> Unit): () -> Unit {
        val callback = { onChange(initial() ?: Screen.List) }
        subscribe(callback)
        return { unsubscribe(callback) }
    }
}
