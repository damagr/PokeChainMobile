package com.pokechain.ui.theme

import androidx.compose.ui.graphics.luminance
import com.pokechain.data.models.PokemonType
import org.junit.Assert.assertTrue
import org.junit.Test

class HeaderColorsTest {
    @Test
    fun `el texto de la cabecera se lee sobre cualquier tipo, de dia y de noche`() {
        PokemonType.entries.forEach { type ->
            listOf(false, true).forEach { dark ->
                val (background, text) = type.headerColors(dark)
                val (low, high) = listOf(background.luminance(), text.luminance()).sorted()
                val contrast = (high + 0.05f) / (low + 0.05f)
                assertTrue("$type oscuro=$dark contraste=$contrast", contrast >= 4.5f)
            }
        }
    }
}
