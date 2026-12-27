package com.northfield.crackgauge.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.crackgauge.CrackGaugeApplication
import com.northfield.crackgauge.data.billing.EntitlementState
import com.northfield.crackgauge.data.cloud.CloudUserSession
import com.northfield.crackgauge.data.local.toDomain
import com.northfield.crackgauge.data.local.toEntity
import com.northfield.crackgauge.data.preferences.AppPreferences
import com.northfield.crackgauge.domain.AiPhotoTriageResult
import com.northfield.crackgauge.domain.CrackMeasurementInput
import com.northfield.crackgauge.domain.CrackOrientation
import com.northfield.crackgauge.domain.CsvJsonCodec
import com.northfield.crackgauge.domain.DefectRecord
import com.northfield.crackgauge.domain.DefectRevision
import com.northfield.crackgauge.domain.PropertyRecord
import com.northfield.crackgauge.domain.StainSignature
import com.northfield.crackgauge.domain.StructuralTriageEngine
import com.northfield.crackgauge.domain.SubstrateType
import com.northfield.crackgauge.domain.TriageAssessment
import com.northfield.crackgauge.widget.CrackGaugeWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

enum class NavTab {
    GAUGE,
    CLIPBOARD,
    FIELD_KEY,
    PRO_SYNC,
}

@Serializable
data class GaugeDraftState(
    val widthMm: Double = 1.2,
    val shearAngleDeg: Int = 90,
    val orientation: CrackOrientation = CrackOrientation.VERTICAL_SHRINKAGE,
    val substrate: SubstrateType = SubstrateType.POURED_CONCRETE,
    val stainSignature: StainSignature = StainSignature.NONE_DRY,
    val differentialOffsetMm: Double = 0.0,
    val activeMoistureBeading: Boolean = false,
    val roomName: String = "North Basement Wall",
    val notes: String = "",
    val attachedPhotoPath: String? = null,
) {
    fun toInput(): CrackMeasurementInput = CrackMeasurementInput(
        widthMm = widthMm,
        shearAngleDeg = shearAngleDeg,
        orientation = orientation,
        substrate = substrate,
        stainSignature = stainSignature,
        differentialOffsetMm = differentialOffsetMm,
        activeMoistureBeading = activeMoistureBeading,
    )
}

data class CrackGaugeUiState(
    val selectedTab: NavTab = NavTab.GAUGE,
    val draft: GaugeDraftState = GaugeDraftState(),
    val assessment: TriageAssessment = StructuralTriageEngine.assess(GaugeDraftState().toInput()),
    val properties: List<PropertyRecord> = emptyList(),
    val activeProperty: PropertyRecord? = null,
    val defects: List<DefectRecord> = emptyList(),
    val revisionsByDefectId: Map<String, List<DefectRevision>> = emptyMap(),
    val selectedDefectForPane: DefectRecord? = null,
    val preferences: AppPreferences = AppPreferences(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudSession: CloudUserSession? = null,
    val aiResult: AiPhotoTriageResult? = null,
    val isAiRunning: Boolean = false,
    val isSyncRunning: Boolean = false,
    val bannerMessage: String? = null,
)

class CrackGaugeViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {
    private val app = application as CrackGaugeApplication
    private val dao = app.database.crackGaugeDao()
    private val prefsRepo = app.preferencesRepository
    private val entitlementRepo = app.entitlementRepository
    private val aiRepo = app.aiTriageRepository
    private val cloudRepo = app.cloudSyncRepository
    private val pdfGenerator = app.pdfReportGenerator
    private val stateJson = Json { ignoreUnknownKeys = true }

    private val selectedTab = MutableStateFlow(
        savedStateHandle.get<String>(KEY_NAV_TAB)
            ?.let { name -> NavTab.entries.firstOrNull { it.name == name } }
            ?: NavTab.GAUGE,
    )
    private val draftState = MutableStateFlow(
        savedStateHandle.get<String>(KEY_DRAFT_JSON)
            ?.let { raw -> runCatching { stateJson.decodeFromString<GaugeDraftState>(raw) }.getOrNull() }
            ?: GaugeDraftState(),
    )
    private val selectedDefectId = MutableStateFlow(savedStateHandle.get<String>(KEY_SELECTED_DEFECT))
    private val aiResultState = MutableStateFlow<AiPhotoTriageResult?>(null)
    private val isAiRunning = MutableStateFlow(false)
    private val isSyncRunning = MutableStateFlow(false)
    private val bannerMessage = MutableStateFlow<String?>(null)

    private val dbBundleFlow = combine(
        dao.observeProperties(),
        dao.observeAllDefects(),
        dao.observeAllRevisions(),
    ) { propEntities, defectEntities, revEntities ->
        Triple(
            propEntities.map { it.toDomain() },
            defectEntities.map { it.toDomain() },
            revEntities.map { it.toDomain() }.groupBy { it.defectId },
        )
    }

    private val auxStateFlow = combine(
        prefsRepo.preferencesFlow,
        entitlementRepo.state,
        cloudRepo.session,
        aiResultState,
        bannerMessage,
    ) { prefs, ent, session, ai, banner ->
        AuxSnapshot(prefs, ent, session, ai, banner)
    }

    private val workStatusFlow = combine(
        selectedTab,
        draftState,
        selectedDefectId,
        isAiRunning,
        isSyncRunning,
    ) { tab, draft, defectId, aiBusy, syncBusy ->
        WorkStatusSnapshot(tab, draft, defectId, aiBusy, syncBusy)
    }

    val uiState: StateFlow<CrackGaugeUiState> = combine(
        dbBundleFlow,
        auxStateFlow,
        workStatusFlow,
    ) { (properties, allDefects, revMap), aux, work ->
        val activeProp = properties.firstOrNull { it.id == aux.prefs.activePropertyId }
            ?: properties.firstOrNull()
        val propDefects = if (activeProp != null) {
            allDefects.filter { it.propertyId == activeProp.id }
        } else {
            emptyList()
        }
        val selectedDefect = propDefects.firstOrNull { it.id == work.selectedDefectId }
            ?: propDefects.firstOrNull()
        val assessment = StructuralTriageEngine.assess(work.draft.toInput())

        CrackGaugeUiState(
            selectedTab = work.tab,
            draft = work.draft,
            assessment = assessment,
            properties = properties,
            activeProperty = activeProp,
            defects = propDefects,
            revisionsByDefectId = revMap,
            selectedDefectForPane = selectedDefect,
            preferences = aux.prefs,
            entitlement = aux.entitlement,
            cloudSession = aux.session,
            aiResult = aux.aiResult,
            isAiRunning = work.isAiRunning,
            isSyncRunning = work.isSyncRunning,
            bannerMessage = aux.banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CrackGaugeUiState(),
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            if (dao.getAllProperties().isEmpty()) {
                val now = System.currentTimeMillis()
                dao.upsertProperty(
                    PropertyRecord(
                        id = AppPreferences.DEFAULT_PROPERTY_ID,
                        name = "Current Walkthrough",
                        addressNote = "Primary Foundation & Interior Log",
                        createdAtEpochMs = now,
                        updatedAtEpochMs = now,
                    ).toEntity(),
                )
            }
        }
    }

    fun selectTab(tab: NavTab) {
        selectedTab.value = tab
        savedStateHandle[KEY_NAV_TAB] = tab.name
    }

    fun openNewRoomDefectFlow() {
        selectTab(NavTab.GAUGE)
        updateAndPersistDraft {
            it.copy(
                roomName = "",
                notes = "",
                attachedPhotoPath = null,
            )
        }
        aiResultState.value = null
        bannerMessage.value = "Ready to log a new room defect."
    }

    fun clearBanner() {
        bannerMessage.value = null
    }

    fun updateWidthMm(widthMm: Double) {
        updateAndPersistDraft { it.copy(widthMm = widthMm.coerceIn(0.1, 15.0)) }
    }

    fun updateShearAngle(angleDeg: Int) {
        updateAndPersistDraft { it.copy(shearAngleDeg = angleDeg.coerceIn(0, 90)) }
    }

    fun updateOrientation(orientation: CrackOrientation) {
        updateAndPersistDraft {
            it.copy(
                orientation = orientation,
                shearAngleDeg = orientation.defaultAngleDeg,
            )
        }
    }

    fun updateSubstrate(substrate: SubstrateType) {
        updateAndPersistDraft { it.copy(substrate = substrate) }
    }

    fun updateStainSignature(stain: StainSignature) {
        updateAndPersistDraft { it.copy(stainSignature = stain) }
    }

    fun updateDifferentialOffset(offsetMm: Double) {
        updateAndPersistDraft { it.copy(differentialOffsetMm = offsetMm.coerceIn(0.0, 15.0)) }
    }

    fun updateActiveMoisture(active: Boolean) {
        updateAndPersistDraft { it.copy(activeMoistureBeading = active) }
    }

    fun updateRoomName(room: String) {
        updateAndPersistDraft { it.copy(roomName = room.take(80)) }
    }

    fun updateNotes(notes: String) {
        updateAndPersistDraft { it.copy(notes = notes.take(240)) }
    }

    fun attachCapturedPhoto(path: String) {
        updateAndPersistDraft { it.copy(attachedPhotoPath = path) }
        bannerMessage.value = "Photo plate attached to current crack reading."
    }

    private fun updateAndPersistDraft(transform: (GaugeDraftState) -> GaugeDraftState) {
        draftState.update { current ->
            transform(current).also { next ->
                savedStateHandle[KEY_DRAFT_JSON] = stateJson.encodeToString(next)
            }
        }
    }

    fun saveCurrentDefect() {
        val snapshot = uiState.value
        val draft = snapshot.draft
        val cleanRoom = draft.roomName.trim().ifBlank { "Unnamed Room" }
        val assessment = snapshot.assessment

        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val prop = snapshot.activeProperty ?: PropertyRecord(
                id = AppPreferences.DEFAULT_PROPERTY_ID,
                name = "Current Walkthrough",
                addressNote = "Primary Inspection",
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            ).also { dao.upsertProperty(it.toEntity()) }

            val defectId = UUID.randomUUID().toString()
            val record = DefectRecord(
                id = defectId,
                propertyId = prop.id,
                roomName = cleanRoom,
                widthMm = draft.widthMm,
                shearAngleDeg = draft.shearAngleDeg,
                orientation = draft.orientation,
                substrate = draft.substrate,
                stainSignature = draft.stainSignature,
                differentialOffsetMm = draft.differentialOffsetMm,
                activeMoistureBeading = draft.activeMoistureBeading,
                tier = assessment.tier,
                riskScore = assessment.riskScore,
                notes = draft.notes.trim(),
                photoPath = draft.attachedPhotoPath,
                aiSummary = snapshot.aiResult?.recommendedNextStep,
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            )
            dao.upsertDefect(record.toEntity())
            dao.insertRevision(
                DefectRevision(
                    id = UUID.randomUUID().toString(),
                    defectId = defectId,
                    measuredWidthMm = draft.widthMm,
                    recordedAtEpochMs = now,
                    note = "Initial baseline",
                ).toEntity(),
            )
            selectedDefectId.value = defectId
            refreshHomeWidget()
            bannerMessage.value = "Logged \"$cleanRoom\" (${assessment.tier.shortCode}) to Clipboard."
        }
    }

    fun selectDefect(defectId: String) {
        selectedDefectId.value = defectId
        savedStateHandle[KEY_SELECTED_DEFECT] = defectId
    }

    fun deleteDefect(defect: DefectRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteDefectById(defect.id)
            refreshHomeWidget()
            bannerMessage.value = "Removed \"${defect.roomName}\" from clipboard."
        }
    }

    fun addFollowUpMeasurement(
        defect: DefectRecord,
        newWidthMm: Double,
        note: String,
    ) {
        if (!uiState.value.entitlement.isPro) {
            selectedTab.value = NavTab.PRO_SYNC
            bannerMessage.value = "Longitudinal growth tracking requires CrackGauge Pro."
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val clamped = newWidthMm.coerceIn(0.1, 25.0)
            dao.insertRevision(
                DefectRevision(
                    id = UUID.randomUUID().toString(),
                    defectId = defect.id,
                    measuredWidthMm = clamped,
                    recordedAtEpochMs = now,
                    note = note.trim().take(160).ifBlank { "Follow-up gauge check" },
                ).toEntity(),
            )
            val updatedAssessment = StructuralTriageEngine.assess(
                CrackMeasurementInput(
                    widthMm = clamped,
                    shearAngleDeg = defect.shearAngleDeg,
                    orientation = defect.orientation,
                    substrate = defect.substrate,
                    stainSignature = defect.stainSignature,
                    differentialOffsetMm = defect.differentialOffsetMm,
                    activeMoistureBeading = defect.activeMoistureBeading,
                ),
            )
            dao.upsertDefect(
                defect.copy(
                    widthMm = clamped,
                    tier = updatedAssessment.tier,
                    riskScore = updatedAssessment.riskScore,
                    updatedAtEpochMs = now,
                ).toEntity(),
            )
            refreshHomeWidget()
            bannerMessage.value = "Recorded follow-up width ($clamped mm) for ${defect.roomName}."
        }
    }

    fun selectProperty(propertyId: String) {
        viewModelScope.launch {
            prefsRepo.setActivePropertyId(propertyId)
            refreshHomeWidget()
        }
    }

    fun addProperty(name: String, addressNote: String) {
        val snapshot = uiState.value
        if (!snapshot.entitlement.isPro && snapshot.properties.isNotEmpty()) {
            selectedTab.value = NavTab.PRO_SYNC
            bannerMessage.value = "Free tier supports 1 active property; upgrade to Pro for unlimited properties."
            return
        }
        val cleanName = name.trim().take(80)
        if (cleanName.isBlank()) {
            bannerMessage.value = "Enter a property name first."
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val prop = PropertyRecord(
                id = UUID.randomUUID().toString(),
                name = cleanName,
                addressNote = addressNote.trim().take(120),
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            )
            dao.upsertProperty(prop.toEntity())
            prefsRepo.setActivePropertyId(prop.id)
            refreshHomeWidget()
            bannerMessage.value = "Switched active clipboard to \"$cleanName\"."
        }
    }

    fun runAiPhotoTriage() {
        val snapshot = uiState.value
        if (!snapshot.entitlement.isPro) {
            selectedTab.value = NavTab.PRO_SYNC
            bannerMessage.value = "Gemini 2.5 Flash photo triage is a CrackGauge Pro feature."
            return
        }
        if (isAiRunning.value) return
        viewModelScope.launch {
            isAiRunning.value = true
            val result = aiRepo.analyzeCrack(
                input = snapshot.draft.toInput(),
                roomName = snapshot.draft.roomName.ifBlank { "Inspection Room" },
                photoPath = snapshot.draft.attachedPhotoPath,
            )
            aiResultState.value = result
            snapshot.selectedDefectForPane?.let { defect ->
                cloudRepo.recordAiHistory(defect.id, result)
            }
            isAiRunning.value = false
        }
    }

    fun buildCsvExportText(): Pair<PropertyRecord, String>? {
        val snapshot = uiState.value
        val prop = snapshot.activeProperty ?: return null
        return prop to CsvJsonCodec.exportDefectsCsv(prop, snapshot.defects)
    }

    fun buildPlainTextSummary(): String? {
        val snapshot = uiState.value
        val prop = snapshot.activeProperty ?: return null
        return CsvJsonCodec.exportPlainTextSummary(prop, snapshot.defects)
    }

    suspend fun generatePdfReportFile(): Result<File> {
        val snapshot = uiState.value
        val prop = snapshot.activeProperty
        return when {
            !snapshot.entitlement.isPro -> {
                selectedTab.value = NavTab.PRO_SYNC
                Result.failure(IllegalStateException("Branded PDF reports require CrackGauge Pro."))
            }
            prop == null -> Result.failure(IllegalStateException("No active property selected."))
            else -> pdfGenerator.generateReport(prop, snapshot.defects)
        }
    }

    suspend fun buildJsonBackup(): String {
        val props = dao.getAllProperties().map { it.toDomain() }
        val defects = dao.getAllDefects().map { it.toDomain() }
        return CsvJsonCodec.exportJsonBackup(props, defects)
    }

    fun importJsonBackup(rawJson: String) {
        viewModelScope.launch(Dispatchers.IO) {
            CsvJsonCodec.importJsonBackup(rawJson)
                .onSuccess { bundle ->
                    val maxProps = if (entitlementRepo.state.value.isPro) {
                        bundle.properties
                    } else {
                        bundle.properties.take(1)
                    }
                    val allowedIds = maxProps.map { it.id }.toSet()
                    val filteredDefects = bundle.defects.filter { it.propertyId in allowedIds }
                    dao.upsertProperties(maxProps.map { it.toEntity() })
                    dao.upsertDefects(filteredDefects.map { it.toEntity() })
                    maxProps.firstOrNull()?.let { prefsRepo.setActivePropertyId(it.id) }
                    refreshHomeWidget()
                    bannerMessage.value = "Imported ${maxProps.size} property and ${filteredDefects.size} defects."
                }
                .onFailure { err ->
                    bannerMessage.value = "Import rejected: ${err.message ?: "Invalid backup JSON"}"
                }
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDynamicColor(enabled) }
    }

    fun setPreferMetricUnits(metric: Boolean) {
        viewModelScope.launch { prefsRepo.setPreferMetricUnits(metric) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch { entitlementRepo.setDebugProPreview(enabled) }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        entitlementRepo.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        entitlementRepo.restorePurchases()
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            cloudRepo.signInWithGoogle(activityContext)
                .onSuccess { session ->
                    bannerMessage.value = "Signed in as ${session.email.ifBlank { session.displayName }}."
                }
                .onFailure { err ->
                    bannerMessage.value = err.message ?: "Google Sign-In unavailable."
                }
        }
    }

    fun signOut() {
        cloudRepo.signOut()
        bannerMessage.value = "Signed out of cloud sync."
    }

    fun syncCloudNow() {
        val snapshot = uiState.value
        if (!snapshot.entitlement.isPro) {
            bannerMessage.value = "Multi-device Firestore sync requires CrackGauge Pro."
            return
        }
        if (isSyncRunning.value) return
        viewModelScope.launch {
            isSyncRunning.value = true
            val props = dao.getAllProperties().map { it.toDomain() }
            val defects = dao.getAllDefects().map { it.toDomain() }
            cloudRepo.syncToCloud(props, defects, snapshot.preferences)
                .onSuccess { count ->
                    val msg = "Synced $count records to Firestore."
                    prefsRepo.updateCloudSyncStatus(System.currentTimeMillis(), msg)
                    bannerMessage.value = msg
                }
                .onFailure { err ->
                    val msg = err.message ?: "Cloud sync failed."
                    prefsRepo.updateCloudSyncStatus(snapshot.preferences.lastSyncedEpochMs, msg)
                    bannerMessage.value = msg
                }
            isSyncRunning.value = false
        }
    }

    private suspend fun refreshHomeWidget() {
        runCatching {
            CrackGaugeWidget().updateAll(app)
        }
    }

    private companion object {
        const val KEY_NAV_TAB = "nav_tab"
        const val KEY_DRAFT_JSON = "draft_json"
        const val KEY_SELECTED_DEFECT = "selected_defect_id"
    }
}

private data class AuxSnapshot(
    val prefs: AppPreferences,
    val entitlement: EntitlementState,
    val session: CloudUserSession?,
    val aiResult: AiPhotoTriageResult?,
    val banner: String?,
)

private data class WorkStatusSnapshot(
    val tab: NavTab,
    val draft: GaugeDraftState,
    val selectedDefectId: String?,
    val isAiRunning: Boolean,
    val isSyncRunning: Boolean,
)
