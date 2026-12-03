package com.bharatseva.hub.data

import android.content.Context
import androidx.room.withTransaction
import com.bharatseva.hub.BuildConfig
import com.bharatseva.hub.model.CatalogDocument
import com.bharatseva.hub.model.CatalogItem
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.security.MessageDigest

@Singleton
class CatalogRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: CatalogDao,
    private val database: CatalogDatabase,
    private val api: CatalogApi,
    private val json: Json
) {
    private val mutex = Mutex()
    private val catalogMetadata = context.getSharedPreferences("catalog_metadata", Context.MODE_PRIVATE)
    private val rules: CatalogRules by lazy {
        val hosts = json.decodeFromString<List<String>>(context.assets.open("trusted_site_hosts.json")
            .bufferedReader().use { it.readText() })
        CatalogRules(hosts.toSet())
    }

    val active: Flow<List<CatalogEntity>> = dao.observeActive()
    val all: Flow<List<CatalogEntity>> = dao.observeAll()
    val interactions: Flow<List<InteractionEntity>> = dao.observeInteractions()

    suspend fun bootstrap() = mutex.withLock {
        withContext(Dispatchers.IO) {
            val bundled = context.assets.open("catalog.json").bufferedReader().use { it.readText() }
            val hash = MessageDigest.getInstance("SHA-256").digest(bundled.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
            if (CatalogSeedPolicy.shouldSeed(dao.countItems() != 0, catalogMetadata.getString("bundled_hash", null),
                    hash, catalogMetadata.getString("source", null), BuildConfig.CATALOG_URL.isNotBlank())) {
                store(json.decodeFromString<CatalogDocument>(bundled))
                check(catalogMetadata.edit().putString("bundled_hash", hash).putString("source", "bundled").commit())
            }
        }
    }

    suspend fun refresh(): Result<Int> = runCatching {
        require(BuildConfig.CATALOG_URL.startsWith("https://")) { "Remote URL not configured. Bundled directory still works offline." }
        val host = java.net.URI(BuildConfig.CATALOG_URL).host?.lowercase()
        require(host == "raw.githubusercontent.com" || host?.endsWith(".web.app") == true || host?.endsWith(".firebaseapp.com") == true) {
            "Remote catalogue hosting must be GitHub Raw or Firebase Hosting."
        }
        mutex.withLock {
            val document = api.fetch(BuildConfig.CATALOG_URL)
            withContext(Dispatchers.IO) {
                // Mark remote first: interruption must never replace a refreshed cache with an older seed.
                val previousSource = catalogMetadata.getString("source", null)
                check(catalogMetadata.edit().putString("source", "remote").commit())
                try {
                    store(document)
                } catch (failure: Exception) {
                    catalogMetadata.edit().putString("source", previousSource).commit()
                    throw failure
                }
            }
            document.entries.count { it.status == "live" }
        }
    }.onFailure { if (it is CancellationException) throw it }

    private suspend fun store(document: CatalogDocument) {
        rules.validate(document)
        val records = document.entries.map { e ->
            CatalogEntity(e.id, e.name, e.type, e.category, e.state, e.officialOwner,
                e.packageId, e.url, e.languages.joinToString("|"), e.whyHelpful.en, e.whyHelpful.hi,
                e.status, e.replacedBy, e.lastVerified, e.sourceUrl)
        }
        database.withTransaction {
            dao.clearItems()
            dao.insertItems(records)
        }
    }

    suspend fun toggleFavorite(id: String) = database.withTransaction {
        val old = dao.getInteraction(id) ?: InteractionEntity(id)
        dao.saveInteraction(old.copy(favorite = !old.favorite))
    }

    suspend fun markOpened(id: String) = database.withTransaction {
        val old = dao.getInteraction(id) ?: InteractionEntity(id)
        dao.saveInteraction(old.copy(openedAt = System.currentTimeMillis()))
    }
}
