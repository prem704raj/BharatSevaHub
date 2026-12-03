package com.bharatseva.hub

import com.bharatseva.hub.data.AppLanguages
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLanguagesTest {
    @Test fun onlyBundledLanguagesCanBeSelectedOrRestored() {
        val files = File("src/main/assets/translations").list()?.toSet().orEmpty()
        val available = AppLanguages.available(files)
        assertTrue("English and Hindi are built in", "en" in available && "hi" in available)
        assertTrue("Tamil has a bundled preview", "ta" in available)
        assertFalse("The unfinished Kashmiri pack must not be offered", "ks" in available)
        assertEquals("ta", AppLanguages.resolve("ta", files))
        assertEquals("en", AppLanguages.resolve("ks", files))
        assertEquals("en", AppLanguages.resolve("unknown", files))
        assertEquals("en", AppLanguages.resolve(null, emptySet()))
        assertEquals("hi", AppLanguages.resolve("hi", emptySet()))
    }
}
