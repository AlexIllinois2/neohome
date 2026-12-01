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
package com.github.AlexIllinois2.neohome.feature.home

import android.Manifest
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.AlexIllinois2.neohome.domain.model.application.EblanApplicationInfoGroup
import com.github.AlexIllinois2.neohome.domain.model.application.EblanApplicationInfoTag
import com.github.AlexIllinois2.neohome.domain.model.application.EblanApplicationInfo
import com.github.AlexIllinois2.neohome.domain.model.application.GetEblanApplicationInfosByLabelAndTag
import com.github.AlexIllinois2.neohome.domain.model.folder.FolderEblanApplicationInfoGridItem
import com.github.AlexIllinois2.neohome.domain.model.folder.FolderEblanApplicationInfoPopup
import com.github.AlexIllinois2.neohome.domain.model.folder.FolderEntry
import com.github.AlexIllinois2.neohome.domain.model.grid.Associate
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.MoveFolderEblanApplicationInfoGridItemResult
import com.github.AlexIllinois2.neohome.domain.model.grid.MoveGridItemResult
import com.github.AlexIllinois2.neohome.domain.model.home.PageItem
import com.github.AlexIllinois2.neohome.domain.model.launcherapps.EblanUser
import com.github.AlexIllinois2.neohome.domain.model.launcherapps.PinItemRequestType
import com.github.AlexIllinois2.neohome.domain.model.shortcutconfig.EblanShortcutConfig
import com.github.AlexIllinois2.neohome.domain.model.shortcutinfo.EblanShortcutInfo
import com.github.AlexIllinois2.neohome.domain.model.shortcutinfo.EblanShortcutInfoByGroup
import com.github.AlexIllinois2.neohome.domain.model.userdata.HomeData
import com.github.AlexIllinois2.neohome.domain.model.userdata.TextColor
import com.github.AlexIllinois2.neohome.domain.model.userdata.Theme
import com.github.AlexIllinois2.neohome.domain.model.widget.EblanAppWidgetProviderInfo
import com.github.AlexIllinois2.neohome.feature.home.dialog.TextDialog
import com.github.AlexIllinois2.neohome.feature.home.model.GridItemSource
import com.github.AlexIllinois2.neohome.feature.home.model.HomeUiState
import com.github.AlexIllinois2.neohome.feature.home.model.Screen
import com.github.AlexIllinois2.neohome.feature.home.screen.editpage.EditDockGridPageScreen
import com.github.AlexIllinois2.neohome.feature.home.screen.editpage.EditGridPageScreen
import com.github.AlexIllinois2.neohome.feature.home.screen.loading.LoadingScreen
import com.github.AlexIllinois2.neohome.feature.home.screen.pager.PagerScreen
import com.github.AlexIllinois2.neohome.ui.local.LocalWallpaperManager
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@Composable
internal fun HomeRoute(
    // State and Modifier
    configureResultCode: Int?,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
    // Actions
    onResetConfigureResultCode: () -> Unit,
    onEditApplicationInfo: (
        serialNumber: Long,
        componentName: String,
    ) -> Unit,
    onEditGridItem: (String) -> Unit,
    onSettings: () -> Unit,
    onEditFolderApplicationInfo: (String) -> Unit,
) {
    val homeUiState by viewModel.homeUiState.collectAsStateWithLifecycle()
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val movedGridItemResult by viewModel.movedGridItemResult.collectAsStateWithLifecycle()
    val pageItems by viewModel.pageItems.collectAsStateWithLifecycle()
    val pinGridItem by viewModel.pinGridItem.collectAsStateWithLifecycle()
    val getEblanApplicationInfos by viewModel.getEblanApplicationInfosByLabelAndTag.collectAsStateWithLifecycle()
    val eblanShortcutConfigs by viewModel.eblanShortcutConfigs.collectAsStateWithLifecycle()
    val eblanAppWidgetProviderInfos by viewModel.eblanAppWidgetProviderInfos.collectAsStateWithLifecycle()
    val eblanShortcutInfosGroup by viewModel.eblanShortcutInfosGroup.collectAsStateWithLifecycle()
    val eblanAppWidgetProviderInfosGroup by viewModel.eblanAppWidgetProviderInfosGroup.collectAsStateWithLifecycle()
    val eblanApplicationInfoTags by viewModel.eblanApplicationInfoTags.collectAsStateWithLifecycle()
    val folderGridItemEntries by viewModel.folderGridItemEntries.collectAsStateWithLifecycle()
    val resizeGridItem by viewModel.resizeGridItem.collectAsStateWithLifecycle()
    val gridItemSource by viewModel.gridItemSource.collectAsStateWithLifecycle()
    val isVisibleOverlay by viewModel.isVisibleOverlay.collectAsStateWithLifecycle()
    val selectedGridItemIds by viewModel.selectedGridItemIds.collectAsStateWithLifecycle()
    val isMultiSelectMode by viewModel.isMultiSelectMode.collectAsStateWithLifecycle()
    val dragGridItems by viewModel.dragGridItems.collectAsStateWithLifecycle()
    val folderEblanApplicationInfoPopups by viewModel.folderEblanApplicationInfoPopups.collectAsStateWithLifecycle()
    val folderEblanApplicationInfoEntries by viewModel.folderEblanApplicationInfoEntries.collectAsStateWithLifecycle()
    val moveFolderEblanApplicationInfoGridItemResult by viewModel.moveFolderEblanApplicationInfoGridItemResult.collectAsStateWithLifecycle()

    HomeScreen(
        // General State
        homeUiState = homeUiState,
        screen = screen,
        isVisibleOverlay = isVisibleOverlay,
        selectedGridItemIds = selectedGridItemIds,
        isMultiSelectMode = isMultiSelectMode,
        dragGridItems = dragGridItems,
        configureResultCode = configureResultCode,
        modifier = modifier,
        // Pages and Grid Data
        pageItems = pageItems,
        gridItemSource = gridItemSource,
        pinGridItem = pinGridItem,
        resizeGridItem = resizeGridItem,
        movedGridItemResult = movedGridItemResult,
        // Folders Data
        folderGridItemEntries = folderGridItemEntries,
        folderEblanApplicationInfoEntries = folderEblanApplicationInfoEntries,
        folderEblanApplicationInfoPopups = folderEblanApplicationInfoPopups,
        moveFolderEblanApplicationInfoGridItemResult = moveFolderEblanApplicationInfoGridItemResult,
        // App Widgets Shortcuts and Applications Data
        eblanAppWidgetProviderInfos = eblanAppWidgetProviderInfos,
        eblanAppWidgetProviderInfosGroup = eblanAppWidgetProviderInfosGroup,
        eblanApplicationInfoTags = eblanApplicationInfoTags,
        eblanShortcutConfigs = eblanShortcutConfigs,
        eblanShortcutInfosGroup = eblanShortcutInfosGroup,
        getEblanApplicationInfosByLabelAndTag = getEblanApplicationInfos,
        // Screen and Settings Callbacks
        onUpdateScreen = viewModel::updateScreen,
        onSettings = onSettings,
        // Sync and Configure Callbacks
        onStartSyncData = viewModel::startSyncData,
        onStopSyncData = viewModel::stopSyncData,
        onResetConfigureResultCode = onResetConfigureResultCode,
        // Package and Shortcut Change Callbacks
        onPackageAdded = viewModel::packageAdded,
        onPackageChanged = viewModel::packageChanged,
        onPackageRemoved = viewModel::packageRemove,
        onShortcutsChanged = viewModel::shortcutsChanged,
        // Page Editing Callbacks
        onEditPage = viewModel::showPageCache,
        onSaveEditPage = viewModel::saveEditPage,
        // Application and Widget Queries Callbacks
        onGetEblanAppWidgetProviderInfosByLabel = viewModel::getEblanAppWidgetProviderInfosByLabel,
        onGetEblanApplicationInfosByLabel = viewModel::getEblanApplicationInfosByLabel,
        onGetEblanApplicationInfosByTagId = viewModel::getEblanApplicationInfosByTagId,
        onGetEblanShortcutConfigsByLabel = viewModel::getEblanShortcutConfigsByLabel,
        // Grid and Application Management Callbacks
        onEditApplicationInfo = onEditApplicationInfo,
        onAddEblanApplicationInfoToHomeScreen = viewModel::addEblanApplicationInfoToHomeScreen,
        onUnhideEblanApplicationInfo = viewModel::unhideEblanApplicationInfo,
        onResetGrid = viewModel::resetGrid,
        onDeleteGridItem = viewModel::deleteGridItem,
        onResetGridAfterDeleteGridItem = viewModel::resetGridAfterDeleteGridItem,
        onEditGridItem = onEditGridItem,
        onGetPinGridItem = viewModel::getPinGridItem,
        onResetPinGridItem = viewModel::resetPinGridItem,
        onMoveGridItem = viewModel::moveGridItem,
        onCancelPendingMoveGridItem = viewModel::cancelPendingMoveGridItem,
        onFlushPendingMoveGridItem = viewModel::flushPendingMoveGridItem,
        onUpdateFolderGridItemLabel = viewModel::updateFolderGridItemLabel,
        onUpdateMoveGridItemResult = viewModel::updateMoveGridItemResult,
        onUpdateGridItemsAfterMove = viewModel::updateGridItemsAfterMove,
        onUninstallGridItem = viewModel::uninstallGridItem,
        onToggleGridItemSelected = viewModel::toggleGridItemSelected,
        onSetMultiSelectMode = viewModel::setMultiSelectMode,
        onResizeGridItem = viewModel::resizeGridItem,
        onUpdateResizeGridItem = viewModel::updateResizeGridItem,
        onResetGridAfterResize = viewModel::resetGridAfterResize,
        onUpdateGridItemSource = viewModel::updateGridItemSource,
        onUpdateIsVisibleOverlay = viewModel::updateIsVisibleOverlay,
        onUpdateShortcutConfigIntoShortcutInfoGridItem = viewModel::updateShortcutConfigIntoShortcutInfoGridItem,
        onUpdateShortcutConfigGridItem = viewModel::updateShortcutConfigGridItem,
        // Folder Management Callbacks
        onMoveFolderGridItem = viewModel::moveFolderGridItem,
        onMoveFolderGridItemOutsideFolder = viewModel::moveFolderGridItemOutsideFolder,
        onResetGridAfterMoveFolder = viewModel::resetGridAfterMoveFolder,
        onUpsertFolderGridItemEntry = viewModel::upsertFolderGridItemEntry,
        onDeleteFolderEntry = viewModel::deleteFolderGridItemEntry,
        onResetFolderGridItemEntries = viewModel::resetFolderGridItemEntries,
        onCloseFolderGridItemEntries = viewModel::closeFolderGridItemEntries,
        onShowFolderWhenDragging = viewModel::showFolderWhenDragging,
        onUpsertFolderEblanApplicationInfoEntry = viewModel::upsertFolderEblanApplicationInfoEntry,
        onDeleteFolderEblanApplicationInfoEntry = viewModel::deleteFolderEblanApplicationInfoEntry,
        onEditFolderApplicationInfo = onEditFolderApplicationInfo,
        onUpdateMoveFolderEblanApplicationInfoGridItemResult = viewModel::updateMoveFolderEblanApplicationInfoGridItemResult,
        onMoveFolderEblanApplicationInfoGridItem = viewModel::moveFolderEblanApplicationInfoGridItem,
        onResetGridAfterMoveFolderEblanApplicationInfo = viewModel::resetGridAfterMoveFolderEblanApplicationInfo,
        onMoveFolderEblanApplicationInfoGridItemOutsideFolder = viewModel::moveFolderEblanApplicationInfoGridItemOutsideFolder,
        onDragFolderEblanApplicationInfo = viewModel::dragFolderEblanApplicationInfoToGrid,
        onResetFolderEblanApplicationInfoEntries = viewModel::resetFolderEblanApplicationInfoEntries,
        onCloseFolderEblanApplicationInfoEntries = viewModel::closeFolderEblanApplicationInfoEntries,
        onDeleteFolderEblanApplicationInfoGridItems = viewModel::deleteFolderEblanApplicationInfoGridItems,
        onUpdateGridItemsAfterMoveNewFolder = viewModel::updateGridItemsAfterMoveNewFolder,
    )
}

@Composable
internal fun HomeScreen(
    // General State
    homeUiState: HomeUiState,
    screen: Screen,
    isVisibleOverlay: Boolean,
    selectedGridItemIds: List<String>,
    isMultiSelectMode: Boolean,
    dragGridItems: List<GridItem>,
    configureResultCode: Int?,
    modifier: Modifier = Modifier,
    // Pages and Grid Data
    pageItems: List<PageItem>?,
    gridItemSource: GridItemSource?,
    pinGridItem: GridItem?,
    resizeGridItem: GridItem?,
    movedGridItemResult: MoveGridItemResult?,
    // Folders Data
    folderGridItemEntries: List<FolderEntry>,
    folderEblanApplicationInfoEntries: List<FolderEntry>,
    folderEblanApplicationInfoPopups: Map<String, FolderEblanApplicationInfoPopup>,
    moveFolderEblanApplicationInfoGridItemResult: MoveFolderEblanApplicationInfoGridItemResult?,
    // App Widgets Shortcuts and Applications Data
    eblanAppWidgetProviderInfos: Map<EblanUser, Map<EblanApplicationInfoGroup, List<EblanAppWidgetProviderInfo>>>,
    eblanAppWidgetProviderInfosGroup: Map<String, List<EblanAppWidgetProviderInfo>>,
    eblanApplicationInfoTags: List<EblanApplicationInfoTag>,
    eblanShortcutConfigs: Map<EblanUser, Map<EblanApplicationInfoGroup, List<EblanShortcutConfig>>>,
    eblanShortcutInfosGroup: Map<EblanShortcutInfoByGroup, List<EblanShortcutInfo>>,
    getEblanApplicationInfosByLabelAndTag: GetEblanApplicationInfosByLabelAndTag,
    // Screen and Settings Callbacks
    onUpdateScreen: (Screen) -> Unit,
    onSettings: () -> Unit,
    // Sync and Configure Callbacks
    onStartSyncData: () -> Unit,
    onStopSyncData: () -> Unit,
    onResetConfigureResultCode: () -> Unit,
    // Package and Shortcut Change Callbacks
    onPackageAdded: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onPackageChanged: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onPackageRemoved: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onShortcutsChanged: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    // Page Editing Callbacks
    onEditPage: (
        gridItems: List<GridItem>,
        associate: Associate,
    ) -> Unit,
    onSaveEditPage: (
        id: Int,
        pageItems: List<PageItem>,
        pageItemsToDelete: List<PageItem>,
        associate: Associate,
    ) -> Unit,
    // Application and Widget Queries Callbacks
    onGetEblanAppWidgetProviderInfosByLabel: (String) -> Unit,
    onGetEblanApplicationInfosByLabel: (String) -> Unit,
    onGetEblanApplicationInfosByTagId: (Long?) -> Unit,
    onGetEblanShortcutConfigsByLabel: (String) -> Unit,
    // Grid and Application Management Callbacks
    onEditApplicationInfo: (
        serialNumber: Long,
        componentName: String,
    ) -> Unit,
    onAddEblanApplicationInfoToHomeScreen: (EblanApplicationInfo) -> Unit,
    onUnhideEblanApplicationInfo: (EblanApplicationInfo) -> Unit,
    onResetGrid: () -> Unit,
    onDeleteGridItem: (GridItem) -> Unit,
    onResetGridAfterDeleteGridItem: (GridItem) -> Unit,
    onEditGridItem: (String) -> Unit,
    onGetPinGridItem: (PinItemRequestType) -> Unit,
    onResetPinGridItem: () -> Unit,
    onMoveGridItem: (
        movingGridItem: GridItem,
        x: Int,
        y: Int,
        columns: Int,
        rows: Int,
        gridWidth: Int,
        gridHeight: Int,
    ) -> Unit,
    onCancelPendingMoveGridItem: () -> Unit,
    onFlushPendingMoveGridItem: suspend () -> Unit,
    onUpdateFolderGridItemLabel: (
        folderId: String,
        label: String,
    ) -> Unit,
    onUpdateMoveGridItemResult: (MoveGridItemResult) -> Unit,
    onUpdateGridItemsAfterMove: (MoveGridItemResult) -> Unit,
    onUninstallGridItem: (GridItem) -> Unit,
    onToggleGridItemSelected: (String) -> Unit,
    onSetMultiSelectMode: (Boolean) -> Unit,
    onResizeGridItem: (
        gridItem: GridItem,
        columns: Int,
        rows: Int,
    ) -> Unit,
    onUpdateResizeGridItem: (GridItem) -> Unit,
    onResetGridAfterResize: () -> Unit,
    onUpdateGridItemSource: (GridItemSource) -> Unit,
    onUpdateIsVisibleOverlay: (Boolean) -> Unit,
    onUpdateShortcutConfigIntoShortcutInfoGridItem: (
        moveGridItemResult: MoveGridItemResult,
        pinItemRequestType: PinItemRequestType.ShortcutInfo,
    ) -> Unit,
    onUpdateShortcutConfigGridItem: (
        moveGridItemResult: MoveGridItemResult,
        shortcutIntentName: String?,
        shortcutIntentIcon: ByteArray?,
        shortcutIntentUri: String?,
    ) -> Unit,
    // Folder Management Callbacks
    onMoveFolderGridItem: (
        columns: Int,
        rows: Int,
        folderGridItems: List<GridItem>,
        movingGridItem: GridItem,
        dragX: Int,
        dragY: Int,
        gridWidth: Int,
        gridHeight: Int,
        currentPage: Int,
    ) -> Unit,
    onMoveFolderGridItemOutsideFolder: (GridItem) -> Unit,
    onResetGridAfterMoveFolder: () -> Unit,
    onUpsertFolderGridItemEntry: (FolderEntry) -> Unit,
    onDeleteFolderEntry: (FolderEntry) -> Unit,
    onResetFolderGridItemEntries: () -> Unit,
    onCloseFolderGridItemEntries: () -> Unit,
    onShowFolderWhenDragging: (
        folderEntry: FolderEntry,
        movingGridItem: GridItem,
    ) -> Unit,
    onUpsertFolderEblanApplicationInfoEntry: (FolderEntry) -> Unit,
    onDeleteFolderEblanApplicationInfoEntry: (FolderEntry) -> Unit,
    onEditFolderApplicationInfo: (String) -> Unit,
    onUpdateMoveFolderEblanApplicationInfoGridItemResult: (MoveFolderEblanApplicationInfoGridItemResult) -> Unit,
    onMoveFolderEblanApplicationInfoGridItem: (
        columns: Int,
        rows: Int,
        folderEblanApplicationInfoGridItems: List<FolderEblanApplicationInfoGridItem>,
        folderEblanApplicationInfoGridItem: FolderEblanApplicationInfoGridItem,
        dragX: Int,
        dragY: Int,
        gridWidth: Int,
        gridHeight: Int,
        currentPage: Int,
    ) -> Unit,
    onResetGridAfterMoveFolderEblanApplicationInfo: () -> Unit,
    onMoveFolderEblanApplicationInfoGridItemOutsideFolder: (
        folderId: String,
        isFolder: Boolean,
        movingGridItem: GridItem,
    ) -> Unit,
    onDragFolderEblanApplicationInfo: (
        folderId: String,
        movingGridItem: GridItem,
    ) -> Unit,
    onResetFolderEblanApplicationInfoEntries: () -> Unit,
    onCloseFolderEblanApplicationInfoEntries: () -> Unit,
    onDeleteFolderEblanApplicationInfoGridItems: (String) -> Unit,
    onUpdateGridItemsAfterMoveNewFolder: (
        folderGridItems: List<GridItem>,
        moveGridItemResult: MoveGridItemResult,
    ) -> Unit,
) {
    val paddingValues = WindowInsets.systemBars
        .union(WindowInsets.displayCutout)
        .asPaddingValues()

    var screenIntSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { intSize ->
                screenIntSize = intSize
            },
    ) {
        if (homeUiState is HomeUiState.Success && screenIntSize != IntSize.Zero) {
            Success(
                // State
                homeData = homeUiState.homeData,
                screen = screen,
                screenWidth = screenIntSize.width,
                screenHeight = screenIntSize.height,
                paddingValues = paddingValues,
                isVisibleOverlay = isVisibleOverlay,
                selectedGridItemIds = selectedGridItemIds,
                isMultiSelectMode = isMultiSelectMode,
                dragGridItems = dragGridItems,
                configureResultCode = configureResultCode,
                pageItems = pageItems,
                // Data Providers
                eblanAppWidgetProviderInfos = eblanAppWidgetProviderInfos,
                eblanAppWidgetProviderInfosGroup = eblanAppWidgetProviderInfosGroup,
                eblanApplicationInfoTags = eblanApplicationInfoTags,
                eblanShortcutConfigs = eblanShortcutConfigs,
                eblanShortcutInfosGroup = eblanShortcutInfosGroup,
                getEblanApplicationInfosByLabelAndTag = getEblanApplicationInfosByLabelAndTag,
                // Folder Entries
                folderGridItemEntries = folderGridItemEntries,
                folderEblanApplicationInfoEntries = folderEblanApplicationInfoEntries,
                folderEblanApplicationInfoPopups = folderEblanApplicationInfoPopups,
                // Grid Interaction State
                pinGridItem = pinGridItem,
                resizeGridItem = resizeGridItem,
                gridItemSource = gridItemSource,
                movedGridItemResult = movedGridItemResult,
                moveFolderEblanApplicationInfoGridItemResult = moveFolderEblanApplicationInfoGridItemResult,
                // Screen and Overlay Actions
                onUpdateScreen = onUpdateScreen,
                onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                onResetConfigureResultCode = onResetConfigureResultCode,
                onSettings = onSettings,
                onStartSyncData = onStartSyncData,
                onStopSyncData = onStopSyncData,
                // Grid Management Actions
                onResetGrid = onResetGrid,
                onEditPage = onEditPage,
                onSaveEditPage = onSaveEditPage,
                // Application Info Query Actions
                onGetEblanApplicationInfosByLabel = onGetEblanApplicationInfosByLabel,
                onGetEblanApplicationInfosByTagId = onGetEblanApplicationInfosByTagId,
                onGetEblanAppWidgetProviderInfosByLabel = onGetEblanAppWidgetProviderInfosByLabel,
                onGetEblanShortcutConfigsByLabel = onGetEblanShortcutConfigsByLabel,
                // Grid Item Actions
                onEditApplicationInfo = onEditApplicationInfo,
                onEditGridItem = onEditGridItem,
                onDeleteGridItem = onDeleteGridItem,
                onAddEblanApplicationInfoToHomeScreen = onAddEblanApplicationInfoToHomeScreen,
                onUnhideEblanApplicationInfo = onUnhideEblanApplicationInfo,
                onResetGridAfterDeleteGridItem = onResetGridAfterDeleteGridItem,
                onMoveGridItem = onMoveGridItem,
                onCancelPendingMoveGridItem = onCancelPendingMoveGridItem,
                onFlushPendingMoveGridItem = onFlushPendingMoveGridItem,
                onUpdateFolderGridItemLabel = onUpdateFolderGridItemLabel,
                onUpdateGridItemsAfterMove = onUpdateGridItemsAfterMove,
                onUninstallGridItem = onUninstallGridItem,
                onToggleGridItemSelected = onToggleGridItemSelected,
                onSetMultiSelectMode = onSetMultiSelectMode,
                onUpdateMoveGridItemResult = onUpdateMoveGridItemResult,
                // Pin Item Actions
                onGetPinGridItem = onGetPinGridItem,
                onResetPinGridItem = onResetPinGridItem,
                onUpdateShortcutConfigIntoShortcutInfoGridItem = onUpdateShortcutConfigIntoShortcutInfoGridItem,
                onUpdateShortcutConfigGridItem = onUpdateShortcutConfigGridItem,
                // Resize Grid Item Actions
                onResizeGridItem = onResizeGridItem,
                onUpdateResizeGridItem = onUpdateResizeGridItem,
                onResetGridAfterResize = onResetGridAfterResize,
                // Grid Item Source Actions
                onUpdateGridItemSource = onUpdateGridItemSource,
                // Folder Grid Item Actions
                onUpsertFolderGridItemEntry = onUpsertFolderGridItemEntry,
                onDeleteFolderEntry = onDeleteFolderEntry,
                onResetFolderGridItemEntries = onResetFolderGridItemEntries,
                onCloseFolderGridItemEntries = onCloseFolderGridItemEntries,
                onShowFolderWhenDragging = onShowFolderWhenDragging,
                onMoveFolderGridItem = onMoveFolderGridItem,
                onMoveFolderGridItemOutsideFolder = onMoveFolderGridItemOutsideFolder,
                onResetGridAfterMoveFolder = onResetGridAfterMoveFolder,
                // Folder Application Info Actions
                onUpsertFolderEblanApplicationInfoEntry = onUpsertFolderEblanApplicationInfoEntry,
                onDeleteFolderEblanApplicationInfoEntry = onDeleteFolderEblanApplicationInfoEntry,
                onResetFolderEblanApplicationInfoEntries = onResetFolderEblanApplicationInfoEntries,
                onCloseFolderEblanApplicationInfoEntries = onCloseFolderEblanApplicationInfoEntries,
                onEditFolderApplicationInfo = onEditFolderApplicationInfo,
                onUpdateMoveFolderEblanApplicationInfoGridItemResult = onUpdateMoveFolderEblanApplicationInfoGridItemResult,
                onMoveFolderEblanApplicationInfoGridItem = onMoveFolderEblanApplicationInfoGridItem,
                onResetGridAfterMoveFolderEblanApplicationInfo = onResetGridAfterMoveFolderEblanApplicationInfo,
                onMoveFolderEblanApplicationInfoGridItemOutsideFolder = onMoveFolderEblanApplicationInfoGridItemOutsideFolder,
                onDragFolderEblanApplicationInfo = onDragFolderEblanApplicationInfo,
                onDeleteFolderEblanApplicationInfoGridItems = onDeleteFolderEblanApplicationInfoGridItems,
                // Package Lifecycle Actions
                onPackageAdded = onPackageAdded,
                onPackageChanged = onPackageChanged,
                onPackageRemoved = onPackageRemoved,
                onShortcutsChanged = onShortcutsChanged,
                // New Folder Actions
                onUpdateGridItemsAfterMoveNewFolder = onUpdateGridItemsAfterMoveNewFolder,
            )
        }
    }
}

@Composable
private fun Success(
    // State
    homeData: HomeData,
    screen: Screen,
    screenWidth: Int,
    screenHeight: Int,
    paddingValues: PaddingValues,
    isVisibleOverlay: Boolean,
    selectedGridItemIds: List<String>,
    isMultiSelectMode: Boolean,
    dragGridItems: List<GridItem>,
    configureResultCode: Int?,
    pageItems: List<PageItem>?,
    // Data Providers
    eblanAppWidgetProviderInfos: Map<EblanUser, Map<EblanApplicationInfoGroup, List<EblanAppWidgetProviderInfo>>>,
    eblanAppWidgetProviderInfosGroup: Map<String, List<EblanAppWidgetProviderInfo>>,
    eblanApplicationInfoTags: List<EblanApplicationInfoTag>,
    eblanShortcutConfigs: Map<EblanUser, Map<EblanApplicationInfoGroup, List<EblanShortcutConfig>>>,
    eblanShortcutInfosGroup: Map<EblanShortcutInfoByGroup, List<EblanShortcutInfo>>,
    getEblanApplicationInfosByLabelAndTag: GetEblanApplicationInfosByLabelAndTag,
    // Folder Entries
    folderGridItemEntries: List<FolderEntry>,
    folderEblanApplicationInfoEntries: List<FolderEntry>,
    folderEblanApplicationInfoPopups: Map<String, FolderEblanApplicationInfoPopup>,
    // Grid Interaction State
    pinGridItem: GridItem?,
    resizeGridItem: GridItem?,
    gridItemSource: GridItemSource?,
    movedGridItemResult: MoveGridItemResult?,
    moveFolderEblanApplicationInfoGridItemResult: MoveFolderEblanApplicationInfoGridItemResult?,
    // Modifier
    modifier: Modifier = Modifier,
    // Screen and Overlay Actions
    onUpdateScreen: (Screen) -> Unit,
    onUpdateIsVisibleOverlay: (Boolean) -> Unit,
    onResetConfigureResultCode: () -> Unit,
    onSettings: () -> Unit,
    onStartSyncData: () -> Unit,
    onStopSyncData: () -> Unit,
    // Grid Management Actions
    onResetGrid: () -> Unit,
    onEditPage: (
        gridItems: List<GridItem>,
        associate: Associate,
    ) -> Unit,
    onSaveEditPage: (
        id: Int,
        pageItems: List<PageItem>,
        pageItemsToDelete: List<PageItem>,
        associate: Associate,
    ) -> Unit,
    // Application Info Query Actions
    onGetEblanApplicationInfosByLabel: (String) -> Unit,
    onGetEblanApplicationInfosByTagId: (Long?) -> Unit,
    onGetEblanAppWidgetProviderInfosByLabel: (String) -> Unit,
    onGetEblanShortcutConfigsByLabel: (String) -> Unit,
    // Grid Item Actions
    onEditApplicationInfo: (
        serialNumber: Long,
        componentName: String,
    ) -> Unit,
    onAddEblanApplicationInfoToHomeScreen: (EblanApplicationInfo) -> Unit,
    onUnhideEblanApplicationInfo: (EblanApplicationInfo) -> Unit,
    onEditGridItem: (String) -> Unit,
    onDeleteGridItem: (GridItem) -> Unit,
    onResetGridAfterDeleteGridItem: (GridItem) -> Unit,
    onMoveGridItem: (
        movingGridItem: GridItem,
        x: Int,
        y: Int,
        columns: Int,
        rows: Int,
        gridWidth: Int,
        gridHeight: Int,
    ) -> Unit,
    onCancelPendingMoveGridItem: () -> Unit,
    onFlushPendingMoveGridItem: suspend () -> Unit,
    onUpdateFolderGridItemLabel: (
        folderId: String,
        label: String,
    ) -> Unit,
    onUpdateGridItemsAfterMove: (MoveGridItemResult) -> Unit,
    onUninstallGridItem: (GridItem) -> Unit,
    onToggleGridItemSelected: (String) -> Unit,
    onSetMultiSelectMode: (Boolean) -> Unit,
    onUpdateMoveGridItemResult: (MoveGridItemResult) -> Unit,
    // Pin Item Actions
    onGetPinGridItem: (PinItemRequestType) -> Unit,
    onResetPinGridItem: () -> Unit,
    onUpdateShortcutConfigIntoShortcutInfoGridItem: (
        moveGridItemResult: MoveGridItemResult,
        pinItemRequestType: PinItemRequestType.ShortcutInfo,
    ) -> Unit,
    onUpdateShortcutConfigGridItem: (
        moveGridItemResult: MoveGridItemResult,
        shortcutIntentName: String?,
        shortcutIntentIcon: ByteArray?,
        shortcutIntentUri: String?,
    ) -> Unit,
    // Resize Grid Item Actions
    onResizeGridItem: (
        gridItem: GridItem,
        columns: Int,
        rows: Int,
    ) -> Unit,
    onUpdateResizeGridItem: (GridItem) -> Unit,
    onResetGridAfterResize: () -> Unit,
    // Grid Item Source Actions
    onUpdateGridItemSource: (GridItemSource) -> Unit,
    // Folder Grid Item Actions
    onUpsertFolderGridItemEntry: (FolderEntry) -> Unit,
    onDeleteFolderEntry: (FolderEntry) -> Unit,
    onResetFolderGridItemEntries: () -> Unit,
    onCloseFolderGridItemEntries: () -> Unit,
    onShowFolderWhenDragging: (
        folderEntry: FolderEntry,
        movingGridItem: GridItem,
    ) -> Unit,
    onMoveFolderGridItem: (
        columns: Int,
        rows: Int,
        folderGridItems: List<GridItem>,
        movingGridItem: GridItem,
        dragX: Int,
        dragY: Int,
        gridWidth: Int,
        gridHeight: Int,
        currentPage: Int,
    ) -> Unit,
    onMoveFolderGridItemOutsideFolder: (GridItem) -> Unit,
    onResetGridAfterMoveFolder: () -> Unit,
    // Folder Application Info Actions
    onUpsertFolderEblanApplicationInfoEntry: (FolderEntry) -> Unit,
    onDeleteFolderEblanApplicationInfoEntry: (FolderEntry) -> Unit,
    onResetFolderEblanApplicationInfoEntries: () -> Unit,
    onCloseFolderEblanApplicationInfoEntries: () -> Unit,
    onEditFolderApplicationInfo: (String) -> Unit,
    onUpdateMoveFolderEblanApplicationInfoGridItemResult: (MoveFolderEblanApplicationInfoGridItemResult) -> Unit,
    onMoveFolderEblanApplicationInfoGridItem: (
        columns: Int,
        rows: Int,
        folderEblanApplicationInfoGridItems: List<FolderEblanApplicationInfoGridItem>,
        folderEblanApplicationInfoGridItem: FolderEblanApplicationInfoGridItem,
        dragX: Int,
        dragY: Int,
        gridWidth: Int,
        gridHeight: Int,
        currentPage: Int,
    ) -> Unit,
    onResetGridAfterMoveFolderEblanApplicationInfo: () -> Unit,
    onMoveFolderEblanApplicationInfoGridItemOutsideFolder: (
        folderId: String,
        isFolder: Boolean,
        movingGridItem: GridItem,
    ) -> Unit,
    onDragFolderEblanApplicationInfo: (
        folderId: String,
        movingGridItem: GridItem,
    ) -> Unit,
    onDeleteFolderEblanApplicationInfoGridItems: (String) -> Unit,
    // Package Lifecycle Actions
    onPackageAdded: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onPackageChanged: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onPackageRemoved: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onShortcutsChanged: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    // New Folder Actions
    onUpdateGridItemsAfterMoveNewFolder: (
        folderGridItems: List<GridItem>,
        moveGridItemResult: MoveGridItemResult,
    ) -> Unit,
) {
    val activity = LocalActivity.current
    val homeSettings = homeData.userData.homeSettings

    val textColor by produceHomeTextColorState(
        configuredTextColor = TextColor.System,
        theme = homeData.userData.generalSettings.theme,
    )

    AnimatedContent(
        modifier = modifier,
        targetState = screen,
    ) { targetState ->
        when (targetState) {
            Screen.Pager -> {
                PagerScreen(
                    // Screen Dimensions
                    screenWidth = screenWidth,
                    screenHeight = screenHeight,
                    // Settings
                    homeSettings = homeData.userData.homeSettings,
                    folderSettings = homeData.userData.folderSettings,
                    gestureSettings = homeData.userData.gestureSettings,
                    syncData = homeData.userData.experimentalSettings.syncData,
                    lockMovement = homeData.userData.experimentalSettings.lockMovement,
                    gridItemAnimation = homeData.userData.experimentalSettings.gridItemAnimation,
                    textColor = textColor,
                    iconShape = homeData.userData.generalSettings.iconShape,
                    // System Features
                    hasSystemFeatureAppWidgets = homeData.hasSystemFeatureAppWidgets,
                    hasShortcutHostPermission = homeData.hasShortcutHostPermission,
                    // Data
                    eblanApplicationInfos = homeData.eblanApplicationInfos,
                    gridItems = homeData.gridItems,
                    gridItemsByPage = getDisplayGridItemsByPage(
                        gridItemsByPage = homeData.gridItemsByPage,
                        dragGridItems = dragGridItems,
                        associate = Associate.Grid,
                    ),
                    dockGridItemsByPage = getDisplayGridItemsByPage(
                        gridItemsByPage = homeData.dockGridItemsByPage,
                        dragGridItems = dragGridItems,
                        associate = Associate.Dock,
                    ),
                    folderGridItemEntries = folderGridItemEntries,
                    folderEblanApplicationInfoEntries = folderEblanApplicationInfoEntries,
                    eblanApplicationInfoTags = eblanApplicationInfoTags,
                    eblanAppWidgetProviderInfos = eblanAppWidgetProviderInfos,
                    eblanAppWidgetProviderInfosGroup = eblanAppWidgetProviderInfosGroup,
                    eblanShortcutConfigs = eblanShortcutConfigs,
                    eblanShortcutInfosGroup = eblanShortcutInfosGroup,
                    folderPopups = homeData.folderPopups,
                    folderEblanApplicationInfoPopups = folderEblanApplicationInfoPopups,
                    iconPackFilePaths = homeData.iconPackFilePaths,
                    getEblanApplicationInfosByLabelAndTag = getEblanApplicationInfosByLabelAndTag,
                    // State
                    configureResultCode = configureResultCode,
                    moveGridItemResult = movedGridItemResult,
                    moveFolderEblanApplicationInfoGridItemResult = moveFolderEblanApplicationInfoGridItemResult,
                    pinGridItem = pinGridItem,
                    resizeGridItem = resizeGridItem,
                    gridItemSource = gridItemSource,
                    isVisibleOverlay = isVisibleOverlay,
                    selectedGridItemIds = selectedGridItemIds,
                    isMultiSelectMode = isMultiSelectMode,
                    // Layout
                    paddingValues = paddingValues,
                    // Callbacks - Data Management
                    onStartSyncData = onStartSyncData,
                    onStopSyncData = onStopSyncData,
                    onResetGrid = onResetGrid,
                    onResetConfigureResultCode = onResetConfigureResultCode,
                    onResetPinGridItem = onResetPinGridItem,
                    onResetFolderGridItemEntries = onResetFolderGridItemEntries,
                    onCloseFolderGridItemEntries = onCloseFolderGridItemEntries,
                    onResetFolderEblanApplicationInfoEntries = onResetFolderEblanApplicationInfoEntries,
                    onCloseFolderEblanApplicationInfoEntries = onCloseFolderEblanApplicationInfoEntries,
                    // Callbacks - Grid Item Actions
                    onDeleteGridItem = onDeleteGridItem,
                    onAddEblanApplicationInfoToHomeScreen = onAddEblanApplicationInfoToHomeScreen,
                    onUnhideEblanApplicationInfo = onUnhideEblanApplicationInfo,
                    onResetGridAfterDeleteGridItem = onResetGridAfterDeleteGridItem,
                    onUpdateGridItemsAfterMove = onUpdateGridItemsAfterMove,
                    onUninstallGridItem = onUninstallGridItem,
                    onToggleGridItemSelected = onToggleGridItemSelected,
                    onSetMultiSelectMode = onSetMultiSelectMode,
                    onEditGridItem = onEditGridItem,
                    onMoveGridItem = onMoveGridItem,
                    onCancelPendingMoveGridItem = onCancelPendingMoveGridItem,
                    onFlushPendingMoveGridItem = onFlushPendingMoveGridItem,
                    onUpdateFolderGridItemLabel = onUpdateFolderGridItemLabel,
                    onResizeGridItem = onResizeGridItem,
                    onResizeCancel = onResetGridAfterResize,
                    onResizeEnd = onResetGridAfterResize,
                    onUpdateResizeGridItem = onUpdateResizeGridItem,
                    onUpdateGridItemSource = onUpdateGridItemSource,
                    onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                    onUpdateMoveGridItemResult = onUpdateMoveGridItemResult,
                    onUpdateGridItemsAfterMoveNewFolder = onUpdateGridItemsAfterMoveNewFolder,
                    onUpdateShortcutConfigIntoShortcutInfoGridItem = onUpdateShortcutConfigIntoShortcutInfoGridItem,
                    onUpdateShortcutConfigGridItem = onUpdateShortcutConfigGridItem,
                    // Callbacks - Folder Actions
                    onResetGridAfterMoveFolder = onResetGridAfterMoveFolder,
                    onUpsertFolderGridItemEntry = onUpsertFolderGridItemEntry,
                    onDeleteFolderGridItemEntry = onDeleteFolderEntry,
                    onUpsertFolderEblanApplicationInfoEntry = onUpsertFolderEblanApplicationInfoEntry,
                    onDeleteFolderEblanApplicationInfoEntry = onDeleteFolderEblanApplicationInfoEntry,
                    onMoveFolderGridItem = onMoveFolderGridItem,
                    onMoveFolderGridItemOutsideFolder = onMoveFolderGridItemOutsideFolder,
                    onShowFolderWhenDragging = onShowFolderWhenDragging,
                    onEditFolderApplicationInfo = onEditFolderApplicationInfo,
                    onUpdateMoveFolderEblanApplicationInfoGridItemResult = onUpdateMoveFolderEblanApplicationInfoGridItemResult,
                    onMoveFolderEblanApplicationInfoGridItem = onMoveFolderEblanApplicationInfoGridItem,
                    onDragEndAfterMoveFolderEblanApplicationInfo = onResetGridAfterMoveFolderEblanApplicationInfo,
                    onMoveFolderEblanApplicationInfoGridItemOutsideFolder = onMoveFolderEblanApplicationInfoGridItemOutsideFolder,
                    onDragFolderEblanApplicationInfo = onDragFolderEblanApplicationInfo,
                    onDeleteFolderEblanApplicationInfoGridItems = onDeleteFolderEblanApplicationInfoGridItems,
                    // Callbacks - Application Info Actions
                    onEditApplicationInfo = onEditApplicationInfo,
                    onPackageRemoved = onPackageRemoved,
                    onPackageAdded = onPackageAdded,
                    onPackageChanged = onPackageChanged,
                    onShortcutsChanged = onShortcutsChanged,
                    // Callbacks - Page and Widget Actions
                    onEditPage = onEditPage,
                    onGetEblanAppWidgetProviderInfosByLabel = onGetEblanAppWidgetProviderInfosByLabel,
                    onGetEblanApplicationInfosByLabel = onGetEblanApplicationInfosByLabel,
                    onGetEblanApplicationInfosByTagId = onGetEblanApplicationInfosByTagId,
                    onGetEblanShortcutConfigsByLabel = onGetEblanShortcutConfigsByLabel,
                    onGetPinGridItem = onGetPinGridItem,
                    // Callbacks - General UI
                    onSettings = onSettings,
                )
            }

            Screen.Loading -> LoadingScreen()

            Screen.EditGridPage -> {
                EditGridPageScreen(
                    // Content
                    pageItems = pageItems,
                    folderPopupGridItems = homeData.folderPopups,
                    iconPackFilePaths = homeData.iconPackFilePaths,
                    // Layout
                    paddingValues = paddingValues,
                    screenWidth = screenWidth,
                    screenHeight = screenHeight,
                    // Configuration
                    hasShortcutHostPermission = homeData.hasShortcutHostPermission,
                    initialPage = homeData.userData.homeSettings.initialPage,
                    columns = homeData.userData.homeSettings.columns,
                    rows = homeData.userData.homeSettings.rows,
                    gridItemSettings = homeData.userData.homeSettings.gridItemSettings,
                    folderCornerRadius = homeData.userData.folderSettings.folderCornerRadius,
                    // Appearance
                    textColor = textColor,
                    iconShape = homeData.userData.generalSettings.iconShape,
                    folderBackgroundColor = homeData.userData.folderSettings.folderBackgroundColor,
                    customFolderBackgroundColor = homeData.userData.folderSettings.customFolderBackgroundColor,
                    folderBorderColor = homeData.userData.folderSettings.folderBorderColor,
                    customFolderBorderColor = homeData.userData.folderSettings.customFolderBorderColor,
                    folderBorderWidth = homeData.userData.folderSettings.borderWidth,
                    systemCustomTextColor = homeData.userData.homeSettings.gridItemSettings.customTextColor,
                    // Actions
                    onSaveEditPage = onSaveEditPage,
                    onUpdateScreen = onUpdateScreen,
                )
            }

            Screen.EditDockGridPage -> {
                EditDockGridPageScreen(
                    // Content
                    pageItems = pageItems,
                    folderPopupGridItems = homeData.folderPopups,
                    hasShortcutHostPermission = homeData.hasShortcutHostPermission,
                    // Settings
                    dockInitialPage = homeData.userData.homeSettings.dockInitialPage,
                    rows = homeData.userData.homeSettings.rows,
                    dockColumns = homeData.userData.homeSettings.dockColumns,
                    dockRows = homeData.userData.homeSettings.dockRows,
                    pageIndicatorType = homeData.userData.homeSettings.pageIndicatorType,
                    dockGridItemSettings = homeData.userData.homeSettings.dockGridItemSettings,
                    folderCornerRadius = homeData.userData.folderSettings.folderCornerRadius,
                    // Appearance
                    textColor = textColor,
                    iconShape = homeData.userData.generalSettings.iconShape,
                    systemCustomTextColor = homeData.userData.homeSettings.dockGridItemSettings.customTextColor,
                    folderBackgroundColor = homeData.userData.folderSettings.folderBackgroundColor,
                    customFolderBackgroundColor = homeData.userData.folderSettings.customFolderBackgroundColor,
                    folderBorderColor = homeData.userData.folderSettings.folderBorderColor,
                    customFolderBorderColor = homeData.userData.folderSettings.customFolderBorderColor,
                    folderBorderWidth = homeData.userData.folderSettings.borderWidth,
                    iconPackFilePaths = homeData.iconPackFilePaths,
                    // Layout
                    paddingValues = paddingValues,
                    screenHeight = screenHeight,
                    // Callbacks
                    onSaveEditPage = onSaveEditPage,
                    onUpdateScreen = onUpdateScreen,
                )
            }
        }
    }

    RequestPermissionsEffect()
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
private fun RequestPermissionsEffect(modifier: Modifier = Modifier) {
    val notificationsPermissionState =
        rememberMultiplePermissionsState(
            permissions = buildList {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    add(Manifest.permission.POST_NOTIFICATIONS)
                }
                add(Manifest.permission.CALL_PHONE)
            },
        )

    var showTextDialog by remember { mutableStateOf(false) }

    LaunchedEffect(notificationsPermissionState) {
        if (notificationsPermissionState.shouldShowRationale) {
            showTextDialog = true
        } else {
            notificationsPermissionState.launchMultiplePermissionRequest()
        }
    }

    if (showTextDialog) {
        TextDialog(
            // Content
            title = stringResource(R.string.request_permissions),
            text = stringResource(R.string.allow_permissions_so_we_can_inform_you_about_important_crash_reports_and_make_phone_shortcuts),
            // Layout
            modifier = modifier,
            // Callbacks
            onDismissRequest = {
                showTextDialog = false
            },
            onClick = {
                notificationsPermissionState.launchMultiplePermissionRequest()

                showTextDialog = false
            },
        )
    }
}

@Composable
private fun produceHomeTextColorState(
    configuredTextColor: TextColor?,
    theme: Theme?,
): State<TextColor> {
    val wallpaperManager = LocalWallpaperManager.current
    val isSystemDarkTheme = isSystemInDarkTheme()

    return produceState(
        TextColor.System,
        configuredTextColor,
        theme,
        wallpaperManager,
        isSystemDarkTheme,
    ) {
        if (configuredTextColor == null || theme == null) {
            value = TextColor.System
            return@produceState
        }

        wallpaperManager.getColorsChanged().collect { colorHints ->
            value = if (configuredTextColor != TextColor.System) {
                configuredTextColor
            } else if (colorHints != null) {
                if (colorHints and wallpaperManager.hintSupportsDarkText != 0) {
                    TextColor.Dark
                } else {
                    TextColor.Light
                }
            } else {
                when (theme) {
                    Theme.Light -> TextColor.Light

                    Theme.Dark -> TextColor.Dark

                    Theme.System,
                    Theme.Wallpaper,
                    -> if (isSystemDarkTheme) TextColor.Dark else TextColor.Light
                }
            }
        }
    }
}

/**
 * 拖动期间渲染用的分页布局：拖动触及的页面用内存中已解析的布局（含退避位移）覆盖
 * 数据库流出的布局，松手提交前退避位移只对 UI 生效。
 */
internal fun getDisplayGridItemsByPage(
    gridItemsByPage: Map<Int, List<GridItem>>,
    dragGridItems: List<GridItem>,
    associate: Associate,
): Map<Int, List<GridItem>> {
    val dragGridItemsByPage = dragGridItems
        .filter { currentGridItem -> currentGridItem.associate == associate }
        .groupBy { currentGridItem -> currentGridItem.page }

    if (dragGridItemsByPage.isEmpty()) return gridItemsByPage

    return gridItemsByPage.toMutableMap().apply {
        putAll(dragGridItemsByPage)
    }
}
