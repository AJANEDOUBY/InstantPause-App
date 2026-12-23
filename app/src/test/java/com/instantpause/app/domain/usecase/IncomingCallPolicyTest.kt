package com.instantpause.app.domain.usecase

import com.instantpause.app.domain.protection.ProtectionReason
import com.instantpause.app.domain.protection.ZenScope
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Le filtrage des appels entrants (1.9.0 Beta) ne doit rejeter que pendant le Zen.
 * Tout le reste — urgences, contacts de confiance, plages, erreurs — reste fail-open.
 */
class IncomingCallPolicyTest {

    @Test
    fun `Zen rejette les appels non autorises`() {
        assertTrue(
            IncomingCallPolicy.shouldReject(
                CallDecision.Block(ProtectionReason.EMERGENCY_MODE, "+212600000000")
            )
        )
    }

    @Test
    fun `un Zen sortant ne rejette jamais un appel entrant`() {
        assertFalse(
            IncomingCallPolicy.shouldReject(
                CallDecision.Block(ProtectionReason.EMERGENCY_MODE, "+212600000000"),
                ZenScope.OUTGOING
            )
        )
    }

    @Test
    fun `un Zen entrant rejette bien`() {
        assertTrue(
            IncomingCallPolicy.shouldReject(
                CallDecision.Block(ProtectionReason.EMERGENCY_MODE, "+212600000000"),
                ZenScope.INCOMING
            )
        )
    }

    @Test
    fun `une plage horaire ne rejette pas un appel entrant`() {
        assertFalse(
            IncomingCallPolicy.shouldReject(
                CallDecision.Block(ProtectionReason.SCHEDULE_WINDOW, "+212600000000")
            )
        )
    }

    @Test
    fun `protection inactive laisse sonner`() {
        assertFalse(
            IncomingCallPolicy.shouldReject(
                CallDecision.Allow(AllowReason.PROTECTION_INACTIVE, null)
            )
        )
    }

    @Test
    fun `numero d'urgence laisse sonner meme pendant le Zen`() {
        assertFalse(
            IncomingCallPolicy.shouldReject(
                CallDecision.Allow(AllowReason.EMERGENCY_NUMBER, null)
            )
        )
    }

    @Test
    fun `contact de confiance laisse sonner`() {
        assertFalse(
            IncomingCallPolicy.shouldReject(
                CallDecision.Allow(AllowReason.WHITELISTED, "+212663624183")
            )
        )
    }

    @Test
    fun `timeout ou erreur laisse sonner`() {
        assertFalse(
            IncomingCallPolicy.shouldReject(
                CallDecision.Allow(AllowReason.FAIL_OPEN, null)
            )
        )
    }
}
