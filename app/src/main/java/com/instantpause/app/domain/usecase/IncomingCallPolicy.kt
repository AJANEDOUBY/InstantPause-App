package com.instantpause.app.domain.usecase

import com.instantpause.app.domain.protection.ProtectionReason
import com.instantpause.app.domain.protection.ZenScope

/**
 * Traduit la décision de [ShouldBlockCallUseCase] en décision de filtrage d'appel
 * **entrant** pour la 1.9.0 Beta.
 *
 * Règle volontairement étroite : on ne rejette un appel entrant que pendant le
 * **mode Zen** ([ProtectionReason.EMERGENCY_MODE]). Les plages horaires conservent
 * leur comportement historique (blocage des appels **sortants** + silence DND
 * optionnel) : le filtrage entrant est une fonction du Zen, pas un filtre global.
 *
 * Les urgences et les 3 contacts de confiance sont déjà traités en amont par le
 * cas d'usage : ils produisent un [CallDecision.Allow], donc jamais de rejet.
 * Toute autre décision, erreur ou timeout est laissée passer (fail-open).
 */
object IncomingCallPolicy {
    /**
     * @param scope portée du Zen ; `BOTH` par défaut pour les appels historiques.
     */
    fun shouldReject(
        decision: CallDecision,
        scope: ZenScope = ZenScope.BOTH
    ): Boolean =
        decision is CallDecision.Block &&
            decision.reason == ProtectionReason.EMERGENCY_MODE &&
            scope.includesIncoming()
}
