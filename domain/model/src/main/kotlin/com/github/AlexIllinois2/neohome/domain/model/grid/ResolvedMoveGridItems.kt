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
package com.github.AlexIllinois2.neohome.domain.model.grid

/**
 * The result of resolving a grid-item move.
 *
 * @param resolvedGridItems The full layout of the moving item's page after the move, or `null`
 * when the conflicts could not be resolved and the previous layout should be kept.
 * @param moveGridItemResult The move result, including whether the move succeeded and any item
 * to combine.
 */
data class ResolvedMoveGridItems(
    val resolvedGridItems: List<GridItem>?,
    val moveGridItemResult: MoveGridItemResult,
)
