package com.bharatseva.hub

import com.bharatseva.hub.data.CatalogSeedPolicy
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogSeedPolicyTest {
    @Test fun seedsEmptyAndUpgradesOldBundledData() {
        assertTrue(CatalogSeedPolicy.shouldSeed(false, null, "new", null, true))
        assertTrue(CatalogSeedPolicy.shouldSeed(true, "old", "new", "bundled", true))
        assertTrue(CatalogSeedPolicy.shouldSeed(true, null, "new", null, false))
        assertFalse(CatalogSeedPolicy.shouldSeed(true, "new", "new", "bundled", false))
    }

    @Test fun preservesRemoteAndUnknownCachesWhenRemoteIsConfigured() {
        assertFalse(CatalogSeedPolicy.shouldSeed(true, "old", "new", "remote", true))
        assertFalse(CatalogSeedPolicy.shouldSeed(true, null, "new", null, true))
    }
}
