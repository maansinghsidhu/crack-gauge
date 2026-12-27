package com.northfield.crackgauge.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StructuralTriageEngineTest {
    @Test
    fun hairlineDryVerticalShrinkageIsCosmeticMonitor() {
        val assessment = StructuralTriageEngine.assess(
            CrackMeasurementInput(
                widthMm = 0.3,
                shearAngleDeg = 90,
                orientation = CrackOrientation.VERTICAL_SHRINKAGE,
                substrate = SubstrateType.DRYWALL_TAPE,
                stainSignature = StainSignature.NONE_DRY,
            ),
        )
        assertEquals(CrackWidthBand.HAIRLINE_LT_0_5, assessment.widthBand)
        assertEquals(TriageTier.COSMETIC_MONITOR, assessment.tier)
        assertTrue(assessment.riskScore < 25)
    }

    @Test
    fun horizontalShearOnCmuBlockEscalatesToUrgentEngineer() {
        val assessment = StructuralTriageEngine.assess(
            CrackMeasurementInput(
                widthMm = 2.4,
                shearAngleDeg = 0,
                orientation = CrackOrientation.HORIZONTAL_SHEAR,
                substrate = SubstrateType.CMU_BLOCK,
                stainSignature = StainSignature.CRYSTALLINE_EFFLORESCENCE,
                differentialOffsetMm = 2.5,
                activeMoistureBeading = true,
            ),
        )
        assertEquals(TriageTier.URGENT_ENGINEER, assessment.tier)
        assertTrue(assessment.riskScore >= 80)
    }

    @Test
    fun plumbingTidelineIncreasesRiskOverDryBaseline() {
        val dry = StructuralTriageEngine.assess(
            CrackMeasurementInput(
                widthMm = 0.8,
                shearAngleDeg = 90,
                orientation = CrackOrientation.VERTICAL_SHRINKAGE,
                substrate = SubstrateType.POURED_CONCRETE,
                stainSignature = StainSignature.NONE_DRY,
            ),
        )
        val leak = StructuralTriageEngine.assess(
            CrackMeasurementInput(
                widthMm = 0.8,
                shearAngleDeg = 90,
                orientation = CrackOrientation.VERTICAL_SHRINKAGE,
                substrate = SubstrateType.POURED_CONCRETE,
                stainSignature = StainSignature.PLUMBING_TIDELINE,
            ),
        )
        assertTrue(leak.riskScore > dry.riskScore)
        assertTrue(leak.recommendedAction.contains("plumbing", ignoreCase = true))
    }

    @Test
    fun compareGrowthDetectsAcceleratingWidening() {
        val growth = StructuralTriageEngine.compareGrowth(
            baselineWidthMm = 1.2,
            baselineEpochMs = 0L,
            followUpWidthMm = 2.0,
            followUpEpochMs = 30L * 86_400_000L,
        )
        assertTrue(growth.isAccelerating)
        assertEquals(0.8, growth.deltaMm, 0.01)

        val stable = StructuralTriageEngine.compareGrowth(
            baselineWidthMm = 1.2,
            baselineEpochMs = 0L,
            followUpWidthMm = 1.2,
            followUpEpochMs = 30L * 86_400_000L,
        )
        assertFalse(stable.isAccelerating)
    }
}
