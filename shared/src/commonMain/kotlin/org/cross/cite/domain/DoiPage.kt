package org.cross.cite.domain

data class DoiPage(
    val records: List<DoiRecord>,
    val total: Int,
    val page: Int,
    val hasMore: Boolean,
    val fromCache: Boolean = false,
)
