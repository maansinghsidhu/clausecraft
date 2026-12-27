package com.northfield.clausecraft.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.clausecraft.R
import com.northfield.clausecraft.domain.ClauseFinding
import com.northfield.clausecraft.domain.DealSimulationInput
import com.northfield.clausecraft.domain.DealSimulationResult
import com.northfield.clausecraft.domain.RiskSeverity
import com.northfield.clausecraft.domain.ScopeCreepCalculator
import com.northfield.clausecraft.ui.theme.tabular
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun ContractRiskHeatstrip(
    findings: List<ClauseFinding>,
    selectedPillarCode: String?,
    onSelectFinding: (ClauseFinding) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.risk_heatstrip_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.risk_heatstrip_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("risk_heatstrip_row"),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            findings.forEach { finding ->
                val isSelected = finding.clauseCode == selectedPillarCode
                val cellColor by animateColorAsState(
                    targetValue = when (finding.severity) {
                        RiskSeverity.SAFE -> MaterialTheme.colorScheme.secondary
                        RiskSeverity.CAUTION -> MaterialTheme.colorScheme.tertiary
                        RiskSeverity.TRAP -> MaterialTheme.colorScheme.error
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "heatCellColor",
                )
                val borderColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Transparent
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(cellColor.copy(alpha = if (isSelected) 1f else 0.85f))
                        .border(
                            width = if (isSelected) 2.5.dp else 0.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable { onSelectFinding(finding) }
                        .testTag("heatstrip_${finding.clauseCode}"),
                    contentAlignment = Alignment.Center,
                ) {
                    val labelColor = when (finding.severity) {
                        RiskSeverity.SAFE -> MaterialTheme.colorScheme.onSecondary
                        RiskSeverity.CAUTION -> MaterialTheme.colorScheme.onTertiary
                        RiskSeverity.TRAP -> MaterialTheme.colorScheme.onError
                    }
                    Text(
                        text = finding.clauseCode.removePrefix("CL-"),
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = labelColor,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScopeCreepYieldSimulatorCard(
    simulation: DealSimulationResult,
    simulationInput: DealSimulationInput,
    onUpdateRevisions: (Int) -> Unit,
    onUpdateNetDays: (Int) -> Unit,
    onUpdateFeeUsd: (Double) -> Unit,
    onUpdateHours: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val animatedEffectiveRate by animateFloatAsState(
        targetValue = simulation.effectiveHourlyRate.toFloat(),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
        label = "effectiveRateAnim",
    )

    var lastTickRevs by remember(simulationInput.projectedRevisions) {
        mutableIntStateOf(simulationInput.projectedRevisions)
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val safeColor = MaterialTheme.colorScheme.secondary
    val cautionColor = MaterialTheme.colorScheme.tertiary
    val trapColor = MaterialTheme.colorScheme.error
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.yield_curve_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.yield_curve_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (animatedEffectiveRate >= simulation.breakEvenRate) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                ) {
                    Text(
                        text = stringResource(R.string.rate_per_hour, animatedEffectiveRate.roundToInt()),
                        style = MaterialTheme.typography.titleMedium.tabular(),
                        color = if (animatedEffectiveRate >= simulation.breakEvenRate) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("text_effective_rate"),
                    )
                }
            }

            val canvasDesc = stringResource(
                R.string.yield_curve_subtitle,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .border(1.dp, gridColor, RoundedCornerShape(14.dp))
                    .semantics { contentDescription = canvasDesc }
                    .testTag("canvas_yield_curve")
                    .pointerInput(simulationInput) {
                        detectTapGestures { offset ->
                            val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            val newRev = (frac * ScopeCreepCalculator.MAX_CURVE_REVISIONS).roundToInt()
                            if (newRev != lastTickRevs) {
                                lastTickRevs = newRev
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateRevisions(newRev)
                            }
                        }
                    }
                    .pointerInput(simulationInput) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            val newRev = (frac * ScopeCreepCalculator.MAX_CURVE_REVISIONS).roundToInt()
                            if (newRev != lastTickRevs) {
                                lastTickRevs = newRev
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateRevisions(newRev)
                            }
                            if (kotlin.math.abs(dragAmount.y) > 8f) {
                                val deltaDays = if (dragAmount.y < 0) -5 else 5
                                val nextDays = (simulationInput.netDays + deltaDays).coerceIn(0, 90)
                                onUpdateNetDays(nextDays)
                            }
                        }
                    },
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                ) {
                    val points = simulation.yieldCurve
                    if (points.isEmpty()) return@Canvas

                    val maxRate = max(
                        points.maxOf { it.effectiveHourlyRate },
                        simulation.breakEvenRate * 1.25,
                    ).coerceAtLeast(40.0).toFloat()

                    val width = size.width
                    val height = size.height

                    // Horizontal reference grid lines
                    for (step in 1..3) {
                        val yPos = height * (step / 4f)
                        drawLine(
                            color = gridColor.copy(alpha = 0.6f),
                            start = Offset(0f, yPos),
                            end = Offset(width, yPos),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }

                    // Target break-even rate dashed floor
                    val breakY = (1f - (simulation.breakEvenRate.toFloat() / maxRate).coerceIn(0f, 1f)) * height
                    drawLine(
                        color = cautionColor,
                        start = Offset(0f, breakY),
                        end = Offset(width, breakY),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                    )

                    val coords = points.mapIndexed { idx, pt ->
                        val x = (idx.toFloat() / (points.size - 1).coerceAtLeast(1)) * width
                        val y = (1f - (pt.netDaysAdjustedRate.toFloat() / maxRate).coerceIn(0f, 1f)) * height
                        Offset(x, y)
                    }

                    val fillPath = Path().apply {
                        moveTo(coords.first().x, height)
                        coords.forEach { pt -> lineTo(pt.x, pt.y) }
                        lineTo(coords.last().x, height)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.28f),
                                safeColor.copy(alpha = 0.04f),
                            ),
                        ),
                    )

                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            val prev = coords[i - 1]
                            val curr = coords[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }
                    drawPath(
                        path = linePath,
                        color = primaryColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                    )

                    // Active scrubbed revision marker
                    val clampedIdx = simulationInput.projectedRevisions
                        .coerceIn(0, coords.lastIndex)
                    val activePt = coords[clampedIdx]
                    drawLine(
                        color = primaryColor.copy(alpha = 0.45f),
                        start = Offset(activePt.x, 0f),
                        end = Offset(activePt.x, height),
                        strokeWidth = 1.5.dp.toPx(),
                    )
                    val activeRate = points[clampedIdx].netDaysAdjustedRate
                    val markerColor = if (activeRate >= simulation.breakEvenRate) safeColor else trapColor
                    drawCircle(
                        color = markerColor.copy(alpha = 0.25f),
                        radius = 12.dp.toPx(),
                        center = activePt,
                    )
                    drawCircle(
                        color = markerColor,
                        radius = 6.dp.toPx(),
                        center = activePt,
                    )
                }
            }

            // Tabular Metrics Row
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MetricPill(
                    label = stringResource(R.string.metric_worst_case_rate),
                    value = stringResource(R.string.rate_per_hour, simulation.worstCaseHourlyRate.roundToInt()),
                    modifier = Modifier.widthIn(min = 104.dp),
                )
                MetricPill(
                    label = stringResource(R.string.metric_kill_fee_payout),
                    value = stringResource(R.string.currency_usd, simulation.killFeePayoutUsd.roundToInt()),
                    modifier = Modifier.widthIn(min = 104.dp),
                )
                MetricPill(
                    label = stringResource(R.string.metric_cash_drag),
                    value = stringResource(R.string.percent_value, simulation.workingCapitalDragPercent.roundToInt()),
                    modifier = Modifier.widthIn(min = 104.dp),
                )
            }

            // Accessible Stepper Controls for Revisions & Net-Days
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StepperControl(
                    label = stringResource(R.string.revisions_label, simulationInput.projectedRevisions),
                    decContentDesc = stringResource(R.string.cd_decrease_revisions),
                    incContentDesc = stringResource(R.string.cd_increase_revisions),
                    decTag = "btn_rev_dec",
                    incTag = "btn_rev_inc",
                    valueTag = "text_revisions_count",
                    onDecrement = {
                        val next = (simulationInput.projectedRevisions - 1).coerceAtLeast(0)
                        onUpdateRevisions(next)
                    },
                    onIncrement = {
                        val next = (simulationInput.projectedRevisions + 1)
                            .coerceAtMost(ScopeCreepCalculator.MAX_CURVE_REVISIONS)
                        onUpdateRevisions(next)
                    },
                    modifier = Modifier.weight(1f),
                )

                StepperControl(
                    label = stringResource(R.string.net_days_label, simulationInput.netDays),
                    decContentDesc = stringResource(R.string.cd_decrease_net_days),
                    incContentDesc = stringResource(R.string.cd_increase_net_days),
                    decTag = "btn_net_dec",
                    incTag = "btn_net_inc",
                    valueTag = "text_net_days",
                    onDecrement = {
                        val next = (simulationInput.netDays - 15).coerceAtLeast(0)
                        onUpdateNetDays(next)
                    },
                    onIncrement = {
                        val next = (simulationInput.netDays + 15).coerceAtMost(90)
                        onUpdateNetDays(next)
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            // Fee and Estimated Hours Inputs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = simulationInput.baseFeeUsd.roundToInt().toString(),
                    onValueChange = { raw ->
                        raw.filter { it.isDigit() }.toDoubleOrNull()?.let { onUpdateFeeUsd(it) }
                    },
                    label = { Text(stringResource(R.string.fee_input_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyMedium.tabular(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_fee_usd"),
                )
                OutlinedTextField(
                    value = simulationInput.estimatedHours.roundToInt().toString(),
                    onValueChange = { raw ->
                        raw.filter { it.isDigit() }.toDoubleOrNull()?.let { onUpdateHours(it) }
                    },
                    label = { Text(stringResource(R.string.hours_input_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyMedium.tabular(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_est_hours"),
                )
            }
        }
    }
}

@Composable
private fun MetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.tabular(),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun StepperControl(
    label: String,
    decContentDesc: String,
    incContentDesc: String,
    decTag: String,
    incTag: String,
    valueTag: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag(valueTag),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalIconButton(
                    onClick = onDecrement,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag(decTag),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = decContentDesc,
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                FilledTonalIconButton(
                    onClick = onIncrement,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag(incTag),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = incContentDesc,
                    )
                }
            }
        }
    }
}
