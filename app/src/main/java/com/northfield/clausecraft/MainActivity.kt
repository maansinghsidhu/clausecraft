package com.northfield.clausecraft

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.clausecraft.ui.ClauseCraftScreen
import com.northfield.clausecraft.ui.ClauseCraftViewModel
import com.northfield.clausecraft.ui.StudioUiEvent
import com.northfield.clausecraft.ui.theme.ClauseCraftTheme
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private val viewModel: ClauseCraftViewModel by viewModels()
    private var pendingSaveContent: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val savedContracts by viewModel.savedContracts.collectAsStateWithLifecycle()
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val billingState by viewModel.billingState.collectAsStateWithLifecycle()
            val syncState by viewModel.syncState.collectAsStateWithLifecycle()

            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()

            val pdfPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument(),
            ) { uri: Uri? ->
                if (uri != null) viewModel.importPdfFromUri(uri)
            }

            val jsonImportPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument(),
            ) { uri: Uri? ->
                if (uri != null) viewModel.importVaultJsonFromUri(uri)
            }

            val photoPicker = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia(),
            ) { uri: Uri? ->
                if (uri != null) viewModel.importImageFromUri(uri)
            }

            val createExportDoc = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("*/*"),
            ) { uri: Uri? ->
                if (uri != null && pendingSaveContent.isNotEmpty()) {
                    runCatching {
                        contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(pendingSaveContent.toByteArray(Charsets.UTF_8))
                        }
                    }
                    scope.launch {
                        snackbarHostState.showSnackbar(getString(R.string.vault_saved_snackbar))
                    }
                }
            }

            LaunchedEffect(Unit) {
                viewModel.events.collect { event ->
                    when (event) {
                        is StudioUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                        is StudioUiEvent.ShareText -> sharePlainText(event.subject, event.text)
                        is StudioUiEvent.SharePdfUri -> sharePdf(event.uri, event.title)
                        is StudioUiEvent.SaveFileText -> {
                            pendingSaveContent = event.content
                            createExportDoc.launch(event.suggestedName)
                        }
                    }
                }
            }

            ClauseCraftTheme(
                themeMode = preferences.themeMode,
                dynamicColorEnabled = preferences.dynamicColorEnabled,
            ) {
                ClauseCraftScreen(
                    uiState = uiState,
                    savedContracts = savedContracts,
                    preferences = preferences,
                    billingState = billingState,
                    syncState = syncState,
                    snackbarHostState = snackbarHostState,
                    onTitleChange = viewModel::updateDraftTitle,
                    onClientChange = viewModel::updateDraftClient,
                    onTextChange = viewModel::updateDraftText,
                    onAnalyzeClick = viewModel::analyzeCurrentContract,
                    onLoadSample = viewModel::loadSample,
                    onImportPdfClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                    onImportPhotoClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    onSaveVaultClick = viewModel::saveActiveDealToVault,
                    onExportSummaryClick = viewModel::exportMarkdownSummary,
                    onSelectPillar = viewModel::selectClausePillar,
                    onFocusPillar = viewModel::focusClausePillar,
                    onUpdateRevisions = { revs ->
                        viewModel.updateSimulation { it.copy(projectedRevisions = revs) }
                    },
                    onUpdateNetDays = { days ->
                        viewModel.updateSimulation { it.copy(netDays = days) }
                    },
                    onUpdateFeeUsd = { fee ->
                        viewModel.updateSimulation { it.copy(baseFeeUsd = fee) }
                    },
                    onUpdateHours = { hrs ->
                        viewModel.updateSimulation { it.copy(estimatedHours = hrs) }
                    },
                    onCopyCounterClause = { text ->
                        copyToClipboard(text)
                        scope.launch {
                            snackbarHostState.showSnackbar(getString(R.string.copied_snackbar))
                        }
                    },
                    onSelectPreset = viewModel::selectPreset,
                    onLoadSavedContract = viewModel::loadSavedContract,
                    onDeleteSavedContract = viewModel::deleteSavedContract,
                    onExportCsv = viewModel::exportVaultCsv,
                    onExportJson = viewModel::exportVaultJson,
                    onImportJson = { jsonImportPicker.launch(arrayOf("application/json")) },
                    onRunAiAnalysis = viewModel::runAiRedlineAnalysis,
                    onExportPdfMemo = viewModel::exportBrandedPdfMemo,
                    onExportDocxMarkdown = viewModel::exportDocxReadyMarkdown,
                    onPurchaseProduct = { productId ->
                        viewModel.purchasePlan(this@MainActivity, productId)
                    },
                    onRestorePurchases = viewModel::restorePurchases,
                    onToggleDebugProPreview = viewModel::setDebugProPreview,
                    onSelectThemeMode = viewModel::setThemeMode,
                    onToggleDynamicColor = viewModel::setDynamicColor,
                    onSelectLanguageTag = viewModel::setAppLanguageTag,
                    onSignInGoogle = { viewModel.signInWithGoogle(this@MainActivity) },
                    onSignOutGoogle = viewModel::signOutGoogle,
                    onSyncNow = viewModel::syncCloudVault,
                    onOpenPrivacyPolicy = {
                        val url = "https://maansinghsidhu.github.io/northfield-software-ltd/" +
                            "privacy-policy.html#clausecraft"
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            Intent.ACTION_SEND -> {
                val type = intent.type.orEmpty()
                if (type.startsWith("text/")) {
                    val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
                    if (sharedText.isNotBlank()) {
                        viewModel.ingestSharedPlainText(sharedText)
                    }
                } else {
                    val streamUri = extractStreamUri(intent)
                    if (streamUri != null) {
                        if (type == "application/pdf") {
                            viewModel.importPdfFromUri(streamUri)
                        } else if (type.startsWith("image/")) {
                            viewModel.importImageFromUri(streamUri)
                        }
                    }
                }
            }
            Intent.ACTION_VIEW -> {
                val dataUri = intent.data
                if (dataUri != null && intent.type == "application/pdf") {
                    viewModel.importPdfFromUri(dataUri)
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun extractStreamUri(intent: Intent): Uri? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText("ClauseCraft Redline", text))
    }

    private fun sharePlainText(subject: String, body: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        startActivity(Intent.createChooser(sendIntent, subject))
    }

    private fun sharePdf(uri: Uri, title: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "ClauseCraft Redline Memo: $title")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, title))
    }
}
