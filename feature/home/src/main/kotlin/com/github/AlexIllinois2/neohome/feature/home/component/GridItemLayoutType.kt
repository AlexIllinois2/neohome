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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.sp
import com.github.AlexIllinois2.neohome.domain.model.grid.LayoutType

/**
 * 标签区域固定占满 [maxLines] 行高度：无论名称实际占几行，图标位置都不变，
 * 网格内所有图标保持水平对齐。
 *
 * 用 [heightIn] 下限而不是精确高度：中文字体自然行高大于 lineHeight 且首行顶部
 * 留白不会被裁剪，精确高度会偏小，触发按高度省略，把两行标签压成一行。
 */
@Composable
internal fun Modifier.gridItemLabelHeight(
    maxLines: Int,
    textSize: Int,
): Modifier {
    val labelHeight = with(LocalDensity.current) {
        (maxLines * textSize * 1.2f + textSize * 0.5f).sp.toDp()
    }

    return heightIn(min = labelHeight)
}

@Composable
internal fun GridItemLayoutType(
    // Layout and Modifier
    layoutType: LayoutType,
    modifier: Modifier = Modifier,
    // Alignment and Arrangement
    horizontalAlignment: Alignment.Horizontal,
    verticalAlignment: Alignment.Vertical,
    horizontalArrangement: Arrangement.Horizontal,
    verticalArrangement: Arrangement.Vertical,
    // Content
    iconContent: @Composable () -> Unit,
    labelContent: @Composable () -> Unit,
    labelOnlyContent: @Composable () -> Unit,
) {
    when (layoutType) {
        LayoutType.TopIconBottomLabel -> {
            Column(
                modifier = modifier,
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = verticalArrangement,
            ) {
                iconContent()
                labelContent()
            }
        }

        LayoutType.TopLabelBottomIcon -> {
            Column(
                modifier = modifier,
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = verticalArrangement,
            ) {
                labelContent()
                iconContent()
            }
        }

        LayoutType.StartIconEndLabel -> {
            Row(
                modifier = modifier,
                horizontalArrangement = horizontalArrangement,
                verticalAlignment = verticalAlignment,
            ) {
                iconContent()
                labelContent()
            }
        }

        LayoutType.StartLabelEndIcon -> {
            Row(
                modifier = modifier,
                horizontalArrangement = horizontalArrangement,
                verticalAlignment = verticalAlignment,
            ) {
                labelContent()
                iconContent()
            }
        }

        LayoutType.IconOnly -> {
            Column(
                modifier = modifier,
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = verticalArrangement,
            ) {
                iconContent()
            }
        }

        LayoutType.LabelOnly -> {
            Column(
                modifier = modifier,
                horizontalAlignment = horizontalAlignment,
                verticalArrangement = verticalArrangement,
            ) {
                labelOnlyContent()
            }
        }
    }
}
