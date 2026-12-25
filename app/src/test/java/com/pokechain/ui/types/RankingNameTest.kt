package com.pokechain.ui.types

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.pokechain.data.models.AppLanguage
import com.pokechain.data.models.PokemonType
import com.pokechain.data.models.PvERankingEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RankingNameTest {
    private fun name(form: String) = cleanName(
        PvERankingEntry(rat = 1.0, dps = 1.0, tdo = 1.0, id = 6, name = "Charizard", form = form),
        AppLanguage.EN
    )

    @Test
    fun `mega X and Y are not mixed up`() {
        assertEquals("Mega X Charizard", name("mega_x"))
        assertEquals("Mega X Charizard", name("MegaX"))
        assertEquals("Mega Y Charizard", name("mega_y"))
        assertEquals("Mega Y Charizard", name("MegaY"))
    }

    @Test
    fun `type badges keep readable contrast`() {
        for (type in PokemonType.entries) {
            val bg = type.color.luminance()
            val ratio = if (type.onColor == Color.White) 1.05f / (bg + 0.05f) else (bg + 0.05f) / 0.05f
            assertTrue("$type: $ratio", ratio >= 4.5f)
        }
    }
}
