package com.instantpause.app.ui.main

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.instantpause.app.R
import com.instantpause.app.domain.security.AppLockManager
import com.instantpause.app.ui.logs.LogsScreen
import com.instantpause.app.ui.schedule.ScheduleScreen
import com.instantpause.app.ui.security.FullScreenIntentScreen
import com.instantpause.app.ui.security.HangupPermissionScreen
import com.instantpause.app.ui.security.SecurityScreen
import com.instantpause.app.ui.security.SecurityViewModel
import com.instantpause.app.ui.security.SetupScreen
import com.instantpause.app.ui.theme.CoolDownTheme
import com.instantpause.app.ui.whitelist.WhitelistScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private var hasOverlayPermission by mutableStateOf(false)
    private var batteryOptimized by mutableStateOf(false)
    private var canHangUp by mutableStateOf(false)
    private var hangupAsked by mutableStateOf(false)
    private var fullScreenIntentAllowed by mutableStateOf(true)
    private var exactAlarmAllowed by mutableStateOf(true)
    private var notificationsEnabled by mutableStateOf(true)

    private val roleRequestLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshRole()
    }

    private val notificationsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = granted && areNotificationsActive()
        if (!notificationsEnabled) {
            openNotificationSettings()
        }
    }

    /** Raccrocher un appel autorisé à la fin des 3 minutes (TelecomManager.endCall). */
    private val hangupPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        canHangUp = granted
        hangupAsked = true
        if (granted) viewModel.markHangupPromptDone()
    }

    /**
     * Android ne réaffiche plus la demande après deux refus : il faut passer par les
     * réglages. On ne le propose qu'après une première demande, sinon l'écran
     * afficherait « ouvrez les réglages » avant même d'avoir demandé.
     */
    private val hangupNeedsSettings: Boolean
        get() = hangupAsked && !canHangUp &&
                !shouldShowRequestPermissionRationale(Manifest.permission.ANSWER_PHONE_CALLS)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        batteryOptimized = isBatteryOptimized()
        refreshFullScreenIntent()
        refreshExactAlarmAccess()
        notificationsEnabled = areNotificationsActive()

        setContent {
            CoolDownTheme {
                val roleHeld by viewModel.roleHeld.collectAsStateWithLifecycle()
                val dndEnabled by viewModel.dndEnabled.collectAsStateWithLifecycle()
                val securityViewModel: SecurityViewModel = hiltViewModel()
                val lockState by securityViewModel.state.collectAsStateWithLifecycle()
                val fullScreenAcknowledged by
                    viewModel.fullScreenIntentDone.collectAsStateWithLifecycle()
                val hangupAcknowledged by
                    viewModel.hangupPromptDone.collectAsStateWithLifecycle()

                when (onboardingStage(
                    loading = lockState.status == AppLockManager.Status.LOADING,
                    hasCode = lockState.status != AppLockManager.Status.DISABLED,
                    roleHeld = roleHeld,
                    canHangUp = canHangUp,
                    hangupAcknowledged = hangupAcknowledged,
                    canUseFullScreenIntent = fullScreenIntentAllowed,
                    fullScreenAcknowledged = fullScreenAcknowledged
                )) {
                    // Chargement du verrou : ne pas afficher l'onboarding par erreur.
                    OnboardingStage.LOADING -> LoadingScreen()

                    // Aucun code : l'app ne va pas plus loin. Le verrou n'est pas une option.
                    OnboardingStage.SETUP_CODE -> SetupScreen(vm = securityViewModel)

                    // Raccrochage à 3 minutes : proposé une fois, non bloquant.
                    // Refusé, la protection fonctionne toujours (minuteur visible
                    // mais ligne non coupée) et l'onglet Sécurité permet d'y revenir.
                    OnboardingStage.HANGUP_PERMISSION -> HangupPermissionScreen(
                        needsSettings = hangupNeedsSettings,
                        onRequest = {
                            hangupPermissionLauncher.launch(
                                Manifest.permission.ANSWER_PHONE_CALLS
                            )
                        },
                        onOpenSettings = { openAppSettings() },
                        onSkip = { viewModel.markHangupPromptDone() }
                    )

                    OnboardingStage.ACTIVATE_ROLE -> RoleActivationScreen(
                        onActivateClick = {
                            viewModel.createRequestRoleIntent()?.let { intent ->
                                roleRequestLauncher.launch(intent)
                            }
                        }
                    )

                    // Plein écran : proposé une fois, non bloquant. Refusé, la pause
                    // reste accessible par la notification.
                    OnboardingStage.FULL_SCREEN_INTENT -> FullScreenIntentScreen(
                        onAllow = { openFullScreenIntentSettings() },
                        onSkip = { viewModel.markFullScreenIntentDone() }
                    )

                    OnboardingStage.MAIN -> MainScreen(
                        hasOverlayPermission = hasOverlayPermission,
                        batteryOptimized = batteryOptimized,
                        notificationsEnabled = notificationsEnabled,
                        showExactAlarmBanner = shouldShowExactAlarmBanner(
                            androidApi = Build.VERSION.SDK_INT,
                            dndEnabled = dndEnabled,
                            canScheduleExactAlarms = exactAlarmAllowed
                        ),
                        onRequestOverlayPermission = {
                            startActivity(
                                Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    "package:$packageName".toUri(),
                                )
                            )
                        },
                        onRequestBatteryExemption = { requestBatteryExemption() },
                        onRequestNotifications = { requestOrOpenNotifications() },
                        onRequestExactAlarm = { openExactAlarmSettings() }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshRole()
        hasOverlayPermission = Settings.canDrawOverlays(this)
        batteryOptimized = isBatteryOptimized()
        refreshExactAlarmAccess()
        notificationsEnabled = areNotificationsActive()
        canHangUp = checkSelfPermission(Manifest.permission.ANSWER_PHONE_CALLS) ==
                PackageManager.PERMISSION_GRANTED
        if (canHangUp) viewModel.markHangupPromptDone()
        refreshFullScreenIntent()
        viewModel.syncDnd()
    }

    private fun areNotificationsActive(): Boolean {
        val nm = getSystemService(NotificationManager::class.java) ?: return false
        val permissionOk = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        if (!permissionOk || !nm.areNotificationsEnabled()) return false

        val channel = nm.getNotificationChannel("cooldown_protection")
        return channel == null || channel.importance != NotificationManager.IMPORTANCE_NONE
    }

    private fun requestOrOpenNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationsPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openNotificationSettings()
        }
    }

    private fun openNotificationSettings() {
        val nm = getSystemService(NotificationManager::class.java)
        val channel = nm?.getNotificationChannel("cooldown_protection")
        val channelMuted = nm?.areNotificationsEnabled() == true &&
                channel?.importance == NotificationManager.IMPORTANCE_NONE

        val intent = if (channelMuted) {
            Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                putExtra(Settings.EXTRA_CHANNEL_ID, "cooldown_protection")
            }
        } else {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            }
        }
        runCatching { startActivity(intent) }.onFailure { openAppSettings() }
    }

    /**
     * Android 14+ restreint `USE_FULL_SCREEN_INTENT` : l'accord ne se lit que via
     * `NotificationManager.canUseFullScreenIntent()`. Avant Android 14, la permission
     * est normale et donc acquise à l'installation.
     */
    private fun refreshFullScreenIntent() {
        val allowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE ||
                getSystemService(NotificationManager::class.java)?.canUseFullScreenIntent() == true
        fullScreenIntentAllowed = allowed
        // Accordée (ou inutile car ancien Android) : l'étape ne doit plus se présenter.
        if (allowed) viewModel.markFullScreenIntentDone()
    }

    private fun openFullScreenIntentSettings() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return
        runCatching {
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                    "package:$packageName".toUri(),
                )
            )
        }.onFailure { openAppSettings() }
    }

    /**
     * Android 12+ (et par défaut Android 14+ sur une installation neuve) peut
     * refuser les alarmes exactes. L'option Silence pendant la pause a alors un
     * repli inexact : ce drapeau pilote le bandeau qui mène au réglage dédié.
     */
    private fun refreshExactAlarmAccess() {
        exactAlarmAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() == true
    }

    private fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        runCatching {
            startActivity(
                Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    "package:$packageName".toUri(),
                )
            )
        }.onFailure { openAppSettings() }
    }

    /** Vrai si l'app reste soumise à l'optimisation batterie du système. */
    private fun isBatteryOptimized(): Boolean {
        val pm = getSystemService(PowerManager::class.java) ?: return false
        return !pm.isIgnoringBatteryOptimizations(packageName)
    }

    /**
     * Réglages Android de l'app : seul recours quand une permission a été refusée
     * définitivement (Android ne réaffiche plus la demande).
     */
    private fun openAppSettings() {
        runCatching {
            startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    "package:$packageName".toUri(),
                )
            )
        }
    }

    private fun requestBatteryExemption() {
        // One UI n'expose aucun lien public vers l'écran « Batterie » d'une app :
        // c'est un fragment de com.android.settings/.SubSettings, activité non exportée.
        // L'extra :settings:show_fragment est ignoré par InstalledAppDetails, et
        // IGNORE_BATTERY_OPTIMIZATION_SETTINGS ouvre une liste globale de 31 apps.
        // On ouvre donc la fiche de l'app et le texte du bandeau donne le chemin exact
        // (« Allez dans Batterie > choisir Sans restriction ») pour ne rien laisser deviner.
        openAppSettings()
    }
}

@Composable
private fun LoadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun MainScreen(
    hasOverlayPermission: Boolean,
    batteryOptimized: Boolean,
    notificationsEnabled: Boolean,
    showExactAlarmBanner: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onRequestBatteryExemption: () -> Unit,
    onRequestNotifications: () -> Unit,
    onRequestExactAlarm: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        stringResource(R.string.tab_schedules) to Icons.Default.Schedule,
        stringResource(R.string.tab_contacts) to Icons.Default.Contacts,
        stringResource(R.string.tab_history) to Icons.Default.History,
        stringResource(R.string.tab_security) to Icons.Default.Lock
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, (label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Les bandeaux poussent le contenu vers le bas : aucun recouvrement.
            if (!hasOverlayPermission) {
                HelpBanner(onRequestPermission = onRequestOverlayPermission)
            }
            if (batteryOptimized) {
                BatteryBanner(onRequestExemption = onRequestBatteryExemption)
            }
            if (showExactAlarmBanner) {
                ExactAlarmBanner(onRequestExactAlarm = onRequestExactAlarm)
            }
            if (!notificationsEnabled) {
                NotificationBanner(onRequestNotifications = onRequestNotifications)
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    0 -> ScheduleScreen()
                    1 -> WhitelistScreen()
                    2 -> LogsScreen()
                    3 -> SecurityScreen()
                }
            }
        }
    }
}
