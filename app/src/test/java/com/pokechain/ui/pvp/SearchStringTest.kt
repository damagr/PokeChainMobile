package com.pokechain.ui.pvp

import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.PvEFilterParams
import com.pokechain.data.models.PvPFilterParams
import com.pokechain.data.models.PvPLeague
import com.pokechain.ui.pve.buildPvESearchString
import org.junit.Assert.assertEquals
import org.junit.Test

/** Fija la sintaxis exacta de las cadenas que se pegan en Pokémon GO. */
class SearchStringTest {
    private val names = listOf("Ralts", "Gible")

    @Test
    fun `pvp strings`() {
        assertEquals(
            "PC-1500&3-4puntos de salud&3-4defensa&0-1ataque&+Ralts;+Gible&!#",
            buildPvPSearchString(names, PvPFilterParams(), AppLanguage.ES)
        )
        assertEquals(
            "cp-2500&-1attack&3-defense&3-hp&shadow&+Ralts;+Gible&!#",
            buildPvPSearchString(names, PvPFilterParams(PvPLeague.ULTRA, includeShadow = true), AppLanguage.EN)
        )
        assertEquals(
            "4*;3*&+Ralts;+Gible&!#",
            buildPvPSearchString(names, PvPFilterParams(PvPLeague.MASTER, includeShadow = true), AppLanguage.ES)
        )
    }

    @Test
    fun `pve strings`() {
        assertEquals(
            "4*;3*&3-ataque&+Ralts;+Gible&!#",
            buildPvESearchString(names, PvEFilterParams(), AppLanguage.ES)
        )
        assertEquals(
            "4*;3*&3-attack&shadow&+Ralts;+Gible&!#",
            buildPvESearchString(names, PvEFilterParams(includeShadow = true), AppLanguage.EN)
        )
        assertEquals(
            "4*;3*;2*&oscuro&+Ralts;+Gible&!#",
            buildPvESearchString(names, PvEFilterParams(casualShadow = true), AppLanguage.ES)
        )
    }
}
