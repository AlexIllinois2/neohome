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
package com.github.AlexIllinois2.neohome.domain.usecase.grid

import com.github.AlexIllinois2.neohome.domain.common.Dispatcher
import com.github.AlexIllinois2.neohome.domain.common.EblanDispatchers
import com.github.AlexIllinois2.neohome.domain.grid.findNextAvailableCellFrom
import com.github.AlexIllinois2.neohome.domain.model.grid.Associate
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemData
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItems
import com.github.AlexIllinois2.neohome.domain.model.grid.MoveGridItemArgs
import com.github.AlexIllinois2.neohome.domain.model.grid.MoveGridItemResult
import com.github.AlexIllinois2.neohome.domain.repository.FolderGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.GridRepository
import com.github.AlexIllinois2.neohome.domain.repository.UserDataRepository
import com.github.AlexIllinois2.neohome.domain.usecase.folder.CleanupFolderGridItemsUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.folder.asPreviewFolders
import com.github.AlexIllinois2.neohome.domain.usecase.page.CompactEmptyPagesUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.util.getRecursiveFolderGridItems
import com.github.AlexIllinois2.neohome.domain.usecase.util.isTopLevel
import com.github.AlexIllinois2.neohome.domain.usecase.util.toGridItems
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.uuid.Uuid

/** Applies the result of a grid move, including combining items into folders when requested. */
class UpdateGridItemsAfterMoveUseCase @Inject constructor(
    private val gridRepository: GridRepository,
    private val moveGridItemUseCase: MoveGridItemUseCase,
    private val folderGridItemRepository: FolderGridItemRepository,
    private val userDataRepository: UserDataRepository,
    private val cleanupFolderGridItemsUseCase: CleanupFolderGridItemsUseCase,
    private val compactEmptyPagesUseCase: CompactEmptyPagesUseCase,
    @param:Dispatcher(EblanDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
) {
    /**
     * Saves the move or applies the requested folder operation for the conflicting item.
     *
     * @param moveGridItemResult The result returned by the grid-item move operation.
     * @param dragStartGridItems The grid items captured before the drag session moved anything,
     * or `null` when unavailable. When the drop merges into an existing folder, every other item
     * is restored to these positions so that dodges performed en route do not persist.
     * @param movingGridItemArgs The pointer coordinates and grid metrics of the final drop
     * position, used to re-resolve the drop against the snapshot so that dodges performed en
     * route are discarded and only the dodges required by the final position persist.
     * @param selectedGridItemIds IDs of the items multi-selected during the drag; they follow the
     * dragged item into the folder or new folder, or fill free cells near the drop position.
     */
    suspend operator fun invoke(
        moveGridItemResult: MoveGridItemResult,
        dragStartGridItems: GridItems? = null,
        movingGridItemArgs: MoveGridItemArgs? = null,
        selectedGridItemIds: List<String> = emptyList(),
    ) {
        withContext(defaultDispatcher) {
            val userData = userDataRepository.userDataFlow.first()

            val conflictingGridItem = moveGridItemResult.conflictingGridItem

            val movingGridItem = moveGridItemResult.movingGridItem

            // 被拖动的图标本身可能就在多选集合里：它已随松手落在落点，
            // 不再参与批量排位，否则会被当作待排位图标搬到落点的下一格。
            val batchGridItemIds = selectedGridItemIds.filterNot { currentGridItemId ->
                currentGridItemId == movingGridItem.id
            }

            val selectedGridItems = if (batchGridItemIds.isEmpty()) {
                emptyList()
            } else {
                val selectedById = gridRepository.getGridItems().toGridItems()
                    .filter { currentGridItem ->
                        currentGridItem.id in batchGridItemIds
                    }
                    .associateBy { currentGridItem -> currentGridItem.id }

                // 保持点选顺序：拖动放置时按点选的先后依次排位。
                batchGridItemIds.mapNotNull { currentGridItemId ->
                    selectedById[currentGridItemId]
                }
            }

            // 落点上的冲突图标如果是待批量搬移的选中图标，它的格子松手后会被腾出，
            // 不应触发合并/新建文件夹，按普通落点处理。
            val isConflictingWithBatchItem = conflictingGridItem != null &&
                conflictingGridItem.id in batchGridItemIds

            gridRepository.withTransaction {
                if (conflictingGridItem != null && !isConflictingWithBatchItem) {
                    when (conflictingGridItem.data) {
                        is GridItemData.Folder -> {
                            // 进入文件夹的落点不应保留拖动途中发生的退避：先把其余图标
                            // 恢复到拖动前的位置，再将被拖动的图标移入文件夹。
                            dragStartGridItems?.let { currentGridItems ->
                                gridRepository.upsertGridItems(
                                    currentGridItems.toGridItems()
                                        .filterNot { currentGridItem ->
                                            currentGridItem.id == movingGridItem.id
                                        },
                                )
                            }

                            val previewFolderGridItems =
                                folderGridItemRepository.getFolderGridItemWrappers()
                                    .asPreviewFolders(
                                        maxFolderColumns = userData.folderSettings.maxFolderColumns,
                                        maxFolderRows = userData.folderSettings.maxFolderRows,
                                    )

                            val folderGridItems = getRecursiveFolderGridItems(
                                folderPopupGridItems = previewFolderGridItems,
                                folderId = conflictingGridItem.id,
                            )

                            addMovingGridItemIntoFolder(
                                conflictingGridItemId = conflictingGridItem.id,
                                movingGridItem = movingGridItem,
                                folderGridItems = folderGridItems,
                                extraGridItems = selectedGridItems,
                            )
                        }

                        is GridItemData.ApplicationInfo,
                        is GridItemData.ShortcutConfig,
                        is GridItemData.ShortcutInfo,
                        is GridItemData.Widget,
                        -> {
                            // 新建文件夹会占用冲突图标的位置：先把其余图标恢复到拖动前快照
                            //（途中退避不随松手保留），再建文件夹。
                            dragStartGridItems?.let { currentGridItems ->
                                gridRepository.upsertGridItems(
                                    currentGridItems.toGridItems()
                                        .filterNot { currentGridItem ->
                                            currentGridItem.id == movingGridItem.id
                                        },
                                )
                            }

                            createNewFolder(
                                conflictingGridItem = conflictingGridItem,
                                movingGridItem = movingGridItem,
                                selectedGridItems = selectedGridItems,
                            )
                        }
                    }
                } else {
                    // 普通落点：先把全部图标恢复到拖动前快照，再按最终落点重新解析一次。
                    // 途中发生的退避只服务于拖动过程；松手后只有最终落点需要的退避才会保留。
                    // 整组搬运时，其余待搬移图标从解析输入里剔除：它们的格子即将腾出，
                    // 拖动图标可以精确落在上面，也不会触发无谓的退避。
                    val snapshotGridItems = dragStartGridItems?.toGridItems()

                    if (snapshotGridItems != null && movingGridItemArgs != null) {
                        val resolvedMoveGridItems = moveGridItemUseCase.resolve(
                            gridItems = if (batchGridItemIds.isEmpty()) {
                                snapshotGridItems
                            } else {
                                snapshotGridItems.filterNot { currentGridItem ->
                                    currentGridItem.id in batchGridItemIds
                                }
                            },
                            movingGridItem = movingGridItem,
                            x = movingGridItemArgs.x,
                            y = movingGridItemArgs.y,
                            columns = movingGridItemArgs.columns,
                            rows = movingGridItemArgs.rows,
                            gridWidth = movingGridItemArgs.gridWidth,
                            gridHeight = movingGridItemArgs.gridHeight,
                        )

                        val resolvedGridItems = resolvedMoveGridItems.resolvedGridItems

                        if (resolvedGridItems != null) {
                            gridRepository.upsertGridItems(
                                snapshotGridItems.filterNot { currentGridItem ->
                                    currentGridItem.isTopLevel() &&
                                        currentGridItem.page == movingGridItem.page &&
                                        currentGridItem.associate == movingGridItem.associate
                                } + resolvedGridItems,
                            )
                        }
                    } else {
                        gridRepository.updateGridItem(movingGridItem)
                    }

                    placeSelectedGridItemsOnFreeCells(
                        movingGridItem = movingGridItem,
                        selectedGridItems = selectedGridItems,
                    )
                }

                cleanupFolderGridItemsUseCase()
            }

            // 图标移走后可能产生空页；拖动会跨桌面/dock，两侧都要折叠。
            compactEmptyPagesUseCase(Associate.Grid)

            compactEmptyPagesUseCase(Associate.Dock)
        }
    }

    /** Adds the moved item and any multi-selected items to an existing folder. */
    private suspend fun addMovingGridItemIntoFolder(
        conflictingGridItemId: String,
        movingGridItem: GridItem,
        folderGridItems: List<GridItem>,
        extraGridItems: List<GridItem> = emptyList(),
    ) {
        var index = folderGridItems.maxOfOrNull { currentGridItem ->
            when (val folderData = currentGridItem.data) {
                is GridItemData.ApplicationInfo -> folderData.index + 1
                is GridItemData.ShortcutConfig -> folderData.index + 1
                is GridItemData.ShortcutInfo -> folderData.index + 1
                is GridItemData.Folder -> folderData.index + 1
                else -> error("Unsupported addMovingGridItemIntoFolder")
            }
        } ?: 0

        (listOf(movingGridItem) + extraGridItems).forEach { currentGridItem ->
            val newData = when (val folderData = currentGridItem.data) {
                is GridItemData.ApplicationInfo -> folderData.copy(
                    index = index,
                    folderId = conflictingGridItemId,
                )

                is GridItemData.ShortcutInfo -> folderData.copy(
                    index = index,
                    folderId = conflictingGridItemId,
                )

                is GridItemData.ShortcutConfig -> folderData.copy(
                    index = index,
                    folderId = conflictingGridItemId,
                )

                is GridItemData.Folder -> folderData.copy(
                    index = index,
                    folderId = conflictingGridItemId,
                )

                else -> error("Unsupported addMovingGridItemIntoFolder")
            }

            gridRepository.updateGridItem(currentGridItem.copy(data = newData))

            index++
        }
    }

    /** Creates a new folder containing the conflicting item, the moved item and any multi-selected items. */
    private suspend fun createNewFolder(
        conflictingGridItem: GridItem,
        movingGridItem: GridItem,
        selectedGridItems: List<GridItem> = emptyList(),
    ) {
        val id = Uuid.random().toHexString()

        val conflictingData = when (val data = conflictingGridItem.data) {
            is GridItemData.ApplicationInfo -> {
                data.copy(
                    folderId = id,
                    index = 0,
                )
            }

            is GridItemData.ShortcutInfo -> {
                data.copy(
                    folderId = id,
                    index = 0,
                )
            }

            is GridItemData.ShortcutConfig -> {
                data.copy(
                    folderId = id,
                    index = 0,
                )
            }

            is GridItemData.Folder -> data.copy(
                folderId = id,
                index = 0,
            )

            else -> error("Unsupported createNewFolder")
        }

        val movingData = when (val data = movingGridItem.data) {
            is GridItemData.ApplicationInfo -> data.copy(
                folderId = id,
                index = 1,
            )

            is GridItemData.ShortcutInfo -> data.copy(
                folderId = id,
                index = 1,
            )

            is GridItemData.ShortcutConfig -> data.copy(
                folderId = id,
                index = 1,
            )

            is GridItemData.Folder -> data.copy(
                folderId = id,
                index = 1,
            )

            else -> error("Unsupported createNewFolder")
        }

        gridRepository.upsertGridItems(
            buildList {
                add(
                    conflictingGridItem.copy(
                        id = id,
                        data = GridItemData.Folder(
                            label = "New Folder",
                            icon = null,
                            index = -1,
                            folderId = null,
                        ),
                    ),
                )
                add(conflictingGridItem.copy(data = conflictingData))
                add(movingGridItem.copy(data = movingData))
                selectedGridItems.forEachIndexed { currentIndex, selectedGridItem ->
                    val selectedData = when (val data = selectedGridItem.data) {
                        is GridItemData.ApplicationInfo -> data.copy(
                            folderId = id,
                            index = 2 + currentIndex,
                        )

                        is GridItemData.ShortcutInfo -> data.copy(
                            folderId = id,
                            index = 2 + currentIndex,
                        )

                        is GridItemData.ShortcutConfig -> data.copy(
                            folderId = id,
                            index = 2 + currentIndex,
                        )

                        is GridItemData.Folder -> data.copy(
                            folderId = id,
                            index = 2 + currentIndex,
                        )

                        else -> error("Unsupported createNewFolder")
                    }

                    add(selectedGridItem.copy(data = selectedData))
                }
            },
        )
    }

    /**
     * 将多选的其他图标按点选顺序，从被拖动图标的落点开始依次向后排：
     * 已占用的格子跳过，本页排满则继续排到下一页，直到全部排完。
     * 需要新页时同步扩大 pageCount。
     */
    private suspend fun placeSelectedGridItemsOnFreeCells(
        movingGridItem: GridItem,
        selectedGridItems: List<GridItem>,
    ) {
        if (selectedGridItems.isEmpty() || movingGridItem.associate != Associate.Grid) return

        val homeSettings = userDataRepository.userDataFlow.first().homeSettings

        val columns = homeSettings.columns
        val rows = homeSettings.rows

        // 只看桌面网格的顶层图标；dock 的分页与桌面独立，不参与占位判断。
        // 待排位的图标自己还停在旧位置上，它们即将被搬走，旧位置不算占用。
        val relocatingGridItemIds = selectedGridItems.map { currentGridItem ->
            currentGridItem.id
        }.toSet()

        val occupiedGridItems = gridRepository.getGridItems()
            .toGridItems()
            .filter { currentGridItem ->
                currentGridItem.isTopLevel() &&
                    currentGridItem.associate == Associate.Grid &&
                    currentGridItem.id !in relocatingGridItemIds
            }
            .toMutableList()

        // 游标从被拖动图标的最终落点开始：落点格本身已被它占用，
        // 其余图标从下一个空闲格起紧跟着排下去。
        val droppedGridItem = occupiedGridItems.find { currentGridItem ->
            currentGridItem.id == movingGridItem.id
        } ?: movingGridItem

        var cursorPage = droppedGridItem.page
        var cursorIndex = droppedGridItem.startRow * columns + droppedGridItem.startColumn

        var newPageCount = homeSettings.pageCount

        selectedGridItems.forEach { selectedGridItem ->
            // 排不到位时留在原位：旧位置在占用列表里已腾出，不会重叠。
            val placedGridItem = findNextAvailableCellFrom(
                gridItems = occupiedGridItems,
                gridItem = selectedGridItem,
                page = cursorPage,
                startIndex = cursorIndex,
                columns = columns,
                rows = rows,
            ) ?: selectedGridItem

            occupiedGridItems.add(placedGridItem)

            gridRepository.updateGridItem(placedGridItem)

            cursorPage = placedGridItem.page
            cursorIndex = placedGridItem.startRow * columns + placedGridItem.startColumn + 1

            newPageCount = maxOf(newPageCount, placedGridItem.page + 1)
        }

        if (newPageCount > homeSettings.pageCount) {
            userDataRepository.updateHomeSettings(
                homeSettings.copy(pageCount = newPageCount),
            )
        }
    }
}
