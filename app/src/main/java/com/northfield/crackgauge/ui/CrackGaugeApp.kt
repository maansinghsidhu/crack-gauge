package com.northfield.crackgauge.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.crackgauge.R
import com.northfield.crackgauge.domain.CrackMeasurementInput
import com.northfield.crackgauge.domain.CrackOrientation
import com.northfield.crackgauge.domain.DefectRecord
import com.northfield.crackgauge.domain.StainSignature
import com.northfield.crackgauge.domain.StructuralTriageEngine
import com.northfield.crackgauge.domain.SubstrateType
import com.northfield.crackgauge.ui.components.CameraMacroReticleDialog
import com.northfield.crackgauge.ui.screens.ClipboardScreen
import com.northfield.crackgauge.ui.screens.FieldKeyScreen
import com.northfield.crackgauge.ui.screens.GaugeScreen
import com.northfield.crackgauge.ui.screens.ProAndSyncScreen
import com.northfield.crackgauge.ui.screens.TriageVerdictCard
import com.northfield.crackgauge.ui.theme.CrackGaugeTheme
import kotlinx.coroutines.launch
import java.io.File

private data class ExportPreviewPayload(
    val title: String,
    val bodyPreview: String,
    val mimeType: String,
    val file: File?,
)

@Composable
fun CrackGaugeApp(viewModel: CrackGaugeViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showCameraDialog by rememberSaveable { mutableStateOf(false) }
    var exportPreview by remember { mutableStateOf<ExportPreviewPayload?>(null) }

    CrackGaugeTheme(useDynamicColor = uiState.preferences.useDynamicColor) {
        val actions = buildAppActions(
            viewModel = viewModel,
            context = context,
            onShowCamera = { showCameraDialog = true },
            onShowExport = { exportPreview = it },
        )
        CrackGaugeScreenShell(
            uiState = uiState,
            actions = actions,
        )

        if (showCameraDialog) {
            CameraMacroReticleDialog(
                widthMm = uiState.draft.widthMm,
                shearAngleDeg = uiState.draft.shearAngleDeg,
                orientation = uiState.draft.orientation,
                preferMetric = uiState.preferences.preferMetricUnits,
                onWidthChanged = viewModel::updateWidthMm,
                onPhotoCaptured = viewModel::attachCapturedPhoto,
                onDismiss = { showCameraDialog = false },
            )
        }

        exportPreview?.let { payload ->
            ExportPreviewDialog(
                payload = payload,
                onDismiss = { exportPreview = null },
                onShareFile = {
                    shareExportPayload(context, payload)
                    exportPreview = null
                },
            )
        }
    }
}

private data class AppActions(
    val onSelectTab: (NavTab) -> Unit,
    val onClearBanner: () -> Unit,
    val onWidthChanged: (Double) -> Unit,
    val onShearAngleChanged: (Int) -> Unit,
    val onOrientationSelected: (CrackOrientation) -> Unit,
    val onSubstrateSelected: (SubstrateType) -> Unit,
    val onStainSelected: (StainSignature) -> Unit,
    val onOffsetChanged: (Double) -> Unit,
    val onActiveMoistureChanged: (Boolean) -> Unit,
    val onRoomNameChanged: (String) -> Unit,
    val onNotesChanged: (String) -> Unit,
    val onOpenCamera: () -> Unit,
    val onRunAiTriage: () -> Unit,
    val onSaveDefect: () -> Unit,
    val onSelectProperty: (String) -> Unit,
    val onAddProperty: (String, String) -> Unit,
    val onSelectDefect: (String) -> Unit,
    val onDeleteDefect: (DefectRecord) -> Unit,
    val onLogFirstDefect: () -> Unit,
    val onAddFollowUp: (DefectRecord, Double, String) -> Unit,
    val onExportCsv: () -> Unit,
    val onExportPlainText: () -> Unit,
    val onExportPdf: () -> Unit,
    val onBackupJson: () -> Unit,
    val onImportJson: (String) -> Unit,
    val onLaunchPurchase: (Activity, String) -> Unit,
    val onRestorePurchases: () -> Unit,
    val onToggleDebugProPreview: (Boolean) -> Unit,
    val onGoogleSignIn: () -> Unit,
    val onSyncNow: () -> Unit,
    val onSignOut: () -> Unit,
    val onToggleDynamicColor: (Boolean) -> Unit,
    val onToggleMetricUnits: (Boolean) -> Unit,
)

@Composable
private fun buildAppActions(
    viewModel: CrackGaugeViewModel,
    context: Context,
    onShowCamera: () -> Unit,
    onShowExport: (ExportPreviewPayload) -> Unit,
): AppActions {
    val scope = rememberCoroutineScope()
    return remember(viewModel, context) {
        val exports = buildExportHandlers(viewModel, context, scope, onShowExport)
        AppActions(
            onSelectTab = viewModel::selectTab,
            onClearBanner = viewModel::clearBanner,
            onWidthChanged = viewModel::updateWidthMm,
            onShearAngleChanged = viewModel::updateShearAngle,
            onOrientationSelected = viewModel::updateOrientation,
            onSubstrateSelected = viewModel::updateSubstrate,
            onStainSelected = viewModel::updateStainSignature,
            onOffsetChanged = viewModel::updateDifferentialOffset,
            onActiveMoistureChanged = viewModel::updateActiveMoisture,
            onRoomNameChanged = viewModel::updateRoomName,
            onNotesChanged = viewModel::updateNotes,
            onOpenCamera = onShowCamera,
            onRunAiTriage = viewModel::runAiPhotoTriage,
            onSaveDefect = viewModel::saveCurrentDefect,
            onSelectProperty = viewModel::selectProperty,
            onAddProperty = viewModel::addProperty,
            onSelectDefect = viewModel::selectDefect,
            onDeleteDefect = viewModel::deleteDefect,
            onLogFirstDefect = viewModel::openNewRoomDefectFlow,
            onAddFollowUp = viewModel::addFollowUpMeasurement,
            onExportCsv = exports.onExportCsv,
            onExportPlainText = exports.onExportPlainText,
            onExportPdf = exports.onExportPdf,
            onBackupJson = exports.onBackupJson,
            onImportJson = viewModel::importJsonBackup,
            onLaunchPurchase = viewModel::launchPurchase,
            onRestorePurchases = viewModel::restorePurchases,
            onToggleDebugProPreview = viewModel::setDebugProPreview,
            onGoogleSignIn = { viewModel.signInWithGoogle(context) },
            onSyncNow = viewModel::syncCloudNow,
            onSignOut = viewModel::signOut,
            onToggleDynamicColor = viewModel::setDynamicColor,
            onToggleMetricUnits = viewModel::setPreferMetricUnits,
        )
    }
}

private data class ExportHandlers(
    val onExportCsv: () -> Unit,
    val onExportPlainText: () -> Unit,
    val onExportPdf: () -> Unit,
    val onBackupJson: () -> Unit,
)

private fun buildExportHandlers(
    viewModel: CrackGaugeViewModel,
    context: Context,
    scope: kotlinx.coroutines.CoroutineScope,
    onShowExport: (ExportPreviewPayload) -> Unit,
): ExportHandlers = ExportHandlers(
    onExportCsv = {
        viewModel.buildCsvExportText()?.let { (prop, csv) ->
            val file = writeExportCacheFile(context, "crackgauge_defects.csv", csv)
            onShowExport(ExportPreviewPayload("CSV Export (${prop.name})", csv, "text/csv", file))
        }
    },
    onExportPlainText = {
        viewModel.buildPlainTextSummary()?.let { text ->
            val file = writeExportCacheFile(context, "crackgauge_summary.txt", text)
            onShowExport(ExportPreviewPayload("Contractor Quote Summary", text, "text/plain", file))
        }
    },
    onExportPdf = {
        scope.launch {
            viewModel.generatePdfReportFile()
                .onSuccess { pdfFile ->
                    onShowExport(
                        ExportPreviewPayload(
                            title = "Branded PDF Property Report",
                            bodyPreview = "Generated PDF: ${pdfFile.name} (${pdfFile.length() / 1024} KB)",
                            mimeType = "application/pdf",
                            file = pdfFile,
                        ),
                    )
                }
                .onFailure { err ->
                    onShowExport(
                        ExportPreviewPayload(
                            title = "PDF Report Requires Pro",
                            bodyPreview = err.message ?: "Upgrade to Pro to export PDF reports.",
                            mimeType = "text/plain",
                            file = null,
                        ),
                    )
                }
        }
    },
    onBackupJson = {
        scope.launch {
            val json = viewModel.buildJsonBackup()
            val file = writeExportCacheFile(context, "crackgauge_backup.json", json)
            onShowExport(ExportPreviewPayload("JSON Field Backup", json.take(1_200), "application/json", file))
        }
    },
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
private fun CrackGaugeScreenShell(
    uiState: CrackGaugeUiState,
    actions: AppActions,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.bannerMessage) {
        val msg = uiState.bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        actions.onClearBanner()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
    ) {
        val isSplitPane = maxWidth >= 600.dp

        Scaffold(
            topBar = {
                CrackGaugeTopBar(
                    propertyName = uiState.activeProperty?.name ?: "Current Walkthrough",
                    isPro = uiState.entitlement.isPro,
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!isSplitPane) {
                    CrackGaugeBottomBar(selectedTab = uiState.selectedTab, onSelectTab = actions.onSelectTab)
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (isSplitPane) {
                    CrackGaugeNavRail(selectedTab = uiState.selectedTab, onSelectTab = actions.onSelectTab)
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (isSplitPane && uiState.selectedTab == NavTab.CLIPBOARD) {
                        SplitPaneClipboardWorkspace(uiState = uiState, actions = actions)
                    } else {
                        ActiveStationContent(uiState = uiState, actions = actions)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveStationContent(
    uiState: CrackGaugeUiState,
    actions: AppActions,
) {
    when (uiState.selectedTab) {
        NavTab.GAUGE -> GaugeScreen(
            uiState = uiState,
            onWidthChanged = actions.onWidthChanged,
            onShearAngleChanged = actions.onShearAngleChanged,
            onOrientationSelected = actions.onOrientationSelected,
            onSubstrateSelected = actions.onSubstrateSelected,
            onStainSelected = actions.onStainSelected,
            onOffsetChanged = actions.onOffsetChanged,
            onActiveMoistureChanged = actions.onActiveMoistureChanged,
            onRoomNameChanged = actions.onRoomNameChanged,
            onNotesChanged = actions.onNotesChanged,
            onOpenCamera = actions.onOpenCamera,
            onRunAiTriage = actions.onRunAiTriage,
            onSaveDefect = actions.onSaveDefect,
        )
        NavTab.CLIPBOARD -> ClipboardScreen(
            uiState = uiState,
            onSelectProperty = actions.onSelectProperty,
            onAddProperty = actions.onAddProperty,
            onSelectDefect = actions.onSelectDefect,
            onDeleteDefect = actions.onDeleteDefect,
            onLogFirstDefect = actions.onLogFirstDefect,
            onAddFollowUp = actions.onAddFollowUp,
            onExportCsv = actions.onExportCsv,
            onExportPlainText = actions.onExportPlainText,
            onExportPdf = actions.onExportPdf,
            onBackupJson = actions.onBackupJson,
            onImportJson = actions.onImportJson,
        )
        NavTab.FIELD_KEY -> FieldKeyScreen()
        NavTab.PRO_SYNC -> ProAndSyncScreen(
            uiState = uiState,
            onLaunchPurchase = actions.onLaunchPurchase,
            onRestorePurchases = actions.onRestorePurchases,
            onToggleDebugProPreview = actions.onToggleDebugProPreview,
            onGoogleSignIn = actions.onGoogleSignIn,
            onSyncNow = actions.onSyncNow,
            onSignOut = actions.onSignOut,
            onToggleDynamicColor = actions.onToggleDynamicColor,
            onToggleMetricUnits = actions.onToggleMetricUnits,
        )
    }
}

@Composable
private fun SplitPaneClipboardWorkspace(
    uiState: CrackGaugeUiState,
    actions: AppActions,
) {
    Row(modifier = Modifier.fillMaxSize()) {
        ClipboardScreen(
            uiState = uiState,
            onSelectProperty = actions.onSelectProperty,
            onAddProperty = actions.onAddProperty,
            onSelectDefect = actions.onSelectDefect,
            onDeleteDefect = actions.onDeleteDefect,
            onLogFirstDefect = actions.onLogFirstDefect,
            onAddFollowUp = actions.onAddFollowUp,
            onExportCsv = actions.onExportCsv,
            onExportPlainText = actions.onExportPlainText,
            onExportPdf = actions.onExportPdf,
            onBackupJson = actions.onBackupJson,
            onImportJson = actions.onImportJson,
            modifier = Modifier
                .weight(0.48f)
                .fillMaxHeight(),
        )
        Column(
            modifier = Modifier
                .weight(0.52f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.inspector_detail_pane_title), style = MaterialTheme.typography.titleLarge)
            val defect = uiState.selectedDefectForPane
            if (defect == null) {
                Text(
                    text = stringResource(R.string.inspector_detail_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                val assessment = StructuralTriageEngine.assess(
                    CrackMeasurementInput(
                        widthMm = defect.widthMm,
                        shearAngleDeg = defect.shearAngleDeg,
                        orientation = defect.orientation,
                        substrate = defect.substrate,
                        stainSignature = defect.stainSignature,
                        differentialOffsetMm = defect.differentialOffsetMm,
                        activeMoistureBeading = defect.activeMoistureBeading,
                    ),
                )
                Text(defect.roomName, style = MaterialTheme.typography.headlineMedium)
                TriageVerdictCard(
                    assessment = assessment,
                    widthMm = defect.widthMm,
                    preferMetric = uiState.preferences.preferMetricUnits,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CrackGaugeTopBar(
    propertyName: String,
    isPro: Boolean,
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = propertyName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        actions = {
            Surface(
                color = if (isPro) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.padding(end = 12.dp),
            ) {
                Text(
                    text = if (isPro) stringResource(R.string.pro_badge) else stringResource(R.string.free_badge),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    )
}

@Composable
private fun CrackGaugeBottomBar(
    selectedTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
) {
    NavigationBar {
        navItems().forEach { item ->
            NavigationBarItem(
                selected = selectedTab == item.tab,
                onClick = { onSelectTab(item.tab) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                modifier = Modifier.testTag(item.tag),
            )
        }
    }
}

@Composable
private fun CrackGaugeNavRail(
    selectedTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
) {
    NavigationRail {
        navItems().forEach { item ->
            NavigationRailItem(
                selected = selectedTab == item.tab,
                onClick = { onSelectTab(item.tab) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                modifier = Modifier.testTag(item.tag),
            )
        }
    }
}

private data class NavItemSpec(
    val tab: NavTab,
    val label: String,
    val icon: ImageVector,
    val tag: String,
)

@Composable
private fun navItems(): List<NavItemSpec> = listOf(
    NavItemSpec(NavTab.GAUGE, stringResource(R.string.nav_gauge), Icons.Default.Straighten, "nav_gauge"),
    NavItemSpec(
        NavTab.CLIPBOARD,
        stringResource(R.string.nav_clipboard),
        Icons.AutoMirrored.Filled.Assignment,
        "nav_clipboard",
    ),
    NavItemSpec(
        NavTab.FIELD_KEY,
        stringResource(R.string.nav_field_key),
        Icons.AutoMirrored.Filled.MenuBook,
        "nav_field_key",
    ),
    NavItemSpec(NavTab.PRO_SYNC, stringResource(R.string.nav_pro_sync), Icons.Default.WorkspacePremium, "nav_pro_sync"),
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ExportPreviewDialog(
    payload: ExportPreviewPayload,
    onDismiss: () -> Unit,
    onShareFile: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .semantics { testTagsAsResourceId = true }
            .testTag("clipboard_preview_dialog"),
        title = { Text(payload.title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = payload.bodyPreview,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        },
        confirmButton = {
            if (payload.file != null) {
                Button(
                    onClick = onShareFile,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.share_via_android))
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_close))
            }
        },
    )
}

private fun writeExportCacheFile(
    context: Context,
    fileName: String,
    content: String,
): File {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    return File(dir, fileName).apply { writeText(content, Charsets.UTF_8) }
}

private fun shareExportPayload(
    context: Context,
    payload: ExportPreviewPayload,
) {
    val file = payload.file ?: return
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = payload.mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, payload.title)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, payload.title))
    }
}
