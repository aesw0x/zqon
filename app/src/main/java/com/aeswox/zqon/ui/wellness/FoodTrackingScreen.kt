package com.aeswox.zqon.ui.wellness

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.motion.FrostedToastContainer
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.DailyFuelingTargets
import com.aeswox.zqon.data.FoodState
import com.aeswox.zqon.data.LoggedFoodEntry
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.SavedMealCombo
import com.aeswox.zqon.data.SavedMealItem
import com.aeswox.zqon.data.formatCommaNumber
import com.aeswox.zqon.data.toSavedMealItem
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSaveMealComboSheetContent
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSegmentedToggle
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.components.ZyqonVolumeBarRow
import com.aeswox.zqon.ui.motion.ZyqonMotion
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private sealed interface FoodLogSheet {
    data object EditGoals : FoodLogSheet
    data class EditEntry(val entry: LoggedFoodEntry) : FoodLogSheet
    data class SaveMealCombo(val mealType: MealType, val items: List<SavedMealItem>) : FoodLogSheet
    data class ConfirmDeleteCombo(val combo: SavedMealCombo) : FoodLogSheet
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FoodTrackingScreen(
    food: FoodState,
    onBack: () -> Unit,
    onAddFoodForMeal: (MealType, String) -> Unit,
    onUpdateEntry: (
        entryId: String,
        mealType: MealType,
        servings: Double,
        gramsLogged: Int?,
        calories: Int,
        proteinG: Int,
        carbsG: Int,
        fatG: Int,
    ) -> Unit,
    onCopyYesterday: (sourceDateIso: String, targetDateIso: String) -> Unit,
    onRemoveEntry: (String) -> Unit,
    onUpdateNutritionGoals: (Int, Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    onRestoreEntry: (LoggedFoodEntry) -> Unit = {},
    todayDailyFueling: DailyFuelingTargets? = null,
    onSaveMealCombo: ((name: String, mealType: MealType, items: List<SavedMealItem>) -> Unit)? = null,
    onLogSavedMealCombo: ((SavedMealCombo, MealType, String) -> Unit)? = null,
    onDeleteSavedMealCombo: ((String) -> Unit)? = null,
) {
    var activeSheet by remember { mutableStateOf<FoodLogSheet?>(null) }
    var selectedDateIso by rememberSaveable(food.currentDateIso) { mutableStateOf(food.currentDateIso) }
    var recentlyDeleted by remember { mutableStateOf<LoggedFoodEntry?>(null) }
    var showUndoToast by remember { mutableStateOf(false) }
    var undoToastNonce by remember { mutableIntStateOf(0) }
    var statusToastTitle by remember { mutableStateOf("") }
    var showStatusToast by remember { mutableStateOf(false) }
    var statusToastNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(showUndoToast, undoToastNonce) {
        if (showUndoToast) {
            delay(3500L)
            showUndoToast = false
        }
    }

    LaunchedEffect(showStatusToast, statusToastNonce) {
        if (showStatusToast) {
            delay(2200L)
            showStatusToast = false
        }
    }

    val showStatus: (String) -> Unit = { title ->
        showUndoToast = false
        statusToastTitle = title
        showStatusToast = true
        statusToastNonce++
    }

    val deleteWithUndo: (LoggedFoodEntry) -> Unit = { entry ->
        showStatusToast = false
        recentlyDeleted = entry
        showUndoToast = true
        undoToastNonce++
        onRemoveEntry(entry.id)
    }

    val defaultMealForNow = remember {
        val hour = LocalTime.now().hour
        when {
            hour < 11 -> MealType.Breakfast
            hour < 15 -> MealType.Lunch
            hour < 21 -> MealType.Dinner
            else -> MealType.Snack
        }
    }

    val todayDate = remember(food.currentDateIso) {
        runCatching { LocalDate.parse(food.currentDateIso) }.getOrElse { LocalDate.now() }
    }
    val selectedDate = remember(selectedDateIso, todayDate) {
        runCatching { LocalDate.parse(selectedDateIso) }.getOrElse { todayDate }
    }
    val yesterdayIso = remember(todayDate) { todayDate.minusDays(1).toString() }
    val dateLabel = remember(selectedDate, todayDate) {
        when (selectedDate) {
            todayDate -> "Today"
            todayDate.minusDays(1) -> "Yesterday"
            else -> selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US))
        }
    }

    val isViewingToday = selectedDateIso == food.currentDateIso
    val activeCalorieGoal = if (isViewingToday && todayDailyFueling != null) todayDailyFueling.calorieGoal else food.calorieGoal
    val activeCarbsGoalG = if (isViewingToday && todayDailyFueling != null) todayDailyFueling.carbsGoalG else food.carbsGoalG
    val dayCalories = food.caloriesOnDate(selectedDateIso)
    val dayProtein = food.proteinOnDate(selectedDateIso)
    val dayCarbs = food.carbsOnDate(selectedDateIso)
    val dayFat = food.fatOnDate(selectedDateIso)
    val dayRemaining = (activeCalorieGoal - dayCalories).coerceAtLeast(0)
    val canGoNext = selectedDate.isBefore(todayDate)
    val canGoPrevious = selectedDate.isAfter(todayDate.minusDays(30))
    val showCopyYesterday = selectedDateIso == food.currentDateIso &&
        food.entriesForDate(selectedDateIso).isEmpty() &&
        food.hasEntriesOn(yesterdayIso)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("food_tracking_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LazyColumn(
                modifier = Modifier
                    .physicsBounceOverscroll()
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(
                    top = FrostedSpacing.sm,
                    bottom = FrostedSpacing.lg,
                ),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
            ) {
                item(key = "food_header") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        ZyqonSubscreenHeader(
                            eyebrow = "Nutrition",
                            title = "Food Log",
                            onBack = onBack,
                            trailing = {
                                ZyqonInfoBadge(
                                    text = "${formatCommaNumber(dayRemaining)} left",
                                    highlighted = true,
                                )
                            },
                        )
                    }
                }

                item(key = "food_date_switcher") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        FrostedQuietCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = FrostedSpacing.sm, vertical = FrostedSpacing.xs),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ZyqonCircleIconButton(
                                    icon = ZyqonIcons.ArrowBack,
                                    contentDescription = "Previous day",
                                    haptic = if (canGoPrevious) FrostedHapticType.Selection else FrostedHapticType.Reject,
                                    onClick = {
                                        if (canGoPrevious) {
                                            selectedDateIso = selectedDate.minusDays(1).toString()
                                        }
                                    },
                                    modifier = Modifier
                                        .alpha(if (canGoPrevious) 1f else 0.35f)
                                        .semantics { if (!canGoPrevious) disabled() },
                                )
                                Text(
                                    text = dateLabel,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                ZyqonCircleIconButton(
                                    icon = ZyqonIcons.ArrowForward,
                                    contentDescription = "Next day",
                                    haptic = if (canGoNext) FrostedHapticType.Selection else FrostedHapticType.Reject,
                                    onClick = {
                                        if (canGoNext) {
                                            selectedDateIso = selectedDate.plusDays(1).toString()
                                        }
                                    },
                                    modifier = Modifier
                                        .alpha(if (canGoNext) 1f else 0.35f)
                                        .semantics { if (!canGoNext) disabled() },
                                )
                            }
                        }
                    }
                }

                item(key = "food_calories_macros") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        FrostedQuietCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md)) {
                                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        ZyqonSectionEyebrow(text = "$dateLabel Intake")
                                        ZyqonCompactActionPill(
                                            label = "Edit Goals",
                                            icon = ZyqonIcons.Edit,
                                            onClick = { activeSheet = FoodLogSheet.EditGoals },
                                            modifier = Modifier.testTag("food_edit_goals_button"),
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                    ) {
                                        FrostedNumberPopInText(
                                            value = formatCommaNumber(dayCalories),
                                            style = MaterialTheme.typography.headlineLarge.copy(
                                                fontFeatureSettings = "tnum",
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "/ ${formatCommaNumber(activeCalorieGoal)} kcal",
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFeatureSettings = "tnum",
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(bottom = 6.dp),
                                        )
                                    }
                                    if (isViewingToday && todayDailyFueling?.statusLabel != null) {
                                        ZyqonInfoBadge(
                                            text = todayDailyFueling.statusLabel,
                                            highlighted = todayDailyFueling.isTrainingDay,
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                                    ZyqonVolumeBarRow(
                                        label = "Protein",
                                        valueLabel = "$dayProtein / ${food.proteinGoalG} g",
                                        progressFraction = dayProtein.toFloat() / food.proteinGoalG.coerceAtLeast(1),
                                        emphasized = true,
                                        animationKey = dayProtein,
                                    )
                                    ZyqonVolumeBarRow(
                                        label = "Carbs",
                                        valueLabel = "$dayCarbs / $activeCarbsGoalG g",
                                        progressFraction = dayCarbs.toFloat() / activeCarbsGoalG.coerceAtLeast(1),
                                        animationKey = dayCarbs,
                                    )
                                    ZyqonVolumeBarRow(
                                        label = "Fat",
                                        valueLabel = "$dayFat / ${food.fatGoalG} g",
                                        progressFraction = dayFat.toFloat() / food.fatGoalG.coerceAtLeast(1),
                                        animationKey = dayFat,
                                    )
                                }
                            }
                        }
                    }
                }

                if (food.savedMeals.isNotEmpty() && onLogSavedMealCombo != null) {
                    item(key = "food_saved_meals") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(horizontal = FrostedSpacing.pageGutter),
                        ) {
                            FrostedQuietCard(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                            ) {
                                val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                                    Text(
                                        text = "Saved meals",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    food.savedMeals.forEachIndexed { index, combo ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = combo.name,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = "${combo.defaultMealType.label} · ${combo.items.size} item${if (combo.items.size == 1) "" else "s"} · ${formatCommaNumber(combo.totalCalories)} kcal · P ${combo.totalProteinG}g",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            if (onDeleteSavedMealCombo != null) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(FrostedSize.minimumTouchTarget)
                                                        .clip(CircleShape)
                                                        .jellyClick(
                                                            scaleDownTo = ZyqonMotion.PressScaleCircle,
                                                            role = Role.Button,
                                                            haptic = FrostedHapticType.Tap,
                                                            onClick = { activeSheet = FoodLogSheet.ConfirmDeleteCombo(combo) },
                                                        )
                                                        .semantics { contentDescription = "Delete ${combo.name}" },
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = ZyqonIcons.Delete,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .size(FrostedSize.minimumTouchTarget)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f))
                                                    .jellyClick(
                                                        scaleDownTo = ZyqonMotion.PressScaleCircle,
                                                        role = Role.Button,
                                                        haptic = FrostedHapticType.Confirm,
                                                        onClick = {
                                                            onLogSavedMealCombo(combo, combo.defaultMealType, selectedDateIso)
                                                            showStatus("Logged ${combo.name} (+${formatCommaNumber(combo.totalCalories)} kcal)")
                                                        },
                                                    )
                                                    .semantics { contentDescription = "Log ${combo.name}" }
                                                    .testTag("food_log_saved_meal_${combo.id}"),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = ZyqonIcons.Add,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                        if (index < food.savedMeals.lastIndex) {
                                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "food_meals_list") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        FrostedQuietCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                        ) {
                            val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Meals",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (showCopyYesterday) {
                                        ZyqonCompactActionPill(
                                            label = "Copy Yesterday",
                                            icon = ZyqonIcons.Add,
                                            haptic = FrostedHapticType.Confirm,
                                            onClick = { onCopyYesterday(yesterdayIso, selectedDateIso) },
                                            modifier = Modifier.testTag("copy_yesterday_food_button"),
                                        )
                                    }
                                }

                                MealType.entries.forEachIndexed { index, meal ->
                                    val items = food.entriesFor(meal, selectedDateIso)
                                    val mealKcal = food.caloriesFor(meal, selectedDateIso)
                                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = meal.label,
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Text(
                                                    text = if (items.isEmpty()) {
                                                        "No items logged"
                                                    } else {
                                                        "${items.size} item${if (items.size == 1) "" else "s"} · $mealKcal kcal"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                if (items.isNotEmpty() && onSaveMealCombo != null) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(FrostedSize.minimumTouchTarget)
                                                            .clip(CircleShape)
                                                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                                                            .jellyClick(
                                                                scaleDownTo = ZyqonMotion.PressScaleCircle,
                                                                role = Role.Button,
                                                                onClick = {
                                                                    activeSheet = FoodLogSheet.SaveMealCombo(
                                                                        mealType = meal,
                                                                        items = items.map { it.toSavedMealItem() },
                                                                    )
                                                                },
                                                            )
                                                            .semantics { contentDescription = "Save ${meal.label} as meal combo" }
                                                            .testTag("save_meal_${meal.name.lowercase()}"),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Icon(
                                                            imageVector = ZyqonIcons.BookmarkOutlined,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(18.dp),
                                                        )
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(FrostedSize.minimumTouchTarget)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f))
                                                        .jellyClick(
                                                            scaleDownTo = ZyqonMotion.PressScaleCircle,
                                                            role = Role.Button,
                                                            onClick = { onAddFoodForMeal(meal, selectedDateIso) },
                                                        )
                                                        .semantics { contentDescription = "Add food to ${meal.label}" }
                                                        .testTag("add_food_${meal.name.lowercase()}"),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = ZyqonIcons.Add,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                            }
                                        }

                                        items.forEach { entry ->
                                            val portionSuffix = when {
                                                entry.gramsLogged != null -> "${entry.gramsLogged} g"
                                                entry.servings % 1.0 == 0.0 -> "${entry.servings.toInt()}× ${entry.servingLabel}"
                                                else -> "${"%.1f".format(entry.servings)}× ${entry.servingLabel}"
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(FrostedRadius.small))
                                                    .jellyClick(
                                                        scaleDownTo = ZyqonMotion.PressScaleCard,
                                                        role = Role.Button,
                                                        onClick = { activeSheet = FoodLogSheet.EditEntry(entry) },
                                                    )
                                                    .padding(vertical = FrostedSpacing.xxs),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = entry.name,
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    Text(
                                                        text = "$portionSuffix · ${entry.calories} kcal · P ${entry.proteinG}g",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(FrostedSize.minimumTouchTarget)
                                                        .clip(CircleShape)
                                                        .jellyClick(
                                                            scaleDownTo = ZyqonMotion.PressScaleCircle,
                                                            role = Role.Button,
                                                            haptic = FrostedHapticType.Reject,
                                                            onClick = { deleteWithUndo(entry) },
                                                        )
                                                        .semantics { contentDescription = "Remove ${entry.name}" },
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = ZyqonIcons.Delete,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (index < MealType.entries.lastIndex) {
                                        HorizontalDivider(thickness = 1.dp, color = dividerColor)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = ZyqonContentMaxWidth)
                    .padding(
                        start = FrostedSpacing.pageGutter,
                        end = FrostedSpacing.pageGutter,
                        top = FrostedSpacing.xs,
                        bottom = FrostedSpacing.md,
                    ),
            ) {
                ZyqonPrimaryActionButton(
                    text = "Log Food",
                    leadingIcon = ZyqonIcons.Restaurant,
                    onClick = { onAddFoodForMeal(defaultMealForNow, selectedDateIso) },
                    applyNavBarPadding = true,
                    modifier = Modifier.testTag("food_log_primary_button"),
                )
            }
        }

        val toastShape = RoundedCornerShape(FrostedRadius.medium)
        FrostedToastContainer(
            isOpen = showUndoToast && recentlyDeleted != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = ZyqonContentMaxWidth)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = FrostedSpacing.xxl + FrostedSpacing.xl + FrostedSpacing.sm,
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = toastShape,
                        ambientColor = Color.Black.copy(alpha = 0.10f),
                        spotColor = Color.Black.copy(alpha = 0.16f),
                    )
                    .clip(toastShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, toastShape)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        shape = toastShape,
                    )
                    .padding(horizontal = FrostedSpacing.md, vertical = FrostedSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                Text(
                    text = "Removed ${recentlyDeleted?.name.orEmpty()}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                ZyqonCompactActionPill(
                    label = "Undo",
                    icon = ZyqonIcons.ArrowBack,
                    onClick = {
                        recentlyDeleted?.let { onRestoreEntry(it) }
                        recentlyDeleted = null
                        showUndoToast = false
                    },
                )
            }
        }

        FrostedToastContainer(
            isOpen = showStatusToast && !showUndoToast,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = ZyqonContentMaxWidth)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = FrostedSpacing.xxl + FrostedSpacing.xl + FrostedSpacing.sm,
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = toastShape,
                        ambientColor = Color.Black.copy(alpha = 0.10f),
                        spotColor = Color.Black.copy(alpha = 0.16f),
                    )
                    .clip(toastShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, toastShape)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        shape = toastShape,
                    )
                    .padding(horizontal = FrostedSpacing.md, vertical = FrostedSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                Icon(
                    imageVector = ZyqonIcons.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = statusToastTitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }

    FrostedModalSheet(
        currentSheet = activeSheet,
        onDismissRequest = { activeSheet = null },
    ) { sheet ->
        when (sheet) {
            FoodLogSheet.EditGoals -> {
                var calGoal by remember(food.calorieGoal) { mutableIntStateOf(food.calorieGoal) }
                var proGoal by remember(food.proteinGoalG) { mutableIntStateOf(food.proteinGoalG) }
                var carbGoal by remember(food.carbsGoalG) { mutableIntStateOf(food.carbsGoalG) }
                var fatGoal by remember(food.fatGoalG) { mutableIntStateOf(food.fatGoalG) }

                ZyqonSheetContainer(
                    title = "Nutrition Goals",
                    primaryActionText = "Save Goals",
                    primaryActionTestTag = "food_save_goals_button",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        onUpdateNutritionGoals(calGoal, proGoal, carbGoal, fatGoal)
                        activeSheet = null
                    },
                ) {
                    ZyqonStepperRow(
                        label = "Calories",
                        valueText = "${formatCommaNumber(calGoal)} kcal",
                        canDecrement = calGoal > 1000,
                        canIncrement = calGoal < 6000,
                        onDecrement = { calGoal = (calGoal - 50).coerceAtLeast(1000) },
                        onIncrement = { calGoal = (calGoal + 50).coerceAtMost(6000) },
                        directInputText = calGoal.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { c -> calGoal = c.coerceIn(1000, 6000) } },
                    )
                    ZyqonStepperRow(
                        label = "Protein",
                        valueText = "$proGoal g",
                        canDecrement = proGoal > 30,
                        canIncrement = proGoal < 350,
                        onDecrement = { proGoal = (proGoal - 5).coerceAtLeast(30) },
                        onIncrement = { proGoal = (proGoal + 5).coerceAtMost(350) },
                        directInputText = proGoal.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { p -> proGoal = p.coerceIn(30, 350) } },
                    )
                    ZyqonStepperRow(
                        label = "Carbs",
                        valueText = "$carbGoal g",
                        canDecrement = carbGoal > 20,
                        canIncrement = carbGoal < 700,
                        onDecrement = { carbGoal = (carbGoal - 5).coerceAtLeast(20) },
                        onIncrement = { carbGoal = (carbGoal + 5).coerceAtMost(700) },
                        directInputText = carbGoal.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { cb -> carbGoal = cb.coerceIn(20, 700) } },
                    )
                    ZyqonStepperRow(
                        label = "Fat",
                        valueText = "$fatGoal g",
                        canDecrement = fatGoal > 15,
                        canIncrement = fatGoal < 250,
                        onDecrement = { fatGoal = (fatGoal - 5).coerceAtLeast(15) },
                        onIncrement = { fatGoal = (fatGoal + 5).coerceAtMost(250) },
                        directInputText = fatGoal.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { f -> fatGoal = f.coerceIn(15, 250) } },
                    )
                }
            }

            is FoodLogSheet.EditEntry -> {
                val entry = sheet.entry
                val catalogMatch = remember(entry.name, food.catalog) {
                    food.catalog.firstOrNull { it.name.equals(entry.name, ignoreCase = true) }
                }
                val baseFactor = entry.servings.coerceAtLeast(0.05)
                val perServingCal = catalogMatch?.caloriesPerServing?.toDouble() ?: (entry.calories / baseFactor)
                val perServingP = catalogMatch?.proteinG?.toDouble() ?: (entry.proteinG / baseFactor)
                val perServingC = catalogMatch?.carbsG?.toDouble() ?: (entry.carbsG / baseFactor)
                val perServingF = catalogMatch?.fatG?.toDouble() ?: (entry.fatG / baseFactor)

                val hadGrams = entry.gramsLogged != null && entry.gramsLogged > 0
                val origGrams = (entry.gramsLogged ?: 100).coerceAtLeast(1)

                var draftMeal by remember(entry.id) { mutableStateOf(entry.mealType) }
                var useGramsMode by remember(entry.id) { mutableStateOf(hadGrams) }
                var draftServings by remember(entry.id) { mutableDoubleStateOf(entry.servings.coerceIn(0.25, 20.0)) }
                var draftGrams by remember(entry.id) { mutableIntStateOf(origGrams) }

                val effectiveServings = if (hadGrams && useGramsMode) {
                    (entry.servings * (draftGrams.toDouble() / origGrams)).coerceIn(0.05, 20.0)
                } else {
                    draftServings
                }
                val newCalories = (perServingCal * effectiveServings).roundToInt()
                val newProtein = (perServingP * effectiveServings).roundToInt()
                val newCarbs = (perServingC * effectiveServings).roundToInt()
                val newFat = (perServingF * effectiveServings).roundToInt()

                ZyqonSheetContainer(
                    title = entry.name,
                    subtitle = "$newCalories kcal · P ${newProtein}g · C ${newCarbs}g · F ${newFat}g",
                    primaryActionText = "Save Changes",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        val updatedGrams = if (hadGrams && useGramsMode) {
                            draftGrams
                        } else {
                            entry.gramsLogged?.let { g ->
                                (g * (draftServings / baseFactor)).roundToInt().coerceAtLeast(1)
                            }
                        }
                        onUpdateEntry(
                            entry.id,
                            draftMeal,
                            effectiveServings,
                            updatedGrams,
                            newCalories,
                            newProtein,
                            newCarbs,
                            newFat,
                        )
                        activeSheet = null
                    },
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        MealType.entries.forEach { meal ->
                            ZyqonFilterChip(
                                label = meal.label,
                                selected = draftMeal == meal,
                                onClick = { draftMeal = meal },
                                modifier = Modifier.heightIn(min = FrostedSize.minimumTouchTarget),
                            )
                        }
                    }

                    if (hadGrams) {
                        ZyqonSegmentedToggle(
                            options = listOf("Servings", "Grams (g)"),
                            selectedIndex = if (useGramsMode) 1 else 0,
                            onSelected = { idx ->
                                val nextGramsMode = idx == 1
                                if (nextGramsMode != useGramsMode) {
                                    if (nextGramsMode) {
                                        draftGrams = (origGrams * (draftServings / baseFactor)).roundToInt().coerceIn(5, 2000)
                                    } else {
                                        draftServings = (entry.servings * (draftGrams.toDouble() / origGrams)).coerceIn(0.25, 20.0)
                                    }
                                    useGramsMode = nextGramsMode
                                }
                            },
                        )
                    }

                    if (hadGrams && useGramsMode) {
                        ZyqonStepperRow(
                            label = "Weight",
                            subtitle = "Step ±10 g",
                            valueText = "$draftGrams g",
                            canDecrement = draftGrams > 5,
                            canIncrement = draftGrams < 2000,
                            onDecrement = { draftGrams = (draftGrams - 10).coerceAtLeast(5) },
                            onIncrement = { draftGrams = (draftGrams + 10).coerceAtMost(2000) },
                            directInputText = draftGrams.toString(),
                            onDirectInput = { text ->
                                text.toIntOrNull()?.let { parsed ->
                                    draftGrams = parsed.coerceIn(5, 2000)
                                }
                            },
                        )
                    } else {
                        ZyqonStepperRow(
                            label = "Servings",
                            subtitle = entry.servingLabel,
                            valueText = if (draftServings % 1.0 == 0.0) {
                                "${draftServings.toInt()}"
                            } else {
                                "%.2f".format(Locale.US, draftServings).trimEnd('0').trimEnd('.')
                            },
                            canDecrement = draftServings > 0.25,
                            canIncrement = draftServings < 20.0,
                            onDecrement = { draftServings = (draftServings - 0.5).coerceAtLeast(0.25) },
                            onIncrement = { draftServings = (draftServings + 0.5).coerceAtMost(20.0) },
                            directInputText = if (draftServings % 1.0 == 0.0) "${draftServings.toInt()}" else "%.2f".format(Locale.US, draftServings).trimEnd('0').trimEnd('.'),
                            allowDecimal = true,
                            onDirectInput = { text ->
                                text.toDoubleOrNull()?.let { parsed ->
                                    draftServings = parsed.coerceIn(0.25, 20.0)
                                }
                            },
                        )
                    }

                    ZyqonPrimaryActionButton(
                        text = "Remove Entry",
                        destructive = true,
                        onClick = {
                            deleteWithUndo(entry)
                            activeSheet = null
                        },
                    )
                }
            }

            is FoodLogSheet.SaveMealCombo -> ZyqonSaveMealComboSheetContent(
                defaultName = "My ${sheet.mealType.label}",
                defaultMealType = sheet.mealType,
                items = sheet.items,
                onSave = { name, mealType ->
                    onSaveMealCombo?.invoke(name, mealType, sheet.items)
                    activeSheet = null
                    showStatus("Saved $name")
                },
            )

            is FoodLogSheet.ConfirmDeleteCombo -> ZyqonSheetContainer(
                title = "Delete \"${sheet.combo.name}\"?",
                subtitle = "This removes the saved meal combo. Past food logs stay intact.",
            ) {
                ZyqonSecondaryPillButton(
                    text = "Cancel",
                    onClick = { activeSheet = null },
                )
                ZyqonPrimaryActionButton(
                    text = "Delete meal",
                    destructive = true,
                    onClick = {
                        onDeleteSavedMealCombo?.invoke(sheet.combo.id)
                        activeSheet = null
                    },
                    modifier = Modifier.testTag("confirm_delete_saved_meal_button"),
                )
            }
        }
    }
}
