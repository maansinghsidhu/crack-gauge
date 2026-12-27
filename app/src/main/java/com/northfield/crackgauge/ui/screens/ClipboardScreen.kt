package com.northfield.crackgauge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.crackgauge.R
import com.northfield.crackgauge.domain.DefectRecord
import com.northfield.crackgauge.domain.DefectRevision
import com.northfield.crackgauge.domain.StructuralTriageEngine
import com.northfield.crackgauge.ui.CrackGaugeUiState
import kotlin.math.roundToInt

@Composable
fun ClipboardScreen(
    uiState: CrackGaugeUiState,
    onSelectProperty: (String) -> Unit,
    onAddProperty: (String, String) -> Unit,
    onSelectDefect: (String) -> Unit,
    onDeleteDefect: (DefectRecord) -> Unit,
    onLogFirstDefect: () -> Unit,
    onAddFollowUp: (DefectRecord, Double, String) -> Unit,
    onExportCsv: () -> Unit,
    onExportPlainText: () -> Unit,
    onExportPdf: () -> Unit,
    onBackupJson: () -> Unit,
    onImportJson: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddPropertyDialog by rememberSaveable { mutableStateOf(false) }
    var showImportDialog by rememberSaveable { mutableStateOf(false) }
    var followUpTarget by remember { mutableStateOf<DefectRecord?>(null) }
    var deleteConfirmTarget by remember { mutableStateOf<DefectRecord?>(null) }

    LazyColumn(
        modifier = modifier
            .padding(16.dp)
            .testTag("clipboard_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            PropertySelectorCard(
                uiState = uiState,
                onSelectProperty = onSelectProperty,
                onOpenAddProperty = { showAddPropertyDialog = true },
            )
        }

        item {
            ExportActionsCard(
                isPro = uiState.entitlement.isPro,
                hasDefects = uiState.defects.isNotEmpty(),
                onExportCsv = onExportCsv,
                onExportPlainText = onExportPlainText,
                onExportPdf = onExportPdf,
                onBackupJson = onBackupJson,
                onOpenImportJson = { showImportDialog = true },
            )
        }

        if (uiState.defects.isEmpty()) {
            item {
                EmptyClipboardCard(onLogFirstDefect = onLogFirstDefect)
            }
        } else {
            itemsIndexed(uiState.defects, key = { _, item -> item.id }) { index, defect ->
                DefectLogCard(
                    index = index,
                    defect = defect,
                    revisions = uiState.revisionsByDefectId[defect.id].orEmpty(),
                    isSelected = uiState.selectedDefectForPane?.id == defect.id,
                    isPro = uiState.entitlement.isPro,
                    onClick = { onSelectDefect(defect.id) },
                    onAddFollowUp = { followUpTarget = defect },
                    onRequestDelete = { deleteConfirmTarget = defect },
                )
            }
        }
    }

    ClipboardDialogsHost(
        showAddPropertyDialog = showAddPropertyDialog,
        showImportDialog = showImportDialog,
        followUpTarget = followUpTarget,
        deleteConfirmTarget = deleteConfirmTarget,
        onDismissAddProperty = { showAddPropertyDialog = false },
        onAddProperty = { name, note ->
            showAddPropertyDialog = false
            onAddProperty(name, note)
        },
        onDismissImport = { showImportDialog = false },
        onImportJson = { jsonText ->
            showImportDialog = false
            onImportJson(jsonText)
        },
        onDismissFollowUp = { followUpTarget = null },
        onSaveFollowUp = { target, newWidth, note ->
            followUpTarget = null
            onAddFollowUp(target, newWidth, note)
        },
        onDismissDelete = { deleteConfirmTarget = null },
        onConfirmDelete = { target ->
            deleteConfirmTarget = null
            onDeleteDefect(target)
        },
    )
}

@Composable
private fun ClipboardDialogsHost(
    showAddPropertyDialog: Boolean,
    showImportDialog: Boolean,
    followUpTarget: DefectRecord?,
    deleteConfirmTarget: DefectRecord?,
    onDismissAddProperty: () -> Unit,
    onAddProperty: (String, String) -> Unit,
    onDismissImport: () -> Unit,
    onImportJson: (String) -> Unit,
    onDismissFollowUp: () -> Unit,
    onSaveFollowUp: (DefectRecord, Double, String) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: (DefectRecord) -> Unit,
) {
    if (showAddPropertyDialog) {
        AddPropertyDialog(onDismiss = onDismissAddProperty, onConfirm = onAddProperty)
    }
    if (showImportDialog) {
        ImportBackupDialog(onDismiss = onDismissImport, onImport = onImportJson)
    }
    followUpTarget?.let { target ->
        FollowUpMeasurementDialog(
            defect = target,
            onDismiss = onDismissFollowUp,
            onSave = { newWidth, note -> onSaveFollowUp(target, newWidth, note) },
        )
    }
    deleteConfirmTarget?.let { target ->
        DeleteDefectConfirmDialog(
            defect = target,
            onDismiss = onDismissDelete,
            onConfirm = { onConfirmDelete(target) },
        )
    }
}

@Composable
private fun DeleteDefectConfirmDialog(
    defect: DefectRecord,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.clipboard_delete_title)) },
        text = { Text(stringResource(R.string.clipboard_delete_message, defect.roomName, defect.widthMm.toString())) },
        confirmButton = {
            Button(onClick = onConfirm, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PropertySelectorCard(
    uiState: CrackGaugeUiState,
    onSelectProperty: (String) -> Unit,
    onOpenAddProperty: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.clipboard_property_title), style = MaterialTheme.typography.titleMedium)
                OutlinedButton(
                    onClick = onOpenAddProperty,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("clipboard_add_property_button"),
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    val labelRes = if (uiState.entitlement.isPro) {
                        R.string.clipboard_new_property
                    } else {
                        R.string.clipboard_new_property_pro
                    }
                    Text(" " + stringResource(labelRes))
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                uiState.properties.forEach { prop ->
                    FilterChip(
                        selected = prop.id == uiState.activeProperty?.id,
                        onClick = { onSelectProperty(prop.id) },
                        label = { Text(prop.name) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("clipboard_property_chip"),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExportActionsCard(
    isPro: Boolean,
    hasDefects: Boolean,
    onExportCsv: () -> Unit,
    onExportPlainText: () -> Unit,
    onExportPdf: () -> Unit,
    onBackupJson: () -> Unit,
    onOpenImportJson: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.clipboard_exports_title), style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportCsv,
                    enabled = hasDefects,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("clipboard_export_csv_button"),
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = null)
                    Text(" " + stringResource(R.string.clipboard_export_csv))
                }
                OutlinedButton(
                    onClick = onExportPlainText,
                    enabled = hasDefects,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("clipboard_export_text_button"),
                ) {
                    Icon(Icons.Default.Description, contentDescription = null)
                    Text(" " + stringResource(R.string.clipboard_export_text))
                }
                Button(
                    onClick = onExportPdf,
                    enabled = hasDefects,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("clipboard_export_pdf_button"),
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    val pdfRes = if (isPro) R.string.clipboard_export_pdf else R.string.clipboard_export_pdf_pro
                    Text(" " + stringResource(pdfRes))
                }
                OutlinedButton(
                    onClick = onBackupJson,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("clipboard_backup_json_button"),
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Text(" " + stringResource(R.string.clipboard_backup_json))
                }
                TextButton(
                    onClick = onOpenImportJson,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.clipboard_import_json))
                }
            }
        }
    }
}

@Composable
private fun EmptyClipboardCard(onLogFirstDefect: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("clipboard_empty_state"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.clipboard_empty_title), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.clipboard_empty_body),
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = onLogFirstDefect,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("clipboard_empty_cta"),
            ) {
                Text(stringResource(R.string.clipboard_empty_cta))
            }
        }
    }
}

@Composable
private fun DefectLogCard(
    index: Int,
    defect: DefectRecord,
    revisions: List<DefectRevision>,
    isSelected: Boolean,
    isPro: Boolean,
    onClick: () -> Unit,
    onAddFollowUp: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("clipboard_defect_card_$index"),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) scheme.surfaceContainerHigh else scheme.surfaceContainer,
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) scheme.primary else scheme.outlineVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(defect.roomName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${defect.widthMm} mm · ${defect.shearAngleDeg}° · ${defect.orientation.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.primary,
                    )
                }
                Surface(
                    color = scheme.primaryContainer,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = defect.tier.shortCode,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = "${defect.substrate.label} | ${defect.stainSignature.label} | Risk ${defect.riskScore}/100",
                style = MaterialTheme.typography.bodyMedium,
            )

            DefectGrowthSummary(revisions = revisions)
            if (defect.notes.isNotBlank()) {
                Text(defect.notes, style = MaterialTheme.typography.bodyMedium)
            }
            DefectCardFooter(
                isPro = isPro,
                onAddFollowUp = onAddFollowUp,
                onRequestDelete = onRequestDelete,
            )
        }
    }
}

@Composable
private fun DefectGrowthSummary(revisions: List<DefectRevision>) {
    if (revisions.size < 2) return
    val first = revisions.first()
    val last = revisions.last()
    val growth = StructuralTriageEngine.compareGrowth(
        baselineWidthMm = first.measuredWidthMm,
        baselineEpochMs = first.recordedAtEpochMs,
        followUpWidthMm = last.measuredWidthMm,
        followUpEpochMs = last.recordedAtEpochMs,
    )
    Text(
        text = stringResource(R.string.clipboard_timeline_line, revisions.size, growth.summary),
        style = MaterialTheme.typography.labelSmall,
        color = if (growth.isAccelerating) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.secondary
        },
    )
}

@Composable
private fun DefectCardFooter(
    isPro: Boolean,
    onAddFollowUp: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = onAddFollowUp,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null)
            val labelRes = if (isPro) R.string.clipboard_remeasure_width else R.string.clipboard_remeasure_pro
            Text(" " + stringResource(labelRes))
        }
        IconButton(
            onClick = onRequestDelete,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.action_delete))
        }
    }
}

@Composable
private fun AddPropertyDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.clipboard_add_property_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.clipboard_property_name_label)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.clipboard_property_note_label)) },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, note) },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun FollowUpMeasurementDialog(
    defect: DefectRecord,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit,
) {
    var widthText by rememberSaveable { mutableStateOf(defect.widthMm.toString()) }
    var noteText by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.clipboard_remeasure_title, defect.roomName)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = widthText,
                    onValueChange = { widthText = it },
                    label = { Text(stringResource(R.string.clipboard_current_width_label)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(stringResource(R.string.clipboard_telltale_note_label)) },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = widthText.toDoubleOrNull() ?: defect.widthMm
                    val rounded = (parsed * 10.0).roundToInt() / 10.0
                    onSave(rounded, noteText)
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.clipboard_save_check))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun ImportBackupDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit,
) {
    var jsonText by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.clipboard_import_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = jsonText,
                    onValueChange = { jsonText = it },
                    label = { Text(stringResource(R.string.clipboard_import_label)) },
                    minLines = 4,
                    maxLines = 8,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(jsonText) },
                enabled = jsonText.isNotBlank(),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_import))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
