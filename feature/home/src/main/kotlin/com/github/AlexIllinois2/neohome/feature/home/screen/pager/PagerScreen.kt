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
package com.github.AlexIllinois2.neohome.feature.home.screen.pager

import android.content.ClipDescription
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.ActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.content.pm.ShortcutInfo
import android.net.Uri
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.os.UserHandle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import java.io.File
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.mimeTypes
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import android.graphics.Rect
import androidx.core.util.Consumer
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.github.AlexIllinois2.neohome.designsystem.icon.EblanLauncherIcons
import com.github.AlexIllinois2.neohome.domain.grid.getDockHeight
import com.github.AlexIllinois2.neohome.domain.grid.getPageIndicatorHeight
import com.github.AlexIllinois2.neohome.domain.model.application.EblanApplicationInfo
import com.github.AlexIllinois2.neohome.domain.model.application.EblanApplicationInfoGroup
import com.github.AlexIllinois2.neohome.domain.model.application.EblanApplicationInfoTag
import com.github.AlexIllinois2.neohome.domain.model.application.GetEblanApplicationInfosByLabelAndTag
import com.github.AlexIllinois2.neohome.domain.model.folder.FolderEblanApplicationInfo
import com.github.AlexIllinois2.neohome.domain.model.folder.FolderEblanApplicationInfoGridItem
import com.github.AlexIllinois2.neohome.domain.model.folder.FolderEblanApplicationInfoGridItemData
import com.github.AlexIllinois2.neohome.domain.model.folder.FolderEblanApplicationInfoPopup
import com.github.AlexIllinois2.neohome.domain.model.folder.FolderEntry
import com.github.AlexIllinois2.neohome.domain.model.folder.FolderPopup
import com.github.AlexIllinois2.neohome.domain.model.grid.Associate
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemData
import com.github.AlexIllinois2.neohome.domain.model.grid.MoveFolderEblanApplicationInfoGridItemResult
import com.github.AlexIllinois2.neohome.domain.model.grid.MoveGridItemResult
import com.github.AlexIllinois2.neohome.domain.model.launcherapps.EblanUser
import com.github.AlexIllinois2.neohome.domain.model.launcherapps.PinItemRequestType
import com.github.AlexIllinois2.neohome.domain.model.shortcutconfig.EblanShortcutConfig
import com.github.AlexIllinois2.neohome.domain.model.shortcutinfo.EblanShortcutInfo
import com.github.AlexIllinois2.neohome.domain.model.shortcutinfo.EblanShortcutInfoByGroup
import com.github.AlexIllinois2.neohome.domain.model.userdata.EblanAction
import com.github.AlexIllinois2.neohome.domain.model.userdata.EblanActionType
import com.github.AlexIllinois2.neohome.domain.model.userdata.FolderSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.GestureSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.HomeSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.IconShape
import com.github.AlexIllinois2.neohome.domain.model.userdata.PageIndicatorType
import com.github.AlexIllinois2.neohome.domain.model.userdata.ScreenOrientation
import com.github.AlexIllinois2.neohome.domain.model.userdata.TextColor
import com.github.AlexIllinois2.neohome.domain.model.widget.EblanAppWidgetProviderInfo
import com.github.AlexIllinois2.neohome.feature.home.R
import com.github.AlexIllinois2.neohome.feature.home.component.DragTargetBorder
import com.github.AlexIllinois2.neohome.feature.home.component.GridLayout
import com.github.AlexIllinois2.neohome.feature.home.component.HomeHandler
import com.github.AlexIllinois2.neohome.feature.home.component.PageIndicator
import com.github.AlexIllinois2.neohome.feature.home.component.SparkleGridLayout
import com.github.AlexIllinois2.neohome.feature.home.component.pagerTransitionEffect
import com.github.AlexIllinois2.neohome.feature.home.model.Drag
import com.github.AlexIllinois2.neohome.feature.home.model.GridItemSource
import com.github.AlexIllinois2.neohome.feature.home.model.SharedElementKey
import com.github.AlexIllinois2.neohome.feature.home.screen.folder.FolderGridItemPopup
import com.github.AlexIllinois2.neohome.feature.home.screen.folder.FolderScreen
import com.github.AlexIllinois2.neohome.feature.home.screen.pager.griditem.InteractiveGridItem
import com.github.AlexIllinois2.neohome.feature.home.screen.resize.ResizeScreen
import com.github.AlexIllinois2.neohome.feature.home.screen.search.HomeSearchBar
import com.github.AlexIllinois2.neohome.feature.home.screen.search.HomeSearchBarHeight
import com.github.AlexIllinois2.neohome.feature.home.screen.search.SearchScreen
import com.github.AlexIllinois2.neohome.feature.home.screen.search.SearchWindowBlurEffect
import com.github.AlexIllinois2.neohome.feature.home.screen.search.rememberIsBackgroundBlurSupported
import com.github.AlexIllinois2.neohome.feature.home.screen.search.rememberSearchOpenProgress
import com.github.AlexIllinois2.neohome.feature.home.screen.search.searchContentBlur
import com.github.AlexIllinois2.neohome.feature.home.screen.shortcutconfig.ShortcutConfigScreen
import com.github.AlexIllinois2.neohome.feature.home.screen.widget.AppWidgetScreen
import com.github.AlexIllinois2.neohome.feature.home.screen.widget.WidgetScreen
import com.github.AlexIllinois2.neohome.feature.home.util.calculatePage
import com.github.AlexIllinois2.neohome.feature.home.util.getBackgroundColor
import com.github.AlexIllinois2.neohome.feature.home.util.getGridItemTextColor
import com.github.AlexIllinois2.neohome.feature.home.util.getTextColor
import com.github.AlexIllinois2.neohome.platform.service.EblanNotificationListenerService
import com.github.AlexIllinois2.neohome.platform.usermanager.AndroidUserManagerWrapper
import com.github.AlexIllinois2.neohome.ui.local.LocalAppWidgetHost
import com.github.AlexIllinois2.neohome.ui.local.LocalAppWidgetManager
import com.github.AlexIllinois2.neohome.ui.local.LocalImageSerializer
import com.github.AlexIllinois2.neohome.ui.local.LocalLauncherApps
import com.github.AlexIllinois2.neohome.ui.local.LocalPinItemRequest
import com.github.AlexIllinois2.neohome.ui.local.LocalUserManager
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.time.Duration.Companion.milliseconds

// 拖动图标时第二根手指翻页的速度估算参数：保留最近 250ms 的位置采样，
// 用于抬手时判断是否触发“快甩翻页”。窗口故意比常规的 100ms 宽——
// 拖拽会话中事件流可能被节流，太窄的窗口会低估速度导致快甩翻不了页。
private const val VELOCITY_SAMPLE_COUNT = 30

private const val VELOCITY_WINDOW_MS = 250L

// 中等速度滑动时，页面沿滑动方向移动超过这个页宽比例就视为“快速短滑”提交翻页。
private const val PAGING_SOFT_FLING_OFFSET_THRESHOLD = 0.06f

// 拖动图标到屏幕顶部的卸载区高度（dp），松手即进入系统卸载流程。
private const val UNINSTALL_ZONE_HEIGHT_DP = 64

// 双指捏合（进入多选）与双指张开（退出多选）的缩放阈值：两指间距相对第二指
// 按下时刻收缩/张开超过该比例、且绝对位移超过 touchSlop 才触发，避免误触。
private const val PINCH_IN_FACTOR = 0.75f

private const val PINCH_OUT_FACTOR = 1.35f

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PagerScreen(
    // Screen Dimensions
    screenWidth: Int,
    screenHeight: Int,
    // Settings
    homeSettings: HomeSettings,
    folderSettings: FolderSettings,
    gestureSettings: GestureSettings,
    syncData: Boolean,
    lockMovement: Boolean,
    gridItemAnimation: Boolean,
    textColor: TextColor,
    iconShape: IconShape,
    // System Features
    hasSystemFeatureAppWidgets: Boolean,
    hasShortcutHostPermission: Boolean,
    // Data
    eblanApplicationInfos: List<EblanApplicationInfo>,
    gridItems: List<GridItem>,
    gridItemsByPage: Map<Int, List<GridItem>>,
    dockGridItemsByPage: Map<Int, List<GridItem>>,
    folderGridItemEntries: List<FolderEntry>,
    folderEblanApplicationInfoEntries: List<FolderEntry>,
    eblanApplicationInfoTags: List<EblanApplicationInfoTag>,
    eblanAppWidgetProviderInfos: Map<EblanUser, Map<EblanApplicationInfoGroup, List<EblanAppWidgetProviderInfo>>>,
    eblanAppWidgetProviderInfosGroup: Map<String, List<EblanAppWidgetProviderInfo>>,
    eblanShortcutConfigs: Map<EblanUser, Map<EblanApplicationInfoGroup, List<EblanShortcutConfig>>>,
    eblanShortcutInfosGroup: Map<EblanShortcutInfoByGroup, List<EblanShortcutInfo>>,
    folderPopups: Map<String, FolderPopup>,
    folderEblanApplicationInfoPopups: Map<String, FolderEblanApplicationInfoPopup>,
    iconPackFilePaths: Map<String, String?>,
    getEblanApplicationInfosByLabelAndTag: GetEblanApplicationInfosByLabelAndTag,
    // State
    configureResultCode: Int?,
    moveGridItemResult: MoveGridItemResult?,
    moveFolderEblanApplicationInfoGridItemResult: MoveFolderEblanApplicationInfoGridItemResult?,
    pinGridItem: GridItem?,
    resizeGridItem: GridItem?,
    gridItemSource: GridItemSource?,
    isVisibleOverlay: Boolean,
    selectedGridItemIds: List<String>,
    isMultiSelectMode: Boolean,
    // Layout
    paddingValues: PaddingValues,
    modifier: Modifier = Modifier,
    // Callbacks - Data Management
    onStartSyncData: () -> Unit,
    onStopSyncData: () -> Unit,
    onResetGrid: () -> Unit,
    onResetConfigureResultCode: () -> Unit,
    onResetPinGridItem: () -> Unit,
    onResetFolderGridItemEntries: () -> Unit,
    onCloseFolderGridItemEntries: () -> Unit,
    onResetFolderEblanApplicationInfoEntries: () -> Unit,
    onCloseFolderEblanApplicationInfoEntries: () -> Unit,
    // Callbacks - Grid Item Actions
    onDeleteGridItem: (GridItem) -> Unit,
    onAddEblanApplicationInfoToHomeScreen: (EblanApplicationInfo) -> Unit,
    onUnhideEblanApplicationInfo: (EblanApplicationInfo) -> Unit,
    onResetGridAfterDeleteGridItem: (GridItem) -> Unit,
    onUpdateGridItemsAfterMove: (MoveGridItemResult) -> Unit,
    onUninstallGridItem: (GridItem) -> Unit,
    onToggleGridItemSelected: (String) -> Unit,
    onSetMultiSelectMode: (Boolean) -> Unit,
    onEditGridItem: (String) -> Unit,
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
    onResizeGridItem: (
        gridItem: GridItem,
        columns: Int,
        rows: Int,
    ) -> Unit,
    onResizeCancel: () -> Unit,
    onResizeEnd: () -> Unit,
    onUpdateResizeGridItem: (GridItem) -> Unit,
    onUpdateGridItemSource: (GridItemSource) -> Unit,
    onUpdateIsVisibleOverlay: (Boolean) -> Unit,
    onUpdateMoveGridItemResult: (MoveGridItemResult) -> Unit,
    onUpdateGridItemsAfterMoveNewFolder: (
        folderGridItems: List<GridItem>,
        moveGridItemResult: MoveGridItemResult,
    ) -> Unit,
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
    // Callbacks - Folder Actions
    onResetGridAfterMoveFolder: () -> Unit,
    onUpsertFolderGridItemEntry: (FolderEntry) -> Unit,
    onDeleteFolderGridItemEntry: (FolderEntry) -> Unit,
    onUpsertFolderEblanApplicationInfoEntry: (FolderEntry) -> Unit,
    onDeleteFolderEblanApplicationInfoEntry: (FolderEntry) -> Unit,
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
    onShowFolderWhenDragging: (
        folderEntry: FolderEntry,
        movingGridItem: GridItem,
    ) -> Unit,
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
    onDragEndAfterMoveFolderEblanApplicationInfo: () -> Unit,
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
    // Callbacks - Application Info Actions
    onEditApplicationInfo: (
        serialNumber: Long,
        componentName: String,
    ) -> Unit,
    onPackageRemoved: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onPackageAdded: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onPackageChanged: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onShortcutsChanged: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    // Callbacks - Page and Widget Actions
    onEditPage: (
        gridItems: List<GridItem>,
        associate: Associate,
    ) -> Unit,
    onGetEblanAppWidgetProviderInfosByLabel: (String) -> Unit,
    onGetEblanApplicationInfosByLabel: (String) -> Unit,
    onGetEblanApplicationInfosByTagId: (Long?) -> Unit,
    onGetEblanShortcutConfigsByLabel: (String) -> Unit,
    onGetPinGridItem: (PinItemRequestType) -> Unit,
    // Callbacks - General UI
    onSettings: () -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    val androidLauncherAppsWrapper = LocalLauncherApps.current
    val view = LocalView.current
    val activity = LocalActivity.current as ComponentActivity
    val density = LocalDensity.current
    val context = LocalContext.current
    val androidUserManagerWrapper = LocalUserManager.current
    val androidImageSerializer = LocalImageSerializer.current
    val androidAppWidgetManagerWrapper = LocalAppWidgetManager.current
    val androidAppWidgetHostWrapper = LocalAppWidgetHost.current

    val scope = rememberCoroutineScope()

    // 拖动图标时第二根手指翻页的速度阈值（px/s）：
    // - 硬 fling（约 250dp/s）：高于阈值按甩动方向翻一页；
    // - 软提交（约 100dp/s）：中等速度且页面已沿滑动方向移动少量距离，同样直接翻页，
    //   实现“快速滑一点距离就能切换桌面”的手感；
    // - 低于软阈值按距离吸附到最近页面。
    val pagingFlingVelocityPx = with(density) { 250.dp.toPx() }

    val pagingSoftFlingVelocityPx = with(density) { 100.dp.toPx() }

    val pagerScreenState = rememberPagerScreenState(
        // Settings
        gestureSettings = gestureSettings,
        wallpaperScroll = homeSettings.wallpaperScroll,
        pageCount = homeSettings.pageCount,
        infiniteScroll = homeSettings.infiniteScroll,
        initialPage = homeSettings.initialPage,
        dockInfiniteScroll = false,
        dockInitialPage = 0,
        dockPageCount = 1,
        // Dimensions
        screenHeight = screenHeight,
        // Callbacks
        onGetPinGridItem = onGetPinGridItem,
        onResetPinGridItem = onResetPinGridItem,
    )

    val homeComponentNames = remember(gridItems) {
        gridItems.mapNotNull { currentGridItem ->
            (currentGridItem.data as? GridItemData.ApplicationInfo)?.componentName
        }.toSet()
    }

    val leftPadding = with(density) {
        paddingValues.calculateLeftPadding(layoutDirection).roundToPx()
    }

    val rightPadding = with(density) {
        paddingValues.calculateRightPadding(layoutDirection).roundToPx()
    }

    val topPadding = with(density) {
        paddingValues.calculateTopPadding().roundToPx()
    }

    val bottomPadding = with(density) {
        paddingValues.calculateBottomPadding().roundToPx()
    }

    val horizontalPadding = leftPadding + rightPadding

    val verticalPadding = topPadding + bottomPadding

    val safeDrawingWidth = screenWidth - horizontalPadding

    val safeDrawingHeight = screenHeight - verticalPadding

    val pageIndicatorHeight = getPageIndicatorHeight(homeSettings.pageIndicatorType).dp

    val pageIndicatorHeightPx = with(density) {
        pageIndicatorHeight.roundToPx()
    }

    val searchBarHeightPx = with(density) {
        HomeSearchBarHeight.roundToPx()
    }

    val dockHeightPx = getDockHeight(
        enableDock = true,
        rows = homeSettings.rows,
        dockRows = homeSettings.dockRows,
        availableHeight = safeDrawingHeight - pageIndicatorHeightPx - searchBarHeightPx,
    )

    val dockHeight = with(density) {
        dockHeightPx.toDp()
    }

    val dockTopLeft = safeDrawingHeight - dockHeightPx - searchBarHeightPx

    val gridHeight = safeDrawingHeight - pageIndicatorHeightPx - dockHeightPx - searchBarHeightPx

    val currentGridItemSource = rememberUpdatedState(gridItemSource)
    val currentIsVisibleOverlay = rememberUpdatedState(isVisibleOverlay)
    val currentMoveGridItemResult = rememberUpdatedState(moveGridItemResult)
    val hasFolderGridItemEntries = rememberUpdatedState(folderGridItemEntries.isNotEmpty())

    var sharedTransitionLayoutCoordinates by remember {
        mutableStateOf<LayoutCoordinates?>(null)
    }

    val appWidgetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { currentActivityResult ->
        handleAppWidgetLauncherResult(
            // Result and Manager
            androidAppWidgetManagerWrapper = androidAppWidgetManagerWrapper,
            moveGridItemResult = currentMoveGridItemResult.value,
            result = currentActivityResult,
            lastAppWidgetId = pagerScreenState.lastAppWidgetId,
            // Screen and Grid Configuration
            columns = homeSettings.columns,
            density = density,
            rows = homeSettings.rows,
            safeDrawingWidth = safeDrawingWidth,
            safeDrawingHeight = safeDrawingHeight,
            dockHeightPx = dockHeightPx,
            pageIndicatorHeightPx = pageIndicatorHeightPx,
            // Callbacks
            onUpdateWidgetGridItem = pagerScreenState::updateWidgetGridItem,
            onResetGridAfterDeleteGridItem = onResetGridAfterDeleteGridItem,
            onUpdateLastAppWidgetId = pagerScreenState::updateLastAppWidgetId,
        )
    }

    val shortcutConfigLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { currentActivityResult ->
        scope.launch {
            handleShortcutConfigLauncherResult(
                // Result Parameters
                result = currentActivityResult,
                moveGridItemResult = currentMoveGridItemResult.value,
                // Dependencies
                androidImageSerializer = androidImageSerializer,
                // Callbacks
                onDeleteGridItem = onResetGridAfterDeleteGridItem,
                onUpdateShortcutConfigGridItem = onUpdateShortcutConfigGridItem,
            )
        }
    }

    val shortcutConfigIntentSenderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { currentActivityResult ->
        scope.launch {
            handleShortcutConfigIntentSenderLauncherResult(
                // Results
                moveGridItemResult = currentMoveGridItemResult.value,
                result = currentActivityResult,
                // Dependencies
                androidLauncherAppsWrapper = androidLauncherAppsWrapper,
                androidUserManagerWrapper = androidUserManagerWrapper,
                // Callbacks
                onDeleteGridItem = onResetGridAfterDeleteGridItem,
                onUpdateShortcutConfigIntoShortcutInfoGridItem = onUpdateShortcutConfigIntoShortcutInfoGridItem,
            )
        }
    }

    val gridHorizontalPagerState = rememberPagerState(
        initialPage = if (homeSettings.infiniteScroll) {
            (Int.MAX_VALUE / 2) + homeSettings.initialPage
        } else {
            homeSettings.initialPage
        },
        pageCount = {
            if (homeSettings.infiniteScroll) {
                Int.MAX_VALUE
            } else {
                homeSettings.pageCount
            }
        },
    )

    val dockGridHorizontalPagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { 1 },
    )

    val hasMenuGeometry =
        pagerScreenState.menuIntOffset != null && pagerScreenState.menuIntSize != null

    val isVisibleGridItemMenu =
        pagerScreenState.selectedGridItem != null &&
            pagerScreenState.showGridItemMenu &&
            hasMenuGeometry

    val isVisibleSettingsMenu =
        pagerScreenState.showSettingsMenu && pagerScreenState.settingsMenuIntOffset != null

    val isVisibleFolderGridItems = folderGridItemEntries.isNotEmpty()

    val currentIsVisibleFolderGridItems = rememberUpdatedState(isVisibleFolderGridItems)

    val isVisibleFolderEblanApplicationInfos = folderEblanApplicationInfoEntries.isNotEmpty()

    val isVisibleFolderGridItemMenu =
        pagerScreenState.selectedGridItem != null &&
            pagerScreenState.showFolderGridItemMenu &&
            hasMenuGeometry

    val isResizing = resizeGridItem != null

    val shouldLockScreenOrientation =
        isVisibleGridItemMenu ||
            isVisibleSettingsMenu ||
            isVisibleFolderGridItems ||
            isVisibleFolderGridItemMenu ||
            isResizing ||
            pagerScreenState.showWidgetScreen ||
            pagerScreenState.showShortcutConfigScreen ||
            pagerScreenState.eblanApplicationInfoGroup != null

    // 双指捏合手势需要在事件循环里实时读取的实时值。
    val currentIsMultiSelectMode = rememberUpdatedState(isMultiSelectMode)
    val currentOnSetMultiSelectMode = rememberUpdatedState(onSetMultiSelectMode)

    // 只有桌面完全空闲（无拖拽、无弹窗、无文件夹、无搜索/小部件/调整大小等覆盖层）
    // 时，双指捏合才会进入/退出多选模式。
    val isHomeIdle =
        !isVisibleOverlay &&
            !pagerScreenState.isDragging &&
            !isResizing &&
            !isVisibleGridItemMenu &&
            !isVisibleFolderGridItemMenu &&
            !isVisibleSettingsMenu &&
            !isVisibleFolderGridItems &&
            !isVisibleFolderEblanApplicationInfos &&
            !pagerScreenState.showWidgetScreen &&
            !pagerScreenState.showShortcutConfigScreen &&
            !pagerScreenState.showSearch &&
            pagerScreenState.eblanApplicationInfoGroup == null

    val currentIsHomeIdle = rememberUpdatedState(isHomeIdle)

    val statusBarNotifications by produceStatusBarNotificationsState()

    val isVisibleFolderEblanApplicationInfoGridItemMenu =
        pagerScreenState.selectedFolderEblanApplicationInfoGridItem != null &&
            pagerScreenState.showFolderEblanApplicationInfoGridItemMenu &&
            hasMenuGeometry

    val isDragOnDock =
        dockHeightPx > 0 &&
            (pagerScreenState.dragIntOffset.y - topPadding) > safeDrawingHeight - dockHeightPx

    val isVisibleSparkle =
        moveGridItemResult != null &&
            (
                pagerScreenState.drag == Drag.Dragging ||
                    (
                        isVisibleOverlay &&
                            pagerScreenState.isDragging &&
                            !lockMovement
                        )
                ) &&
            !isVisibleFolderGridItems &&
            !isVisibleFolderEblanApplicationInfos

    val isVisibleSparkleGrid = isVisibleSparkle && !isDragOnDock

    val isVisibleSparkleDockGrid = isVisibleSparkle && isDragOnDock

    // 拖动图标到顶部卸载区（Launcher3 风格）：仅限从桌面拖起、尚未移入文件夹的顶层应用图标。
    val uninstallZoneHeightPx = with(density) {
        UNINSTALL_ZONE_HEIGHT_DP.dp.roundToPx()
    }

    val movingGridItemData = currentMoveGridItemResult.value?.movingGridItem?.data

    val isVisibleUninstallTarget =
        currentGridItemSource.value is GridItemSource.Existing &&
            movingGridItemData is GridItemData.ApplicationInfo &&
            movingGridItemData.folderId == null &&
            isVisibleOverlay &&
            pagerScreenState.isDragging &&
            !isVisibleFolderGridItems &&
            !isVisibleFolderEblanApplicationInfos

    val isDragOnUninstallZone =
        isVisibleUninstallTarget &&
            (pagerScreenState.dragIntOffset.y - topPadding) < uninstallZoneHeightPx

    // 拖拽目标格边框：直接由手指位置每帧计算（与拖落数学一致），不经落库刷新，
    // 快速拖动时边框实时跟随并沿路径闪现。
    val dragTargetGridCell =
        if (isVisibleSparkleGrid && gridItemSource != null && moveGridItemResult != null) {
            val localDragX = pagerScreenState.dragIntOffset.x - leftPadding

            val dragX = when (layoutDirection) {
                LayoutDirection.Rtl -> safeDrawingWidth - localDragX
                LayoutDirection.Ltr -> localDragX
            }

            calculateDragTargetCell(
                columns = homeSettings.columns,
                rows = homeSettings.rows,
                dragX = dragX,
                dragY = pagerScreenState.dragIntOffset.y - topPadding,
                cellWidth = safeDrawingWidth / homeSettings.columns,
                cellHeight = (
                    safeDrawingHeight -
                        dockHeightPx -
                        pageIndicatorHeightPx
                    ) / homeSettings.rows,
                columnSpan = moveGridItemResult.movingGridItem.columnSpan,
                rowSpan = moveGridItemResult.movingGridItem.rowSpan,
            )
        } else {
            null
        }

    val dragTargetDockCell =
        if (isVisibleSparkleDockGrid && gridItemSource != null && moveGridItemResult != null) {
            val localDragX = pagerScreenState.dragIntOffset.x - leftPadding

            val dragX = when (layoutDirection) {
                LayoutDirection.Rtl -> safeDrawingWidth - localDragX
                LayoutDirection.Ltr -> localDragX
            }

            calculateDragTargetCell(
                columns = homeSettings.dockColumns,
                rows = homeSettings.dockRows,
                dragX = dragX,
                dragY = (
                    pagerScreenState.dragIntOffset.y -
                        topPadding -
                        (safeDrawingHeight - dockHeightPx)
                    ),
                cellWidth = safeDrawingWidth / homeSettings.dockColumns,
                cellHeight = dockHeightPx / homeSettings.dockRows,
                columnSpan = moveGridItemResult.movingGridItem.columnSpan,
                rowSpan = moveGridItemResult.movingGridItem.rowSpan,
            )
        } else {
            null
        }

    LaunchedEffect(
        key1 = pinGridItem,
        key2 = pagerScreenState,
    ) {
        pagerScreenState.handlePinGridItemEffect(
            // Item
            pinGridItem = pinGridItem,
            // Callbacks
            onUpdateGridItemSource = onUpdateGridItemSource,
            onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
            onUpdateMoveGridItemResult = onUpdateMoveGridItemResult,
        )
    }

    SyncDataEffect(
        // Sync Control
        syncData = syncData,
        // Sync Callbacks
        onStartSyncData = onStartSyncData,
        onStopSyncData = onStopSyncData,
        // Package Event Callbacks
        onPackageRemoved = onPackageRemoved,
        onPackageAdded = onPackageAdded,
        onPackageChanged = onPackageChanged,
        onShortcutsChanged = onShortcutsChanged,
    )

    LaunchedEffect(
        key1 = pagerScreenState.dragIntOffset,
        key2 = pagerScreenState,
    ) {
        handleDragGridItem(
            // Grid Dimensions
            columns = homeSettings.columns,
            rows = homeSettings.rows,
            gridIndex = gridHorizontalPagerState.currentPage,
            infiniteScroll = homeSettings.infiniteScroll,
            pageCount = homeSettings.pageCount,
            // Dock Dimensions
            dockColumns = homeSettings.dockColumns,
            dockRows = homeSettings.dockRows,
            dockIndex = dockGridHorizontalPagerState.currentPage,
            dockInfiniteScroll = false,
            dockPageCount = 1,
            dockHeightPx = dockHeightPx,
            // Screen and Layout
            screenWidth = screenWidth,
            screenHeight = screenHeight,
            pageIndicatorHeightPx = pageIndicatorHeightPx,
            layoutDirection = layoutDirection,
            leftPadding = leftPadding,
            topPadding = topPadding,
            rightPadding = rightPadding,
            bottomPadding = bottomPadding,
            // Drag State
            drag = pagerScreenState.drag,
            dragIntOffset = pagerScreenState.dragIntOffset,
            isDragging = pagerScreenState.isDragging,
            isVisibleOverlay = currentIsVisibleOverlay.value,
            lockMovement = lockMovement,
            // Grid and Scroll State
            gridItemSource = currentGridItemSource.value,
            moveGridItemResult = currentMoveGridItemResult.value,
            isGridScrollInProgress = gridHorizontalPagerState.isScrollInProgress,
            isDockScrollInProgress = dockGridHorizontalPagerState.isScrollInProgress,
            // Callbacks
            onMoveGridItem = onMoveGridItem,
            onCancelPendingMoveGridItem = onCancelPendingMoveGridItem,
            onUpdateAssociate = pagerScreenState::updateAssociate,
            onUpdateSharedElementKey = pagerScreenState::updateSharedElementKey,
        )
    }

    LaunchedEffect(
        key1 = pagerScreenState.drag,
        key2 = pagerScreenState,
    ) {
        val movingGridItem = currentMoveGridItemResult.value?.movingGridItem
        val movingApplicationInfo = movingGridItem?.data as? GridItemData.ApplicationInfo

        // 松手在顶部卸载区：不按普通落点处理，回滚整场拖动并直接打开系统卸载界面；
        // 若用户在系统弹窗里取消卸载，图标保持原样。
        val isUninstallDrop =
            pagerScreenState.drag == Drag.End &&
                pagerScreenState.isDragging &&
                currentGridItemSource.value is GridItemSource.Existing &&
                movingApplicationInfo != null &&
                movingApplicationInfo.folderId == null &&
                (pagerScreenState.dragIntOffset.y - topPadding) < uninstallZoneHeightPx

        if (isUninstallDrop && movingGridItem != null) {
            onUninstallGridItem(movingGridItem)

            runCatching {
                context.startActivity(
                    Intent(Intent.ACTION_DELETE).apply {
                        data = Uri.parse("package:${movingApplicationInfo.packageName}")
                    },
                )
            }

            pagerScreenState.updateIsDragging(false)

            return@LaunchedEffect
        }

        handleDropGridItem(
            // Context and Environment
            context = context,
            density = density,
            // Android System Wrappers
            androidAppWidgetHostWrapper = androidAppWidgetHostWrapper,
            androidAppWidgetManagerWrapper = androidAppWidgetManagerWrapper,
            androidLauncherAppsWrapper = androidLauncherAppsWrapper,
            androidUserManagerWrapper = androidUserManagerWrapper,
            // Grid and Layout Configuration
            columns = homeSettings.columns,
            rows = homeSettings.rows,
            safeDrawingHeight = safeDrawingHeight,
            safeDrawingWidth = safeDrawingWidth,
            dockHeightPx = dockHeightPx,
            pageIndicatorHeightPx = pageIndicatorHeightPx,
            // Drag and Drop State
            drag = pagerScreenState.drag,
            gridItemSource = currentGridItemSource.value,
            isDragging = pagerScreenState.isDragging,
            moveGridItemResult = currentMoveGridItemResult.value,
            lockMovement = lockMovement,
            isVisibleOverlay = currentIsVisibleOverlay.value,
            // Grid and Layout Callbacks
            onResetGridAfterDeleteGridItem = onResetGridAfterDeleteGridItem,
            onResetGrid = onResetGrid,
            onUpdateGridItemsAfterMove = onUpdateGridItemsAfterMove,
            onUpdateGridItemsAfterMoveNewFolder = onUpdateGridItemsAfterMoveNewFolder,
            // Intent and Configuration Callbacks
            onLaunchShortcutConfigIntent = shortcutConfigLauncher::launch,
            onLaunchShortcutConfigIntentSenderRequest = shortcutConfigIntentSenderLauncher::launch,
            onLaunchWidgetIntent = appWidgetLauncher::launch,
            onUpdateAppWidgetId = pagerScreenState::updateLastAppWidgetId,
            // State and UI Update Callbacks
            onUpdateIsDragging = pagerScreenState::updateIsDragging,
            onUpdateWidgetGridItem = pagerScreenState::updateWidgetGridItem,
            onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
        )
    }

    LaunchedEffect(pagerScreenState.widgetGridItem) {
        handleBoundWidgetEffect(
            // Context and Host
            activity = activity,
            androidAppWidgetHostWrapper = androidAppWidgetHostWrapper,
            // Grid State
            gridItemSource = currentGridItemSource.value,
            moveGridItemResult = currentMoveGridItemResult.value,
            widgetGridItem = pagerScreenState.widgetGridItem,
            // Callbacks
            onDeleteGridItem = onResetGridAfterDeleteGridItem,
            onUpdateGridItemsAfterMove = onUpdateGridItemsAfterMove,
            onResetGrid = onResetGrid,
        )
    }

    LaunchedEffect(gridHorizontalPagerState) {
        pagerScreenState.handleWallpaperScrollEffect(
            horizontalPagerState = gridHorizontalPagerState,
            windowToken = view.windowToken,
        )
    }

    LaunchedEffect(
        key1 = pagerScreenState.dragIntOffset,
        key2 = pagerScreenState,
    ) {
        handleAnimateScrollToPage(
            // State
            isDragging = pagerScreenState.isDragging,
            dragIntOffset = pagerScreenState.dragIntOffset,
            associate = pagerScreenState.associate,
            // Layout
            screenWidth = screenWidth,
            density = density,
            leftPadding = leftPadding,
            rightPadding = rightPadding,
            gridItemSource = currentGridItemSource.value,
            // Callbacks
            onUpdateDockPageDirection = pagerScreenState::updateDockPageDirection,
            onUpdateGridPageDirection = pagerScreenState::updateGridPageDirection,
        )
    }

    LaunchedEffect(
        key1 = configureResultCode,
        key2 = pagerScreenState.widgetGridItem,
    ) {
        handleConfigureLauncherResultEffect(
            // Result Data
            resultCode = configureResultCode,
            moveGridItemResult = currentMoveGridItemResult.value,
            widgetGridItem = pagerScreenState.widgetGridItem,
            // Callbacks
            onDeleteGridItem = onDeleteGridItem,
            onUpdateGridItemsAfterMove = onUpdateGridItemsAfterMove,
            onResetConfigureResultCode = onResetConfigureResultCode,
            onResetGrid = onResetGrid,
        )
    }

    LaunchedEffect(pagerScreenState.gridPageDirection) {
        handlePageDirection(
            // State
            hasFolderGridItemEntries = hasFolderGridItemEntries,
            // Pagination
            pageDirection = pagerScreenState.gridPageDirection,
            currentPage = gridHorizontalPagerState.currentPage,
            // Callbacks
            onAnimateScrollToPage = gridHorizontalPagerState::animateScrollToPage,
        )
    }

    LaunchedEffect(pagerScreenState.dockPageDirection) {
        handlePageDirection(
            // State
            hasFolderGridItemEntries = hasFolderGridItemEntries,
            // Pagination
            pageDirection = pagerScreenState.dockPageDirection,
            currentPage = dockGridHorizontalPagerState.currentPage,
            // Callbacks
            onAnimateScrollToPage = dockGridHorizontalPagerState::animateScrollToPage,
        )
    }

    LaunchedEffect(pagerScreenState.hasDoubleTap) {
        pagerScreenState.handleHasDoubleTap()
    }

    LaunchedEffect(homeSettings.infiniteScroll) {
        gridHorizontalPagerState.scrollToPage(
            if (homeSettings.infiniteScroll) {
                (Int.MAX_VALUE / 2) + homeSettings.initialPage
            } else {
                homeSettings.initialPage
            },
        )
    }

    DisposableEffect(
        key1 = activity,
        key2 = pagerScreenState,
    ) {
        val listener = Consumer<Intent> { currentIntent ->
            pagerScreenState.handleEblanActionIntent(currentIntent)
        }

        activity.addOnNewIntentListener(listener)

        onDispose {
            activity.removeOnNewIntentListener(listener)
        }
    }

    val requestedOrientation = when (homeSettings.screenOrientation) {
        ScreenOrientation.System -> {
            if (shouldLockScreenOrientation) {
                ActivityInfo.SCREEN_ORIENTATION_LOCKED
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }

        ScreenOrientation.Portrait -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        ScreenOrientation.Landscape -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    }

    DisposableEffect(
        key1 = activity,
        key2 = requestedOrientation,
    ) {
        activity.requestedOrientation = requestedOrientation

        onDispose {
            if (!activity.isChangingConfigurations) {
                activity.requestedOrientation =
                    ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    BackHandler(enabled = pagerScreenState.isAvailableSystemNavigation) {
        pagerScreenState.handleSystemNavigation(
            dockGridHorizontalPagerState = dockGridHorizontalPagerState,
            gridHorizontalPagerState = gridHorizontalPagerState,
            windowToken = view.windowToken,
        )
    }

    // 搜索页打开时 Home 键只关闭搜索页，不做桌面导航
    HomeHandler(enabled = pagerScreenState.showSearch) {
        pagerScreenState.dismissSearch()
    }

    HomeHandler(enabled = pagerScreenState.isAvailableSystemNavigation) {
        pagerScreenState.handleSystemNavigation(
            dockGridHorizontalPagerState = dockGridHorizontalPagerState,
            gridHorizontalPagerState = gridHorizontalPagerState,
            windowToken = view.windowToken,
        )
    }

    // 多选模式下按返回键退出多选（后注册的 enabled BackHandler 优先）。
    BackHandler(enabled = isMultiSelectMode) {
        onSetMultiSelectMode(false)
    }

    // 搜索页背景模糊：打开进度驱动三件事——桌面内容淡出+RenderEffect 模糊、
    // 窗口级背景模糊（模糊系统绘制的壁纸，Android 12+）、搜索页自身进场。
    val searchOpenProgress = rememberSearchOpenProgress(
        isOpen = pagerScreenState.showSearch,
        animations = gridItemAnimation,
    )
    rememberIsBackgroundBlurSupported()
    SearchWindowBlurEffect { searchOpenProgress.value }

    SharedTransitionLayout(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { currentLayoutCoordinates ->
                sharedTransitionLayoutCoordinates = currentLayoutCoordinates
            }
            .pointerInput(pagerScreenState) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { pointerOffset ->
                        val rootPointerOffset = requireNotNull(sharedTransitionLayoutCoordinates)
                            .localToRoot(pointerOffset)

                        pagerScreenState.dragStart(rootPointerOffset)
                    },
                    onDragEnd = {
                        scope.launch {
                            // 松手时立即执行挂起的移动，让换位马上生效，无需等待白框指示器。
                            onFlushPendingMoveGridItem()

                            pagerScreenState.updateDrag(Drag.End)
                        }
                    },
                    onDragCancel = {
                        pagerScreenState.updateDrag(Drag.Cancel)
                    },
                    onDrag = { _, dragAmount ->
                        pagerScreenState.drag(dragAmount)
                    },
                )
            }
            .pointerInput(pagerScreenState) {
                // 拖动图标期间，另一根手指左右滑动可切换桌面页（类似国产桌面）。
                // 注意：不能用 awaitEachGesture，它在检测器启动时会先等待所有指针抬起，
                // 导致拖动中的第二根手指永远收不到按下事件。
                //
                // pointerInput 只以 pagerScreenState 为 key，作用域长驻不重启；
                // isDragging 等状态改为在事件循环里实时读取。若把会翻转的状态放进 key，
                // 拖动中途作用域重启会重置事件历史，第二根手指的按下可能被
                // “正在拖动的手指”抢走或被跳过，表现为翻页失效。
                var pagingPointerId: PointerId? = null

                // 待应用的滚动增量与当前滚动任务。
                // 旧实现每来一个事件就 launch 一个 scroll(UserInput) 协程，而同优先级的
                // 新协程会取消上一个尚未执行的协程，手指滑得越快丢的增量越多，
                // 表现为“必须慢慢滑才能翻页”。现在只保留一个滚动协程，事件只累加增量，
                // 增量在真正执行 scrollBy 时才清零，任何速度下都不会丢。
                var pendingDelta = 0f
                var scrollJob: Job? = null

                // 用于抬起时估算滑动速度（保留最近 100ms 的位置采样），
                // 实现与正常翻页一致的“快甩翻页”手感。
                val velocitySamples = ArrayDeque<Pair<Long, Float>>()

                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()

                        val isPagingAllowed = currentIsVisibleOverlay.value &&
                            pagerScreenState.isDragging &&
                            !currentIsVisibleFolderGridItems.value

                        if (!isPagingAllowed) {
                            pagingPointerId = null

                            continue
                        }

                        // 只认真正的新按下事件；正在拖动的手指此前的 down 已被本作用域
                        // 观察到（previousPressed 为 true），不会被误认为翻页手指。
                        if (pagingPointerId == null) {
                            val downChange = event.changes.firstOrNull { currentChange ->
                                currentChange.pressed && !currentChange.previousPressed
                            }

                            if (downChange != null) {
                                pagingPointerId = downChange.id
                                velocitySamples.clear()
                            }
                        }

                        val pagingChange = pagingPointerId?.let { currentPointerId ->
                            event.changes.firstOrNull { currentChange ->
                                currentChange.id == currentPointerId
                            }
                        } ?: continue

                        if (!pagingChange.pressed) {
                            pagingPointerId = null

                            // 抬起事件里的最终位置也补进采样（可能与最后一次移动事件位置不同），
                            // 但位置没变就不加，避免抬手前的静止把估算速度稀释成 0。
                            val lastSample = velocitySamples.lastOrNull()
                            if (lastSample == null || lastSample.second != pagingChange.position.x) {
                                velocitySamples.addLast(pagingChange.uptimeMillis to pagingChange.position.x)
                            }

                            val liftUptimeMillis = pagingChange.uptimeMillis

                            scope.launch {
                                // 先等最后一个滚动任务把累计增量应用完，再按距离或速度吸附，
                                // 与正常滑动抬起时的行为一致（成功切换或弹回）。
                                scrollJob?.join()

                                // 快速滑动时，最后几个增量可能是在滚动任务读取增量之后才累加的，
                                // 抬起前把它们一并应用，避免吸附位置偏短。
                                if (pendingDelta != 0f) {
                                    val currentDelta = pendingDelta
                                    pendingDelta = 0f

                                    gridHorizontalPagerState.scroll(MutatePriority.UserInput) {
                                        scrollBy(-currentDelta)
                                    }
                                }

                                // 只保留采样窗口内的样本。
                                while (velocitySamples.size > 1 &&
                                    liftUptimeMillis - velocitySamples.first().first > VELOCITY_WINDOW_MS
                                ) {
                                    velocitySamples.removeFirst()
                                }

                                val velocity = if (velocitySamples.size > 1) {
                                    val (startTime, startX) = velocitySamples.first()
                                    val (endTime, endX) = velocitySamples.last()
                                    val durationSeconds = (endTime - startTime) / 1000f

                                    if (durationSeconds > 0f) {
                                        (endX - startX) / durationSeconds
                                    } else {
                                        0f
                                    }
                                } else {
                                    0f
                                }

                                val currentPage = gridHorizontalPagerState.currentPage
                                val offsetFraction = gridHorizontalPagerState.currentPageOffsetFraction

                                // 吸附目标：
                                // 1. 硬 fling：速度超过阈值 → 直接按甩动方向翻一页；
                                // 2. 软提交：中等速度且页面已沿甩动方向移动了一点 → 同样翻页，
                                //    实现“快速滑一点距离就切换”的启动器手感；
                                // 3. 慢速拖动：按距离吸附到最近的页面。
                                val targetPage = when {
                                    abs(velocity) > pagingFlingVelocityPx ->
                                        currentPage - velocity.sign.roundToInt()

                                    abs(velocity) > pagingSoftFlingVelocityPx &&
                                        offsetFraction * -sign(velocity) >
                                        PAGING_SOFT_FLING_OFFSET_THRESHOLD ->
                                        currentPage - velocity.sign.roundToInt()

                                    else -> (currentPage + offsetFraction).roundToInt()
                                }.coerceIn(0, gridHorizontalPagerState.pageCount - 1)

                                Log.d(
                                    "NeoHomePager",
                                    "lift: velocity=${velocity}px/s samples=${velocitySamples.size} " +
                                        "fraction=$offsetFraction target=$targetPage",
                                )

                                gridHorizontalPagerState.animateScrollToPage(targetPage)
                            }

                            continue
                        }

                        val delta = (pagingChange.position - pagingChange.previousPosition).x

                        if (delta != 0f) {
                            // 用事件自带的 uptimeMillis 而非处理时刻，避免事件积压时速度被低估。
                            val now = pagingChange.uptimeMillis
                            velocitySamples.addLast(now to pagingChange.position.x)

                            while (velocitySamples.size > VELOCITY_SAMPLE_COUNT ||
                                (
                                    velocitySamples.size > 1 &&
                                        now - velocitySamples.first().first > VELOCITY_WINDOW_MS
                                    )
                            ) {
                                velocitySamples.removeFirst()
                            }

                            pendingDelta += delta

                            if (scrollJob?.isActive != true) {
                                scrollJob = scope.launch {
                                    // 高优先级，确保能打断仍在运行的吸附动画，避免滚动被互斥锁拒绝。
                                    gridHorizontalPagerState.scroll(MutatePriority.UserInput) {
                                        val currentDelta = pendingDelta
                                        pendingDelta = 0f

                                        scrollBy(-currentDelta)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            .pointerInput(pagerScreenState) {
                // 小米桌面式多选：桌面空闲时双指捏合进入多选模式，双指张开退出。
                // 只以 pagerScreenState 为 key 长驻作用域，多选模式等状态在事件循环里
                // 实时读取；监听在 Initial pass，并在捏合期间吞掉事件，防止桌面同时翻页。
                awaitEachGesture {
                    var firstPointerId: PointerId? = null
                    var secondPointerId: PointerId? = null

                    // 第二指按下时两指的间距，以及本次手势中的最小/最大间距。
                    var initialDistance = 0f
                    var minDistance = Float.MAX_VALUE
                    var maxDistance = 0f

                    // 本次双指触控是否被当作捏合处理（仅桌面空闲时处理）。
                    var isWatchingPinch = false

                    // 本次手势已触发过进入/退出，之后不再重复触发。
                    var isHandled = false

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)

                        val pressedChanges = event.changes.filter { it.pressed }

                        if (pressedChanges.isEmpty()) break

                        if (firstPointerId == null) {
                            firstPointerId = pressedChanges.first().id

                            continue
                        }

                        if (secondPointerId == null) {
                            val secondDown = pressedChanges.firstOrNull { currentChange ->
                                currentChange.id != firstPointerId
                            } ?: continue

                            secondPointerId = secondDown.id

                            val firstChange = event.changes.first { it.id == firstPointerId }

                            initialDistance =
                                (firstChange.position - secondDown.position).getDistance()

                            // 桌面空闲时才把双指触控视为捏合手势。
                            if (initialDistance > 0f && currentIsHomeIdle.value) {
                                isWatchingPinch = true
                            }

                            continue
                        }

                        if (!isWatchingPinch) continue

                        // 吞掉双指事件，防止桌面 Pager 同时响应横向滚动。
                        event.changes.forEach { currentChange ->
                            currentChange.consume()
                        }

                        if (isHandled) continue

                        val firstChange = event.changes.firstOrNull { it.id == firstPointerId }
                        val secondChange = event.changes.firstOrNull { it.id == secondPointerId }

                        // 任一参与捏合的手指抬起即结束判定。
                        if (firstChange == null ||
                            secondChange == null ||
                            !firstChange.pressed ||
                            !secondChange.pressed
                        ) {
                            break
                        }

                        val distance =
                            (firstChange.position - secondChange.position).getDistance()

                        if (distance < minDistance) {
                            minDistance = distance
                        }

                        if (distance > maxDistance) {
                            maxDistance = distance
                        }

                        val hasPinchIn = minDistance < initialDistance * PINCH_IN_FACTOR &&
                            initialDistance - minDistance > viewConfiguration.touchSlop

                        val hasPinchOut = maxDistance > initialDistance * PINCH_OUT_FACTOR &&
                            maxDistance - initialDistance > viewConfiguration.touchSlop

                        when {
                            hasPinchIn && !currentIsMultiSelectMode.value -> {
                                isHandled = true

                                currentOnSetMultiSelectMode.value(true)
                            }

                            hasPinchOut && currentIsMultiSelectMode.value -> {
                                isHandled = true

                                currentOnSetMultiSelectMode.value(false)
                            }
                        }
                    }
                }
            }
            .dragAndDropTarget(
                shouldStartDragAndDrop = { currentDragAndDropEvent ->
                    currentDragAndDropEvent.mimeTypes().contains(ClipDescription.MIMETYPE_TEXT_PLAIN)
                },
                target = pagerScreenState.target,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
                .alpha(pagerScreenState.pagerScreenAlpha)
                .searchContentBlur { searchOpenProgress.value }
                .pointerInput(
                    key1 = isVisibleOverlay,
                    key2 = pagerScreenState,
                ) {
                    detectVerticalDragGestures(
                        onDragStart = {
                            pagerScreenState.verticalDragStart()
                        },
                        onVerticalDrag = { _, dragAmount ->
                            pagerScreenState.verticalDrag(dragAmount)
                        },
                        onDragEnd = pagerScreenState::verticalDragEnd,
                        onDragCancel = pagerScreenState::verticalDragCancel,
                    )
                }
                .pointerInput(pagerScreenState) {
                    detectTapGestures(
                        onDoubleTap = {
                            pagerScreenState.updateHasDoubleTap(true)
                        },
                        onLongPress = { currentOffset ->
                            pagerScreenState.showSettingsMenu(currentOffset)
                        },
                        onTap = {
                            // 多选模式下点击空白处退出（图标自身的点击已被消费，不会到这里）。
                            if (currentIsMultiSelectMode.value) {
                                currentOnSetMultiSelectMode.value(false)
                            }
                        },
                    )
                },
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (isVisibleSparkleGrid) {
                    SparkleGridLayout(
                        // Grid Structure
                        columns = homeSettings.columns,
                        rows = homeSettings.rows,
                        // Grid Item Text Colors
                        gridItemTextColor = homeSettings.gridItemSettings.textColor,
                        gridItemCustomTextColor = homeSettings.gridItemSettings.customTextColor,
                        // Drag and Style
                        dragIntOffset = pagerScreenState.dragIntOffset,
                        textColor = textColor,
                        // Modifier
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = paddingValues.calculateStartPadding(layoutDirection),
                                end = paddingValues.calculateEndPadding(layoutDirection),
                            ),
                    )
                }

                HorizontalPager(
                    state = gridHorizontalPagerState,
                    modifier = Modifier.fillMaxSize(),
                    userScrollEnabled = !isVisibleOverlay,
                ) { index ->
                    val page = calculatePage(
                        index = index,
                        infiniteScroll = homeSettings.infiniteScroll,
                        pageCount = homeSettings.pageCount,
                    )

                    GridLayout(
                        // Grid Properties
                        gridItems = gridItemsByPage[page],
                        columns = homeSettings.columns,
                        rows = homeSettings.rows,
                        // Layout Options
                        animate = (isVisibleOverlay || isResizing) && gridItemAnimation,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = paddingValues.calculateStartPadding(layoutDirection),
                                end = paddingValues.calculateEndPadding(layoutDirection),
                            )
                            .pagerTransitionEffect(
                                pagerState = gridHorizontalPagerState,
                                page = index,
                                effect = homeSettings.pagerTransitionEffect,
                            ),
                        // Content
                        content = { currentGridItem ->
                            val currentFolderPopup = folderPopups[currentGridItem.id]

                            InteractiveGridItem(
                                // Item Data
                                gridItem = currentGridItem,
                                gridItemSettings = homeSettings.gridItemSettings,
                                sharedElementKey = SharedElementKey(
                                    id = currentGridItem.id,
                                    parent = SharedElementKey.Parent.Grid,
                                ),
                                hasNotifications = (currentGridItem.data as? GridItemData.ApplicationInfo)?.packageName?.let { packageName ->
                                    (statusBarNotifications[packageName] ?: 0) > 0
                                } == true,
                                moveGridItemResult = moveGridItemResult,
                                // Layout and Dimensions
                                cellWidth = safeDrawingWidth / homeSettings.columns,
                                cellHeight = gridHeight / homeSettings.rows,
                                leftPadding = leftPadding,
                                topOffset = topPadding,
                                // Styling and Appearance
                                textColor = textColor,
                                iconShape = iconShape,
                                folderCornerRadius = folderSettings.folderCornerRadius,
                                folderBackgroundColor = folderSettings.folderBackgroundColor,
                                customFolderBackgroundColor = folderSettings.customFolderBackgroundColor,
                                folderBorderColor = folderSettings.folderBorderColor,
                                customFolderBorderColor = folderSettings.customFolderBorderColor,
                                folderBorderWidth = folderSettings.borderWidth,
                                systemCustomTextColor = homeSettings.gridItemSettings.customTextColor,
                                iconPackFilePaths = iconPackFilePaths,
                                // Animation and Transition
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animations = gridItemAnimation,
                                // State and Flags
                                drag = pagerScreenState.drag,
                                hasShortcutHostPermission = hasShortcutHostPermission,
                                isScrollInProgress = gridHorizontalPagerState.isScrollInProgress,
                                isVisibleOverlay = isVisibleOverlay,
                                isVisibleFolder = isVisibleFolderGridItems && folderGridItemEntries.any { currentFolderEntry ->
                                    currentFolderEntry.id == currentGridItem.id
                                },
                                lockMovement = lockMovement,
                                isDragging = pagerScreenState.isDragging,
                                showGridItemMenu = pagerScreenState.showGridItemMenu,
                                isMultiSelected = currentGridItem.id in selectedGridItemIds,
                                hasSelectedGridItems = selectedGridItemIds.isNotEmpty(),
                                isMultiSelectMode = isMultiSelectMode,
                                folderGridItems = currentFolderPopup?.folderGridItems,
                                previewFolderGridItems = currentFolderPopup?.previewFolderGridItems,
                                // Callbacks
                                onOpenSearch = pagerScreenState::openSearch,
                                onShowFolderWhenDragging = { folderEntry, gridItem ->
                                    pagerScreenState.showFolderWhenDragging(
                                        // Folder and item being dragged
                                        folderEntry = folderEntry,
                                        movingGridItem = gridItem,
                                        // Callbacks
                                        onShowFolderWhenDragging = onShowFolderWhenDragging,
                                    )
                                },
                                onResetGrid = onResetGrid,
                                onLongPressGridItem = { gridItem, imageBitmap, intOffset, intSize, sharedElementKey ->
                                    pagerScreenState.longPressGridItem(
                                        // Grid item details
                                        gridItem = gridItem,
                                        imageBitmap = imageBitmap,
                                        newSharedElementKey = sharedElementKey,
                                        // Grid item position and size
                                        intOffset = intOffset,
                                        intSize = intSize,
                                        // Callbacks
                                        onUpdateGridItemSource = onUpdateGridItemSource,
                                        onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                                        onUpdateMoveGridItemResult = onUpdateMoveGridItemResult,
                                    )
                                },
                                onTapFolderGridItem = onUpsertFolderGridItemEntry,
                                onToggleGridItemSelected = onToggleGridItemSelected,
                                onDragGridItem = pagerScreenState::dragGridItem,
                            )
                        },
                    )
                }

                dragTargetGridCell?.let { currentDragTargetCell ->
                    DragTargetBorder(
                        // Target Cell
                        startColumn = currentDragTargetCell.startColumn,
                        startRow = currentDragTargetCell.startRow,
                        columnSpan = currentDragTargetCell.columnSpan,
                        rowSpan = currentDragTargetCell.rowSpan,
                        // Grid Structure
                        columns = homeSettings.columns,
                        rows = homeSettings.rows,
                        // Style
                        textColor = getGridItemTextColor(
                            // Grid Item Text Colors
                            gridItemTextColor = homeSettings.gridItemSettings.textColor,
                            gridItemCustomTextColor = homeSettings.gridItemSettings.customTextColor,
                            // System Text Colors
                            systemTextColor = textColor,
                            systemCustomTextColor = homeSettings.gridItemSettings.customTextColor,
                        ),
                        // Modifier
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = paddingValues.calculateStartPadding(layoutDirection),
                                end = paddingValues.calculateEndPadding(layoutDirection),
                            ),
                    )
                }

                if (isVisibleUninstallTarget) {
                    UninstallTarget(
                        isHighlighted = isDragOnUninstallZone,
                        textColor = getTextColor(
                            // Text Colors
                            textColor = textColor,
                            customTextColor = homeSettings.gridItemSettings.customTextColor,
                        ),
                        // Modifier
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp),
                    )
                }
            }

            GridPagerIndicator(
                // Pager State
                gridHorizontalPagerState = gridHorizontalPagerState,
                pageCount = homeSettings.pageCount,
                // Indicator Appearance
                color = getTextColor(
                    // Text Colors
                    textColor = textColor,
                    customTextColor = homeSettings.gridItemSettings.customTextColor,
                ),
                pageIndicatorType = homeSettings.pageIndicatorType,
                // Scroll Behavior
                infiniteScroll = homeSettings.infiniteScroll,
                enabled = !isVisibleOverlay,
                // Layout
                modifier = Modifier
                    .fillMaxWidth()
                    .height(pageIndicatorHeight),
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dockHeight)
                    // dock 区域也在主 pager 手势链路之外，加一个共享同一
                    // gridHorizontalPagerState 的 scrollable，让 dock 栏图标上方
                    // 的空白 padding 区域也能左右滑动切换桌面页。
                    .scrollable(
                        state = gridHorizontalPagerState,
                        orientation = Orientation.Horizontal,
                        reverseDirection = true,
                        flingBehavior = PagerDefaults.flingBehavior(gridHorizontalPagerState),
                        enabled = !isVisibleOverlay,
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(
                            start = homeSettings.dockPadding.dp,
                            top = homeSettings.dockPadding.dp,
                            end = homeSettings.dockPadding.dp,
                            bottom = homeSettings.dockPadding.dp,
                        )
                        .background(
                            color = getBackgroundColor(
                                backgroundColor = homeSettings.dockBackgroundColor,
                                customBackgroundColor = homeSettings.dockCustomBackgroundColor,
                            ),
                            shape = RoundedCornerShape(
                                topStart = homeSettings.dockTopStartCornerRadius.dp,
                                topEnd = homeSettings.dockTopEndCornerRadius.dp,
                                bottomStart = homeSettings.dockBottomStartCornerRadius.dp,
                                bottomEnd = homeSettings.dockBottomEndCornerRadius.dp,
                            ),
                        ),
                ) {

                    if (isVisibleSparkleDockGrid) {
                        SparkleGridLayout(
                            // Grid Structure
                            columns = homeSettings.dockColumns,
                            rows = homeSettings.dockRows,
                            // Grid Item Text Colors
                            gridItemTextColor = homeSettings.dockGridItemSettings.textColor,
                            gridItemCustomTextColor = homeSettings.dockGridItemSettings.customTextColor,
                            // Drag and Style
                            dragIntOffset = pagerScreenState.dragIntOffset,
                            textColor = textColor,
                            // Modifier
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = paddingValues.calculateStartPadding(layoutDirection),
                                    end = paddingValues.calculateEndPadding(layoutDirection),
                                ),
                        )
                    }

                    HorizontalPager(
                        state = dockGridHorizontalPagerState,
                        modifier = Modifier.matchParentSize(),
                        userScrollEnabled = !isVisibleOverlay,
                    ) { index ->
                        val page = calculatePage(
                            index = index,
                            infiniteScroll = false,
                            pageCount = 1,
                        )

                        GridLayout(
                            // Grid Properties
                            gridItems = dockGridItemsByPage[page],
                            columns = homeSettings.dockColumns,
                            rows = homeSettings.dockRows,
                            // Layout Options
                            animate = (isVisibleOverlay || isResizing) && gridItemAnimation,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = paddingValues.calculateStartPadding(layoutDirection),
                                    end = paddingValues.calculateEndPadding(layoutDirection),
                                )
                                .pagerTransitionEffect(
                                    pagerState = dockGridHorizontalPagerState,
                                    page = index,
                                    effect = homeSettings.pagerTransitionEffect,
                                ),
                            // Content
                            content = { currentDockGridItem ->
                                val currentFolderPopup = folderPopups[currentDockGridItem.id]

                                InteractiveGridItem(
                                    // Item Data
                                    gridItem = currentDockGridItem,
                                    gridItemSettings = homeSettings.dockGridItemSettings,
                                    sharedElementKey = SharedElementKey(
                                        id = currentDockGridItem.id,
                                        parent = SharedElementKey.Parent.Dock,
                                    ),
                                    hasNotifications = (currentDockGridItem.data as? GridItemData.ApplicationInfo)?.packageName?.let { packageName ->
                                        (statusBarNotifications[packageName] ?: 0) > 0
                                    } == true,
                                    moveGridItemResult = moveGridItemResult,
                                    // Layout and Dimensions
                                    cellWidth = safeDrawingWidth / homeSettings.dockColumns,
                                    cellHeight = dockHeightPx / homeSettings.dockRows,
                                    leftPadding = leftPadding,
                                    topOffset = dockTopLeft,
                                    // Styling and Appearance
                                    textColor = textColor,
                                    iconShape = iconShape,
                                    folderCornerRadius = folderSettings.folderCornerRadius,
                                    folderBackgroundColor = folderSettings.folderBackgroundColor,
                                    customFolderBackgroundColor = folderSettings.customFolderBackgroundColor,
                                    folderBorderColor = folderSettings.folderBorderColor,
                                    customFolderBorderColor = folderSettings.customFolderBorderColor,
                                    folderBorderWidth = folderSettings.borderWidth,
                                    systemCustomTextColor = homeSettings.dockGridItemSettings.customTextColor,
                                    iconPackFilePaths = iconPackFilePaths,
                                    // Animation and Transition
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animations = gridItemAnimation,
                                    // State and Flags
                                    drag = pagerScreenState.drag,
                                    hasShortcutHostPermission = hasShortcutHostPermission,
                                    isScrollInProgress = dockGridHorizontalPagerState.isScrollInProgress,
                                    isVisibleOverlay = isVisibleOverlay,
                                    isVisibleFolder = isVisibleFolderGridItems && folderGridItemEntries.any { currentFolderEntry ->
                                        currentFolderEntry.id == currentDockGridItem.id
                                    },
                                    lockMovement = lockMovement,
                                    isDragging = pagerScreenState.isDragging,
                                    showGridItemMenu = pagerScreenState.showGridItemMenu,
                                    isMultiSelected = currentDockGridItem.id in selectedGridItemIds,
                                    hasSelectedGridItems = selectedGridItemIds.isNotEmpty(),
                                    isMultiSelectMode = isMultiSelectMode,
                                    folderGridItems = currentFolderPopup?.folderGridItems,
                                    previewFolderGridItems = currentFolderPopup?.previewFolderGridItems,
                                    // Callbacks
                                    onOpenSearch = pagerScreenState::openSearch,
                                    onShowFolderWhenDragging = { folderEntry, gridItem ->
                                        pagerScreenState.showFolderWhenDragging(
                                            // Folder and item being dragged
                                            folderEntry = folderEntry,
                                            movingGridItem = gridItem,
                                            // Callbacks
                                            onShowFolderWhenDragging = onShowFolderWhenDragging,
                                        )
                                    },
                                    onResetGrid = onResetGrid,
                                    onLongPressGridItem = { gridItem, imageBitmap, intOffset, intSize, sharedElementKey ->
                                        pagerScreenState.longPressGridItem(
                                            // Grid item details
                                            gridItem = gridItem,
                                            imageBitmap = imageBitmap,
                                            newSharedElementKey = sharedElementKey,
                                            // Grid item position and size
                                            intOffset = intOffset,
                                            intSize = intSize,
                                            // Callbacks
                                            onUpdateGridItemSource = onUpdateGridItemSource,
                                            onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                                            onUpdateMoveGridItemResult = onUpdateMoveGridItemResult,
                                        )
                                    },
                                    onTapFolderGridItem = onUpsertFolderGridItemEntry,
                                    onToggleGridItemSelected = onToggleGridItemSelected,
                                    onDragGridItem = pagerScreenState::dragGridItem,
                                )
                            },
                        )
                    }

                    dragTargetDockCell?.let { currentDragTargetCell ->
                        DragTargetBorder(
                            // Target Cell
                            startColumn = currentDragTargetCell.startColumn,
                            startRow = currentDragTargetCell.startRow,
                            columnSpan = currentDragTargetCell.columnSpan,
                            rowSpan = currentDragTargetCell.rowSpan,
                            // Grid Structure
                            columns = homeSettings.dockColumns,
                            rows = homeSettings.dockRows,
                            // Style
                            textColor = getGridItemTextColor(
                                // Grid Item Text Colors
                                gridItemTextColor = homeSettings.dockGridItemSettings.textColor,
                                gridItemCustomTextColor = homeSettings.dockGridItemSettings.customTextColor,
                                // System Text Colors
                                systemTextColor = textColor,
                                systemCustomTextColor = homeSettings.dockGridItemSettings.customTextColor,
                            ),
                            // Modifier
                            modifier = Modifier
                                .matchParentSize()
                                .padding(
                                    start = paddingValues.calculateStartPadding(layoutDirection),
                                    end = paddingValues.calculateEndPadding(layoutDirection),
                                ),
                        )
                    }
                }
            }

            HomeSearchBar(
                // 搜索栏在 Dock 下方，仅描边，颜色随壁纸变化。
                color = getTextColor(
                    textColor = textColor,
                    customTextColor = homeSettings.gridItemSettings.customTextColor,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = paddingValues.calculateBottomPadding()),
                onClick = pagerScreenState::openSearch,
            )
        }

        if (isVisibleGridItemMenu) {
            val gridItemAppInfoData =
                pagerScreenState.selectedGridItem?.data as? GridItemData.ApplicationInfo

            GridItemPopup(
                // Grid Item Details
                gridItem = pagerScreenState.selectedGridItem,
                gridItemSettings = when (pagerScreenState.selectedGridItem?.associate) {
                    Associate.Dock -> homeSettings.dockGridItemSettings
                    else -> homeSettings.gridItemSettings
                },
                isCloseGridItemPopup = pagerScreenState.isCloseGridItemMenu,
                popupIntOffset = pagerScreenState.menuIntOffset,
                popupIntSize = pagerScreenState.menuIntSize,
                isVisibleOverlay = isVisibleOverlay,
                paddingValues = paddingValues,
                // Shortcut and Widget Data
                hasAppWidgets = !eblanAppWidgetProviderInfosGroup[gridItemAppInfoData?.packageName].isNullOrEmpty(),
                eblanShortcutInfosByPackageName = gridItemAppInfoData?.let { data ->
                    eblanShortcutInfosGroup[
                        EblanShortcutInfoByGroup(
                            serialNumber = data.serialNumber,
                            packageName = data.packageName,
                        ),
                    ]
                },
                hasShortcutHostPermission = hasShortcutHostPermission,
                // Callbacks
                onDeleteGridItem = onDeleteGridItem,
                onDismissRequest = pagerScreenState::dismissGridItemMenu,
                onEdit = { id ->
                    onResetGrid()

                    onEditGridItem(id)
                },
                onResize = onUpdateResizeGridItem,
                onWidgets = pagerScreenState::openAppWidgetScreen,
                onShare = { packageName, _ ->
                    try {
                        val packageInfo = context.packageManager.getPackageInfo(
                            packageName,
                            0,
                        )
                        val sourceDir = packageInfo.applicationInfo?.sourceDir
                        if (sourceDir != null) {
                            val apkFile = File(sourceDir)
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                apkFile,
                            )
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_STREAM, uri)
                                type = "application/vnd.android.package-archive"
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, null))
                        }
                    } catch (_: PackageManager.NameNotFoundException) {
                    } catch (_: IllegalArgumentException) {
                    }
                },
                onDragShortcutInfo = { gridItem, imageBitmap, intOffset, intSize, sharedElementKey ->
                    pagerScreenState.dragShortcutInfoFromGridItemMenu(
                        // Drag source information
                        gridItem = gridItem,
                        imageBitmap = imageBitmap,
                        intOffset = intOffset,
                        intSize = intSize,
                        newSharedElementKey = sharedElementKey,
                        // Callbacks
                        onUpdateGridItemSource = onUpdateGridItemSource,
                        onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                        onUpdateMoveGridItemResult = onUpdateMoveGridItemResult,
                    )
                },
            )
        }

        if (isVisibleSettingsMenu) {
            SettingsPopup(
                // Content
                gridItems = gridItems,
                // State
                hasSystemFeatureAppWidgets = hasSystemFeatureAppWidgets,
                popupSettingsIntOffset = pagerScreenState.settingsMenuIntOffset,
                // Actions
                onDismissRequest = pagerScreenState::dismissSettingsMenu,
                onEditPage = onEditPage,
                onSettings = onSettings,
                onShortcutConfigActivities = pagerScreenState::openShortcutConfigScreen,
                onWidgets = pagerScreenState::openWidgetScreen,
                onSearch = pagerScreenState::openSearch,
            )
        }

        if (isVisibleFolderGridItems) {
            folderGridItemEntries.forEach { currentFolderEntry ->
                FolderScreen(
                    // Transition and Layout
                    sharedTransitionScope = this@SharedTransitionLayout,
                    paddingValues = paddingValues,
                    safeDrawingHeight = safeDrawingHeight,
                    safeDrawingWidth = safeDrawingWidth,
                    screenHeight = screenHeight,
                    screenWidth = screenWidth,
                    // Folder Content and Settings
                    folderEntry = currentFolderEntry,
                    folderGridItemEntries = folderGridItemEntries,
                    gridItemSettings = homeSettings.gridItemSettings,
                    folderCellWidth = folderSettings.folderCellWidth,
                    folderCellHeight = folderSettings.folderCellHeight,
                    folderPopups = folderPopups,
                    iconPackFilePaths = iconPackFilePaths,
                    statusBarNotifications = statusBarNotifications,
                    // Appearance and Style
                    animations = gridItemAnimation,
                    systemTextColor = textColor,
                    iconShape = iconShape,
                    systemCustomTextColor = homeSettings.gridItemSettings.customTextColor,
                    folderBackgroundColor = folderSettings.folderBackgroundColor,
                    folderCornerRadius = folderSettings.folderCornerRadius,
                    customFolderBackgroundColor = folderSettings.customFolderBackgroundColor,
                    folderBorderColor = folderSettings.folderBorderColor,
                    customFolderBorderColor = folderSettings.customFolderBorderColor,
                    folderBorderWidth = folderSettings.borderWidth,
                    // Drag and Drop State
                    drag = pagerScreenState.drag,
                    moveGridItemResult = moveGridItemResult,
                    isDragging = pagerScreenState.isDragging,
                    dragIntOffset = pagerScreenState.dragIntOffset,
                    lockMovement = lockMovement,
                    // Overlay and Permission State
                    isVisibleOverlay = isVisibleOverlay,
                    hasShortcutHostPermission = hasShortcutHostPermission,
                    showFolderGridItemMenu = pagerScreenState.showFolderGridItemMenu,
                    // Folder Actions
                    onCloseFolder = onDeleteFolderGridItemEntry,
                    onDismiss = onCloseFolderGridItemEntries,
                    onOpenSearch = pagerScreenState::openSearch,
                    onResetGrid = onResetGrid,
                    onResetGridAfterMoveFolder = onResetGridAfterMoveFolder,
                    onUpdateIsDragging = pagerScreenState::updateIsDragging,
                    onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                    onDismissFolderGridItemMenu = pagerScreenState::dismissFolderGridItemMenu,
                    onUpsertFolderGridItemEntry = onUpsertFolderGridItemEntry,
                    onUpdateFolderGridItemLabel = onUpdateFolderGridItemLabel,
                    onDragFolderGridItem = pagerScreenState::dragFolderGridItem,
                    onLongPressFolderGridItem = { gridItem, imageBitmap, intOffset, intSize, sharedElementKey ->
                        pagerScreenState.longPressFolderGridItem(
                            // Item details
                            gridItem = gridItem,
                            imageBitmap = imageBitmap,
                            // Position and size
                            intOffset = intOffset,
                            intSize = intSize,
                            // Shared element
                            newSharedElementKey = sharedElementKey,
                            // Callbacks
                            onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                            onUpdateMoveGridItemResult = onUpdateMoveGridItemResult,
                        )
                    },
                    onMoveFolderGridItem = onMoveFolderGridItem,
                    onMoveFolderGridItemOutsideFolder = { gridItem, sharedElementKey ->
                        pagerScreenState.moveFolderGridItemOutsideFolder(
                            // Item to move
                            gridItem = gridItem,
                            // New location
                            newSharedElementKey = sharedElementKey,
                            // Callbacks
                            onMoveFolderGridItemOutsideFolder = onMoveFolderGridItemOutsideFolder,
                        )
                    },
                )
            }
        }

        if (isVisibleFolderGridItemMenu) {
            val folderGridItemAppInfoData =
                pagerScreenState.selectedGridItem?.data as? GridItemData.ApplicationInfo

            FolderGridItemPopup(
                // Grid Item
                gridItemSettings = homeSettings.gridItemSettings,
                folderGridItem = pagerScreenState.selectedGridItem,
                // Permission and Visibility
                hasShortcutHostPermission = hasShortcutHostPermission,
                isVisibleOverlay = isVisibleOverlay,
                isCloseFolderGridItemPopup = pagerScreenState.isCloseFolderGridItemMenu,
                // Popup Layout
                popupIntOffset = pagerScreenState.menuIntOffset,
                popupIntSize = pagerScreenState.menuIntSize,
                paddingValues = paddingValues,
                // Widget and Shortcut Data
                hasAppWidgets = !eblanAppWidgetProviderInfosGroup[folderGridItemAppInfoData?.packageName].isNullOrEmpty(),
                eblanShortcutInfosByPackageName = folderGridItemAppInfoData?.let { data ->
                    eblanShortcutInfosGroup[
                        EblanShortcutInfoByGroup(
                            serialNumber = data.serialNumber,
                            packageName = data.packageName,
                        ),
                    ]
                },
                // Actions
                onDeleteGridItem = onDeleteGridItem,
                onDismissRequest = pagerScreenState::dismissFolderGridItemMenu,
                onDismissScreen = onCloseFolderGridItemEntries,
                onEdit = { id ->
                    onResetGrid()

                    onEditGridItem(id)
                },
                onWidgets = pagerScreenState::openAppWidgetScreen,
                onDragShortcutInfo = { gridItem, imageBitmap, intOffset, intSize, sharedElementKey ->
                    pagerScreenState.dragShortcutInfoFromFolderGridItemMenu(
                        // Grid item details
                        gridItem = gridItem,
                        imageBitmap = imageBitmap,
                        intOffset = intOffset,
                        intSize = intSize,
                        // Shared element key
                        newSharedElementKey = sharedElementKey,
                        // Callbacks
                        onUpdateGridItemSource = onUpdateGridItemSource,
                        onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                        onUpdateMoveGridItemResult = onUpdateMoveGridItemResult,
                        onResetFolderGridItemEntries = onResetFolderGridItemEntries,
                    )
                },
            )
        }

        if (pagerScreenState.showWidgetScreen) {
            WidgetScreen(
                // Grid Configuration
                columns = homeSettings.columns,
                rows = homeSettings.rows,
                gridItemSettings = homeSettings.gridItemSettings,
                // Dimensions
                screenWidth = screenWidth,
                screenHeight = screenHeight,
                paddingValues = paddingValues,
                // State
                alpha = pagerScreenState.widgetScreenAlpha,
                isVisibleOverlay = isVisibleOverlay,
                swipeY = pagerScreenState.widgetScreenSwipeY.value,
                eblanAppWidgetProviderInfos = eblanAppWidgetProviderInfos,
                // Interaction
                drag = pagerScreenState.drag,
                // Actions
                onDismiss = pagerScreenState::dismissWidgetScreen,
                onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                onVerticalDrag = pagerScreenState::verticalDragWidgetScreen,
                onDragEnd = pagerScreenState::handleOnDragEndWidgetScreen,
                onGetEblanAppWidgetProviderInfosByLabel = onGetEblanAppWidgetProviderInfosByLabel,
                onDragWidget = { gridItem, imageBitmap, intOffset, intSize, sharedElementKey ->
                    pagerScreenState.dragWidget(
                        // Drag details
                        gridItem = gridItem,
                        newSharedElementKey = sharedElementKey,
                        imageBitmap = imageBitmap,
                        intOffset = intOffset,
                        intSize = intSize,
                        // Callbacks
                        onUpdateGridItemSource = onUpdateGridItemSource,
                        onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                        onUpdateMoveGridItemResult = onUpdateMoveGridItemResult,
                    )
                },
            )
        }

        if (pagerScreenState.showSearch || searchOpenProgress.value > 0f) {
            // 搜索页独立使用 Material 3 Expressive，不影响桌面本体主题。
            MaterialExpressiveTheme(
                colorScheme = MaterialTheme.colorScheme,
                shapes = MaterialTheme.shapes,
                motionScheme = MotionScheme.expressive(),
            ) {
                SearchScreen(
                    // Content
                    eblanApplicationInfos = eblanApplicationInfos,
                    homeComponentNames = homeComponentNames,
                    progress = searchOpenProgress,
                    // Actions
                    onDismiss = pagerScreenState::dismissSearch,
                    onOpenEblanApplicationInfo = { eblanApplicationInfo ->
                        androidLauncherAppsWrapper.startMainActivity(
                            serialNumber = eblanApplicationInfo.serialNumber,
                            componentName = eblanApplicationInfo.componentName,
                            sourceBounds = Rect(),
                        )
                    },
                    onAddEblanApplicationInfoToHomeScreen = onAddEblanApplicationInfoToHomeScreen,
                    onUnhideEblanApplicationInfo = onUnhideEblanApplicationInfo,
                )
            }
        }

        if (pagerScreenState.showShortcutConfigScreen) {
            ShortcutConfigScreen(
                // Configuration
                eblanShortcutConfigs = eblanShortcutConfigs,
                gridItemSettings = homeSettings.gridItemSettings,
                // Layout
                paddingValues = paddingValues,
                screenHeight = screenHeight,
                // State
                swipeY = pagerScreenState.shortcutConfigScreenSwipeY.value,
                alpha = pagerScreenState.shortcutConfigScreenAlpha,
                isVisibleOverlay = isVisibleOverlay,
                drag = pagerScreenState.drag,
                // Callbacks
                onDismiss = pagerScreenState::dismissShortcutConfigScreen,
                onGetEblanShortcutConfigsByLabel = onGetEblanShortcutConfigsByLabel,
                onVerticalDrag = pagerScreenState::verticalDragShortcutConfigScreen,
                onDragEnd = pagerScreenState::handleOnDragEndShortcutConfigScreen,
                onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                onDragShortcutConfig = { gridItem, imageBitmap, intOffset, intSize, sharedElementKey ->
                    pagerScreenState.dragShortcutConfig(
                        // Drag item details
                        gridItem = gridItem,
                        imageBitmap = imageBitmap,
                        intOffset = intOffset,
                        intSize = intSize,
                        newSharedElementKey = sharedElementKey,
                        // Callbacks
                        onUpdateGridItemSource = onUpdateGridItemSource,
                        onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                        onUpdateMoveGridItemResult = onUpdateMoveGridItemResult,
                    )
                },
            )
        }

        if (isResizing) {
            ResizeScreen(
                // Layout
                paddingValues = paddingValues,
                // Content
                dockHeightPx = dockHeightPx,
                pageIndicatorHeightPx = pageIndicatorHeightPx,
                columns = homeSettings.columns,
                rows = homeSettings.rows,
                gridItemTextColor = homeSettings.gridItemSettings.textColor,
                gridItemCustomTextColor = homeSettings.gridItemSettings.customTextColor,
                gridItemBackgroundColor = homeSettings.gridItemSettings.backgroundColor,
                gridItemCustomBackgroundColor = homeSettings.gridItemSettings.customBackgroundColor,
                dockColumns = homeSettings.dockColumns,
                dockRows = homeSettings.dockRows,
                dockGridItemTextColor = homeSettings.dockGridItemSettings.textColor,
                dockGridItemCustomTextColor = homeSettings.dockGridItemSettings.customTextColor,
                dockGridItemBackgroundColor = homeSettings.dockGridItemSettings.backgroundColor,
                dockGridItemCustomBackgroundColor = homeSettings.dockGridItemSettings.customBackgroundColor,
                resizeGridItem = resizeGridItem,
                // Appearance
                textColor = textColor,
                lockMovement = lockMovement,
                // Callbacks
                onResizeCancel = onResizeCancel,
                onResizeEnd = onResizeEnd,
                onResizeGridItem = onResizeGridItem,
            )
        }

        val selectedEblanApplicationInfoGroup = pagerScreenState.eblanApplicationInfoGroup

        if (selectedEblanApplicationInfoGroup != null) {
            AppWidgetScreen(
                // Data
                eblanAppWidgetProviderInfos = eblanAppWidgetProviderInfosGroup[selectedEblanApplicationInfoGroup.packageName].orEmpty(),
                icon = selectedEblanApplicationInfoGroup.icon,
                label = selectedEblanApplicationInfoGroup.label,
                // Grid
                columns = homeSettings.columns,
                rows = homeSettings.rows,
                gridItemSettings = homeSettings.gridItemSettings,
                // Layout
                paddingValues = paddingValues,
                screenWidth = screenWidth,
                screenHeight = screenHeight,
                // Interaction
                swipeY = pagerScreenState.appWidgetScreenSwipeY.value,
                isVisibleOverlay = isVisibleOverlay,
                // Callbacks
                onDismiss = pagerScreenState::dismissAppWidgetScreen,
                onVerticalDrag = pagerScreenState::verticalDragAppWidgetScreen,
                onDragEnd = pagerScreenState::handleOnDragEndAppWidgetScreen,
                onDragAppWidget = { gridItem, imageBitmap, intOffset, intSize, sharedElementKey ->
                    pagerScreenState.dragAppWidget(
                        // Widget details
                        gridItem = gridItem,
                        imageBitmap = imageBitmap,
                        // Drag position and size
                        intOffset = intOffset,
                        intSize = intSize,
                        // Shared element
                        newSharedElementKey = sharedElementKey,
                        // Callbacks
                        onUpdateGridItemSource = onUpdateGridItemSource,
                        onUpdateIsVisibleOverlay = onUpdateIsVisibleOverlay,
                        onUpdateMoveGridItemResult = onUpdateMoveGridItemResult,
                        onResetFolderGridItemEntries = onResetFolderGridItemEntries,
                        onResetFolderEblanApplicationInfoEntries = onResetFolderEblanApplicationInfoEntries,
                    )
                },
            )
        }

        OverlayImage(
            // Overlay Image
            overlayImageBitmap = pagerScreenState.overlayImageBitmap,
            overlayIntOffset = pagerScreenState.overlayIntOffset,
            overlayIntSize = pagerScreenState.overlayIntSize,
            // Overlay State
            isVisibleOverlay = isVisibleOverlay,
            animations = gridItemAnimation,
            // Screen Dimensions
            screenWidth = screenWidth,
            // Shared Element
            sharedElementKey = pagerScreenState.sharedElementKey,
            // Callbacks
            onResetOverlay = pagerScreenState::resetOverlay,
        )
    }
}

@Composable
private fun SharedTransitionScope.OverlayImage(
    // Overlay Image
    overlayImageBitmap: ImageBitmap?,
    overlayIntOffset: IntOffset?,
    overlayIntSize: IntSize?,
    // Overlay State
    isVisibleOverlay: Boolean,
    animations: Boolean,
    // Screen Dimensions
    screenWidth: Int,
    // Shared Element
    sharedElementKey: SharedElementKey?,
    // Layout
    modifier: Modifier = Modifier,
    // Callbacks
    onResetOverlay: () -> Unit,
) {
    if (overlayImageBitmap == null ||
        sharedElementKey == null ||
        overlayIntOffset == null ||
        overlayIntSize == null
    ) {
        return
    }

    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current

    val size = with(density) {
        DpSize(width = overlayIntSize.width.toDp(), height = overlayIntSize.height.toDp())
    }

    LaunchedEffect(isVisibleOverlay) {
        if (!isVisibleOverlay) {
            onResetOverlay()
        }
    }

    Image(
        modifier = modifier
            .offset {
                when (layoutDirection) {
                    LayoutDirection.Ltr -> overlayIntOffset

                    LayoutDirection.Rtl -> IntOffset(
                        x = screenWidth - overlayIntSize.width - overlayIntOffset.x,
                        y = overlayIntOffset.y,
                    )
                }
            }
            .size(size)
            .run {
                if (animations) {
                    sharedElementWithCallerManagedVisibility(
                        rememberSharedContentState(sharedElementKey),
                        visible = isVisibleOverlay,
                    )
                } else {
                    this
                }
            },
        bitmap = overlayImageBitmap,
        contentDescription = null,
    )
}

@Composable
private fun SyncDataEffect(
    // Sync Control
    syncData: Boolean,
    // Sync Callbacks
    onStartSyncData: () -> Unit,
    onStopSyncData: () -> Unit,
    // Package Event Callbacks
    onPackageRemoved: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onPackageAdded: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onPackageChanged: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onShortcutsChanged: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val appWidgetHost = LocalAppWidgetHost.current
    val pinItemRequestWrapper = LocalPinItemRequest.current
    val launcherAppsWrapper = LocalLauncherApps.current
    val userManagerWrapper = LocalUserManager.current

    DisposableEffect(
        key1 = lifecycleOwner,
        key2 = syncData,
    ) {
        val launcherAppsCallback = getLauncherAppsCallback(
            // Dependencies
            userManagerWrapper = userManagerWrapper,
            // Package change callbacks
            onPackageRemoved = onPackageRemoved,
            onPackageAdded = onPackageAdded,
            onPackageChanged = onPackageChanged,
            // Shortcut change callbacks
            onShortcutsChanged = onShortcutsChanged,
        )

        val lifecycleEventObserver = LifecycleEventObserver { lifecycleOwner, event ->
            lifecycleOwner.lifecycleScope.launch {
                when (event) {
                    Lifecycle.Event.ON_START -> {
                        if (syncData &&
                            pinItemRequestWrapper.getPinItemRequest() == null
                        ) {
                            launcherAppsWrapper.registerCallback(
                                callback = launcherAppsCallback,
                                handler = Handler(Looper.getMainLooper()),
                            )

                            onStartSyncData()
                        }

                        appWidgetHost.startListening()
                    }

                    Lifecycle.Event.ON_STOP -> {
                        if (syncData &&
                            pinItemRequestWrapper.getPinItemRequest() == null
                        ) {
                            launcherAppsWrapper.unregisterCallback(launcherAppsCallback)

                            onStopSyncData()
                        }

                        appWidgetHost.stopListening()
                    }

                    else -> Unit
                }
            }
        }

        lifecycleOwner.lifecycle.addObserver(lifecycleEventObserver)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleEventObserver)

            launcherAppsWrapper.unregisterCallback(launcherAppsCallback)

            onStopSyncData()

            appWidgetHost.stopListening()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, FlowPreview::class)
@Composable
private fun GridPagerIndicator(
    // Pager State
    gridHorizontalPagerState: PagerState,
    pageCount: Int,
    // Indicator Appearance
    color: Color,
    pageIndicatorType: PageIndicatorType,
    // Scroll Behavior
    infiniteScroll: Boolean,
    enabled: Boolean,
    // Layout
    modifier: Modifier = Modifier,
) {
    if (pageIndicatorType == PageIndicatorType.None) return

    var isScrollInProgress by remember { mutableStateOf(false) }

    LaunchedEffect(gridHorizontalPagerState) {
        snapshotFlow { gridHorizontalPagerState.isScrollInProgress }
            .debounce(100L.milliseconds)
            .onEach { currentIsScrollInProgress -> isScrollInProgress = currentIsScrollInProgress }
            .collect()
    }

    Box(
        // 指示器区域在 pager 之外，水平手势默认不会被 pager 消费。挂一个共享同一
        // PagerState 的 scrollable，让在指示器区域左右滑动也能切换桌面页；
        // flingBehavior 复用 PagerDefaults 的 snap 逻辑，松手后行为与在 pager 上
        // 滑动一致。
        modifier = modifier
            .scrollable(
                state = gridHorizontalPagerState,
                orientation = Orientation.Horizontal,
                reverseDirection = true,
                flingBehavior = PagerDefaults.flingBehavior(gridHorizontalPagerState),
                enabled = enabled,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isScrollInProgress) {
            PageIndicator(
                // Pager State and Pagination
                gridHorizontalPagerState = gridHorizontalPagerState,
                pageCount = pageCount,
                infiniteScroll = infiniteScroll,
                // Appearance and Layout
                color = color,
                pageIndicatorType = pageIndicatorType,
            )
        }
    }
}

@Composable
private fun produceStatusBarNotificationsState(): State<Map<String, Int>> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    return produceState(
        initialValue = emptyMap(),
        key1 = context,
        key2 = lifecycleOwner,
    ) {
        val serviceConnection = object : ServiceConnection {
            override fun onServiceConnected(
                name: ComponentName,
                service: IBinder,
            ) {
                val listener =
                    (service as EblanNotificationListenerService.LocalBinder).getService()

                launch {
                    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        listener.statusBarNotifications.collect { currentStatusBarNotifications ->
                            value = currentStatusBarNotifications
                        }
                    }
                }
            }

            override fun onServiceDisconnected(name: ComponentName) = Unit
        }

        context.bindService(
            Intent(
                context,
                EblanNotificationListenerService::class.java,
            ),
            serviceConnection,
            Context.BIND_AUTO_CREATE,
        )

        awaitDispose {
            context.unbindService(serviceConnection)
        }
    }
}

private fun getLauncherAppsCallback(
    // Dependencies
    userManagerWrapper: AndroidUserManagerWrapper,
    // Package change callbacks
    onPackageRemoved: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onPackageAdded: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    onPackageChanged: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
    // Shortcut change callbacks
    onShortcutsChanged: (
        serialNumber: Long,
        packageName: String,
    ) -> Unit,
): LauncherApps.Callback = object : LauncherApps.Callback() {
    override fun onPackageRemoved(packageName: String?, user: UserHandle?) {
        if (packageName != null && user != null) {
            onPackageRemoved(
                userManagerWrapper.getSerialNumberForUser(user),
                packageName,
            )
        }
    }

    override fun onPackageAdded(packageName: String?, user: UserHandle?) {
        if (packageName != null && user != null) {
            onPackageAdded(
                userManagerWrapper.getSerialNumberForUser(user),
                packageName,
            )
        }
    }

    override fun onPackageChanged(packageName: String?, user: UserHandle?) {
        if (packageName != null && user != null) {
            onPackageChanged(
                userManagerWrapper.getSerialNumberForUser(user),
                packageName,
            )
        }
    }

    override fun onPackagesAvailable(
        packageNames: Array<out String>?,
        user: UserHandle?,
        replacing: Boolean,
    ) {
    }

    override fun onPackagesUnavailable(
        packageNames: Array<out String>?,
        user: UserHandle?,
        replacing: Boolean,
    ) {
    }

    override fun onShortcutsChanged(
        packageName: String,
        shortcuts: MutableList<ShortcutInfo>,
        user: UserHandle,
    ) {
        onShortcutsChanged(
            userManagerWrapper.getSerialNumberForUser(user),
            packageName,
        )
    }
}

/** 顶部卸载目标：拖动应用图标到屏幕顶部时出现，悬停时高亮。 */
@Composable
private fun UninstallTarget(
    isHighlighted: Boolean,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(color = textColor.copy(alpha = if (isHighlighted) 0.3f else 0.12f))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = EblanLauncherIcons.Delete,
            contentDescription = stringResource(R.string.uninstall),
            tint = textColor,
            modifier = Modifier.size(20.dp),
        )

        Text(
            text = stringResource(R.string.uninstall),
            color = textColor,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
