package com.aeswox.zqon.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object ZyqonCustomIcons {
    private var _AccessibilityNew: ImageVector? = null
    val AccessibilityNew: ImageVector
        get() {
            if (_AccessibilityNew != null) return _AccessibilityNew!!
            _AccessibilityNew = ImageVector.Builder(
                name = "ZyqonAccessibilityNew",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.1f, 4.8f)
                arcTo(2.1f, 2.1f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 9.9f, y1 = 4.8f)
                arcTo(2.1f, 2.1f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 14.1f, y1 = 4.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.0f, 8.8f)
                curveTo(7.2f, 10.1f, 9.8f, 10.6f, 12.0f, 10.6f)
                curveTo(14.2f, 10.6f, 16.8f, 10.1f, 20.0f, 8.8f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 10.6f)
                lineTo(12.0f, 15.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.0f, 21.0f)
                lineTo(12.0f, 15.0f)
                lineTo(16.0f, 21.0f)
            }
            }.build()
            return _AccessibilityNew!!
        }

    private var _ArrowDown: ImageVector? = null
    val ArrowDown: ImageVector
        get() {
            if (_ArrowDown != null) return _ArrowDown!!
            _ArrowDown = ImageVector.Builder(
                name = "ZyqonArrowDown",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.0f, 9.0f)
                curveTo(6.0f, 9.0f, 10.4189f, 15.0f, 12.0f, 15.0f)
                curveTo(13.5812f, 15.0f, 18.0f, 9.0f, 18.0f, 9.0f)
            }
            }.build()
            return _ArrowDown!!
        }

    private var _ArrowForward: ImageVector? = null
    val ArrowForward: ImageVector
        get() {
            if (_ArrowForward != null) return _ArrowForward!!
            _ArrowForward = ImageVector.Builder(
                name = "ZyqonArrowForward",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 12.0f)
                lineTo(19.0f, 12.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.0f, 6.5f)
                curveTo(14.0f, 6.5f, 19.5f, 10.55f, 19.5f, 12.0f)
                curveTo(19.5f, 13.45f, 14.0f, 17.5f, 14.0f, 17.5f)
            }
            }.build()
            return _ArrowForward!!
        }

    private var _ArrowUp: ImageVector? = null
    val ArrowUp: ImageVector
        get() {
            if (_ArrowUp != null) return _ArrowUp!!
            _ArrowUp = ImageVector.Builder(
                name = "ZyqonArrowUp",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.0f, 15.0f)
                curveTo(6.0f, 15.0f, 10.4189f, 9.0f, 12.0f, 9.0f)
                curveTo(13.5812f, 9.0f, 18.0f, 15.0f, 18.0f, 15.0f)
            }
            }.build()
            return _ArrowUp!!
        }

    private var _Barbell: ImageVector? = null
    val Barbell: ImageVector
        get() {
            if (_Barbell != null) return _Barbell!!
            _Barbell = ImageVector.Builder(
                name = "ZyqonBarbell",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2.2f, 12.0f)
                lineTo(21.8f, 12.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 4.8f)
                lineTo(6.5f, 19.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.6f, 7.8f)
                lineTo(3.6f, 16.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17.5f, 4.8f)
                lineTo(17.5f, 19.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.4f, 7.8f)
                lineTo(20.4f, 16.2f)
            }
            }.build()
            return _Barbell!!
        }

    private var _Barcode: ImageVector? = null
    val Barcode: ImageVector
        get() {
            if (_Barcode != null) return _Barcode!!
            _Barcode = ImageVector.Builder(
                name = "ZyqonBarcode",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 8.0f)
                lineTo(3.5f, 6.0f)
                curveTo(3.5f, 4.4f, 4.4f, 3.5f, 6.0f, 3.5f)
                lineTo(8.0f, 3.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16.0f, 3.5f)
                lineTo(18.0f, 3.5f)
                curveTo(19.6f, 3.5f, 20.5f, 4.4f, 20.5f, 6.0f)
                lineTo(20.5f, 8.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.5f, 16.0f)
                lineTo(20.5f, 18.0f)
                curveTo(20.5f, 19.6f, 19.6f, 20.5f, 18.0f, 20.5f)
                lineTo(16.0f, 20.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.0f, 20.5f)
                lineTo(6.0f, 20.5f)
                curveTo(4.4f, 20.5f, 3.5f, 19.6f, 3.5f, 18.0f)
                lineTo(3.5f, 16.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.2f, 8.2f)
                lineTo(8.2f, 15.8f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 8.2f)
                lineTo(12.0f, 15.8f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.8f, 8.2f)
                lineTo(15.8f, 15.8f)
            }
            }.build()
            return _Barcode!!
        }

    private var _Bedtime: ImageVector? = null
    val Bedtime: ImageVector
        get() {
            if (_Bedtime != null) return _Bedtime!!
            _Bedtime = ImageVector.Builder(
                name = "ZyqonBedtime",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.5f, 14.6f)
                curveTo(18.1f, 15.1f, 16.6f, 15.1f, 15.1f, 14.5f)
                curveTo(11.9f, 13.3f, 10.3f, 9.8f, 11.5f, 6.6f)
                curveTo(12.0f, 5.3f, 12.8f, 4.3f, 13.9f, 3.6f)
                curveTo(9.6f, 3.4f, 5.7f, 6.1f, 4.3f, 10.2f)
                curveTo(2.7f, 14.9f, 5.2f, 20.0f, 9.9f, 21.5f)
                curveTo(14.1f, 22.8f, 18.6f, 20.7f, 20.3f, 16.7f)
                curveTo(20.7f, 15.8f, 20.3f, 14.3f, 19.5f, 14.6f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(18.1f, 5.2f)
                arcTo(1.3f, 1.3f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 15.5f, y1 = 5.2f)
                arcTo(1.3f, 1.3f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 18.1f, y1 = 5.2f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(21.25f, 9.2f)
                arcTo(1.05f, 1.05f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 19.15f, y1 = 9.2f)
                arcTo(1.05f, 1.05f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 21.25f, y1 = 9.2f)
                close()
            }
            }.build()
            return _Bedtime!!
        }

    private var _Bike: ImageVector? = null
    val Bike: ImageVector
        get() {
            if (_Bike != null) return _Bike!!
            _Bike = ImageVector.Builder(
                name = "ZyqonBike",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.6f, 16.5f)
                arcTo(3.6f, 3.6f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 2.4f, y1 = 16.5f)
                arcTo(3.6f, 3.6f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 9.6f, y1 = 16.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21.6f, 16.5f)
                arcTo(3.6f, 3.6f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 14.4f, y1 = 16.5f)
                arcTo(3.6f, 3.6f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 21.6f, y1 = 16.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.0f, 16.5f)
                lineTo(11.2f, 10.2f)
                lineTo(16.2f, 10.2f)
                lineTo(12.2f, 16.5f)
                lineTo(6.0f, 16.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11.2f, 10.2f)
                lineTo(9.8f, 7.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.2f, 7.0f)
                lineTo(11.4f, 7.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.0f, 16.5f)
                lineTo(15.4f, 7.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.6f, 7.2f)
                lineTo(17.4f, 7.2f)
                curveTo(18.4f, 7.2f, 18.8f, 8.0f, 18.2f, 8.8f)
            }
            }.build()
            return _Bike!!
        }

    private var _Bolt: ImageVector? = null
    val Bolt: ImageVector
        get() {
            if (_Bolt != null) return _Bolt!!
            _Bolt = ImageVector.Builder(
                name = "ZyqonBolt",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(13.2f, 2.8f)
                lineTo(5.5f, 13.0f)
                curveTo(5.1f, 13.5f, 5.45f, 14.2f, 6.1f, 14.2f)
                lineTo(11.5f, 14.2f)
                lineTo(10.8f, 21.2f)
                lineTo(18.5f, 11.0f)
                curveTo(18.9f, 10.5f, 18.55f, 9.8f, 17.9f, 9.8f)
                lineTo(12.5f, 9.8f)
                close()
            }
            }.build()
            return _Bolt!!
        }

    private var _BookmarkFilled: ImageVector? = null
    val BookmarkFilled: ImageVector
        get() {
            if (_BookmarkFilled != null) return _BookmarkFilled!!
            _BookmarkFilled = ImageVector.Builder(
                name = "ZyqonBookmarkFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(5.0f, 7.0f)
                curveTo(5.0f, 4.8f, 5.0f, 3.7f, 5.7f, 3.1f)
                curveTo(6.4f, 2.5f, 7.7f, 2.5f, 10.2f, 2.5f)
                lineTo(13.8f, 2.5f)
                curveTo(16.3f, 2.5f, 17.6f, 2.5f, 18.3f, 3.1f)
                curveTo(19.0f, 3.7f, 19.0f, 4.8f, 19.0f, 7.0f)
                lineTo(19.0f, 19.6f)
                curveTo(19.0f, 20.6f, 19.0f, 21.1f, 18.65f, 21.35f)
                curveTo(18.3f, 21.6f, 17.85f, 21.35f, 16.95f, 20.8f)
                lineTo(13.2f, 18.55f)
                curveTo(12.55f, 18.15f, 12.22f, 17.95f, 12.0f, 17.95f)
                curveTo(11.78f, 17.95f, 11.45f, 18.15f, 10.8f, 18.55f)
                lineTo(7.05f, 20.8f)
                curveTo(6.15f, 21.35f, 5.7f, 21.6f, 5.35f, 21.35f)
                curveTo(5.0f, 21.1f, 5.0f, 20.6f, 5.0f, 19.6f)
                close()
                moveTo(9.0f, 6.5f)
                curveTo(8.45f, 6.5f, 8.0f, 6.95f, 8.0f, 7.5f)
                lineTo(8.0f, 10.5f)
                curveTo(8.0f, 11.05f, 8.45f, 11.5f, 9.0f, 11.5f)
                curveTo(9.55f, 11.5f, 10.0f, 11.05f, 10.0f, 10.5f)
                lineTo(10.0f, 7.5f)
                curveTo(10.0f, 6.95f, 9.55f, 6.5f, 9.0f, 6.5f)
                close()
            }
            }.build()
            return _BookmarkFilled!!
        }

    private var _Bookmark: ImageVector? = null
    val Bookmark: ImageVector
        get() {
            if (_Bookmark != null) return _Bookmark!!
            _Bookmark = ImageVector.Builder(
                name = "ZyqonBookmark",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.0f, 7.0f)
                curveTo(5.0f, 4.8f, 5.0f, 3.7f, 5.7f, 3.1f)
                curveTo(6.4f, 2.5f, 7.7f, 2.5f, 10.2f, 2.5f)
                lineTo(13.8f, 2.5f)
                curveTo(16.3f, 2.5f, 17.6f, 2.5f, 18.3f, 3.1f)
                curveTo(19.0f, 3.7f, 19.0f, 4.8f, 19.0f, 7.0f)
                lineTo(19.0f, 19.6f)
                curveTo(19.0f, 20.6f, 19.0f, 21.1f, 18.65f, 21.35f)
                curveTo(18.3f, 21.6f, 17.85f, 21.35f, 16.95f, 20.8f)
                lineTo(13.2f, 18.55f)
                curveTo(12.55f, 18.15f, 12.22f, 17.95f, 12.0f, 17.95f)
                curveTo(11.78f, 17.95f, 11.45f, 18.15f, 10.8f, 18.55f)
                lineTo(7.05f, 20.8f)
                curveTo(6.15f, 21.35f, 5.7f, 21.6f, 5.35f, 21.35f)
                curveTo(5.0f, 21.1f, 5.0f, 20.6f, 5.0f, 19.6f)
                close()
            }
            }.build()
            return _Bookmark!!
        }

    private var _BoxingGlove: ImageVector? = null
    val BoxingGlove: ImageVector
        get() {
            if (_BoxingGlove != null) return _BoxingGlove!!
            _BoxingGlove = ImageVector.Builder(
                name = "ZyqonBoxingGlove",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 16.0f)
                lineTo(7.5f, 10.2f)
                curveTo(7.5f, 6.0f, 10.0f, 3.8f, 13.8f, 3.8f)
                curveTo(17.8f, 3.8f, 20.0f, 6.5f, 19.8f, 10.8f)
                curveTo(19.7f, 13.6f, 18.2f, 15.2f, 16.8f, 16.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 15.6f)
                curveTo(4.8f, 15.4f, 3.8f, 13.5f, 4.1f, 11.4f)
                curveTo(4.4f, 9.6f, 5.8f, 9.0f, 7.5f, 9.6f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11.5f, 8.8f)
                curveTo(13.5f, 8.6f, 15.2f, 9.5f, 16.0f, 11.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 16.0f)
                lineTo(16.8f, 16.0f)
                lineTo(16.5f, 19.2f)
                curveTo(16.4f, 20.0f, 15.7f, 20.5f, 14.8f, 20.5f)
                lineTo(9.5f, 20.5f)
                curveTo(8.5f, 20.5f, 7.8f, 20.0f, 7.7f, 19.2f)
                lineTo(7.5f, 16.0f)
                close()
            }
            }.build()
            return _BoxingGlove!!
        }

    private var _Cable: ImageVector? = null
    val Cable: ImageVector
        get() {
            if (_Cable != null) return _Cable!!
            _Cable = ImageVector.Builder(
                name = "ZyqonCable",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 3.5f)
                lineTo(19.5f, 3.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 3.5f)
                lineTo(12.0f, 5.4f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.4f, 7.8f)
                arcTo(2.4f, 2.4f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 9.6f, y1 = 7.8f)
                arcTo(2.4f, 2.4f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 14.4f, y1 = 7.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 10.2f)
                lineTo(12.0f, 14.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 14.2f)
                lineTo(7.6f, 18.6f)
                curveTo(7.0f, 19.2f, 7.4f, 20.2f, 8.3f, 20.2f)
                lineTo(15.7f, 20.2f)
                curveTo(16.6f, 20.2f, 17.0f, 19.2f, 16.4f, 18.6f)
                lineTo(12.0f, 14.2f)
                close()
            }
            }.build()
            return _Cable!!
        }

    private var _CalendarMonth: ImageVector? = null
    val CalendarMonth: ImageVector
        get() {
            if (_CalendarMonth != null) return _CalendarMonth!!
            _CalendarMonth = ImageVector.Builder(
                name = "ZyqonCalendarMonth",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 4.5f)
                lineTo(16.3f, 4.5f)
                curveTo(18.904f, 4.5f, 20.5f, 6.096f, 20.5f, 8.7f)
                lineTo(20.5f, 16.3f)
                curveTo(20.5f, 18.904f, 18.904f, 20.5f, 16.3f, 20.5f)
                lineTo(7.7f, 20.5f)
                curveTo(5.096f, 20.5f, 3.5f, 18.904f, 3.5f, 16.3f)
                lineTo(3.5f, 8.7f)
                curveTo(3.5f, 6.096f, 5.096f, 4.5f, 7.7f, 4.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.0f, 2.5f)
                lineTo(8.0f, 5.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16.0f, 2.5f)
                lineTo(16.0f, 5.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.0f, 9.5f)
                lineTo(20.0f, 9.5f)
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(9.15f, 13.0f)
                arcTo(1.15f, 1.15f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 6.85f, y1 = 13.0f)
                arcTo(1.15f, 1.15f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 9.15f, y1 = 13.0f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(13.15f, 13.0f)
                arcTo(1.15f, 1.15f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 10.85f, y1 = 13.0f)
                arcTo(1.15f, 1.15f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 13.15f, y1 = 13.0f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(17.15f, 13.0f)
                arcTo(1.15f, 1.15f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 14.85f, y1 = 13.0f)
                arcTo(1.15f, 1.15f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 17.15f, y1 = 13.0f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(9.15f, 16.8f)
                arcTo(1.15f, 1.15f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 6.85f, y1 = 16.8f)
                arcTo(1.15f, 1.15f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 9.15f, y1 = 16.8f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(13.15f, 16.8f)
                arcTo(1.15f, 1.15f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 10.85f, y1 = 16.8f)
                arcTo(1.15f, 1.15f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 13.15f, y1 = 16.8f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(17.15f, 16.8f)
                arcTo(1.15f, 1.15f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 14.85f, y1 = 16.8f)
                arcTo(1.15f, 1.15f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 17.15f, y1 = 16.8f)
                close()
            }
            }.build()
            return _CalendarMonth!!
        }

    private var _CalendarToday: ImageVector? = null
    val CalendarToday: ImageVector
        get() {
            if (_CalendarToday != null) return _CalendarToday!!
            _CalendarToday = ImageVector.Builder(
                name = "ZyqonCalendarToday",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 4.5f)
                lineTo(16.3f, 4.5f)
                curveTo(18.904f, 4.5f, 20.5f, 6.096f, 20.5f, 8.7f)
                lineTo(20.5f, 16.3f)
                curveTo(20.5f, 18.904f, 18.904f, 20.5f, 16.3f, 20.5f)
                lineTo(7.7f, 20.5f)
                curveTo(5.096f, 20.5f, 3.5f, 18.904f, 3.5f, 16.3f)
                lineTo(3.5f, 8.7f)
                curveTo(3.5f, 6.096f, 5.096f, 4.5f, 7.7f, 4.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.0f, 2.5f)
                lineTo(8.0f, 5.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16.0f, 2.5f)
                lineTo(16.0f, 5.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.0f, 9.5f)
                lineTo(20.0f, 9.5f)
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(9.4f, 12.5f)
                lineTo(10.1f, 12.5f)
                curveTo(11.03f, 12.5f, 11.6f, 13.07f, 11.6f, 14.0f)
                lineTo(11.6f, 15.4f)
                curveTo(11.6f, 16.33f, 11.03f, 16.9f, 10.1f, 16.9f)
                lineTo(8.7f, 16.9f)
                curveTo(7.77f, 16.9f, 7.2f, 16.33f, 7.2f, 15.4f)
                lineTo(7.2f, 14.0f)
                curveTo(7.2f, 13.07f, 7.77f, 12.5f, 8.7f, 12.5f)
                close()
            }
            }.build()
            return _CalendarToday!!
        }

    private var _CheckCircle: ImageVector? = null
    val CheckCircle: ImageVector
        get() {
            if (_CheckCircle != null) return _CheckCircle!!
            _CheckCircle = ImageVector.Builder(
                name = "ZyqonCheckCircle",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(21.5f, 12.0f)
                arcTo(9.5f, 9.5f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 2.5f, y1 = 12.0f)
                arcTo(9.5f, 9.5f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 21.5f, y1 = 12.0f)
                close()
                moveTo(8.3f, 11.4f)
                curveTo(7.9f, 11.0f, 7.25f, 11.0f, 6.85f, 11.4f)
                curveTo(6.45f, 11.8f, 6.45f, 12.45f, 6.85f, 12.85f)
                lineTo(9.8f, 15.8f)
                curveTo(10.2f, 16.2f, 10.85f, 16.2f, 11.25f, 15.8f)
                lineTo(17.15f, 9.9f)
                curveTo(17.55f, 9.5f, 17.55f, 8.85f, 17.15f, 8.45f)
                curveTo(16.75f, 8.05f, 16.1f, 8.05f, 15.7f, 8.45f)
                lineTo(10.52f, 13.62f)
                close()
            }
            }.build()
            return _CheckCircle!!
        }

    private var _Check: ImageVector? = null
    val Check: ImageVector
        get() {
            if (_Check != null) return _Check!!
            _Check = ImageVector.Builder(
                name = "ZyqonCheck",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.0f, 12.5f)
                lineTo(9.5f, 17.0f)
                lineTo(19.0f, 7.5f)
            }
            }.build()
            return _Check!!
        }

    private var _ChevronRight: ImageVector? = null
    val ChevronRight: ImageVector
        get() {
            if (_ChevronRight != null) return _ChevronRight!!
            _ChevronRight = ImageVector.Builder(
                name = "ZyqonChevronRight",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.0f, 6.0f)
                curveTo(9.0f, 6.0f, 15.0f, 10.4189f, 15.0f, 12.0f)
                curveTo(15.0f, 13.5812f, 9.0f, 18.0f, 9.0f, 18.0f)
            }
            }.build()
            return _ChevronRight!!
        }

    private var _Close: ImageVector? = null
    val Close: ImageVector
        get() {
            if (_Close != null) return _Close!!
            _Close = ImageVector.Builder(
                name = "ZyqonClose",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 6.5f)
                lineTo(17.5f, 17.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17.5f, 6.5f)
                lineTo(6.5f, 17.5f)
            }
            }.build()
            return _Close!!
        }

    private var _Core: ImageVector? = null
    val Core: ImageVector
        get() {
            if (_Core != null) return _Core!!
            _Core = ImageVector.Builder(
                name = "ZyqonCore",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 3.5f)
                lineTo(14.5f, 3.5f)
                curveTo(17.29f, 3.5f, 19.0f, 5.21f, 19.0f, 8.0f)
                lineTo(19.0f, 16.0f)
                curveTo(19.0f, 18.79f, 17.29f, 20.5f, 14.5f, 20.5f)
                lineTo(9.5f, 20.5f)
                curveTo(6.71f, 20.5f, 5.0f, 18.79f, 5.0f, 16.0f)
                lineTo(5.0f, 8.0f)
                curveTo(5.0f, 5.21f, 6.71f, 3.5f, 9.5f, 3.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 6.8f)
                lineTo(12.0f, 17.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.0f, 10.0f)
                curveTo(10.0f, 10.8f, 14.0f, 10.8f, 16.0f, 10.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.0f, 14.2f)
                curveTo(10.0f, 15.0f, 14.0f, 15.0f, 16.0f, 14.2f)
            }
            }.build()
            return _Core!!
        }

    private var _DirectionsRun: ImageVector? = null
    val DirectionsRun: ImageVector
        get() {
            if (_DirectionsRun != null) return _DirectionsRun!!
            _DirectionsRun = ImageVector.Builder(
                name = "ZyqonDirectionsRun",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16.8f, 5.0f)
                arcTo(2.0f, 2.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 12.8f, y1 = 5.0f)
                arcTo(2.0f, 2.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 16.8f, y1 = 5.0f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.5f, 9.2f)
                lineTo(10.2f, 14.0f)
                lineTo(5.0f, 16.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.8f, 13.5f)
                lineTo(14.5f, 16.0f)
                lineTo(14.0f, 21.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.0f, 11.5f)
                lineTo(10.2f, 9.2f)
                lineTo(14.2f, 9.6f)
                lineTo(17.5f, 11.8f)
            }
            }.build()
            return _DirectionsRun!!
        }

    private var _Flame: ImageVector? = null
    val Flame: ImageVector
        get() {
            if (_Flame != null) return _Flame!!
            _Flame = ImageVector.Builder(
                name = "ZyqonFlame",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.5f, 2.8f)
                curveTo(12.5f, 2.8f, 18.8f, 7.5f, 18.8f, 13.8f)
                curveTo(18.8f, 17.9f, 15.8f, 21.2f, 12.0f, 21.2f)
                curveTo(8.2f, 21.2f, 5.2f, 17.9f, 5.2f, 13.8f)
                curveTo(5.2f, 11.2f, 6.3f, 9.0f, 7.9f, 7.6f)
                curveTo(8.1f, 9.4f, 9.0f, 10.5f, 9.9f, 10.5f)
                curveTo(9.7f, 7.4f, 11.1f, 4.5f, 12.5f, 2.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 12.4f)
                curveTo(13.2f, 13.6f, 14.3f, 14.8f, 14.3f, 16.4f)
                curveTo(14.3f, 17.8f, 13.3f, 18.8f, 12.0f, 18.8f)
                curveTo(10.7f, 18.8f, 9.7f, 17.8f, 9.7f, 16.4f)
                curveTo(9.7f, 14.8f, 10.8f, 13.6f, 12.0f, 12.4f)
                close()
            }
            }.build()
            return _Flame!!
        }

    private var _Footsteps: ImageVector? = null
    val Footsteps: ImageVector
        get() {
            if (_Footsteps != null) return _Footsteps!!
            _Footsteps = ImageVector.Builder(
                name = "ZyqonFootsteps",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 3.0f)
                curveTo(5.7f, 3.0f, 4.6f, 4.8f, 4.9f, 7.2f)
                curveTo(5.1f, 8.8f, 6.0f, 9.8f, 7.4f, 9.8f)
                curveTo(8.8f, 9.8f, 9.6f, 8.5f, 9.6f, 6.6f)
                curveTo(9.6f, 4.5f, 8.9f, 3.0f, 7.5f, 3.0f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 12.6f)
                curveTo(6.2f, 12.6f, 5.6f, 13.5f, 5.8f, 14.7f)
                curveTo(6.0f, 15.6f, 6.7f, 16.2f, 7.5f, 16.2f)
                curveTo(8.3f, 16.2f, 8.9f, 15.6f, 9.1f, 14.7f)
                curveTo(9.3f, 13.5f, 8.7f, 12.6f, 7.5f, 12.6f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16.5f, 7.8f)
                curveTo(14.7f, 7.8f, 14.0f, 9.6f, 14.3f, 12.0f)
                curveTo(14.5f, 13.6f, 15.4f, 14.6f, 16.8f, 14.6f)
                curveTo(18.2f, 14.6f, 19.0f, 13.3f, 19.0f, 11.4f)
                curveTo(19.0f, 9.3f, 18.3f, 7.8f, 16.5f, 7.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16.5f, 17.4f)
                curveTo(15.2f, 17.4f, 14.6f, 18.3f, 14.8f, 19.5f)
                curveTo(15.0f, 20.4f, 15.7f, 21.0f, 16.5f, 21.0f)
                curveTo(17.3f, 21.0f, 17.9f, 20.4f, 18.1f, 19.5f)
                curveTo(18.3f, 18.3f, 17.7f, 17.4f, 16.5f, 17.4f)
                close()
            }
            }.build()
            return _Footsteps!!
        }

    private var _Grappling: ImageVector? = null
    val Grappling: ImageVector
        get() {
            if (_Grappling != null) return _Grappling!!
            _Grappling = ImageVector.Builder(
                name = "ZyqonGrappling",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(13.0f, 13.0f)
                curveTo(11.0f, 15.0f, 7.5f, 15.0f, 5.5f, 13.0f)
                curveTo(3.5f, 11.0f, 3.5f, 7.5f, 5.5f, 5.5f)
                curveTo(7.5f, 3.5f, 11.0f, 3.5f, 13.0f, 5.5f)
                curveTo(14.3f, 6.8f, 14.7f, 8.7f, 14.3f, 10.4f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11.0f, 11.0f)
                curveTo(13.0f, 9.0f, 16.5f, 9.0f, 18.5f, 11.0f)
                curveTo(20.5f, 13.0f, 20.5f, 16.5f, 18.5f, 18.5f)
                curveTo(16.5f, 20.5f, 13.0f, 20.5f, 11.0f, 18.5f)
                curveTo(9.7f, 17.2f, 9.3f, 15.3f, 9.7f, 13.6f)
            }
            }.build()
            return _Grappling!!
        }

    private var _JumpRope: ImageVector? = null
    val JumpRope: ImageVector
        get() {
            if (_JumpRope != null) return _JumpRope!!
            _JumpRope = ImageVector.Builder(
                name = "ZyqonJumpRope",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.4f, 13.5f)
                curveTo(5.6f, 6.2f, 8.2f, 3.5f, 12.0f, 3.5f)
                curveTo(15.8f, 3.5f, 18.4f, 6.2f, 18.6f, 13.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.4f, 13.5f)
                lineTo(3.8f, 20.4f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.6f, 15.4f)
                lineTo(6.6f, 16.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.6f, 13.5f)
                lineTo(20.2f, 20.4f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17.4f, 16.0f)
                lineTo(20.4f, 15.4f)
            }
            }.build()
            return _JumpRope!!
        }

    private var _Kettlebell: ImageVector? = null
    val Kettlebell: ImageVector
        get() {
            if (_Kettlebell != null) return _Kettlebell!!
            _Kettlebell = ImageVector.Builder(
                name = "ZyqonKettlebell",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.5f, 9.2f)
                lineTo(8.5f, 6.8f)
                curveTo(8.5f, 4.5f, 10.0f, 3.5f, 12.0f, 3.5f)
                curveTo(14.0f, 3.5f, 15.5f, 4.5f, 15.5f, 6.8f)
                lineTo(15.5f, 9.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 9.2f)
                lineTo(16.5f, 9.2f)
                curveTo(18.6f, 9.9f, 19.6f, 12.3f, 19.6f, 15.0f)
                curveTo(19.6f, 18.4f, 17.6f, 20.5f, 14.5f, 20.5f)
                lineTo(9.5f, 20.5f)
                curveTo(6.4f, 20.5f, 4.4f, 18.4f, 4.4f, 15.0f)
                curveTo(4.4f, 12.3f, 5.4f, 9.9f, 7.5f, 9.2f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.5f, 14.8f)
                lineTo(14.5f, 14.8f)
            }
            }.build()
            return _Kettlebell!!
        }

    private var _Machine: ImageVector? = null
    val Machine: ImageVector
        get() {
            if (_Machine != null) return _Machine!!
            _Machine = ImageVector.Builder(
                name = "ZyqonMachine",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.75f, 3.5f)
                lineTo(13.9f, 3.5f)
                curveTo(15.512f, 3.5f, 16.5f, 4.488f, 16.5f, 6.1f)
                lineTo(16.5f, 17.9f)
                curveTo(16.5f, 19.512f, 15.512f, 20.5f, 13.9f, 20.5f)
                lineTo(7.6f, 20.5f)
                curveTo(5.988f, 20.5f, 5.0f, 19.512f, 5.0f, 17.9f)
                lineTo(5.0f, 6.1f)
                curveTo(5.0f, 4.488f, 5.988f, 3.5f, 7.6f, 3.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.0f, 8.0f)
                lineTo(16.5f, 8.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.0f, 12.5f)
                lineTo(16.5f, 12.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.0f, 16.8f)
                lineTo(16.5f, 16.8f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16.5f, 12.5f)
                lineTo(20.2f, 12.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.2f, 10.8f)
                lineTo(20.2f, 14.2f)
            }
            }.build()
            return _Machine!!
        }

    private var _MartialArts: ImageVector? = null
    val MartialArts: ImageVector
        get() {
            if (_MartialArts != null) return _MartialArts!!
            _MartialArts = ImageVector.Builder(
                name = "ZyqonMartialArts",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.6f, 4.0f)
                lineTo(9.8f, 4.0f)
                lineTo(12.0f, 8.6f)
                lineTo(14.2f, 4.0f)
                lineTo(16.4f, 4.0f)
                lineTo(21.0f, 7.6f)
                lineTo(19.2f, 11.4f)
                lineTo(17.0f, 10.2f)
                lineTo(17.0f, 19.4f)
                curveTo(17.0f, 20.1f, 16.4f, 20.6f, 15.6f, 20.6f)
                lineTo(8.4f, 20.6f)
                curveTo(7.6f, 20.6f, 7.0f, 20.1f, 7.0f, 19.4f)
                lineTo(7.0f, 10.2f)
                lineTo(4.8f, 11.4f)
                lineTo(3.0f, 7.6f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.2f, 13.8f)
                lineTo(16.8f, 13.8f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11.6f, 13.8f)
                lineTo(9.6f, 17.6f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.4f, 13.8f)
                lineTo(14.4f, 17.6f)
            }
            }.build()
            return _MartialArts!!
        }

    private var _MartialWeapons: ImageVector? = null
    val MartialWeapons: ImageVector
        get() {
            if (_MartialWeapons != null) return _MartialWeapons!!
            _MartialWeapons = ImageVector.Builder(
                name = "ZyqonMartialWeapons",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.4f, 19.6f)
                lineTo(19.8f, 4.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.4f, 14.6f)
                lineTo(9.4f, 18.6f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.6f, 19.6f)
                lineTo(14.2f, 14.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.8f, 9.8f)
                lineTo(4.2f, 4.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.6f, 18.6f)
                lineTo(18.6f, 14.6f)
            }
            }.build()
            return _MartialWeapons!!
        }

    private var _MedicineBall: ImageVector? = null
    val MedicineBall: ImageVector
        get() {
            if (_MedicineBall != null) return _MedicineBall!!
            _MedicineBall = ImageVector.Builder(
                name = "ZyqonMedicineBall",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20.8f, 12.0f)
                arcTo(8.8f, 8.8f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 3.2f, y1 = 12.0f)
                arcTo(8.8f, 8.8f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 20.8f, y1 = 12.0f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.6f, 4.4f)
                curveTo(10.2f, 8.2f, 10.2f, 15.8f, 7.6f, 19.6f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16.4f, 4.4f)
                curveTo(13.8f, 8.2f, 13.8f, 15.8f, 16.4f, 19.6f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.3f, 12.0f)
                lineTo(20.7f, 12.0f)
            }
            }.build()
            return _MedicineBall!!
        }

    private var _MindfulnessFilled: ImageVector? = null
    val MindfulnessFilled: ImageVector
        get() {
            if (_MindfulnessFilled != null) return _MindfulnessFilled!!
            _MindfulnessFilled = ImageVector.Builder(
                name = "ZyqonMindfulnessFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(12.0f, 3.4f)
                curveTo(14.6f, 6.2f, 15.3f, 9.9f, 14.4f, 13.3f)
                curveTo(13.8f, 15.5f, 12.9f, 16.9f, 12.0f, 17.8f)
                curveTo(11.1f, 16.9f, 10.2f, 15.5f, 9.6f, 13.3f)
                curveTo(8.7f, 9.9f, 9.4f, 6.2f, 12.0f, 3.4f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(8.2f, 16.8f)
                curveTo(4.9f, 16.5f, 3.1f, 13.9f, 2.9f, 9.5f)
                curveTo(5.5f, 9.5f, 7.4f, 11.0f, 8.6f, 13.5f)
                curveTo(9.0f, 14.5f, 8.9f, 15.9f, 8.2f, 16.8f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(15.8f, 16.8f)
                curveTo(19.1f, 16.5f, 20.9f, 13.9f, 21.1f, 9.5f)
                curveTo(18.5f, 9.5f, 16.6f, 11.0f, 15.4f, 13.5f)
                curveTo(15.0f, 14.5f, 15.1f, 15.9f, 15.8f, 16.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.2f, 20.0f)
                curveTo(8.8f, 19.3f, 15.2f, 19.3f, 18.8f, 20.0f)
            }
            }.build()
            return _MindfulnessFilled!!
        }

    private var _Mindfulness: ImageVector? = null
    val Mindfulness: ImageVector
        get() {
            if (_Mindfulness != null) return _Mindfulness!!
            _Mindfulness = ImageVector.Builder(
                name = "ZyqonMindfulness",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 3.8f)
                curveTo(14.4f, 6.4f, 15.0f, 9.8f, 14.1f, 13.0f)
                curveTo(13.6f, 14.9f, 12.7f, 16.2f, 12.0f, 17.0f)
                curveTo(11.3f, 16.2f, 10.4f, 14.9f, 9.9f, 13.0f)
                curveTo(9.0f, 9.8f, 9.6f, 6.4f, 12.0f, 3.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.4f, 16.5f)
                curveTo(5.4f, 16.2f, 3.5f, 13.8f, 3.2f, 9.8f)
                curveTo(5.5f, 9.9f, 7.3f, 11.1f, 8.5f, 13.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.6f, 16.5f)
                curveTo(18.6f, 16.2f, 20.5f, 13.8f, 20.8f, 9.8f)
                curveTo(18.5f, 9.9f, 16.7f, 11.1f, 15.5f, 13.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.5f, 19.8f)
                curveTo(8.8f, 19.2f, 15.2f, 19.2f, 18.5f, 19.8f)
            }
            }.build()
            return _Mindfulness!!
        }

    private var _Notifications: ImageVector? = null
    val Notifications: ImageVector
        get() {
            if (_Notifications != null) return _Notifications!!
            _Notifications = ImageVector.Builder(
                name = "ZyqonNotifications",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.0f, 15.5f)
                curveTo(5.0f, 15.5f, 4.5f, 16.0f, 4.5f, 16.75f)
                curveTo(4.5f, 17.5f, 5.0f, 18.0f, 6.0f, 18.0f)
                lineTo(18.0f, 18.0f)
                curveTo(19.0f, 18.0f, 19.5f, 17.5f, 19.5f, 16.75f)
                curveTo(19.5f, 16.0f, 19.0f, 15.5f, 18.0f, 15.5f)
                curveTo(17.5f, 14.5f, 17.5f, 13.0f, 17.5f, 10.2f)
                curveTo(17.5f, 7.05f, 15.1f, 4.5f, 12.0f, 4.5f)
                curveTo(8.9f, 4.5f, 6.5f, 7.05f, 6.5f, 10.2f)
                curveTo(6.5f, 13.0f, 6.5f, 14.5f, 6.0f, 15.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.0f, 18.2f)
                curveTo(10.35f, 19.65f, 11.1f, 20.5f, 12.0f, 20.5f)
                curveTo(12.9f, 20.5f, 13.65f, 19.65f, 14.0f, 18.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 3.0f)
                lineTo(12.0f, 4.5f)
            }
            }.build()
            return _Notifications!!
        }

    private var _NutritionFilled: ImageVector? = null
    val NutritionFilled: ImageVector
        get() {
            if (_NutritionFilled != null) return _NutritionFilled!!
            _NutritionFilled = ImageVector.Builder(
                name = "ZyqonNutritionFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(4.5f, 4.0f)
                curveTo(4.5f, 3.3f, 5.0f, 2.8f, 5.6f, 2.8f)
                curveTo(6.2f, 2.8f, 6.6f, 3.3f, 6.6f, 4.0f)
                lineTo(6.6f, 8.2f)
                lineTo(7.2f, 8.2f)
                lineTo(7.2f, 4.0f)
                curveTo(7.2f, 3.3f, 7.6f, 2.8f, 8.2f, 2.8f)
                curveTo(8.8f, 2.8f, 9.2f, 3.3f, 9.2f, 4.0f)
                lineTo(9.2f, 8.2f)
                lineTo(9.8f, 8.2f)
                lineTo(9.8f, 4.0f)
                curveTo(9.8f, 3.3f, 10.2f, 2.8f, 10.8f, 2.8f)
                curveTo(11.4f, 2.8f, 11.9f, 3.3f, 11.9f, 4.0f)
                lineTo(11.9f, 8.8f)
                curveTo(11.9f, 11.2f, 10.5f, 12.8f, 9.3f, 13.2f)
                lineTo(9.3f, 20.2f)
                curveTo(9.3f, 21.0f, 8.8f, 21.5f, 8.2f, 21.5f)
                curveTo(7.6f, 21.5f, 7.1f, 21.0f, 7.1f, 20.2f)
                lineTo(7.1f, 13.2f)
                curveTo(5.9f, 12.8f, 4.5f, 11.2f, 4.5f, 8.8f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(18.2f, 2.8f)
                curveTo(14.6f, 3.6f, 13.5f, 7.4f, 13.5f, 11.8f)
                curveTo(13.5f, 14.0f, 14.5f, 15.2f, 16.3f, 15.2f)
                lineTo(16.9f, 15.2f)
                lineTo(16.9f, 20.2f)
                curveTo(16.9f, 21.0f, 17.5f, 21.5f, 18.2f, 21.5f)
                curveTo(18.9f, 21.5f, 19.5f, 21.0f, 19.5f, 20.2f)
                lineTo(19.5f, 4.2f)
                curveTo(19.5f, 3.1f, 18.9f, 2.6f, 18.2f, 2.8f)
                close()
            }
            }.build()
            return _NutritionFilled!!
        }

    private var _Nutrition: ImageVector? = null
    val Nutrition: ImageVector
        get() {
            if (_Nutrition != null) return _Nutrition!!
            _Nutrition = ImageVector.Builder(
                name = "ZyqonNutrition",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.5f, 3.5f)
                lineTo(5.5f, 9.0f)
                curveTo(5.5f, 10.9f, 6.6f, 12.0f, 8.0f, 12.0f)
                curveTo(9.4f, 12.0f, 10.5f, 10.9f, 10.5f, 9.0f)
                lineTo(10.5f, 3.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.0f, 3.5f)
                lineTo(8.0f, 20.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.0f, 3.5f)
                curveTo(15.0f, 4.2f, 14.0f, 7.5f, 14.0f, 11.5f)
                curveTo(14.0f, 13.5f, 14.8f, 14.5f, 16.5f, 14.5f)
                lineTo(18.0f, 14.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.0f, 14.5f)
                lineTo(18.0f, 20.5f)
            }
            }.build()
            return _Nutrition!!
        }

    private var _ProfileFilled: ImageVector? = null
    val ProfileFilled: ImageVector
        get() {
            if (_ProfileFilled != null) return _ProfileFilled!!
            _ProfileFilled = ImageVector.Builder(
                name = "ZyqonProfileFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(16.2f, 7.5f)
                arcTo(4.2f, 4.2f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 7.8f, y1 = 7.5f)
                arcTo(4.2f, 4.2f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 16.2f, y1 = 7.5f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(4.0f, 19.4f)
                curveTo(4.0f, 15.9f, 7.3f, 13.5f, 12.0f, 13.5f)
                curveTo(16.7f, 13.5f, 20.0f, 15.9f, 20.0f, 19.4f)
                curveTo(20.0f, 20.6f, 19.0f, 21.5f, 17.7f, 21.5f)
                lineTo(6.3f, 21.5f)
                curveTo(5.0f, 21.5f, 4.0f, 20.6f, 4.0f, 19.4f)
                close()
            }
            }.build()
            return _ProfileFilled!!
        }

    private var _Profile: ImageVector? = null
    val Profile: ImageVector
        get() {
            if (_Profile != null) return _Profile!!
            _Profile = ImageVector.Builder(
                name = "ZyqonProfile",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.8f, 7.5f)
                arcTo(3.8f, 3.8f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 8.2f, y1 = 7.5f)
                arcTo(3.8f, 3.8f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 15.8f, y1 = 7.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 19.5f)
                curveTo(4.5f, 16.3f, 7.6f, 14.0f, 12.0f, 14.0f)
                curveTo(16.4f, 14.0f, 19.5f, 16.3f, 19.5f, 19.5f)
                curveTo(19.5f, 20.4f, 18.8f, 21.0f, 17.8f, 21.0f)
                lineTo(6.2f, 21.0f)
                curveTo(5.2f, 21.0f, 4.5f, 20.4f, 4.5f, 19.5f)
                close()
            }
            }.build()
            return _Profile!!
        }

    private var _PullupBar: ImageVector? = null
    val PullupBar: ImageVector
        get() {
            if (_PullupBar != null) return _PullupBar!!
            _PullupBar = ImageVector.Builder(
                name = "ZyqonPullupBar",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.0f, 5.0f)
                lineTo(21.0f, 5.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.2f, 5.0f)
                lineTo(3.4f, 20.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18.8f, 5.0f)
                lineTo(20.6f, 20.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.8f, 5.0f)
                lineTo(8.8f, 10.6f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.2f, 5.0f)
                lineTo(15.2f, 10.6f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.8f, 12.8f)
                arcTo(2.0f, 2.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 6.8f, y1 = 12.8f)
                arcTo(2.0f, 2.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 10.8f, y1 = 12.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17.2f, 12.8f)
                arcTo(2.0f, 2.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 13.2f, y1 = 12.8f)
                arcTo(2.0f, 2.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 17.2f, y1 = 12.8f)
                close()
            }
            }.build()
            return _PullupBar!!
        }

    private var _PunchingBag: ImageVector? = null
    val PunchingBag: ImageVector
        get() {
            if (_PunchingBag != null) return _PunchingBag!!
            _PunchingBag = ImageVector.Builder(
                name = "ZyqonPunchingBag",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 2.5f)
                lineTo(12.0f, 4.8f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.2f, 7.6f)
                lineTo(12.0f, 4.8f)
                lineTo(14.8f, 7.6f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 7.6f)
                lineTo(13.7f, 7.6f)
                curveTo(15.436f, 7.6f, 16.5f, 8.664f, 16.5f, 10.4f)
                lineTo(16.5f, 18.2f)
                curveTo(16.5f, 19.936f, 15.436f, 21.0f, 13.7f, 21.0f)
                lineTo(10.3f, 21.0f)
                curveTo(8.564f, 21.0f, 7.5f, 19.936f, 7.5f, 18.2f)
                lineTo(7.5f, 10.4f)
                curveTo(7.5f, 8.664f, 8.564f, 7.6f, 10.3f, 7.6f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 11.5f)
                lineTo(16.5f, 11.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 17.2f)
                lineTo(16.5f, 17.2f)
            }
            }.build()
            return _PunchingBag!!
        }

    private var _RadioUnchecked: ImageVector? = null
    val RadioUnchecked: ImageVector
        get() {
            if (_RadioUnchecked != null) return _RadioUnchecked!!
            _RadioUnchecked = ImageVector.Builder(
                name = "ZyqonRadioUnchecked",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21.0f, 12.0f)
                arcTo(9.0f, 9.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 3.0f, y1 = 12.0f)
                arcTo(9.0f, 9.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 21.0f, y1 = 12.0f)
                close()
            }
            }.build()
            return _RadioUnchecked!!
        }

    private var _Remove: ImageVector? = null
    val Remove: ImageVector
        get() {
            if (_Remove != null) return _Remove!!
            _Remove = ImageVector.Builder(
                name = "ZyqonRemove",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.0f, 12.0f)
                lineTo(19.0f, 12.0f)
            }
            }.build()
            return _Remove!!
        }

    private var _ResistanceBand: ImageVector? = null
    val ResistanceBand: ImageVector
        get() {
            if (_ResistanceBand != null) return _ResistanceBand!!
            _ResistanceBand = ImageVector.Builder(
                name = "ZyqonResistanceBand",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.8f, 6.8f)
                lineTo(4.8f, 6.8f)
                curveTo(3.4f, 6.8f, 3.0f, 8.8f, 3.0f, 12.0f)
                curveTo(3.0f, 15.2f, 3.4f, 17.2f, 4.8f, 17.2f)
                lineTo(6.8f, 17.2f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17.2f, 6.8f)
                lineTo(19.2f, 6.8f)
                curveTo(20.6f, 6.8f, 21.0f, 8.8f, 21.0f, 12.0f)
                curveTo(21.0f, 15.2f, 20.6f, 17.2f, 19.2f, 17.2f)
                lineTo(17.2f, 17.2f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.0f, 9.6f)
                lineTo(17.0f, 9.6f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.0f, 14.4f)
                lineTo(17.0f, 14.4f)
            }
            }.build()
            return _ResistanceBand!!
        }

    private var _Scale: ImageVector? = null
    val Scale: ImageVector
        get() {
            if (_Scale != null) return _Scale!!
            _Scale = ImageVector.Builder(
                name = "ZyqonScale",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 3.5f)
                lineTo(16.0f, 3.5f)
                curveTo(18.79f, 3.5f, 20.5f, 5.21f, 20.5f, 8.0f)
                lineTo(20.5f, 16.0f)
                curveTo(20.5f, 18.79f, 18.79f, 20.5f, 16.0f, 20.5f)
                lineTo(8.0f, 20.5f)
                curveTo(5.21f, 20.5f, 3.5f, 18.79f, 3.5f, 16.0f)
                lineTo(3.5f, 8.0f)
                curveTo(3.5f, 5.21f, 5.21f, 3.5f, 8.0f, 3.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 10.5f)
                curveTo(9.2f, 8.0f, 14.8f, 8.0f, 16.5f, 10.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 12.2f)
                lineTo(13.8f, 8.8f)
            }
            }.build()
            return _Scale!!
        }

    private var _Schedule: ImageVector? = null
    val Schedule: ImageVector
        get() {
            if (_Schedule != null) return _Schedule!!
            _Schedule = ImageVector.Builder(
                name = "ZyqonSchedule",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21.0f, 12.0f)
                arcTo(9.0f, 9.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 3.0f, y1 = 12.0f)
                arcTo(9.0f, 9.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 21.0f, y1 = 12.0f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 7.5f)
                lineTo(12.0f, 12.0f)
                lineTo(15.0f, 14.0f)
            }
            }.build()
            return _Schedule!!
        }

    private var _SelfImprovement: ImageVector? = null
    val SelfImprovement: ImageVector
        get() {
            if (_SelfImprovement != null) return _SelfImprovement!!
            _SelfImprovement = ImageVector.Builder(
                name = "ZyqonSelfImprovement",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.0f, 4.6f)
                arcTo(2.0f, 2.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 10.0f, y1 = 4.6f)
                arcTo(2.0f, 2.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 14.0f, y1 = 4.6f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.5f, 12.8f)
                curveTo(7.3f, 10.5f, 9.4f, 9.4f, 12.0f, 9.4f)
                curveTo(14.6f, 9.4f, 16.7f, 10.5f, 18.5f, 12.8f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.2f, 17.6f)
                curveTo(6.6f, 16.2f, 9.2f, 15.8f, 12.0f, 15.8f)
                curveTo(14.8f, 15.8f, 17.4f, 16.2f, 19.8f, 17.6f)
                curveTo(18.0f, 19.5f, 15.2f, 20.2f, 12.0f, 20.2f)
                curveTo(8.8f, 20.2f, 6.0f, 19.5f, 4.2f, 17.6f)
                close()
            }
            }.build()
            return _SelfImprovement!!
        }

    private var _Sprint: ImageVector? = null
    val Sprint: ImageVector
        get() {
            if (_Sprint != null) return _Sprint!!
            _Sprint = ImageVector.Builder(
                name = "ZyqonSprint",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17.9f, 4.8f)
                arcTo(1.9f, 1.9f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 14.1f, y1 = 4.8f)
                arcTo(1.9f, 1.9f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 17.9f, y1 = 4.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(13.5f, 8.8f)
                lineTo(10.2f, 13.4f)
                lineTo(5.2f, 15.2f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.5f, 13.0f)
                lineTo(15.0f, 15.4f)
                lineTo(13.5f, 20.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7.5f, 10.5f)
                lineTo(11.2f, 8.8f)
                lineTo(14.8f, 9.2f)
                lineTo(18.5f, 10.8f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.0f, 9.0f)
                lineTo(6.0f, 9.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2.5f, 12.2f)
                lineTo(5.2f, 12.2f)
            }
            }.build()
            return _Sprint!!
        }

    private var _StatsFilled: ImageVector? = null
    val StatsFilled: ImageVector
        get() {
            if (_StatsFilled != null) return _StatsFilled!!
            _StatsFilled = ImageVector.Builder(
                name = "ZyqonStatsFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(5.35f, 11.5f)
                lineTo(5.35f, 11.5f)
                curveTo(6.652f, 11.5f, 7.45f, 12.298f, 7.45f, 13.6f)
                lineTo(7.45f, 17.9f)
                curveTo(7.45f, 19.202f, 6.652f, 20.0f, 5.35f, 20.0f)
                lineTo(5.35f, 20.0f)
                curveTo(4.048f, 20.0f, 3.25f, 19.202f, 3.25f, 17.9f)
                lineTo(3.25f, 13.6f)
                curveTo(3.25f, 12.298f, 4.048f, 11.5f, 5.35f, 11.5f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(12.0f, 4.0f)
                lineTo(12.0f, 4.0f)
                curveTo(13.302f, 4.0f, 14.1f, 4.798f, 14.1f, 6.1f)
                lineTo(14.1f, 17.9f)
                curveTo(14.1f, 19.202f, 13.302f, 20.0f, 12.0f, 20.0f)
                lineTo(12.0f, 20.0f)
                curveTo(10.698f, 20.0f, 9.9f, 19.202f, 9.9f, 17.9f)
                lineTo(9.9f, 6.1f)
                curveTo(9.9f, 4.798f, 10.698f, 4.0f, 12.0f, 4.0f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(18.65f, 8.5f)
                lineTo(18.65f, 8.5f)
                curveTo(19.952f, 8.5f, 20.75f, 9.298f, 20.75f, 10.6f)
                lineTo(20.75f, 17.9f)
                curveTo(20.75f, 19.202f, 19.952f, 20.0f, 18.65f, 20.0f)
                lineTo(18.65f, 20.0f)
                curveTo(17.348f, 20.0f, 16.55f, 19.202f, 16.55f, 17.9f)
                lineTo(16.55f, 10.6f)
                curveTo(16.55f, 9.298f, 17.348f, 8.5f, 18.65f, 8.5f)
                close()
            }
            }.build()
            return _StatsFilled!!
        }

    private var _Stats: ImageVector? = null
    val Stats: ImageVector
        get() {
            if (_Stats != null) return _Stats!!
            _Stats = ImageVector.Builder(
                name = "ZyqonStats",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 20.0f)
                lineTo(20.5f, 20.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 16.5f)
                lineTo(6.5f, 12.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 16.5f)
                lineTo(12.0f, 5.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17.5f, 16.5f)
                lineTo(17.5f, 9.0f)
            }
            }.build()
            return _Stats!!
        }

    private var _SwapHoriz: ImageVector? = null
    val SwapHoriz: ImageVector
        get() {
            if (_SwapHoriz != null) return _SwapHoriz!!
            _SwapHoriz = ImageVector.Builder(
                name = "ZyqonSwapHoriz",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.5f, 8.5f)
                lineTo(19.5f, 8.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(15.5f, 5.0f)
                curveTo(15.5f, 5.0f, 19.5f, 7.6f, 19.5f, 8.5f)
                curveTo(19.5f, 9.4f, 15.5f, 12.0f, 15.5f, 12.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.5f, 15.5f)
                lineTo(4.5f, 15.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.5f, 12.0f)
                curveTo(8.5f, 12.0f, 4.5f, 14.6f, 4.5f, 15.5f)
                curveTo(4.5f, 16.4f, 8.5f, 19.0f, 8.5f, 19.0f)
            }
            }.build()
            return _SwapHoriz!!
        }

    private var _Swim: ImageVector? = null
    val Swim: ImageVector
        get() {
            if (_Swim != null) return _Swim!!
            _Swim = ImageVector.Builder(
                name = "ZyqonSwim",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.2f, 6.8f)
                arcTo(2.0f, 2.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 15.2f, y1 = 6.8f)
                arcTo(2.0f, 2.0f, 0.0f, isMoreThanHalf = true, isPositiveArc = false, x1 = 19.2f, y1 = 6.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.2f, 12.8f)
                lineTo(10.5f, 9.2f)
                curveTo(11.5f, 8.4f, 12.8f, 8.8f, 13.8f, 9.8f)
                lineTo(16.5f, 12.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.2f, 13.2f)
                lineTo(12.8f, 11.6f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.0f, 16.4f)
                curveTo(5.0f, 15.0f, 7.0f, 15.0f, 9.0f, 16.4f)
                curveTo(11.0f, 17.8f, 13.0f, 17.8f, 15.0f, 16.4f)
                curveTo(17.0f, 15.0f, 19.0f, 15.0f, 21.0f, 16.4f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.0f, 20.0f)
                curveTo(5.0f, 18.6f, 7.0f, 18.6f, 9.0f, 20.0f)
                curveTo(11.0f, 21.4f, 13.0f, 21.4f, 15.0f, 20.0f)
                curveTo(17.0f, 18.6f, 19.0f, 18.6f, 21.0f, 20.0f)
            }
            }.build()
            return _Swim!!
        }

    private var _VolumeUp: ImageVector? = null
    val VolumeUp: ImageVector
        get() {
            if (_VolumeUp != null) return _VolumeUp!!
            _VolumeUp = ImageVector.Builder(
                name = "ZyqonVolumeUp",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.5f, 10.2f)
                curveTo(3.5f, 9.1f, 4.2f, 8.5f, 5.3f, 8.5f)
                lineTo(7.2f, 8.5f)
                curveTo(7.9f, 8.5f, 8.4f, 8.2f, 9.1f, 7.6f)
                lineTo(11.8f, 5.2f)
                curveTo(12.7f, 4.4f, 13.5f, 4.8f, 13.5f, 6.0f)
                lineTo(13.5f, 18.0f)
                curveTo(13.5f, 19.2f, 12.7f, 19.6f, 11.8f, 18.8f)
                lineTo(9.1f, 16.4f)
                curveTo(8.4f, 15.8f, 7.9f, 15.5f, 7.2f, 15.5f)
                lineTo(5.3f, 15.5f)
                curveTo(4.2f, 15.5f, 3.5f, 14.9f, 3.5f, 13.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16.5f, 9.2f)
                curveTo(17.55f, 10.3f, 17.55f, 13.7f, 16.5f, 14.8f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.2f, 6.8f)
                curveTo(21.2f, 9.2f, 21.2f, 14.8f, 19.2f, 17.2f)
            }
            }.build()
            return _VolumeUp!!
        }

    private var _WaterDrop: ImageVector? = null
    val WaterDrop: ImageVector
        get() {
            if (_WaterDrop != null) return _WaterDrop!!
            _WaterDrop = ImageVector.Builder(
                name = "ZyqonWaterDrop",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 2.8f)
                curveTo(12.0f, 2.8f, 5.2f, 10.3f, 5.2f, 14.6f)
                curveTo(5.2f, 18.4f, 8.2f, 21.2f, 12.0f, 21.2f)
                curveTo(15.8f, 21.2f, 18.8f, 18.4f, 18.8f, 14.6f)
                curveTo(18.8f, 10.3f, 12.0f, 2.8f, 12.0f, 2.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.8f, 15.0f)
                curveTo(8.8f, 16.8f, 10.1f, 18.0f, 11.6f, 18.0f)
            }
            }.build()
            return _WaterDrop!!
        }

    private var _WorkoutsFilled: ImageVector? = null
    val WorkoutsFilled: ImageVector
        get() {
            if (_WorkoutsFilled != null) return _WorkoutsFilled!!
            _WorkoutsFilled = ImageVector.Builder(
                name = "ZyqonWorkoutsFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(6.75f, 4.8f)
                lineTo(7.3f, 4.8f)
                curveTo(8.664f, 4.8f, 9.5f, 5.636f, 9.5f, 7.0f)
                lineTo(9.5f, 17.0f)
                curveTo(9.5f, 18.364f, 8.664f, 19.2f, 7.3f, 19.2f)
                lineTo(6.2f, 19.2f)
                curveTo(4.836f, 19.2f, 4.0f, 18.364f, 4.0f, 17.0f)
                lineTo(4.0f, 7.0f)
                curveTo(4.0f, 5.636f, 4.836f, 4.8f, 6.2f, 4.8f)
                close()
            }
            path(
                fill = SolidColor(Color.Black)
            ) {
                moveTo(17.25f, 4.8f)
                lineTo(17.8f, 4.8f)
                curveTo(19.164f, 4.8f, 20.0f, 5.636f, 20.0f, 7.0f)
                lineTo(20.0f, 17.0f)
                curveTo(20.0f, 18.364f, 19.164f, 19.2f, 17.8f, 19.2f)
                lineTo(16.7f, 19.2f)
                curveTo(15.336f, 19.2f, 14.5f, 18.364f, 14.5f, 17.0f)
                lineTo(14.5f, 7.0f)
                curveTo(14.5f, 5.636f, 15.336f, 4.8f, 16.7f, 4.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.5f, 12.0f)
                lineTo(14.5f, 12.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2.0f, 9.5f)
                lineTo(2.0f, 14.5f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(22.0f, 9.5f)
                lineTo(22.0f, 14.5f)
            }
            }.build()
            return _WorkoutsFilled!!
        }

    private var _Workouts: ImageVector? = null
    val Workouts: ImageVector
        get() {
            if (_Workouts != null) return _Workouts!!
            _Workouts = ImageVector.Builder(
                name = "ZyqonWorkouts",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.75f, 5.5f)
                lineTo(7.0f, 5.5f)
                curveTo(8.24f, 5.5f, 9.0f, 6.26f, 9.0f, 7.5f)
                lineTo(9.0f, 16.5f)
                curveTo(9.0f, 17.74f, 8.24f, 18.5f, 7.0f, 18.5f)
                lineTo(6.5f, 18.5f)
                curveTo(5.26f, 18.5f, 4.5f, 17.74f, 4.5f, 16.5f)
                lineTo(4.5f, 7.5f)
                curveTo(4.5f, 6.26f, 5.26f, 5.5f, 6.5f, 5.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(17.25f, 5.5f)
                lineTo(17.5f, 5.5f)
                curveTo(18.74f, 5.5f, 19.5f, 6.26f, 19.5f, 7.5f)
                lineTo(19.5f, 16.5f)
                curveTo(19.5f, 17.74f, 18.74f, 18.5f, 17.5f, 18.5f)
                lineTo(17.0f, 18.5f)
                curveTo(15.76f, 18.5f, 15.0f, 17.74f, 15.0f, 16.5f)
                lineTo(15.0f, 7.5f)
                curveTo(15.0f, 6.26f, 15.76f, 5.5f, 17.0f, 5.5f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.0f, 12.0f)
                lineTo(15.0f, 12.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2.5f, 10.0f)
                lineTo(2.5f, 14.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(21.5f, 10.0f)
                lineTo(21.5f, 14.0f)
            }
            }.build()
            return _Workouts!!
        }

    private var _BodyMap: ImageVector? = null
    val BodyMap: ImageVector
        get() {
            if (_BodyMap != null) return _BodyMap!!
            _BodyMap = ImageVector.Builder(
                name = "ZyqonBodyMap",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 2.8f)
                arcTo(2.2f, 2.2f, 0.0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 11.99f, y1 = 2.8f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.4f, 13.6f)
                curveTo(5.4f, 11.0f, 7.6f, 9.6f, 10.2f, 9.6f)
                lineTo(13.8f, 9.6f)
                curveTo(16.4f, 9.6f, 18.6f, 11.0f, 18.6f, 13.6f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.4f, 13.2f)
                lineTo(8.4f, 20.6f)
                moveTo(15.6f, 13.2f)
                lineTo(15.6f, 20.6f)
                moveTo(12.0f, 16.4f)
                lineTo(12.0f, 20.6f)
            }
            }.build()
            return _BodyMap!!
        }

    private var _Cube3D: ImageVector? = null
    val Cube3D: ImageVector
        get() {
            if (_Cube3D != null) return _Cube3D!!
            _Cube3D = ImageVector.Builder(
                name = "ZyqonCube3D",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.6f, 4.0f)
                quadTo(12.0f, 3.2f, 13.4f, 4.0f)
                lineTo(18.4f, 6.9f)
                quadTo(19.8f, 7.7f, 19.8f, 9.3f)
                lineTo(19.8f, 14.7f)
                quadTo(19.8f, 16.3f, 18.4f, 17.1f)
                lineTo(13.4f, 20.0f)
                quadTo(12.0f, 20.8f, 10.6f, 20.0f)
                lineTo(5.6f, 17.1f)
                quadTo(4.2f, 16.3f, 4.2f, 14.7f)
                lineTo(4.2f, 9.3f)
                quadTo(4.2f, 7.7f, 5.6f, 6.9f)
                close()
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.6f, 7.8f)
                lineTo(12.0f, 12.0f)
                lineTo(19.4f, 7.8f)
                moveTo(12.0f, 12.0f)
                lineTo(12.0f, 20.4f)
            }
            }.build()
            return _Cube3D!!
        }

    private var _Share: ImageVector? = null
    val Share: ImageVector
        get() {
            if (_Share != null) return _Share!!
            _Share = ImageVector.Builder(
                name = "ZyqonShare",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12.0f, 3.5f)
                lineTo(12.0f, 14.5f)
                moveTo(7.5f, 8.0f)
                lineTo(12.0f, 3.5f)
                lineTo(16.5f, 8.0f)
            }
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.0f, 13.0f)
                lineTo(5.0f, 17.5f)
                quadTo(5.0f, 20.0f, 7.5f, 20.0f)
                lineTo(16.5f, 20.0f)
                quadTo(19.0f, 20.0f, 19.0f, 17.5f)
                lineTo(19.0f, 13.0f)
            }
            }.build()
            return _Share!!
        }
}
