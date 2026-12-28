package com.northfield.clausecraft.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.clausecraft.R
import com.northfield.clausecraft.data.ai.AiRedlinePacket

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun ProRedlinePacketSheet(
    isPro: Boolean,
    isLoading: Boolean,
    packet: AiRedlinePacket?,
    onRunAiAnalysis: () -> Unit,
    onExportPdfMemo: () -> Unit,
    onExportDocxMarkdown: () -> Unit,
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.ai_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("sheet_ai_title"),
            )

            if (!isPro) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.ai_pro_gate_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = stringResource(R.string.ai_pro_gate_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenPaywall()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_unlock_pro_from_ai"),
                        ) {
                            Text(stringResource(R.string.pro_badge_unlock))
                        }
                    }
                }
            } else {
                Button(
                    onClick = onRunAiAnalysis,
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_run_ai_redline"),
                ) {
                    Text(stringResource(R.string.ai_run_button))
                }

                if (isLoading) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = stringResource(R.string.ai_generating),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                if (packet != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (packet.isOfflineFallback) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                    ) {
                        Text(
                            text = if (packet.isOfflineFallback) {
                                stringResource(R.string.ai_offline_badge)
                            } else {
                                stringResource(R.string.ai_live_badge)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (packet.isOfflineFallback) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("badge_ai_mode"),
                        )
                    }

                    RedlineBlock(
                        title = packet.negotiationPriority,
                        body = packet.executiveSummary,
                    )
                    RedlineBlock(title = "IP Carve-Out", body = packet.ipCarveOutClause)
                    RedlineBlock(title = "Kill-Fee Insertion", body = packet.killFeeClause)
                    RedlineBlock(title = "Revision Cap", body = packet.revisionCapClause)
                    RedlineBlock(title = "Net-Payment Addendum", body = packet.netPaymentAddendum)

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilledTonalButton(
                            onClick = onExportPdfMemo,
                            modifier = Modifier
                                .widthIn(min = 140.dp)
                                .weight(1f)
                                .testTag("btn_export_pdf_memo"),
                        ) {
                            Text(stringResource(R.string.ai_export_pdf_button))
                        }
                        OutlinedButton(
                            onClick = onExportDocxMarkdown,
                            modifier = Modifier
                                .widthIn(min = 140.dp)
                                .weight(1f)
                                .testTag("btn_export_docx_md"),
                        ) {
                            Text(stringResource(R.string.ai_export_docx_md_button))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RedlineBlock(
    title: String,
    body: String,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
