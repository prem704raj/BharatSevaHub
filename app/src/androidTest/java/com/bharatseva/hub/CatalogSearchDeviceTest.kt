package com.bharatseva.hub

import android.os.SystemClock
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bharatseva.hub.data.CatalogEntity
import com.bharatseva.hub.data.CatalogSearch
import com.bharatseva.hub.model.CatalogDocument
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CancellationException

@RunWith(AndroidJUnit4::class)
class CatalogSearchDeviceTest {
    @Test fun searchesBundledAndExpandedCataloguesAndStopsCancelledWork() {
        val assets = InstrumentationRegistry.getInstrumentation().targetContext.assets
        val document = Json { ignoreUnknownKeys = true }.decodeFromString<CatalogDocument>(
            assets.open("catalog.json").bufferedReader().use { it.readText() })
        val entries = document.entries.map { e ->
            CatalogEntity(e.id, e.name, e.type, e.category, e.state, e.officialOwner,
                e.packageId, e.url, e.languages.joinToString("|"), e.whyHelpful.en, e.whyHelpful.hi,
                e.status, e.replacedBy, e.lastVerified, e.sourceUrl)
        }
        val central = entries.filter { it.status == "live" && it.state == "central" }
        val bundledStarted = SystemClock.elapsedRealtime()
        val bundledMatches = CatalogSearch.find(entries, "central", query = "jee mains")
        val bundledElapsed = SystemClock.elapsedRealtime() - bundledStarted
        Log.i("BharatSearchTest", "Bundled catalogue (${central.size} central entries) searched in ${bundledElapsed}ms")
        assertTrue("The bundled search should find JEE Main", bundledMatches.any { it.id == "jee-main" })
        assertTrue("Bihar should not show a central JEE result",
            CatalogSearch.find(entries, "Bihar", query = "jee mains").none { it.id == "jee-main" })
        val prepared = central.mapIndexed { index, entry -> entry.copy(id = "prepared-$index") }
        val preparationStarted = SystemClock.elapsedRealtime()
        CatalogSearch.prepare(prepared, "central")
        val preparationElapsed = SystemClock.elapsedRealtime() - preparationStarted
        val preparedStarted = SystemClock.elapsedRealtime()
        val preparedMatches = CatalogSearch.find(prepared, "central", query = "jee mains")
        val preparedElapsed = SystemClock.elapsedRealtime() - preparedStarted
        Log.i("BharatSearchTest", "Prepared ${prepared.size} entries in ${preparationElapsed}ms; first query ${preparedElapsed}ms")
        assertTrue("Prepared catalogue should still find JEE Main", preparedMatches.any { it.name == "JEE Main Official" })
        val expanded = List(2_000) { index -> central[index % central.size].copy(id = "device-$index") }
        val started = SystemClock.elapsedRealtime()
        val matches = CatalogSearch.find(expanded, "central", query = "driving license")
        val elapsed = SystemClock.elapsedRealtime() - started
        Log.i("BharatSearchTest", "2,000-entry search completed in ${elapsed}ms; ${matches.size} matches")
        assertTrue("Expected the expanded catalogue to contain driving licence results", matches.isNotEmpty())
        assertTrue("Results must stay within the selected government", matches.all { it.state == "central" })
        val repeatStarted = SystemClock.elapsedRealtime()
        // Simulate a user editing the final word while the listing index is warm.
        val repeated = CatalogSearch.find(expanded, "central", query = "driving licen")
        val repeatElapsed = SystemClock.elapsedRealtime() - repeatStarted
        Log.i("BharatSearchTest", "Edited-query 2,000-entry search completed in ${repeatElapsed}ms")
        assertEquals(matches.map { it.id }, repeated.map { it.id })

        var visited = 0
        try {
            CatalogSearch.find(expanded, "central", query = "driving license") {
                if (++visited == 20) throw CancellationException("new query")
            }
            throw AssertionError("Cancelled search should stop")
        } catch (_: CancellationException) {
            assertEquals(20, visited)
        }
    }
}
