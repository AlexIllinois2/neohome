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
package com.github.AlexIllinois2.neohome.platform.imageserializer

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import com.github.AlexIllinois2.neohome.domain.common.Dispatcher
import com.github.AlexIllinois2.neohome.domain.common.EblanDispatchers
import com.github.AlexIllinois2.neohome.domain.model.userdata.ColorSchemeSettings
import com.github.AlexIllinois2.neohome.domain.model.userdata.ColorSource
import com.github.AlexIllinois2.neohome.domain.model.userdata.IconShape
import com.github.AlexIllinois2.neohome.domain.model.userdata.Theme
import com.github.AlexIllinois2.neohome.platform.colorscheme.MaterialColorSchemeResolver
import com.github.AlexIllinois2.neohome.platform.iconshape.createIconShapePath
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

internal class DefaultImageSerializer @Inject constructor(
    private val materialColorSchemeResolver: MaterialColorSchemeResolver,
    @param:Dispatcher(EblanDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher,
    @param:Dispatcher(EblanDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : AndroidImageSerializer {
    override suspend fun createByteArray(drawable: Drawable): ByteArray? = withContext(defaultDispatcher) {
        val bitmap = drawable.toBitmap() ?: return@withContext null

        ByteArrayOutputStream().use { stream ->
            bitmap.compress(
                Bitmap.CompressFormat.PNG,
                100,
                stream,
            )

            stream.toByteArray()
        }
    }

    override suspend fun createByteArray(bitmap: Bitmap?): ByteArray? = withContext(defaultDispatcher) {
        if (bitmap == null) return@withContext null

        ByteArrayOutputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)

            stream.toByteArray()
        }
    }

    override suspend fun createDrawablePath(
        drawable: Drawable,
        file: File,
    ) {
        withContext(ioDispatcher) {
            drawable.toBitmap()?.let { bitmap ->
                val createNew = if (file.exists()) {
                    val oldBitmap = BitmapFactory.decodeFile(file.path)

                    oldBitmap == null || !bitmap.sameAs(oldBitmap)
                } else {
                    true
                }

                if (createNew) {
                    FileOutputStream(file).use { currentFileOutputStream ->
                        bitmap.compress(
                            Bitmap.CompressFormat.PNG,
                            100,
                            currentFileOutputStream,
                        )
                    }
                }
            }
        }
    }

    override fun getShapedDrawable(
        drawable: Drawable,
        iconShape: IconShape,
    ): Drawable? {
        if (iconShape == IconShape.None) return drawable

        val bitmap = drawable.toBitmap(unmaskAdaptiveIcon = true) ?: return null
        val shapedBitmap = createBitmap(bitmap.width, bitmap.height)
        val canvas = Canvas(shapedBitmap)
        val bounds = RectF(0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat())
        val path = createIconShapePath(
            iconShape = iconShape,
            bounds = bounds,
        )

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        }
        canvas.drawPath(path, paint)
        return shapedBitmap.toDrawable(Resources.getSystem())
    }

    override fun getTintedAndShapedDrawable(
        drawable: Drawable,
        colorSource: ColorSource,
        customSeedColor: Int,
        theme: Theme,
        iconShape: IconShape,
        colorSchemeSettings: ColorSchemeSettings,
    ): Drawable? {
        val tintedDrawable = getTintedDrawable(
            drawable = drawable,
            colorSource = colorSource,
            customSeedColor = customSeedColor,
            theme = theme,
            colorSchemeSettings = colorSchemeSettings,
        )

        return getShapedDrawable(
            drawable = tintedDrawable,
            iconShape = iconShape,
        )
    }


    private fun Drawable.toBitmap(unmaskAdaptiveIcon: Boolean = false): Bitmap? = if (this is BitmapDrawable) {
        bitmap
    } else {
        val width = if (bounds.isEmpty) intrinsicWidth else bounds.width()
        val height = if (bounds.isEmpty) intrinsicHeight else bounds.height()

        if (width <= 0 || height <= 0) {
            null
        } else if (unmaskAdaptiveIcon && this is AdaptiveIconDrawable) {
            val insetX = (width * AdaptiveIconDrawable.getExtraInsetFraction()).toInt()
            val insetY = (height * AdaptiveIconDrawable.getExtraInsetFraction()).toInt()
            createBitmap(
                width = width,
                height = height,
                config = Bitmap.Config.ARGB_8888,
            ).apply {
                val canvas = Canvas(this)
                listOfNotNull(background, foreground).forEach { layer ->
                    val oldBounds = Rect(layer.bounds)
                    layer.setBounds(-insetX, -insetY, width + insetX, height + insetY)
                    layer.draw(canvas)
                    layer.bounds = oldBounds
                }
            }
        } else {
            createBitmap(
                width = width,
                height = height,
                config = Bitmap.Config.ARGB_8888,
            ).apply {
                val canvas = Canvas(this)
                val oldBounds = Rect(bounds)
                setBounds(0, 0, canvas.width, canvas.height)
                draw(canvas)
                bounds = oldBounds
            }
        }
    }

    private fun getTintedDrawable(
        drawable: Drawable,
        colorSource: ColorSource,
        customSeedColor: Int,
        theme: Theme,
        colorSchemeSettings: ColorSchemeSettings,
    ): Drawable {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            drawable !is AdaptiveIconDrawable ||
            drawable.monochrome == null
        ) {
            return drawable
        }

        val copy = (drawable.constantState?.newDrawable()?.mutate() ?: drawable.mutate())
            as? AdaptiveIconDrawable ?: return drawable
        val monochromeDrawable = copy.monochrome ?: return drawable

        val primaryColor = materialColorSchemeResolver.getPrimaryColor(
            colorSource = colorSource,
            customSeedColor = customSeedColor,
            theme = theme,
            colorSchemeSettings = colorSchemeSettings,
        )

        val surfaceColor = materialColorSchemeResolver.getSurfaceColor(
            colorSource = colorSource,
            customSeedColor = customSeedColor,
            theme = theme,
            colorSchemeSettings = colorSchemeSettings,
        )

        return AdaptiveIconDrawable(
            surfaceColor.toDrawable(),
            monochromeDrawable.mutate().apply { setTint(primaryColor) },
        )
    }

    private companion object {
    }
}
