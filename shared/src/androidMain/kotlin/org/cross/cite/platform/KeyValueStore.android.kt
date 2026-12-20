package org.cross.cite.platform

import android.content.Context

private var applicationContext: Context? = null
fun initializeStorage(context: Context) { applicationContext = context.applicationContext }

actual class KeyValueStore actual constructor() {
    private val preferences = checkNotNull(applicationContext).getSharedPreferences("doi_storage", Context.MODE_PRIVATE)
    actual fun get(key: String): String? = try { preferences.getString(key, null) } catch (_: ClassCastException) { null }
    actual fun put(key: String, value: String) {
        check(preferences.edit().putString(key, value).commit()) { "Could not persist data" }
    }
}
