package org.cross.cite.data.network

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.appendPathSegments
import org.cross.cite.domain.LoadException

internal class DoiApi(private val client: HttpClient, private val baseUrl: String) {
    suspend fun getPage(page: Int, query: String): String {
        val response = client.get("$baseUrl/dois") {
            header("Accept", "application/vnd.api+json")
            parameter("page[size]", 25)
            parameter("page[number]", page)
            parameter("sort", "-created")
            if (query.isNotBlank()) parameter("query", query.trim())
        }
        if (response.status.value !in 200..299) throw LoadException.Http(response.status.value)
        return response.bodyAsText()
    }

    suspend fun getDoi(doi: String): String? {
        val response = client.get(baseUrl) {
            url { appendPathSegments("dois", doi, encodeSlash = true) }
            header("Accept", "application/vnd.api+json")
        }
        if (response.status == HttpStatusCode.NotFound) return null
        if (response.status.value !in 200..299) throw LoadException.Http(response.status.value)
        return response.bodyAsText()
    }
}
