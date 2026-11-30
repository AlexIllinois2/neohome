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
package com.github.AlexIllinois2.neohome.domain.usecase.page

import com.github.AlexIllinois2.neohome.domain.common.Dispatcher
import com.github.AlexIllinois2.neohome.domain.common.EblanDispatchers
import com.github.AlexIllinois2.neohome.domain.model.grid.Associate
import com.github.AlexIllinois2.neohome.domain.repository.GridRepository
import com.github.AlexIllinois2.neohome.domain.repository.UserDataRepository
import com.github.AlexIllinois2.neohome.domain.usecase.util.isTopLevel
import com.github.AlexIllinois2.neohome.domain.usecase.util.toGridItems
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** 桌面上不应残留空白页：移除空页并把后续页前移，至少保留一页。 */
class CompactEmptyPagesUseCase @Inject constructor(
    private val gridRepository: GridRepository,
    private val userDataRepository: UserDataRepository,
    @param:Dispatcher(EblanDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
) {
    /**
     * 移除 [associate] 中没有顶层图标的页，剩余页按顺序前移，并同步页数与初始页。
     */
    suspend operator fun invoke(associate: Associate) = withContext(defaultDispatcher) {
        val homeSettings = userDataRepository.userDataFlow.first().homeSettings

        val pageCount = when (associate) {
            Associate.Grid -> homeSettings.pageCount
            Associate.Dock -> homeSettings.dockPageCount
        }

        val initialPage = when (associate) {
            Associate.Grid -> homeSettings.initialPage
            Associate.Dock -> homeSettings.dockInitialPage
        }

        val associateGridItems = gridRepository.getGridItems().toGridItems().filter { currentGridItem ->
            currentGridItem.associate == associate
        }

        val pagesInUse = associateGridItems
            .filter { currentGridItem -> currentGridItem.isTopLevel() }
            .map { currentGridItem -> currentGridItem.page }
            .distinct()
            .sorted()

        val newPageCount = pagesInUse.size.coerceAtLeast(1)

        val hasGap = pagesInUse.withIndex().any { (index, page) -> page != index }
        val hasEmptyPage = newPageCount < pageCount

        if (!hasGap && !hasEmptyPage) return@withContext

        val newPageByOldPage = pagesInUse.mapIndexed { index, page -> page to index }.toMap()

        gridRepository.withTransaction {
            gridRepository.upsertGridItems(
                associateGridItems.map { currentGridItem ->
                    currentGridItem.copy(
                        page = newPageByOldPage[currentGridItem.page]
                            ?: currentGridItem.page.coerceIn(0, newPageCount - 1),
                    )
                },
            )
        }

        userDataRepository.updateHomeSettings(
            when (associate) {
                Associate.Grid -> homeSettings.copy(
                    pageCount = newPageCount,
                    initialPage = (newPageByOldPage[initialPage] ?: initialPage)
                        .coerceIn(0, newPageCount - 1),
                )

                Associate.Dock -> homeSettings.copy(
                    dockPageCount = newPageCount,
                    dockInitialPage = (newPageByOldPage[initialPage] ?: initialPage)
                        .coerceIn(0, newPageCount - 1),
                )
            },
        )
    }
}
