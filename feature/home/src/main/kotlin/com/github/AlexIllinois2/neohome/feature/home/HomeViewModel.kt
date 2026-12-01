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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.AlexIllinois2.neohome.domain.model.application.EblanApplicationInfo
import com.github.AlexIllinois2.neohome.domain.model.application.GetEblanApplicationInfosByLabelAndTag
import com.github.AlexIllinois2.neohome.domain.model.folder.FolderEblanApplicationInfoGridItem
import com.github.AlexIllinois2.neohome.domain.model.folder.FolderEntry
import com.github.AlexIllinois2.neohome.domain.model.grid.Associate
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemData.ShortcutConfig
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemData.ShortcutInfo
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItems
import com.github.AlexIllinois2.neohome.domain.model.grid.MoveFolderEblanApplicationInfoGridItemResult
import com.github.AlexIllinois2.neohome.domain.model.grid.MoveGridItemArgs
import com.github.AlexIllinois2.neohome.domain.model.grid.MoveGridItemResult
import com.github.AlexIllinois2.neohome.domain.model.home.PageItem
import com.github.AlexIllinois2.neohome.domain.model.launcherapps.PinItemRequestType
import com.github.AlexIllinois2.neohome.domain.platform.FileManager
import com.github.AlexIllinois2.neohome.domain.platform.IconKeyGenerator
import com.github.AlexIllinois2.neohome.domain.platform.LauncherAppsWrapper
import com.github.AlexIllinois2.neohome.domain.repository.EblanAppWidgetProviderInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.EblanApplicationInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.FolderGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.GridRepository
import com.github.AlexIllinois2.neohome.domain.usecase.application.GetEblanAppWidgetProviderInfosByLabelUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.application.GetEblanApplicationInfosByLabelAndTagUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.application.GetEblanApplicationTagsUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.application.GetEblanShortcutConfigsByLabelUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.application.GetEblanShortcutInfosUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.folder.CleanupFolderGridItemsUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.folder.DeleteFolderEblanApplicationInfoGridItemsUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.folder.GetFolderEblanApplicationInfoPopupsUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.folder.GetRecursiveFolderEblanApplicationInfosUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.folder.MoveFolderEblanApplicationInfoGridItemUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.folder.MoveFolderGridItemUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.grid.DeleteGridItemUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.grid.MoveGridItemUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.grid.ResizeGridItemUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.grid.RestoreGridItemsSnapshotUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.grid.UpdateGridItemsAfterMoveUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.util.toGridItems
import com.github.AlexIllinois2.neohome.domain.usecase.home.GetHomeDataUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.launcherapps.AddEblanApplicationInfoToHomeScreenUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.launcherapps.AddPackageUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.launcherapps.ChangePackageUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.launcherapps.ChangeShortcutsUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.launcherapps.RemovePackageUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.launcherapps.SyncDataUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.page.CachePageItemsUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.page.CompactEmptyPagesUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.page.UpdatePageItemsUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.pin.GetPinGridItemUseCase
import com.github.AlexIllinois2.neohome.feature.home.model.GridItemSource
import com.github.AlexIllinois2.neohome.feature.home.model.HomeUiState
import com.github.AlexIllinois2.neohome.feature.home.model.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
internal class HomeViewModel @Inject constructor(
    getHomeDataUseCase: GetHomeDataUseCase,
    private val moveGridItemUseCase: MoveGridItemUseCase,
    private val resizeGridItemUseCase: ResizeGridItemUseCase,
    private val cachePageItemsUseCase: CachePageItemsUseCase,
    private val updatePageItemsUseCase: UpdatePageItemsUseCase,
    private val updateGridItemsAfterMoveUseCase: UpdateGridItemsAfterMoveUseCase,
    private val getPinGridItemUseCase: GetPinGridItemUseCase,
    private val fileManager: FileManager,
    private val launcherAppsWrapper: LauncherAppsWrapper,
    getEblanShortcutInfosUseCase: GetEblanShortcutInfosUseCase,
    eblanAppWidgetProviderInfoRepository: EblanAppWidgetProviderInfoRepository,
    getEblanApplicationInfosByLabelAndTagUseCase: GetEblanApplicationInfosByLabelAndTagUseCase,
    getEblanAppWidgetProviderInfosByLabelUseCase: GetEblanAppWidgetProviderInfosByLabelUseCase,
    getEblanShortcutConfigsByLabelUseCase: GetEblanShortcutConfigsByLabelUseCase,
    private val gridRepository: GridRepository,
    private val folderGridItemRepository: FolderGridItemRepository,
    private val eblanApplicationInfoRepository: EblanApplicationInfoRepository,
    private val addEblanApplicationInfoToHomeScreenUseCase: AddEblanApplicationInfoToHomeScreenUseCase,
    private val syncDataUseCase: SyncDataUseCase,
    private val addPackageUseCase: AddPackageUseCase,
    private val removePackageUseCase: RemovePackageUseCase,
    private val changePackageUseCase: ChangePackageUseCase,
    private val changeShortcutsUseCase: ChangeShortcutsUseCase,
    private val moveFolderGridItemUseCase: MoveFolderGridItemUseCase,
    private val iconKeyGenerator: IconKeyGenerator,
    private val deleteGridItemUseCase: DeleteGridItemUseCase,
    getFolderEblanApplicationInfoPopupsUseCase: GetFolderEblanApplicationInfoPopupsUseCase,
    private val moveFolderEblanApplicationInfoGridItemUseCase: MoveFolderEblanApplicationInfoGridItemUseCase,
    getEblanApplicationTagsUseCase: GetEblanApplicationTagsUseCase,
    private val getRecursiveFolderEblanApplicationInfosUseCase: GetRecursiveFolderEblanApplicationInfosUseCase,
    private val deleteFolderEblanApplicationInfoGridItemsUseCase: DeleteFolderEblanApplicationInfoGridItemsUseCase,
    private val cleanupFolderGridItemsUseCase: CleanupFolderGridItemsUseCase,
    private val compactEmptyPagesUseCase: CompactEmptyPagesUseCase,
    private val restoreGridItemsSnapshotUseCase: RestoreGridItemsSnapshotUseCase,
) : ViewModel() {
    init {
        viewModelScope.launch {
            // 桌面不应残留空白页：启动时把历史遗留的空页折叠掉。
            compactEmptyPagesUseCase(Associate.Grid)

            compactEmptyPagesUseCase(Associate.Dock)
        }
    }

    val homeUiState = getHomeDataUseCase().map(HomeUiState::Success).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState.Loading,
    )

    private val _screen = MutableStateFlow(Screen.Pager)
    val screen = _screen.asStateFlow()

    private val _moveGridItemResult = MutableStateFlow<MoveGridItemResult?>(null)
    val movedGridItemResult = _moveGridItemResult.asStateFlow()

    /**
     * 拖动期间已解析的页面布局（按页累积，含被退避的图标）。
     * 只存在于内存中，松手/取消时才提交或丢弃——拖动途中其他图标的退避位移不落库。
     */
    private val _dragGridItems = MutableStateFlow<List<GridItem>>(emptyList())
    val dragGridItems = _dragGridItems.asStateFlow()

    /** 多选模式下已选中的图标 ID（小米桌面式多选）。 */
    private val _selectedGridItemIds = MutableStateFlow<List<String>>(emptyList())
    val selectedGridItemIds = _selectedGridItemIds.asStateFlow()

    /** 多选模式（小米桌面式）：双指捏合进入，点按图标多选，拖动其中一个整组搬运。 */
    private val _isMultiSelectMode = MutableStateFlow(false)
    val isMultiSelectMode = _isMultiSelectMode.asStateFlow()

    private val defaultDelay = 500L.milliseconds
    private val moveDelay = 50L.milliseconds

    fun addEblanApplicationInfoToHomeScreen(eblanApplicationInfo: EblanApplicationInfo) {
        viewModelScope.launch {
            addEblanApplicationInfoToHomeScreenUseCase(eblanApplicationInfo)
        }
    }

    fun unhideEblanApplicationInfo(eblanApplicationInfo: EblanApplicationInfo) {
        viewModelScope.launch {
            val unhiddenEblanApplicationInfo = eblanApplicationInfo.copy(isHidden = false)

            eblanApplicationInfoRepository.updateEblanApplicationInfo(unhiddenEblanApplicationInfo)

            addEblanApplicationInfoToHomeScreenUseCase(unhiddenEblanApplicationInfo)
        }
    }

    private val _pageItems = MutableStateFlow<List<PageItem>?>(null)
    val pageItems = _pageItems.asStateFlow()

    private var moveGridItemJob: Job? = null

    private var pendingMoveGridItemArgs: PendingMoveGridItemArgs? = null

    private val _pinGridItem = MutableStateFlow<GridItem?>(null)
    val pinGridItem = _pinGridItem.asStateFlow()

    val eblanShortcutInfosGroup = getEblanShortcutInfosUseCase().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyMap(),
    )

    val eblanAppWidgetProviderInfosGroup =
        eblanAppWidgetProviderInfoRepository.eblanAppWidgetProviderInfosFlow.map { eblanAppWidgetProviderInfos ->
            eblanAppWidgetProviderInfos.groupBy { eblanAppWidgetProviderInfo ->
                eblanAppWidgetProviderInfo.packageName
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyMap(),
        )

    private val _eblanApplicationInfoLabel = MutableStateFlow("")
    private val _eblanApplicationInfoTagId = MutableStateFlow<Long?>(null)
    val getEblanApplicationInfosByLabelAndTag = getEblanApplicationInfosByLabelAndTagUseCase(
        labelFlow = _eblanApplicationInfoLabel,
        eblanApplicationInfoTagIdFlow = _eblanApplicationInfoTagId,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GetEblanApplicationInfosByLabelAndTag(
            eblanApplicationInfos = emptyMap(),
            privateEblanUser = null,
            privateEblanApplicationInfos = emptyList(),
            iconPackFilePaths = emptyMap(),
        ),
    )

    private val _eblanAppWidgetProviderInfoLabel = MutableStateFlow("")
    val eblanAppWidgetProviderInfos =
        getEblanAppWidgetProviderInfosByLabelUseCase(_eblanAppWidgetProviderInfoLabel).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyMap(),
        )

    private val _eblanShortcutConfigLabel = MutableStateFlow("")
    val eblanShortcutConfigs =
        getEblanShortcutConfigsByLabelUseCase(_eblanShortcutConfigLabel).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyMap(),
        )

    val eblanApplicationInfoTags = getEblanApplicationTagsUseCase().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private var syncDataJob: Job? = null
    private var packageRemovedJob: Job? = null
    private var packageAddedJob: Job? = null
    private var packageChangedJob: Job? = null
    private var shortcutsChangedJob: Job? = null

    private val _folderGridItemEntries = MutableStateFlow<List<FolderEntry>>(emptyList())
    val folderGridItemEntries = combine(
        _folderGridItemEntries,
        homeUiState.filterIsInstance<HomeUiState.Success>(),
    ) { folderEntries, currentHomeUiState ->
        val filteredFolderEntries = folderEntries.filter { folderEntry ->
            folderEntry.id in currentHomeUiState.homeData.folderPopups
        }

        if (filteredFolderEntries.size != folderEntries.size) {
            _folderGridItemEntries.update {
                filteredFolderEntries
            }
        }

        filteredFolderEntries
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private val _resizeGridItem = MutableStateFlow<GridItem?>(null)
    val resizeGridItem = _resizeGridItem.asStateFlow()

    private val _gridItemSource = MutableStateFlow<GridItemSource?>(null)
    val gridItemSource = _gridItemSource.asStateFlow()

    private val _isVisibleOverlay = MutableStateFlow(false)
    val isVisibleOverlay = _isVisibleOverlay.asStateFlow()

    private val _folderEblanApplicationInfoPopups =
        getFolderEblanApplicationInfoPopupsUseCase().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null,
        )

    val folderEblanApplicationInfoPopups =
        _folderEblanApplicationInfoPopups.filterNotNull().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyMap(),
        )

    private val _folderEblanApplicationInfoEntries =
        MutableStateFlow<List<FolderEntry>>(emptyList())
    val folderEblanApplicationInfoEntries = combine(
        _folderEblanApplicationInfoEntries,
        _folderEblanApplicationInfoPopups.filterNotNull(),
    ) { folderEntries, currentFolderPopups ->
        val filteredFolderEntries = folderEntries.filter { folderEntry ->
            folderEntry.id in currentFolderPopups
        }

        if (filteredFolderEntries.size != folderEntries.size) {
            _folderEblanApplicationInfoEntries.update {
                filteredFolderEntries
            }
        }

        filteredFolderEntries
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private val _moveFolderEblanApplicationInfoGridItemResult =
        MutableStateFlow<MoveFolderEblanApplicationInfoGridItemResult?>(null)
    val moveFolderEblanApplicationInfoGridItemResult =
        _moveFolderEblanApplicationInfoGridItemResult.asStateFlow()

    /** 本次拖动首次移动前的桌面快照，用于进入文件夹落点时回滚途中的退避位移。 */
    private var dragStartGridItems: GridItems? = null

    /** 最后一次拖动帧的落点坐标与网格度量，供松手提交时按快照重新解析落点。 */
    private var lastMoveGridItemArgs: MoveGridItemArgs? = null

    /**
     * 本次拖动是否为多选整组搬运：仅在多选模式下拖动“已选中”的图标时成立。
     * 在拖动开始时判定一次，拖动中点选/取消不影响整组范围。
     */
    private var isBatchMoveActive = false

    fun moveGridItem(
        movingGridItem: GridItem,
        x: Int,
        y: Int,
        columns: Int,
        rows: Int,
        gridWidth: Int,
        gridHeight: Int,
    ) {
        pendingMoveGridItemArgs = PendingMoveGridItemArgs(
            movingGridItem = movingGridItem,
            x = x,
            y = y,
            columns = columns,
            rows = rows,
            gridWidth = gridWidth,
            gridHeight = gridHeight,
        )

        // 新的一场拖动：判定是否为多选整组搬运（多选模式下拖动已选中的图标）。
        if (dragStartGridItems == null) {
            updateBatchMoveState(movingGridItem.id)
        }

        moveGridItemJob?.cancel()

        // 每帧只做内存里的解析计算，不落库：退避位移在松手前对数据库不可见，
        // 也没有每帧一次的数据库事务，拖动轻快不卡顿。
        moveGridItemJob = viewModelScope.launch {
            if (dragStartGridItems == null) {
                dragStartGridItems = gridRepository.getGridItems()
            }

            executePendingMoveGridItem()
        }
    }

    /** 松手放下时立即执行挂起的移动，避免等待白框指示器出现。 */
    suspend fun flushPendingMoveGridItem() {
        moveGridItemJob?.cancel()

        executePendingMoveGridItem()
    }

    /** 更新文件夹的显示名称。 */
    fun updateFolderGridItemLabel(
        folderId: String,
        label: String,
    ) {
        viewModelScope.launch {
            val folderGridItem = folderGridItemRepository.getFolderGridItems()
                .firstOrNull { currentFolderGridItem ->
                    currentFolderGridItem.id == folderId
                } ?: return@launch

            folderGridItemRepository.updateFolderGridItem(
                folderGridItem.copy(label = label),
            )
        }
    }

    private suspend fun executePendingMoveGridItem() {
        val pendingMoveGridItemArgs = pendingMoveGridItemArgs ?: return

        this.pendingMoveGridItemArgs = null

        lastMoveGridItemArgs = MoveGridItemArgs(
            x = pendingMoveGridItemArgs.x,
            y = pendingMoveGridItemArgs.y,
            columns = pendingMoveGridItemArgs.columns,
            rows = pendingMoveGridItemArgs.rows,
            gridWidth = pendingMoveGridItemArgs.gridWidth,
            gridHeight = pendingMoveGridItemArgs.gridHeight,
        )

        val sourceGridItems = getDragSourceGridItems()

        // 整组搬运时，其余已选图标不参与冲突解析：它们即将被批量挪走，
        // 途中既不退避让位，也不会把落点误判成“合并新建文件夹”。
        val otherSelectedGridItems = if (isBatchMoveActive) {
            sourceGridItems.filter { currentGridItem ->
                currentGridItem.id in _selectedGridItemIds.value &&
                    currentGridItem.id != pendingMoveGridItemArgs.movingGridItem.id
            }
        } else {
            emptyList()
        }

        val otherSelectedGridItemIds = otherSelectedGridItems.map { currentGridItem ->
            currentGridItem.id
        }.toSet()

        val resolvedMoveGridItems = moveGridItemUseCase.resolve(
            gridItems = if (otherSelectedGridItemIds.isEmpty()) {
                sourceGridItems
            } else {
                sourceGridItems.filterNot { currentGridItem ->
                    currentGridItem.id in otherSelectedGridItemIds
                }
            },
            movingGridItem = pendingMoveGridItemArgs.movingGridItem,
            x = pendingMoveGridItemArgs.x,
            y = pendingMoveGridItemArgs.y,
            columns = pendingMoveGridItemArgs.columns,
            rows = pendingMoveGridItemArgs.rows,
            gridWidth = pendingMoveGridItemArgs.gridWidth,
            gridHeight = pendingMoveGridItemArgs.gridHeight,
        )

        // 解析失败时保留上一次成功的页面布局，图标停留在最近的有效格位。
        resolvedMoveGridItems.resolvedGridItems?.let { resolvedGridItems ->
            // 被剔除的已选图标按原位补回，拖动途中保持原样。
            val mergedGridItems = if (otherSelectedGridItems.isEmpty()) {
                resolvedGridItems
            } else {
                resolvedGridItems + otherSelectedGridItems.filterNot { selectedGridItem ->
                    resolvedGridItems.any { currentGridItem ->
                        currentGridItem.id == selectedGridItem.id
                    }
                }
            }

            val associate = pendingMoveGridItemArgs.movingGridItem.associate
            val page = pendingMoveGridItemArgs.movingGridItem.page

            _dragGridItems.update { currentDragGridItems ->
                currentDragGridItems.filterNot { currentGridItem ->
                    currentGridItem.associate == associate && currentGridItem.page == page
                } + mergedGridItems
            }
        }

        _moveGridItemResult.update {
            resolvedMoveGridItems.moveGridItemResult
        }
    }

    /**
     * 拖动帧的解析输入：拖动起点快照 + 本场拖动已解析页面（内存布局）的覆盖。
     * 已解析页以内存布局为准，未触及的页保持快照原样。
     */
    private suspend fun getDragSourceGridItems(): List<GridItem> {
        val snapshot = dragStartGridItems
            ?: gridRepository.getGridItems().also { currentGridItems ->
                dragStartGridItems = currentGridItems
            }

        val snapshotGridItems = snapshot.toGridItems()

        val currentDragGridItems = _dragGridItems.value

        if (currentDragGridItems.isEmpty()) return snapshotGridItems

        val dragPageKeys = currentDragGridItems
            .map { currentGridItem -> currentGridItem.associate to currentGridItem.page }
            .toSet()

        return snapshotGridItems.filterNot { currentGridItem ->
            (currentGridItem.associate to currentGridItem.page) in dragPageKeys
        } + currentDragGridItems
    }

    /** 结束/取消拖动：丢弃内存布局与快照，数据库本就没有写入过拖动中的位移。 */
    private fun resetDragMemory() {
        dragStartGridItems = null

        lastMoveGridItemArgs = null

        isBatchMoveActive = false

        _dragGridItems.update {
            emptyList()
        }

        clearSelectedGridItemIds()
    }

    /** 在拖动开始时判定整组搬运是否生效：多选模式下拖动“已选中”的图标才生效。 */
    private fun updateBatchMoveState(movingGridItemId: String) {
        isBatchMoveActive =
            _isMultiSelectMode.value && movingGridItemId in _selectedGridItemIds.value
    }

    fun cancelPendingMoveGridItem() {
        moveGridItemJob?.cancel()
    }

    fun resizeGridItem(
        resizingGridItem: GridItem,
        columns: Int,
        rows: Int,
    ) {
        moveGridItemJob?.cancel()

        pendingMoveGridItemArgs = null

        moveGridItemJob = viewModelScope.launch {
            delay(moveDelay)

            _resizeGridItem.update {
                resizeGridItemUseCase(
                    resizingGridItem = resizingGridItem,
                    columns = columns,
                    rows = rows,
                )
            }
        }
    }

    fun showPageCache(
        gridItems: List<GridItem>,
        associate: Associate,
    ) {
        viewModelScope.launch {
            _screen.update {
                Screen.Loading
            }

            _pageItems.update {
                cachePageItemsUseCase(
                    gridItems = gridItems,
                    associate = associate,
                )
            }

            delay(defaultDelay)

            _screen.update {
                when (associate) {
                    Associate.Grid -> Screen.EditGridPage
                    Associate.Dock -> Screen.EditDockGridPage
                }
            }
        }
    }

    fun saveEditPage(
        id: Int,
        pageItems: List<PageItem>,
        pageItemsToDelete: List<PageItem>,
        associate: Associate,
    ) {
        viewModelScope.launch {
            _screen.update {
                Screen.Loading
            }

            updatePageItemsUseCase(
                id = id,
                pageItems = pageItems,
                pageItemsToDelete = pageItemsToDelete,
                associate = associate,
            )

            delay(defaultDelay)

            _screen.update {
                Screen.Pager
            }
        }
    }

    fun updateScreen(screen: Screen) {
        _screen.update {
            screen
        }
    }

    fun resetGridAfterResize() {
        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            _moveGridItemResult.update {
                null
            }

            _resizeGridItem.update {
                null
            }

            _gridItemSource.update {
                null
            }
        }
    }

    fun updateGridItemsAfterMove(moveGridItemResult: MoveGridItemResult) {
        val dragStartGridItemsSnapshot = dragStartGridItems

        dragStartGridItems = null

        val movingGridItemArgs = lastMoveGridItemArgs

        lastMoveGridItemArgs = null

        // 只有整组搬运生效时才带上多选图标；多选模式下拖动未选中图标时单独移动。
        val isBatchMove = isBatchMoveActive

        val selectedGridItemIds = if (isBatchMove) {
            _selectedGridItemIds.value
        } else {
            emptyList()
        }

        clearSelectedGridItemIds()

        if (isBatchMove) {
            isBatchMoveActive = false

            // 整组搬运完成，多选模式随之结束。
            _isMultiSelectMode.update {
                false
            }
        }

        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            updateGridItemsAfterMoveUseCase(
                moveGridItemResult = moveGridItemResult,
                dragStartGridItems = dragStartGridItemsSnapshot,
                movingGridItemArgs = movingGridItemArgs,
                selectedGridItemIds = selectedGridItemIds,
            )

            if (moveGridItemResult.conflictingGridItem == null) {
                resetGridState()
            }
        }
    }

    /** 拖动到顶部卸载区的落点不是一次移动：整场拖动的位移全部回滚，图标回到原位。 */
    fun uninstallGridItem(gridItem: GridItem) {
        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            dragStartGridItems?.let { currentGridItems ->
                restoreGridItemsSnapshotUseCase(currentGridItems)
            }

            resetDragMemory()

            resetGridState()
        }
    }

    fun resetGrid() {
        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            resetGridState()
        }
    }

    fun resetGridAfterDeleteGridItem(gridItem: GridItem) {
        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            deleteGridItemUseCase(gridItem)

            resetDragMemory()

            _moveGridItemResult.update {
                null
            }

            _gridItemSource.update {
                null
            }
        }
    }

    fun getEblanApplicationInfosByLabel(label: String) {
        _eblanApplicationInfoLabel.update {
            label
        }
    }

    fun getEblanAppWidgetProviderInfosByLabel(label: String) {
        _eblanAppWidgetProviderInfoLabel.update {
            label
        }
    }

    fun getEblanShortcutConfigsByLabel(label: String) {
        _eblanShortcutConfigLabel.update {
            label
        }
    }

    fun deleteGridItem(gridItem: GridItem) {
        viewModelScope.launch {
            deleteGridItemUseCase(gridItem)
        }
    }

    fun getPinGridItem(pinItemRequestType: PinItemRequestType) {
        viewModelScope.launch {
            _pinGridItem.update {
                getPinGridItemUseCase(pinItemRequestType)
            }
        }
    }

    fun resetPinGridItem() {
        _pinGridItem.update {
            null
        }
    }

    fun updateShortcutConfigIntoShortcutInfoGridItem(
        moveGridItemResult: MoveGridItemResult,
        pinItemRequestType: PinItemRequestType.ShortcutInfo,
    ) {
        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            val movingGridItem = moveGridItemResult.movingGridItem

            gridRepository.deleteGridItemById(movingGridItem)

            val eblanApplicationInfoIcon =
                launcherAppsWrapper.getFastActivityList(
                    serialNumber = pinItemRequestType.serialNumber,
                    packageName = pinItemRequestType.packageName,
                ).firstOrNull()?.componentName
                    ?.let { componentName ->
                        val directory = fileManager.getFilesDirectory(FileManager.ICONS_DIR)

                        val file = File(
                            directory,
                            iconKeyGenerator.getActivityIconKey(
                                serialNumber = pinItemRequestType.serialNumber,
                                componentName = componentName,
                            ),
                        )

                        file.absolutePath
                    }

            val icon = pinItemRequestType.icon?.let { byteArray ->
                val directory = fileManager.getFilesDirectory(FileManager.SHORTCUTS_DIR)

                fileManager.updateAndGetFilePath(
                    directory = directory,
                    name = iconKeyGenerator.getShortcutIconKey(
                        serialNumber = pinItemRequestType.serialNumber,
                        packageName = pinItemRequestType.packageName,
                        id = pinItemRequestType.shortcutId,
                    ),
                    byteArray = byteArray,
                )
            }

            val data = ShortcutInfo(
                shortcutId = pinItemRequestType.shortcutId,
                packageName = pinItemRequestType.packageName,
                serialNumber = pinItemRequestType.serialNumber,
                shortLabel = pinItemRequestType.shortLabel,
                longLabel = pinItemRequestType.longLabel,
                icon = icon,
                isEnabled = pinItemRequestType.isEnabled,
                eblanApplicationInfoIcon = eblanApplicationInfoIcon,
                customIcon = null,
                customShortLabel = null,
                index = -1,
                folderId = null,
            )

            gridRepository.insertGridItem(movingGridItem.copy(data = data))

            updateGridItemsAfterMoveUseCase(moveGridItemResult)

            resetGridState()
        }
    }

    fun updateShortcutConfigGridItem(
        moveGridItemResult: MoveGridItemResult,
        shortcutIntentName: String?,
        shortcutIntentIcon: ByteArray?,
        shortcutIntentUri: String?,
    ) {
        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            val movingGridItem = moveGridItemResult.movingGridItem

            val movingData = movingGridItem.data as ShortcutConfig

            val shortcutIntentIconPath = shortcutIntentIcon?.let { byteArray ->
                fileManager.updateAndGetFilePath(
                    directory = fileManager.getFilesDirectory(FileManager.SHORTCUT_INTENT_ICONS_DIR),
                    name = movingGridItem.id,
                    byteArray = byteArray,
                )
            }

            val newData = movingData.copy(
                shortcutIntentName = shortcutIntentName,
                shortcutIntentIcon = shortcutIntentIconPath,
                shortcutIntentUri = shortcutIntentUri,
            )

            val newMovingGridItem = movingGridItem.copy(data = newData)

            updateGridItemsAfterMoveUseCase(
                moveGridItemResult.copy(movingGridItem = newMovingGridItem),
            )

            resetGridState()
        }
    }

    fun getEblanApplicationInfosByTagId(id: Long?) {
        _eblanApplicationInfoTagId.update {
            id
        }
    }

    fun startSyncData() {
        syncDataJob = viewModelScope.launch {
            syncDataUseCase()
        }
    }

    fun stopSyncData() {
        syncDataJob?.cancel()
        packageRemovedJob?.cancel()
        packageAddedJob?.cancel()
        packageChangedJob?.cancel()
        shortcutsChangedJob?.cancel()

        syncDataJob = null
        packageRemovedJob = null
        packageAddedJob = null
        packageChangedJob = null
        shortcutsChangedJob = null
    }

    fun upsertFolderGridItemEntry(folderEntry: FolderEntry) {
        _folderGridItemEntries.update { folderEntries ->
            folderEntries
                .filterNot { currentFolderEntry -> currentFolderEntry.id == folderEntry.id }
                .plus(folderEntry)
        }
    }

    fun moveFolderGridItem(
        columns: Int,
        rows: Int,
        folderGridItems: List<GridItem>,
        movingGridItem: GridItem,
        dragX: Int,
        dragY: Int,
        gridWidth: Int,
        gridHeight: Int,
        currentPage: Int,
    ) {
        moveGridItemJob?.cancel()

        moveGridItemJob = viewModelScope.launch {
            delay(moveDelay)

            val folderMoveGridItemResult = moveFolderGridItemUseCase(
                columns = columns,
                rows = rows,
                folderGridItems = folderGridItems,
                movingGridItem = movingGridItem,
                dragX = dragX,
                dragY = dragY,
                gridWidth = gridWidth,
                gridHeight = gridHeight,
                currentPage = currentPage,
            )

            _moveGridItemResult.update {
                folderMoveGridItemResult
            }
        }
    }

    fun resetGridAfterMoveFolder() {
        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            cleanupFolderGridItemsUseCase()

            resetDragMemory()

            _isVisibleOverlay.update {
                false
            }

            _moveGridItemResult.update {
                null
            }

            _gridItemSource.update {
                null
            }
        }
    }

    fun moveFolderGridItemOutsideFolder(movingGridItem: GridItem) {
        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            closeFolderGridItemEntries()

            gridRepository.updateGridItem(movingGridItem)

            _moveGridItemResult.update {
                MoveGridItemResult(
                    isSuccess = false,
                    movingGridItem = movingGridItem,
                    conflictingGridItem = null,
                )
            }

            _gridItemSource.update {
                GridItemSource.ExistingFolder
            }
        }
    }

    fun updateGridItemSource(gridItemSource: GridItemSource) {
        _gridItemSource.update {
            gridItemSource
        }
    }

    /** 多选模式下点按或取消点选一个图标。 */
    fun toggleGridItemSelected(gridItemId: String) {
        _selectedGridItemIds.update { currentGridItemIds ->
            if (gridItemId in currentGridItemIds) {
                currentGridItemIds - gridItemId
            } else {
                currentGridItemIds + gridItemId
            }
        }
    }

    /**
     * 进入/退出多选模式（小米桌面式）：双指捏合进入，双指张开或点击空白处退出。
     * 退出时清空已选图标。
     */
    fun setMultiSelectMode(isMultiSelectMode: Boolean) {
        _isMultiSelectMode.update {
            isMultiSelectMode
        }

        if (!isMultiSelectMode) {
            clearSelectedGridItemIds()
        }
    }

    private fun clearSelectedGridItemIds() {
        _selectedGridItemIds.update {
            emptyList()
        }
    }

    fun updateIsVisibleOverlay(isVisibleOverlay: Boolean) {
        _isVisibleOverlay.update {
            isVisibleOverlay
        }
    }

    fun showFolderWhenDragging(
        folderEntry: FolderEntry,
        movingGridItem: GridItem,
    ) {
        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            gridRepository.updateGridItem(movingGridItem)

            // 文件夹在拖动中打开后，本次拖动只会走文件夹内部流程，内存布局与快照不再需要。
            resetDragMemory()

            _folderGridItemEntries.update { currentFolderEntries ->
                currentFolderEntries + folderEntry
            }

            _moveGridItemResult.update {
                MoveGridItemResult(
                    isSuccess = false,
                    movingGridItem = movingGridItem,
                    conflictingGridItem = null,
                )
            }

            _gridItemSource.update {
                null
            }
        }
    }

    fun updateMoveGridItemResult(moveGridItemResult: MoveGridItemResult) {
        _moveGridItemResult.update {
            moveGridItemResult
        }
    }

    fun updateResizeGridItem(resizeGridItem: GridItem) {
        _resizeGridItem.update {
            resizeGridItem
        }
    }

    fun deleteFolderGridItemEntry(folderEntry: FolderEntry) {
        _folderGridItemEntries.update { folderEntries ->
            folderEntries.filterNot { currentFolderEntry -> currentFolderEntry.id == folderEntry.id }
        }
    }

    fun packageRemove(
        serialNumber: Long,
        packageName: String,
    ) {
        packageRemovedJob?.cancel()

        packageRemovedJob = viewModelScope.launch {
            removePackageUseCase(
                serialNumber = serialNumber,
                packageName = packageName,
            )
        }
    }

    fun packageAdded(
        serialNumber: Long,
        packageName: String,
    ) {
        packageAddedJob?.cancel()

        packageAddedJob = viewModelScope.launch {
            addPackageUseCase(
                serialNumber = serialNumber,
                packageName = packageName,
            )
        }
    }

    fun packageChanged(
        serialNumber: Long,
        packageName: String,
    ) {
        packageChangedJob?.cancel()

        packageChangedJob = viewModelScope.launch {
            changePackageUseCase(
                serialNumber = serialNumber,
                packageName = packageName,
            )
        }
    }

    fun shortcutsChanged(
        serialNumber: Long,
        packageName: String,
    ) {
        shortcutsChangedJob?.cancel()

        shortcutsChangedJob = viewModelScope.launch {
            changeShortcutsUseCase(
                serialNumber = serialNumber,
                packageName = packageName,
            )
        }
    }

    fun resetFolderGridItemEntries() {
        _folderGridItemEntries.update { emptyList() }
    }

    fun closeFolderGridItemEntries() {
        _folderGridItemEntries.update { folderEntries ->
            folderEntries.map { folderEntry ->
                folderEntry.copy(isCloseFolder = true)
            }
        }
    }

    fun upsertFolderEblanApplicationInfoEntry(folderEntry: FolderEntry) {
        _folderEblanApplicationInfoEntries.update { folderEntries ->
            folderEntries
                .filterNot { currentFolderEntry -> currentFolderEntry.id == folderEntry.id }
                .plus(folderEntry)
        }
    }

    fun deleteFolderEblanApplicationInfoEntry(folderEntry: FolderEntry) {
        _folderEblanApplicationInfoEntries.update { folderEntries ->
            folderEntries.filterNot { currentFolderEntry -> currentFolderEntry.id == folderEntry.id }
        }
    }

    fun resetFolderEblanApplicationInfoEntries() {
        _folderEblanApplicationInfoEntries.update { emptyList() }
    }

    fun closeFolderEblanApplicationInfoEntries() {
        _folderEblanApplicationInfoEntries.update { folderEntries ->
            folderEntries.map { folderEntry ->
                folderEntry.copy(isCloseFolder = true)
            }
        }
    }

    fun moveFolderEblanApplicationInfoGridItem(
        columns: Int,
        rows: Int,
        folderEblanApplicationInfoGridItems: List<FolderEblanApplicationInfoGridItem>,
        folderEblanApplicationInfoGridItem: FolderEblanApplicationInfoGridItem,
        dragX: Int,
        dragY: Int,
        gridWidth: Int,
        gridHeight: Int,
        currentPage: Int,
    ) {
        moveGridItemJob?.cancel()

        moveGridItemJob = viewModelScope.launch {
            delay(moveDelay)

            val moveFolderEblanApplicationInfoGridItemResult =
                moveFolderEblanApplicationInfoGridItemUseCase(
                    columns = columns,
                    rows = rows,
                    folderEblanApplicationInfoGridItems = folderEblanApplicationInfoGridItems,
                    folderEblanApplicationInfoGridItem = folderEblanApplicationInfoGridItem,
                    dragX = dragX,
                    dragY = dragY,
                    gridWidth = gridWidth,
                    gridHeight = gridHeight,
                    currentPage = currentPage,
                )

            _moveFolderEblanApplicationInfoGridItemResult.update {
                moveFolderEblanApplicationInfoGridItemResult
            }
        }
    }

    fun updateMoveFolderEblanApplicationInfoGridItemResult(
        moveFolderEblanApplicationInfoGridItemResult: MoveFolderEblanApplicationInfoGridItemResult,
    ) {
        _moveFolderEblanApplicationInfoGridItemResult.update {
            moveFolderEblanApplicationInfoGridItemResult
        }
    }

    fun resetGridAfterMoveFolderEblanApplicationInfo() {
        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            resetDragMemory()

            _isVisibleOverlay.update {
                false
            }

            _moveFolderEblanApplicationInfoGridItemResult.update {
                null
            }

            _gridItemSource.update {
                null
            }
        }
    }

    fun moveFolderEblanApplicationInfoGridItemOutsideFolder(
        folderId: String,
        isFolder: Boolean,
        movingGridItem: GridItem,
    ) {
        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            closeFolderEblanApplicationInfoEntries()

            _moveGridItemResult.update {
                MoveGridItemResult(
                    isSuccess = false,
                    movingGridItem = movingGridItem,
                    conflictingGridItem = null,
                )
            }

            if (isFolder) {
                _gridItemSource.update {
                    GridItemSource.NewFolder(
                        getRecursiveFolderEblanApplicationInfosUseCase(
                            id = movingGridItem.id,
                            folderId = folderId,
                        ),
                    )
                }
            } else {
                _gridItemSource.update {
                    GridItemSource.New
                }
            }
        }
    }

    fun dragFolderEblanApplicationInfoToGrid(
        folderId: String,
        movingGridItem: GridItem,
    ) {
        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            _moveGridItemResult.update {
                MoveGridItemResult(
                    isSuccess = false,
                    movingGridItem = movingGridItem,
                    conflictingGridItem = null,
                )
            }

            _gridItemSource.update {
                GridItemSource.NewFolder(
                    getRecursiveFolderEblanApplicationInfosUseCase(
                        id = movingGridItem.id,
                        folderId = folderId,
                    ),
                )
            }
        }
    }

    fun deleteFolderEblanApplicationInfoGridItems(folderId: String) {
        viewModelScope.launch {
            deleteFolderEblanApplicationInfoGridItemsUseCase(folderId)
        }
    }

    fun updateGridItemsAfterMoveNewFolder(
        folderGridItems: List<GridItem>,
        moveGridItemResult: MoveGridItemResult,
    ) {
        val dragStartGridItemsSnapshot = dragStartGridItems

        dragStartGridItems = null

        val movingGridItemArgs = lastMoveGridItemArgs

        lastMoveGridItemArgs = null

        // 只有整组搬运生效时才带上多选图标；多选模式下拖动未选中图标时单独移动。
        val isBatchMove = isBatchMoveActive

        val selectedGridItemIds = if (isBatchMove) {
            _selectedGridItemIds.value
        } else {
            emptyList()
        }

        clearSelectedGridItemIds()

        if (isBatchMove) {
            isBatchMoveActive = false

            // 整组搬运完成，多选模式随之结束。
            _isMultiSelectMode.update {
                false
            }
        }

        viewModelScope.launch {
            moveGridItemJob?.cancelAndJoin()

            gridRepository.withTransaction {
                gridRepository.upsertGridItems(folderGridItems)

                updateGridItemsAfterMoveUseCase(
                    moveGridItemResult = moveGridItemResult,
                    dragStartGridItems = dragStartGridItemsSnapshot,
                    movingGridItemArgs = movingGridItemArgs,
                    selectedGridItemIds = selectedGridItemIds,
                )
            }

            if (moveGridItemResult.conflictingGridItem == null) {
                resetGridState()
            }
        }
    }

    private fun resetGridState() {
        resetDragMemory()

        _isVisibleOverlay.update {
            false
        }

        _moveGridItemResult.update {
            null
        }

        _moveFolderEblanApplicationInfoGridItemResult.update {
            null
        }

        _gridItemSource.update {
            null
        }
    }

    private data class PendingMoveGridItemArgs(
        val movingGridItem: GridItem,
        val x: Int,
        val y: Int,
        val columns: Int,
        val rows: Int,
        val gridWidth: Int,
        val gridHeight: Int,
    )
}
