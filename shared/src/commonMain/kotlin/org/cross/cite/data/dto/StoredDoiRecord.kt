package org.cross.cite.data.dto

import kotlinx.serialization.Serializable
import org.cross.cite.domain.*


@Serializable
internal data class StoredDoiRecord(
    val doi: String,
    val title: String,
    val creators: List<String>,
    val publisher: String?,
    val publicationYear: Int?,
    val resourceType: String,
    val resourceTypeLabel: String?,
    val subjects: List<String>,
    val description: String?,
    val license: String?,
    val version: String?,
    val url: String?,
    val related: List<StoredRelatedIdentifier>,
    val citationCount: Int,
    val viewCount: Int,
    val downloadCount: Int,
)

@Serializable
internal data class StoredRelatedIdentifier(
    val value: String,
    val kind: String,
    val relationType: String,
)


internal fun StoredDoiRecord.toDomain() = DoiRecord(
    doi = doi,
    title = title,
    creators = creators,
    publisher = publisher,
    publicationYear = publicationYear,
    resourceType = ResourceType.entries.firstOrNull { it.name == resourceType } ?: ResourceType.Other,
    resourceTypeLabel = resourceTypeLabel,
    subjects = subjects,
    description = description,
    license = license,
    version = version,
    url = url,
    related = related.map { RelatedIdentifier(it.value, RelatedIdentifierKind.entries.firstOrNull { kind -> kind.name == it.kind } ?: RelatedIdentifierKind.Other, it.relationType) },
    citationCount = citationCount,
    viewCount = viewCount,
    downloadCount = downloadCount,
)

internal fun DoiRecord.toStored() = StoredDoiRecord(
    doi = doi,
    title = title,
    creators = creators,
    publisher = publisher,
    publicationYear = publicationYear,
    resourceType = resourceType.name,
    resourceTypeLabel = resourceTypeLabel,
    subjects = subjects,
    description = description,
    license = license,
    version = version,
    url = url,
    related = related.map { StoredRelatedIdentifier(it.value, it.kind.name, it.relationType) },
    citationCount = citationCount,
    viewCount = viewCount,
    downloadCount = downloadCount,
)
