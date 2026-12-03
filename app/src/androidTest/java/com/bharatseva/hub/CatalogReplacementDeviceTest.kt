package com.bharatseva.hub

import android.content.Context
import android.content.ContextWrapper
import android.database.sqlite.SQLiteException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bharatseva.hub.data.CatalogApi
import com.bharatseva.hub.data.CatalogDatabase
import com.bharatseva.hub.data.CatalogEntity
import com.bharatseva.hub.data.CatalogRepository
import com.bharatseva.hub.data.InteractionEntity
import com.bharatseva.hub.model.CatalogDocument
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CatalogReplacementDeviceTest {
    @Test fun failedReplacementRollsBackDirectoryAndKeepsFavourites() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Context>()
        val preferenceName = "catalog_replacement_test"
        val context = object : ContextWrapper(app) {
            override fun getSharedPreferences(name: String?, mode: Int) =
                app.getSharedPreferences(preferenceName, mode)
        }
        val preferences = app.getSharedPreferences(preferenceName, Context.MODE_PRIVATE)
        preferences.edit().clear().putString("source", "bundled").commit()
        val db = Room.inMemoryDatabaseBuilder(app, CatalogDatabase::class.java).build()
        try {
            val dao = db.dao()
            val old = CatalogEntity("old", "Existing service", "site", "jobs", "central", "Owner", null,
                "https://example.gov.in/", "", "Help", "मदद", "live", null, "2026-11-18", "https://example.gov.in/")
            dao.insertItems(listOf(old))
            dao.saveInteraction(InteractionEntity("old", favorite = true))
            // Force the real insert in bootstrap to fail after it has deleted existing rows.
            db.openHelper.writableDatabase.execSQL("CREATE TRIGGER fail_replacement BEFORE INSERT ON catalog_items BEGIN SELECT RAISE(ABORT, 'simulated insert failure'); END")
            val api = object : CatalogApi {
                override suspend fun fetch(url: String): CatalogDocument = error("No network expected")
            }
            val repository = CatalogRepository(context, dao, db, api, Json { ignoreUnknownKeys = true })
            val failure = runCatching { repository.bootstrap() }.exceptionOrNull()
            assertTrue("Expected the simulated database failure, got $failure", failure is SQLiteException && failure.message.orEmpty().contains("simulated insert failure"))
            assertEquals(old, dao.getById("old"))
            assertTrue(checkNotNull(dao.getInteraction("old")).favorite)
            assertEquals(1, dao.countItems())
        } finally {
            db.close()
            preferences.edit().clear().commit()
        }
    }
}
