package org.cross.cite.data

import io.ktor.client.HttpClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.cross.cite.data.dto.DoiAttributesDto
import org.cross.cite.data.dto.JsonApiListDto
import org.cross.cite.data.dto.JsonApiSingleDto
import org.cross.cite.data.mapper.toDomain
import org.cross.cite.data.network.API_BASE_URL
import org.cross.cite.data.network.DoiApi
import org.cross.cite.data.network.createHttpClient
import org.cross.cite.domain.DoiPage
import org.cross.cite.domain.DoiRecord
import org.cross.cite.domain.DoiRepository
import org.cross.cite.domain.LoadException

class DoiRepositoryImpl internal constructor(
    private val client: HttpClient,
    baseUrl: String,
) : DoiRepository {
    constructor() : this(createHttpClient(), API_BASE_URL)

    private val api = DoiApi(client, baseUrl)
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    override suspend fun getPage(page: Int, query: String): DoiPage = load {
        val response = api.getPage(page, query)
        withContext(Dispatchers.Default) {
            val dto = json.decodeFromString<JsonApiListDto<DoiAttributesDto>>(response)
            val records = dto.toDomain()
            DoiPage(
                records = records,
                total = dto.meta?.total ?: records.size,
                page = page,
                hasMore = page < (dto.meta?.totalPages ?: page),
            )
        }
    }

    override suspend fun getDoi(doi: String): DoiRecord? = load {
        val response = api.getDoi(doi) ?: return@load null
        withContext(Dispatchers.Default) {
            json.decodeFromString<JsonApiSingleDto<DoiAttributesDto>>(response).data.toDomain()
        }
    }

    private suspend fun <T> load(block: suspend () -> T): T {
        try {
            return block()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: LoadException) {
            throw error
        } catch (error: SerializationException) {
            throw LoadException.InvalidData(error)
        } catch (error: Throwable) {
            throw LoadException.Network(error)
        }
    }

    override fun close() = client.close()
}
