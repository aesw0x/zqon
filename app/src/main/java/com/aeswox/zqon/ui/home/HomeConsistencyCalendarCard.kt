package com.aeswox.zqon.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedCalendarCard
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.WeeklySplitDay
import com.aeswox.zqon.data.WorkoutConsistencySnapshot
import com.aeswox.zqon.data.dayKeyFor
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SelectedDateHeaderFormat = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)

@Composable
fun HomeConsistencyCalendarCard(
    consistency: WorkoutConsistencySnapshot,
    weeklySplit: List<WeeklySplitDay>,
    firstDayOfWeek: DayOfWeek,
    onOpenWeeklyHistory: () -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    FrostedCalendarCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_consistency_calendar_card"),
        initialMonth = YearMonth.from(today),
        initialSelectedDate = today,
        today = today,
        markedDates = consistency.workoutDates,
        firstDayOfWeek = firstDayOfWeek,
        dateIntensity = { date -> consistency.dateIntensityByDate[date] ?: 0f },
        footerContent = { visibleMonth, selectedDate ->
            val monthWorkouts = remember(consistency, visibleMonth) {
                consistency.workoutsInMonth(visibleMonth)
            }
            val monthActiveDays = remember(consistency, visibleMonth) {
                consistency.activeDaysInMonth(visibleMonth)
            }
            val monthMinutes = remember(consistency, visibleMonth) {
                consistency.minutesInMonth(visibleMonth)
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                HorizontalDivider(thickness = 1.dp, color = dividerColor)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                    ) {
                        Text(
                            text = if (monthWorkouts == 1) "1 workout" else "$monthWorkouts workouts",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (monthWorkouts == 0) {
                                "No workouts logged"
                            } else {
                                "$monthActiveDays active day${if (monthActiveDays == 1) "" else "s"} · $monthMinutes min"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    ZyqonInfoBadge(
                        text = if (consistency.forgivingWeeklyStreak > 0) {
                            "${consistency.forgivingWeeklyStreak} wk streak"
                        } else {
                            "${consistency.thisWeekCount}/${consistency.weeklyGoal} this wk"
                        },
                        highlighted = consistency.forgivingWeeklyStreak >= 2 ||
                            consistency.thisWeekCount >= consistency.weeklyGoal,
                    )
                }

                AnimatedContent(
                    targetState = selectedDate,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                        } else {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                        }
                    },
                    label = "calendarSelectedDayDetail",
                ) { date ->
                    val logs = consistency.logsByDate[date].orEmpty()
                    val dateLabel = if (date == today) "Today" else date.format(SelectedDateHeaderFormat)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                    ) {
                        if (logs.isNotEmpty()) {
                            logs.take(2).forEach { log ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "$dateLabel · ${log.title}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "${log.durationMinutes} min · ${log.setsCompleted} sets",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (logs.size > 2) {
                                Text(
                                    text = "+${logs.size - 2} more",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            val isUpcoming = !date.isBefore(today) && !date.isAfter(today.plusDays(6))
                            val plannedDay = if (isUpcoming) {
                                val key = dayKeyFor(date.dayOfWeek)
                                weeklySplit.firstOrNull { it.key == key }
                            } else {
                                null
                            }
                            val fallbackText = when {
                                plannedDay != null && !plannedDay.isRecoveryOrRest -> "$dateLabel · Planned: ${plannedDay.title}"
                                plannedDay != null && plannedDay.isRecoveryOrRest -> "$dateLabel · Rest day"
                                date.isBefore(today) -> "$dateLabel · No workout logged"
                                else -> "$dateLabel · No workout planned"
                            }
                            Text(
                                text = fallbackText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(FrostedSpacing.xxs))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    ZyqonCompactActionPill(
                        label = "Workout history",
                        icon = ZyqonIcons.CalendarToday,
                        onClick = onOpenWeeklyHistory,
                        modifier = Modifier.testTag("home_calendar_history_button"),
                    )
                }
            }
        },
    )
}
