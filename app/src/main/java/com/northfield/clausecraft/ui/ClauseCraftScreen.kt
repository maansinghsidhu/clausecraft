package com.northfield.clausecraft.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.clausecraft.R
import com.northfield.clausecraft.data.billing.BillingState
import com.northfield.clausecraft.data.billing.EntitlementTier
import com.northfield.clausecraft.data.local.ThemeMode
import com.northfield.clausecraft.data.local.UserPreferences
import com.northfield.clausecraft.data.sync.CloudSyncState
import com.northfield.clausecraft.domain.ContractScanResult
import com.northfield.clausecraft.domain.IndustryPreset
import com.northfield.clausecraft.domain.SampleContract
import com.northfield.clausecraft.domain.SampleContracts
import com.northfield.clausecraft.ui.components.ContractRiskHeatstrip
import com.northfield.clausecraft.ui.components.ContractVaultSheet
import com.northfield.clausecraft.ui.components.InlineClauseDrawerCard
import com.northfield.clausecraft.ui.components.PaywallSheet
import com.northfield.clausecraft.ui.components.ProRedlinePacketSheet
import com.northfield.clausecraft.ui.components.RiskHeatmapBottomSheet
import com.northfield.clausecraft.ui.components.ScopeCreepYieldSimulatorCard
import com.northfield.clausecraft.ui.components.SettingsSheet
import com.northfield.clausecraft.ui.theme.tabular

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ClauseCraftScreen(
    uiState: StudioUiState,
    savedContracts: List<ContractScanResult>,
    preferences: UserPreferences,
    billingState: BillingState,
    syncState: CloudSyncState,
    snackbarHostState: SnackbarHostState,
    onTitleChange: (String) -> Unit,
    onClientChange: (String) -> Unit,
    onTextChange: (String) -> Unit,
    onAnalyzeClick: () -> Unit,
    onLoadSample: (SampleContract) -> Unit,
    onImportPdfClick: () -> Unit,
    onImportPhotoClick: () -> Unit,
    onSaveVaultClick: () -> Unit,
    onExportSummaryClick: () -> Unit,
    onSelectPillar: (String) -> Unit,
    onFocusPillar: (String) -> Unit,
    onUpdateRevisions: (Int) -> Unit,
    onUpdateNetDays: (Int) -> Unit,
    onUpdateFeeUsd: (Double) -> Unit,
    onUpdateHours: (Double) -> Unit,
    onCopyCounterClause: (String) -> Unit,
    onSelectPreset: (IndustryPreset) -> Unit,
    onLoadSavedContract: (ContractScanResult) -> Unit,
    onDeleteSavedContract: (String) -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onRunAiAnalysis: () -> Unit,
    onExportPdfMemo: () -> Unit,
    onExportDocxMarkdown: () -> Unit,
    onPurchaseProduct: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugProPreview: (Boolean) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectLanguageTag: (String) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
) {
    var showHeatmapSheet by rememberSaveable { mutableStateOf(false) }
    var showVaultSheet by rememberSaveable { mutableStateOf(false) }
    var showAiSheet by rememberSaveable { mutableStateOf(false) }
    var showPaywallSheet by rememberSaveable { mutableStateOf(false) }
    var showSettingsSheet by rememberSaveable { mutableStateOf(false) }

    val isPro = billingState.tier == EntitlementTier.PRO

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            StudioTopBar(
                activeScan = uiState.activeScan,
                isPro = isPro,
                onOpenVault = { showVaultSheet = true },
                onOpenHeatmap = { showHeatmapSheet = true },
                onOpenPaywall = { showPaywallSheet = true },
                onOpenSettings = { showSettingsSheet = true },
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
        ) {
            val isWide = maxWidth >= 840.dp
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item {
                            DealScoreHeroCard(
                                scan = uiState.activeScan,
                                onSaveVaultClick = onSaveVaultClick,
                                onExportSummaryClick = onExportSummaryClick,
                                onOpenAiSheet = { showAiSheet = true },
                            )
                        }
                        item {
                            IntakeStudioCard(
                                uiState = uiState,
                                onTitleChange = onTitleChange,
                                onClientChange = onClientChange,
                                onTextChange = onTextChange,
                                onAnalyzeClick = onAnalyzeClick,
                                onLoadSample = onLoadSample,
                                onImportPdfClick = onImportPdfClick,
                                onImportPhotoClick = onImportPhotoClick,
                            )
                        }
                        item {
                            ScopeCreepYieldSimulatorCard(
                                simulation = uiState.activeScan.simulation,
                                simulationInput = uiState.activeScan.simulationInput,
                                onUpdateRevisions = onUpdateRevisions,
                                onUpdateNetDays = onUpdateNetDays,
                                onUpdateFeeUsd = onUpdateFeeUsd,
                                onUpdateHours = onUpdateHours,
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            ContractRiskHeatstrip(
                                findings = uiState.activeScan.findings,
                                selectedPillarCode = uiState.expandedClauseCode,
                                onSelectFinding = { onFocusPillar(it.clauseCode) },
                            )
                        }
                        items(
                            items = uiState.activeScan.findings,
                            key = { it.clauseCode },
                        ) { finding ->
                            InlineClauseDrawerCard(
                                finding = finding,
                                expanded = uiState.expandedClauseCode == finding.clauseCode,
                                onToggleExpand = { onSelectPillar(finding.clauseCode) },
                                onCopyCounterClause = onCopyCounterClause,
                                onOpenAiRedline = { showAiSheet = true },
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("studio_scroll_list"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        DealScoreHeroCard(
                            scan = uiState.activeScan,
                            onSaveVaultClick = onSaveVaultClick,
                            onExportSummaryClick = onExportSummaryClick,
                            onOpenAiSheet = { showAiSheet = true },
                        )
                    }
                    item {
                        ContractRiskHeatstrip(
                            findings = uiState.activeScan.findings,
                            selectedPillarCode = uiState.expandedClauseCode,
                            onSelectFinding = { onFocusPillar(it.clauseCode) },
                        )
                    }
                    item {
                        ScopeCreepYieldSimulatorCard(
                            simulation = uiState.activeScan.simulation,
                            simulationInput = uiState.activeScan.simulationInput,
                            onUpdateRevisions = onUpdateRevisions,
                            onUpdateNetDays = onUpdateNetDays,
                            onUpdateFeeUsd = onUpdateFeeUsd,
                            onUpdateHours = onUpdateHours,
                        )
                    }
                    item {
                        IntakeStudioCard(
                            uiState = uiState,
                            onTitleChange = onTitleChange,
                            onClientChange = onClientChange,
                            onTextChange = onTextChange,
                            onAnalyzeClick = onAnalyzeClick,
                            onLoadSample = onLoadSample,
                            onImportPdfClick = onImportPdfClick,
                            onImportPhotoClick = onImportPhotoClick,
                        )
                    }
                    items(
                        items = uiState.activeScan.findings,
                        key = { it.clauseCode },
                    ) { finding ->
                        InlineClauseDrawerCard(
                            finding = finding,
                            expanded = uiState.expandedClauseCode == finding.clauseCode,
                            onToggleExpand = { onSelectPillar(finding.clauseCode) },
                            onCopyCounterClause = onCopyCounterClause,
                            onOpenAiRedline = { showAiSheet = true },
                        )
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }

    if (showHeatmapSheet) {
        RiskHeatmapBottomSheet(
            activeScan = uiState.activeScan,
            selectedPreset = preferences.selectedPreset,
            savedContracts = savedContracts,
            isPro = isPro,
            onSelectPreset = onSelectPreset,
            onJumpToPillar = { onFocusPillar(it.clauseCode) },
            onOpenPaywall = { showPaywallSheet = true },
            onDismiss = { showHeatmapSheet = false },
        )
    }

    if (showVaultSheet) {
        ContractVaultSheet(
            contracts = savedContracts,
            onLoadContract = onLoadSavedContract,
            onDeleteContract = onDeleteSavedContract,
            onExportCsv = onExportCsv,
            onExportJson = onExportJson,
            onImportJson = onImportJson,
            onDismiss = { showVaultSheet = false },
        )
    }

    if (showAiSheet) {
        ProRedlinePacketSheet(
            isPro = isPro,
            isLoading = uiState.isAiLoading,
            packet = uiState.aiPacket,
            onRunAiAnalysis = onRunAiAnalysis,
            onExportPdfMemo = onExportPdfMemo,
            onExportDocxMarkdown = onExportDocxMarkdown,
            onOpenPaywall = { showPaywallSheet = true },
            onDismiss = { showAiSheet = false },
        )
    }

    if (showPaywallSheet) {
        PaywallSheet(
            billingState = billingState,
            onPurchaseProduct = onPurchaseProduct,
            onRestorePurchases = onRestorePurchases,
            onToggleDebugProPreview = onToggleDebugProPreview,
            onDismiss = { showPaywallSheet = false },
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            preferences = preferences,
            billingState = billingState,
            syncState = syncState,
            onSelectThemeMode = onSelectThemeMode,
            onToggleDynamicColor = onToggleDynamicColor,
            onSelectLanguageTag = onSelectLanguageTag,
            onToggleDebugProPreview = onToggleDebugProPreview,
            onSignInGoogle = onSignInGoogle,
            onSignOut = onSignOutGoogle,
            onSyncNow = onSyncNow,
            onOpenPrivacyPolicy = onOpenPrivacyPolicy,
            onDismiss = { showSettingsSheet = false },
        )
    }
}

@Composable
private fun StudioTopBar(
    activeScan: ContractScanResult,
    isPro: Boolean,
    onOpenVault: () -> Unit,
    onOpenHeatmap: () -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${activeScan.clientName} · ${activeScan.dealSafetyScore}/100",
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onOpenHeatmap,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_open_heatmap"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = stringResource(R.string.cd_open_heatmap),
                )
            }

            IconButton(
                onClick = onOpenVault,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_open_vault"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.FolderSpecial,
                    contentDescription = stringResource(R.string.cd_open_vault),
                )
            }

            FilledTonalButton(
                onClick = onOpenPaywall,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("btn_pro_pill"),
            ) {
                Text(
                    text = if (isPro) {
                        stringResource(R.string.pro_badge_active)
                    } else {
                        stringResource(R.string.pro_badge_unlock)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_open_settings"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.cd_open_settings),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DealScoreHeroCard(
    scan: ContractScanResult,
    onSaveVaultClick: () -> Unit,
    onExportSummaryClick: () -> Unit,
    onOpenAiSheet: () -> Unit,
) {
    val (badgeBg, badgeFg, gradeText) = when {
        scan.dealSafetyScore >= 75 -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            stringResource(R.string.grade_safe),
        )
        scan.dealSafetyScore >= 50 -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            stringResource(R.string.grade_caution),
        )
        else -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            stringResource(R.string.grade_trap),
        )
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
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
                        text = stringResource(R.string.deal_safety_score_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.score_out_of_100, scan.dealSafetyScore),
                        style = MaterialTheme.typography.displayLarge.tabular(),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("text_deal_safety_score"),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = badgeBg,
                ) {
                    Text(
                        text = gradeText,
                        style = MaterialTheme.typography.labelLarge,
                        color = badgeFg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("text_deal_grade"),
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onSaveVaultClick,
                    modifier = Modifier.testTag("btn_save_vault"),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(stringResource(R.string.save_vault_cta), modifier = Modifier.padding(start = 6.dp))
                }
                OutlinedButton(
                    onClick = onExportSummaryClick,
                    modifier = Modifier.testTag("btn_export_summary"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(stringResource(R.string.export_markdown_cta), modifier = Modifier.padding(start = 6.dp))
                }
                Button(
                    onClick = onOpenAiSheet,
                    modifier = Modifier.testTag("btn_open_ai_packet"),
                ) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(stringResource(R.string.ai_redline_cta), modifier = Modifier.padding(start = 6.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IntakeStudioCard(
    uiState: StudioUiState,
    onTitleChange: (String) -> Unit,
    onClientChange: (String) -> Unit,
    onTextChange: (String) -> Unit,
    onAnalyzeClick: () -> Unit,
    onLoadSample: (SampleContract) -> Unit,
    onImportPdfClick: () -> Unit,
    onImportPhotoClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.intake_section_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SampleContracts.all.forEach { sample ->
                    val label = when (sample.id) {
                        SampleContracts.ugcBrandTrap.id -> stringResource(R.string.sample_ugc_trap)
                        SampleContracts.designSow.id -> stringResource(R.string.sample_design_sow)
                        else -> stringResource(R.string.sample_balanced_msa)
                    }
                    FilterChip(
                        selected = uiState.activeScan.id == sample.id,
                        onClick = { onLoadSample(sample) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("chip_${sample.id}"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = uiState.contractTitle,
                    onValueChange = onTitleChange,
                    label = { Text(stringResource(R.string.contract_title_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_contract_title"),
                )
                OutlinedTextField(
                    value = uiState.clientName,
                    onValueChange = onClientChange,
                    label = { Text(stringResource(R.string.client_name_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_client_name"),
                )
            }

            OutlinedTextField(
                value = uiState.contractText,
                onValueChange = onTextChange,
                label = { Text(stringResource(R.string.contract_text_label)) },
                placeholder = { Text(stringResource(R.string.contract_text_hint)) },
                minLines = 4,
                maxLines = 7,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_contract_text"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onImportPdfClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_import_pdf"),
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(stringResource(R.string.import_pdf_cta), modifier = Modifier.padding(start = 6.dp))
                }
                OutlinedButton(
                    onClick = onImportPhotoClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_import_photo"),
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(stringResource(R.string.import_photo_cta), modifier = Modifier.padding(start = 6.dp))
                }
            }

            Button(
                onClick = onAnalyzeClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_analyze_contract"),
            ) {
                Text(stringResource(R.string.scan_cta))
            }
        }
    }
}
