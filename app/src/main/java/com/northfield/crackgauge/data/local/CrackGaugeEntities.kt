package com.northfield.crackgauge.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.northfield.crackgauge.domain.CrackOrientation
import com.northfield.crackgauge.domain.DefectRecord
import com.northfield.crackgauge.domain.DefectRevision
import com.northfield.crackgauge.domain.PropertyRecord
import com.northfield.crackgauge.domain.StainSignature
import com.northfield.crackgauge.domain.SubstrateType
import com.northfield.crackgauge.domain.TriageTier

@Entity(tableName = "properties")
data class PropertyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val addressNote: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "defects",
    foreignKeys = [
        ForeignKey(
            entity = PropertyEntity::class,
            parentColumns = ["id"],
            childColumns = ["propertyId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("propertyId")],
)
data class DefectEntity(
    @PrimaryKey val id: String,
    val propertyId: String,
    val roomName: String,
    val widthMm: Double,
    val shearAngleDeg: Int,
    val orientation: String,
    val substrate: String,
    val stainSignature: String,
    val differentialOffsetMm: Double,
    val activeMoistureBeading: Boolean,
    val tier: String,
    val riskScore: Int,
    val notes: String,
    val photoPath: String?,
    val aiSummary: String?,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "defect_revisions",
    foreignKeys = [
        ForeignKey(
            entity = DefectEntity::class,
            parentColumns = ["id"],
            childColumns = ["defectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("defectId")],
)
data class DefectRevisionEntity(
    @PrimaryKey val id: String,
    val defectId: String,
    val measuredWidthMm: Double,
    val recordedAtEpochMs: Long,
    val note: String,
)

fun PropertyEntity.toDomain(): PropertyRecord = PropertyRecord(
    id = id,
    name = name,
    addressNote = addressNote,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun PropertyRecord.toEntity(): PropertyEntity = PropertyEntity(
    id = id,
    name = name,
    addressNote = addressNote,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun DefectEntity.toDomain(): DefectRecord = DefectRecord(
    id = id,
    propertyId = propertyId,
    roomName = roomName,
    widthMm = widthMm,
    shearAngleDeg = shearAngleDeg,
    orientation = enumValueOrDefault(orientation, CrackOrientation.VERTICAL_SHRINKAGE),
    substrate = enumValueOrDefault(substrate, SubstrateType.POURED_CONCRETE),
    stainSignature = enumValueOrDefault(stainSignature, StainSignature.NONE_DRY),
    differentialOffsetMm = differentialOffsetMm,
    activeMoistureBeading = activeMoistureBeading,
    tier = enumValueOrDefault(tier, TriageTier.COSMETIC_MONITOR),
    riskScore = riskScore,
    notes = notes,
    photoPath = photoPath,
    aiSummary = aiSummary,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun DefectRecord.toEntity(): DefectEntity = DefectEntity(
    id = id,
    propertyId = propertyId,
    roomName = roomName,
    widthMm = widthMm,
    shearAngleDeg = shearAngleDeg,
    orientation = orientation.name,
    substrate = substrate.name,
    stainSignature = stainSignature.name,
    differentialOffsetMm = differentialOffsetMm,
    activeMoistureBeading = activeMoistureBeading,
    tier = tier.name,
    riskScore = riskScore,
    notes = notes,
    photoPath = photoPath,
    aiSummary = aiSummary,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun DefectRevisionEntity.toDomain(): DefectRevision = DefectRevision(
    id = id,
    defectId = defectId,
    measuredWidthMm = measuredWidthMm,
    recordedAtEpochMs = recordedAtEpochMs,
    note = note,
)

fun DefectRevision.toEntity(): DefectRevisionEntity = DefectRevisionEntity(
    id = id,
    defectId = defectId,
    measuredWidthMm = measuredWidthMm,
    recordedAtEpochMs = recordedAtEpochMs,
    note = note,
)

private inline fun <reified T : Enum<T>> enumValueOrDefault(
    raw: String,
    fallback: T,
): T {
    return enumValues<T>().firstOrNull { it.name == raw } ?: fallback
}
