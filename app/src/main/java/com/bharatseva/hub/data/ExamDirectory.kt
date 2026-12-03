package com.bharatseva.hub.data

/** Exam listings can include result pages as well as exam notices. */
object ExamDirectory {
    fun matches(entry: CatalogEntity, filter: String): Boolean {
        if (entry.category !in setOf("exams", "results")) return false
        return when (filter) {
            "All" -> true
            "NTA" -> entry.officialOwner == "National Testing Agency"
            else -> entry.name.contains(filter, ignoreCase = true)
        }
    }
}
