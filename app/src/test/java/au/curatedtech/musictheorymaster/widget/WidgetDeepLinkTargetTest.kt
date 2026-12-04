package au.curatedtech.musictheorymaster.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetDeepLinkTargetTest {

    @Test
    fun parseOrNullAcceptsAllValidTargetsAndRejectsInjectionOrMalformedInputs() {
        WidgetDeepLinkTarget.entries.forEach { target ->
            assertEquals(target, WidgetDeepLinkTarget.parseOrNull(target.actionKey))
            assertEquals(target, WidgetDeepLinkTarget.parseOrNull("  ${target.actionKey}  "))
        }

        assertNull(WidgetDeepLinkTarget.parseOrNull(null))
        assertNull(WidgetDeepLinkTarget.parseOrNull(""))
        assertNull(WidgetDeepLinkTarget.parseOrNull("   "))
        assertNull(WidgetDeepLinkTarget.parseOrNull("unknown_screen"))
        assertNull(WidgetDeepLinkTarget.parseOrNull("../etc/passwd"))
        assertNull(WidgetDeepLinkTarget.parseOrNull("javascript:alert(1)"))
        assertNull(WidgetDeepLinkTarget.parseOrNull("speed_reader; DROP TABLE"))
        assertNull(WidgetDeepLinkTarget.parseOrNull("a".repeat(64)))
    }
}
