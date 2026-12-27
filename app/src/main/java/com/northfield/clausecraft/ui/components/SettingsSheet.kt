package com.northfield.clausecraft.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.clausecraft.BuildConfig
import com.northfield.clausecraft.R
import com.northfield.clausecraft.data.billing.BillingState
import com.northfield.clausecraft.data.local.ThemeMode
import com.northfield.clausecraft.data.local.UserPreferences
import com.northfield.clausecraft.data.sync.CloudSyncState

private val supportedLocales = listOf(
    "" to "System",
    "en" to "English",
    "es" to "Español",
    "pt-BR" to "Português",
    "fr" to "Français",
    "de" to "Deutsch",
    "it" to "Italiano",
    "ja" to "日本語",
    "ko" to "한국어",
    "zh-CN" to "简体中文",
    "hi" to "हिन्दी",
    "id" to "Indonesia",
    "tr" to "Türkçe",
    "ar" to "العربية",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsSheet(
    preferences: UserPreferences,
    billingState: BillingState,
    syncState: CloudSyncState,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectLanguageTag: (String) -> Unit,
    onToggleDebugProPreview: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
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
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("sheet_settings_title"),
            )

            Text(
                text = stringResource(R.string.settings_theme_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    val label = when (mode) {
                        ThemeMode.SYSTEM -> stringResource(R.string.theme_system)
                        ThemeMode.LIGHT -> stringResource(R.string.theme_light)
                        ThemeMode.DARK -> stringResource(R.string.theme_dark)
                    }
                    FilterChip(
                        selected = preferences.themeMode == mode,
                        onClick = { onSelectThemeMode(mode) },
                        label = { Text(label) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_dynamic_color),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = preferences.dynamicColorEnabled,
                    onCheckedChange = onToggleDynamicColor,
                )
            }

            Text(
                text = stringResource(R.string.settings_language_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                supportedLocales.forEach { (tag, label) ->
                    FilterChip(
                        selected = preferences.appLanguageTag == tag,
                        onClick = { onSelectLanguageTag(tag) },
                        label = {
                            Text(
                                if (tag.isEmpty()) stringResource(R.string.language_system) else label,
                            )
                        },
                    )
                }
            }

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
                        text = stringResource(R.string.settings_cloud_sync_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = syncState.signedInEmail ?: stringResource(R.string.settings_cloud_sync_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (syncState.statusMessage.isNotBlank()) {
                        Text(
                            text = syncState.statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (syncState.signedInEmail == null) {
                            OutlinedButton(
                                onClick = onSignInGoogle,
                                modifier = Modifier.testTag("btn_google_sign_in"),
                            ) {
                                Text(stringResource(R.string.settings_sign_in_google))
                            }
                        } else {
                            FilledTonalButton(
                                onClick = onSyncNow,
                                enabled = !syncState.isSyncing,
                                modifier = Modifier.testTag("btn_sync_vault"),
                            ) {
                                Text(stringResource(R.string.settings_sync_now))
                            }
                            TextButton(onClick = onSignOut) {
                                Text(stringResource(R.string.settings_sign_out))
                            }
                        }
                    }
                }
            }

            if (BuildConfig.DEBUG) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_debug_pro_preview),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = billingState.isDebugPreviewActive,
                            onCheckedChange = onToggleDebugProPreview,
                            modifier = Modifier.testTag("switch_debug_pro_settings"),
                        )
                    }
                }
            }

            TextButton(onClick = onOpenPrivacyPolicy) {
                Text(stringResource(R.string.settings_privacy_policy))
            }
            Text(
                text = stringResource(R.string.settings_legal_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
