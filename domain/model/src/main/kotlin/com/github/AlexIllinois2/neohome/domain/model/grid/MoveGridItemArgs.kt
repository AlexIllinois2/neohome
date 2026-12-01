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

/** 一次拖动落点的指针坐标与网格度量，供松手提交时按快照重新解析落点。 */
data class MoveGridItemArgs(
    val x: Int,
    val y: Int,
    val columns: Int,
    val rows: Int,
    val gridWidth: Int,
    val gridHeight: Int,
)
