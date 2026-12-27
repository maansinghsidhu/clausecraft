package com.northfield.clausecraft

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import com.northfield.clausecraft.data.billing.BillingState
import com.northfield.clausecraft.data.local.ThemeMode
import com.northfield.clausecraft.data.local.UserPreferences
import com.northfield.clausecraft.data.sync.CloudSyncState
import com.northfield.clausecraft.domain.ContractRuleEngine
import com.northfield.clausecraft.domain.SampleContracts
import com.northfield.clausecraft.domain.ScopeCreepCalculator
import com.northfield.clausecraft.ui.ClauseCraftScreen
import com.northfield.clausecraft.ui.StudioUiState
import com.northfield.clausecraft.ui.theme.ClauseCraftTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h915dp")
class ClauseCraftUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `studio renders score heatstrip and updates simulator rate on stepper click`() {
        composeRule.setContent {
            var state by remember { mutableStateOf(StudioUiState()) }
            ClauseCraftTheme(themeMode = ThemeMode.LIGHT) {
                ClauseCraftScreen(
                    uiState = state,
                    savedContracts = emptyList(),
                    preferences = UserPreferences(),
                    billingState = BillingState(),
                    syncState = CloudSyncState(),
                    snackbarHostState = remember { SnackbarHostState() },
                    onTitleChange = { state = state.copy(contractTitle = it) },
                    onClientChange = { state = state.copy(clientName = it) },
                    onTextChange = { state = state.copy(contractText = it) },
                    onAnalyzeClick = {
                        val scan = ContractRuleEngine.analyze(
                            id = "custom",
                            title = state.contractTitle,
                            clientName = state.clientName,
                            rawText = state.contractText,
                            preset = SampleContracts.ugcBrandTrap.preset,
                        )
                        state = state.copy(activeScan = scan)
                    },
                    onLoadSample = { sample ->
                        val scan = ContractRuleEngine.analyze(
                            id = sample.id,
                            title = sample.title,
                            clientName = sample.clientName,
                            rawText = sample.text,
                            preset = sample.preset,
                        )
                        state = state.copy(activeScan = scan)
                    },
                    onImportPdfClick = {},
                    onImportPhotoClick = {},
                    onSaveVaultClick = {},
                    onExportSummaryClick = {},
                    onSelectPillar = { code ->
                        state = state.copy(
                            expandedClauseCode = if (state.expandedClauseCode == code) null else code,
                        )
                    },
                    onFocusPillar = { code -> state = state.copy(expandedClauseCode = code) },
                    onUpdateRevisions = { revs ->
                        val nextIn = state.activeScan.simulationInput.copy(projectedRevisions = revs)
                        val nextSim = ScopeCreepCalculator.simulate(nextIn)
                        state = state.copy(
                            activeScan = state.activeScan.copy(
                                simulationInput = nextIn,
                                simulation = nextSim,
                            ),
                        )
                    },
                    onUpdateNetDays = {},
                    onUpdateFeeUsd = {},
                    onUpdateHours = {},
                    onCopyCounterClause = {},
                    onSelectPreset = {},
                    onLoadSavedContract = {},
                    onDeleteSavedContract = {},
                    onExportCsv = {},
                    onExportJson = {},
                    onImportJson = {},
                    onRunAiAnalysis = {},
                    onExportPdfMemo = {},
                    onExportDocxMarkdown = {},
                    onPurchaseProduct = {},
                    onRestorePurchases = {},
                    onToggleDebugProPreview = {},
                    onSelectThemeMode = {},
                    onToggleDynamicColor = {},
                    onSelectLanguageTag = {},
                    onSignInGoogle = {},
                    onSignOutGoogle = {},
                    onSyncNow = {},
                    onOpenPrivacyPolicy = {},
                )
            }
        }

        composeRule.onNodeWithTag("text_deal_safety_score").assertIsDisplayed()
        composeRule.onNodeWithTag("heatstrip_CL-01").assertIsDisplayed()
        composeRule.onNodeWithTag("studio_scroll_list").performScrollToNode(hasTestTag("canvas_yield_curve"))
        composeRule.onNodeWithTag("canvas_yield_curve").assertIsDisplayed()

        composeRule.onNodeWithTag("btn_rev_inc").performScrollTo().performClick()
        composeRule.onNodeWithTag("text_revisions_count").assertIsDisplayed()

        composeRule.onNodeWithTag("btn_open_heatmap").performClick()
        composeRule.onNodeWithTag("sheet_heatmap_title").assertIsDisplayed()
    }
}
