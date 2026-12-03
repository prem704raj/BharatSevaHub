package com.bharatseva.hub

import com.bharatseva.hub.data.CatalogEntity
import com.bharatseva.hub.data.CatalogSearch
import com.bharatseva.hub.data.CatalogVisibility
import com.bharatseva.hub.data.ExamDirectory
import com.bharatseva.hub.data.JobsDirectory
import com.bharatseva.hub.data.Jurisdictions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.bharatseva.hub.model.CatalogDocument
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.util.concurrent.CancellationException

class CatalogSearchTest {
    private fun item(id: String, name: String, state: String = "central", help: String = "", status: String = "live") =
        CatalogEntity(id, name, "site", "exams", state, "Official owner", null, "https://example.gov.in", "", help, "", status, null, "2026-11-12", "https://example.gov.in")

    private val records = listOf(
        item("jee-main", "JEE Main Official", help = "Get official JEE Main notices and applications"),
        item("jeevan-pramaan", "Jeevan Pramaan"),
        item("bihar-rtps", "Bihar ServiceOnline RTPS", "Bihar"),
        item("up-portal", "Uttar Pradesh services", "Uttar Pradesh"),
        item("retired", "Retired Bihar", "Bihar", status = "merged")
    )

    @Test fun selectedGovernmentIsStrict() {
        assertEquals(listOf("bihar-rtps"), CatalogSearch.find(records, "Bihar").map { it.id })
        assertEquals(listOf("jee-main", "jeevan-pramaan"), CatalogSearch.find(records, "central").map { it.id })
    }

    @Test fun detailAccessFollowsSelectionAndHidesUnverifiedRecords() {
        val central = item("central", "Central")
        val bihar = item("bihar", "Bihar", "Bihar")
        val old = item("old", "Old Bihar", "Bihar", status = "merged")
        val unverified = item("pending", "Pending Bihar", "Bihar", status = "unverified")
        assertTrue(CatalogVisibility.canShowDetail(central, "central"))
        assertTrue(!CatalogVisibility.canShowDetail(central, "Bihar"))
        assertTrue(CatalogVisibility.canShowDetail(bihar, "Bihar"))
        assertTrue(CatalogVisibility.canShowDetail(old, "Bihar"))
        assertTrue(!CatalogVisibility.canShowDetail(old, "central"))
        assertTrue(!CatalogVisibility.canShowDetail(unverified, "Bihar"))
    }

    @Test fun searchUnderstandsEverydayJeePhrases() {
        for (query in listOf("jee exam", "jee mains", "JEE Main", "जेईई मेन", "jee ma", "how do i apply for jee mains",
            "how to search for jee mains registration", "मुझे जेईई मेन की जानकारी")) {
            assertEquals(query, listOf("jee-main"), CatalogSearch.find(records, "central", query = query).map { it.id })
        }
        assertTrue(CatalogSearch.find(records, "central", query = "j").isEmpty())
        assertTrue(CatalogSearch.find(records, "Bihar", query = "jee ma").isEmpty())
        assertTrue(CatalogSearch.find(records, "central", query = "jee mains unrelatedtopic").isEmpty())
    }

    @Test fun keywordsAreScopedAndUnrelatedQueriesStayEmpty() {
        assertEquals(listOf("bihar-rtps"), CatalogSearch.find(records, "Bihar", query = "janam praman patra").map { it.id })
        assertTrue(CatalogSearch.find(records, "central", query = "janam praman patra").isEmpty())
        assertTrue(CatalogSearch.find(records, "central", query = "jee exam", category = "travel").isEmpty())
        assertTrue(CatalogSearch.find(records, "Bihar", query = "jee exam").isEmpty())
    }

    @Test fun searchStopsWhenCancelled() {
        var visited = 0
        try {
            CatalogSearch.find(records, "central", query = "jee") {
                if (++visited == 2) throw CancellationException("new search")
            }
            throw AssertionError("Cancellation should stop the search")
        } catch (_: CancellationException) {
            assertEquals(2, visited)
        }
    }

    @Test fun indexPreparationCanBeCancelledAndKeepsSearchResultsScoped() {
        var visited = 0
        try {
            CatalogSearch.prepare(records, "central") {
                if (++visited == 2) throw CancellationException("new query")
            }
            throw AssertionError("Cancelled preparation should stop")
        } catch (_: CancellationException) {
            assertEquals(2, visited)
        }
        CatalogSearch.prepare(records, "central")
        assertEquals(listOf("jee-main"), CatalogSearch.find(records, "central", query = "jee mains").map { it.id })
        assertTrue(CatalogSearch.find(records, "Bihar", query = "jee mains").isEmpty())
    }

    @Test fun searchIndexChangesWhenListingOrTranslationChanges() {
        val original = item("sample", "Sample", help = "Original description")
        val changed = original.copy(helpEnglish = "Updated scholarship information")
        assertTrue(CatalogSearch.find(listOf(original), "central", query = "scholarship").isEmpty())
        assertTrue(CatalogSearch.find(listOf(changed), "central", query = "scholarship").isNotEmpty())
        val first = mapOf("Original description" to "கல்வி")
        val second = mapOf("Original description" to "விவசாயம்")
        assertTrue(CatalogSearch.find(listOf(original), "central", query = "கல்வி", translatedPhrases = first).isNotEmpty())
        assertTrue(CatalogSearch.find(listOf(original), "central", query = "கல்வி", translatedPhrases = second).isEmpty())
        assertTrue(CatalogSearch.find(listOf(original), "central", query = "விவசாயம்", translatedPhrases = second).isNotEmpty())
    }

    @Test fun translatedServiceNameRanksAheadOfDescriptionMatches() {
        val namedService = item("named", "Named service")
        val descriptionMatch = item("other", "A different service", help = "Description")
        val translations = mapOf("Named service" to "சேவை மையம்", "Description" to "சேவை மையம் விவரங்கள்")
        assertEquals(listOf("named", "other"), CatalogSearch.find(
            listOf(descriptionMatch, namedService), "central", query = "சேவை மையம்", translatedPhrases = translations
        ).map { it.id })
        assertTrue(CatalogSearch.find(listOf(namedService), "Bihar", query = "சேவை மையம்",
            translatedPhrases = translations).isEmpty())
    }

    @Test fun searchesActualBundledCatalogue() {
        val json = Json { ignoreUnknownKeys = true }
        val document = json.decodeFromString<CatalogDocument>(File("src/main/assets/catalog.json").readText())
        val actual = document.entries.map { e ->
            CatalogEntity(e.id, e.name, e.type, e.category, e.state, e.officialOwner, e.packageId,
                e.url, e.languages.joinToString("|"), e.whyHelpful.en, e.whyHelpful.hi,
                e.status, e.replacedBy, e.lastVerified, e.sourceUrl)
        }
        for (state in Jurisdictions.all) {
            val expected = actual.filter { it.status == "live" && it.state == state }.map { it.id }.toSet()
            val visible = CatalogSearch.find(actual, state)
            assertEquals("Selection $state should show only its own live entries", expected, visible.map { it.id }.toSet())
            for (entry in visible) {
                assertTrue("${entry.id} should be searchable in $state",
                    CatalogSearch.find(actual, state, query = entry.id).any { it.id == entry.id })
                val other = if (state == "central") "Bihar" else "central"
                assertTrue("${entry.id} must not appear in $other",
                    CatalogSearch.find(actual, other, query = entry.id).none { it.id == entry.id })
            }
        }
        for ((query, id) in listOf("jee mains" to "jee-main", "jee exam" to "jee-main",
            "train ticket" to "railone", "driving license" to "sarathi",
            "aadhar card" to "uidai", "pf balance" to "epfo-member",
            "student scholarship" to "nsp", "आयुष्मान भारत" to "ayushman")) {
            assertTrue("$query should find $id", CatalogSearch.find(actual, "central", query = query).any { it.id == id })
        }
        for ((query, id) in listOf("drivnig license" to "sarathi", "passprot" to "passport",
            "scholraship" to "nsp", "neet reslut" to "neet-results")) {
            assertTrue("$query should tolerate one adjacent letter swap", CatalogSearch.find(actual, "central", query = query).any { it.id == id })
            assertTrue("$id must not appear under Bihar", CatalogSearch.find(actual, "Bihar", query = query).none { it.id == id })
        }
        for ((query, id) in listOf(
            "where can i apply for a driving licence online" to "sarathi",
            "मुझे ड्राइविंग लाइसेंस कैसे बनवाएं" to "sarathi",
            "मेरा आधार कार्ड ऑनलाइन अपडेट कैसे करें" to "uidai"
        )) {
            assertTrue("$query should find $id", CatalogSearch.find(actual, "central", query = query).any { it.id == id })
            assertTrue("$id must not appear under Bihar", CatalogSearch.find(actual, "Bihar", query = query).none { it.id == id })
        }
        assertTrue("Two swapped pairs must not be treated as one typo",
            CatalogSearch.find(listOf(item("example", "abcdefgh")), "central", query = "badcefgh").isEmpty())
        for ((query, id) in listOf("voter id card correction" to "eci-voters",
            "voter list" to "eci-electoral-search", "court case status" to "ecourts-portal",
            "covid vaccine certificate" to "cowin", "fasal bima" to "pmfby",
            "railway train status" to "ntes", "pension life certificate" to "jeevan-pramaan")) {
            assertTrue("$query should find $id", CatalogSearch.find(actual, "central", query = query).any { it.id == id })
            assertTrue("$id must not appear under Bihar", CatalogSearch.find(actual, "Bihar", query = query).none { it.id == id })
        }
        for ((query, id) in listOf(
            "lost mobile phone block" to "sanchar-saathi", "stolen phone" to "sanchar-saathi",
            "चोरी मोबाइल ब्लॉक" to "sanchar-saathi", "spam calls complaint" to "trai-dnd",
            "अनचाही कॉल शिकायत" to "trai-dnd", "train complaint" to "railmadad",
            "रेलवे शिकायत" to "railmadad"
        )) {
            assertTrue("$query should find $id", CatalogSearch.find(actual, "central", query = query).any { it.id == id })
            assertTrue("$id must not appear under Bihar", CatalogSearch.find(actual, "Bihar", query = query).none { it.id == id })
        }
        for ((query, id) in listOf("pm kisan installment status" to "pmkisan-status",
            "पीएम किसान किस्त स्थिति" to "pmkisan-status", "pm kisan beneficiary list" to "pmkisan-list",
            "किसान लाभार्थी सूची" to "pmkisan-list")) {
            assertTrue("$query should find $id", CatalogSearch.find(actual, "central", query = query).any { it.id == id })
            assertTrue("$id must not appear under Bihar", CatalogSearch.find(actual, "Bihar", query = query).none { it.id == id })
        }
        for ((query, id) in listOf(
            "digital health id" to "abha", "ई श्रम कार्ड" to "e-shram",
            "mausam rain forecast" to "mausam", "किसान मौसम सलाह" to "meghdoot",
            "lightning alert" to "damini", "जन औषधि दवा" to "jan-aushadhi",
            "ncert textbook" to "epathshala", "swayam course" to "swayam",
            "मिट्टी जांच कार्ड" to "soil-health", "kisan mandi" to "enam",
            "jan dhan bank account" to "pmjdy", "msme registration" to "udyam",
            "instant e pan" to "income-tax", "pan card" to "income-tax", "पैन कार्ड" to "income-tax"
        )) {
            assertTrue("$query should find $id", CatalogSearch.find(actual, "central", query = query).any { it.id == id })
            assertTrue("$id must not appear under Bihar", CatalogSearch.find(actual, "Bihar", query = query).none { it.id == id })
        }
        for ((query, id) in listOf("aadhaar mobile number change" to "uidai",
            "आधार मोबाइल नंबर अपडेट" to "aadhaar-new", "voter id address change" to "eci-voters",
            "voter form 8" to "eci-voters", "passport reissue" to "passport")) {
            assertTrue("$query should find $id", CatalogSearch.find(actual, "central", query = query).any { it.id == id })
            assertTrue("$id must not appear under Bihar", CatalogSearch.find(actual, "Bihar", query = query).none { it.id == id })
        }
        for ((query, id) in listOf("download e aadhaar" to "uidai", "download eaadhaar" to "aadhaar-new",
            "आधार कार्ड डाउनलोड" to "uidai", "aadhaar center near me" to "uidai",
            "आधार नामांकन केंद्र" to "uidai")) {
            assertTrue("$query should find $id", CatalogSearch.find(actual, "central", query = query).any { it.id == id })
            assertTrue("$id must not appear under Bihar", CatalogSearch.find(actual, "Bihar", query = query).none { it.id == id })
        }
        for ((query, id) in listOf(
            "ugcnet jrf" to "ugc-net", "यूजीसी नेट" to "ugc-net",
            "medical entrance mbbs" to "neet", "नीट मेडिकल प्रवेश" to "neet",
            "neet scorecard" to "neet-results", "university entrance admission" to "cuet",
            "सीयूईटी परिणाम" to "cuet-results", "gate engineering admission" to "gate2027",
            "civil services ias" to "upsc", "सिविल सेवा परिणाम" to "upsc-results",
            "ssc cgl" to "ssc", "रेलवे भर्ती" to "rrb-chandigarh",
            "सरकारी नौकरी भर्ती" to "ncs-gov-jobs", "cbse tenth result" to "cbse-results"
        )) {
            assertTrue("$query should find $id", CatalogSearch.find(actual, "central", query = query).any { it.id == id })
            assertTrue("$id must not appear under Bihar", CatalogSearch.find(actual, "Bihar", query = query).none { it.id == id })
        }
        for ((query, id) in listOf("jeemains" to "jee-main", "voterid" to "eci-voters",
            "drivinglicence" to "sarathi", "aadharcard" to "uidai", "fasalbima" to "pmfby",
            "rationcard" to "mera-ration")) {
            assertTrue("$query should find $id", CatalogSearch.find(actual, "central", query = query).any { it.id == id })
            assertTrue("$id must not appear under Bihar", CatalogSearch.find(actual, "Bihar", query = query).none { it.id == id })
        }
        for (query in listOf("कक्षा १०", "CBSE ১০", "CBSE ௧௦", "CBSE 10")) {
            assertTrue("$query should find class 10 results", CatalogSearch.find(actual, "central", query = query).any { it.id == "cbse-results" })
            assertTrue("Central CBSE results must not appear in Bihar", CatalogSearch.find(actual, "Bihar", query = query).none { it.id == "cbse-results" })
        }
        assertTrue(CatalogSearch.find(actual, "Bihar", query = "janampramanpatra").any { it.id == "bihar-rtps" })
        assertEquals(12, CatalogSearch.find(actual, "Bihar").size)
        assertEquals(99, CatalogSearch.find(actual, "central").size)
        for (id in listOf("digiyatra", "bhim", "ihmcl", "ibps")) {
            assertTrue("$id must remain hidden while its government-publisher status is reviewed",
                CatalogSearch.find(actual, "central").none { it.id == id })
        }
        for (id in listOf("rrb-chandigarh", "rrb-cen")) {
            assertTrue("$id is a central railway board", CatalogSearch.find(actual, "central").any { it.id == id })
            assertTrue("$id is not a Chandigarh administration service", CatalogSearch.find(actual, "Chandigarh").none { it.id == id })
        }
        for ((state, query, id) in listOf(
            Triple("Assam", "apsc", "assam-psc"),
            Triple("Maharashtra", "aapale sarkar", "maharashtra-aaple-sarkar"),
            Triple("Jharkhand", "jhar seva", "jharkhand-jharsewa"),
            Triple("Jharkhand", "jceceb counselling", "jharkhand-entrance"),
            Triple("Jharkhand", "jee counselling", "jharkhand-entrance"),
            Triple("Tripura", "tpsc", "tripura-psc"),
            Triple("Meghalaya", "mpsc", "meghalaya-psc"),
            Triple("Manipur", "mssc", "manipur-ssc"),
            Triple("Ladakh", "recruitment", "ladakh-notifications"),
            Triple("Chandigarh", "naukri", "chandigarh-recruitment")
        )) {
            assertTrue("$query should find $id in $state", CatalogSearch.find(actual, state, query = query).any { it.id == id })
            assertTrue("$id must not appear in Central", CatalogSearch.find(actual, "central", query = query).none { it.id == id })
        }
        for ((state, query, id) in listOf(
            Triple("Bihar", "bpsc exam calendar", "bihar-bpsc-calendar"),
            Triple("Bihar", "बिहार पुलिस दरोगा", "bpssc"),
            Triple("Uttar Pradesh", "uppsc", "up-psc"),
            Triple("Himachal Pradesh", "hppsc recruitment", "himachal-psc"),
            Triple("Himachal Pradesh", "हिमाचल नौकरी भर्ती", "himachal-psc"),
            Triple("Madhya Pradesh", "mppsc recruitment", "madhya-pradesh-psc"),
            Triple("Madhya Pradesh", "मध्य प्रदेश नौकरी भर्ती", "madhya-pradesh-psc"),
            Triple("Chhattisgarh", "bhuiyan khasra", "cg-land"),
            Triple("Chhattisgarh", "खसरा नामांतरण", "cg-land"),
            Triple("Gujarat", "income certificate", "gujarat-digital"),
            Triple("Gujarat", "જાતિ પ્રમાણપત્ર", "gujarat-digital"),
            Triple("Tamil Nadu", "tnpsc answer key", "tn-psc-keys"),
            Triple("Andhra Pradesh", "appsc result", "appsc-results"),
            Triple("West Bengal", "wbpsc recruitment", "wbpsc-home"),
            Triple("Haryana", "हरियाणा नौकरी भर्ती", "hssc-jobs"),
            Triple("Gujarat", "gseb hsc result", "gujarat-board-results"),
            Triple("Rajasthan", "rbse 2026 class 10 result", "rajasthan-board-results-2026"),
            Triple("Rajasthan", "राजस्थान बोर्ड बारहवीं परिणाम", "rajasthan-board-results-2026"),
            Triple("Delhi", "dmrc metro map", "delhi-metro-map"),
            Triple("Karnataka", "bangalore metro", "namma-metro"),
            Triple("Telangana", "tsrtc bus booking", "tgsrtc"),
            Triple("Uttar Pradesh", "upsrtc bus ticket", "up-raahi")
        )) {
            assertTrue("$query should find $id in $state", CatalogSearch.find(actual, state, query = query).any { it.id == id })
            assertTrue("$id must not appear in Central", CatalogSearch.find(actual, "central", query = query).none { it.id == id })
        }
        for ((query, id) in listOf("bhulekh" to "bihar-bhumi", "post matric scholarship" to "bihar-post-matric-scholarship",
            "rojgar" to "bihar-rojgar-setu", "kisan registration" to "bihar-agriculture-dbt",
            "student credit card" to "bihar-student-credit")) {
            assertTrue("$query should find $id in Bihar", CatalogSearch.find(actual, "Bihar", query = query).any { it.id == id })
            assertTrue("$query must not show Bihar entries in Central", CatalogSearch.find(actual, "central", query = query).none { it.id == id })
        }
        assertEquals("jee-main", CatalogSearch.find(actual, "central", query = "jee mains").first().id)
        assertEquals("jee-main", CatalogSearch.find(actual, "central", query = "jee mains 2027 registration").first().id)
        for (query in listOf("jee mains syllabus", "jee previous year question papers", "जेईई मेन पाठ्यक्रम", "जेईई प्रश्न पत्र")) {
            assertTrue("$query should find the official JEE portal", CatalogSearch.find(actual, "central", query = query).any { it.id == "jee-main" })
            assertTrue("Central JEE pages must stay out of Bihar", CatalogSearch.find(actual, "Bihar", query = query).none { it.id == "jee-main" })
        }
        assertTrue("A 2027 search must not suggest the 2026 score-card page",
            CatalogSearch.find(actual, "central", query = "jee 2027").none { it.id == "jee-results" })
        assertEquals("jee-results", CatalogSearch.find(actual, "central", query = "jee 2026 result").first().id)
        assertTrue("Central JEE pages must stay out of Bihar", CatalogSearch.find(actual, "Bihar", query = "jee mains 2027").none { it.id == "jee-main" })
        assertEquals("jee-main", CatalogSearch.find(actual, "central", query = "jee ma").first().id)
        assertEquals("jee-results", CatalogSearch.find(actual, "central", query = "jee result").first().id)
        val ntaExamPages = CatalogSearch.find(actual, "central").filter { ExamDirectory.matches(it, "NTA") }.map { it.id }
        for ((query, id) in listOf("upsc" to "upsc", "ssc" to "ssc", "railway recruitment" to "rrb-cen")) {
            assertTrue("Jobs should include $id for $query", CatalogSearch.find(actual, "central", query = query).filter { JobsDirectory.matches(it) }.any { it.id == id })
            assertTrue("Central jobs must not appear in Bihar", CatalogSearch.find(actual, "Bihar", query = query).filter { JobsDirectory.matches(it) }.none { it.id == id })
        }
        assertTrue("An education entrance exam is not a jobs listing", CatalogSearch.find(actual, "central", query = "jee mains").filter { JobsDirectory.matches(it) }.none { it.id == "jee-main" })
        assertTrue("UGC-NET belongs in the NTA filter", "ugc-net" in ntaExamPages)
        assertTrue("JEE score cards belong in the NTA filter", "jee-results" in ntaExamPages)
        assertTrue("NEET score cards belong in the NTA filter", "neet-results" in ntaExamPages)
        assertTrue("CBSE results are not NTA pages", "cbse-results" !in ntaExamPages)
        val biharPages = CatalogSearch.find(actual, "Bihar").filter { ExamDirectory.matches(it, "All") }.map { it.id }
        assertTrue("Bihar PSC results belong on the exam screen", "bpsc-results" in biharPages)
        assertTrue("Central exam pages cannot leak into Bihar", "ugc-net" !in biharPages && "jee-results" !in biharPages)
        val examTileResults = CatalogSearch.find(actual, "central", query = "jee result")
            .filter { ExamDirectory.matches(it, "All") }.map { it.id }
        assertTrue("The Exams category search should include JEE results", "jee-results" in examTileResults)
        assertTrue("Bihar exam-category search must not return a central JEE result",
            CatalogSearch.find(actual, "Bihar", query = "jee result").filter { ExamDirectory.matches(it, "All") }.none { it.id == "jee-results" })
        val hindiNames = json.parseToJsonElement(File("src/main/assets/identity_translations/hi.json").readText())
            .jsonObject.getValue("translations").jsonObject.mapValues { it.value.jsonPrimitive.content }
        assertTrue(CatalogSearch.find(actual, "central", query = "डिजिलॉकर", translatedPhrases = hindiNames).any { it.id == "digilocker" })
        val phrases = json.parseToJsonElement(File("src/main/assets/translations/ta.json").readText())
            .jsonObject.getValue("translations").jsonObject.mapValues { it.value.jsonPrimitive.content }
        assertTrue(actual.filter { it.status == "live" }.all { phrases[it.helpEnglish]?.isNotBlank() == true })
        assertTrue(CatalogSearch.find(actual, "central", query = "ரயில் டிக்கெட்", translatedPhrases = phrases).any { it.id == "railone" })
        assertTrue(CatalogSearch.find(actual, "central", query = "பயணம்", translatedPhrases = phrases).any { it.id == "railone" })
    }
}
