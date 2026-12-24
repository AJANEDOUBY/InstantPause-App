package com.instantpause.app.ui.main

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Le bandeau « alarmes exactes » ne doit apparaître que sur Android 12+, quand
 * l'option Silence pendant la pause est active et que l'autorisation manque.
 */
class ExactAlarmNoticeTest {

    @Test
    fun `avant Android 12 aucune alarme exacte n est requise`() {
        assertFalse(
            shouldShowExactAlarmBanner(
                androidApi = 30,
                dndEnabled = true,
                canScheduleExactAlarms = false
            )
        )
    }

    @Test
    fun `Android 14 installation neuve avec silence actif affiche le bandeau`() {
        assertTrue(
            shouldShowExactAlarmBanner(
                androidApi = 34,
                dndEnabled = true,
                canScheduleExactAlarms = false
            )
        )
    }

    @Test
    fun `sans silence pendant la pause, aucune alarme a corriger`() {
        assertFalse(
            shouldShowExactAlarmBanner(
                androidApi = 34,
                dndEnabled = false,
                canScheduleExactAlarms = false
            )
        )
    }

    @Test
    fun `autorisation accordee, le bandeau disparait`() {
        assertFalse(
            shouldShowExactAlarmBanner(
                androidApi = 34,
                dndEnabled = true,
                canScheduleExactAlarms = true
            )
        )
    }
}
