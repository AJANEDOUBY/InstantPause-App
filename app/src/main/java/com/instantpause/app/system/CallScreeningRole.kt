package com.instantpause.app.system

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent

/**
 * Rôle `ROLE_CALL_SCREENING` (Android 10 / API 29+, notre minSdk).
 *
 * Ce n'est **pas** une permission que l'application s'accorde : l'utilisateur doit
 * désigner Instant Pause comme application de filtrage d'appels dans les réglages
 * Android. Tant que le rôle n'est pas détenu, [ZenCallScreeningService] n'est jamais
 * lié par Telecom et le silence repose sur le seul filtre DND (stratégie A).
 *
 * Conséquence à expliquer à l'utilisateur : détenir ce rôle **remplace** l'application
 * de filtrage actuelle (souvent l'application Téléphone / Google Phone).
 */
object CallScreeningRole {

    fun isHeld(context: Context): Boolean = runCatching {
        val manager = context.getSystemService(RoleManager::class.java) ?: return false
        manager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
    }.getOrDefault(false)

    fun requestIntent(context: Context): Intent? = runCatching {
        val manager = context.getSystemService(RoleManager::class.java) ?: return null
        manager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
    }.getOrNull()
}
