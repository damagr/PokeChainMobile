package com.pokechain.data.scanner

import org.junit.Assert.assertEquals
import org.junit.Test

/** Agrupación de filas cubiertas en bandas (FrameAnalyzer.barBands). */
class FrameAnalyzerBandsTest {

    @Test
    fun `agrupa las 3 barras de las capturas aunque cambien de posicion`() {
        // Capturas 090608/619/652/711: y 1803-1825, 1903-1925, 2002-2024
        val rows = (1803..1825) + (1903..1925) + (2002..2024)
        assertEquals(
            listOf(1803 to 1825, 1903 to 1925, 2002 to 2024),
            groupBarBands(rows, minHeight = 5)
        )
        // Capturas 090635/638 (Pumpkaboo): y 1862-1884, 1961-1982, 2060-2081
        val pumpkaboo = (1862..1884) + (1961..1982) + (2060..2081)
        assertEquals(
            listOf(1862 to 1884, 1961 to 1982, 2060 to 2081),
            groupBarBands(pumpkaboo, minHeight = 5)
        )
    }

    @Test
    fun `descarta ruido de menos de minHeight`() {
        val rows = (1790..1792) + (1803..1825) + (1903..1925) + (2002..2024)
        assertEquals(
            listOf(1803 to 1825, 1903 to 1925, 2002 to 2024),
            groupBarBands(rows, minHeight = 5)
        )
    }
}
