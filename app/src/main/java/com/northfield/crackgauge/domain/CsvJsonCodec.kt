package com.northfield.crackgauge.domain

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvJsonCodec {
    private const val MAX_IMPORT_BYTES = 512 * 1024
    private const val MAX_PROPERTIES = 200
    private const val MAX_DEFECTS = 2_000
    private const val MAX_TEXT_LENGTH = 240

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun sanitizeCsvCell(raw: String): String {
        val trimmed = raw.trimStart()
        val dangerousPrefix = trimmed.firstOrNull() in setOf('=', '+', '-', '@', '\t', '\r') ||
            raw.firstOrNull() in setOf('=', '+', '-', '@', '\t', '\r')
        val neutralized = if (dangerousPrefix) "'$raw" else raw
        val escaped = neutralized.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun exportDefectsCsv(
        property: PropertyRecord,
        defects: List<DefectRecord>,
    ): String {
        val header = listOf(
            "Property",
            "Room",
            "Width_mm",
            "Shear_Angle_deg",
            "Orientation",
            "Substrate",
            "Stain_Signature",
            "Offset_mm",
            "Active_Moisture",
            "Triage_Tier",
            "Risk_Score",
            "Notes",
            "Logged_UTC",
        ).joinToString(",")

        val rows = defects.map { defect ->
            listOf(
                sanitizeCsvCell(property.name),
                sanitizeCsvCell(defect.roomName),
                defect.widthMm.toString(),
                defect.shearAngleDeg.toString(),
                sanitizeCsvCell(defect.orientation.label),
                sanitizeCsvCell(defect.substrate.label),
                sanitizeCsvCell(defect.stainSignature.label),
                defect.differentialOffsetMm.toString(),
                defect.activeMoistureBeading.toString(),
                sanitizeCsvCell(defect.tier.badgeTitle),
                defect.riskScore.toString(),
                sanitizeCsvCell(defect.notes),
                sanitizeCsvCell(formatTimestamp(defect.updatedAtEpochMs)),
            ).joinToString(",")
        }

        return (listOf(header) + rows).joinToString("\n")
    }

    fun exportPlainTextSummary(
        property: PropertyRecord,
        defects: List<DefectRecord>,
    ): String {
        val builder = StringBuilder()
        builder.appendLine("CRACKGAUGE FIELD INSPECTION SUMMARY")
        builder.appendLine("Property: ${property.name}")
        if (property.addressNote.isNotBlank()) {
            builder.appendLine("Reference: ${property.addressNote}")
        }
        builder.appendLine("Logged Defects: ${defects.size}")
        builder.appendLine("----------------------------------------")
        defects.forEachIndexed { index, defect ->
            builder.appendLine(
                "${index + 1}. [${defect.tier.shortCode}] ${defect.roomName} — " +
                    "${defect.widthMm} mm @ ${defect.shearAngleDeg}° (${defect.orientation.label})",
            )
            builder.appendLine(
                "   Substrate: ${defect.substrate.label} | Stain: ${defect.stainSignature.label} | " +
                    "Score: ${defect.riskScore}/100",
            )
            if (defect.notes.isNotBlank()) {
                builder.appendLine("   Notes: ${defect.notes}")
            }
        }
        builder.appendLine("----------------------------------------")
        builder.appendLine(
            "Informational visual triage aligned with ASHI/ACI 224R guidelines; not a licensed PE seal.",
        )
        return builder.toString()
    }

    fun exportJsonBackup(
        properties: List<PropertyRecord>,
        defects: List<DefectRecord>,
    ): String {
        return json.encodeToString(ImportedBundle(properties = properties, defects = defects))
    }

    fun importJsonBackup(rawJson: String): Result<ImportedBundle> {
        return runCatching {
            val bytes = rawJson.toByteArray(Charsets.UTF_8)
            require(bytes.size <= MAX_IMPORT_BYTES) {
                "Backup exceeds 512 KB limit (${bytes.size / 1024} KB)."
            }
            val parsed = json.decodeFromString<ImportedBundle>(rawJson)
            require(parsed.properties.size <= MAX_PROPERTIES) {
                "Backup exceeds $MAX_PROPERTIES properties limit."
            }
            require(parsed.defects.size <= MAX_DEFECTS) {
                "Backup exceeds $MAX_DEFECTS defects limit."
            }
            val boundedProperties = parsed.properties.map { prop ->
                prop.copy(
                    id = prop.id.take(64),
                    name = prop.name.trim().take(MAX_TEXT_LENGTH).ifBlank { "Imported Property" },
                    addressNote = prop.addressNote.trim().take(MAX_TEXT_LENGTH),
                )
            }
            val boundedDefects = parsed.defects.map { defect ->
                defect.copy(
                    id = defect.id.take(64),
                    propertyId = defect.propertyId.take(64),
                    roomName = defect.roomName.trim().take(MAX_TEXT_LENGTH).ifBlank { "Room" },
                    widthMm = defect.widthMm.coerceIn(0.1, 25.0),
                    shearAngleDeg = defect.shearAngleDeg.coerceIn(0, 90),
                    differentialOffsetMm = defect.differentialOffsetMm.coerceIn(0.0, 25.0),
                    riskScore = defect.riskScore.coerceIn(0, 100),
                    notes = defect.notes.trim().take(MAX_TEXT_LENGTH),
                    photoPath = null,
                    aiSummary = defect.aiSummary?.trim()?.take(600),
                )
            }
            ImportedBundle(properties = boundedProperties, defects = boundedDefects)
        }
    }

    private fun formatTimestamp(epochMs: Long): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        return formatter.format(Date(epochMs))
    }
}
