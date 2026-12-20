package org.cross.cite.platform

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.Properties

actual class KeyValueStore actual constructor() {
    private val lock = Any()
    private val path = Path.of(System.getProperty("user.home"), ".datacite-catalog", "storage.properties")
    private fun read(): Properties = Properties().apply {
        if (Files.exists(path)) try { Files.newInputStream(path).use { load(it) } } catch (_: Exception) { clear() }
    }
    actual fun get(key: String): String? = synchronized(lock) { read().getProperty(key) }
    actual fun put(key: String, value: String) = synchronized(lock) {
        val data = read().apply { setProperty(key, value) }
        Files.createDirectories(path.parent)
        val temporary = Files.createTempFile(path.parent, "storage-", ".tmp")
        try {
            Files.newOutputStream(temporary).use { data.store(it, null) }
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING)
        } finally { Files.deleteIfExists(temporary) }
        Unit
    }
}
