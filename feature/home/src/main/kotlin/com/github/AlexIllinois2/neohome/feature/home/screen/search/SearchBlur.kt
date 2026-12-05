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
package com.github.AlexIllinois2.neohome.feature.home.screen.search

import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import java.util.function.Consumer
import kotlin.math.roundToInt

/** 搜索页背景的高斯模糊半径。 */
internal val SearchBlurRadius = 64.dp

private const val SEARCH_OPEN_DURATION_MILLIS = 450

private const val SEARCH_CLOSE_DURATION_MILLIS = 300

// Window.setBackgroundBlurRadius 允许的最大半径（像素）。
private const val MAX_WINDOW_BLUR_RADIUS_PX = 250

/**
 * 搜索页的打开进度：0 为关闭，1 为完全打开。
 *
 * 同一个进度驱动三件事：壁纸模糊、底层桌面内容的模糊淡出、搜索页自身的进场。
 * 关闭时先播放退场动画，进度回到 0 后搜索页才离开组合。
 */
@Composable
internal fun rememberSearchOpenProgress(
    isOpen: Boolean,
    animations: Boolean,
): Animatable<Float, *> {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(isOpen, animations) {
        val targetValue = if (isOpen) 1f else 0f

        if (animations) {
            progress.animateTo(
                targetValue = targetValue,
                animationSpec = if (isOpen) {
                    tween(
                        durationMillis = SEARCH_OPEN_DURATION_MILLIS,
                        easing = FastOutSlowInEasing,
                    )
                } else {
                    tween(
                        durationMillis = SEARCH_CLOSE_DURATION_MILLIS,
                        easing = FastOutLinearInEasing,
                    )
                },
            )
        } else {
            progress.snapTo(targetValue)
        }
    }

    return progress
}

/**
 * 是否支持搜索页的背景模糊。
 *
 * 壁纸不在 Compose 图层里（由系统画在窗口后面），只能靠窗口级背景模糊；
 * 它要求 Android 12 且系统没有关闭跨窗口模糊（省电模式下会被关闭）。
 * Compose 侧的图层模糊同样从 Android 12 起才生效，所以两者共用这个判断。
 * 不支持时搜索页退回半透明遮罩。
 */
@Composable
internal fun rememberIsBackgroundBlurSupported(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return false
    }

    val windowManager = LocalActivity.current?.windowManager

    var isEnabled by remember(windowManager) {
        mutableStateOf(windowManager?.isCrossWindowBlurEnabled == true)
    }

    DisposableEffect(windowManager) {
        val listener = Consumer<Boolean> { currentIsEnabled ->
            isEnabled = currentIsEnabled
        }

        windowManager?.addCrossWindowBlurEnabledListener(listener)

        onDispose {
            windowManager?.removeCrossWindowBlurEnabledListener(listener)
        }
    }

    return isEnabled
}

/**
 * 把打开进度应用到窗口的背景模糊半径，模糊的是窗口后面的壁纸。
 * 进度为 0 或离开组合时恢复为不模糊。
 */
@Composable
internal fun SearchWindowBlurEffect(progress: () -> Float) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return
    }

    val window = LocalActivity.current?.window ?: return

    val maxBlurRadiusPx = with(LocalDensity.current) {
        SearchBlurRadius.toPx()
    }

    LaunchedEffect(window) {
        snapshotFlow { progress() }
            .collect { currentProgress ->
                window.setBackgroundBlurRadius(
                    (maxBlurRadiusPx * currentProgress)
                        .roundToInt()
                        .coerceIn(0, MAX_WINDOW_BLUR_RADIUS_PX),
                )
            }
    }

    DisposableEffect(window) {
        onDispose {
            window.setBackgroundBlurRadius(0)
        }
    }
}

/**
 * 搜索页打开时把底下这一层（桌面图标、Dock 等）模糊并淡出。
 * 完全打开后这一层已不可见，去掉 RenderEffect 以免重绘时白做模糊。
 */
@Composable
internal fun Modifier.searchContentBlur(progress: () -> Float): Modifier {
    val blurRadiusPx = with(LocalDensity.current) {
        SearchBlurRadius.toPx()
    }

    val blurEffect = remember(blurRadiusPx) {
        BlurEffect(
            radiusX = blurRadiusPx,
            radiusY = blurRadiusPx,
            edgeTreatment = TileMode.Clamp,
        )
    }

    return graphicsLayer {
        val currentProgress = progress()

        if (currentProgress > 0f) {
            alpha = 1f - currentProgress

            renderEffect = if (currentProgress < 1f) blurEffect else null
        }
    }
}
