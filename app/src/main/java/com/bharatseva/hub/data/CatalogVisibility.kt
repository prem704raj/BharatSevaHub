package com.bharatseva.hub.data

/** Historical replacements may be shown only within the selected government. */
object CatalogVisibility {
    fun canShowDetail(entry: CatalogEntity, state: String): Boolean =
        entry.state.equals(state, ignoreCase = true) && entry.status in setOf("live", "merged")
}
