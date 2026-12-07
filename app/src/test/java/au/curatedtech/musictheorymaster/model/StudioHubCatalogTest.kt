package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioHubCatalogTest {
    @Test
    fun catalogCounts_match304Live96Planned400TotalAnd175p5MbBudget() {
        assertEquals(304, StudioHubCatalog.liveFeatureCount)
        assertEquals(96, StudioHubCatalog.plannedFeatureCount)
        assertEquals(400, StudioHubCatalog.totalFeatureCount)
        assertEquals(175.5, StudioHubCatalog.totalPlannedMb, 0.001)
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
        assertEquals(304, liveOnly.sumOf { it.featureCount })
    }
}
