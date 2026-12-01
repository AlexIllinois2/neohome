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
import com.github.AlexIllinois2.neohome.domain.grid.getGridItemByCoordinates
import com.github.AlexIllinois2.neohome.domain.grid.getGridItemSection
import com.github.AlexIllinois2.neohome.domain.grid.getRelativeResolveDirection
import com.github.AlexIllinois2.neohome.domain.grid.rectanglesOverlap
import com.github.AlexIllinois2.neohome.domain.grid.resolveConflicts
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemData
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemSection
import com.github.AlexIllinois2.neohome.domain.model.grid.MoveGridItemResult
import com.github.AlexIllinois2.neohome.domain.model.grid.ResolvedMoveGridItems
import com.github.AlexIllinois2.neohome.domain.model.grid.ResolveDirection
import com.github.AlexIllinois2.neohome.domain.repository.GridRepository
import com.github.AlexIllinois2.neohome.domain.usecase.util.isTopLevel
import com.github.AlexIllinois2.neohome.domain.usecase.util.toGridItems
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Moves a grid item and resolves any item it overlaps on the same page and association. */
class MoveGridItemUseCase @Inject constructor(
    private val gridRepository: GridRepository,
    @param:Dispatcher(EblanDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
) {
    /**
     * Moves [movingGridItem] to the requested pixel position and persists conflict resolution.
     *
     * @param movingGridItem The item being moved.
     * @param x The horizontal pointer coordinate in grid pixels.
     * @param y The vertical pointer coordinate in grid pixels.
     * @param columns The number of columns in the grid.
     * @param rows The number of rows in the grid.
     * @param gridWidth The grid width in pixels.
     * @param gridHeight The grid height in pixels.
     * @return The move result, including whether the move succeeded and any item to combine.
     */
    suspend operator fun invoke(
        movingGridItem: GridItem,
        x: Int,
        y: Int,
        columns: Int,
        rows: Int,
        gridWidth: Int,
        gridHeight: Int,
    ): MoveGridItemResult {
        val resolvedMoveGridItems = withContext(defaultDispatcher) {
            resolveInternal(
                gridItems = gridRepository.getGridItems().toGridItems(),
                movingGridItem = movingGridItem,
                x = x,
                y = y,
                columns = columns,
                rows = rows,
                gridWidth = gridWidth,
                gridHeight = gridHeight,
                persist = true,
            )
        }

        return resolvedMoveGridItems.moveGridItemResult
    }

    /**
     * 拖动过程中的纯解析：不读写数据库，只基于传入的内存布局计算移动与退避结果，
     * 由调用方决定何时提交，保证拖动途中其他图标的位移不会立即生效。
     */
    suspend fun resolve(
        gridItems: List<GridItem>,
        movingGridItem: GridItem,
        x: Int,
        y: Int,
        columns: Int,
        rows: Int,
        gridWidth: Int,
        gridHeight: Int,
    ): ResolvedMoveGridItems = withContext(defaultDispatcher) {
        resolveInternal(
            gridItems = gridItems,
            movingGridItem = movingGridItem,
            x = x,
            y = y,
            columns = columns,
            rows = rows,
            gridWidth = gridWidth,
            gridHeight = gridHeight,
            persist = false,
        )
    }

    /**
     * Shared move resolution for the database-backed [invoke] and the in-memory [resolve].
     *
     * @param gridItems The full top-level item layout to move within.
     * @param persist When true, the resolved layout is written to the grid repository.
     * @return The resolved page layout (`null` when conflicts cannot be resolved) and result.
     */
    private suspend fun resolveInternal(
        gridItems: List<GridItem>,
        movingGridItem: GridItem,
        x: Int,
        y: Int,
        columns: Int,
        rows: Int,
        gridWidth: Int,
        gridHeight: Int,
        persist: Boolean,
    ): ResolvedMoveGridItems {
        val gridItemsByPage = gridItems.filter { currentGridItem ->
            currentGridItem.isTopLevel() &&
                currentGridItem.page == movingGridItem.page &&
                currentGridItem.associate == movingGridItem.associate
        }.toMutableList()

        val index =
            gridItemsByPage.indexOfFirst { currentGridItem ->
                currentGridItem.id == movingGridItem.id
            }

        if (index != -1) {
            gridItemsByPage[index] = movingGridItem
        } else {
            gridItemsByPage.add(movingGridItem)
        }

        val conflictingGridItemByCoordinates = getGridItemByCoordinates(
            id = movingGridItem.id,
            gridItems = gridItemsByPage,
            columns = columns,
            rows = rows,
            x = x,
            y = y,
            gridWidth = gridWidth,
            gridHeight = gridHeight,
        )

        if (conflictingGridItemByCoordinates != null) {
            return handleConflictsOfGridItemCoordinates(
                gridItems = gridItemsByPage,
                movingGridItem = movingGridItem,
                conflictingGridItem = conflictingGridItemByCoordinates,
                x = x,
                columns = columns,
                rows = rows,
                gridWidth = gridWidth,
                persist = persist,
            )
        }

        val conflictingGridItemBySpan = gridItemsByPage.find { currentGridItem ->
            currentGridItem.id != movingGridItem.id && rectanglesOverlap(
                moving = movingGridItem,
                other = currentGridItem,
            )
        }

        if (conflictingGridItemBySpan != null) {
            return handleConflictsOfGridItemSpan(
                movingGridItem = movingGridItem,
                conflictingGridItem = conflictingGridItemBySpan,
                gridItems = gridItemsByPage,
                columns = columns,
                rows = rows,
                persist = persist,
            )
        }

        if (persist) {
            gridRepository.upsertGridItems(gridItemsByPage)
        }

        return ResolvedMoveGridItems(
            resolvedGridItems = gridItemsByPage.toList(),
            moveGridItemResult = MoveGridItemResult(
                isSuccess = true,
                movingGridItem = movingGridItem,
                conflictingGridItem = null,
            ),
        )
    }

    /** Resolves a pointer hit according to the horizontal section of the conflicting item. */
    private suspend fun handleConflictsOfGridItemCoordinates(
        gridItems: List<GridItem>,
        movingGridItem: GridItem,
        conflictingGridItem: GridItem,
        x: Int,
        columns: Int,
        rows: Int,
        gridWidth: Int,
        persist: Boolean,
    ): ResolvedMoveGridItems {
        val gridItemSection = getGridItemSection(
            gridItem = conflictingGridItem,
            x = x,
            columns = columns,
            gridWidth = gridWidth,
        )

        suspend fun getResolvedMoveGridItems(resolveDirection: ResolveDirection): ResolvedMoveGridItems {
            val resolvedGridItems = resolveConflicts(
                gridItems = gridItems,
                resolveDirection = resolveDirection,
                movingGridItem = movingGridItem,
                columns = columns,
                rows = rows,
            )

            if (resolvedGridItems != null && persist) {
                gridRepository.upsertGridItems(resolvedGridItems)
            }

            return ResolvedMoveGridItems(
                resolvedGridItems = resolvedGridItems,
                moveGridItemResult = MoveGridItemResult(
                    isSuccess = resolvedGridItems != null,
                    movingGridItem = movingGridItem,
                    conflictingGridItem = null,
                ),
            )
        }

        if (movingGridItem.data !is GridItemData.Widget &&
            conflictingGridItem.data is GridItemData.Folder
        ) {
            // 拖动到文件夹上时只应触发移入文件夹，其他图标不退避让位。
            if (persist) {
                gridRepository.upsertGridItems(gridItems)
            }

            return ResolvedMoveGridItems(
                resolvedGridItems = gridItems.toList(),
                moveGridItemResult = MoveGridItemResult(
                    isSuccess = true,
                    movingGridItem = movingGridItem,
                    conflictingGridItem = conflictingGridItem,
                ),
            )
        }

        return when (gridItemSection) {
            GridItemSection.Left -> getResolvedMoveGridItems(ResolveDirection.Left)

            GridItemSection.Right -> getResolvedMoveGridItems(ResolveDirection.Right)

            GridItemSection.Center -> {
                if (movingGridItem.data is GridItemData.Widget ||
                    conflictingGridItem.data is GridItemData.Widget
                ) {
                    return ResolvedMoveGridItems(
                        resolvedGridItems = null,
                        moveGridItemResult = MoveGridItemResult(
                            isSuccess = false,
                            movingGridItem = movingGridItem,
                            conflictingGridItem = null,
                        ),
                    )
                }

                if (persist) {
                    gridRepository.upsertGridItems(gridItems)
                }

                ResolvedMoveGridItems(
                    resolvedGridItems = gridItems.toList(),
                    moveGridItemResult = MoveGridItemResult(
                        isSuccess = true,
                        movingGridItem = movingGridItem,
                        conflictingGridItem = conflictingGridItem,
                    ),
                )
            }
        }
    }

    /** Resolves a span overlap using the relative positions of the moving and conflicting items. */
    private suspend fun handleConflictsOfGridItemSpan(
        movingGridItem: GridItem,
        conflictingGridItem: GridItem,
        gridItems: MutableList<GridItem>,
        columns: Int,
        rows: Int,
        persist: Boolean,
    ): ResolvedMoveGridItems {
        val resolveDirection = getRelativeResolveDirection(
            moving = movingGridItem,
            other = conflictingGridItem,
        ) ?: return ResolvedMoveGridItems(
            resolvedGridItems = null,
            moveGridItemResult = MoveGridItemResult(
                isSuccess = false,
                movingGridItem = movingGridItem,
                conflictingGridItem = null,
            ),
        )

        val resolvedGridItems = resolveConflicts(
            gridItems = gridItems,
            resolveDirection = resolveDirection,
            movingGridItem = movingGridItem,
            columns = columns,
            rows = rows,
        )

        if (resolvedGridItems != null && persist) {
            gridRepository.upsertGridItems(resolvedGridItems)
        }

        return ResolvedMoveGridItems(
            resolvedGridItems = resolvedGridItems,
            moveGridItemResult = MoveGridItemResult(
                isSuccess = resolvedGridItems != null,
                movingGridItem = movingGridItem,
                conflictingGridItem = null,
            ),
        )
    }
}
