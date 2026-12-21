package com.aeswox.frostedjelly.core.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private val MonthLabelFormat = DateTimeFormatter.ofPattern("MMMM yyyy")
private val CalendarWeekdaysMondayFirst = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
private val CalendarWeekdaysSundayFirst = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
private val CalendarChevronRightIcon = ImageVector.Builder(
    name = "CalendarChevronRight",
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

private object FrostedSquircleShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val radius = minOf(size.width, size.height) * 0.25f
        val control = radius * 0.55228475f
        return Outline.Generic(
            Path().apply {
                moveTo(radius, 0f)
                lineTo(size.width - radius, 0f)
                cubicTo(size.width - radius + control, 0f, size.width, radius - control, size.width, radius)
                lineTo(size.width, size.height - radius)
                cubicTo(size.width, size.height - radius + control, size.width - radius + control, size.height, size.width - radius, size.height)
                lineTo(radius, size.height)
                cubicTo(radius - control, size.height, 0f, size.height - radius + control, 0f, size.height - radius)
                lineTo(0f, radius)
                cubicTo(0f, radius - control, radius - control, 0f, radius, 0f)
                close()
            },
        )
    }
}

@Composable
fun FrostedCalendarCard(
    modifier: Modifier = Modifier,
    initialMonth: YearMonth = YearMonth.now(),
    initialSelectedDate: LocalDate = LocalDate.now(),
    markedDates: Set<LocalDate> = emptySet(),
    firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    onDateSelected: (LocalDate) -> Unit = {},
) {
    var visibleMonth by rememberSaveable { mutableStateOf(initialMonth) }
    var selectedDate by rememberSaveable { mutableStateOf(initialSelectedDate) }
    val today = remember { LocalDate.now() }
    val weekdayLabels = if (firstDayOfWeek == DayOfWeek.SUNDAY) {
        CalendarWeekdaysSundayFirst
    } else {
        CalendarWeekdaysMondayFirst
    }

    FrostedQuietCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CalendarNavigationButton(
                isPrevious = true,
                onClick = { visibleMonth = visibleMonth.minusMonths(1) },
            )
            Text(
                text = visibleMonth.format(MonthLabelFormat),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            CalendarNavigationButton(
                isPrevious = false,
                onClick = { visibleMonth = visibleMonth.plusMonths(1) },
            )
        }

        Spacer(modifier = Modifier.height(FrostedSpacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            weekdayLabels.forEach { weekday ->
                Text(
                    text = weekday,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
            }
        }

        Spacer(modifier = Modifier.height(FrostedSpacing.xs))

        AnimatedContent(
            targetState = visibleMonth,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                val slideSpec = tween<IntOffset>(
                    durationMillis = 320,
                    easing = FastOutSlowInEasing,
                )
                val enterDistance: (Int) -> Int = { width -> direction * width / 12 }
                val exitDistance: (Int) -> Int = { width -> -direction * width / 12 }
                (
                    fadeIn(tween(240)) +
                        slideInHorizontally(animationSpec = slideSpec, initialOffsetX = enterDistance)
                    ) togetherWith (
                    fadeOut(tween(180)) +
                        slideOutHorizontally(animationSpec = slideSpec, targetOffsetX = exitDistance)
                    )
            },
            label = "calendarMonthTransition",
        ) { month ->
            CalendarMonthGrid(
                month = month,
                selectedDate = selectedDate,
                today = today,
                markedDates = markedDates,
                firstDayOfWeek = firstDayOfWeek,
                onDateSelected = { date ->
                    selectedDate = date
                    onDateSelected(date)
                },
            )
        }
    }
}

@Composable
private fun CalendarNavigationButton(
    isPrevious: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .jellyClick(role = Role.Button, haptic = FrostedHapticType.Tap, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = CalendarChevronRightIcon,
            contentDescription = if (isPrevious) "Previous month" else "Next month",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(20.dp)
                .rotate(if (isPrevious) 180f else 0f),
        )
    }
}

@Composable
private fun CalendarMonthGrid(
    month: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    markedDates: Set<LocalDate>,
    firstDayOfWeek: DayOfWeek,
    onDateSelected: (LocalDate) -> Unit,
) {
    val firstDayOffset = (month.atDay(1).dayOfWeek.value - firstDayOfWeek.value + 7) % 7
    val daysInMonth = month.lengthOfMonth()

    Column {
        repeat(6) { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(7) { dayIndex ->
                    val dayNumber = week * 7 + dayIndex - firstDayOffset + 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (dayNumber in 1..daysInMonth) {
                            val date = month.atDay(dayNumber)
                            CalendarDay(
                                date = date,
                                isSelected = dayNumber == selectedDate.dayOfMonth &&
                                    month == YearMonth.from(selectedDate),
                                isToday = date == today,
                                isMarked = date in markedDates,
                                onClick = { onDateSelected(date) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDay(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    isMarked: Boolean,
    onClick: () -> Unit,
) {
    val containerColor = when {
        isSelected -> MaterialTheme.colorScheme.onSurface
        isToday -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        else -> Color.Transparent
    }
    val textColor = if (isSelected) {
        MaterialTheme.colorScheme.background
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val markerColor = if (isSelected) {
        MaterialTheme.colorScheme.background
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .jellyClick(
                role = Role.Button,
                haptic = if (isSelected) FrostedHapticType.None else FrostedHapticType.Selection,
                onClick = onClick,
            )
            .semantics { selected = isSelected },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(FrostedSquircleShape)
                .background(containerColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Medium,
                ),
                color = textColor,
            )
            if (isMarked) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 3.dp)
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(markerColor),
                )
            }
        }
    }
}
