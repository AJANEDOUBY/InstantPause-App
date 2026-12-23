package com.instantpause.app.domain.protection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZenScopeTest {

    @Test
    fun `les portees annoncent ce qu'elles couvrent`() {
        assertTrue(ZenScope.OUTGOING.includesOutgoing())
        assertFalse(ZenScope.OUTGOING.includesIncoming())
        assertFalse(ZenScope.INCOMING.includesOutgoing())
        assertTrue(ZenScope.INCOMING.includesIncoming())
        assertTrue(ZenScope.BOTH.includesOutgoing())
        assertTrue(ZenScope.BOTH.includesIncoming())
    }

    @Test
    fun `une valeur absente ou inconnue vaut les deux`() {
        assertEquals(ZenScope.BOTH, ZenScope.fromStored(null))
        assertEquals(ZenScope.BOTH, ZenScope.fromStored("nimportequoi"))
        assertEquals(ZenScope.OUTGOING, ZenScope.fromStored("outgoing"))
        assertEquals(ZenScope.INCOMING, ZenScope.fromStored("incoming"))
        assertEquals(ZenScope.BOTH, ZenScope.fromStored("both"))
    }

    @Test
    fun `aller-retour de la valeur stockee`() {
        ZenScope.entries.forEach {
            assertEquals(it, ZenScope.fromStored(it.stored()))
        }
    }
}
