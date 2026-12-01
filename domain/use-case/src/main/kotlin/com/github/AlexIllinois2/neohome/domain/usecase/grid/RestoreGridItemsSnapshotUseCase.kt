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
import com.github.AlexIllinois2.neohome.domain.model.grid.GridItems
import com.github.AlexIllinois2.neohome.domain.repository.GridRepository
import com.github.AlexIllinois2.neohome.domain.usecase.util.toGridItems
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Restores the grid to the snapshot captured before a drag session moved anything. */
class RestoreGridItemsSnapshotUseCase @Inject constructor(
    private val gridRepository: GridRepository,
    @param:Dispatcher(EblanDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
) {
    /**
     * Writes every snapshot item back to the database, undoing all moves and dodges performed
     * during the drag, including the dragged item returning to its original position.
     */
    suspend operator fun invoke(gridItems: GridItems) = withContext(defaultDispatcher) {
        gridRepository.upsertGridItems(gridItems.toGridItems())
    }
}
