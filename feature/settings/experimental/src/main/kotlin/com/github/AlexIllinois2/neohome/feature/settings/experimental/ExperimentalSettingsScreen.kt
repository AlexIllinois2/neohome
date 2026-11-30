/*
 *
 *   Copyright 2023 Einstein Blanco
 *
 *   Licensed under the GNU General Public License v3.0 (the "License");
 *   you may not use this file except in compliance with the License.
 *   You may obtain a copy of the License at
 *
 *       https://www.gnu.org/licenses/gpl-3.0
 *
 *   Unless required by applicable law or agreed to in writing, software
 *   distributed under the License is distributed on an "AS IS" BASIS,
 *   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *   See the License for the specific language governing permissions and
 *   limitations under the License.
 *
 */
package com.github.AlexIllinois2.neohome.feature.settings.experimental

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.AlexIllinois2.neohome.designsystem.component.EblanDialog
import com.github.AlexIllinois2.neohome.designsystem.icon.EblanLauncherIcons
import com.github.AlexIllinois2.neohome.designsystem.theme.EblanShapes
import com.github.AlexIllinois2.neohome.designsystem.theme.EblanSpacing
import com.github.AlexIllinois2.neohome.domain.model.cache.CacheInfo
import com.github.AlexIllinois2.neohome.domain.model.userdata.ExperimentalSettings
import com.github.AlexIllinois2.neohome.feature.settings.experimental.dialog.CleanCacheDialog
import com.github.AlexIllinois2.neohome.feature.settings.experimental.dialog.SyncDataDialog
import com.github.AlexIllinois2.neohome.feature.settings.experimental.model.ExperimentalSettingsUiState
import com.github.AlexIllinois2.neohome.feature.settings.experimental.model.LayoutBackupResult
import com.github.AlexIllinois2.neohome.ui.settings.SettingsColumnItem
import com.github.AlexIllinois2.neohome.ui.settings.SettingsSwitchItem
import com.github.AlexIllinois2.neohome.common.R as commonR
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun ExperimentalSettingsRoute(
    modifier: Modifier = Modifier,
    viewModel: ExperimentalSettingsViewModel = hiltViewModel(),
    onNavigateUp: () -> Unit,
) {
    val context = LocalContext.current

    val experimentalSettingsUiState by viewModel.experimentalSettingsUiState.collectAsStateWithLifecycle()

    val layoutBackupResult by viewModel.layoutBackupResult.collectAsStateWithLifecycle()

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        uri?.let { currentUri ->
            context.contentResolver.openOutputStream(currentUri)?.let(viewModel::exportLayout)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        uri?.let { currentUri ->
            context.contentResolver.openInputStream(currentUri)?.let(viewModel::importLayout)
        }
    }

    LaunchedEffect(layoutBackupResult) {
        layoutBackupResult?.let { currentLayoutBackupResult ->
            Toast.makeText(
                context,
                when (currentLayoutBackupResult) {
                    LayoutBackupResult.ExportSuccess -> R.string.layout_export_success
                    LayoutBackupResult.ImportSuccess -> R.string.layout_import_success
                    LayoutBackupResult.Failed -> R.string.layout_backup_failed
                },
                Toast.LENGTH_SHORT,
            ).show()

            viewModel.onLayoutBackupResultConsumed()
        }
    }

    ExperimentalSettingsScreen(
        modifier = modifier,
        experimentalSettingsUiState = experimentalSettingsUiState,
        onNavigateUp = onNavigateUp,
        onUpdateExperimentalSettings = viewModel::updateExperimentalSettings,
        onRefreshCacheInfo = viewModel::refreshCacheInfo,
        onCleanUpCache = viewModel::cleanUpCache,
        onExportLayout = {
            val fileName = "neohome_layout_" +
                SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date()) +
                ".json"

            exportLauncher.launch(fileName)
        },
        onImportLayout = {
            importLauncher.launch(
                arrayOf(
                    "application/json",
                    "application/octet-stream",
                    "*/*",
                ),
            )
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExperimentalSettingsScreen(
    modifier: Modifier = Modifier,
    experimentalSettingsUiState: ExperimentalSettingsUiState,
    onNavigateUp: () -> Unit,
    onUpdateExperimentalSettings: (ExperimentalSettings) -> Unit,
    onRefreshCacheInfo: () -> Unit,
    onCleanUpCache: () -> Unit,
    onExportLayout: () -> Unit,
    onImportLayout: () -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(commonR.string.experimental))
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = EblanLauncherIcons.ArrowBack,
                            contentDescription = null,
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            if (experimentalSettingsUiState is ExperimentalSettingsUiState.Success) {
                Success(
                    experimentalSettings = experimentalSettingsUiState.experimentalSettings,
                    cacheInfo = experimentalSettingsUiState.cacheInfo,
                    isCleaningUp = experimentalSettingsUiState.isCleaningUp,
                    onUpdateExperimentalSettings = onUpdateExperimentalSettings,
                    onRefreshCacheInfo = onRefreshCacheInfo,
                    onCleanUpCache = onCleanUpCache,
                    onExportLayout = onExportLayout,
                    onImportLayout = onImportLayout,
                )
            }
        }
    }
}

@Composable
private fun Success(
    modifier: Modifier = Modifier,
    experimentalSettings: ExperimentalSettings,
    cacheInfo: CacheInfo,
    isCleaningUp: Boolean,
    onUpdateExperimentalSettings: (ExperimentalSettings) -> Unit,
    onRefreshCacheInfo: () -> Unit,
    onCleanUpCache: () -> Unit,
    onExportLayout: () -> Unit,
    onImportLayout: () -> Unit,
) {
    var showSyncDataDialog by remember { mutableStateOf(false) }

    var showCleanCacheDialog by remember { mutableStateOf(false) }

    var showImportLayoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .fillMaxSize()
            .padding(EblanSpacing.large),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        SettingsColumnItem(
            // Content
            title = stringResource(R.string.sync_data),
            subtitle = stringResource(R.string.enable_or_disable_sync_data),
            // Layout
            shape = EblanShapes.first,
            // Actions
            onClick = {
                showSyncDataDialog = true
            },
        )

        SettingsColumnItem(
            // Content
            title = stringResource(R.string.export_layout),
            subtitle = stringResource(R.string.export_layout_description),
            // Layout
            shape = EblanShapes.middle,
            // Actions
            onClick = onExportLayout,
        )

        SettingsColumnItem(
            // Content
            title = stringResource(R.string.import_layout),
            subtitle = stringResource(R.string.import_layout_description),
            // Layout
            shape = EblanShapes.middle,
            // Actions
            onClick = {
                showImportLayoutDialog = true
            },
        )

        SettingsColumnItem(
            // Content
            title = stringResource(commonR.string.cache),
            subtitle = stringResource(R.string.clean_up_unused_icons_and_previews),
            // Layout
            shape = EblanShapes.middle,
            // Actions
            onClick = {
                onRefreshCacheInfo()
                showCleanCacheDialog = true
            },
        )

        SettingsSwitchItem(
            // Content
            title = stringResource(R.string.lock_movement),
            subtitle = stringResource(R.string.prevent_other_grid_items_from_moving),
            // State
            checked = experimentalSettings.lockMovement,
            // Appearance
            shape = EblanShapes.middle,
            // Callbacks
            onCheckedChange = { currentLockMovement ->
                onUpdateExperimentalSettings(
                    experimentalSettings.copy(
                        lockMovement = currentLockMovement,
                    ),
                )
            },
        )

        SettingsSwitchItem(
            // Content
            title = stringResource(R.string.grid_item_animation),
            subtitle = stringResource(R.string.enable_or_disable_animations),
            // State
            checked = experimentalSettings.gridItemAnimation,
            // Appearance
            shape = EblanShapes.last,
            // Callbacks
            onCheckedChange = { currentGridItemAnimation ->
                onUpdateExperimentalSettings(
                    experimentalSettings.copy(
                        gridItemAnimation = currentGridItemAnimation,
                    ),
                )
            },
        )
    }

    if (showSyncDataDialog) {
        SyncDataDialog(
            // State
            syncData = experimentalSettings.syncData,
            // Actions
            onDismissRequest = {
                showSyncDataDialog = false
            },
            onUpdateSyncData = { currentSyncData ->
                onUpdateExperimentalSettings(experimentalSettings.copy(syncData = currentSyncData))
            },
        )
    }

    if (showCleanCacheDialog) {
        CleanCacheDialog(
            // State
            cleanCache = experimentalSettings.cleanCache,
            cacheInfo = cacheInfo,
            isCleaningUp = isCleaningUp,
            // Actions
            onDismissRequest = {
                showCleanCacheDialog = false
            },
            onUpdateCleanCache = { currentCleanCache ->
                onUpdateExperimentalSettings(experimentalSettings.copy(cleanCache = currentCleanCache))
            },
            onCleanUpCache = onCleanUpCache,
        )
    }

    if (showImportLayoutDialog) {
        EblanDialog(
            onDismissRequest = {
                showImportLayoutDialog = false
            },
        ) {
            Text(
                text = stringResource(R.string.import_layout),
                style = MaterialTheme.typography.titleLarge,
            )

            Text(
                text = stringResource(R.string.import_layout_warning),
                style = MaterialTheme.typography.bodyMedium,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = {
                        showImportLayoutDialog = false
                    },
                ) {
                    Text(text = stringResource(commonR.string.cancel))
                }

                TextButton(
                    onClick = {
                        showImportLayoutDialog = false

                        onImportLayout()
                    },
                ) {
                    Text(text = stringResource(R.string.import_action))
                }
            }
        }
    }
}
