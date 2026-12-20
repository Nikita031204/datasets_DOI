package org.cross.cite.platform

private fun readStorage(key: String): String? = js("localStorage.getItem(key)")
private fun writeStorage(key: String, value: String): Unit = js("localStorage.setItem(key, value)")

actual class KeyValueStore actual constructor() {
    actual fun get(key: String): String? = try { readStorage(key) } catch (_: Throwable) { null }
    actual fun put(key: String, value: String) { writeStorage(key, value) }
}
