package com.instantpause.app.system

import android.content.Context
import com.instantpause.app.di.DndEntryPoint
import dagger.hilt.android.EntryPointAccessors

/**
 * Recale le filtre « Ne pas déranger » depuis un `BroadcastReceiver`.
 *
 * Les récepteurs ne sont pas injectés par Hilt : on passe par [DndEntryPoint].
 * Important : l'appel doit se faire **dans le scope `goAsync()`** du récepteur appelant,
 * sinon le système peut tuer le process dès `onReceive` terminé, avant la restauration
 * du filtre — c'est ce qui laissait le téléphone silencieux après une mise à jour ou
 * un redémarrage pendant une plage terminée.
 */
internal object DndRestore {

    suspend fun syncNow(context: Context) {
        runCatching {
            EntryPointAccessors
                .fromApplication(context.applicationContext, DndEntryPoint::class.java)
                .dndController()
                .sync()
        }
    }
}
