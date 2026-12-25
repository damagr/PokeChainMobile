package com.pokechain.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RankRangeTest {

    @Test
    fun `simple mode starts at 1 and ignores from`() {
        assertEquals(1..50, parseRankRange(false, "", "50"))
        assertEquals(1..300, parseRankRange(false, "99", "300"))
    }

    @Test
    fun `advanced mode uses both ends`() {
        assertEquals(20..40, parseRankRange(true, "20", "40"))
    }

    @Test
    fun `invalid input gives null`() {
        for (to in listOf("", "0", "301", "x")) assertNull(to, parseRankRange(false, "1", to))
        assertNull(parseRankRange(true, "", "40"))
        assertNull(parseRankRange(true, "0", "40"))
        assertNull(parseRankRange(true, "40", "40"))
        assertNull(parseRankRange(true, "50", "40"))
    }
}
