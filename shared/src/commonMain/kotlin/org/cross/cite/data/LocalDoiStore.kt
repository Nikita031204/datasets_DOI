package org.cross.cite.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.cross.cite.data.dto.StoredDoiRecord
import org.cross.cite.data.dto.toDomain
import org.cross.cite.data.dto.toStored
import org.cross.cite.domain.DoiPage
import org.cross.cite.domain.DoiRecord
import org.cross.cite.platform.KeyValueStore

@Serializable
private data class StoredPage(val query: String, val page: Int, val total: Int, val records: List<StoredDoiRecord>)

class LocalDoiStore(private val store: KeyValueStore) {
    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()
    private companion object {
        const val PAGES = "doi.pages"
        const val DETAILS = "doi.details"
        const val FAVORITES = "doi.favorites"
    }
    private inline fun <reified T> read(key: String): T? = try {
        store.get(key)?.let { json.decodeFromString<T>(it) }
    } catch (cancelled: CancellationException) { throw cancelled }
      catch (_: Throwable) { null }

    suspend fun savePage(value: DoiPage, query: String) = withContext(Dispatchers.Default) {
        mutex.withLock {
            val pages = read<List<StoredPage>>(PAGES).orEmpty().filterNot { it.query == query && it.page == value.page }
            store.put(PAGES, json.encodeToString((pages + StoredPage(query, value.page, value.total, value.records.map { it.toStored() })).takeLast(40)))
        }
    }
    suspend fun page(page: Int, query: String): DoiPage? = withContext(Dispatchers.Default) {
        val pages = read<List<StoredPage>>(PAGES).orEmpty()
        pages.firstOrNull { it.page == page && it.query == query }?.let {
            DoiPage(it.records.map { record -> record.toDomain() }, it.total, page, pages.any { next -> next.page == page + 1 && next.query == query }, fromCache = true)
        }
    }
    suspend fun saveDetail(record: DoiRecord) = withContext(Dispatchers.Default) {
        mutex.withLock {
            val details = read<List<StoredDoiRecord>>(DETAILS).orEmpty().filterNot { it.doi == record.doi }
            store.put(DETAILS, json.encodeToString((details + record.toStored()).takeLast(100)))
        }
    }
    suspend fun detail(doi: String): DoiRecord? = withContext(Dispatchers.Default) {
        (read<List<StoredDoiRecord>>(DETAILS).orEmpty().map { it.toDomain() } + favorites() + read<List<StoredPage>>(PAGES).orEmpty().flatMap { it.records }.map { it.toDomain() }).firstOrNull { it.doi == doi }
    }
    fun favorites(): List<DoiRecord> = read<List<StoredDoiRecord>>(FAVORITES).orEmpty().map { it.toDomain() }
    suspend fun saveFavorites(records: List<DoiRecord>) = withContext(Dispatchers.Default) {
        mutex.withLock { store.put(FAVORITES, json.encodeToString(records.map { it.toStored() })) }
    }
}
