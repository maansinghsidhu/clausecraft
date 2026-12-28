package com.northfield.clausecraft.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.clausecraft.data.ai.AiRedlinePacket
import com.northfield.clausecraft.data.ai.ContractAiAnalyzer
import com.northfield.clausecraft.data.billing.BillingRepository
import com.northfield.clausecraft.data.billing.BillingState
import com.northfield.clausecraft.data.billing.EntitlementTier
import com.northfield.clausecraft.data.export.ContractDocumentImporter
import com.northfield.clausecraft.data.export.RedlineMemoPdfExporter
import com.northfield.clausecraft.data.local.ClauseCraftDatabase
import com.northfield.clausecraft.data.local.ContractVaultRepository
import com.northfield.clausecraft.data.local.PreferencesRepository
import com.northfield.clausecraft.data.local.ThemeMode
import com.northfield.clausecraft.data.local.UserPreferences
import com.northfield.clausecraft.data.sync.CloudSyncRepository
import com.northfield.clausecraft.data.sync.CloudSyncState
import com.northfield.clausecraft.domain.ContractRuleEngine
import com.northfield.clausecraft.domain.ContractScanResult
import com.northfield.clausecraft.domain.DealSimulationInput
import com.northfield.clausecraft.domain.ExportFormatter
import com.northfield.clausecraft.domain.IndustryPreset
import com.northfield.clausecraft.domain.SampleContract
import com.northfield.clausecraft.domain.SampleContracts
import com.northfield.clausecraft.domain.ScopeCreepCalculator
import com.northfield.clausecraft.widget.DeadlineGlanceWidget
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface StudioUiEvent {
    data class ShowMessage(val message: String) : StudioUiEvent
    data class ShareText(val subject: String, val text: String) : StudioUiEvent
    data class SharePdfUri(val uri: Uri, val title: String) : StudioUiEvent
    data class SaveFileText(val suggestedName: String, val mimeType: String, val content: String) : StudioUiEvent
}

data class StudioUiState(
    val contractTitle: String = SampleContracts.ugcBrandTrap.title,
    val clientName: String = SampleContracts.ugcBrandTrap.clientName,
    val contractText: String = SampleContracts.ugcBrandTrap.text,
    val activeScan: ContractScanResult = ContractRuleEngine.analyze(
        id = SampleContracts.ugcBrandTrap.id,
        title = SampleContracts.ugcBrandTrap.title,
        clientName = SampleContracts.ugcBrandTrap.clientName,
        rawText = SampleContracts.ugcBrandTrap.text,
        preset = SampleContracts.ugcBrandTrap.preset,
    ),
    val expandedClauseCode: String? = "CL-01",
    val isImporting: Boolean = false,
    val isAiLoading: Boolean = false,
    val aiPacket: AiRedlinePacket? = null,
    val attachedPdfBytes: ByteArray? = null,
    val attachedPreviewBitmap: Bitmap? = null,
    val hasAttachment: Boolean = false,
)

class ClauseCraftViewModel internal constructor(
    application: Application,
    private val vaultRepository: ContractVaultRepository,
    private val preferencesRepository: PreferencesRepository,
    private val billingRepository: BillingRepository,
    private val aiAnalyzer: ContractAiAnalyzer,
    private val syncRepository: CloudSyncRepository,
    private val importer: ContractDocumentImporter,
    private val pdfExporter: RedlineMemoPdfExporter,
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        vaultRepository = ContractVaultRepository(ClauseCraftDatabase.getInstance(application).contractDao()),
        preferencesRepository = PreferencesRepository(application),
        billingRepository = BillingRepository(application),
        aiAnalyzer = ContractAiAnalyzer(application),
        syncRepository = CloudSyncRepository(application),
        importer = ContractDocumentImporter(application),
        pdfExporter = RedlineMemoPdfExporter(application),
    )

    private val stateFlow = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = stateFlow.asStateFlow()

    val savedContracts: StateFlow<List<ContractScanResult>> = vaultRepository.observeContracts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    val billingState: StateFlow<BillingState> = billingRepository.billingState
    val syncState: StateFlow<CloudSyncState> = syncRepository.syncState

    private val eventsFlow = MutableSharedFlow<StudioUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<StudioUiEvent> = eventsFlow.asSharedFlow()

    var pendingSaveContent: String = ""

    init {
        billingRepository.startConnection()
        syncRepository.refreshSession()
        viewModelScope.launch {
            val snap = preferencesRepository.getSnapshot()
            if (snap.debugProPreview) {
                billingRepository.setDebugProPreview(true)
            }
            if (snap.appLanguageTag.isNotBlank()) {
                applyAppLocale(snap.appLanguageTag)
            }
        }
    }

    fun onResume() {
        billingRepository.refreshEntitlements()
        syncRepository.refreshSession()
    }

    fun updateDraftTitle(title: String) {
        stateFlow.update { it.copy(contractTitle = title) }
    }

    fun updateDraftClient(client: String) {
        stateFlow.update { it.copy(clientName = client) }
    }

    fun updateDraftText(text: String) {
        stateFlow.update { it.copy(contractText = text.take(ContractRuleEngine.MAX_CONTRACT_CHARS)) }
    }

    fun loadSample(sample: SampleContract) {
        val preset = sample.preset
        val scan = ContractRuleEngine.analyze(
            id = sample.id,
            title = sample.title,
            clientName = sample.clientName,
            rawText = sample.text,
            preset = preset,
        )
        stateFlow.update {
            it.copy(
                contractTitle = sample.title,
                clientName = sample.clientName,
                contractText = sample.text,
                activeScan = scan,
                expandedClauseCode = scan.findings.firstOrNull { f -> f.scorePenalty > 0 }?.clauseCode ?: "CL-01",
                aiPacket = null,
                attachedPdfBytes = null,
                attachedPreviewBitmap = null,
                hasAttachment = false,
            )
        }
        viewModelScope.launch {
            preferencesRepository.setSelectedPreset(preset)
        }
    }

    fun analyzeCurrentContract() {
        val current = stateFlow.value
        if (current.contractText.isBlank()) {
            eventsFlow.tryEmit(StudioUiEvent.ShowMessage("Paste or import contract text first"))
            return
        }
        val preset = preferences.value.selectedPreset
        val scan = ContractRuleEngine.analyze(
            id = current.activeScan.id.ifBlank { UUID.randomUUID().toString() },
            title = current.contractTitle,
            clientName = current.clientName,
            rawText = current.contractText,
            preset = preset,
        )
        val firstFlagged = scan.findings.maxByOrNull { it.scorePenalty }?.clauseCode ?: "CL-01"
        stateFlow.update {
            it.copy(
                activeScan = scan,
                expandedClauseCode = firstFlagged,
                aiPacket = null,
            )
        }
    }

    fun selectPreset(preset: IndustryPreset) {
        viewModelScope.launch {
            preferencesRepository.setSelectedPreset(preset)
        }
        val current = stateFlow.value
        val updatedInput = current.activeScan.simulationInput.copy(
            preset = preset,
            hoursPerExtraRevision = preset.defaultHoursPerExtraRevision,
        )
        val updatedScan = ContractRuleEngine.analyze(
            id = current.activeScan.id,
            title = current.contractTitle,
            clientName = current.clientName,
            rawText = current.contractText,
            preset = preset,
            overrideInput = updatedInput,
        )
        stateFlow.update { it.copy(activeScan = updatedScan) }
    }

    fun updateSimulation(transform: (DealSimulationInput) -> DealSimulationInput) {
        val current = stateFlow.value
        val nextInput = transform(current.activeScan.simulationInput)
        val nextSim = ScopeCreepCalculator.simulate(nextInput)
        val updatedScan = current.activeScan.copy(
            simulationInput = nextInput,
            simulation = nextSim,
            paymentDueDays = nextInput.netDays,
            killFeePercent = nextInput.killFeePercent,
            hasKillFee = nextInput.killFeePercent > 0,
        )
        stateFlow.update { it.copy(activeScan = updatedScan) }
    }

    fun selectClausePillar(clauseCode: String) {
        stateFlow.update { current ->
            val toggled = if (current.expandedClauseCode == clauseCode) null else clauseCode
            current.copy(expandedClauseCode = toggled)
        }
    }

    fun focusClausePillar(clauseCode: String) {
        stateFlow.update { it.copy(expandedClauseCode = clauseCode) }
    }

    fun saveActiveDealToVault() {
        val current = stateFlow.value
        val toSave = current.activeScan.copy(
            id = if (current.activeScan.id.startsWith("sample_")) {
                "deal_${System.currentTimeMillis()}"
            } else {
                current.activeScan.id
            },
            title = current.contractTitle.ifBlank { current.activeScan.title },
            clientName = current.clientName.ifBlank { current.activeScan.clientName },
            rawText = current.contractText,
            createdAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            vaultRepository.save(toSave)
            stateFlow.update { it.copy(activeScan = toSave) }
            runCatching { DeadlineGlanceWidget().updateAll(getApplication()) }
            eventsFlow.tryEmit(StudioUiEvent.ShowMessage("Saved to ClauseCraft Vault"))
        }
    }

    fun loadSavedContract(scan: ContractScanResult) {
        stateFlow.update {
            it.copy(
                contractTitle = scan.title,
                clientName = scan.clientName,
                contractText = scan.rawText,
                activeScan = scan,
                expandedClauseCode = scan.findings.firstOrNull { f -> f.scorePenalty > 0 }?.clauseCode ?: "CL-01",
                aiPacket = null,
            )
        }
    }

    fun deleteSavedContract(id: String) {
        viewModelScope.launch {
            vaultRepository.delete(id)
            runCatching { DeadlineGlanceWidget().updateAll(getApplication()) }
        }
    }

    fun exportMarkdownSummary() {
        val scan = stateFlow.value.activeScan
        val md = ExportFormatter.toMarkdownSummary(scan)
        eventsFlow.tryEmit(StudioUiEvent.ShareText("ClauseCraft Summary: ${scan.title}", md))
    }

    fun exportVaultCsv() {
        val list = savedContracts.value.ifEmpty { listOf(stateFlow.value.activeScan) }
        val csv = ExportFormatter.toVaultCsv(list)
        eventsFlow.tryEmit(
            StudioUiEvent.SaveFileText(
                suggestedName = "clausecraft_vault.csv",
                mimeType = "text/csv",
                content = csv,
            ),
        )
    }

    fun exportVaultJson() {
        val list = savedContracts.value.ifEmpty { listOf(stateFlow.value.activeScan) }
        val json = vaultRepository.encodeVaultJson(list)
        eventsFlow.tryEmit(
            StudioUiEvent.SaveFileText(
                suggestedName = "clausecraft_vault.json",
                mimeType = "application/json",
                content = json,
            ),
        )
    }

    fun importVaultJsonFromUri(uri: Uri) {
        viewModelScope.launch {
            importer.importPlainTextFile(uri)
                .onSuccess { raw ->
                    vaultRepository.importVaultJson(raw)
                        .onSuccess { count ->
                            runCatching { DeadlineGlanceWidget().updateAll(getApplication()) }
                            eventsFlow.tryEmit(StudioUiEvent.ShowMessage("Imported $count contract(s)"))
                        }
                        .onFailure { err ->
                            eventsFlow.tryEmit(StudioUiEvent.ShowMessage(err.message ?: "Invalid vault JSON"))
                        }
                }
                .onFailure { err ->
                    eventsFlow.tryEmit(StudioUiEvent.ShowMessage(err.message ?: "Unable to read JSON"))
                }
        }
    }

    fun importPdfFromUri(uri: Uri) {
        stateFlow.update { it.copy(isImporting = true) }
        viewModelScope.launch {
            importer.importPdf(uri)
                .onSuccess { doc ->
                    val preset = preferences.value.selectedPreset
                    val scan = ContractRuleEngine.analyze(
                        id = "pdf_${System.currentTimeMillis()}",
                        title = doc.displayTitle,
                        clientName = "PDF Import",
                        rawText = doc.extractedText,
                        preset = preset,
                    )
                    stateFlow.update {
                        it.copy(
                            isImporting = false,
                            contractTitle = doc.displayTitle,
                            clientName = "PDF Import",
                            contractText = doc.extractedText,
                            activeScan = scan,
                            attachedPdfBytes = doc.pdfBytes,
                            attachedPreviewBitmap = doc.previewBitmap,
                            hasAttachment = true,
                            aiPacket = null,
                        )
                    }
                    eventsFlow.tryEmit(StudioUiEvent.ShowMessage("PDF analyzed: ${doc.displayTitle}"))
                }
                .onFailure { err ->
                    stateFlow.update { it.copy(isImporting = false) }
                    eventsFlow.tryEmit(StudioUiEvent.ShowMessage(err.message ?: "PDF import failed"))
                }
        }
    }

    fun importImageFromUri(uri: Uri) {
        stateFlow.update { it.copy(isImporting = true) }
        viewModelScope.launch {
            importer.importImage(uri)
                .onSuccess { doc ->
                    stateFlow.update {
                        it.copy(
                            isImporting = false,
                            contractTitle = doc.displayTitle,
                            attachedPreviewBitmap = doc.previewBitmap,
                            attachedPdfBytes = null,
                            hasAttachment = true,
                            aiPacket = null,
                        )
                    }
                    eventsFlow.tryEmit(StudioUiEvent.ShowMessage("Screenshot attached for Gemini 2.5 Flash scan"))
                }
                .onFailure { err ->
                    stateFlow.update { it.copy(isImporting = false) }
                    eventsFlow.tryEmit(StudioUiEvent.ShowMessage(err.message ?: "Image load failed"))
                }
        }
    }

    fun ingestSharedPlainText(sharedText: String) {
        if (sharedText.isBlank()) return
        val preset = preferences.value.selectedPreset
        val scan = ContractRuleEngine.analyze(
            id = "share_${System.currentTimeMillis()}",
            title = "Shared Contract",
            clientName = "Shared Intake",
            rawText = sharedText,
            preset = preset,
        )
        stateFlow.update {
            it.copy(
                contractTitle = scan.title,
                clientName = scan.clientName,
                contractText = scan.rawText,
                activeScan = scan,
                aiPacket = null,
            )
        }
    }

    fun runAiRedlineAnalysis() {
        if (billingState.value.tier != EntitlementTier.PRO) return
        val current = stateFlow.value
        stateFlow.update { it.copy(isAiLoading = true) }
        viewModelScope.launch {
            val packet = aiAnalyzer.generateRedlinePacket(
                scan = current.activeScan,
                attachedPdfBytes = current.attachedPdfBytes,
                attachedImage = current.attachedPreviewBitmap,
            )
            stateFlow.update {
                it.copy(
                    isAiLoading = false,
                    aiPacket = packet,
                )
            }
        }
    }

    fun exportBrandedPdfMemo() {
        val current = stateFlow.value
        val packet = current.aiPacket ?: aiAnalyzer.buildDeterministicFallback(current.activeScan)
        viewModelScope.launch {
            pdfExporter.exportMemoPdf(current.activeScan, packet)
                .onSuccess { uri ->
                    eventsFlow.tryEmit(StudioUiEvent.SharePdfUri(uri, current.activeScan.title))
                }
                .onFailure { err ->
                    eventsFlow.tryEmit(StudioUiEvent.ShowMessage(err.message ?: "PDF export failed"))
                }
        }
    }

    fun exportDocxReadyMarkdown() {
        val current = stateFlow.value
        val packet = current.aiPacket ?: aiAnalyzer.buildDeterministicFallback(current.activeScan)
        val sb = StringBuilder()
        sb.appendLine("# Client Counter-Offer Packet: ${current.activeScan.title}")
        sb.appendLine("**Executive Summary:** ${packet.executiveSummary}")
        sb.appendLine()
        sb.appendLine("## Priority Redlines")
        sb.appendLine("- **IP Carve-Out:** ${packet.ipCarveOutClause}")
        sb.appendLine("- **Kill Fee:** ${packet.killFeeClause}")
        sb.appendLine("- **Revision Cap:** ${packet.revisionCapClause}")
        sb.appendLine("- **Payment Addendum:** ${packet.netPaymentAddendum}")
        sb.appendLine()
        sb.append(ExportFormatter.toMarkdownSummary(current.activeScan))
        eventsFlow.tryEmit(
            StudioUiEvent.SaveFileText(
                suggestedName = "ClauseCraft_CounterOffer.md",
                mimeType = "text/markdown",
                content = sb.toString(),
            ),
        )
    }

    fun purchasePlan(activity: Activity, productId: String) {
        val launched = billingRepository.launchPurchaseFlow(activity, productId)
        if (!launched) {
            eventsFlow.tryEmit(
                StudioUiEvent.ShowMessage(
                    "Google Play Billing catalog unavailable offline. Use Restore Purchases or Debug Preview.",
                ),
            )
        }
    }

    fun restorePurchases() {
        billingRepository.refreshEntitlements()
        eventsFlow.tryEmit(StudioUiEvent.ShowMessage("Checked Google Play purchases"))
    }

    fun setDebugProPreview(enabled: Boolean) {
        billingRepository.setDebugProPreview(enabled)
        viewModelScope.launch {
            preferencesRepository.setDebugProPreview(enabled)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDynamicColor(enabled) }
    }

    fun setAppLanguageTag(tag: String) {
        viewModelScope.launch {
            preferencesRepository.setAppLanguageTag(tag)
            applyAppLocale(tag)
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            syncRepository.signInWithGoogle(activityContext)
                .onFailure { err ->
                    eventsFlow.tryEmit(StudioUiEvent.ShowMessage(err.message ?: "Google Sign-In unavailable"))
                }
        }
    }

    fun signOutGoogle() {
        syncRepository.signOut()
    }

    fun syncCloudVault() {
        viewModelScope.launch {
            val list = savedContracts.value.ifEmpty { listOf(stateFlow.value.activeScan) }
            syncRepository.syncVault(list, stateFlow.value.aiPacket)
                .onSuccess { count ->
                    eventsFlow.tryEmit(StudioUiEvent.ShowMessage("Synced $count contract(s)"))
                }
                .onFailure { err ->
                    eventsFlow.tryEmit(StudioUiEvent.ShowMessage(err.message ?: "Sync failed"))
                }
        }
    }

    private fun applyAppLocale(tag: String) {
        val locales = if (tag.isBlank()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }

    override fun onCleared() {
        billingRepository.endConnection()
        super.onCleared()
    }
}
