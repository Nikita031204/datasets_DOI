package org.cross.cite.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class JsonApiListDto<A>(
    val data: List<JsonApiResourceDto<A>>,
    val meta: JsonApiMetaDto? = null,
)

@Serializable
data class JsonApiSingleDto<A>(
    val data: JsonApiResourceDto<A>,
)

@Serializable
data class JsonApiResourceDto<A>(
    val id: String,
    val type: String,
    val attributes: A,
)

@Serializable
data class JsonApiMetaDto(
    val total: Int,
    val totalPages: Int = 1,
    val page: Int = 1,
)

@Serializable
data class DoiAttributesDto(
    val doi: String,
    val prefix: String? = null,
    val suffix: String? = null,
    val creators: List<CreatorDto> = emptyList(),
    val titles: List<TitleDto> = emptyList(),
    val publisher: JsonElement? = null,
    val publicationYear: Int? = null,
    val subjects: List<SubjectDto> = emptyList(),
    val language: String? = null,
    val types: TypesDto? = null,
    val relatedIdentifiers: List<RelatedIdentifierDto> = emptyList(),
    val version: String? = null,
    val rightsList: List<RightsDto> = emptyList(),
    val descriptions: List<DescriptionDto> = emptyList(),
    val url: String? = null,
    val state: String? = null,
    val viewCount: Int? = null,
    val downloadCount: Int? = null,
    val citationCount: Int? = null,
)

@Serializable
data class CreatorDto(
    val name: String,
    val nameType: String? = null,
    val givenName: String? = null,
    val familyName: String? = null,
    val affiliation: List<JsonElement> = emptyList(),
)

@Serializable
data class TitleDto(
    val title: String,
    val titleType: String? = null,
    val lang: String? = null,
)

@Serializable
data class SubjectDto(
    val subject: String,
)

@Serializable
data class TypesDto(
    val resourceTypeGeneral: String? = null,
    val resourceType: String? = null,
)

@Serializable
data class RelatedIdentifierDto(
    val relatedIdentifier: String,
    val relatedIdentifierType: String,
    val relationType: String,
    val resourceTypeGeneral: String? = null,
)

@Serializable
data class RightsDto(
    val rights: String,
    val rightsUri: String? = null,
)

@Serializable
data class DescriptionDto(
    val description: String,
    val descriptionType: String? = null,
)
