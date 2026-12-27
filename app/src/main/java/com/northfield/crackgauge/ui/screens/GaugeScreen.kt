package com.northfield.crackgauge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.crackgauge.R
import com.northfield.crackgauge.domain.AiPhotoTriageResult
import com.northfield.crackgauge.domain.CrackOrientation
import com.northfield.crackgauge.domain.StainSignature
import com.northfield.crackgauge.domain.SubstrateType
import com.northfield.crackgauge.domain.TriageAssessment
import com.northfield.crackgauge.domain.TriageTier
import com.northfield.crackgauge.ui.CrackGaugeUiState
import com.northfield.crackgauge.ui.GaugeDraftState
import com.northfield.crackgauge.ui.components.CrackCardGaugeCanvas
import com.northfield.crackgauge.ui.theme.MetricDisplayStyle
import kotlin.math.roundToInt

@Composable
fun GaugeScreen(
    uiState: CrackGaugeUiState,
    onWidthChanged: (Double) -> Unit,
    onShearAngleChanged: (Int) -> Unit,
    onOrientationSelected: (CrackOrientation) -> Unit,
    onSubstrateSelected: (SubstrateType) -> Unit,
    onStainSelected: (StainSignature) -> Unit,
    onOffsetChanged: (Double) -> Unit,
    onActiveMoistureChanged: (Boolean) -> Unit,
    onRoomNameChanged: (String) -> Unit,
    onNotesChanged: (String) -> Unit,
    onOpenCamera: () -> Unit,
    onRunAiTriage: () -> Unit,
    onSaveDefect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TriageVerdictCard(
            assessment = uiState.assessment,
            widthMm = uiState.draft.widthMm,
            preferMetric = uiState.preferences.preferMetricUnits,
        )

        CrackCardGaugeCanvas(
            widthMm = uiState.draft.widthMm,
            shearAngleDeg = uiState.draft.shearAngleDeg,
            orientation = uiState.draft.orientation,
            preferMetric = uiState.preferences.preferMetricUnits,
            onWidthChanged = onWidthChanged,
        )

        GaugeCalibratorControls(
            draft = uiState.draft,
            onWidthChanged = onWidthChanged,
            onShearAngleChanged = onShearAngleChanged,
            onOffsetChanged = onOffsetChanged,
            onActiveMoistureChanged = onActiveMoistureChanged,
        )

        ClassificationSelectors(
            draft = uiState.draft,
            onOrientationSelected = onOrientationSelected,
            onSubstrateSelected = onSubstrateSelected,
            onStainSelected = onStainSelected,
        )

        RoomLogAndActionsCard(
            draft = uiState.draft,
            isPro = uiState.entitlement.isPro,
            isAiRunning = uiState.isAiRunning,
            onRoomNameChanged = onRoomNameChanged,
            onNotesChanged = onNotesChanged,
            onOpenCamera = onOpenCamera,
            onRunAiTriage = onRunAiTriage,
            onSaveDefect = onSaveDefect,
        )

        uiState.aiResult?.let { aiResult ->
            AiTriageResultCard(result = aiResult)
        }
    }
}

@Composable
fun TriageVerdictCard(
    assessment: TriageAssessment,
    widthMm: Double,
    preferMetric: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val (containerColor, contentColor) = when (assessment.tier) {
        TriageTier.URGENT_ENGINEER -> scheme.errorContainer to scheme.onErrorContainer
        TriageTier.SPECIALIST_REVIEW -> scheme.primaryContainer to scheme.onPrimaryContainer
        TriageTier.ACTIVE_MONITOR -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        TriageTier.PREVENTIVE_SEAL -> scheme.secondaryContainer to scheme.onSecondaryContainer
        TriageTier.COSMETIC_MONITOR -> scheme.surfaceContainerHigh to scheme.onSurface
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor, contentColor = contentColor),
        border = BorderStroke(1.dp, scheme.outlineVariant),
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
                Surface(
                    color = scheme.surface,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = assessment.tier.shortCode,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurface,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("triage_tier_badge"),
                    )
                }
                val metricStr = if (preferMetric) {
                    "${formatOneDecimal(widthMm)} mm"
                } else {
                    "${formatThreeDecimals(widthMm / 25.4)} in"
                }
                Text(
                    text = "$metricStr · RISK ${assessment.riskScore}/100",
                    style = MetricDisplayStyle,
                    modifier = Modifier.testTag("triage_risk_score"),
                )
            }

            Text(
                text = assessment.headline,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.testTag("triage_headline"),
            )
            Text(
                text = assessment.recommendedAction,
                style = MaterialTheme.typography.bodyMedium,
            )
            HorizontalDivider(color = contentColor.copy(alpha = 0.2f))
            Text(
                text = stringResource(R.string.gauge_buyer_question_prefix, assessment.buyerNegotiationQuestion),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.triage_disclaimer),
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GaugeCalibratorControls(
    draft: GaugeDraftState,
    onWidthChanged: (Double) -> Unit,
    onShearAngleChanged: (Int) -> Unit,
    onOffsetChanged: (Double) -> Unit,
    onActiveMoistureChanged: (Boolean) -> Unit,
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
            Text(
                text = stringResource(R.string.gauge_calibrator_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.gauge_crack_width_label, formatOneDecimal(draft.widthMm)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Slider(
                value = draft.widthMm.toFloat(),
                onValueChange = { raw ->
                    onWidthChanged(((raw * 10f).roundToInt() / 10.0))
                },
                valueRange = 0.2f..10.0f,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gauge_width_slider"),
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PresetChip(stringResource(R.string.preset_hairline), draft.widthMm < 0.6, "gauge_preset_0_4") {
                    onWidthChanged(0.4)
                }
                PresetChip(stringResource(R.string.preset_moderate), draft.widthMm in 1.5..2.2, "gauge_preset_1_8") {
                    onWidthChanged(1.8)
                }
                PresetChip(stringResource(R.string.preset_wide), draft.widthMm >= 3.8, "gauge_preset_4_2") {
                    onWidthChanged(4.2)
                }
            }

            Text(
                text = stringResource(
                    R.string.gauge_shear_offset_label,
                    draft.shearAngleDeg,
                    formatOneDecimal(draft.differentialOffsetMm),
                ),
                style = MaterialTheme.typography.labelMedium,
            )
            AngleOffsetAndMoistureBlock(
                shearAngleDeg = draft.shearAngleDeg,
                differentialOffsetMm = draft.differentialOffsetMm,
                activeMoistureBeading = draft.activeMoistureBeading,
                onShearAngleChanged = onShearAngleChanged,
                onOffsetChanged = onOffsetChanged,
                onActiveMoistureChanged = onActiveMoistureChanged,
            )
        }
    }
}

@Composable
private fun AngleOffsetAndMoistureBlock(
    shearAngleDeg: Int,
    differentialOffsetMm: Double,
    activeMoistureBeading: Boolean,
    onShearAngleChanged: (Int) -> Unit,
    onOffsetChanged: (Double) -> Unit,
    onActiveMoistureChanged: (Boolean) -> Unit,
) {
    Slider(
        value = shearAngleDeg.toFloat(),
        onValueChange = { onShearAngleChanged(it.roundToInt()) },
        valueRange = 0f..90f,
        modifier = Modifier.fillMaxWidth(),
    )
    Slider(
        value = differentialOffsetMm.toFloat(),
        onValueChange = { raw ->
            onOffsetChanged(((raw * 10f).roundToInt() / 10.0))
        },
        valueRange = 0f..8f,
        modifier = Modifier.fillMaxWidth(),
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.gauge_active_moisture_label),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = activeMoistureBeading,
            onCheckedChange = onActiveMoistureChanged,
            modifier = Modifier.testTag("gauge_moisture_switch"),
        )
    }
}

@Composable
private fun PresetChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(tag),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClassificationSelectors(
    draft: GaugeDraftState,
    onOrientationSelected: (CrackOrientation) -> Unit,
    onSubstrateSelected: (SubstrateType) -> Unit,
    onStainSelected: (StainSignature) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.gauge_orientation_label), style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CrackOrientation.entries.forEach { item ->
                    FilterChip(
                        selected = draft.orientation == item,
                        onClick = { onOrientationSelected(item) },
                        label = { Text(item.label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("gauge_orientation_${item.name}"),
                    )
                }
            }

            Text(stringResource(R.string.gauge_substrate_label), style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SubstrateType.entries.forEach { item ->
                    FilterChip(
                        selected = draft.substrate == item,
                        onClick = { onSubstrateSelected(item) },
                        label = { Text(item.label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("gauge_substrate_${item.name}"),
                    )
                }
            }

            Text(stringResource(R.string.gauge_stain_label), style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StainSignature.entries.forEach { item ->
                    FilterChip(
                        selected = draft.stainSignature == item,
                        onClick = { onStainSelected(item) },
                        label = { Text(item.label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("gauge_stain_${item.name}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun RoomLogAndActionsCard(
    draft: GaugeDraftState,
    isPro: Boolean,
    isAiRunning: Boolean,
    onRoomNameChanged: (String) -> Unit,
    onNotesChanged: (String) -> Unit,
    onOpenCamera: () -> Unit,
    onRunAiTriage: () -> Unit,
    onSaveDefect: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.gauge_log_defect_title), style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = draft.roomName,
                onValueChange = onRoomNameChanged,
                label = { Text(stringResource(R.string.gauge_room_label)) },
                placeholder = { Text(stringResource(R.string.gauge_room_placeholder)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gauge_room_input"),
            )
            OutlinedTextField(
                value = draft.notes,
                onValueChange = onNotesChanged,
                label = { Text(stringResource(R.string.gauge_notes_label)) },
                placeholder = { Text(stringResource(R.string.gauge_notes_placeholder)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gauge_notes_input"),
            )

            if (draft.attachedPhotoPath != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = stringResource(R.string.gauge_photo_attached),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            RoomActionButtons(
                isPro = isPro,
                isAiRunning = isAiRunning,
                onOpenCamera = onOpenCamera,
                onRunAiTriage = onRunAiTriage,
                onSaveDefect = onSaveDefect,
            )
        }
    }
}

@Composable
private fun RoomActionButtons(
    isPro: Boolean,
    isAiRunning: Boolean,
    onOpenCamera: () -> Unit,
    onRunAiTriage: () -> Unit,
    onSaveDefect: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onOpenCamera,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("gauge_camera_button"),
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Text(" ${stringResource(R.string.gauge_open_macro_reticle)}")
        }

        OutlinedButton(
            onClick = onRunAiTriage,
            enabled = !isAiRunning,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("gauge_ai_triage_button"),
        ) {
            if (isAiRunning) {
                CircularProgressIndicator(strokeWidth = 2.dp)
            } else {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                val aiLabel = if (isPro) {
                    stringResource(R.string.gauge_ai_photo_triage)
                } else {
                    stringResource(R.string.gauge_ai_triage_pro)
                }
                Text(" $aiLabel")
            }
        }
    }

    Button(
        onClick = onSaveDefect,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("gauge_save_defect_button"),
    ) {
        Icon(Icons.Default.BookmarkAdd, contentDescription = null)
        Text(" ${stringResource(R.string.gauge_save_defect_cta)}")
    }
}

@Composable
private fun AiTriageResultCard(result: AiPhotoTriageResult) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_result_card"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    if (result.isLiveGemini) Icons.Default.AutoAwesome else Icons.Default.Warning,
                    contentDescription = null,
                )
                Text(result.sourceLabel, style = MaterialTheme.typography.labelLarge)
            }
            Text(
                text = stringResource(R.string.gauge_ai_geometry_line, result.observedGeometry),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = stringResource(R.string.gauge_ai_stain_line, result.stainInterpretation),
                style = MaterialTheme.typography.bodyMedium,
            )
            result.riskFactors.forEach { factor ->
                Text("• $factor", style = MaterialTheme.typography.bodyMedium)
            }
            HorizontalDivider()
            Text(
                text = stringResource(R.string.gauge_ai_next_step_line, result.recommendedNextStep),
                style = MaterialTheme.typography.labelLarge,
            )
            result.buyerQuestions.forEach { q ->
                Text("? $q", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun formatOneDecimal(value: Double): String {
    val rounded = (value * 10.0).roundToInt() / 10.0
    return rounded.toString()
}

private fun formatThreeDecimals(value: Double): String {
    val rounded = (value * 1000.0).roundToInt() / 1000.0
    return rounded.toString()
}
