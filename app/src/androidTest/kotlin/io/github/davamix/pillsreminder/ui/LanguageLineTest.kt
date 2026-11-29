package io.github.davamix.pillsreminder.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.davamix.pillsreminder.R
import io.github.davamix.pillsreminder.check.ChannelState
import io.github.davamix.pillsreminder.check.CheckRecord
import io.github.davamix.pillsreminder.check.DeviceChecks
import io.github.davamix.pillsreminder.check.reminderCheck
import io.github.davamix.pillsreminder.ui.settings.SETTINGS_LIST_TAG
import io.github.davamix.pillsreminder.ui.settings.SettingsContent
import io.github.davamix.pillsreminder.ui.settings.SettingsState
import io.github.davamix.pillsreminder.ui.theme.PillsReminderTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The Language line in Settings (NF-12, P9 SPEC §4.3.8): after the reminder check, its button asks to open Android's
 * language setting for the app. `SettingsContent` alone, with a counter for the button: nothing is opened.
 */
@RunWith(AndroidJUnit4::class)
class LanguageLineTest {
    @get:Rule
    val compose = createComposeRule()

    private var opened = 0

    /** Everything set, on stock Android: the check's three lines, short enough to show with the Language line. */
    private val allSet =
        DeviceChecks(notificationsAllowed = true, channel = ChannelState.ON, exactAlarms = true, batteryOptimised = false, hyperOs = false)

    private fun show(checks: DeviceChecks) {
        val state = SettingsState(reminderCheck(checks, CheckRecord(firstLaunchDone = true)))
        compose.setContent {
            PillsReminderTheme {
                SettingsContent(
                    state = state,
                    onBack = {},
                    onOpen = {},
                    onConfirm = { _, _ -> },
                    onProblemShown = {},
                    onOpenLanguage = { opened++ },
                )
            }
        }
    }

    private fun button() = compose.onNode(hasText(text(R.string.settings_language_choose)) and hasClickAction())

    @Test
    fun `the Language line follows the check with its heading text and button`() {
        show(allSet)
        compose.onNodeWithTag(SETTINGS_LIST_TAG).performScrollToKey("language")

        compose.onNodeWithText(text(R.string.settings_language_heading)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.settings_language_text)).assertIsDisplayed()
        button().assertIsDisplayed()
        val lastLine = compose.onNodeWithText(text(R.string.settings_battery)).fetchSemanticsNode().boundsInRoot
        val heading = compose.onNodeWithText(text(R.string.settings_language_heading)).fetchSemanticsNode().boundsInRoot
        assertTrue("The Language heading at ${heading.top} is below the battery line at ${lastLine.bottom}", heading.top >= lastLine.bottom)
    }

    @Test
    fun `the Language line also follows the HyperOS steps`() {
        show(allSet.copy(hyperOs = true))
        compose.onNodeWithTag(SETTINGS_LIST_TAG).performScrollToKey("language")

        compose.onNodeWithText(text(R.string.settings_language_heading)).assertIsDisplayed()
        button().assertIsDisplayed()
    }

    @Test
    fun `the Language button takes touches over 48 dp and asks once per tap`() {
        show(allSet)
        compose.onNodeWithTag(SETTINGS_LIST_TAG).performScrollToKey("language")

        button().assertTouchHeightIsAtLeast(48.dp).performClick()
        compose.waitForIdle()

        assertEquals(1, opened)
    }
}
