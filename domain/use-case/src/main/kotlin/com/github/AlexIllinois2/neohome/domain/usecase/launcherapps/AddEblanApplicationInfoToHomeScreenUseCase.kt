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
package com.github.AlexIllinois2.neohome.domain.usecase.launcherapps

import com.github.AlexIllinois2.neohome.domain.common.Dispatcher
import com.github.AlexIllinois2.neohome.domain.common.EblanDispatchers
import com.github.AlexIllinois2.neohome.domain.model.application.EblanApplicationInfo
import com.github.AlexIllinois2.neohome.domain.model.grid.ApplicationInfoGridItem
import com.github.AlexIllinois2.neohome.domain.model.grid.Associate
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItemData
import com.github.AlexIllinois2.neohome.domain.repository.ApplicationInfoGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.FolderGridItemRepository
import com.github.AlexIllinois2.neohome.domain.repository.GridRepository
import com.github.AlexIllinois2.neohome.domain.repository.UserDataRepository
import com.github.AlexIllinois2.neohome.domain.usecase.util.isTopLevel
import com.github.AlexIllinois2.neohome.domain.usecase.util.toGridItems
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** 将应用添加回桌面，并清除“已从桌面移除”的记录。 */
class AddEblanApplicationInfoToHomeScreenUseCase @Inject constructor(
    private val userDataRepository: UserDataRepository,
    private val gridRepository: GridRepository,
    private val applicationInfoGridItemRepository: ApplicationInfoGridItemRepository,
    private val folderGridItemRepository: FolderGridItemRepository,
    @param:Dispatcher(EblanDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
) {
    suspend operator fun invoke(eblanApplicationInfo: EblanApplicationInfo) = withContext(defaultDispatcher) {
        val userData = userDataRepository.userDataFlow.first()

        val homeSettings = userData.homeSettings

        val allGridItems = gridRepository.getGridItems().toGridItems()

        val isAlreadyOnHome = allGridItems.any { currentGridItem ->
            currentGridItem.isTopLevel() &&
                (currentGridItem.data as? GridItemData.ApplicationInfo)?.componentName == eblanApplicationInfo.componentName
        }

        val newApplicationInfoGridItems = mutableListOf<ApplicationInfoGridItem>()

        var pageCount = homeSettings.pageCount

        if (!isAlreadyOnHome) {
            val gridItems = allGridItems
                .filter { currentGridItem ->
                    currentGridItem.isTopLevel() && currentGridItem.associate == Associate.Grid
                }
                .toMutableList()

            pageCount = addNewApplicationToHomeScreen(
                gridItems = gridItems,
                componentName = eblanApplicationInfo.componentName,
                packageName = eblanApplicationInfo.packageName,
                icon = eblanApplicationInfo.icon,
                label = eblanApplicationInfo.label,
                initialPage = homeSettings.initialPage,
                gridItemSettings = homeSettings.gridItemSettings,
                pageCount = pageCount,
                columns = homeSettings.columns,
                rows = homeSettings.rows,
                applicationInfoGridItems = newApplicationInfoGridItems,
                folderGridItemRepository = folderGridItemRepository,
                maxFolderColumns = userData.folderSettings.maxFolderColumns,
                maxFolderRows = userData.folderSettings.maxFolderRows,
            )

            applicationInfoGridItemRepository.insertApplicationInfoGridItems(newApplicationInfoGridItems)
        }

        userDataRepository.updateHomeSettings(
            homeSettings.copy(
                pageCount = pageCount,
                removedFromHomeComponentNames = homeSettings.removedFromHomeComponentNames - eblanApplicationInfo.componentName,
            ),
        )
    }
}
