package com.bharatseva.hub

import com.bharatseva.hub.data.CatalogEntity
import com.bharatseva.hub.data.ServiceIconMappings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ServiceIconMappingsTest {
    private fun entry(id: String, owner: String, url: String, type: String = "site") =
        CatalogEntity(id, id, type, "exams", "central", owner, null, url, "", "Help", "मदद", "live", null, "2026-11-16", url)

    @Test fun appPackageIsUsedOnlyForApps() {
        val website = entry("site", "Publisher", "https://example.gov.in/").copy(packageId = "com.example.app")
        assertNull(ServiceIconMappings.appPackage(website))
        assertEquals("com.example.app", ServiceIconMappings.appPackage(website.copy(type = "app")))
        assertNull(ServiceIconMappings.appPackage(website.copy(type = "app", packageId = " ")))
    }

    @Test fun reviewedExamAndBoardPagesUseTheirAgencyMarks() {
        assertEquals("nta", ServiceIconMappings.relatedWebsiteIcon(entry("jee-main", "National Testing Agency", "https://jeemain.nta.nic.in/")))
        assertEquals("nta", ServiceIconMappings.relatedWebsiteIcon(entry("ugc-net", "National Testing Agency", "https://ugcnet.nta.nic.in/")))
        assertEquals("nta", ServiceIconMappings.relatedWebsiteIcon(entry("neet-results", "National Testing Agency", "https://neet.nta.nic.in/results/")))
        assertEquals("nta", ServiceIconMappings.relatedWebsiteIcon(entry("cuet", "National Testing Agency", "https://cuet.nta.nic.in/")))
        assertEquals("cbse", ServiceIconMappings.relatedWebsiteIcon(entry("cbse-results", "Central Board of Secondary Education", "https://results.cbse.nic.in/")))
        assertEquals("cbse", ServiceIconMappings.relatedWebsiteIcon(entry("cbse-results", "Central Board of Secondary Education", "https://www.cbse.gov.in/")))
    }

    @Test fun changedPublisherOrHostCannotBorrowTheMark() {
        assertNull(ServiceIconMappings.relatedWebsiteIcon(entry("jee-main", "Other publisher", "https://jeemain.nta.nic.in/")))
        assertNull(ServiceIconMappings.relatedWebsiteIcon(entry("jee-main", "National Testing Agency", "https://example.gov.in/")))
        assertNull(ServiceIconMappings.relatedWebsiteIcon(entry("jee-main", "National Testing Agency", "https://jeemain.nta.nic.in/", "app")))
    }

    @Test fun directWebsiteLogoRequiresTheReviewedListingUrlAndType() {
        val reviewed = mapOf("bihar-rojgar-setu" to "https://detjob.bihar.gov.in/en/")
        assertTrue(ServiceIconMappings.hasDirectWebsiteIcon(entry("bihar-rojgar-setu", "Bihar", "https://detjob.bihar.gov.in/en/"), reviewed))
        assertTrue(!ServiceIconMappings.hasDirectWebsiteIcon(entry("bihar-rojgar-setu", "Bihar", "https://example.gov.in/"), reviewed))
        assertTrue(!ServiceIconMappings.hasDirectWebsiteIcon(entry("bihar-rojgar-setu", "Bihar", "https://detjob.bihar.gov.in/en/", "app"), reviewed))
        assertTrue(!ServiceIconMappings.hasDirectWebsiteIcon(entry("other", "Bihar", "https://detjob.bihar.gov.in/en/"), reviewed))
    }

    @Test fun relatedAppLogoRequiresTheReviewedWebsiteAndPublisher() {
        val owner = "Ministry of Electronics and IT / NeGD"
        val url = "https://www.digilocker.gov.in/"
        assertEquals("com.digilocker.android", ServiceIconMappings.relatedAppIcon(entry("digilocker-web", owner, url)))
        assertNull(ServiceIconMappings.relatedAppIcon(entry("digilocker-web", "Other publisher", url)))
        assertNull(ServiceIconMappings.relatedAppIcon(entry("digilocker-web", owner, "https://example.gov.in/")))
        assertNull(ServiceIconMappings.relatedAppIcon(entry("digilocker-web", owner, url, "app")))
        assertEquals("in.gov.umang.negd.g2c", ServiceIconMappings.relatedAppIcon(entry("umang-web", owner, "https://web.umang.gov.in/")))
        assertEquals("com.nic.mparivahan", ServiceIconMappings.relatedAppIcon(entry("mparivahan-web", "Ministry of Road Transport and Highways", "https://mparivahan.parivahan.gov.in/")))
    }
}
