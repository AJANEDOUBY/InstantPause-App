package com.instantpause.app.domain.protection

/** Ce que le mode Zen protège pendant sa période (1.9.0 Beta). */
enum class ZenScope {
    OUTGOING,
    INCOMING,
    BOTH;

    fun includesOutgoing(): Boolean = this == OUTGOING || this == BOTH

    fun includesIncoming(): Boolean = this == INCOMING || this == BOTH

    /** Valeur écrite dans les préférences privées. */
    fun stored(): String = name.lowercase()

    companion object {
        /** Absence de clé ou valeur inconnue = comportement historique (les deux). */
        fun fromStored(value: String?): ZenScope = when (value?.lowercase()) {
            "outgoing" -> OUTGOING
            "incoming" -> INCOMING
            else -> BOTH
        }
    }
}
