package com.northfield.crackgauge.domain

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object StructuralTriageEngine {
    private const val DISCLAIMER =
        "Informational visual triage aligned with ASHI/ACI 224R guidelines; not a licensed PE inspection."

    fun classifyWidthBand(widthMm: Double): CrackWidthBand {
        val safeWidth = widthMm.coerceIn(0.0, 25.0)
        return when {
            safeWidth < 0.5 -> CrackWidthBand.HAIRLINE_LT_0_5
            safeWidth < 1.5 -> CrackWidthBand.FINE_0_5_TO_1_5
            safeWidth < 3.0 -> CrackWidthBand.MODERATE_1_5_TO_3_0
            safeWidth < 5.0 -> CrackWidthBand.WIDE_3_0_TO_5_0
            else -> CrackWidthBand.SEVERE_GT_5_0
        }
    }

    fun assess(input: CrackMeasurementInput): TriageAssessment {
        val safeWidth = input.widthMm.coerceIn(0.1, 25.0)
        val safeOffset = input.differentialOffsetMm.coerceIn(0.0, 25.0)
        val band = classifyWidthBand(safeWidth)
        val score = computeRiskScore(input, safeWidth, safeOffset, band)
        val tier = determineTier(input, safeWidth, safeOffset, band, score)

        return TriageAssessment(
            widthBand = band,
            tier = tier,
            riskScore = score,
            headline = buildHeadline(tier, band, input.orientation),
            likelyMechanism = buildMechanism(input),
            recommendedAction = buildAction(tier, input.stainSignature, input.activeMoistureBeading),
            buyerNegotiationQuestion = buildBuyerQuestion(tier, input),
            disclaimer = DISCLAIMER,
        )
    }

    fun compareGrowth(
        baselineWidthMm: Double,
        baselineEpochMs: Long,
        followUpWidthMm: Double,
        followUpEpochMs: Long,
    ): GrowthComparison {
        val delta = ((followUpWidthMm - baselineWidthMm) * 100.0).roundToInt() / 100.0
        val pct = if (baselineWidthMm > 0.0) {
            ((delta / baselineWidthMm) * 1000.0).roundToInt() / 10.0
        } else {
            0.0
        }
        val elapsedDays = max(1, ((followUpEpochMs - baselineEpochMs) / 86_400_000L).toInt())
        val accelerating = delta >= 0.5 || pct >= 25.0
        val summary = when {
            accelerating -> "Widened by +${formatMm(delta)} mm (${pct}%) over $elapsedDays days — active movement."
            delta > 0.1 -> "Minor widening (+${formatMm(delta)} mm) over $elapsedDays days; keep tell-tale gauge."
            delta < -0.1 -> "Narrowed by ${formatMm(abs(delta))} mm (likely seasonal thermal/moisture cycling)."
            else -> "Dimensionally stable over $elapsedDays days."
        }
        return GrowthComparison(
            deltaMm = delta,
            percentChange = pct,
            daysElapsed = elapsedDays,
            isAccelerating = accelerating,
            summary = summary,
        )
    }

    private fun computeRiskScore(
        input: CrackMeasurementInput,
        widthMm: Double,
        offsetMm: Double,
        band: CrackWidthBand,
    ): Int {
        var score = WIDTH_BAND_SCORES.getValue(band) +
            ORIENTATION_SCORES.getValue(input.orientation) +
            SUBSTRATE_SCORES.getValue(input.substrate) +
            STAIN_SCORES.getValue(input.stainSignature)

        score += when {
            offsetMm >= 3.0 -> 22
            offsetMm >= 1.0 -> 10
            else -> 0
        }
        if (input.activeMoistureBeading) score += 14
        if (widthMm > 8.0) score += 8
        return min(100, max(5, score))
    }

    private fun determineTier(
        input: CrackMeasurementInput,
        widthMm: Double,
        offsetMm: Double,
        band: CrackWidthBand,
        score: Int,
    ): TriageTier {
        val criticalShear = isCriticalHorizontalShear(input, widthMm, offsetMm)
        return when {
            score >= 82 || offsetMm >= 4.0 || criticalShear -> TriageTier.URGENT_ENGINEER
            isSpecialistTriggered(score, band, input.stainSignature) -> TriageTier.SPECIALIST_REVIEW
            isActiveMonitorTriggered(score, input) -> TriageTier.ACTIVE_MONITOR
            score >= 22 || input.stainSignature == StainSignature.CRYSTALLINE_EFFLORESCENCE ->
                TriageTier.PREVENTIVE_SEAL
            else -> TriageTier.COSMETIC_MONITOR
        }
    }

    private fun isCriticalHorizontalShear(
        input: CrackMeasurementInput,
        widthMm: Double,
        offsetMm: Double,
    ): Boolean {
        val structuralMasonry = input.substrate == SubstrateType.CMU_BLOCK ||
            input.substrate == SubstrateType.POURED_CONCRETE
        return input.orientation == CrackOrientation.HORIZONTAL_SHEAR &&
            (widthMm >= 1.5 || offsetMm >= 2.0) &&
            structuralMasonry
    }

    private fun isSpecialistTriggered(
        score: Int,
        band: CrackWidthBand,
        stain: StainSignature,
    ): Boolean = score >= 60 ||
        band == CrackWidthBand.WIDE_3_0_TO_5_0 ||
        stain == StainSignature.RUST_REBAR_SPALLING

    private fun isActiveMonitorTriggered(
        score: Int,
        input: CrackMeasurementInput,
    ): Boolean = score >= 38 ||
        input.activeMoistureBeading ||
        input.stainSignature == StainSignature.PLUMBING_TIDELINE

    private val WIDTH_BAND_SCORES = mapOf(
        CrackWidthBand.HAIRLINE_LT_0_5 to 10,
        CrackWidthBand.FINE_0_5_TO_1_5 to 24,
        CrackWidthBand.MODERATE_1_5_TO_3_0 to 46,
        CrackWidthBand.WIDE_3_0_TO_5_0 to 68,
        CrackWidthBand.SEVERE_GT_5_0 to 84,
    )

    private val ORIENTATION_SCORES = mapOf(
        CrackOrientation.HORIZONTAL_SHEAR to 24,
        CrackOrientation.STAIR_STEP_MORTAR to 18,
        CrackOrientation.DIAGONAL_SETTLEMENT to 14,
        CrackOrientation.VERTICAL_SHRINKAGE to 4,
        CrackOrientation.MAP_CRAZING to -6,
    )

    private val SUBSTRATE_SCORES = mapOf(
        SubstrateType.CMU_BLOCK to 8,
        SubstrateType.POURED_CONCRETE to 6,
        SubstrateType.BRICK_MASONRY to 5,
        SubstrateType.STUCCO_EXTERIOR to 2,
        SubstrateType.DRYWALL_TAPE to -4,
    )

    private val STAIN_SCORES = mapOf(
        StainSignature.NONE_DRY to 0,
        StainSignature.THERMAL_GHOSTING to 2,
        StainSignature.CRYSTALLINE_EFFLORESCENCE to 10,
        StainSignature.PLUMBING_TIDELINE to 16,
        StainSignature.RUST_REBAR_SPALLING to 20,
    )

    private fun buildHeadline(
        tier: TriageTier,
        band: CrackWidthBand,
        orientation: CrackOrientation,
    ): String {
        return "${tier.badgeTitle}: ${band.label} (${band.rangeLabel}) ${orientation.label}"
    }

    private fun buildMechanism(input: CrackMeasurementInput): String {
        val offsetText = if (input.differentialOffsetMm >= 0.5) {
            " Differential plane offset of ${formatMm(input.differentialOffsetMm)} mm indicates shear or bowing."
        } else {
            ""
        }
        return "${input.orientation.mechanismSummary} ${input.stainSignature.moistureHint}$offsetText"
    }

    private fun buildAction(
        tier: TriageTier,
        stain: StainSignature,
        activeMoisture: Boolean,
    ): String {
        val moistureNote = when {
            activeMoisture -> "Document active water path and verify exterior grading/downspouts immediately."
            stain == StainSignature.PLUMBING_TIDELINE ->
                "Isolate nearby plumbing lines, flashing, or roof penetrations with a pin moisture meter."
            stain == StainSignature.CRYSTALLINE_EFFLORESCENCE ->
                "Check gutter extensions, soil slope, and perimeter drain tile before interior sealing."
            else -> ""
        }

        val tierAction = when (tier) {
            TriageTier.COSMETIC_MONITOR ->
                "No structural repair indicated; photograph with ruler scale and re-check seasonally."
            TriageTier.PREVENTIVE_SEAL ->
                "Seal exterior entry points and redirect surface runoff at least 6 ft from foundation."
            TriageTier.ACTIVE_MONITOR ->
                "Install a dated crack monitor tell-tale gauge and log follow-up width in 30-90 days."
            TriageTier.SPECIALIST_REVIEW ->
                "Request a qualified foundation/waterproofing contractor inspection prior to closing."
            TriageTier.URGENT_ENGINEER ->
                "Refer to an independent licensed Structural Engineer (PE) for load & lateral wall evaluation."
        }

        return listOf(tierAction, moistureNote).filter { it.isNotBlank() }.joinToString(" ")
    }

    private fun buildBuyerQuestion(
        tier: TriageTier,
        input: CrackMeasurementInput,
    ): String {
        return when (tier) {
            TriageTier.URGENT_ENGINEER, TriageTier.SPECIALIST_REVIEW ->
                "Have any ${input.substrate.label.lowercase()} wall stabilization, carbon-fiber straps, " +
                    "or French drain repairs been permitted or warrantied here?"
            TriageTier.ACTIVE_MONITOR, TriageTier.PREVENTIVE_SEAL ->
                "When was exterior grading, gutter discharge, or crack injection last serviced in this room?"
            TriageTier.COSMETIC_MONITOR ->
                "Has this cosmetic ${input.orientation.label.lowercase()} seam been patched previously?"
        }
    }

    private fun formatMm(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return rounded.toString()
    }
}
