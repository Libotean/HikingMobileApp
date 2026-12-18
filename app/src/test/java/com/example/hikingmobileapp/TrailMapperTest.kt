package com.example.hikingmobileapp

import com.example.hikingmobileapp.data.remote.TrailSummary
import com.example.hikingmobileapp.data.remote.markingFromSymbol
import com.example.hikingmobileapp.data.remote.toTrailItems
import org.junit.Assert.assertEquals
import org.junit.Test

// Teste fara internet pentru transformarea raspunsului de la Waymarked Trails
class TrailMapperTest {

    @Test
    fun markingFromSymbol_readsBothFormats() {
        // formatul "forma_culoare" (Baia Mare) si "culoare-forma" (Brasov)
        assertEquals("Banda rosie", markingFromSymbol("osmc_LOC_white_stripe_red"))
        assertEquals("Triunghi albastru", markingFromSymbol("osmc_LOC_white_blue-triangle"))
    }

    @Test
    fun markingFromSymbol_matchesGender() {
        assertEquals("Cruce galbena", markingFromSymbol("osmc_LOC_white_cross_yellow"))
        assertEquals("Punct galben", markingFromSymbol("osmc_LOC_white_yellow-dot"))
    }

    @Test
    fun markingFromSymbol_handlesUnknown() {
        assertEquals("Marcaj necunoscut", markingFromSymbol(null))
        assertEquals("Marcaj necunoscut", markingFromSymbol("ref_LOC_00420054"))
        // forma cunoscuta, culoare necunoscuta
        assertEquals("Banda", markingFromSymbol("osmc_LOC_white_stripe_orange"))
    }

    @Test
    fun toTrailItems_keepsOnlyLocalAndRegional() {
        val results = listOf(
            TrailSummary(1, "Local", "LOC", "osmc_LOC_white_stripe_red"),
            TrailSummary(2, "Regional", "REG", "osmc_REG_white_dot_blue"),
            TrailSummary(3, "National", "NAT", "osmc_NAT_white_red-stripe"),
            TrailSummary(4, "European", "INT", "osmc_INT_blue_00450038_yellow"),
            TrailSummary(5, null, "LOC", null)
        )

        val items = toTrailItems(results)

        assertEquals(listOf(1, 2, 5), items.map { it.id })
        assertEquals("Traseu fara nume", items.last().name)
    }
}
