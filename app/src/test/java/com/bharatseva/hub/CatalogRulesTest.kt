package com.bharatseva.hub

import com.bharatseva.hub.data.CatalogRules
import com.bharatseva.hub.data.Jurisdictions
import com.bharatseva.hub.model.BilingualText
import com.bharatseva.hub.model.CatalogDocument
import com.bharatseva.hub.model.CatalogItem
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlinx.serialization.json.Json

class CatalogRulesTest {
    private val rules = CatalogRules(setOf("www.ibps.in", "www.irctc.co.in"))
    private val ordinary = CatalogItem("valid", "Service", "site", "jobs", "central", "Publisher",
        null, "https://ssc.gov.in/", emptyList(), BilingualText("Find", "खोजें"),
        "live", null, "2026-11-12", "https://ssc.gov.in/")

    @Test fun bundledCataloguePassesTheSameRulesAsRemoteUpdates() {
        val json = Json { ignoreUnknownKeys = true }
        val assets = File("src/main/assets")
        val hosts = json.decodeFromString<List<String>>(File(assets, "trusted_site_hosts.json").readText())
        val catalogue = json.decodeFromString<CatalogDocument>(File(assets, "catalog.json").readText())
        CatalogRules(hosts.toSet()).validate(catalogue)
    }

    @Test fun rejectsOversizedFieldsWithoutRejectingOrdinaryEntries() {
        rules.validate(CatalogDocument(entries = listOf(ordinary)))
        val oversized = listOf(
            ordinary.copy(name = "x".repeat(161)),
            ordinary.copy(officialOwner = "x".repeat(201)),
            ordinary.copy(whyHelpful = BilingualText("x".repeat(501), "खोजें")),
            ordinary.copy(languages = List(51) { "hi" }),
            ordinary.copy(url = "https://ssc.gov.in/" + "x".repeat(2048))
        )
        oversized.forEach { entry ->
            assertTrue("Oversized field should be rejected", runCatching { rules.validate(CatalogDocument(entries = listOf(entry))) }.isFailure)
        }
    }
    @Test fun rejectsUpdatesWithoutAnyLiveServices() {
        val retired = ordinary.copy(status = "dead")
        val unverified = ordinary.copy(id = "pending", status = "unverified")
        assertTrue(runCatching {
            rules.validate(CatalogDocument(entries = listOf(retired, unverified)))
        }.isFailure)
        rules.validate(CatalogDocument(entries = listOf(retired, unverified, ordinary.copy(id = "live"))))
    }
    @Test fun acceptsOfficialSourceHosts() {
        assertTrue(rules.trustedUrl("https://ssc.gov.in/"))
        assertTrue(rules.trustedUrl("https://www.ibps.in/"))
        assertFalse(rules.trustedUrl("https://ssc.gov.in.example.com/"))
        assertFalse(rules.trustedUrl("http://ssc.gov.in/"))
    }
    @Test fun playIdMustMatchExactly() {
        assertTrue(rules.trustedUrl("https://play.google.com/store/apps/details?id=org.cris.aikyam", "org.cris.aikyam"))
        assertFalse(rules.trustedUrl("https://play.google.com/store/apps/details?id=evil.pkg", "org.cris.aikyam"))
    }
    @Test fun websiteCannotClaimAnAppPackage() {
        assertTrue(runCatching {
            rules.validate(CatalogDocument(entries = listOf(ordinary.copy(packageId = "com.example.other"))))
        }.isFailure)
    }
    @Test fun jurisdictionsAreExactlyCentralAndAllStatesAndUnionTerritories() {
        assertTrue(Jurisdictions.states.size == 36)
        assertTrue("Bihar" in Jurisdictions.all && "central" in Jurisdictions.all)
        assertFalse("All India" in Jurisdictions.all)
    }
    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownJurisdiction() {
        rules.validate(CatalogDocument(entries = listOf(CatalogItem(
            "wrong-state", "Wrong state", "site", "jobs", "All India", "Publisher",
            null, "https://ssc.gov.in/", emptyList(), BilingualText("Find", "खोजें"),
            "live", null, "2026-11-12", "https://ssc.gov.in/"
        ))))
    }
    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownCategory() {
        rules.validate(CatalogDocument(entries = listOf(CatalogItem(
            "wrong-category", "Wrong category", "site", "invented", "central", "Publisher",
            null, "https://ssc.gov.in/", emptyList(), BilingualText("Find", "खोजें"),
            "live", null, "2026-11-12", "https://ssc.gov.in/"
        ))))
    }
    @Test(expected = IllegalArgumentException::class)
    fun refusesUntrustedRemoteEntry() {
        rules.validate(CatalogDocument(entries = listOf(CatalogItem(
            "wrong", "Wrong", "site", "jobs", "central", "Publisher",
            null, "https://impostor.invalid/", emptyList(), BilingualText("Find", "खोजें"),
            "live", null, "2026-11-12", "https://ssc.gov.in/"
        ))))
    }
}
