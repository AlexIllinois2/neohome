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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.addLastModifiedToFileCacheKey
import com.github.AlexIllinois2.neohome.designsystem.icon.EblanLauncherIcons
import com.github.AlexIllinois2.neohome.domain.model.application.EblanApplicationInfo
import com.github.AlexIllinois2.neohome.feature.home.R
import com.github.AlexIllinois2.neohome.common.R as commonR

/** 桌面常驻搜索栏占用的高度。 */
internal val HomeSearchBarHeight = 48.dp

/** 无抽屉桌面常驻的搜索栏：透明、仅描边，颜色随壁纸变化。 */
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
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            shape = RoundedCornerShape(percent = 50),
            color = Color.Transparent,
            border = BorderStroke(1.dp, color.copy(alpha = 0.8f)),
            onClick = onClick,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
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
}

/** 无抽屉桌面的搜索兜底：查找、启动未在桌面上的应用，并可恢复到桌面或取消隐藏。 */
@Composable
internal fun SearchScreen(
    eblanApplicationInfos: List<EblanApplicationInfo>,
    homeComponentNames: Set<String>,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit,
    onOpenEblanApplicationInfo: (EblanApplicationInfo) -> Unit,
    onAddEblanApplicationInfoToHomeScreen: (EblanApplicationInfo) -> Unit,
    onUnhideEblanApplicationInfo: (EblanApplicationInfo) -> Unit,
) {
    BackHandler(onBack = onDismiss)

    var query by remember { mutableStateOf("") }

    var showHiddenApplications by remember { mutableStateOf(false) }

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val filteredEblanApplicationInfos = remember(
        query,
        showHiddenApplications,
        eblanApplicationInfos,
    ) {
        eblanApplicationInfos
            .filter { currentEblanApplicationInfo ->
                currentEblanApplicationInfo.serialNumber == 0L
            }
            .filter { currentEblanApplicationInfo ->
                showHiddenApplications || !currentEblanApplicationInfo.isHidden
            }
            .filter { currentEblanApplicationInfo ->
                val label = currentEblanApplicationInfo.customLabel ?: currentEblanApplicationInfo.label

                query.isBlank() || label.contains(query, ignoreCase = true)
            }
            .sortedWith(
                compareBy(String.CASE_INSENSITIVE_ORDER) { currentEblanApplicationInfo ->
                    currentEblanApplicationInfo.customLabel ?: currentEblanApplicationInfo.label
                },
            )
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextField(
                    value = query,
                    onValueChange = { currentQuery ->
                        query = currentQuery
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    singleLine = true,
                    placeholder = {
                        Text(text = stringResource(commonR.string.search_applications))
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = EblanLauncherIcons.Search,
                            contentDescription = null,
                        )
                    },
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = {
                                    query = ""
                                },
                            ) {
                                Icon(
                                    imageVector = EblanLauncherIcons.Close,
                                    contentDescription = null,
                                )
                            }
                        }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {}),
                )

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = EblanLauncherIcons.Close,
                        contentDescription = stringResource(commonR.string.cancel),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = {
                        showHiddenApplications = !showHiddenApplications
                    },
                ) {
                    Text(
                        text = if (showHiddenApplications) {
                            stringResource(R.string.hide_hidden_applications)
                        } else {
                            stringResource(R.string.show_hidden_applications)
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            HorizontalDivider()

            if (filteredEblanApplicationInfos.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(commonR.string.search_applications),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(
                        items = filteredEblanApplicationInfos,
                        key = { currentEblanApplicationInfo ->
                            currentEblanApplicationInfo.serialNumber to currentEblanApplicationInfo.componentName
                        },
                    ) { currentEblanApplicationInfo ->
                        EblanApplicationInfoRow(
                            eblanApplicationInfo = currentEblanApplicationInfo,
                            isOnHome = currentEblanApplicationInfo.componentName in homeComponentNames,
                            onClick = {
                                onOpenEblanApplicationInfo(currentEblanApplicationInfo)
                            },
                            onAddToHomeScreen = {
                                onAddEblanApplicationInfoToHomeScreen(currentEblanApplicationInfo)
                            },
                            onUnhide = {
                                onUnhideEblanApplicationInfo(currentEblanApplicationInfo)
                            },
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
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (eblanApplicationInfo.isHidden) {
                Text(
                    text = stringResource(R.string.hidden),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (eblanApplicationInfo.isHidden) {
            TextButton(onClick = onUnhide) {
                Text(text = stringResource(R.string.unhide))
            }
        } else if (!isOnHome) {
            IconButton(onClick = onAddToHomeScreen) {
                Icon(
                    imageVector = EblanLauncherIcons.Add,
                    contentDescription = stringResource(R.string.add_to_home_screen),
                )
            }
        }
    }
}
