package org.cross.cite.platform
import org.cross.cite.Screen
actual class BrowserAddress actual constructor() {
    actual fun initial(): Screen? = null
    actual fun show(screen: Screen, replace: Boolean) {}
    actual fun back(screen: Screen) {}
    actual fun observe(onChange: (Screen) -> Unit): () -> Unit = {}
}
