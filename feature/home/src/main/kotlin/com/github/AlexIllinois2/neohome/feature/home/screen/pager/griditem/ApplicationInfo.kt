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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest.Builder
import coil3.request.addLastModifiedToFileCacheKey
import coil3.size.Size
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemData
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.EblanActionType
import com.github.AlexIllinois2.neohome.domain.model.userdata.IconShape
import com.github.AlexIllinois2.neohome.feature.home.component.GridItemLayoutType
import com.github.AlexIllinois2.neohome.feature.home.component.gridItemLabelHeight
import com.github.AlexIllinois2.neohome.feature.home.component.gridItemSharedElement
import com.github.AlexIllinois2.neohome.feature.home.component.swipeGestures
import com.github.AlexIllinois2.neohome.feature.home.model.SharedElementKey
import com.github.AlexIllinois2.neohome.feature.home.util.getGridItemBackgroundColor
import com.github.AlexIllinois2.neohome.feature.home.util.getGridItemIconPath
import com.github.AlexIllinois2.neohome.feature.home.util.getGridItemLabel
import com.github.AlexIllinois2.neohome.feature.home.util.handleEblanAction
import com.github.AlexIllinois2.neohome.ui.local.LocalLauncherApps
import com.github.AlexIllinois2.neohome.ui.local.LocalStatusBarManager
import com.github.AlexIllinois2.neohome.ui.settings.produceIsNotificationAccessGrantedState

@Composable
internal fun InteractiveApplicationInfoGridItem(
    // Item Data
    gridItem: GridItem,
    data: GridItemData.ApplicationInfo,
    gridItemSettings: GridItemSettings,
    // State
    isScrollInProgress: Boolean,
    hasInteraction: Boolean,
    animations: Boolean,
    hasNotifications: Boolean,
    iconPackFilePath: String?,
    // Appearance
    textColor: Color,
    iconShape: IconShape,
    maxLines: Int,
    isVisibleOverlay: Boolean,
    isMultiSelected: Boolean,
    isMultiSelectMode: Boolean,
    // Shared Transition
    sharedTransitionScope: SharedTransitionScope,
    sharedElementKey: SharedElementKey,
    sourceBounds: Rect,
    // Layout
    horizontalAlignment: Alignment.Horizontal,
    verticalArrangement: Arrangement.Vertical,
    horizontalArrangement: Arrangement.Horizontal,
    verticalAlignment: Alignment.Vertical,
    modifier: Modifier = Modifier,
    // Callbacks
    onOpenSearch: () -> Unit,
    onLongPressGridItem: (
        gridItem: GridItem,
        imageBitmap: suspend () -> ImageBitmap,
        intOffset: IntOffset,
        intSize: IntSize,
        sharedElementKey: SharedElementKey,
    ) -> Unit,
    onToggleGridItemSelected: (String) -> Unit,
) {
    val androidLauncherAppsWrapper = LocalLauncherApps.current
    val androidStatusBarManagerWrapper = LocalStatusBarManager.current
    val context = LocalContext.current

    var intOffset by remember { mutableStateOf(IntOffset.Zero) }
    var intSize by remember { mutableStateOf(IntSize.Zero) }

    val graphicsLayer = rememberGraphicsLayer()

    val alpha = if (hasInteraction) 0f else 1f

    val currentOnOpenSearch by rememberUpdatedState(onOpenSearch)
    val currentOnLongPressGridItem by rememberUpdatedState(onLongPressGridItem)
    val currentIsMultiSelectMode by rememberUpdatedState(isMultiSelectMode)
    val currentOnToggleGridItemSelected by rememberUpdatedState(onToggleGridItemSelected)

    val iconPath = getGridItemIconPath(
        data = data,
        iconPackFilePath = iconPackFilePath,
    )
    val label = getGridItemLabel(data).toString()

    val isNotificationAccessGranted by produceIsNotificationAccessGrantedState()

    val itemModifier = modifier
        .fillMaxSize()
        .padding(gridItemSettings.padding.dp)
        .then(
            // 多选点选后的高亮边框，跟随图标的圆角设置。
            if (isMultiSelected) {
                Modifier.border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(gridItemSettings.cornerRadius.dp),
                )
            } else {
                Modifier
            },
        )
        .background(
            color = getGridItemBackgroundColor(
                backgroundColor = gridItemSettings.backgroundColor,
                customBackgroundColor = gridItemSettings.customBackgroundColor,
            ),
            shape = RoundedCornerShape(gridItemSettings.cornerRadius.dp),
        )
        .run {
            if (!isVisibleOverlay) {
                pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = if (gridItem.doubleTap.eblanActionType != EblanActionType.None) {
                            {
                                // 多选模式下双击不触发动作，只保留点选。
                                if (!currentIsMultiSelectMode) {
                                    handleEblanAction(
                                        // Context and Action
                                        context = context,
                                        eblanAction = gridItem.doubleTap,
                                        // System Wrappers
                                        launcherApps = androidLauncherAppsWrapper,
                                        statusBarManagerWrapper = androidStatusBarManagerWrapper,
                                        // Callbacks
                                        onOpenSearch = currentOnOpenSearch,
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        onLongPress = {
                            currentOnLongPressGridItem(
                                gridItem,
                                { graphicsLayer.toImageBitmap() },
                                intOffset,
                                intSize,
                                sharedElementKey,
                            )
                        },
                        onTap = {
                            // 多选模式下点按图标切换选中状态，不打开应用。
                            if (currentIsMultiSelectMode) {
                                currentOnToggleGridItemSelected(gridItem.id)
                            } else {
                                androidLauncherAppsWrapper.startMainActivity(
                                    serialNumber = data.serialNumber,
                                    componentName = data.componentName,
                                    sourceBounds = sourceBounds,
                                )
                            }
                        },
                    )
                }
            } else {
                this
            }
        }
        .swipeGestures(
            // Gestures
            swipeDown = gridItem.swipeDown,
            swipeUp = gridItem.swipeUp,
            // Actions
            onOpenSearch = onOpenSearch,
        )

    val iconModifier = Modifier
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

    val iconContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(gridItemSettings.iconSize.dp)
                .padding(gridItemSettings.iconPadding.dp)
                .alpha(alpha),
        ) {
            AsyncImage(
                model = Builder(context)
                    .data(iconPath)
                    .addLastModifiedToFileCacheKey(true)
                    .size(Size.ORIGINAL)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .matchParentSize()
                    .clip(IconShapeShape(iconShape))
                    .then(iconModifier),
            )

            if (isNotificationAccessGranted && hasNotifications) {
                Box(
                    modifier = Modifier
                        .size(gridItemSettings.iconSize.dp * 0.3f)
                        .align(Alignment.TopEnd)
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape,
                        ),
                )
            }
        }
    }

    val labelContent: @Composable () -> Unit = {
        Text(
            modifier = Modifier
                .padding(gridItemSettings.textPadding.dp)
                .gridItemLabelHeight(
                    maxLines = maxLines,
                    textSize = gridItemSettings.textSize,
                )
                .alpha(alpha),
            text = label,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = maxLines,
            fontSize = gridItemSettings.textSize.sp,
            lineHeight = (gridItemSettings.textSize * 1.2f).sp,
            overflow = TextOverflow.Ellipsis,
        )
    }

    val labelOnlyContent: @Composable () -> Unit = {
        Text(
            modifier = Modifier
                .padding(gridItemSettings.textPadding.dp)
                .gridItemLabelHeight(
                    maxLines = maxLines,
                    textSize = gridItemSettings.textSize,
                )
                .then(iconModifier)
                .alpha(alpha),
            text = label,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = maxLines,
            fontSize = gridItemSettings.textSize.sp,
            lineHeight = (gridItemSettings.textSize * 1.2f).sp,
            overflow = TextOverflow.Ellipsis,
        )
    }

    Box(modifier = itemModifier) {
        GridItemLayoutType(
            // Layout and Modifier
            layoutType = gridItemSettings.layoutType,
            modifier = Modifier.fillMaxSize(),
            // Alignment and Arrangement
            horizontalAlignment = horizontalAlignment,
            verticalAlignment = verticalAlignment,
            horizontalArrangement = horizontalArrangement,
            verticalArrangement = verticalArrangement,
            // Content
            iconContent = iconContent,
            labelContent = labelContent,
            labelOnlyContent = labelOnlyContent,
        )

        if (isMultiSelectMode) {
            // 多选模式：右上角叠加选择框，选中为实心勾选，未选中为空心圆圈。
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(gridItemSettings.iconSize.dp * 0.3f)
                    .then(
                        if (isMultiSelected) {
                            val checkColor = MaterialTheme.colorScheme.onPrimary

                            Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape,
                                )
                                .drawBehind {
                                    val strokeWidth = size.minDimension * 0.16f

                                    val checkPath = Path().apply {
                                        moveTo(size.width * 0.26f, size.height * 0.54f)
                                        lineTo(size.width * 0.44f, size.height * 0.72f)
                                        lineTo(size.width * 0.76f, size.height * 0.32f)
                                    }

                                    drawPath(
                                        path = checkPath,
                                        color = checkColor,
                                        style = Stroke(
                                            width = strokeWidth,
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round,
                                        ),
                                    )
                                }
                        } else {
                            Modifier.border(
                                width = 2.dp,
                                color = textColor.copy(alpha = 0.85f),
                                shape = CircleShape,
                            )
                        },
                    ),
            )
        }
    }
}
