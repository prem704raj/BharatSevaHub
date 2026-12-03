package com.bharatseva.hub.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** An unaffiliated directory listing. "live" is not an end-to-end service guarantee. */
@Serializable
data class CatalogDocument(
    @SerialName("schema_version") val schemaVersion: Int = 1,
    val entries: List<CatalogItem> = emptyList()
)

@Serializable
data class BilingualText(
    val en: String = "",
    val hi: String = ""
)

@Serializable
data class CatalogItem(
    val id: String,
    val name: String,
    val type: String,
    val category: String,
    val state: String,
    @SerialName("official_owner") val officialOwner: String,
    @SerialName("package_id") val packageId: String? = null,
    val url: String,
    val languages: List<String> = emptyList(),
    @SerialName("why_helpful") val whyHelpful: BilingualText,
    val status: String,
    @SerialName("replaced_by") val replacedBy: String? = null,
    @SerialName("last_verified") val lastVerified: String,
    @SerialName("source_url") val sourceUrl: String
)
