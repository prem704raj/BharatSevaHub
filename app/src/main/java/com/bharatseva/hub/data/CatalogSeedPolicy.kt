package com.bharatseva.hub.data

/** Keep a remote cache intact, while allowing a newer packaged catalogue to replace an old seed. */
object CatalogSeedPolicy {
    fun shouldSeed(hasItems: Boolean, storedHash: String?, bundledHash: String, source: String?, remoteConfigured: Boolean): Boolean =
        !hasItems || (source != "remote" && storedHash != bundledHash &&
            (source == "bundled" || !remoteConfigured))
}
