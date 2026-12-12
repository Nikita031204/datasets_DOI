package org.cross.cite.domain

interface DoiRepository {
    suspend fun getDois(): List<DoiRecord> = getPage().records
    suspend fun getPage(page: Int = 1, query: String = ""): DoiPage
    suspend fun getDoi(doi: String): DoiRecord?
    fun close() {}
}
