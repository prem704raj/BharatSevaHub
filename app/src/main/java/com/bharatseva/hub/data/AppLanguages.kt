package com.bharatseva.hub.data

/** Only known, bundled languages may be selected; English and Hindi are built in. */
object AppLanguages {
    val names = linkedMapOf(
        "en" to "English", "hi" to "हिन्दी", "as" to "অসমীয়া", "bn" to "বাংলা",
        "doi" to "डोगरी", "gu" to "ગુજરાતી", "kn" to "ಕನ್ನಡ", "ks" to "کٲشُر",
        "kok" to "कोंकणी", "mai" to "मैथिली", "ml" to "മലയാളം", "mni-Mtei" to "ꯃꯤꯇꯩꯂꯣꯟ",
        "mr" to "मराठी", "ne" to "नेपाली", "or" to "ଓଡ଼ିଆ", "pa" to "ਪੰਜਾਬੀ", "sa" to "संस्कृतम्",
        "sat" to "ᱥᱟᱱᱛᱟᱲᱤ", "sd" to "سنڌي", "ta" to "தமிழ்", "te" to "తెలుగు", "ur" to "اردو"
    )
    val rightToLeft = setOf("ks", "sd", "ur")

    /** A name alone does not mean that a usable translation pack is bundled. */
    fun available(bundledFiles: Set<String>): Map<String, String> =
        names.filterKeys { it == "en" || it == "hi" || "$it.json" in bundledFiles }

    fun resolve(code: String?, bundledFiles: Set<String>): String =
        code?.takeIf { it in available(bundledFiles) } ?: "en"
}
