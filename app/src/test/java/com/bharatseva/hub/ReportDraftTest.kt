package com.bharatseva.hub

import com.bharatseva.hub.data.CatalogEntity
import com.bharatseva.hub.ui.ReportLabels
import com.bharatseva.hub.ui.makeReportDraft
import org.junit.Assert.assertEquals
import org.junit.Test

class ReportDraftTest {
    @Test fun draftUsesSelectedLanguageAndIncludesServiceDetails() {
        val item = CatalogEntity("sample", "Example Service", "site", "jobs", "central", "Example Publisher",
            null, "https://example.gov.in/", "", "Help", "मदद", "live", null, "2026-11-16", "https://example.gov.in/")
        val labels = ReportLabels("रिपोर्ट", "साझा करें", "टूटा लिंक", "सेवा", "प्रकाशक", "स्रोत जाँच", "समस्या")
        val draft = makeReportDraft(item, labels)
        assertEquals("टूटा लिंक: Example Service [sample]", draft.subject)
        assertEquals("सेवा: Example Service\nURL: https://example.gov.in/\nप्रकाशक: Example Publisher\nस्रोत जाँच: 2026-11-16\nसमस्या:\n", draft.body)
    }
}
