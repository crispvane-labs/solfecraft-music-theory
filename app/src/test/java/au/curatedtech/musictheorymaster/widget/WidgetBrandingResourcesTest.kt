package au.curatedtech.musictheorymaster.widget

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class WidgetBrandingResourcesTest {

    private fun resFile(relativePath: String): File {
        val candidates = listOf(
            File("src/main/res/$relativePath"),
            File("app/src/main/res/$relativePath"),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate resource file: $relativePath from ${File(".").absolutePath}")
    }

    @Test
    fun widgetStringsAndProviderUseSolfecraftAndSupportHomeAndLockScreen() {
        val stringsXml = resFile("values/strings.xml").readText()
        val layoutXml = resFile("layout/widget_streak_micro_drill.xml").readText()
        val providerInfoXml = resFile("xml/widget_streak_micro_drill_info.xml").readText()

        assertTrue(stringsXml.contains("<string name=\"widget_brand_name\">Solfecraft</string>"))
        assertTrue(stringsXml.contains("Solfecraft • Streak &amp; Micro-Drill"))
        assertFalse(stringsXml.contains("Music Theory Master", ignoreCase = true))

        assertTrue(layoutXml.contains("@+id/widget_brand_text"))
        assertTrue(layoutXml.contains("@string/widget_brand_name"))
        assertFalse(layoutXml.contains("Music Theory Master", ignoreCase = true))

        assertTrue(providerInfoXml.contains("android:widgetCategory=\"home_screen|keyguard\""))
    }
}
