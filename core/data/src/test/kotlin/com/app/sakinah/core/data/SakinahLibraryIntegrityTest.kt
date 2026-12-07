package com.app.sakinah.core.data

import com.app.sakinah.core.security.SakinahSecurityPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies 100% of the bundled Sakinah verified library JSON obeys "لا سند، لا نص"
 * and uses only allowlisted HTTPS source URLs.
 */
class SakinahLibraryIntegrityTest {

    @Test
    fun everyBundledItemPassesSourceFirstCitationAndTrustedHttpsPolicy() {
        val stream = javaClass.classLoader!!.getResourceAsStream("sakinah_library_v2.json")!!
        val raw = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val bundle = SakinahLibraryLoader.parseAndVerifyBundle(raw)

        assertEquals(10, bundle.sourceDirectory.size)
        assertEquals(17, bundle.sectionMeta.size)
        assertEquals(17, bundle.bookCatalog.size)
        assertTrue("Expected at least 25 verified library items", bundle.items.size >= 25)

        bundle.items.forEach { item ->
            assertTrue(
                "Item ${item.id} must pass complete citation check",
                SakinahSecurityPolicy.hasCompleteCitation(item, bundle.allowedSourceHosts),
            )
        }
        bundle.bookCatalog.values.forEach { entry ->
            assertTrue(
                "Book catalog ${entry.kind} URL must be trusted HTTPS",
                SakinahSecurityPolicy.isTrustedHttpsUrl(entry.catalogUrl, bundle.allowedSourceHosts),
            )
        }
    }
}
