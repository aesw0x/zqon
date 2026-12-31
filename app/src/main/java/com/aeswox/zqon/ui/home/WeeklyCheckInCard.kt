package com.aeswox.zqon.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.WeeklyCheckInSummary
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonMetricPill
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import kotlin.math.abs
import kotlin.math.roundToInt

private const val KG_TO_LB_CARD = 2.2046226

@Composable
fun WeeklyCheckInCard(
    summary: WeeklyCheckInSummary,
    useMetricUnits: Boolean,
    onApplyCalorieGoal: (Int, Int) -> Unit,
    onLogWeight: () -> Unit,
    modifier: Modifier = Modifier,
    onTransitionToMaintenance: () -> Unit = {},
) {
    val unitLabel = if (useMetricUnits) "kg" else "lb"

    fun fmtWeight(kg: Double): String {
        val valNum = if (useMetricUnits) kg else kg * KG_TO_LB_CARD
        val rounded = (valNum * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) "${rounded.toInt()} $unitLabel" else "$rounded $unitLabel"
    }

    val badgeText = when {
        summary.weeklyWeightDeltaKg != null -> {
            val valNum = if (useMetricUnits) summary.weeklyWeightDeltaKg else summary.weeklyWeightDeltaKg * KG_TO_LB_CARD
            val rounded = (valNum * 10.0).roundToInt() / 10.0
            val sign = when {
                rounded > 0.0 -> "+"
                rounded < 0.0 -> "−"
                else -> ""
            }
            "$sign${abs(rounded)} $unitLabel/wk"
        }
        summary.current7DayAvgKg != null -> fmtWeight(summary.current7DayAvgKg)
        else -> "Needs weigh-ins"
    }

    FrostedQuietCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_checkin_card"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Weekly Check-In",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                ZyqonInfoBadge(text = badgeText)
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = summary.headline,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = summary.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!summary.estimatedGoalDateLabel.isNullOrBlank()) {
                    Text(
                        text = summary.estimatedGoalDateLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            if (summary.trendPointsKg.size >= 2) {
                val strokeColor = MaterialTheme.colorScheme.onSurface
                val trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
                val firstPoint = summary.trendPointsKg.first()
                val lastPoint = summary.trendPointsKg.last()
                val avgText = summary.current7DayAvgKg?.let { ", 7-day average ${fmtWeight(it)}" }.orEmpty()
                val chartDescription = "Weight trend from ${firstPoint.first} (${fmtWeight(firstPoint.second)}) to ${lastPoint.first} (${fmtWeight(lastPoint.second)})$avgText"

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .semantics { contentDescription = chartDescription },
                ) {
                    val values = summary.trendPointsKg.map { it.second }
                    val minV = values.minOrNull() ?: return@Canvas
                    val maxV = values.maxOrNull() ?: return@Canvas
                    val span = (maxV - minV).coerceAtLeast(0.4)
                    val padY = 6.dp.toPx()
                    val padX = 4.dp.toPx()
                    val usableW = (size.width - padX * 2).coerceAtLeast(1f)
                    val usableH = (size.height - padY * 2).coerceAtLeast(1f)

                    drawLine(
                        color = trackColor,
                        start = Offset(padX, size.height - padY),
                        end = Offset(size.width - padX, size.height - padY),
                        strokeWidth = 1.dp.toPx(),
                    )

                    val path = Path()
                    var lastOffset = Offset.Zero
                    summary.trendPointsKg.forEachIndexed { idx, (_, kg) ->
                        val x = padX + usableW * (idx.toFloat() / (summary.trendPointsKg.size - 1).coerceAtLeast(1))
                        val normY = ((kg - minV) / span).toFloat().coerceIn(0f, 1f)
                        val y = padY + usableH * (1f - normY)
                        val pt = Offset(x, y)
                        if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                        lastOffset = pt
                    }

                    drawPath(
                        path = path,
                        color = strokeColor,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )
                    drawCircle(
                        color = strokeColor,
                        radius = 3.5.dp.toPx(),
                        center = lastOffset,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ZyqonMetricPill(
                    icon = ZyqonIcons.Bolt,
                    value = "${summary.workoutsThisWeek}/${summary.weeklyWorkoutGoal} wk",
                )
                ZyqonMetricPill(
                    icon = ZyqonIcons.Restaurant,
                    value = if (summary.foodDaysLogged > 0) {
                        "${summary.proteinDaysHit}/${summary.foodDaysLogged}d protein"
                    } else {
                        "No meals"
                    },
                )
                ZyqonMetricPill(
                    icon = ZyqonIcons.Scale,
                    value = "${summary.recentWeighInCount} logs",
                )
            }

            val suggestedCal = summary.suggestedCalorieGoal
            val suggestedCarbs = summary.suggestedCarbsGoalG
            val actionLabel = summary.actionLabel
            if (summary.goalReached && summary.suggestedNextPhase != null) {
                ZyqonPrimaryActionButton(
                    text = "Switch to Maintenance",
                    onClick = onTransitionToMaintenance,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weekly_checkin_transition_maintenance_button"),
                )
            } else if (suggestedCal != null && suggestedCarbs != null && actionLabel != null) {
                ZyqonSecondaryPillButton(
                    text = actionLabel,
                    onClick = { onApplyCalorieGoal(suggestedCal, suggestedCarbs) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weekly_checkin_apply_button"),
                )
            } else if (summary.recentWeighInCount < 2) {
                ZyqonSecondaryPillButton(
                    text = "Log weigh-in",
                    onClick = onLogWeight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weekly_checkin_log_weight_button"),
                )
            }
        }
    }
}
