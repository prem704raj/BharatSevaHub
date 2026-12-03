package com.bharatseva.hub.data

import java.net.URI

/** Reuse an agency mark only for explicitly reviewed pages of that agency. */
object ServiceIconMappings {
    /** Website records must never borrow an app icon merely because they contain a package ID. */
    fun appPackage(entry: CatalogEntity): String? = entry.packageId?.takeIf { entry.type == "app" && it.isNotBlank() }

    /** The asset was reviewed for this exact listing, not for every future use of its ID. */
    fun hasDirectWebsiteIcon(entry: CatalogEntity, reviewedWebsites: Map<String, String>): Boolean =
        entry.type == "site" && reviewedWebsites[entry.id] == entry.url

    private val examHosts = mapOf(
        "jee-main" to "jeemain.nta.nic.in", "jee-documents" to "jeemain.nta.nic.in", "jee-results" to "jeemain.nta.nic.in",
        "ugc-net" to "ugcnet.nta.nic.in",
        "neet" to "neet.nta.nic.in", "neet-notices" to "neet.nta.nic.in", "neet-results" to "neet.nta.nic.in",
        "cuet" to "cuet.nta.nic.in", "cuet-notices" to "cuet.nta.nic.in", "cuet-results" to "cuet.nta.nic.in"
    )
    private val cbseResults = setOf("cbse-results", "cbse-results-archive", "cbse-results-services")

    /** Websites explicitly reviewed as the web version of these Play Store apps. */
    fun relatedAppIcon(entry: CatalogEntity): String? {
        if (entry.type != "site") return null
        return when (Triple(entry.id, entry.officialOwner, entry.url)) {
            Triple("digilocker-web", "Ministry of Electronics and IT / NeGD", "https://www.digilocker.gov.in/") -> "com.digilocker.android"
            Triple("umang-web", "Ministry of Electronics and IT / NeGD", "https://web.umang.gov.in/") -> "in.gov.umang.negd.g2c"
            Triple("mparivahan-web", "Ministry of Road Transport and Highways", "https://mparivahan.parivahan.gov.in/") -> "com.nic.mparivahan"
            else -> null
        }
    }

    fun relatedWebsiteIcon(entry: CatalogEntity): String? {
        if (entry.type != "site") return null
        val host = runCatching { URI(entry.url).host?.lowercase(java.util.Locale.ROOT) }.getOrNull()
        return when {
            entry.id == "cbse-results" && entry.officialOwner == "Central Board of Secondary Education" &&
                entry.url == "https://www.cbse.gov.in/" -> "cbse"
            entry.id in cbseResults && entry.officialOwner == "Central Board of Secondary Education" &&
                host == "results.cbse.nic.in" -> "cbse"
            entry.officialOwner == "National Testing Agency" && examHosts[entry.id] != null &&
                host == examHosts[entry.id] -> "nta"
            else -> null
        }
    }
}
