package com.northfield.crackgauge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.crackgauge.R
import com.northfield.crackgauge.domain.CrackOrientation
import com.northfield.crackgauge.domain.CrackWidthBand
import com.northfield.crackgauge.domain.StainSignature

private enum class FieldKeySection(val label: String) {
    ALL("All Guides"),
    WIDTH_BANDS("Width Bands"),
    ORIENTATIONS("Crack Patterns"),
    STAINS("Efflorescence vs. Leaks"),
}

private data class FieldKeyEntry(
    val section: FieldKeySection,
    val title: String,
    val badge: String,
    val body: String,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FieldKeyScreen(modifier: Modifier = Modifier) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedSectionName by rememberSaveable { mutableStateOf(FieldKeySection.ALL.name) }
    val selectedSection = FieldKeySection.entries.firstOrNull { it.name == selectedSectionName }
        ?: FieldKeySection.ALL

    val entries = remember { buildFieldKeyEntries() }
    val filtered = remember(query, selectedSection, entries) {
        entries.filter { entry ->
            val matchesSection = selectedSection == FieldKeySection.ALL || entry.section == selectedSection
            val q = query.trim()
            val matchesQuery = q.isBlank() ||
                entry.title.contains(q, ignoreCase = true) ||
                entry.body.contains(q, ignoreCase = true)
            matchesSection && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.field_key_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(stringResource(R.string.field_key_search_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("field_key_search_input"),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FieldKeySection.entries.forEach { section ->
                        FilterChip(
                            selected = selectedSection == section,
                            onClick = { selectedSectionName = section.name },
                            label = { Text(section.label) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("field_key_filter_${section.name}"),
                        )
                    }
                }
            }
        }

        items(filtered, key = { "${it.section.name}_${it.title}" }) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = item.badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                    Text(item.body, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

private fun buildFieldKeyEntries(): List<FieldKeyEntry> {
    val bands = CrackWidthBand.entries.map { band ->
        FieldKeyEntry(
            section = FieldKeySection.WIDTH_BANDS,
            title = "${band.label} (${band.rangeLabel})",
            badge = "WIDTH BAND",
            body = when (band) {
                CrackWidthBand.HAIRLINE_LT_0_5 ->
                    "Typical concrete curing or drywall tape shrinkage; monitor seasonally."
                CrackWidthBand.FINE_0_5_TO_1_5 ->
                    "Fine crack; seal exterior exposure and watch for seasonal widening."
                CrackWidthBand.MODERATE_1_5_TO_3_0 ->
                    "Moderate opening; install a tell-tale gauge and check exterior drainage."
                CrackWidthBand.WIDE_3_0_TO_5_0 ->
                    "Wide structural/settlement indicator; seek foundation contractor evaluation."
                CrackWidthBand.SEVERE_GT_5_0 ->
                    "Severe separation; recommend licensed Structural Engineer (PE) review."
            },
        )
    }

    val patterns = CrackOrientation.entries.map { pattern ->
        FieldKeyEntry(
            section = FieldKeySection.ORIENTATIONS,
            title = pattern.label,
            badge = "PATTERN · ${pattern.defaultAngleDeg}°",
            body = pattern.mechanismSummary,
        )
    }

    val stains = StainSignature.entries.map { stain ->
        FieldKeyEntry(
            section = FieldKeySection.STAINS,
            title = stain.label,
            badge = "STAIN CLUE",
            body = stain.moistureHint,
        )
    }

    return bands + patterns + stains
}
