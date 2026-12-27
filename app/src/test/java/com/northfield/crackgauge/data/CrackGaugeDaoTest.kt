package com.northfield.crackgauge.data

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.crackgauge.data.local.CrackGaugeDatabase
import com.northfield.crackgauge.data.local.toEntity
import com.northfield.crackgauge.domain.CrackOrientation
import com.northfield.crackgauge.domain.DefectRecord
import com.northfield.crackgauge.domain.DefectRevision
import com.northfield.crackgauge.domain.PropertyRecord
import com.northfield.crackgauge.domain.StainSignature
import com.northfield.crackgauge.domain.SubstrateType
import com.northfield.crackgauge.domain.TriageTier
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CrackGaugeDaoTest {
    private lateinit var db: CrackGaugeDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        db = Room.inMemoryDatabaseBuilder(context, CrackGaugeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun upsertDefectPreservesExistingLongitudinalRevisions() = runTest {
        val dao = db.crackGaugeDao()
        val prop = PropertyRecord("p1", "Oak House", "Ref", 1L, 1L)
        dao.upsertProperty(prop.toEntity())

        val defect = DefectRecord(
            id = "d1",
            propertyId = "p1",
            roomName = "Basement",
            widthMm = 1.2,
            shearAngleDeg = 90,
            orientation = CrackOrientation.VERTICAL_SHRINKAGE,
            substrate = SubstrateType.POURED_CONCRETE,
            stainSignature = StainSignature.NONE_DRY,
            differentialOffsetMm = 0.0,
            activeMoistureBeading = false,
            tier = TriageTier.PREVENTIVE_SEAL,
            riskScore = 30,
            notes = "Initial",
            createdAtEpochMs = 1L,
            updatedAtEpochMs = 1L,
        )
        dao.upsertDefect(defect.toEntity())
        dao.insertRevision(DefectRevision("r1", "d1", 1.2, 1L, "Baseline").toEntity())
        dao.insertRevision(DefectRevision("r2", "d1", 1.8, 2L, "Follow-up").toEntity())

        dao.upsertDefect(defect.copy(widthMm = 1.8, updatedAtEpochMs = 2L).toEntity())

        val revisions = dao.observeAllRevisions().first()
        assertEquals(2, revisions.size)
        assertEquals(1.8, dao.getAllDefects().first().widthMm, 0.01)
    }
}
