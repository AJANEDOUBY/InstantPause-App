package com.instantpause.app.domain.protection

/**
 * Délai pendant lequel la sortie du mode Zen est refusée, même avec le code.
 *
 * Politique pure (aucune dépendance Android) : l'échéance est un instant **mural**
 * absolu, comme `emergency_until_wall_ms`, pour survivre à un redémarrage. Le calcul
 * est borné par la fin du Zen : un délai ne peut jamais dépasser la protection qu'il
 * verrouille.
 */
object ZenExitPolicy {

    /** Sentinelle « jusqu'à l'échéance du Zen » : ce n'est pas une durée. */
    const val END_OF_ZEN = -1L

    /** Présélection du dialogue, protectrice sans y penser. */
    const val DEFAULT_DELAY_MS = 30 * 60 * 1000L

    /** Tout de suite, 30 min, 2 h, jusqu'à l'échéance. */
    val TIERS: List<Long> = listOf(
        0L,
        DEFAULT_DELAY_MS,
        2 * 60 * 60 * 1000L,
        END_OF_ZEN
    )

    fun isExitLocked(nowMs: Long, exitAfterMs: Long): Boolean = exitAfterMs > nowMs

    /** Un raccourcissement du Zen ne doit pas être proposé pendant le délai. */
    fun canProposeShortening(nowMs: Long, exitAfterMs: Long): Boolean =
        !isExitLocked(nowMs, exitAfterMs)

    /**
     * @return l'instant mural où la sortie redevient possible, ou 0 si aucun délai.
     */
    fun scheduleExitAfter(nowMs: Long, zenEndMs: Long, delayMs: Long): Long = when {
        delayMs == 0L -> 0L
        delayMs == END_OF_ZEN -> zenEndMs
        else -> minOf(nowMs + delayMs, zenEndMs)
    }
}
