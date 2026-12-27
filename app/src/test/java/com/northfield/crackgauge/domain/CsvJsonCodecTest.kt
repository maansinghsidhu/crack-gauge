package com.northfield.crackgauge.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvJsonCodecTest {
    @Test
    fun sanitizeCsvCellNeutralizesFormulaPrefixes() {
        assertEquals("\"'=CMD()\"", CsvJsonCodec.sanitizeCsvCell("=CMD()"))
        assertEquals("\"'+1-800\"", CsvJsonCodec.sanitizeCsvCell("+1-800"))
        assertEquals("\"'-42\"", CsvJsonCodec.sanitizeCsvCell("-42"))
        assertEquals("\"'@SUM(A1)\"", CsvJsonCodec.sanitizeCsvCell("@SUM(A1)"))
        assertEquals("\"'\t=1\"", CsvJsonCodec.sanitizeCsvCell("\t=1"))
        assertEquals("\"North Wall\"", CsvJsonCodec.sanitizeCsvCell("North Wall"))
    }

    @Test
    fun exportAndImportJsonRoundTripClampsAndPreservesRecords() {
        val prop = PropertyRecord(
            id = "prop-1",
            name = "Oak Street Duplex",
            addressNote = "Inspection 1",
            createdAtEpochMs = 100L,
            updatedAtEpochMs = 200L,
        )
        val defect = DefectRecord(
            id = "def-1",
            propertyId = "prop-1",
            roomName = "West Foundation",
            widthMm = 2.1,
            shearAngleDeg = 45,
            orientation = CrackOrientation.DIAGONAL_SETTLEMENT,
            substrate = SubstrateType.POURED_CONCRETE,
            stainSignature = StainSignature.CRYSTALLINE_EFFLORESCENCE,
            differentialOffsetMm = 0.5,
            activeMoistureBeading = false,
            tier = TriageTier.ACTIVE_MONITOR,
            riskScore = 58,
            notes = "Near corner window well",
            photoPath = "/etc/passwd",
            createdAtEpochMs = 100L,
            updatedAtEpochMs = 200L,
        )
        val json = CsvJsonCodec.exportJsonBackup(listOf(prop), listOf(defect))
        val parsed = CsvJsonCodec.importJsonBackup(json).getOrThrow()
        assertEquals(1, parsed.properties.size)
        assertEquals(1, parsed.defects.size)
        assertEquals("West Foundation", parsed.defects.first().roomName)
        assertEquals(null, parsed.defects.first().photoPath)
    }

    @Test
    fun importJsonRejectsOversizedPayload() {
        val giant = "x".repeat(600 * 1024)
        val result = CsvJsonCodec.importJsonBackup(giant)
        assertTrue(result.isFailure)
    }
}
