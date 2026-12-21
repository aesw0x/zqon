package com.aeswox.frostedjelly.core.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object FrostedNavigationIcons {
    val Home: ImageVector by lazy { home() }
    val Search: ImageVector by lazy { search() }
    val Library: ImageVector by lazy { library() }
    val Icons: ImageVector by lazy { icons(filled = false) }
    val Motion: ImageVector by lazy { motion() }
    val HomeFilled: ImageVector by lazy { homeFilled() }
    val SearchFilled: ImageVector by lazy { searchFilled() }
    val LibraryFilled: ImageVector by lazy { libraryFilled() }
    val IconsFilled: ImageVector by lazy { icons(filled = true) }

    private fun motion(): ImageVector = ImageVector.Builder(
        name = "Motion",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            fill = null,
        ) {
            moveTo(4f, 18f)
            lineTo(8f, 13f)
            lineTo(11f, 16f)
            lineTo(17f, 8f)
            lineTo(20f, 11f)
        }
        path(
            stroke = SolidColor(Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            fill = null,
        ) {
            moveTo(15f, 8f)
            lineTo(17f, 8f)
            lineTo(17f, 10f)
        }
    }.build()

    private fun home(): ImageVector = ImageVector.Builder(
        name = "Home",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            fill = null,
        ) {
            moveTo(3f, 11.9896f)
            lineTo(3f, 14.5f)
            curveTo(3f, 17.7998f, 3f, 19.4497f, 4.02513f, 20.4749f)
            curveTo(5.05025f, 21.5f, 6.70017f, 21.5f, 10f, 21.5f)
            lineTo(14f, 21.5f)
            curveTo(17.2998f, 21.5f, 18.9497f, 21.5f, 19.9749f, 20.4749f)
            curveTo(21f, 19.4497f, 21f, 17.7998f, 21f, 14.5f)
            lineTo(21f, 11.9896f)
            curveTo(21f, 10.3083f, 21f, 9.46773f, 20.6441f, 8.74005f)
            curveTo(20.2882f, 8.01237f, 19.6247f, 7.49628f, 18.2976f, 6.46411f)
            lineTo(16.2976f, 4.90855f)
            curveTo(14.2331f, 3.30285f, 13.2009f, 2.5f, 12f, 2.5f)
            curveTo(10.7991f, 2.5f, 9.76689f, 3.30285f, 7.70242f, 4.90855f)
            lineTo(5.70241f, 6.46411f)
            curveTo(4.37533f, 7.49628f, 3.71179f, 8.01237f, 3.3559f, 8.74005f)
            curveTo(3f, 9.46773f, 3f, 10.3083f, 3f, 11.9896f)
            close()
        }
        path(
            stroke = SolidColor(Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            fill = null,
        ) {
            moveTo(17f, 17.5f)
            lineTo(17f, 13.5f)
        }
    }.build()

    private fun search(): ImageVector = ImageVector.Builder(
        name = "Search",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter,
            strokeLineMiter = 4f,
            fill = null,
        ) {
            moveTo(17f, 10f)
            curveTo(17f, 13.866f, 13.866f, 17f, 10f, 17f)
            curveTo(6.13401f, 17f, 3f, 13.866f, 3f, 10f)
            curveTo(3f, 6.13401f, 6.13401f, 3f, 10f, 3f)
            curveTo(13.866f, 3f, 17f, 6.13401f, 17f, 10f)
            close()
        }
        path(
            fill = SolidColor(Black),
            stroke = null,
            strokeLineWidth = 0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter,
            strokeLineMiter = 4f,
        ) {
            moveTo(20.4697f, 21.5303f)
            curveTo(20.7626f, 21.8232f, 21.2374f, 21.8232f, 21.5303f, 21.5303f)
            curveTo(21.8232f, 21.2374f, 21.8232f, 20.7626f, 21.5303f, 20.4697f)
            lineTo(21f, 21f)
            lineTo(20.4697f, 21.5303f)
            close()
            moveTo(15f, 15f)
            lineTo(14.4697f, 15.5303f)
            lineTo(20.4697f, 21.5303f)
            lineTo(21f, 21f)
            lineTo(21.5303f, 20.4697f)
            lineTo(15.5303f, 14.4697f)
            lineTo(15f, 15f)
            close()
        }
    }.build()

    private fun library(): ImageVector = ImageVector.Builder(
        name = "Library",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            fill = null,
        ) {
            moveTo(3f, 15f)
            curveTo(3f, 12.1911f, 3f, 10.7866f, 3.67412f, 9.77772f)
            curveTo(3.96596f, 9.34096f, 4.34096f, 8.96596f, 4.77772f, 8.67412f)
            curveTo(5.78661f, 8f, 7.19108f, 8f, 10f, 8f)
            lineTo(14f, 8f)
            curveTo(16.8089f, 8f, 18.2134f, 8f, 19.2223f, 8.67412f)
            curveTo(19.659f, 8.96596f, 20.034f, 9.34096f, 20.3259f, 9.77772f)
            curveTo(21f, 10.7866f, 21f, 12.1911f, 21f, 15f)
            curveTo(21f, 17.8089f, 21f, 19.2134f, 20.3259f, 20.2223f)
            curveTo(20.034f, 20.659f, 19.659f, 21.034f, 19.2223f, 21.3259f)
            curveTo(18.2134f, 22f, 16.8089f, 22f, 14f, 22f)
            lineTo(10f, 22f)
            curveTo(7.19108f, 22f, 5.78661f, 22f, 4.77772f, 21.3259f)
            curveTo(4.34096f, 21.034f, 3.96596f, 20.659f, 3.67412f, 20.2223f)
            curveTo(3f, 19.2134f, 3f, 17.8089f, 3f, 15f)
            close()
        }
        path(
            stroke = SolidColor(Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            fill = null,
        ) {
            moveTo(12.5f, 16.5f)
            curveTo(12.5f, 17.3284f, 11.8284f, 18f, 11f, 18f)
            curveTo(10.1716f, 18f, 9.5f, 17.3284f, 9.5f, 16.5f)
            curveTo(9.5f, 15.6716f, 10.1716f, 15f, 11f, 15f)
            curveTo(11.8284f, 15f, 12.5f, 15.6716f, 12.5f, 16.5f)
            close()
            moveTo(12.5f, 16.5f)
            lineTo(12.5f, 11.5f)
            curveTo(12.5f, 11.5f, 12.9f, 13.2333f, 14.5f, 13.5f)
        }
        path(
            stroke = SolidColor(Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            fill = null,
        ) {
            moveTo(19f, 8f)
            curveTo(18.9821f, 6.76022f, 18.89f, 6.05733f, 18.4182f, 5.58579f)
            curveTo(17.8321f, 5f, 16.8888f, 5f, 15.0022f, 5f)
            lineTo(8.99783f, 5f)
            curveTo(7.11118f, 5f, 6.16786f, 5f, 5.58176f, 5.58579f)
            curveTo(5.10996f, 6.05733f, 5.01794f, 6.76022f, 5f, 8f)
        }
        path(
            stroke = SolidColor(Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            fill = null,
        ) {
            moveTo(17f, 5f)
            curveTo(17f, 4.06812f, 17f, 3.60218f, 16.8478f, 3.23463f)
            curveTo(16.6448f, 2.74458f, 16.2554f, 2.35523f, 15.7654f, 2.15224f)
            curveTo(15.3978f, 2f, 14.9319f, 2f, 14f, 2f)
            lineTo(10f, 2f)
            curveTo(9.06812f, 2f, 8.60218f, 2f, 8.23463f, 2.15224f)
            curveTo(7.74458f, 2.35523f, 7.35523f, 2.74458f, 7.15224f, 3.23463f)
            curveTo(7f, 3.60218f, 7f, 4.06812f, 7f, 5f)
        }
    }.build()

    private fun homeFilled(): ImageVector = ImageVector.Builder(
        name = "HomeFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = SolidColor(Black),
            stroke = null,
            pathFillType = PathFillType.EvenOdd,
        ) {
            moveTo(3f, 11.9896f)
            lineTo(3f, 14.5f)
            curveTo(3f, 17.7998f, 3f, 19.4497f, 4.02513f, 20.4749f)
            curveTo(5.05025f, 21.5f, 6.70017f, 21.5f, 10f, 21.5f)
            lineTo(14f, 21.5f)
            curveTo(17.2998f, 21.5f, 18.9497f, 21.5f, 19.9749f, 20.4749f)
            curveTo(21f, 19.4497f, 21f, 17.7998f, 21f, 14.5f)
            lineTo(21f, 11.9896f)
            curveTo(21f, 10.3083f, 21f, 9.46773f, 20.6441f, 8.74005f)
            curveTo(20.2882f, 8.01237f, 19.6247f, 7.49628f, 18.2976f, 6.46411f)
            lineTo(16.2976f, 4.90855f)
            curveTo(14.2331f, 3.30285f, 13.2009f, 2.5f, 12f, 2.5f)
            curveTo(10.7991f, 2.5f, 9.76689f, 3.30285f, 7.70242f, 4.90855f)
            lineTo(5.70241f, 6.46411f)
            curveTo(4.37533f, 7.49628f, 3.71179f, 8.01237f, 3.3559f, 8.74005f)
            curveTo(3f, 9.46773f, 3f, 10.3083f, 3f, 11.9896f)
            close()
            moveTo(16f, 13.5f)
            curveTo(16f, 12.9477f, 16.4477f, 12.5f, 17f, 12.5f)
            curveTo(17.5523f, 12.5f, 18f, 12.9477f, 18f, 13.5f)
            lineTo(18f, 17.5f)
            curveTo(18f, 18.0523f, 17.5523f, 18.5f, 17f, 18.5f)
            curveTo(16.4477f, 18.5f, 16f, 18.0523f, 16f, 17.5f)
            close()
        }
    }.build()

    private fun searchFilled(): ImageVector = ImageVector.Builder(
        name = "SearchFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = SolidColor(Black),
            stroke = null,
            pathFillType = PathFillType.EvenOdd,
        ) {
            moveTo(17.5f, 10f)
            curveTo(17.5f, 14.1421f, 14.1421f, 17.5f, 10f, 17.5f)
            curveTo(5.85786f, 17.5f, 2.5f, 14.1421f, 2.5f, 10f)
            curveTo(2.5f, 5.85786f, 5.85786f, 2.5f, 10f, 2.5f)
            curveTo(14.1421f, 2.5f, 17.5f, 5.85786f, 17.5f, 10f)
            close()
            moveTo(6.2f, 10f)
            curveTo(6.2f, 7.9f, 7.9f, 6.2f, 10f, 6.2f)
            curveTo(10.55f, 6.2f, 11f, 5.75f, 11f, 5.2f)
            curveTo(11f, 4.65f, 10.55f, 4.2f, 10f, 4.2f)
            curveTo(6.8f, 4.2f, 4.2f, 6.8f, 4.2f, 10f)
            curveTo(4.2f, 10.55f, 4.65f, 11f, 5.2f, 11f)
            curveTo(5.75f, 11f, 6.2f, 10.55f, 6.2f, 10f)
            close()
        }
        path(fill = SolidColor(Black), stroke = null) {
            moveTo(15.2f, 13.8f)
            lineTo(13.8f, 15.2f)
            lineTo(19.8f, 21.2f)
            curveTo(20.2f, 21.6f, 20.8f, 21.6f, 21.2f, 21.2f)
            curveTo(21.6f, 20.8f, 21.6f, 20.2f, 21.2f, 19.8f)
            close()
        }
    }.build()

    private fun libraryFilled(): ImageVector = ImageVector.Builder(
        name = "LibraryFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            fill = null,
        ) {
            moveTo(19f, 8f)
            curveTo(18.9821f, 6.76022f, 18.89f, 6.05733f, 18.4182f, 5.58579f)
            curveTo(17.8321f, 5f, 16.8888f, 5f, 15.0022f, 5f)
            lineTo(8.99783f, 5f)
            curveTo(7.11118f, 5f, 6.16786f, 5f, 5.58176f, 5.58579f)
            curveTo(5.10996f, 6.05733f, 5.01794f, 6.76022f, 5f, 8f)
        }
        path(
            stroke = SolidColor(Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            fill = null,
        ) {
            moveTo(17f, 5f)
            curveTo(17f, 4.06812f, 17f, 3.60218f, 16.8478f, 3.23463f)
            curveTo(16.6448f, 2.74458f, 16.2554f, 2.35523f, 15.7654f, 2.15224f)
            curveTo(15.3978f, 2f, 14.9319f, 2f, 14f, 2f)
            lineTo(10f, 2f)
            curveTo(9.06812f, 2f, 8.60218f, 2f, 8.23463f, 2.15224f)
            curveTo(7.74458f, 2.35523f, 7.35523f, 2.74458f, 7.15224f, 3.23463f)
            curveTo(7f, 3.60218f, 7f, 4.06812f, 7f, 5f)
        }
        path(
            fill = SolidColor(Black),
            stroke = null,
            pathFillType = PathFillType.EvenOdd,
        ) {
            moveTo(3f, 15f)
            curveTo(3f, 12.1911f, 3f, 10.7866f, 3.67412f, 9.77772f)
            curveTo(3.96596f, 9.34096f, 4.34096f, 8.96596f, 4.77772f, 8.67412f)
            curveTo(5.78661f, 8f, 7.19108f, 8f, 10f, 8f)
            lineTo(14f, 8f)
            curveTo(16.8089f, 8f, 18.2134f, 8f, 19.2223f, 8.67412f)
            curveTo(19.659f, 8.96596f, 20.034f, 9.34096f, 20.3259f, 9.77772f)
            curveTo(21f, 10.7866f, 21f, 12.1911f, 21f, 15f)
            curveTo(21f, 17.8089f, 21f, 19.2134f, 20.3259f, 20.2223f)
            curveTo(20.034f, 20.659f, 19.659f, 21.034f, 19.2223f, 21.3259f)
            curveTo(18.2134f, 22f, 16.8089f, 22f, 14f, 22f)
            lineTo(10f, 22f)
            curveTo(7.19108f, 22f, 5.78661f, 22f, 4.77772f, 21.3259f)
            curveTo(4.34096f, 21.034f, 3.96596f, 20.659f, 3.67412f, 20.2223f)
            curveTo(3f, 19.2134f, 3f, 17.8089f, 3f, 15f)
            close()
            moveTo(11f, 18.5f)
            curveTo(9.9f, 18.5f, 9f, 17.6f, 9f, 16.5f)
            curveTo(9f, 15.4f, 9.9f, 14.5f, 11f, 14.5f)
            curveTo(11.2f, 14.5f, 11.38f, 14.53f, 11.55f, 14.59f)
            lineTo(11.5f, 11.5f)
            curveTo(11.5f, 10.95f, 11.95f, 10.5f, 12.5f, 10.5f)
            curveTo(13.05f, 10.5f, 13.5f, 10.95f, 13.5f, 11.5f)
            curveTo(13.5f, 11.5f, 13.9f, 13.1f, 15.3f, 13.3f)
            curveTo(15.8f, 13.4f, 15.9f, 14f, 15.4f, 14.3f)
            curveTo(14.9f, 14.6f, 14.4f, 14.4f, 13.9f, 13.8f)
            curveTo(13.6f, 13.4f, 13.5f, 12.8f, 13.5f, 12.2f)
            lineTo(13.5f, 15.5f)
            curveTo(13.2f, 16.1f, 13.1f, 16.3f, 13f, 16.5f)
            curveTo(13f, 17.6f, 12.1f, 18.5f, 11f, 18.5f)
            close()
        }
    }.build()

    private fun icons(filled: Boolean): ImageVector = ImageVector.Builder(
        name = if (filled) "IconsFilled" else "Icons",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        val fill = if (filled) SolidColor(Black) else null
        val stroke = if (filled) null else SolidColor(Black)
        listOf(3f to 3f, 14.5f to 3f, 3f to 14.5f, 14.5f to 14.5f).forEach { (left, top) ->
            val right = left + 6.5f
            val bottom = top + 6.5f
            val radius = 2f
            path(
                fill = fill,
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(left + radius, top)
                lineTo(right - radius, top)
                quadTo(right, top, right, top + radius)
                lineTo(right, bottom - radius)
                quadTo(right, bottom, right - radius, bottom)
                lineTo(left + radius, bottom)
                quadTo(left, bottom, left, bottom - radius)
                lineTo(left, top + radius)
                quadTo(left, top, left + radius, top)
                close()
            }
        }
    }.build()

    private val Black = Color.Black
}
