package com.bharatseva.hub

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bharatseva.hub.data.CatalogApi
import com.bharatseva.hub.data.CatalogDatabase
import com.bharatseva.hub.data.CatalogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InteractionConcurrencyTest {
    @Test fun concurrentOpensAndTogglesPreserveBothFields() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CatalogDatabase::class.java).build()
        try {
            val api = object : CatalogApi {
                override suspend fun fetch(url: String): com.bharatseva.hub.model.CatalogDocument =
                    error("Network is not used in this test")
            }
            val repository = CatalogRepository(context, db.dao(), db, api, Json)
            (0 until 100).flatMap {
                listOf(async(Dispatchers.Default) { repository.toggleFavorite("railone") },
                    async(Dispatchers.Default) { repository.markOpened("railone") })
            }.awaitAll()
            val interaction = checkNotNull(db.dao().getInteraction("railone"))
            assertFalse(interaction.favorite)
            assertTrue(interaction.openedAt > 0L)
        } finally {
            db.close()
        }
    }
}
