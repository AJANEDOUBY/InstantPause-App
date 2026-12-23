package com.instantpause.app.domain.protection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Délai de sortie du Zen : valeurs de la spec et bornes du calcul. */
class ZenExitPolicyTest {

    @Test
    fun `les paliers et le defaut sont ceux de la spec`() {
        assertEquals(30 * 60 * 1000L, ZenExitPolicy.DEFAULT_DELAY_MS)
        assertEquals(-1L, ZenExitPolicy.END_OF_ZEN)
        assertEquals(
            listOf(0L, 30 * 60 * 1000L, 2 * 60 * 60 * 1000L, -1L),
            ZenExitPolicy.TIERS
        )
    }

    @Test
    fun `une echeance de sortie depassee ne verrouille plus`() {
        assertTrue(ZenExitPolicy.isExitLocked(nowMs = 1_000L, exitAfterMs = 2_000L))
        assertFalse(ZenExitPolicy.isExitLocked(nowMs = 2_000L, exitAfterMs = 1_000L))
        assertFalse(ZenExitPolicy.isExitLocked(nowMs = 2_000L, exitAfterMs = 2_000L))
        assertFalse(ZenExitPolicy.isExitLocked(nowMs = 2_000L, exitAfterMs = 0L))
    }

    @Test
    fun `le delai jusqu'a l'echeance est clampe sur la fin du Zen`() {
        val now = 1_000_000L
        val zenEnd = now + 10 * 60 * 1000L

        assertEquals(
            zenEnd,
            ZenExitPolicy.scheduleExitAfter(now, zenEnd, ZenExitPolicy.END_OF_ZEN)
        )
        assertEquals(
            zenEnd,
            ZenExitPolicy.scheduleExitAfter(now, zenEnd, 24 * 60 * 60 * 1000L)
        )
        assertEquals(
            now + 30 * 60 * 1000L,
            ZenExitPolicy.scheduleExitAfter(now, now + 8 * 60 * 60 * 1000L, 30 * 60 * 1000L)
        )
    }

    @Test
    fun `un raccourcissement n'est pas propose pendant le delai`() {
        val now = 1_000_000L

        assertFalse(ZenExitPolicy.canProposeShortening(now, now + 60_000L))
        assertTrue(ZenExitPolicy.canProposeShortening(now, now - 1_000L))
        assertTrue(ZenExitPolicy.canProposeShortening(now, 0L))
    }

    @Test
    fun `un delai nul ne cree aucun verrou`() {
        val now = 1_000_000L
        val after = ZenExitPolicy.scheduleExitAfter(now, now + 4 * 60 * 60 * 1000L, 0L)

        assertEquals(0L, after)
        assertFalse(ZenExitPolicy.isExitLocked(now, after))
    }
}
