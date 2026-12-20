package org.cross.cite.platform

expect class KeyValueStore() {
    fun get(key: String): String?
    fun put(key: String, value: String)
}
