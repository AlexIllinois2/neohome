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
package com.github.AlexIllinois2.neohome.feature.home.screen.pager.griditem

import android.graphics.RectF
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.github.AlexIllinois2.neohome.domain.model.userdata.IconShape
import com.github.AlexIllinois2.neohome.platform.iconshape.createIconShapePath

/**
 * 桌面应用图标的形状遮罩：按设置的图标形状在渲染时裁剪位图图标，
 * 改变形状设置立即生效，不依赖图标缓存文件是否按形状烘焙。
 */
internal data class IconShapeShape(
    private val iconShape: IconShape,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        if (iconShape == IconShape.None) {
            return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        }

        val bounds = RectF(0f, 0f, size.width, size.height)

        return Outline.Generic(
            createIconShapePath(
                iconShape = iconShape,
                bounds = bounds,
            ).asComposePath(),
        )
    }
}
