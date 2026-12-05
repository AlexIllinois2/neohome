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
package com.github.AlexIllinois2.neohome.feature.home.screen.search

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.addLastModifiedToFileCacheKey
import com.github.AlexIllinois2.neohome.designsystem.icon.EblanLauncherIcons
import com.github.AlexIllinois2.neohome.domain.model.application.EblanApplicationInfo
import com.github.AlexIllinois2.neohome.feature.home.R
import com.github.AlexIllinois2.neohome.common.R as commonR

/** 桌面常驻搜索栏占用的高度。 */
internal val HomeSearchBarHeight = 48.dp

/** 搜索页前景色：固定白色，深浅壁纸都能看清。 */
private val SearchFg = Color.White
private val SearchFgSubtle = Color.White.copy(alpha = 0.65f)
private val SearchFgHint = Color.White.copy(alpha = 0.45f)

/** 毛玻璃半透明底色：深色用白 tint，浅色用黑 tint。 */
@Composable
private fun translucentGlassColor(alpha: Float = 0.16f): Color {
    val isDark = isSystemInDarkTheme()
    return if (isDark) {
        Color.White.copy(alpha = alpha)
    } else {
        Color.Black.copy(alpha = alpha)
    }
}

/** 桌面常驻搜索栏：透明底色 + 描边，颜色随壁纸变化。 */
@Composable
internal fun HomeSearchBar(
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(HomeSearchBarHeight),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(Color.Transparent)
                .border(
                    BorderStroke(1.dp, color.copy(alpha = 0.7f)),
                    RoundedCornerShape(percent = 50),
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Icon(
                imageVector = EblanLauncherIcons.Search,
                contentDescription = null,
                tint = color,
            )
        }
    }
}

/** 搜索页：透明背景 + 全局层毛玻璃，文字/icon 固定白色。 */
@Composable
internal fun SearchScreen(
    eblanApplicationInfos: List<EblanApplicationInfo>,
    homeComponentNames: Set<String>,
    progress: Animatable<Float, *>,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onOpenEblanApplicationInfo: (EblanApplicationInfo) -> Unit,
    onAddEblanApplicationInfoToHomeScreen: (EblanApplicationInfo) -> Unit,
    onUnhideEblanApplicationInfo: (EblanApplicationInfo) -> Unit,
) {
    BackHandler(enabled = progress.value > 0.5f, onBack = onDismiss)

    var query by remember { mutableStateOf("") }

    var showHiddenApplications by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(progress.value) {
        if (progress.value >= 1f) {
            focusRequester.requestFocus()
        }
    }

    val filteredEblanApplicationInfos = remember(
        query,
        showHiddenApplications,
        eblanApplicationInfos,
    ) {
        eblanApplicationInfos
            .filter { it.serialNumber == 0L }
            .filter { showHiddenApplications || !it.isHidden }
            .filter {
                val label = it.customLabel ?: it.label
                query.isBlank() || label.contains(query, ignoreCase = true)
            }
            .sortedWith(
                compareBy(String.CASE_INSENSITIVE_ORDER) { it.customLabel ?: it.label },
            )
    }

    val containerColor = translucentGlassColor()
    val dividerColor = translucentGlassColor(alpha = 0.32f)

    val textFieldColors = TextFieldDefaults.colors(
        focusedContainerColor = containerColor,
        unfocusedContainerColor = containerColor,
        disabledContainerColor = containerColor,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        disabledIndicatorColor = Color.Transparent,
        focusedTextColor = SearchFg,
        unfocusedTextColor = SearchFg,
        cursorColor = SearchFg,
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = progress.value },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // --- 搜索框 + 关闭按钮 ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    colors = textFieldColors,
                    placeholder = {
                        Text(
                            text = stringResource(commonR.string.search_applications),
                            color = SearchFgHint,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = EblanLauncherIcons.Search,
                            contentDescription = null,
                            tint = SearchFgSubtle,
                        )
                    },
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = EblanLauncherIcons.Close,
                                    contentDescription = null,
                                    tint = SearchFgSubtle,
                                )
                            }
                        }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {}),
                )

                Box(
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .shadow(elevation = 2.dp, shape = RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(containerColor),
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = EblanLauncherIcons.Close,
                            contentDescription = stringResource(commonR.string.cancel),
                            tint = SearchFg,
                        )
                    }
                }
            }

            // --- 显示/隐藏隐藏应用 ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                Box(
                    modifier = Modifier
                        .shadow(elevation = 2.dp, shape = RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(containerColor),
                ) {
                    TextButton(onClick = { showHiddenApplications = !showHiddenApplications }) {
                        Text(
                            text = if (showHiddenApplications) {
                                stringResource(R.string.hide_hidden_applications)
                            } else {
                                stringResource(R.string.show_hidden_applications)
                            },
                            color = SearchFg,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(0.5.dp)
                    .background(dividerColor),
            )

            // --- 列表 ---
            if (filteredEblanApplicationInfos.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(commonR.string.search_applications),
                        color = SearchFgHint,
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(
                        items = filteredEblanApplicationInfos,
                        key = { it.serialNumber to it.componentName },
                    ) { currentEblanApplicationInfo ->
                        EblanApplicationInfoRow(
                            eblanApplicationInfo = currentEblanApplicationInfo,
                            isOnHome = currentEblanApplicationInfo.componentName in homeComponentNames,
                            containerColor = containerColor,
                            onClick = { onOpenEblanApplicationInfo(currentEblanApplicationInfo) },
                            onAddToHomeScreen = {
                                onAddEblanApplicationInfoToHomeScreen(currentEblanApplicationInfo)
                            },
                            onUnhide = { onUnhideEblanApplicationInfo(currentEblanApplicationInfo) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EblanApplicationInfoRow(
    eblanApplicationInfo: EblanApplicationInfo,
    isOnHome: Boolean,
    containerColor: Color,
    onClick: () -> Unit,
    onAddToHomeScreen: () -> Unit,
    onUnhide: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(eblanApplicationInfo.icon)
                .addLastModifiedToFileCacheKey(true)
                .build(),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = eblanApplicationInfo.customLabel ?: eblanApplicationInfo.label,
                color = SearchFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (eblanApplicationInfo.isHidden) {
                Text(
                    text = stringResource(R.string.hidden),
                    color = SearchFgSubtle,
                    fontSize = 12.sp,
                )
            }
        }

        if (eblanApplicationInfo.isHidden) {
            Box(
                modifier = Modifier
                    .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(containerColor),
            ) {
                TextButton(onClick = onUnhide) {
                    Text(text = stringResource(R.string.unhide), color = SearchFg)
                }
            }
        } else if (!isOnHome) {
            Box(
                modifier = Modifier
                    .shadow(elevation = 2.dp, shape = RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(containerColor),
            ) {
                IconButton(onClick = onAddToHomeScreen) {
                    Icon(
                        imageVector = EblanLauncherIcons.Add,
                        contentDescription = stringResource(R.string.add_to_home_screen),
                        tint = SearchFg,
                    )
                }
            }
        }
    }
}
