package com.pokechain.ui.types

import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.PvPLeague
import org.junit.Assert.assertEquals
import org.junit.Test

class PvpTableTest {
    private val es = AppLanguage.ES

    @Test
    fun `normal y oscuro de la misma forma comparten fila`() {
        val rows = pvpTableRows(
            listOf(PvpLeagueRank(PvPLeague.MASTER, listOf(
                PvpFormRank("gyarados_shadow", "Oscuro", true, 31),
                PvpFormRank("gyarados", "Normal", false, 57)
            ))), es
        )
        assertEquals(listOf(PvpTableRow(PvPLeague.MASTER, null, 57, 31)), rows)
    }

    @Test
    fun `cada forma regional lleva su fila y su nombre`() {
        val rows = pvpTableRows(
            listOf(PvpLeagueRank(PvPLeague.GREAT, listOf(
                PvpFormRank("ninetales_shadow", "Oscuro", true, 6),
                PvpFormRank("ninetales_alolan_shadow", "Alola Oscuro", true, 12),
                PvpFormRank("ninetales_alolan", "Alola", false, 20)
            ))), es
        )
        assertEquals(
            listOf(
                PvpTableRow(PvPLeague.GREAT, null, null, 6),
                PvpTableRow(PvPLeague.GREAT, "Alola", 20, 12)
            ), rows
        )
    }
}
