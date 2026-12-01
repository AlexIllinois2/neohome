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
package com.github.AlexIllinois2.neohome.feature.home.screen.pager.griditem

import android.graphics.Rect
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.round
import androidx.compose.ui.viewinterop.AndroidView
import coil3.compose.AsyncImage
import com.github.AlexIllinois2.neohome.domain.model.folder.FolderEntry
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemData
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemSettings
import com.github.AlexIllinois2.neohome.domain.model.grid.MoveGridItemResult
import com.github.AlexIllinois2.neohome.domain.model.userdata.BackgroundColor
import com.github.AlexIllinois2.neohome.domain.model.userdata.IconShape
import com.github.AlexIllinois2.neohome.domain.model.userdata.TextColor
import com.github.AlexIllinois2.neohome.feature.home.component.gridItemSharedElement
import com.github.AlexIllinois2.neohome.feature.home.model.Drag
import com.github.AlexIllinois2.neohome.feature.home.model.SharedElementKey
import com.github.AlexIllinois2.neohome.feature.home.util.getGridItemLabel
import com.github.AlexIllinois2.neohome.feature.home.util.getGridItemTextColor
import com.github.AlexIllinois2.neohome.feature.home.util.getHorizontalAlignment
import com.github.AlexIllinois2.neohome.feature.home.util.getHorizontalArrangement
import com.github.AlexIllinois2.neohome.feature.home.util.getVerticalAlignment
import com.github.AlexIllinois2.neohome.feature.home.util.getVerticalArrangement
import com.github.AlexIllinois2.neohome.ui.local.LocalAppWidgetHost
import com.github.AlexIllinois2.neohome.ui.local.LocalAppWidgetManager

@Composable
internal fun InteractiveGridItem(
    // Item Data
    gridItem: GridItem,
    gridItemSettings: GridItemSettings,
    sharedElementKey: SharedElementKey,
    hasNotifications: Boolean,
    moveGridItemResult: MoveGridItemResult?,
    // Layout and Dimensions
    cellWidth: Int,
    cellHeight: Int,
    leftPadding: Int,
    topOffset: Int,
    // Styling and Appearance
    textColor: TextColor,
    iconShape: IconShape,
    folderCornerRadius: Int,
    folderBackgroundColor: BackgroundColor,
    customFolderBackgroundColor: Int,
    folderBorderColor: BackgroundColor,
    customFolderBorderColor: Int,
    folderBorderWidth: Int,
    systemCustomTextColor: Int,
    iconPackFilePaths: Map<String, String?>,
    // Animation and Transition
    sharedTransitionScope: SharedTransitionScope,
    animations: Boolean,
    // State and Flags
    drag: Drag,
    hasShortcutHostPermission: Boolean,
    isScrollInProgress: Boolean,
    isVisibleOverlay: Boolean,
    isVisibleFolder: Boolean,
    lockMovement: Boolean,
    isDragging: Boolean,
    showGridItemMenu: Boolean,
    isMultiSelected: Boolean,
    hasSelectedGridItems: Boolean,
    isMultiSelectMode: Boolean,
    folderGridItems: List<GridItem>?,
    previewFolderGridItems: List<GridItem>?,
    modifier: Modifier = Modifier,
    // Callbacks
    onOpenSearch: () -> Unit,
    onShowFolderWhenDragging: (
        folderEntry: FolderEntry,
        gridItem: GridItem,
    ) -> Unit,
    onResetGrid: () -> Unit,
    onLongPressGridItem: (
        gridItem: GridItem,
        imageBitmap: suspend () -> ImageBitmap,
        intOffset: IntOffset,
        intSize: IntSize,
        sharedElementKey: SharedElementKey,
    ) -> Unit,
    onTapFolderGridItem: (FolderEntry) -> Unit,
    onToggleGridItemSelected: (String) -> Unit,
    onDragGridItem: () -> Unit,
) {
    val isSelected =
        moveGridItemResult != null && moveGridItemResult.movingGridItem.id == gridItem.id

    val currentGridItemSettings = if (gridItem.override) {
        gridItem.gridItemSettings
    } else {
        gridItemSettings
    }

    val currentTextColor = getGridItemTextColor(
        // Grid Item Text Colors
        gridItemTextColor = currentGridItemSettings.textColor,
        gridItemCustomTextColor = currentGridItemSettings.customTextColor,
        // System Text Colors
        systemTextColor = textColor,
        systemCustomTextColor = systemCustomTextColor,
        // Background Color
        backgroundColor = currentGridItemSettings.backgroundColor,
        customBackgroundColor = currentGridItemSettings.customBackgroundColor,
    )

    val hasInteraction = isSelected && isVisibleOverlay

    val sourceBounds = getSourceBounds(
        // Grid Item
        gridItem = gridItem,
        // Dimensions
        cellWidth = cellWidth,
        cellHeight = cellHeight,
        // Offsets
        leftPadding = leftPadding,
        topOffset = topOffset,
    )

    val horizontalAlignment =
        getHorizontalAlignment(currentGridItemSettings.horizontalAlignment)
    val verticalArrangement =
        getVerticalArrangement(currentGridItemSettings.verticalArrangement)
    val horizontalArrangement =
        getHorizontalArrangement(currentGridItemSettings.horizontalArrangement)
    val verticalAlignment =
        getVerticalAlignment(currentGridItemSettings.verticalAlignment)

    // 多行标签最多显示 2 行，标签区域高度固定，图标不随行数移动。
    val maxLines = if (currentGridItemSettings.singleLineLabel) 1 else 2

    LaunchedEffect(
        key1 = drag,
        key2 = hasInteraction,
        key3 = showGridItemMenu,
    ) {
        if (drag == Drag.Dragging &&
            hasInteraction &&
            showGridItemMenu
        ) {
            onDragGridItem()
        }
    }

    when (val data = gridItem.data) {
        is GridItemData.ApplicationInfo -> {
            InteractiveApplicationInfoGridItem(
                // Item Data
                gridItem = gridItem,
                data = data,
                gridItemSettings = currentGridItemSettings,
                // State
                isScrollInProgress = isScrollInProgress,
                hasInteraction = hasInteraction,
                animations = animations,
                hasNotifications = hasNotifications,
                iconPackFilePath = iconPackFilePaths[data.componentName],
                // Appearance
                textColor = currentTextColor,
                iconShape = iconShape,
                maxLines = maxLines,
                isVisibleOverlay = isVisibleOverlay,
                isMultiSelected = isMultiSelected,
                isMultiSelectMode = isMultiSelectMode,
                // Shared Transition
                sharedTransitionScope = sharedTransitionScope,
                sharedElementKey = sharedElementKey,
                sourceBounds = sourceBounds,
                // Layout
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = verticalArrangement,
                horizontalArrangement = horizontalArrangement,
                verticalAlignment = verticalAlignment,
                modifier = modifier,
                // Callbacks
                onOpenSearch = onOpenSearch,
                onLongPressGridItem = onLongPressGridItem,
                onToggleGridItemSelected = onToggleGridItemSelected,
            )
        }

        is GridItemData.Widget -> {
            InteractiveWidgetGridItem(
                // Data
                data = data,
                gridItem = gridItem,
                // Transition
                sharedElementKey = sharedElementKey,
                sharedTransitionScope = sharedTransitionScope,
                // State
                hasInteraction = hasInteraction,
                isScrollInProgress = isScrollInProgress,
                // Appearance
                isVisibleOverlay = isVisibleOverlay,
                animations = animations,
                modifier = modifier,
                // Callback
                onLongPressGridItem = onLongPressGridItem,
            )
        }

        is GridItemData.ShortcutInfo -> {
            InteractiveShortcutInfoGridItem(
                // Data
                data = data,
                gridItem = gridItem,
                gridItemSettings = currentGridItemSettings,
                // State
                hasShortcutHostPermission = hasShortcutHostPermission,
                isScrollInProgress = isScrollInProgress,
                isVisibleOverlay = isVisibleOverlay,
                hasInteraction = hasInteraction,
                animations = animations,
                isMultiSelectMode = isMultiSelectMode,
                // Appearance
                textColor = currentTextColor,
                sourceBounds = sourceBounds,
                // Layout
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = verticalArrangement,
                horizontalArrangement = horizontalArrangement,
                verticalAlignment = verticalAlignment,
                maxLines = maxLines,
                // Animation
                sharedTransitionScope = sharedTransitionScope,
                sharedElementKey = sharedElementKey,
                // Modifier
                modifier = modifier,
                // Callbacks
                onOpenSearch = onOpenSearch,
                onLongPressGridItem = onLongPressGridItem,
            )
        }

        is GridItemData.Folder -> {
            InteractiveFolderGridItem(
                // Item Data
                data = data,
                gridItem = gridItem,
                // Transition
                sharedTransitionScope = sharedTransitionScope,
                sharedElementKey = sharedElementKey,
                // Configuration
                iconPackFilePaths = iconPackFilePaths,
                folderGridItems = folderGridItems,
                previewFolderGridItems = previewFolderGridItems,
                gridItemSettings = currentGridItemSettings,
                // State
                isScrollInProgress = isScrollInProgress,
                isVisibleFolder = isVisibleFolder,
                isVisibleOverlay = isVisibleOverlay,
                isDragging = isDragging,
                hasInteraction = hasInteraction,
                hasShortcutHostPermission = hasShortcutHostPermission,
                animations = animations,
                moveGridItemResult = moveGridItemResult,
                drag = drag,
                lockMovement = lockMovement,
                hasSelectedGridItems = hasSelectedGridItems,
                isMultiSelectMode = isMultiSelectMode,
                // Appearance
                textColor = currentTextColor,
                iconShape = iconShape,
                folderCornerRadius = folderCornerRadius,
                folderBackgroundColor = folderBackgroundColor,
                customFolderBackgroundColor = customFolderBackgroundColor,
                folderBorderColor = folderBorderColor,
                customFolderBorderColor = customFolderBorderColor,
                folderBorderWidth = folderBorderWidth,
                systemTextColor = textColor,
                systemCustomTextColor = systemCustomTextColor,
                maxLines = maxLines,
                // Layout
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = verticalArrangement,
                horizontalArrangement = horizontalArrangement,
                verticalAlignment = verticalAlignment,
                modifier = modifier,
                // Callbacks
                onOpenSearch = onOpenSearch,
                onShowFolderWhenDragging = onShowFolderWhenDragging,
                onResetGrid = onResetGrid,
                onLongPressGridItem = onLongPressGridItem,
                onTapFolderGridItem = onTapFolderGridItem,
            )
        }

        is GridItemData.ShortcutConfig -> {
            InteractiveShortcutConfigGridItem(
                // Grid Item Data
                gridItem = gridItem,
                data = data,
                gridItemSettings = currentGridItemSettings,
                // State Flags
                isScrollInProgress = isScrollInProgress,
                isVisibleOverlay = isVisibleOverlay,
                hasInteraction = hasInteraction,
                animations = animations,
                isMultiSelectMode = isMultiSelectMode,
                // Appearance and Styling
                textColor = currentTextColor,
                maxLines = maxLines,
                // Shared Transition
                sharedTransitionScope = sharedTransitionScope,
                sharedElementKey = sharedElementKey,
                // Layout and Alignment
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = verticalArrangement,
                horizontalArrangement = horizontalArrangement,
                verticalAlignment = verticalAlignment,
                // Modifier
                modifier = modifier,
                // Callbacks
                onOpenSearch = onOpenSearch,
                onLongPressGridItem = onLongPressGridItem,
            )
        }
    }
}

@Composable
private fun InteractiveWidgetGridItem(
    // Data
    data: GridItemData.Widget,
    gridItem: GridItem,
    // Transition
    sharedElementKey: SharedElementKey,
    sharedTransitionScope: SharedTransitionScope,
    // State
    hasInteraction: Boolean,
    isScrollInProgress: Boolean,
    // Appearance
    isVisibleOverlay: Boolean,
    animations: Boolean,
    modifier: Modifier = Modifier,
    // Callback
    onLongPressGridItem: (
        gridItem: GridItem,
        imageBitmap: suspend () -> ImageBitmap,
        intOffset: IntOffset,
        intSize: IntSize,
        sharedElementKey: SharedElementKey,
    ) -> Unit,
) {
    val appWidgetHost = LocalAppWidgetHost.current
    val appWidgetManager = LocalAppWidgetManager.current

    val appWidgetInfo = appWidgetManager.getAppWidgetInfo(data.appWidgetId)

    val graphicsLayer = rememberGraphicsLayer()

    val alpha = if (hasInteraction) 0f else 1f

    var intOffset by remember { mutableStateOf(IntOffset.Zero) }
    var intSize by remember { mutableStateOf(IntSize.Zero) }

    val currentOnLongPressGridItem by rememberUpdatedState(onLongPressGridItem)

    Box(
        modifier = modifier
            .fillMaxSize(),
    ) {
        val commonModifier = Modifier
            .matchParentSize()
            .onGloballyPositioned { currentLayoutCoordinates ->
                intOffset = currentLayoutCoordinates.positionInRoot().round()

                intSize = currentLayoutCoordinates.size
            }
            .gridItemSharedElement(
                // Transition State
                sharedTransitionScope = sharedTransitionScope,
                sharedElementKey = sharedElementKey,
                // Visibility Control
                enabled = animations,
                visible = !isScrollInProgress && !hasInteraction,
            )
            .drawWithContent {
                graphicsLayer.record {
                    this@drawWithContent.drawContent()
                }

                drawLayer(graphicsLayer)
            }
            .alpha(alpha)

        if (appWidgetInfo != null) {
            AndroidView(
                factory = {
                    appWidgetHost.createView(
                        appWidgetId = data.appWidgetId,
                        appWidgetProviderInfo = appWidgetInfo,
                    )
                },
                modifier = commonModifier,
                update = { currentAppWidgetHostView ->
                    if (!isVisibleOverlay) {
                        currentAppWidgetHostView.setOnLongClickListener {
                            currentOnLongPressGridItem(
                                gridItem,
                                { graphicsLayer.toImageBitmap() },
                                intOffset,
                                intSize,
                                sharedElementKey,
                            )

                            true
                        }
                    }
                },
            )
        } else {
            AsyncImage(
                model = data.preview ?: data.icon,
                contentDescription = null,
                modifier = commonModifier.pointerInput(isVisibleOverlay) {
                    detectTapGestures(
                        onLongPress = if (!isVisibleOverlay) {
                            {
                                currentOnLongPressGridItem(
                                    gridItem,
                                    { graphicsLayer.toImageBitmap() },
                                    intOffset,
                                    intSize,
                                    sharedElementKey,
                                )
                            }
                        } else {
                            null
                        },
                    )
                },
            )
        }
    }
}

private fun getSourceBounds(
    // Grid Item
    gridItem: GridItem,
    // Dimensions
    cellWidth: Int,
    cellHeight: Int,
    // Offsets
    leftPadding: Int,
    topOffset: Int,
): Rect {
    val x = gridItem.startColumn * cellWidth
    val y = gridItem.startRow * cellHeight

    val width = gridItem.columnSpan * cellWidth
    val height = gridItem.rowSpan * cellHeight

    val left = x + leftPadding
    val top = y + topOffset

    return Rect(
        left,
        top,
        left + width,
        top + height,
    )
}
