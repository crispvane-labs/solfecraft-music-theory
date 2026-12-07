package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BundledAssetLicenseInspectorTest {
    @Test
    fun notices_coverOflApacheAndCc0WithOnlyAllowedLicenses() {
        assertEquals(4, BundledAssetLicenseInspector.notices.size)
        assertTrue(BundledAssetLicenseInspector.allLicensesAllowed())
        val licenses = BundledAssetLicenseInspector.notices.map { it.licenseId }.toSet()
        assertTrue(licenses.contains("OFL-1.1"))
        assertTrue(licenses.contains("Apache-2.0"))
        assertTrue(licenses.contains("CC0-1.0"))
    }
}
