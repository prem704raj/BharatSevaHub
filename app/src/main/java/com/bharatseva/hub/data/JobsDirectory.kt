package com.bharatseva.hub.data

/** Some recruitment agencies are also classified as exam listings. */
object JobsDirectory {
    private val recruitmentExams = setOf("upsc", "upsc-active", "ssc", "rrb-cen")

    fun matches(entry: CatalogEntity): Boolean = entry.category == "jobs" ||
        (entry.category == "exams" && entry.state == "central" && entry.id in recruitmentExams)
}
