package com.instantpause.app.ui.schedule

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.core.content.ContextCompat
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.instantpause.app.R
import com.instantpause.app.domain.model.Schedule
import com.instantpause.app.domain.protection.ZenExitPolicy
import com.instantpause.app.domain.protection.ZenScope
import com.instantpause.app.system.CallScreeningRole
import com.instantpause.app.ui.security.SecurityViewModel
import com.instantpause.app.ui.security.UnlockDialog
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel = hiltViewModel(),
    securityViewModel: SecurityViewModel = hiltViewModel()
) {
    val schedules by viewModel.schedules.collectAsStateWithLifecycle()
    val emergencyUntil by viewModel.emergencyUntil.collectAsStateWithLifecycle()
    val zenExitAfter by viewModel.zenExitAfter.collectAsStateWithLifecycle()
    val zenScope by viewModel.zenScope.collectAsStateWithLifecycle()
    // Même préférence que l'interrupteur de l'onglet Sécurité : un seul propriétaire
    // du filtre « Ne pas déranger », mais contrôlable aussi depuis la carte Zen.
    val dndEnabled by securityViewModel.dndEnabled.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var roleHeld by remember { mutableStateOf(CallScreeningRole.isHeld(context)) }
    val roleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { roleHeld = CallScreeningRole.isHeld(context) }
    // Sans READ_CONTACTS, Android ne transmet pas au service de filtrage les appels
    // dont le numero est deja dans le carnet. Demande explicite, jamais au lancement.
    var contactsGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val contactsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> contactsGranted = granted }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showAddDialog by remember { mutableStateOf(false) }
    // Durée choisie, en attente du dialogue de délai de sortie (null = fermé).
    var pendingZenDuration by remember { mutableStateOf<Long?>(null) }

    // Le mode Zen expire tout seul : on rafraîchit l'état sans attendre une action.
    LaunchedEffect(Unit) {
        viewModel.requestDndSync()
        while (true) {
            delay(15_000)
            nowMs = System.currentTimeMillis()
            roleHeld = CallScreeningRole.isHeld(context)
            viewModel.requestDndSync()
        }
    }

    // Action retenue tant que le code n'est pas saisi.
    var gatedAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var gatedReason by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    /**
     * N'exige le code que pour les actions qui **affaiblissent** la protection :
     * couper une plage, la supprimer. Ajouter une plage ou activer le Zen reste
     * toujours possible, même verrouillé.
     */
    fun guard(reason: String, action: () -> Unit) {
        scope.launch {
            if (securityViewModel.requiresCode()) {
                gatedReason = reason
                gatedAction = action
            } else {
                action()
            }
        }
    }

    // Vérifie si au moins une plage est active MAINTENANT, ou si le Zen court encore
    val zenActive = emergencyUntil > nowMs
    val exitLocked = ZenExitPolicy.isExitLocked(nowMs, zenExitAfter)
    // La carte entrante n'est verrouillée que si la portée choisie la couvre.
    val incomingLocked = exitLocked && zenScope.includesIncoming()
    val exitAtLabel = if (exitLocked) {
        stringResource(R.string.zen_exit_locked, formatClock(zenExitAfter))
    } else {
        ""
    }

    // Les deux cartes (sortant / entrant) partagent la même periode Zen : une seule
    // echeance, un seul proprietaire du filtre « Ne pas deranger ».
    val activateZen: (Long) -> Unit = { durationMs ->
        val now = System.currentTimeMillis()
        val shortens = ScheduleViewModel.shortensCurrentZen(now, emergencyUntil, durationMs)
        // Pendant le délai, un raccourcissement est refusé avant même la demande de
        // code : inutile de faire saisir le code puis ouvrir un dialogue pour rien.
        if (!shortens || ZenExitPolicy.canProposeShortening(now, zenExitAfter)) {
            // Le dialogue s'ouvre sur les deux cartes ; le délai choisi est partagé.
            val openDialog = { pendingZenDuration = durationMs }
            if (shortens) {
                guard(
                    resources.getString(
                        R.string.zen_shorten_reason,
                        formatClock(now + durationMs),
                        formatClock(emergencyUntil)
                    )
                ) { openDialog() }
            } else {
                openDialog()
            }
        }
    }
    val cancelZen: () -> Unit = {
        guard(resources.getString(R.string.zen_cancel_reason)) {
            viewModel.cancelZenMode()
        }
    }

    val isCurrentlyProtected = zenActive || schedules.any {
        it.isActive && it.isActiveAt(ZonedDateTime.now())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.action_add_schedule))
            }
        }
    ) { padding ->
        // Une seule LazyColumn pour tout l'écran : les bandeaux d'aide, le mode Zen
        // et les plages défilent ensemble. Avant, la liste était coincée sous les
        // bandeaux : sur une tablette en paysage, elle se retrouvait avec une
        // hauteur nulle et les plages semblaient ne pas avoir été créées.
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                StatusBanner(
                    isProtected = isCurrentlyProtected,
                    zenActive = zenActive,
                    zenUntil = emergencyUntil
                )
            }

            // 1. Mode Zen : je n'appelle pas.
            item {
                ZenModeCard(
                    zenUntil = if (zenActive) emergencyUntil else 0L,
                    onActivate = activateZen,
                    onCancel = cancelZen,
                    exitLocked = exitLocked,
                    exitAtLabel = exitAtLabel
                )
            }

            // 2. Mode entrant : je ne recois que mes contacts autorises.
            item {
                IncomingSilenceCard(
                    onActivate = activateZen,
                    exitLocked = incomingLocked,
                    exitAtLabel = if (incomingLocked) exitAtLabel else "",
                    dndEnabled = dndEnabled,
                    onDndToggle = { enabled ->
                        // Un seul geste pour éteindre cette carte : le Zen partagé ET
                        // l'option DND. Le code reste exigé (action qui affaiblit).
                        if (!enabled && zenActive) {
                            guard(resources.getString(R.string.zen_cancel_reason)) {
                                viewModel.stopIncomingSilence()
                            }
                        } else {
                            securityViewModel.setDndEnabled(enabled)
                        }
                    },
                    screeningRoleHeld = roleHeld,
                    contactsGranted = contactsGranted,
                    onRequestContacts = {
                        contactsLauncher.launch(Manifest.permission.READ_CONTACTS)
                    },
                    onEnableScreening = {
                        CallScreeningRole.requestIntent(context)?.let { roleLauncher.launch(it) }
                    },
                    onPrioritySettings = {
                        val opened = runCatching {
                            context.startActivity(Intent(Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS))
                        }.isSuccess
                        if (!opened) {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                                )
                            }
                        }
                    }
                )
            }

            if (schedules.isEmpty()) {
                item {
                    EmptyState()
                }
            } else {
                items(schedules, key = { it.id }) { schedule ->
                    ScheduleCard(
                        schedule = schedule,
                        onToggle = {
                            if (schedule.isActive) {
                                guard(
                                    resources.getString(
                                        R.string.schedule_disable_reason,
                                        schedule.start.toString(),
                                        schedule.end.toString()
                                    )
                                ) { viewModel.toggleActive(schedule) }
                            } else {
                                // Réactiver renforce la protection : jamais gated.
                                viewModel.toggleActive(schedule)
                            }
                        },
                        onDelete = {
                            guard(
                                resources.getString(
                                    R.string.schedule_delete_reason,
                                    schedule.start.toString(),
                                    schedule.end.toString()
                                )
                            ) { viewModel.delete(schedule) }
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddScheduleDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { start, end, daysMask ->
                viewModel.addSchedule(start, end, daysMask)
                showAddDialog = false
            }
        )
    }

    pendingZenDuration?.let { durationMs ->
        ZenExitDelayDialog(
            durationMs = durationMs,
            onDismiss = { pendingZenDuration = null },
            onConfirm = { delayMs, scope ->
                viewModel.activateZenMode(durationMs, delayMs, scope)
                pendingZenDuration = null
            }
        )
    }

    gatedAction?.let { action ->
        UnlockDialog(
            vm = securityViewModel,
            message = gatedReason,
            onDismiss = { gatedAction = null },
            onSuccess = { action() }
        )
    }
}

/**
 * Choix du délai de sortie au moment où l'utilisateur appuie sur une durée.
 * 30 min est présélectionné ; « Tout de suite » reste le désengagement explicite.
 */
@Composable
private fun ZenExitDelayDialog(
    durationMs: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long, ZenScope) -> Unit
) {
    var selectedDelay by remember { mutableStateOf(ZenExitPolicy.DEFAULT_DELAY_MS) }
    var selectedScope by remember { mutableStateOf(ZenScope.OUTGOING) }
    val delayOptions = listOf(
        0L to stringResource(R.string.zen_exit_immediate),
        ZenExitPolicy.DEFAULT_DELAY_MS to stringResource(R.string.zen_exit_30m),
        2 * 60 * 60 * 1000L to stringResource(R.string.zen_exit_2h),
        ZenExitPolicy.END_OF_ZEN to stringResource(R.string.zen_exit_at_end)
    )
    val scopeOptions = listOf(
        ZenScope.OUTGOING to stringResource(R.string.zen_scope_outgoing),
        ZenScope.INCOMING to stringResource(R.string.zen_scope_incoming),
        ZenScope.BOTH to stringResource(R.string.zen_scope_both)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.zen_exit_title)) },
        text = {
            Column {
                delayOptions.forEach { (delayMs, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedDelay == delayMs,
                            onClick = { selectedDelay = delayMs }
                        )
                        Text(label)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.zen_scope_title),
                    fontWeight = FontWeight.Bold
                )
                scopeOptions.forEach { (scope, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedScope == scope,
                            onClick = { selectedScope = scope }
                        )
                        Text(label)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.zen_exit_hint),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedDelay, selectedScope) }) {
                Text(stringResource(R.string.zen_exit_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun StatusBanner(
    isProtected: Boolean,
    zenActive: Boolean = false,
    zenUntil: Long = 0L
) {
    val bgColor = if (isProtected) Color(0xFF10B981) else Color(0xFFF59E0B)
    val text = when {
        zenActive && zenUntil > 0L ->
            stringResource(R.string.status_zen_until, formatClock(zenUntil))
        zenActive -> stringResource(R.string.status_zen)
        isProtected -> stringResource(R.string.status_active)
        else -> stringResource(R.string.status_inactive)
    }
    val icon = if (isProtected) Icons.Default.CheckCircle else Icons.Default.Warning

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor.copy(alpha = 0.15f))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = bgColor)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
private fun ZenModeCard(
    zenUntil: Long,
    onActivate: (Long) -> Unit,
    onCancel: () -> Unit,
    exitLocked: Boolean,
    exitAtLabel: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.SelfImprovement,
                    contentDescription = stringResource(R.string.zen_card_desc),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.zen_outgoing_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (zenUntil > 0L) {
                            stringResource(R.string.zen_running_help, formatClock(zenUntil))
                        } else {
                            stringResource(R.string.zen_outgoing_subtitle)
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScheduleViewModel.ZEN_PRESETS.forEach { (labelRes, durationMs) ->
                    FilterChip(
                        selected = false,
                        onClick = { onActivate(durationMs) },
                        label = { Text(stringResource(labelRes)) }
                    )
                }
            }

            if (exitLocked) {
                Spacer(Modifier.height(8.dp))
                Text(text = exitAtLabel, style = MaterialTheme.typography.bodySmall)
            }

            if (zenUntil > 0L) {
                TextButton(
                    onClick = onCancel,
                    enabled = !exitLocked,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(stringResource(R.string.action_stop_zen))
                }
            }
        }
    }
}

/**
 * Deuxieme mode, distinct du Zen sortant : l'utilisateur decide de ne plus recevoir
 * que ses contacts autorises. La duree est la meme periode Zen (une seule echeance,
 * un seul proprietaire du filtre DND) ; seule l'intention utilisateur est differente.
 */
@Composable
private fun IncomingSilenceCard(
    onActivate: (Long) -> Unit,
    exitLocked: Boolean,
    exitAtLabel: String,
    dndEnabled: Boolean,
    onDndToggle: (Boolean) -> Unit,
    screeningRoleHeld: Boolean,
    contactsGranted: Boolean,
    onRequestContacts: () -> Unit,
    onEnableScreening: () -> Unit,
    onPrioritySettings: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Block,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.zen_incoming_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.zen_dnd_subtitle),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(
                    checked = dndEnabled,
                    onCheckedChange = onDndToggle,
                    enabled = !exitLocked
                )
            }

            if (exitLocked) {
                Spacer(Modifier.height(8.dp))
                Text(text = exitAtLabel, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.zen_help),
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScheduleViewModel.ZEN_PRESETS.forEach { (labelRes, durationMs) ->
                    FilterChip(
                        selected = false,
                        onClick = { onActivate(durationMs) },
                        label = { Text(stringResource(labelRes)) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            if (!screeningRoleHeld) {
                Text(
                    text = stringResource(R.string.zen_screening_explain),
                    style = MaterialTheme.typography.bodySmall
                )
                TextButton(onClick = onEnableScreening) {
                    Text(stringResource(R.string.zen_screening_activate))
                }
            } else {
                Text(
                    text = stringResource(R.string.zen_screening_active),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
                if (!contactsGranted) {
                    Text(
                        text = stringResource(R.string.zen_contacts_explain),
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(onClick = onRequestContacts) {
                        Text(stringResource(R.string.zen_contacts_allow))
                    }
                }
            }
            TextButton(onClick = onPrioritySettings) {
                Text(stringResource(R.string.dnd_priority_link))
            }
        }
    }
}

private fun formatClock(epochMs: Long): String =
    Instant.ofEpochMilli(epochMs)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
        .format(DateTimeFormatter.ofPattern("HH:mm"))

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.NightsStay,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.empty_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ScheduleCard(
    schedule: Schedule,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val timeRange = remember(schedule.start, schedule.end) {
        "${schedule.start.format(timeFormatter)} – ${schedule.end.format(timeFormatter)}"
    }
    val daysText = formatDays(schedule.daysMask)

    // Choisir l'icône selon l'heure
    val isNight = schedule.start.hour >= 20 || schedule.start.hour < 6
    val icon = if (isNight) Icons.Default.NightsStay else Icons.Default.WbSunny
    val iconColor = if (schedule.isActive) MaterialTheme.colorScheme.primary else Color.Gray

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (schedule.isActive) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = timeRange,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = daysText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = schedule.isActive,
                onCheckedChange = { onToggle() }
            )
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.action_delete),
                    tint = Color.Gray
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddScheduleDialog(
    onDismiss: () -> Unit,
    onConfirm: (LocalTime, LocalTime, Int) -> Unit
) {
    val startState = rememberTimePickerState(initialHour = 22, initialMinute = 0, is24Hour = true)
    val endState = rememberTimePickerState(initialHour = 7, initialMinute = 0, is24Hour = true)
    var daysMask by remember { mutableIntStateOf(Schedule.ALL_DAYS) }

    val startTime = LocalTime.of(startState.hour, startState.minute)
    val endTime = LocalTime.of(endState.hour, endState.minute)
    val crossesMidnight = endTime < startTime

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_new_schedule)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(stringResource(R.string.label_start), style = MaterialTheme.typography.labelLarge)
                TimeInput(state = startState)
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.label_end), style = MaterialTheme.typography.labelLarge)
                TimeInput(state = endState)
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.label_days), style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                DayChips(mask = daysMask, onMaskChange = { daysMask = it })
                Spacer(Modifier.height(16.dp))
                Text(
                    text = if (crossesMidnight) {
                        stringResource(R.string.schedule_crosses_midnight)
                    } else {
                        stringResource(R.string.schedule_same_day)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(startTime, endTime, daysMask) },
                enabled = daysMask != 0 && startTime != endTime
            ) { Text(stringResource(R.string.action_add)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayChips(mask: Int, onMaskChange: (Int) -> Unit) {
    val days = stringArrayResource(R.array.days_short)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        days.forEachIndexed { index, label ->
            val bit = 1 shl index
            val selected = (mask and bit) != 0
            FilterChip(
                selected = selected,
                onClick = {
                    val newMask = if (selected) mask and bit.inv() else mask or bit
                    onMaskChange(newMask)
                },
                label = { Text(label) }
            )
        }
    }
}

@Composable
private fun formatDays(mask: Int): String {
    val days = stringArrayResource(R.array.days_short)
    if (mask == 0) return stringResource(R.string.days_none)
    if (mask == Schedule.ALL_DAYS) return stringResource(R.string.days_every)
    if (mask == 0b0011111) return stringResource(R.string.days_weekdays)
    if (mask == 0b1100000) return stringResource(R.string.days_weekend)
    return days.filterIndexed { i, _ -> (mask and (1 shl i)) != 0 }.joinToString(", ")
}