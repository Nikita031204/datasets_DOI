package org.cross.cite.platform

import org.cross.cite.Screen

expect class BrowserAddress() {
    fun initial(): Screen?
    fun show(screen: Screen, replace: Boolean = false)
    fun back(screen: Screen)
    fun observe(onChange: (Screen) -> Unit): () -> Unit
}
