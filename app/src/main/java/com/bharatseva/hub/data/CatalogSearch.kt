package com.bharatseva.hub.data

import java.util.Locale
import java.text.Normalizer

/** Search only published records in the explicitly selected jurisdiction. */
object CatalogSearch {
    private val aliases = mapOf(
        "railone" to "train railway rail ticket booking reservation ரயில் டிக்கெட் முன்பதிவு",
        "irctc-rail-connect" to "train railway rail ticket booking reservation",
        "ntes" to "train railway running status schedule tracking enquiry",
        "railmadad" to "railway rail train complaint complaints grievance help report रेलवे रेल ट्रेन शिकायत मदद",
        // The official JEE portal lists 2027 applications and a 2026 archive (checked 2026-11-18).
        "jee-main" to "jee mains jeemain jeemains 2026 2027 exam entrance joint engineering examination registration application form syllabus question paper papers previous year information bulletin पंजीकरण आवेदन पाठ्यक्रम सिलेबस प्रश्न पत्र पुराने जेईई मेन ஜேஇஇ தேர்வு",
        "jee-documents" to "jee mains exam entrance joint engineering examination जेईई मेन",
        "jee-results" to "jee mains exam entrance result results जेईई मेन",
        "ugc-net" to "ugc net ugcnet national eligibility test assistant professor junior research fellowship jrf विश्वविद्यालय अनुदान आयोग राष्ट्रीय पात्रता परीक्षा यूजीसी नेट जेआरएफ",
        "neet" to "neet ug medical entrance mbbs admission registration application राष्ट्रीय पात्रता प्रवेश परीक्षा नीट मेडिकल प्रवेश",
        "neet-notices" to "neet ug medical entrance notification notice bulletin नीट मेडिकल सूचना",
        "neet-results" to "neet ug medical entrance result scorecard score card नीट मेडिकल परिणाम रिजल्ट",
        "cuet" to "cuet ug common university entrance college admission registration application सीयूईटी विश्वविद्यालय प्रवेश",
        "cuet-notices" to "cuet ug common university entrance notification notice bulletin सीयूईटी विश्वविद्यालय सूचना",
        "cuet-results" to "cuet ug common university entrance result scorecard score card सीयूईटी विश्वविद्यालय परिणाम रिजल्ट",
        "gate2027" to "gate graduate aptitude test engineering postgraduate entrance admission registration application गेट इंजीनियरिंग प्रवेश",
        "gate2027-notices" to "gate graduate aptitude test engineering notification notice गेट इंजीनियरिंग सूचना",
        "upsc" to "upsc union public service commission civil services ias ips recruitment registration application संघ लोक सेवा आयोग सिविल सेवा आईएएस",
        "upsc-active" to "upsc union public service commission civil services ias ips active examination notification संघ लोक सेवा आयोग सिविल सेवा परीक्षा",
        "upsc-results" to "upsc union public service commission civil services ias ips result संघ लोक सेवा आयोग सिविल सेवा परिणाम रिजल्ट",
        "ssc" to "ssc staff selection commission cgl chsl government recruitment jobs vacancy कर्मचारी चयन आयोग सरकारी नौकरी भर्ती",
        "rrb-chandigarh" to "rrb railway recruitment board railway jobs vacancy recruitment रेलवे भर्ती नौकरी",
        "rrb-cen" to "rrb railway recruitment board railway jobs vacancy recruitment notification रेलवे भर्ती नौकरी सूचना",
        "ncs-web" to "ncs national career service employment job jobs vacancy recruitment career रोजगार नौकरी भर्ती",
        "ncs-gov-jobs" to "ncs national career service government job jobs vacancy recruitment सरकारी नौकरी भर्ती रोजगार",
        "cbse-results" to "cbse central board secondary education class 10 12 tenth twelfth board result केंद्रीय माध्यमिक शिक्षा बोर्ड कक्षा दसवीं बारहवीं परिणाम रिजल्ट",
        "sarathi" to "driving licence license drivinglicence drivinglicense dl driver वाहन ड्राइविंग लाइसेंस",
        "mparivahan" to "driving licence license drivinglicence drivinglicense dl vehicle transport वाहन ड्राइविंग लाइसेंस",
        "mparivahan-web" to "driving licence license drivinglicence drivinglicense dl vehicle transport वाहन ड्राइविंग लाइसेंस",
        "bihar-rtps" to "birth certificate birthcertificate janam praman patra janampramanpatra जन्म प्रमाण पत्र",
        "bihar-bhumi" to "land records bhulekh jamabandi khata khasra mutation दाखिल खारिज भूमि जमीन जमाबंदी",
        "cg-land" to "bhuiyan bhuiya chhattisgarh land records bhulekh khasra khatauni mutation namantaran भुइयाँ भुईया भू अभिलेख भूमि जमीन खसरा खतौनी नामांतरण",
        "gujarat-digital" to "digital gujarat certificate income caste domicile ration card scholarship छात्रवृत्ति आय जाति निवास प्रमाण पत्र राशन कार्ड ગુજરાત આવક જાતિ પ્રમાણપત્ર રેશન કાર્ડ શિષ્યવૃત્તિ",
        "bihar-post-matric-scholarship" to "scholarship post matric pms छात्रवृत्ति स्कॉलरशिप",
        "bihar-rojgar-setu" to "rojgar rozgar naukri nokri job jobs employment vacancy रोजगार नौकरी भर्ती",
        "bihar-agriculture-dbt" to "kisan farmer agriculture subsidy registration किसान खेती पंजीकरण",
        "bihar-student-credit" to "student credit card education loan bihar स्टूडेंट क्रेडिट शिक्षा ऋण",
        "bihar-bpsc" to "bpsc bihar public service commission recruitment jobs exam बिहार लोक सेवा आयोग भर्ती परीक्षा",
        "bihar-bpsc-calendar" to "bpsc bihar public service commission exam calendar schedule बिहार लोक सेवा आयोग परीक्षा कैलेंडर",
        "bpsc-results" to "bpsc bihar public service commission exam result बिहार लोक सेवा आयोग परीक्षा परिणाम रिजल्ट",
        "bpsc-marks" to "bpsc bihar public service commission marks marksheet score बिहार लोक सेवा आयोग अंक मार्कशीट",
        "bpssc" to "bpssc bihar police sub inspector recruitment दरोगा बिहार पुलिस भर्ती",
        "up-psc" to "uppsc up psc uttar pradesh public service commission recruitment exam उत्तर प्रदेश लोक सेवा आयोग भर्ती परीक्षा",
        "odisha-opsc" to "opsc odisha public service commission recruitment exam",
        "tn-psc" to "tnpsc tamil nadu public service commission recruitment exam டிஎன்பிஎஸ்சி தேர்வு வேலை",
        "tn-psc-results" to "tnpsc tamil nadu public service commission result டிஎன்பிஎஸ்சி தேர்வு முடிவு",
        "tn-psc-keys" to "tnpsc tamil nadu public service commission answer key டிஎன்பிஎஸ்சி விடைக்குறிப்பு",
        "appsc-home" to "appsc andhra pradesh public service commission recruitment jobs exam",
        "appsc-results" to "appsc andhra pradesh public service commission result",
        "wbpsc-home" to "wbpsc west bengal public service commission recruitment jobs exam",
        "wbpsc-results" to "wbpsc west bengal public service commission result",
        "ukpsc-home" to "ukpsc uttarakhand public service commission recruitment jobs exam उत्तराखंड लोक सेवा आयोग परीक्षा",
        "ukpsc-results" to "ukpsc uttarakhand public service commission result उत्तराखंड लोक सेवा आयोग परिणाम",
        "ukpsc-advertisements" to "ukpsc uttarakhand public service commission recruitment notification उत्तराखंड लोक सेवा आयोग भर्ती",
        "mz-psc" to "mpsc mizoram public service commission recruitment jobs exam",
        "mzpsc-results" to "mpsc mizoram public service commission result",
        "hssc-jobs" to "hssc haryana staff selection commission recruitment jobs vacancy हरियाणा कर्मचारी चयन आयोग नौकरी भर्ती",
        "hssc-results" to "hssc haryana staff selection commission result हरियाणा कर्मचारी चयन आयोग परिणाम",
        "tn-board-results" to "tn tamil nadu board class 10 12 sslc hsc result தேர்வு முடிவுகள்",
        "karnataka-board-results" to "karnataka board class 10 12 sslc puc result ಪರೀಕ್ಷೆ ಫಲಿತಾಂಶ",
        "pseb-results" to "pseb punjab board class 10 12 result ਪੰਜਾਬ ਬੋਰਡ ਨਤੀਜਾ",
        "gujarat-board-results" to "gseb gujarat board class 10 12 ssc hsc result ગુજરાત બોર્ડ પરિણામ",
        "rajasthan-board-results-2026" to "rbse bser rajasthan board class 10 12 tenth twelfth secondary senior result राजस्थान बोर्ड दसवीं बारहवीं परिणाम रिजल्ट",
        "delhi-metro" to "dmrc delhi metro train दिल्ली मेट्रो रेल",
        "delhi-metro-web" to "dmrc delhi metro train दिल्ली मेट्रो रेल",
        "delhi-metro-map" to "dmrc delhi metro route map network दिल्ली मेट्रो मार्ग नक्शा",
        "namma-metro" to "bmrcl bengaluru bangalore namma metro train ಬೆಂಗಳೂರು ಮೆಟ್ರೋ ರೈಲು",
        "ksrtc-karnataka" to "ksrtc karnataka bus ticket booking ಕರ್ನಾಟಕ ಬಸ್ ಟಿಕೆಟ್",
        "ksrtc-kerala" to "ksrtc kerala bus ticket booking കേരള ബസ് ടിക്കറ്റ്",
        "apsrtc" to "apsrtc andhra pradesh bus ticket booking ఆంధ్రప్రదేశ్ బస్సు టికెట్",
        "gsrtc" to "gsrtc gujarat bus ticket booking ગુજરાત બસ ટિકિટ",
        "tgsrtc" to "tgsrtc tsrtc telangana bus ticket booking తెలంగాణ బస్సు టికెట్",
        "up-raahi" to "upsrtc uttar pradesh bus ticket booking उत्तर प्रदेश बस टिकट",
        "maharashtra-aaple-sarkar" to "aaple aapale aple sarkar certificate प्रमाणपत्र आपले सरकार",
        "maharashtra-mahadbt" to "scholarship student dbt छात्रवृत्ति स्कॉलरशिप",
        "jharkhand-jharsewa" to "jharsewa jhar seva certificate प्रमाणपत्र",
        "jharkhand-entrance" to "jceceb jcece jharkhand entrance examination counselling admission jee neet झारखंड प्रवेश परीक्षा काउंसलिंग दाखिला",
        "assam-psc" to "apsc assam public service recruitment exam",
        "himachal-psc" to "hppsc himachal pradesh public service commission recruitment jobs vacancy exam हिमाचल प्रदेश लोक सेवा आयोग नौकरी भर्ती परीक्षा",
        "madhya-pradesh-psc" to "mppsc mp madhya pradesh public service commission recruitment jobs vacancy exam मध्य प्रदेश लोक सेवा आयोग नौकरी भर्ती परीक्षा",
        "tripura-psc" to "tpsc tripura public service recruitment exam",
        "meghalaya-psc" to "mpsc meghalaya public service recruitment exam",
        "manipur-ssc" to "mssc manipur staff selection commission jobs recruitment vacancy भर्ती नौकरी",
        "ladakh-notifications" to "ladakh notification recruitment jobs vacancy भर्ती नौकरी",
        "chandigarh-recruitment" to "chandigarh recruitment jobs vacancy naukri rojgar नौकरी भर्ती रोजगार",
        "digilocker" to "digital documents certificates दस्तावेज प्रमाण पत्र",
        "digilocker-web" to "digital documents certificates दस्तावेज प्रमाण पत्र",
        "passport" to "passport renewal renew reissue application apply appointment पासपोर्ट नवीनीकरण पुनः जारी",
        "passport-seva" to "passport renewal renew reissue application apply appointment पासपोर्ट नवीनीकरण पुनः जारी",
        "ecinet" to "voter id voterid card votercard election registration correction मतदाता पहचान पत्र वोटर कार्ड",
        "eci-voters" to "voter id voterid card votercard election registration correction address change shifting residence form 8 replacement मतदाता पहचान पत्र वोटर कार्ड पता बदलाव सुधार",
        "eci-electoral-search" to "voter list electoral roll voter name search मतदान मतदाता सूची",
        "ecourts" to "court case status hearing district court अदालत मुकदमा स्थिति",
        "ecourts-portal" to "court case status hearing district court अदालत मुकदमा स्थिति",
        "trai-dnd" to "trai dnd do not disturb spam unwanted promotional marketing call calls sms message messages complaint report स्पैम अनचाही कॉल संदेश शिकायत",
        "sanchar-saathi" to "sanchar saathi ceir chakshu lost stolen mobile phone handset block report fraud suspicious call sms imei connection चोरी गुम खोया मोबाइल फोन ब्लॉक शिकायत धोखाधड़ी",
        "cowin" to "covid vaccination vaccine certificate download टीकाकरण प्रमाणपत्र",
        "cowin-verify" to "covid vaccination vaccine certificate verification verify टीकाकरण प्रमाणपत्र",
        "pmfby" to "crop insurance fasal bima fasalbima farmer फसल बीमा किसान",
        "jeevan-pramaan" to "pension life certificate digital pensioner जीवन प्रमाण पत्र पेंशन",
        "uidai" to "aadhar aadhaar aadharcard aadhaarcard eaadhaar e आधार कार्ड ई card identity uid update change mobile phone number address name download enrolment enrollment centre center appointment डाउनलोड नामांकन केंद्र अपॉइंटमेंट अपडेट सुधार मोबाइल नंबर पता नाम बदलाव",
        "aadhaar-new" to "aadhar aadhaar aadharcard aadhaarcard eaadhaar e आधार कार्ड ई card identity uid update change mobile phone number address name download डाउनलोड अपडेट सुधार मोबाइल नंबर पता नाम बदलाव",
        "nsp" to "scholarship student education financial aid छात्रवृत्ति",
        "nsp-scholarships" to "scholarship student education financial aid छात्रवृत्ति",
        "epfo-member" to "epf pf provident fund pension employee balance",
        "income-tax" to "income tax itr return filing income-tax pan card pancard e-pan epan instant pan status पैन कार्ड ई पैन तत्काल पैन आयकर रिटर्न",
        "mera-ration" to "ration rationcard food public distribution pds राशन कार्ड",
        "pmkisan" to "pm kisan किसान farmer agriculture payment scheme",
        "pmkisan-web" to "pm kisan किसान farmer agriculture payment scheme",
        "pmkisan-status" to "pm kisan pmkisan farmer agriculture payment status installment instalment पीएम किस्त किश्त भुगतान स्थिति किसान",
        "pmkisan-list" to "pm kisan pmkisan farmer beneficiary beneficiaries list village किसान लाभार्थी सूची गांव गाँव",
        "pmjay-beneficiary" to "ayushman bharat pmjay health insurance आयुष्मान भारत कार्ड",
        "ayushman" to "ayushman bharat pmjay health insurance आयुष्मान भारत कार्ड",
        "abha" to "abha ayushman bharat health account digital health id healthid स्वास्थ्य खाता हेल्थ आईडी",
        "e-shram" to "eshram e shram shramik worker labour labor card unorganised worker registration ई श्रम श्रमिक मजदूर कार्ड पंजीकरण",
        "mausam" to "mausam weather forecast rain temperature मौसम बारिश तापमान पूर्वानुमान",
        "meghdoot" to "meghdoot weather farmer agriculture crop advisory किसान खेती मौसम सलाह",
        "sachet" to "sachet disaster emergency warning alert आपदा चेतावनी अलर्ट",
        "damini" to "damini lightning thunderstorm safety alert बिजली वज्रपात आकाशीय चेतावनी",
        "jan-aushadhi" to "jan aushadhi janaushadhi generic medicine pharmacy affordable दवा दवाई जन औषधि केंद्र",
        "epathshala" to "epathshala e pathshala ncert school textbook ebook ई पाठशाला किताब पुस्तक",
        "swayam" to "swayam online course courses education learning स्वयम स्वयं ऑनलाइन पाठ्यक्रम पढ़ाई",
        "soil-health" to "soil health card soil testing mitti मृदा मिट्टी जांच कार्ड",
        "enam" to "enam e nam kisan mandi agricultural market किसान मंडी कृषि बाजार",
        "pmjdy" to "pmjdy jan dhan jandhan bank account yojana जन धन बैंक खाता योजना",
        "udyam" to "udyam msme small business enterprise registration उद्योग उद्यम लघु व्यवसाय पंजीकरण"
    )
    private val equivalents = mapOf("mains" to "main", "licence" to "license", "licenses" to "license",
        "results" to "result", "exams" to "exam", "examination" to "exam", "tickets" to "ticket",
        "aadhar" to "aadhaar", "certificates" to "certificate", "scholarships" to "scholarship")
    private val stopWords = setOf("the", "a", "an", "of", "for", "portal", "website", "app", "exam", "official",
        "how", "do", "i", "can", "to", "apply", "where", "is", "what", "please", "find", "get", "me", "my", "want",
        "search", "show", "tell", "about", "information", "details", "need", "looking", "in", "on", "online", "near",
        "मुझे", "मेरा", "मेरी", "मेरे", "की", "के", "का", "में", "और", "कृपया", "बताएं", "बारे", "जानकारी",
        "कैसे", "कहाँ", "कहां", "करें", "करना", "करूँ", "करूं", "है", "चाहिए", "बनवाएं", "बनवाना", "ऑनलाइन")
    private val categoryLabels = mapOf("travel" to "Travel", "documents" to "Documents", "jobs" to "Jobs",
        "exams" to "Exams", "health" to "Health", "farming" to "Farming", "money" to "Money",
        "state_services" to "States", "results" to "Results", "welfare" to "Welfare", "education" to "Learning")
    private val tokenSeparator = Regex("[^\\p{L}\\p{M}\\p{N}]+")

    private data class IndexKey(val entry: CatalogEntity, val name: String, val owner: String,
        val help: String, val category: String, val state: String)
    private data class IndexedWords(val title: List<String>, val id: List<String>, val words: List<String>)
    // Reuse tokenized listings as the user types. Bound memory and include translations in the key.
    private val index = object : LinkedHashMap<IndexKey, IndexedWords>(256, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<IndexKey, IndexedWords>?) = size > 2_000
    }

    private fun indexed(entry: CatalogEntity, translations: Map<String, String>): IndexedWords {
        val categoryLabel = categoryLabels[entry.category].orEmpty()
        val key = IndexKey(entry, translations[entry.name].orEmpty(), translations[entry.officialOwner].orEmpty(),
            translations[entry.helpEnglish].orEmpty(), translations[categoryLabel].orEmpty(), translations[entry.state].orEmpty())
        synchronized(index) { index[key]?.let { return it } }
        val id = tokens(entry.id.replace('-', ' '))
        val computed = IndexedWords(tokens(entry.name + " " + key.name + " " + entry.id.replace('-', ' ')), id,
            tokens(listOf(entry.name, key.name, entry.id.replace('-', ' '), entry.category.replace('_', ' '),
                entry.officialOwner, key.owner, entry.helpEnglish, entry.helpHindi, key.help,
                categoryLabel, key.category, entry.state, key.state, aliases[entry.id].orEmpty()).joinToString(" ")))
        synchronized(index) { index[key] = computed }
        return computed
    }

    /** Prepare only the selected government's live entries; callers may cancel between entries. */
    fun prepare(entries: List<CatalogEntity>, state: String, translatedPhrases: Map<String, String> = emptyMap(),
        checkCancelled: () -> Unit = {}) {
        entries.forEach { entry ->
            checkCancelled()
            if (entry.status == "live" && entry.state.equals(state, true)) indexed(entry, translatedPhrases)
        }
    }

    private fun tokens(text: String): List<String> = buildString {
        Normalizer.normalize(text, Normalizer.Form.NFKC).lowercase(Locale.ROOT).forEach { char ->
            val digit = Character.digit(char, 10)
            append(if (digit >= 0) ('0'.code + digit).toChar() else char)
        }
    }
        .split(tokenSeparator)
        .filter { it.isNotBlank() }.map { equivalents[it] ?: it }

    private fun close(a: String, b: String): Boolean {
        if (a == b) return true
        if (a.length < 5 || b.length < 5 || kotlin.math.abs(a.length - b.length) > 1) return false
        // Treat a single adjacent swap as one typo (for example, drivnig/driving).
        if (a.length == b.length) {
            val first = a.indices.firstOrNull { a[it] != b[it] }
            if (first != null && first + 1 < a.length && a[first] == b[first + 1] &&
                a[first + 1] == b[first] && (first + 2 until a.length).all { a[it] == b[it] }) return true
        }
        var i = 0; var j = 0; var edits = 0
        while (i < a.length && j < b.length) {
            if (a[i] == b[j]) { i++; j++ } else {
                if (++edits > 1) return false
                when { a.length > b.length -> i++; b.length > a.length -> j++; else -> { i++; j++ } }
            }
        }
        return edits + (a.length - i) + (b.length - j) <= 1
    }

    fun find(entries: List<CatalogEntity>, state: String, category: String? = null, query: String = "",
        translatedPhrases: Map<String, String> = emptyMap(), checkCancelled: () -> Unit = {}): List<CatalogEntity> {
        val raw = tokens(query)
        val terms = raw.filterNot { it in stopWords }.ifEmpty { raw }
        val lastTermMayBeIncomplete = raw.lastOrNull() == terms.lastOrNull()
        return entries.asSequence().onEach { checkCancelled() }.filter { it.status == "live" && it.state.equals(state, true) &&
            (category == null || it.category == category) }.mapNotNull { entry ->
            if (terms.isEmpty()) return@mapNotNull entry to 0
            val indexed = indexed(entry, translatedPhrases)
            val title = indexed.title
            val words = indexed.words
            // Only the last word may still be in progress while the user types.
            fun matches(term: String, word: String, last: Boolean): Boolean =
                close(term, word) || (last && term.length >= 2 && word.startsWith(term))
            if (!terms.withIndex().all { (index, term) ->
                    words.any { matches(term, it, index == terms.lastIndex && lastTermMayBeIncomplete) }
                }) return@mapNotNull null
            val idTokens = indexed.id
            val exactId = terms.size == idTokens.size && terms.all { it in idTokens }
            val partialId = lastTermMayBeIncomplete && terms.size == idTokens.size && terms.last().length >= 2 &&
                terms.indices.all { i -> if (i == terms.lastIndex) idTokens[i].startsWith(terms[i]) else idTokens[i] == terms[i] }
            val score = terms.withIndex().fold(if (exactId) 15 else if (partialId) 12 else 0) { total, (index, term) ->
                total + when {
                    title.any { it == term } -> 10
                    words.any { it == term } -> 4
                    title.any { index == terms.lastIndex && lastTermMayBeIncomplete && term.length >= 2 && it.startsWith(term) } -> 3
                    words.any { index == terms.lastIndex && lastTermMayBeIncomplete && term.length >= 2 && it.startsWith(term) } -> 2
                    else -> 1
                }
            }
            entry to score
        }.sortedWith(compareByDescending<Pair<CatalogEntity, Int>> { it.second }.thenBy { it.first.name.lowercase(Locale.ROOT) })
            .map { it.first }.toList()
    }
}
