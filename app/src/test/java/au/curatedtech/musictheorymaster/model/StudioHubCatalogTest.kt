package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioHubCatalogTest {
    @Test
    fun catalogCounts_match400Live0Planned400TotalAnd0MbRemainingBudget() {
        assertEquals(400, StudioHubCatalog.liveFeatureCount)
        assertEquals(0, StudioHubCatalog.plannedFeatureCount)
        assertEquals(400, StudioHubCatalog.totalFeatureCount)
        assertEquals(0.0, StudioHubCatalog.totalPlannedMb, 0.001)
    }

    @Test
    fun search_matchesKeywordsCaseInsensitivelyAndRespectsFilters() {
        val vsco = StudioHubCatalog.search(query = "VSCO2")
        assertEquals(1, vsco.size)
        assertEquals("plan-p1-instruments", vsco.first().id)

        val basicPitch = StudioHubCatalog.search(query = "basic pitch")
        assertEquals(1, basicPitch.size)
        assertEquals("plan-p2-litert-ai", basicPitch.first().id)

        val liveOnly = StudioHubCatalog.search(includePlanned = false)
        assertTrue(liveOnly.all { it.status == StudioHubCatalog.StudioStatus.LIVE })
        assertEquals(400, liveOnly.sumOf { it.featureCount })
    }
}
