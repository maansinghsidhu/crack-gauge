package com.northfield.crackgauge.data

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.northfield.crackgauge.data.ai.CrackAiTriageRepository
import com.northfield.crackgauge.data.billing.AppTier
import com.northfield.crackgauge.data.billing.PlayBillingEntitlementRepository
import com.northfield.crackgauge.data.preferences.AppPreferencesRepository
import com.northfield.crackgauge.domain.CrackMeasurementInput
import com.northfield.crackgauge.domain.CrackOrientation
import com.northfield.crackgauge.domain.StainSignature
import com.northfield.crackgauge.domain.SubstrateType
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class EntitlementAndAiFallbackTest {
    @Test
    fun aiRepositoryFallsBackDeterministicallyWhenOfflineOrUnprovisioned() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = CrackAiTriageRepository(app)
        val result = repo.analyzeCrack(
            input = CrackMeasurementInput(
                widthMm = 2.6,
                shearAngleDeg = 38,
                orientation = CrackOrientation.STAIR_STEP_MORTAR,
                substrate = SubstrateType.CMU_BLOCK,
                stainSignature = StainSignature.CRYSTALLINE_EFFLORESCENCE,
            ),
            roomName = "South Basement",
            photoPath = null,
        )
        assertFalse(result.isLiveGemini)
        assertTrue(result.riskFactors.isNotEmpty())
        assertTrue(result.buyerQuestions.isNotEmpty())
    }

    @Test
    fun debugProPreviewSwitchesTierCleanly() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val prefs = AppPreferencesRepository(app)
        val billing = PlayBillingEntitlementRepository(app, prefs)
        assertEquals(AppTier.FREE, billing.state.value.tier)

        billing.setDebugProPreview(true)
        assertEquals(AppTier.PRO, billing.state.value.tier)

        billing.setDebugProPreview(false)
        assertEquals(AppTier.FREE, billing.state.value.tier)
    }
}
