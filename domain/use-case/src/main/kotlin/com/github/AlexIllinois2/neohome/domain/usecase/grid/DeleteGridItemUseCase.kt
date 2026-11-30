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
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemData
import com.github.AlexIllinois2.neohome.domain.platform.AppWidgetHostWrapper
import com.github.AlexIllinois2.neohome.domain.platform.LauncherAppsWrapper
import com.github.AlexIllinois2.neohome.domain.repository.FolderGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.GridRepository
import com.github.AlexIllinois2.neohome.domain.repository.UserDataRepository
import com.github.AlexIllinois2.neohome.domain.usecase.folder.CleanupFolderGridItemsUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.folder.asPreviewFolders
import com.github.AlexIllinois2.neohome.domain.usecase.page.CompactEmptyPagesUseCase
import com.github.AlexIllinois2.neohome.domain.usecase.util.deleteGridItemData
import com.github.AlexIllinois2.neohome.domain.usecase.util.toGridItems
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Removes a grid item and releases any associated system resources. */
class DeleteGridItemUseCase @Inject constructor(
    private val userDataRepository: UserDataRepository,
    private val gridRepository: GridRepository,
    private val appWidgetHostWrapper: AppWidgetHostWrapper,
    private val launcherAppsWrapper: LauncherAppsWrapper,
    private val folderGridItemRepository: FolderGridItemRepository,
    private val cleanupFolderGridItemsUseCase: CleanupFolderGridItemsUseCase,
    private val compactEmptyPagesUseCase: CompactEmptyPagesUseCase,
    @param:Dispatcher(EblanDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
) {
    /**
     * Deletes the item's persisted grid record and then releases its nested external resources.
     *
     * Folder contents are snapshotted and deleted within the transaction before releasing widget
     * IDs and pinned shortcuts, so a failed or cancelled transaction cannot leave grid items
     * referencing released resources; if persistence succeeds and subsequent cleanup fails,
     * unreleased widget IDs or shortcuts may temporarily leak.
     *
     * @param gridItem The item to delete.
     */
    suspend operator fun invoke(gridItem: GridItem) = withContext(defaultDispatcher) {
        val folderSettings = if (gridItem.data is GridItemData.Folder) {
            userDataRepository.userDataFlow.first().folderSettings
        } else {
            null
        }

        val previewFolderGridItems = gridRepository.withTransaction {
            val previewFolders = if (folderSettings != null) {
                folderGridItemRepository.getFolderGridItemWrappers()
                    .asPreviewFolders(
                        maxFolderColumns = folderSettings.maxFolderColumns,
                        maxFolderRows = folderSettings.maxFolderRows,
                    )
            } else {
                emptyMap()
            }

            gridRepository.deleteGridItem(gridItem)

            cleanupFolderGridItemsUseCase()

            previewFolders
        }

        markAsRemovedFromHomeIfNeeded(gridItem)

        // Records are already committed above; run external cleanup non-cancellably,
        // accepting temporarily leaked resources if cleanup still fails.
        withContext(NonCancellable) {
            deleteGridItemData(
                gridItem = gridItem,
                folderPopupGridItems = previewFolderGridItems,
                appWidgetHostWrapper = appWidgetHostWrapper,
                launcherAppsWrapper = launcherAppsWrapper,
            )
        }

        // 图标删除后可能产生空页，折叠掉避免残留空白桌面。
        compactEmptyPagesUseCase(gridItem.associate)
    }

    /**
     * 用户从桌面移除应用图标时记录该组件，避免同步时被自动补回。
     *
     * 卸载会清除这条记录；重新安装后按新应用重新出现，与国产桌面行为一致。
     */
    private suspend fun markAsRemovedFromHomeIfNeeded(gridItem: GridItem) {
        val applicationInfo = gridItem.data as? GridItemData.ApplicationInfo ?: return

        val isStillOnHome = gridRepository.getGridItems().toGridItems().any { currentGridItem ->
            (currentGridItem.data as? GridItemData.ApplicationInfo)?.componentName == applicationInfo.componentName
        }

        if (isStillOnHome) return

        val homeSettings = userDataRepository.userDataFlow.first().homeSettings

        userDataRepository.updateHomeSettings(
            homeSettings.copy(
                removedFromHomeComponentNames = homeSettings.removedFromHomeComponentNames + applicationInfo.componentName,
            ),
        )
    }
}
