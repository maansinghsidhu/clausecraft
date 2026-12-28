package com.northfield.clausecraft.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.clausecraft.R
import com.northfield.clausecraft.domain.ClauseFinding
import com.northfield.clausecraft.domain.ClausePillar
import com.northfield.clausecraft.domain.RiskSeverity

@Composable
fun pillarDisplayTitle(pillar: ClausePillar): String {
    return when (pillar) {
        ClausePillar.WORK_FOR_HIRE_IP -> stringResource(R.string.pillar_ip)
        ClausePillar.PERPETUAL_LICENSE -> stringResource(R.string.pillar_license)
        ClausePillar.KILL_FEE -> stringResource(R.string.pillar_kill_fee)
        ClausePillar.NET_PAYMENT_TERMS -> stringResource(R.string.pillar_net_terms)
        ClausePillar.NON_COMPETE_EXCLUSIVITY -> stringResource(R.string.pillar_non_compete)
        ClausePillar.UNLIMITED_REVISIONS -> stringResource(R.string.pillar_revisions)
        ClausePillar.INDEMNITY_CAP -> stringResource(R.string.pillar_indemnity)
        ClausePillar.PORTFOLIO_RIGHTS -> stringResource(R.string.pillar_portfolio)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InlineClauseDrawerCard(
    finding: ClauseFinding,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onCopyCounterClause: (String) -> Unit,
    onOpenAiRedline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = when (finding.severity) {
        RiskSeverity.SAFE -> SeverityBadgeStyle(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
            badgeColor = MaterialTheme.colorScheme.secondaryContainer,
            badgeTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
            severityLabel = stringResource(R.string.severity_safe),
        )
        RiskSeverity.CAUTION -> SeverityBadgeStyle(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f),
            badgeColor = MaterialTheme.colorScheme.tertiaryContainer,
            badgeTextColor = MaterialTheme.colorScheme.onTertiaryContainer,
            severityLabel = stringResource(R.string.severity_caution),
        )
        RiskSeverity.TRAP -> SeverityBadgeStyle(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
            badgeColor = MaterialTheme.colorScheme.errorContainer,
            badgeTextColor = MaterialTheme.colorScheme.onErrorContainer,
            severityLabel = stringResource(R.string.severity_trap),
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clause_card_${finding.clauseCode}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (expanded) 1.5.dp else 1.dp,
            color = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("clause_header_${finding.clauseCode}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = finding.clauseCode,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pillarDisplayTitle(finding.pillar),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = finding.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (expanded) 4 else 1,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = style.badgeColor,
                ) {
                    Text(
                        text = style.severityLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = style.badgeTextColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = stringResource(R.string.cd_expand_clause),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = style.containerColor,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.matched_excerpt_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "\"${finding.matchedExcerpt}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = finding.financialImpact,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.counter_clause_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = finding.counterClause,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onCopyCounterClause(finding.counterClause) },
                            modifier = Modifier
                                .widthIn(min = 136.dp)
                                .weight(1f)
                                .testTag("btn_copy_${finding.clauseCode}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_snippet),
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(R.string.copy_counter_clause),
                                modifier = Modifier.padding(start = 6.dp),
                            )
                        }
                        FilledTonalButton(
                            onClick = onOpenAiRedline,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier
                                .widthIn(min = 136.dp)
                                .weight(1f)
                                .testTag("btn_ai_redline_${finding.clauseCode}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(R.string.ai_redline_cta),
                                modifier = Modifier.padding(start = 6.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class SeverityBadgeStyle(
    val containerColor: androidx.compose.ui.graphics.Color,
    val badgeColor: androidx.compose.ui.graphics.Color,
    val badgeTextColor: androidx.compose.ui.graphics.Color,
    val severityLabel: String,
)
