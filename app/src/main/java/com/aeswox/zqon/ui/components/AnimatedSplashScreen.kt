package com.aeswox.zqon.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import kotlin.math.min

/**
 * Theme-following animated splash screen modeled after Arc Music's stroke-trace intro.
 * Draws the exact 108x108 Option 3 "Soft-Corner Twin-Z" mark used by ic_launcher_foreground.xml:
 *   - progress 0f..1f: draws both Z strokes simultaneously into the interlocking square
 *   - progress 1f..2f: retracts both strokes cleanly along their paths
 *
 * Uses MaterialTheme background/onBackground so it follows light and dark theme automatically.
 */
@Composable
fun AnimatedSplashScreen(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val bgColor = MaterialTheme.colorScheme.background
    val markColor = MaterialTheme.colorScheme.onBackground

    val z1Path = remember { Path() }
    val z2PartAPath = remember { Path() }
    val z2PartBPath = remember { Path() }
    val trimPath = remember { Path() }
    val pathMeasure = remember { PathMeasure() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(120.dp)) {
            if (progress <= 0f) return@Canvas

            val drawProgress = progress.coerceIn(0f, 1f)
            val eraseProgress = (progress - 1f).coerceIn(0f, 1f)
            if (eraseProgress >= drawProgress) return@Canvas

            val gridSize = 108f
            val scale = min(size.width, size.height) / gridSize
            val ox = (size.width - gridSize * scale) / 2f
            val oy = (size.height - gridSize * scale) / 2f

            fun px(v: Float): Float = ox + v * scale
            fun py(v: Float): Float = oy + v * scale

            val stroke = Stroke(
                width = 6.2f * scale,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            )

            // Z1: upright Z — (43.5, 33.5) -> (74.5, 33.5) -> (33.5, 74.5) -> (64.5, 74.5)
            z1Path.reset()
            z1Path.moveTo(px(43.5f), py(33.5f))
            z1Path.lineTo(px(74.5f), py(33.5f))
            z1Path.lineTo(px(33.5f), py(74.5f))
            z1Path.lineTo(px(64.5f), py(74.5f))

            // Z2 lower-right half: (74.5, 43.5) -> (74.5, 74.5) -> (60.65, 60.65)
            z2PartAPath.reset()
            z2PartAPath.moveTo(px(74.5f), py(43.5f))
            z2PartAPath.lineTo(px(74.5f), py(74.5f))
            z2PartAPath.lineTo(px(60.65f), py(60.65f))

            // Z2 upper-left half: (47.35, 47.35) -> (33.5, 33.5) -> (33.5, 64.5)
            z2PartBPath.reset()
            z2PartBPath.moveTo(px(47.35f), py(47.35f))
            z2PartBPath.lineTo(px(33.5f), py(33.5f))
            z2PartBPath.lineTo(px(33.5f), py(64.5f))

            // Synchronized Z2 draw/erase across the center weave gap
            pathMeasure.setPath(z2PartAPath, forceClosed = false)
            val lenA = pathMeasure.length
            pathMeasure.setPath(z2PartBPath, forceClosed = false)
            val lenB = pathMeasure.length
            val centerGap = hypot((60.65f - 47.35f) * scale, (60.65f - 47.35f) * scale)
            val logicalTotalZ2 = lenA + centerGap + lenB

            val z2Start = eraseProgress * logicalTotalZ2
            val z2End = drawProgress * logicalTotalZ2

            // Draw Z2 part A (underneath)
            val aStart = z2Start.coerceIn(0f, lenA)
            val aEnd = z2End.coerceIn(0f, lenA)
            if (aEnd - aStart > 0.5f) {
                trimPath.reset()
                pathMeasure.setPath(z2PartAPath, forceClosed = false)
                pathMeasure.getSegment(aStart, aEnd, trimPath, startWithMoveTo = true)
                drawPath(trimPath, color = markColor, style = stroke)
            }

            // Draw Z2 part B (underneath)
            val bOffset = lenA + centerGap
            val bStart = (z2Start - bOffset).coerceIn(0f, lenB)
            val bEnd = (z2End - bOffset).coerceIn(0f, lenB)
            if (bEnd - bStart > 0.5f) {
                trimPath.reset()
                pathMeasure.setPath(z2PartBPath, forceClosed = false)
                pathMeasure.getSegment(bStart, bEnd, trimPath, startWithMoveTo = true)
                drawPath(trimPath, color = markColor, style = stroke)
            }

            // Draw Z1 (on top)
            pathMeasure.setPath(z1Path, forceClosed = false)
            val lenZ1 = pathMeasure.length
            val z1Start = eraseProgress * lenZ1
            val z1End = drawProgress * lenZ1
            if (z1End - z1Start > 0.5f) {
                trimPath.reset()
                pathMeasure.getSegment(z1Start, z1End, trimPath, startWithMoveTo = true)
                drawPath(trimPath, color = markColor, style = stroke)
            }
        }
    }
}
