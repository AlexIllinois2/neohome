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
package com.github.AlexIllinois2.neohome.data.repository.mapper

import com.github.AlexIllinois2.neohome.data.room.entity.FolderGridItemEntity
import com.github.AlexIllinois2.neohome.data.room.entity.FolderGridItemWrapperEntity
import com.github.AlexIllinois2.neohome.domain.model.grid.FolderGridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.FolderGridItemWrapper
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemData

internal fun FolderGridItemWrapperEntity.asFolderGridItemWrapper(): FolderGridItemWrapper = FolderGridItemWrapper(
    folderGridItem = folderGridItemEntity.asModel(),
    applicationInfoGridItems = applicationInfoGridItemEntities.map { currentApplicationInfoGridItemEntity ->
        currentApplicationInfoGridItemEntity.asModel()
    },
    shortcutInfoGridItems = shortcutInfoGridItemEntities.map { currentShortcutInfoGridItemEntity ->
        currentShortcutInfoGridItemEntity.asModel()
    },
    shortcutConfigGridItems = shortcutConfigGridItemEntities.map { currentShortcutConfigGridItemEntity ->
        currentShortcutConfigGridItemEntity.asModel()
    },
    folderGridItems = folderGridItemEntities.map { currentFolderGridItemEntity ->
        currentFolderGridItemEntity.asModel()
    },
)

internal fun FolderGridItemEntity.asModel(): FolderGridItem = FolderGridItem(
    id = id,
    page = page,
    startColumn = startColumn,
    startRow = startRow,
    columnSpan = columnSpan,
    rowSpan = rowSpan,
    associate = associate,
    label = label,
    override = override,
    icon = icon,
    gridItemSettings = gridItemSettings,
    doubleTap = doubleTap,
    swipeUp = swipeUp,
    swipeDown = swipeDown,
    index = index,
    folderId = folderId,
)

internal fun FolderGridItem.asEntity(): FolderGridItemEntity = FolderGridItemEntity(
    id = id,
    page = page,
    startColumn = startColumn,
    startRow = startRow,
    columnSpan = columnSpan,
    rowSpan = rowSpan,
    associate = associate,
    label = label,
    override = override,
    icon = icon,
    gridItemSettings = gridItemSettings,
    doubleTap = doubleTap,
    swipeUp = swipeUp,
    swipeDown = swipeDown,
    index = index,
    folderId = folderId,
)

internal fun GridItem.asFolderGridItem(data: GridItemData.Folder): FolderGridItem = FolderGridItem(
    id = id,
    page = page,
    startColumn = startColumn,
    startRow = startRow,
    columnSpan = columnSpan,
    rowSpan = rowSpan,
    associate = associate,
    label = data.label,
    override = override,
    icon = data.icon,
    gridItemSettings = gridItemSettings,
    doubleTap = doubleTap,
    swipeUp = swipeUp,
    swipeDown = swipeDown,
    index = data.index,
    folderId = data.folderId,
)

internal fun FolderGridItem.asGridItem(): GridItem = GridItem(
    id = id,
    page = page,
    startColumn = startColumn,
    startRow = startRow,
    columnSpan = columnSpan,
    rowSpan = rowSpan,
    associate = associate,
    override = override,
    gridItemSettings = gridItemSettings,
    doubleTap = doubleTap,
    swipeUp = swipeUp,
    swipeDown = swipeDown,
    data = GridItemData.Folder(
        label = label,
        icon = icon,
        index = index,
        folderId = folderId,
    ),
)
