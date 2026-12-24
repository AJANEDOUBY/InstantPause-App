package com.instantpause.app.system

import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.PhoneAccount
import android.util.Log
import com.instantpause.app.domain.model.BlockStatus
import com.instantpause.app.domain.phone.PhoneNumberAnalyzer
import com.instantpause.app.domain.protection.ProtectionWindow
import com.instantpause.app.domain.repository.BlockedLogRepository
import com.instantpause.app.domain.usecase.AllowReason
import com.instantpause.app.domain.usecase.CallDecision
import com.instantpause.app.domain.usecase.IncomingCallPolicy
import com.instantpause.app.domain.usecase.ShouldBlockCallUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

/**
 * Filtre les appels **entrants** pendant le mode Zen (1.9.0 Beta, stratégie C).
 *
 * Ce service n'est lié par Telecom que si l'utilisateur a désigné Instant Pause
 * comme application de filtrage (`ROLE_CALL_SCREENING`, voir [CallScreeningRole]).
 *
 * Règles :
 *  - urgences : court-circuitées avant toute I/O ([PhoneNumberAnalyzer.isEmergency]) ;
 *  - hors Zen : tout passe — le filtrage n'est pas un filtre global ;
 *  - pendant le Zen : seuls les 3 contacts de confiance (comparaison E.164 via
 *    [ShouldBlockCallUseCase]) et les urgences sonnent, les autres sont rejetés ;
 *  - numéro inconnu, erreur, timeout ou destruction du service : **fail-open**,
 *    l'appel sonne normalement ;
 *  - une seule réponse à Telecom par appel, garantie par [AtomicBoolean].
 *
 * Aucune lecture du journal d'appels et aucun accès réseau : la décision réutilise
 * exactement le cas d'usage des appels sortants.
 *
 * Limite imposée par Android : seuls les numéros **absents des contacts** sont soumis
 * à `onScreenCall`, sauf si l'application détient `READ_CONTACTS`. Depuis la 1.9.0,
 * cette permission facultative est demandée uniquement à l'activation de la carte
 * entrants : si elle est accordée, les appels des contacts enregistrés sont filtrés
 * comme les autres ; sans elle, ils restent fail-open et sonnent toujours. Les
 * présentations restreinte/inconnue/indisponible ne sont pas transmises au service
 * et restent fail-open, jamais rejetées.
 */
@AndroidEntryPoint
class ZenCallScreeningService : CallScreeningService() {

    @Inject lateinit var shouldBlock: ShouldBlockCallUseCase
    @Inject lateinit var normalizer: PhoneNumberAnalyzer
    @Inject lateinit var logs: BlockedLogRepository
    @Inject lateinit var protection: ProtectionWindow

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pendingResponses = ConcurrentHashMap.newKeySet<AtomicBoolean>()

    override fun onDestroy() {
        // Fail-open final : si le service meurt avant d'avoir répondu, on laisse sonner.
        // On ne peut plus appeler respondToCall sans le détail de l'appel, mais Telecom
        // considère l'absence de réponse comme un appel non filtré.
        pendingResponses.clear()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onScreenCall(details: Call.Details) {
        val responded = AtomicBoolean(false)
        pendingResponses += responded

        try {
            // Telecom appelle aussi ce service pour les appels sortants (identification
            // de l'appelant) ; respondToCall y est ignoré. On ne filtre que l'entrant.
            if (details.callDirection != Call.Details.DIRECTION_INCOMING) {
                allow(details, responded)
                return
            }

            val handle = details.handle
            if (handle == null || handle.scheme != PhoneAccount.SCHEME_TEL) {
                allow(details, responded)
                return
            }

            val rawNumber = handle.schemeSpecificPart.orEmpty()
            val regions = normalizer.resolveRegions(details.accountHandle)

            // Urgences : jamais rejetées, même pendant le Zen.
            if (normalizer.isEmergency(rawNumber, regions)) {
                allow(details, responded)
                return
            }

            // Décision asynchrone : on rend immédiatement le thread Telecom.
            serviceScope.launch {
                try {
                    val decision = withTimeoutOrNull(DECISION_TIMEOUT_MS) {
                        shouldBlock(rawNumber, regions)
                    } ?: CallDecision.Allow(AllowReason.FAIL_OPEN, null)

                    if (IncomingCallPolicy.shouldReject(decision, protection.zenScope())) {
                        reject(details, responded)
                    } else {
                        allow(details, responded)
                    }
                } finally {
                    pendingResponses -= responded
                }
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Erreur inattendue, appel entrant laissé passer", t)
            allow(details, responded)
        }
    }

    private fun allow(details: Call.Details, responded: AtomicBoolean) {
        if (!responded.compareAndSet(false, true)) return
        pendingResponses -= responded
        runCatching {
            respondToCall(details, CallScreeningService.CallResponse.Builder().build())
        }.onFailure { Log.e(TAG, "Réponse d'autorisation impossible", it) }
    }

    private suspend fun reject(details: Call.Details, responded: AtomicBoolean) {
        if (!responded.compareAndSet(false, true)) return
        pendingResponses -= responded

        // Journaliser AVANT la réponse : Telecom peut délier le service juste après.
        val number = details.handle?.schemeSpecificPart.orEmpty()
        runCatching { logs.log(number, BlockStatus.BLOCKED) }
            .onFailure { Log.w(TAG, "Échec journalisation blocage entrant", it) }

        runCatching {
            respondToCall(
                details,
                CallScreeningService.CallResponse.Builder()
                    .setDisallowCall(true)
                    .setRejectCall(true)
                    .build()
            )
        }.onFailure { Log.e(TAG, "Réponse de rejet impossible, appel laissé passer", it) }
    }

    private companion object {
        const val TAG = "ZenCallScreening"
        const val DECISION_TIMEOUT_MS = 2_000L
    }
}
