package com.aeswox.zqon.ui.session

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.ui.graphics.asAndroidPath
import androidx.core.content.FileProvider
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.ExerciseTrackingMode
import com.aeswox.zqon.data.SessionPersonalRecord
import com.aeswox.zqon.data.formatDurationCompact
import com.aeswox.zqon.data.formatPersonalRecordDelta
import com.aeswox.zqon.data.formatVolume
import com.aeswox.zqon.data.formatWeight
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.ZyqonBodyGeometryLoader
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val CARD_WIDTH = 1080
private const val CARD_HEIGHT = 1350
private const val CARD_PAD = 72f

fun renderWorkoutShareCardBitmap(
    context: Context,
    summary: CompletedWorkoutLog,
    personalRecords: List<SessionPersonalRecord>,
    activations: Map<Int, Float>,
    gender: AthleteGender,
    useMetricUnits: Boolean,
    darkTheme: Boolean,
): Bitmap {
    val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val bgColor = if (darkTheme) Color.parseColor("#000000") else Color.parseColor("#FAF9F6")
    val cardColor = if (darkTheme) Color.parseColor("#161616") else Color.parseColor("#F0EEEA")
    val inkColor = if (darkTheme) Color.parseColor("#F5F5F5") else Color.parseColor("#141414")
    val mutedColor = if (darkTheme) Color.parseColor("#A0A0A0") else Color.parseColor("#6B6B6B")
    val dividerColor = if (darkTheme) Color.argb(24, 255, 255, 255) else Color.argb(22, 0, 0, 0)
    val pillBg = if (darkTheme) Color.parseColor("#F5F5F5") else Color.parseColor("#141414")
    val pillInk = if (darkTheme) Color.parseColor("#000000") else Color.parseColor("#FAF9F6")

    canvas.drawColor(bgColor)

    val dateFormatted = runCatching {
        LocalDate.parse(summary.dateIso).format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US))
    }.getOrElse { summary.dateIso }

    // Top metadata row: date left, wordmark right
    val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = mutedColor
        textSize = 30f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    canvas.drawText(dateFormatted, CARD_PAD, 108f, metaPaint)

    val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkColor
        textSize = 34f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.RIGHT
    }
    canvas.drawText("zqon", CARD_WIDTH - CARD_PAD, 108f, brandPaint)

    // Bold workout title (wraps up to 2 lines)
    val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkColor
        textSize = 68f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val titleWidth = (CARD_WIDTH - CARD_PAD * 2).toInt()
    val titleLayout = StaticLayout.Builder
        .obtain(summary.title, 0, summary.title.length, titlePaint, titleWidth)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setMaxLines(2)
        .setEllipsize(TextUtils.TruncateAt.END)
        .setIncludePad(false)
        .build()
    canvas.save()
    canvas.translate(CARD_PAD, 152f)
    titleLayout.draw(canvas)
    canvas.restore()

    val bodyTop = 152f + titleLayout.height + 44f
    val hasPrs = personalRecords.isNotEmpty()
    val shownPrs = personalRecords.take(3)
    val prCardHeight = if (hasPrs) (124f + shownPrs.size * 68f) else 0f
    val prGap = if (hasPrs) 28f else 0f
    val statsCardHeight = if (summary.totalVolumeKg > 0.0) 270f else 178f
    val statsCardTop = CARD_HEIGHT - CARD_PAD - prCardHeight - prGap - statsCardHeight
    val mapBottom = statsCardTop - 40f
    val mapHeight = (mapBottom - bodyTop).coerceAtLeast(220f)

    // Draw Front + Back anatomical muscle silhouette side by side
    val geometry = runCatching { ZyqonBodyGeometryLoader.load(context, gender) }.getOrNull()
    if (geometry != null) {
        val gap = 48f
        val halfW = (CARD_WIDTH - CARD_PAD * 2 - gap) / 2f
        val frontBox = RectF(CARD_PAD, bodyTop, CARD_PAD + halfW, bodyTop + mapHeight)
        val backBox = RectF(CARD_PAD + halfW + gap, bodyTop, CARD_WIDTH - CARD_PAD, bodyTop + mapHeight)
        val drawPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        val baseAlpha = if (darkTheme) 38 else 30

        fun drawHalf(isBack: Boolean, bounds: android.graphics.RectF, dest: RectF) {
            if (bounds.width() <= 0f || bounds.height() <= 0f) return
            val scale = minOf(dest.width() / bounds.width(), dest.height() / bounds.height())
            val dx = dest.centerX() - bounds.centerX() * scale
            val dy = dest.centerY() - bounds.centerY() * scale
            val matrix = Matrix().apply {
                setScale(scale, scale)
                postTranslate(dx, dy)
            }
            val tmpPath = android.graphics.Path()
            geometry.paths.forEach { anatPath ->
                if (anatPath.isBackHalf != isBack) return@forEach
                val act = (activations[anatPath.muscleId] ?: 0f).coerceIn(0f, 1f)
                val alpha = if (act > 0.02f) {
                    (90 + (145 * act)).toInt().coerceIn(90, 235)
                } else {
                    baseAlpha
                }
                drawPaint.color = Color.argb(
                    alpha,
                    Color.red(inkColor),
                    Color.green(inkColor),
                    Color.blue(inkColor),
                )
                tmpPath.set(anatPath.composePath.asAndroidPath())
                tmpPath.transform(matrix)
                canvas.drawPath(tmpPath, drawPaint)
            }
        }

        drawHalf(isBack = false, bounds = geometry.frontBounds, dest = frontBox)
        drawHalf(isBack = true, bounds = geometry.backBounds, dest = backBox)
    }

    // Main stats quiet card (borderless, shadowless)
    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cardColor
        style = Paint.Style.FILL
    }
    val statsRect = RectF(CARD_PAD, statsCardTop, CARD_WIDTH - CARD_PAD, statsCardTop + statsCardHeight)
    canvas.drawRoundRect(statsRect, 48f, 48f, cardPaint)

    val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkColor
        textSize = 54f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        fontFeatureSettings = "tnum"
    }
    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = mutedColor
        textSize = 26f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }
    val colW = statsRect.width() / 3f
    val metricY = statsCardTop + 88f
    val labelY = statsCardTop + 128f
    val cols = listOf(
        "${summary.durationMinutes}m" to "Duration",
        "${summary.setsCompleted}" to "Sets",
        "${summary.calories}" to "Est. kcal",
    )
    cols.forEachIndexed { i, (v, l) ->
        val cx = statsRect.left + colW * (i + 0.5f)
        canvas.drawText(v, cx, metricY, valuePaint)
        canvas.drawText(l, cx, labelY, labelPaint)
    }

    if (summary.totalVolumeKg > 0.0) {
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dividerColor
            strokeWidth = 2f
        }
        val divY = statsCardTop + 170f
        canvas.drawLine(statsRect.left + 44f, divY, statsRect.right - 44f, divY, divPaint)

        val rowLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.LEFT
        }
        val rowValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 38f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
            fontFeatureSettings = "tnum"
        }
        canvas.drawText("Total volume", statsRect.left + 44f, divY + 62f, rowLabelPaint)
        canvas.drawText(formatVolume(summary.totalVolumeKg, useMetricUnits), statsRect.right - 44f, divY + 64f, rowValuePaint)
    }

    // Personal records card (only when PRs were broken)
    if (hasPrs) {
        val prTop = statsCardTop + statsCardHeight + prGap
        val prRect = RectF(CARD_PAD, prTop, CARD_WIDTH - CARD_PAD, prTop + prCardHeight)
        canvas.drawRoundRect(prRect, 48f, 48f, cardPaint)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText(
            if (personalRecords.size == 1) "New personal record" else "${personalRecords.size} new personal records",
            prRect.left + 44f,
            prTop + 62f,
            headerPaint,
        )

        val prNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.LEFT
        }
        val prValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
            fontFeatureSettings = "tnum"
        }
        val prPillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pillInk
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            fontFeatureSettings = "tnum"
        }
        val prPillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pillBg
            style = Paint.Style.FILL
        }

        shownPrs.forEachIndexed { idx, pr ->
            val rowY = prTop + 126f + idx * 68f
            val delta = formatPersonalRecordDelta(pr, useMetricUnits)
            val pillW = (prPillTextPaint.measureText(delta) + 36f).coerceAtLeast(88f)
            val pillRect = RectF(prRect.right - 44f - pillW, rowY - 30f, prRect.right - 44f, rowY + 12f)
            canvas.drawRoundRect(pillRect, 21f, 21f, prPillBgPaint)
            canvas.drawText(delta, pillRect.centerX(), rowY - 2f, prPillTextPaint)

            val bestText = if (pr.trackingMode == ExerciseTrackingMode.TimeBased) {
                formatDurationCompact(pr.repsOrSeconds)
            } else {
                val wText = if (pr.weightKg > 0.0) formatWeight(pr.weightKg, useMetricUnits) else "BW"
                "$wText × ${pr.repsOrSeconds}"
            }
            val bestRight = pillRect.left - 18f
            canvas.drawText(bestText, bestRight, rowY - 1f, prValPaint)

            val nameLeft = prRect.left + 44f
            val availNameWidth = (bestRight - prValPaint.measureText(bestText) - 20f - nameLeft).coerceAtLeast(60f)
            val name = TextUtils.ellipsize(
                pr.exerciseName,
                TextPaint(prNamePaint),
                availNameWidth,
                TextUtils.TruncateAt.END,
            ).toString()
            canvas.drawText(name, nameLeft, rowY, prNamePaint)
        }
    }

    return bitmap
}

fun writeWorkoutShareCardUri(
    context: Context,
    bitmap: Bitmap,
): Uri {
    val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
    // Keep only the 5 most recent exported cards
    dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(5)?.forEach { it.delete() }

    val file = File(dir, "zqon_workout_${System.currentTimeMillis()}.png")
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }

    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file,
    )
}

fun launchWorkoutShareChooser(
    context: Context,
    uri: Uri,
) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri("Workout card", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(sendIntent, "Share workout").apply {
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (context !is android.app.Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    context.startActivity(chooser)
}

fun shareWorkoutCardImage(
    context: Context,
    bitmap: Bitmap,
): Result<Unit> = runCatching {
    val uri = writeWorkoutShareCardUri(context, bitmap)
    launchWorkoutShareChooser(context, uri)
}
