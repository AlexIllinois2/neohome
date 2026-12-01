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
package com.github.AlexIllinois2.neohome.platform.iconshape

import android.graphics.Path
import android.graphics.RectF
import com.github.AlexIllinois2.neohome.domain.model.userdata.IconShape
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/** Corner radius ratio of the rounded square shape, relative to the smaller bounds side. */
const val ROUNDED_SQUARE_CORNER_RATIO = 0.2f

/** Creates the clipped [Path] for the given [IconShape] within [bounds]. */
fun createIconShapePath(
    iconShape: IconShape,
    bounds: RectF,
): Path = when (iconShape) {
    IconShape.Circle -> circlePath(bounds)
    IconShape.Squircle -> squirclePath(bounds)
    IconShape.RoundedSquare -> roundedSquarePath(bounds)
    IconShape.Square -> squarePath(bounds)
    IconShape.TearDrop -> tearDropPath(bounds)
    IconShape.Leaf -> leafPath(bounds)
    IconShape.Arch -> archPath(bounds)
    IconShape.Hexagon -> hexagonPath(bounds)
    IconShape.Octagon -> octagonPath(bounds)
    IconShape.Pentagon -> pentagonPath(bounds)
    IconShape.Diamond -> diamondPath(bounds)
    IconShape.Clover -> cloverPath(bounds)
    IconShape.Cookie -> cookiePath(bounds)
    IconShape.Flower -> flowerPath(bounds)
    IconShape.Scallop -> scallopPath(bounds)
    IconShape.Shield -> shieldPath(bounds)
    IconShape.Heart -> heartPath(bounds)
    IconShape.Star -> starPath(bounds)
    IconShape.Cloud -> cloudPath(bounds)
    IconShape.Cat -> catPath(bounds)
    IconShape.Ghost -> ghostPath(bounds)
    IconShape.PacMan -> pacManPath(bounds)
    IconShape.None -> Path()
}

fun circlePath(bounds: RectF) = Path().apply {
    addCircle(
        bounds.centerX(),
        bounds.centerY(),
        minOf(bounds.width(), bounds.height()) / 2f,
        Path.Direction.CW,
    )
}

fun squirclePath(bounds: RectF) = Path().apply {
    val centerX = bounds.centerX()
    val centerY = bounds.centerY()
    val radiusX = bounds.width() / 2f
    val radiusY = bounds.height() / 2f
    val steps = 72
    val exponent = 0.46
    for (step in 0 until steps) {
        val angle = (2.0 * PI * step) / steps
        val cosAngle = cos(angle)
        val sinAngle = sin(angle)
        val x = centerX + radiusX * (sign(cosAngle) * abs(cosAngle).pow(exponent)).toFloat()
        val y = centerY + radiusY * (sign(sinAngle) * abs(sinAngle).pow(exponent)).toFloat()
        if (step == 0) {
            moveTo(x, y)
        } else {
            lineTo(x, y)
        }
    }
    close()
}

fun squarePath(bounds: RectF) = Path().apply {
    addRect(bounds, Path.Direction.CW)
}

fun roundedSquarePath(bounds: RectF) = Path().apply {
    val cornerRadius =
        minOf(bounds.width(), bounds.height()) * ROUNDED_SQUARE_CORNER_RATIO
    addRoundRect(bounds, cornerRadius, cornerRadius, Path.Direction.CW)
}

fun tearDropPath(bounds: RectF) = Path().apply {
    val size = minOf(bounds.width(), bounds.height())
    val largeRadius = size * 0.5f
    val smallRadius = size * 0.12f
    addRoundRect(
        bounds,
        floatArrayOf(
            largeRadius,
            largeRadius,
            largeRadius,
            largeRadius,
            smallRadius,
            smallRadius,
            largeRadius,
            largeRadius,
        ),
        Path.Direction.CW,
    )
}

fun leafPath(bounds: RectF) = Path().apply {
    val size = minOf(bounds.width(), bounds.height())
    val largeRadius = size * 0.5f
    val smallRadius = size * 0.1f
    addRoundRect(
        bounds,
        floatArrayOf(
            smallRadius,
            smallRadius,
            largeRadius,
            largeRadius,
            smallRadius,
            smallRadius,
            largeRadius,
            largeRadius,
        ),
        Path.Direction.CW,
    )
}

fun archPath(bounds: RectF) = Path().apply {
    val size = minOf(bounds.width(), bounds.height())
    val topRadius = size * 0.5f
    val bottomRadius = size * 0.14f
    addRoundRect(
        bounds,
        floatArrayOf(
            topRadius,
            topRadius,
            topRadius,
            topRadius,
            bottomRadius,
            bottomRadius,
            bottomRadius,
            bottomRadius,
        ),
        Path.Direction.CW,
    )
}

fun hexagonPath(bounds: RectF): Path {
    val centerX = bounds.centerX()
    val centerY = bounds.centerY()
    val radius = minOf(bounds.width(), bounds.height()) / 2f
    val vertices = List(6) { index ->
        val angle = Math.toRadians((index * 60).toDouble())
        (centerX + radius * cos(angle).toFloat()) to (centerY + radius * sin(angle).toFloat())
    }
    return roundedPolygonPath(vertices = vertices, cornerFraction = 0.16f)
}

fun octagonPath(bounds: RectF): Path {
    val centerX = bounds.centerX()
    val centerY = bounds.centerY()
    val radius = (minOf(bounds.width(), bounds.height()) / 2f) / cos(Math.toRadians(22.5)).toFloat()
    val vertices = List(8) { index ->
        val angle = Math.toRadians(22.5 + index * 45.0)
        (centerX + radius * cos(angle).toFloat()) to (centerY + radius * sin(angle).toFloat())
    }
    return roundedPolygonPath(vertices = vertices, cornerFraction = 0.18f)
}

fun diamondPath(bounds: RectF): Path {
    val vertices = listOf(
        bounds.centerX() to bounds.top,
        bounds.right to bounds.centerY(),
        bounds.centerX() to bounds.bottom,
        bounds.left to bounds.centerY(),
    )
    return roundedPolygonPath(vertices = vertices, cornerFraction = 0.18f)
}

fun pentagonPath(bounds: RectF): Path {
    val size = minOf(bounds.width(), bounds.height())
    val centerX = bounds.centerX()
    val centerY = bounds.centerY() + size * 0.045f
    val radius = size * 0.51f
    val vertices = List(5) { vertex ->
        val angle = Math.toRadians((vertex * 72 - 90).toDouble())
        (centerX + radius * cos(angle).toFloat()) to (centerY + radius * sin(angle).toFloat())
    }
    return roundedPolygonPath(vertices = vertices, cornerFraction = 0.16f)
}

fun cloverPath(bounds: RectF) = Path().apply {
    val size = minOf(bounds.width(), bounds.height())
    val centerX = bounds.centerX()
    val centerY = bounds.centerY()
    val offset = size * 0.2f
    val lobeRadius = size * 0.3f
    addCircle(centerX - offset, centerY - offset, lobeRadius, Path.Direction.CW)
    addCircle(centerX + offset, centerY - offset, lobeRadius, Path.Direction.CW)
    addCircle(centerX + offset, centerY + offset, lobeRadius, Path.Direction.CW)
    addCircle(centerX - offset, centerY + offset, lobeRadius, Path.Direction.CW)
    addCircle(centerX, centerY, size * 0.28f, Path.Direction.CW)
}

fun cookiePath(bounds: RectF): Path {
    val size = minOf(bounds.width(), bounds.height())
    val base = Path().apply {
        addOval(bounds, Path.Direction.CW)
    }
    val bite = Path().apply {
        addCircle(
            bounds.right - size * 0.14f,
            bounds.top + size * 0.14f,
            size * 0.2f,
            Path.Direction.CW,
        )
        addCircle(
            bounds.right - size * 0.04f,
            bounds.top + size * 0.26f,
            size * 0.12f,
            Path.Direction.CW,
        )
    }
    base.op(bite, Path.Op.DIFFERENCE)
    return base
}

fun flowerPath(bounds: RectF) = Path().apply {
    val size = minOf(bounds.width(), bounds.height())
    val centerX = bounds.centerX()
    val centerY = bounds.centerY()
    val radius = size * 0.28f
    val orbitRadius = size * 0.22f
    for (petal in 0 until 5) {
        val angle = Math.toRadians((petal * 72 - 90).toDouble())
        val x = centerX + orbitRadius * cos(angle).toFloat()
        val y = centerY + orbitRadius * sin(angle).toFloat()
        addCircle(x, y, radius, Path.Direction.CW)
    }
    addCircle(centerX, centerY, size * 0.26f, Path.Direction.CW)
}

fun scallopPath(bounds: RectF) = Path().apply {
    val size = minOf(bounds.width(), bounds.height())
    val centerX = bounds.centerX()
    val centerY = bounds.centerY()
    val baseRadius = size * 0.455f
    val waveAmplitude = size * 0.045f
    val lobes = 10
    val steps = 120
    for (step in 0 until steps) {
        val angle = (2.0 * PI * step) / steps
        val radius = baseRadius + waveAmplitude * cos(lobes * angle).toFloat()
        val x = centerX + radius * cos(angle).toFloat()
        val y = centerY + radius * sin(angle).toFloat()
        if (step == 0) {
            moveTo(x, y)
        } else {
            lineTo(x, y)
        }
    }
    close()
}

fun shieldPath(bounds: RectF) = Path().apply {
    val shoulder = bounds.height() * 0.12f
    moveTo(bounds.left, bounds.top + shoulder)
    quadTo(bounds.left, bounds.top, bounds.left + shoulder, bounds.top)
    lineTo(bounds.right - shoulder, bounds.top)
    quadTo(bounds.right, bounds.top, bounds.right, bounds.top + shoulder)
    lineTo(bounds.right, bounds.centerY())
    cubicTo(
        bounds.right,
        bounds.bottom - bounds.height() * 0.2f,
        bounds.centerX() + bounds.width() * 0.18f,
        bounds.bottom - bounds.height() * 0.04f,
        bounds.centerX(),
        bounds.bottom,
    )
    cubicTo(
        bounds.centerX() - bounds.width() * 0.18f,
        bounds.bottom - bounds.height() * 0.04f,
        bounds.left,
        bounds.bottom - bounds.height() * 0.2f,
        bounds.left,
        bounds.centerY(),
    )
    close()
}

fun heartPath(bounds: RectF) = Path().apply {
    val centerX = bounds.centerX()
    val width = bounds.width()
    val height = bounds.height()
    moveTo(centerX, bounds.top + height * 0.22f)
    cubicTo(
        centerX + width * 0.08f,
        bounds.top,
        bounds.right,
        bounds.top,
        bounds.right,
        bounds.top + height * 0.34f,
    )
    cubicTo(
        bounds.right,
        bounds.top + height * 0.62f,
        centerX + width * 0.22f,
        bounds.bottom - height * 0.18f,
        centerX,
        bounds.bottom - height * 0.03f,
    )
    cubicTo(
        centerX - width * 0.22f,
        bounds.bottom - height * 0.18f,
        bounds.left,
        bounds.top + height * 0.62f,
        bounds.left,
        bounds.top + height * 0.34f,
    )
    cubicTo(
        bounds.left,
        bounds.top,
        centerX - width * 0.08f,
        bounds.top,
        centerX,
        bounds.top + height * 0.22f,
    )
    close()
}

fun starPath(bounds: RectF): Path {
    val size = minOf(bounds.width(), bounds.height())
    val centerX = bounds.centerX()
    val centerY = bounds.centerY() + size * 0.035f
    val outerRadius = size * 0.51f
    val innerRadius = size * 0.33f
    val vertices = List(10) { index ->
        val angle = Math.toRadians((index * 36 - 90).toDouble())
        val radius = if (index % 2 == 0) outerRadius else innerRadius
        (centerX + radius * cos(angle).toFloat()) to (centerY + radius * sin(angle).toFloat())
    }
    return roundedPolygonPath(vertices = vertices, cornerFraction = 0.28f)
}

fun cloudPath(bounds: RectF) = Path().apply {
    val size = minOf(bounds.width(), bounds.height())
    val centerX = bounds.centerX()
    val centerY = bounds.centerY()
    val squareLeft = centerX - size / 2f
    val squareRight = centerX + size / 2f
    val squareTop = centerY - size / 2f
    val squareBottom = centerY + size / 2f
    addCircle(centerX - size * 0.04f, squareTop + size * 0.31f, size * 0.26f, Path.Direction.CW)
    addCircle(centerX + size * 0.19f, squareTop + size * 0.37f, size * 0.21f, Path.Direction.CW)
    addCircle(squareRight - size * 0.22f, centerY + size * 0.1f, size * 0.22f, Path.Direction.CW)
    addCircle(centerX + size * 0.14f, squareBottom - size * 0.24f, size * 0.22f, Path.Direction.CW)
    addCircle(centerX - size * 0.14f, squareBottom - size * 0.24f, size * 0.22f, Path.Direction.CW)
    addCircle(squareLeft + size * 0.23f, centerY + size * 0.08f, size * 0.23f, Path.Direction.CW)
    addCircle(squareLeft + size * 0.26f, squareTop + size * 0.4f, size * 0.2f, Path.Direction.CW)
    addCircle(centerX, centerY + size * 0.04f, size * 0.3f, Path.Direction.CW)
}

fun catPath(bounds: RectF) = Path().apply {
    val width = bounds.width()
    val height = bounds.height()
    val centerX = bounds.centerX()
    val centerY = bounds.centerY()

    // Left ear
    moveTo(bounds.left + width * 0.04f, centerY + height * 0.04f)
    lineTo(bounds.left + width * 0.12f, bounds.top + height * 0.11f)
    quadTo(
        bounds.left + width * 0.15f,
        bounds.top + height * 0.01f,
        bounds.left + width * 0.24f,
        bounds.top + height * 0.07f,
    )
    lineTo(centerX - width * 0.06f, bounds.top + height * 0.22f)
    close()

    // Right ear
    moveTo(centerX + width * 0.06f, bounds.top + height * 0.22f)
    lineTo(bounds.right - width * 0.24f, bounds.top + height * 0.07f)
    quadTo(
        bounds.right - width * 0.15f,
        bounds.top + height * 0.01f,
        bounds.right - width * 0.12f,
        bounds.top + height * 0.11f,
    )
    lineTo(bounds.right - width * 0.04f, centerY + height * 0.04f)
    close()

    // Plump head
    addOval(
        RectF(
            bounds.left + width * 0.02f,
            bounds.top + height * 0.16f,
            bounds.right - width * 0.02f,
            bounds.bottom,
        ),
        Path.Direction.CW,
    )
}

fun ghostPath(bounds: RectF) = Path().apply {
    val width = bounds.width()
    val height = bounds.height()
    val left = bounds.left + width * 0.04f
    val right = bounds.right - width * 0.04f
    val bodyWidth = right - left
    val domeRect = RectF(left, bounds.top, right, bounds.top + height * 0.92f)
    val waveBaseY = bounds.bottom - height * 0.07f
    val wavePeakY = bounds.bottom - height * 0.18f
    val waveFootY = bounds.bottom
    val scallopWidth = bodyWidth / 3f

    moveTo(left, bounds.top + height * 0.46f)
    arcTo(domeRect, 180f, 180f, false)
    lineTo(right, waveBaseY)

    for (i in 0 until 3) {
        val segRight = right - i * scallopWidth
        val segMid = segRight - scallopWidth * 0.5f
        val segLeft = segRight - scallopWidth
        quadTo(segRight - scallopWidth * 0.25f, waveFootY, segMid, wavePeakY)
        quadTo(segLeft + scallopWidth * 0.25f, waveFootY, segLeft, waveBaseY)
    }

    close()
}

fun pacManPath(bounds: RectF) = Path().apply {
    moveTo(bounds.centerX(), bounds.centerY())
    arcTo(bounds, 32f, 296f, false)
    close()
}

fun roundedPolygonPath(
    vertices: List<Pair<Float, Float>>,
    cornerFraction: Float,
) = Path().apply {
    val count = vertices.size
    for (i in 0 until count) {
        val (prevX, prevY) = vertices[(i - 1 + count) % count]
        val (currX, currY) = vertices[i]
        val (nextX, nextY) = vertices[(i + 1) % count]

        val startX = currX + (prevX - currX) * cornerFraction
        val startY = currY + (prevY - currY) * cornerFraction
        val endX = currX + (nextX - currX) * cornerFraction
        val endY = currY + (nextY - currY) * cornerFraction

        if (i == 0) {
            moveTo(startX, startY)
        } else {
            lineTo(startX, startY)
        }
        quadTo(currX, currY, endX, endY)
    }
    close()
}
