package com.pokechain.ui.iv

import org.junit.Assert.assertEquals
import org.junit.Test

class TargetLevelTest {
    @Test
    fun `propone el siguiente tope y nunca baja de nivel`() {
        assertEquals(40.0, defaultTargetLevel(20.0), 0.0)
        assertEquals(50.0, defaultTargetLevel(40.0), 0.0)
        assertEquals(50.0, defaultTargetLevel(49.5), 0.0)
        assertEquals(51.0, defaultTargetLevel(51.0), 0.0)
    }
}
