package com.northfield.clausecraft.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.clausecraft.R
import com.northfield.clausecraft.domain.ClauseFinding
import com.northfield.clausecraft.domain.ContractScanResult
import com.northfield.clausecraft.domain.IndustryPreset
import com.northfield.clausecraft.domain.RiskSeverity
import com.northfield.clausecraft.ui.theme.tabular
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun RiskHeatmapBottomSheet(
    activeScan: ContractScanResult,
    selectedPreset: IndustryPreset,
    savedContracts: List<ContractScanResult>,
    isPro: Boolean,
    onSelectPreset: (IndustryPreset) -> Unit,
    onJumpToPillar: (ClauseFinding) -> Unit,
    onOpenPaywall: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.heatmap_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("sheet_heatmap_title"),
            )

            Text(
                text = stringResource(R.string.industry_preset_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IndustryPreset.entries.forEach { preset ->
                    val label = when (preset) {
                        IndustryPreset.UGC_CREATOR -> stringResource(R.string.preset_ugc)
                        IndustryPreset.DESIGN_STUDIO -> stringResource(R.string.preset_design)
                        IndustryPreset.SOFTWARE_CONTRACTOR -> stringResource(R.string.preset_software)
                        IndustryPreset.CONSULTING -> stringResource(R.string.preset_consulting)
                    }
                    FilterChip(
                        selected = preset == selectedPreset,
                        onClick = { onSelectPreset(preset) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("preset_${preset.displayKey}"),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                activeScan.findings.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEach { finding ->
                            val (bg, fg) = when (finding.severity) {
                                RiskSeverity.SAFE ->
                                    MaterialTheme.colorScheme.secondaryContainer to
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                RiskSeverity.CAUTION ->
                                    MaterialTheme.colorScheme.tertiaryContainer to
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                RiskSeverity.TRAP ->
                                    MaterialTheme.colorScheme.errorContainer to
                                        MaterialTheme.colorScheme.onErrorContainer
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        onJumpToPillar(finding)
                                        onDismiss()
                                    }
                                    .testTag("heatmap_tile_${finding.clauseCode}"),
                                shape = RoundedCornerShape(14.dp),
                                color = bg,
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "${finding.clauseCode} · -${finding.scorePenalty}",
                                        style = MaterialTheme.typography.labelMedium.tabular(),
                                        color = fg,
                                    )
                                    Text(
                                        text = pillarDisplayTitle(finding.pillar),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = fg,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Historical Client-Terms Comparison Matrix (Pro)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.comparison_matrix_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (!isPro) {
                        Text(
                            text = stringResource(R.string.comparison_unlock_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable { onOpenPaywall() },
                        )
                    } else {
                        val rows = (listOf(activeScan) + savedContracts.filter { it.id != activeScan.id })
                            .take(4)
                        rows.forEach { deal ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = deal.clientName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${deal.dealSafetyScore}/100 · Net-${deal.paymentDueDays} · " +
                                        "$${deal.simulation.effectiveHourlyRate.roundToInt()}/hr",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
