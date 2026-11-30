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
package com.github.AlexIllinois2.neohome.feature.home.component

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * 拖拽目标格边框：在手指所在目标格位置画出与旧 whiteBox 相同样式的描边。
 * 网格行列下标由拖落数学计算（calculateDragTargetCell），矩形本身用画布自身
 * 的格子尺寸换算，保证与 GridLayout 实际落点重合；RTL 下随 placeRelative 镜像。
 */
@Composable
internal fun DragTargetBorder(
    // Target Cell
    startColumn: Int,
    startRow: Int,
    columnSpan: Int,
    rowSpan: Int,
    // Grid Structure
    columns: Int,
    rows: Int,
    // Style
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cellWidth = size.width / columns
        val cellHeight = size.height / rows

        val left = when (layoutDirection) {
            LayoutDirection.Rtl -> size.width - (startColumn + columnSpan) * cellWidth
            LayoutDirection.Ltr -> startColumn * cellWidth
        }

        val top = startRow * cellHeight

        val width = columnSpan * cellWidth
        val height = rowSpan * cellHeight

        val strokeWidth = 3.dp.toPx()

        val cornerRadius = 5.dp.toPx()

        val inset = strokeWidth / 2f

        val paint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            this.strokeWidth = strokeWidth
            color = textColor.copy(alpha = 0.3f).toArgb()
            setShadowLayer(12.dp.toPx(), 0f, 0f, textColor.toArgb())
        }

        drawContext.canvas.nativeCanvas.drawRoundRect(
            left + inset,
            top + inset,
            left + width - inset,
            top + height - inset,
            cornerRadius,
            cornerRadius,
            paint,
        )
    }
}
