package com.bharatseva.hub.data

import com.bharatseva.hub.model.CatalogDocument
import com.bharatseva.hub.model.CatalogItem
import java.net.URI

/** Defense-in-depth. Remote JSON cannot redirect users to arbitrary hosts. */
class CatalogRules(private val approvedHosts: Set<String>) {
    private val categories = setOf("travel", "documents", "jobs", "exams", "health", "farming",
        "money", "state_services", "results", "welfare", "education")
    fun trustedUrl(url: String, appPackage: String? = null): Boolean {
        val parsed = try { URI(url) } catch (_: Exception) { return false }
        val host = parsed.host?.lowercase() ?: return false
        if (parsed.scheme != "https" || parsed.userInfo != null || parsed.port !in listOf(-1, 443)) return false
        if (appPackage != null) {
            val packageMatches = Regex("^[a-zA-Z][\\w]*(\\.[a-zA-Z][\\w]*)+$").matches(appPackage)
            val id = (parsed.rawQuery ?: "").split('&')
                .firstOrNull { it.startsWith("id=") }?.removePrefix("id=")
            return packageMatches && host == "play.google.com" &&
                parsed.path == "/store/apps/details" && id == appPackage
        }
        return host == "gov.in" || host.endsWith(".gov.in") ||
            host == "nic.in" || host.endsWith(".nic.in") ||
            host == "ac.in" || host.endsWith(".ac.in") ||
            host in approvedHosts
    }

    fun validate(doc: CatalogDocument) {
        require(doc.schemaVersion == 1) { "Unsupported catalogue schema" }
        require(doc.entries.isNotEmpty() && doc.entries.size <= 2000) { "Invalid catalogue size" }
        require(doc.entries.any { it.status == "live" }) { "Catalogue must contain at least one live service" }
        require(doc.entries.map { it.id }.distinct().size == doc.entries.size) { "Duplicate entry IDs" }
        val ids = doc.entries.map { it.id }.toSet()
        doc.entries.forEach { e ->
            require(Regex("^[a-z0-9][a-z0-9-]{0,79}$").matches(e.id)) { "Unsafe ID: ${e.id}" }
            require(e.type in setOf("app", "site")) { "Unknown type: ${e.id}" }
            require(e.type != "site" || e.packageId == null) { "Website cannot have an app package: ${e.id}" }
            require(e.category in categories) { "Unknown category: ${e.id}" }
            require(e.status in setOf("live", "merged", "unverified", "dead")) { "Unknown status: ${e.id}" }
            require(e.state in Jurisdictions.all) { "Unknown government: ${e.id}" }
            require(e.name.isNotBlank() && e.officialOwner.isNotBlank()) { "Missing owner/name: ${e.id}" }
            require(e.name.length <= 160 && e.officialOwner.length <= 200) { "Owner/name too long: ${e.id}" }
            require(e.whyHelpful.en.isNotBlank() && e.whyHelpful.hi.isNotBlank()) { "Bilingual note missing: ${e.id}" }
            require(e.whyHelpful.en.length <= 500 && e.whyHelpful.hi.length <= 500) { "Note too long: ${e.id}" }
            require(e.languages.size <= 50 && e.languages.all { it.length <= 35 }) { "Invalid language list: ${e.id}" }
            require(e.url.length <= 2048 && e.sourceUrl.length <= 2048) { "URL too long: ${e.id}" }
            require(Regex("\\d{4}-\\d{2}-\\d{2}").matches(e.lastVerified)) { "Date missing: ${e.id}" }
            require(trustedUrl(e.url, if (e.type == "app") e.packageId ?: "" else null)) { "Untrusted destination: ${e.id}" }
            require(trustedUrl(e.sourceUrl, if (e.sourceUrl.contains("play.google.com/store/apps/details")) e.packageId ?: "" else null)) {
                "Untrusted verification source: ${e.id}"
            }
            require(e.replacedBy == null || (e.replacedBy in ids && e.replacedBy != e.id)) { "Bad replacement: ${e.id}" }
        }
    }
}
