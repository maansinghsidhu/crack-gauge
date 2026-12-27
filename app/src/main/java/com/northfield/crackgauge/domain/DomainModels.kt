package com.northfield.crackgauge.domain

import kotlinx.serialization.Serializable

@Serializable
enum class CrackOrientation(
    val label: String,
    val defaultAngleDeg: Int,
    val mechanismSummary: String,
) {
    VERTICAL_SHRINKAGE(
        label = "Vertical Shrinkage",
        defaultAngleDeg = 90,
        mechanismSummary = "Common curing tension in poured slabs or foundation walls.",
    ),
    HORIZONTAL_SHEAR(
        label = "Horizontal Shear",
        defaultAngleDeg = 0,
        mechanismSummary = "Lateral soil, hydrostatic, or frost-heave pressure against wall.",
    ),
    DIAGONAL_SETTLEMENT(
        label = "45° Settlement",
        defaultAngleDeg = 45,
        mechanismSummary = "Differential footing movement or corner support drop.",
    ),
    STAIR_STEP_MORTAR(
        label = "Stair-Step Mortar",
        defaultAngleDeg = 38,
        mechanismSummary = "CMU block or brick mortar-joint shear following step geometry.",
    ),
    MAP_CRAZING(
        label = "Map / Crazing",
        defaultAngleDeg = 60,
        mechanismSummary = "Shallow surface drying network; typically non-structural.",
    ),
}

@Serializable
enum class CrackWidthBand(
    val label: String,
    val rangeLabel: String,
    val minMm: Double,
    val maxMm: Double,
) {
    HAIRLINE_LT_0_5(
        label = "Hairline",
        rangeLabel = "< 0.5 mm",
        minMm = 0.0,
        maxMm = 0.5,
    ),
    FINE_0_5_TO_1_5(
        label = "Fine",
        rangeLabel = "0.5 - 1.5 mm",
        minMm = 0.5,
        maxMm = 1.5,
    ),
    MODERATE_1_5_TO_3_0(
        label = "Moderate",
        rangeLabel = "1.5 - 3.0 mm",
        minMm = 1.5,
        maxMm = 3.0,
    ),
    WIDE_3_0_TO_5_0(
        label = "Wide",
        rangeLabel = "3.0 - 5.0 mm",
        minMm = 3.0,
        maxMm = 5.0,
    ),
    SEVERE_GT_5_0(
        label = "Severe",
        rangeLabel = "> 5.0 mm",
        minMm = 5.0,
        maxMm = 25.0,
    ),
}

@Serializable
enum class SubstrateType(
    val label: String,
    val structuralWeight: Int,
) {
    POURED_CONCRETE("Poured Concrete", 2),
    CMU_BLOCK("CMU Block", 3),
    BRICK_MASONRY("Brick Masonry", 2),
    DRYWALL_TAPE("Drywall / Tape Seam", 1),
    STUCCO_EXTERIOR("Exterior Stucco", 1),
}

@Serializable
enum class StainSignature(
    val label: String,
    val moistureHint: String,
) {
    NONE_DRY("Dry / No Staining", "No visible mineral salts or water halo observed."),
    CRYSTALLINE_EFFLORESCENCE(
        "Crystalline Efflorescence",
        "Chalky white salt deposits indicating vapor or seepage evaporating through masonry.",
    ),
    PLUMBING_TIDELINE(
        "Plumbing Tide-Line",
        "Sharp brown/amber ring edge typical of localized supply, drain, or roof leak.",
    ),
    THERMAL_GHOSTING(
        "Thermal Ghosting",
        "Cool-stud dust outline caused by insulation bridging rather than liquid water.",
    ),
    RUST_REBAR_SPALLING(
        "Rust / Rebar Spalling",
        "Orange-brown oxide stain indicating embedded steel corrosion inside concrete.",
    ),
}

@Serializable
enum class TriageTier(
    val badgeTitle: String,
    val shortCode: String,
) {
    COSMETIC_MONITOR("Cosmetic — Monitor", "TIER 1"),
    PREVENTIVE_SEAL("Preventive Seal & Drainage", "TIER 2"),
    ACTIVE_MONITOR("Active Tell-Tale Monitor", "TIER 3"),
    SPECIALIST_REVIEW("Foundation / Moisture Specialist", "TIER 4"),
    URGENT_ENGINEER("Urgent Structural Engineer (PE)", "TIER 5"),
}

@Serializable
data class CrackMeasurementInput(
    val widthMm: Double,
    val shearAngleDeg: Int,
    val orientation: CrackOrientation,
    val substrate: SubstrateType,
    val stainSignature: StainSignature,
    val differentialOffsetMm: Double = 0.0,
    val activeMoistureBeading: Boolean = false,
)

@Serializable
data class TriageAssessment(
    val widthBand: CrackWidthBand,
    val tier: TriageTier,
    val riskScore: Int,
    val headline: String,
    val likelyMechanism: String,
    val recommendedAction: String,
    val buyerNegotiationQuestion: String,
    val disclaimer: String,
)

@Serializable
data class GrowthComparison(
    val deltaMm: Double,
    val percentChange: Double,
    val daysElapsed: Int,
    val isAccelerating: Boolean,
    val summary: String,
)

@Serializable
data class PropertyRecord(
    val id: String,
    val name: String,
    val addressNote: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Serializable
data class DefectRecord(
    val id: String,
    val propertyId: String,
    val roomName: String,
    val widthMm: Double,
    val shearAngleDeg: Int,
    val orientation: CrackOrientation,
    val substrate: SubstrateType,
    val stainSignature: StainSignature,
    val differentialOffsetMm: Double,
    val activeMoistureBeading: Boolean,
    val tier: TriageTier,
    val riskScore: Int,
    val notes: String,
    val photoPath: String? = null,
    val aiSummary: String? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Serializable
data class DefectRevision(
    val id: String,
    val defectId: String,
    val measuredWidthMm: Double,
    val recordedAtEpochMs: Long,
    val note: String,
)

@Serializable
data class AiPhotoTriageResult(
    val observedGeometry: String,
    val stainInterpretation: String,
    val riskFactors: List<String>,
    val buyerQuestions: List<String>,
    val recommendedNextStep: String,
    val isLiveGemini: Boolean,
    val sourceLabel: String,
)

@Serializable
data class ImportedBundle(
    val properties: List<PropertyRecord>,
    val defects: List<DefectRecord>,
)
