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
package com.github.AlexIllinois2.neohome.domain.usecase.home

import com.github.AlexIllinois2.neohome.domain.common.Dispatcher
import com.github.AlexIllinois2.neohome.domain.common.EblanDispatchers
import com.github.AlexIllinois2.neohome.domain.grid.isGridItemSpanWithinBounds
import com.github.AlexIllinois2.neohome.domain.model.grid.Associate
import com.github.AlexIllinois2.neohome.domain.model.userdata.HomeData
import com.github.AlexIllinois2.neohome.domain.platform.FileManager
import com.github.AlexIllinois2.neohome.domain.platform.IconKeyGenerator
import com.github.AlexIllinois2.neohome.domain.platform.LauncherAppsWrapper
import com.github.AlexIllinois2.neohome.domain.platform.PackageManagerWrapper
import com.github.AlexIllinois2.neohome.domain.repository.EblanApplicationInfoRepository
import com.github.AlexIllinois2.neohome.domain.repository.GridRepository
import com.github.AlexIllinois2.neohome.domain.repository.UserDataRepository
import com.github.AlexIllinois2.neohome.domain.usecase.folder.asPreviewFolders
import com.github.AlexIllinois2.neohome.domain.usecase.util.getIconPackFilePaths
import com.github.AlexIllinois2.neohome.domain.usecase.util.isTopLevel
import com.github.AlexIllinois2.neohome.domain.usecase.util.toGridItems
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/** Combines home settings and grid contents into one snapshot for the home screen. */
class GetHomeDataUseCase @Inject constructor(
    private val userDataRepository: UserDataRepository,
    private val launcherAppsWrapper: LauncherAppsWrapper,
    private val packageManagerWrapper: PackageManagerWrapper,
    private val gridRepository: GridRepository,
    private val eblanApplicationInfoRepository: EblanApplicationInfoRepository,
    private val fileManager: FileManager,
    private val iconKeyGenerator: IconKeyGenerator,
    @param:Dispatcher(EblanDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) {
    /**
     * Emits top-level grid items, their folder previews, permissions, and icon-pack paths.
     *
     * Invalidly positioned items are omitted from the page groups but remain in the full item list.
     *
     * @return A flow of home-screen data that updates with settings and grid changes.
     */
    operator fun invoke(): Flow<HomeData> = combine(
        userDataRepository.userDataFlow,
        gridRepository.gridItemsFlow,
        eblanApplicationInfoRepository.eblanApplicationInfosFlow,
    ) { userData, gridItems, eblanApplicationInfos ->
        val currentGridItems = gridItems.toGridItems().filter { currentGridItem ->
            currentGridItem.isTopLevel()
        }

        val gridItemsByPage = currentGridItems.filter { currentGridItem ->
            isGridItemSpanWithinBounds(
                gridItem = currentGridItem,
                columns = userData.homeSettings.columns,
                rows = userData.homeSettings.rows,
            ) && currentGridItem.associate == Associate.Grid
        }.groupBy { currentGridItem ->
            currentGridItem.page
        }

        val dockGridItemsByPage = currentGridItems.filter { currentGridItem ->
            isGridItemSpanWithinBounds(
                gridItem = currentGridItem,
                columns = userData.homeSettings.dockColumns,
                rows = userData.homeSettings.dockRows,
            ) && currentGridItem.associate == Associate.Dock
        }.groupBy { currentGridItem ->
            currentGridItem.page
        }

        val folderPopups = gridItems.asPreviewFolders(
            maxFolderColumns = userData.folderSettings.maxFolderColumns,
            maxFolderRows = userData.folderSettings.maxFolderRows,
        )

        val iconPackFilePaths = getIconPackFilePaths(
            iconPackPackageName = userData.generalSettings.iconPackPackageName,
            componentNames = gridItems.applicationInfoGridItems.map { currentApplicationInfoGridItem ->
                currentApplicationInfoGridItem.componentName
            },
            fileManager = fileManager,
            iconKeyGenerator = iconKeyGenerator,
        )

        HomeData(
            userData = userData,
            eblanApplicationInfos = eblanApplicationInfos,
            gridItems = currentGridItems,
            gridItemsByPage = gridItemsByPage,
            dockGridItemsByPage = dockGridItemsByPage,
            folderPopups = folderPopups,
            hasShortcutHostPermission = launcherAppsWrapper.hasShortcutHostPermission,
            hasSystemFeatureAppWidgets = packageManagerWrapper.hasSystemFeatureAppWidgets,
            iconPackFilePaths = iconPackFilePaths,
        )
    }.flowOn(ioDispatcher)
}
