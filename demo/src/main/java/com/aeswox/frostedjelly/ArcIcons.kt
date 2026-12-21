package com.aeswox.frostedjelly

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

internal val ArcSettingsIcon: ImageVector
    get() = ImageVector.Builder(
        name = "ArcSettings",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Butt,
        ) {
            moveTo(15.5f, 12f)
            curveTo(15.5f, 13.933f, 13.933f, 15.5f, 12f, 15.5f)
            curveTo(10.067f, 15.5f, 8.5f, 13.933f, 8.5f, 12f)
            curveTo(8.5f, 10.067f, 10.067f, 8.5f, 12f, 8.5f)
            curveTo(13.933f, 8.5f, 15.5f, 10.067f, 15.5f, 12f)
            close()
        }
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
        ) {
            moveTo(21.011f, 14.0965f)
            curveTo(21.5329f, 13.9558f, 21.7939f, 13.8854f, 21.8969f, 13.7508f)
            curveTo(22f, 13.6163f, 22f, 13.3998f, 22f, 12.9669f)
            lineTo(22f, 11.0332f)
            curveTo(22f, 10.6003f, 22f, 10.3838f, 21.8969f, 10.2493f)
            curveTo(21.7938f, 10.1147f, 21.5329f, 10.0443f, 21.011f, 9.90358f)
            curveTo(19.0606f, 9.37759f, 17.8399f, 7.33851f, 18.3433f, 5.40087f)
            curveTo(18.4817f, 4.86799f, 18.5509f, 4.60156f, 18.4848f, 4.44529f)
            curveTo(18.4187f, 4.28902f, 18.2291f, 4.18134f, 17.8497f, 3.96596f)
            lineTo(16.125f, 2.98673f)
            curveTo(15.7528f, 2.77539f, 15.5667f, 2.66972f, 15.3997f, 2.69222f)
            curveTo(15.2326f, 2.71472f, 15.0442f, 2.90273f, 14.6672f, 3.27873f)
            curveTo(13.208f, 4.73448f, 10.7936f, 4.73442f, 9.33434f, 3.27864f)
            curveTo(8.95743f, 2.90263f, 8.76898f, 2.71463f, 8.60193f, 2.69212f)
            curveTo(8.43489f, 2.66962f, 8.24877f, 2.77529f, 7.87653f, 2.98663f)
            lineTo(6.15184f, 3.96587f)
            curveTo(5.77253f, 4.18123f, 5.58287f, 4.28891f, 5.51678f, 4.44515f)
            curveTo(5.45068f, 4.6014f, 5.51987f, 4.86787f, 5.65825f, 5.4008f)
            curveTo(6.16137f, 7.3385f, 4.93972f, 9.37763f, 2.98902f, 9.9036f)
            curveTo(2.46712f, 10.0443f, 2.20617f, 10.1147f, 2.10308f, 10.2492f)
            curveTo(2f, 10.3838f, 2f, 10.6003f, 2f, 11.0332f)
            lineTo(2f, 12.9669f)
            curveTo(2f, 13.3998f, 2f, 13.6163f, 2.10308f, 13.7508f)
            curveTo(2.20615f, 13.8854f, 2.46711f, 13.9558f, 2.98902f, 14.0965f)
            curveTo(4.9394f, 14.6225f, 6.16008f, 16.6616f, 5.65672f, 18.5992f)
            curveTo(5.51829f, 19.1321f, 5.44907f, 19.3985f, 5.51516f, 19.5548f)
            curveTo(5.58126f, 19.7111f, 5.77092f, 19.8188f, 6.15025f, 20.0341f)
            lineTo(7.87495f, 21.0134f)
            curveTo(8.24721f, 21.2247f, 8.43334f, 21.3304f, 8.6004f, 21.3079f)
            curveTo(8.76746f, 21.2854f, 8.95588f, 21.0973f, 9.33271f, 20.7213f)
            curveTo(10.7927f, 19.2644f, 13.2088f, 19.2643f, 14.6689f, 20.7212f)
            curveTo(15.0457f, 21.0973f, 15.2341f, 21.2853f, 15.4012f, 21.3078f)
            curveTo(15.5682f, 21.3303f, 15.7544f, 21.2246f, 16.1266f, 21.0133f)
            lineTo(17.8513f, 20.034f)
            curveTo(18.2307f, 19.8187f, 18.4204f, 19.711f, 18.4864f, 19.5547f)
            curveTo(18.5525f, 19.3984f, 18.4833f, 19.132f, 18.3448f, 18.5991f)
            curveTo(17.8412f, 16.6616f, 19.0609f, 14.6226f, 21.011f, 14.0965f)
            close()
        }
    }.build()

internal val ArcMoonIcon: ImageVector
    get() = ImageVector.Builder(
        name = "ArcMoon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(21.5f, 14.0784f)
            curveTo(20.3003f, 14.7189f, 18.9301f, 15.0821f, 17.4751f, 15.0821f)
            curveTo(12.7491f, 15.0821f, 8.91792f, 11.2509f, 8.91792f, 6.52485f)
            curveTo(8.91792f, 5.06986f, 9.28105f, 3.69968f, 9.92163f, 2.5f)
            curveTo(5.66765f, 3.49698f, 2.5f, 7.31513f, 2.5f, 11.8731f)
            curveTo(2.5f, 17.1899f, 6.8101f, 21.5f, 12.1269f, 21.5f)
            curveTo(16.6849f, 21.5f, 20.503f, 18.3324f, 21.5f, 14.0784f)
            close()
        }
    }.build()

internal val ArcChevronRightIcon: ImageVector
    get() = ImageVector.Builder(
        name = "ArcChevronRight",
        defaultWidth = 18.dp,
        defaultHeight = 18.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(9f, 6f)
            lineTo(15f, 12f)
            lineTo(9f, 18f)
        }
    }.build()
