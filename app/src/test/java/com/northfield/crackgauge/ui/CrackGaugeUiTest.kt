package com.northfield.crackgauge.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.northfield.crackgauge.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CrackGaugeUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun offlineGaugeLogsDefectAndPreviewsCsvExport() {
        composeRule.onNodeWithTag("triage_tier_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("crack_card_canvas").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("gauge_preset_4_2").performScrollTo().performClick()
        composeRule.onNodeWithTag("gauge_save_defect_button").performScrollTo().performClick()

        composeRule.onNodeWithTag("nav_clipboard").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithTag("clipboard_list")
                    .performScrollToNode(hasTestTag("clipboard_defect_card_0"))
                composeRule.onNodeWithTag("clipboard_defect_card_0").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        composeRule.onNodeWithTag("clipboard_list")
            .performScrollToNode(hasTestTag("clipboard_export_csv_button"))
        composeRule.onNodeWithTag("clipboard_export_csv_button").performClick()
        composeRule.onNodeWithTag("clipboard_preview_dialog").assertIsDisplayed()
    }

    @Test
    fun proPreviewSwitchUnlocksProBadge() {
        composeRule.onNodeWithTag("nav_pro_sync").performClick()
        composeRule.onNodeWithTag("pro_preview_switch").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithTag("pro_status_badge").assertTextContains("PRO ACTIVE")
                true
            }.getOrDefault(false)
        }
    }
}
