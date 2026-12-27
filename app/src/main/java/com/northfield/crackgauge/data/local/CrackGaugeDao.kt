package com.northfield.crackgauge.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CrackGaugeDao {
    @Query("SELECT * FROM properties ORDER BY updatedAtEpochMs DESC")
    fun observeProperties(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM properties ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllProperties(): List<PropertyEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProperty(property: PropertyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProperties(properties: List<PropertyEntity>)

    @Query("SELECT * FROM defects ORDER BY updatedAtEpochMs DESC")
    fun observeAllDefects(): Flow<List<DefectEntity>>

    @Query("SELECT * FROM defects ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllDefects(): List<DefectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDefect(defect: DefectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDefects(defects: List<DefectEntity>)

    @Query("DELETE FROM defects WHERE id = :defectId")
    suspend fun deleteDefectById(defectId: String)

    @Query("SELECT * FROM defect_revisions ORDER BY recordedAtEpochMs ASC")
    fun observeAllRevisions(): Flow<List<DefectRevisionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRevision(revision: DefectRevisionEntity)
}
