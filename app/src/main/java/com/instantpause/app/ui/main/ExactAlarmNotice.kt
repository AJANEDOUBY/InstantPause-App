package com.instantpause.app.ui.main

/**
 * Android 12 (API 31) introduit `SCHEDULE_EXACT_ALARM` puis le refuse par défaut
 * sur les installations neuves à partir d'Android 14. Le bandeau n'a de sens que
 * si l'option « Silence pendant la pause » est active : sans elle, aucune alarme
 * n'est programmée.
 */
internal const val EXACT_ALARM_MIN_API = 31

internal fun shouldShowExactAlarmBanner(
    androidApi: Int,
    dndEnabled: Boolean,
    canScheduleExactAlarms: Boolean
): Boolean = androidApi >= EXACT_ALARM_MIN_API &&
    dndEnabled &&
    !canScheduleExactAlarms
