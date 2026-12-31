package com.aeswox.zqon.ui.wellness

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedMorphingMenuItem
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.motion.FrostedToastContainer
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.R
import com.aeswox.zqon.data.DailyFuelingTargets
import com.aeswox.zqon.data.FoodState
import com.aeswox.zqon.data.HydrationState
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.SavedMealCombo
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.computeDailyFuelingTargets
import com.aeswox.zqon.data.computeSweatHydrationBonusMl
import com.aeswox.zqon.data.effectiveHydrationGoalMl
import com.aeswox.zqon.data.formatCommaNumber
import com.aeswox.zqon.data.formatWaterVolume
import com.aeswox.zqon.ui.components.LocalZyqonUseNavRail
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonInteractiveCard
import com.aeswox.zqon.ui.components.ZyqonScreenHeader
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSectionHeader
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonFloatingOverflowOverlay
import com.aeswox.zqon.ui.components.ZyqonPreferenceToggleRow
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.components.ZyqonVolumeBarRow
import com.aeswox.zqon.ui.motion.ZyqonMotion
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private enum class NutritionSheet {
    MacroGoals,
    HydrationGoal,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    appState: ZyqonAppState,
    darkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onOpenFoodLog: () -> Unit,
    onOpenWaterIntake: () -> Unit,
    onAddFoodForMeal: (MealType) -> Unit,
    onQuickAddWater: (Int) -> Unit,
    onUpdateNutritionGoals: (Int, Int, Int, Int) -> Unit,
    onUpdateHydrationGoal: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onToggleTrainingDayFueling: (Boolean) -> Unit = {},
    onLogSavedMealCombo: ((SavedMealCombo) -> Unit)? = null,
) {
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val useNavRail = LocalZyqonUseNavRail.current
    val bottomClearance = if (useNavRail) {
        FrostedSpacing.lg + navigationBottomInset
    } else {
        FrostedSpacing.bottomChromeClearance + navigationBottomInset
    }
    val food = appState.food
    val hydration = appState.hydration
    val useMetricUnits = appState.preferences.useMetricUnits
    val dailyFueling = remember(appState) { computeDailyFuelingTargets(appState) }
    val sweatBonusMl = remember(appState) { computeSweatHydrationBonusMl(appState) }
    val effectiveWaterGoalMl = remember(appState) { effectiveHydrationGoalMl(appState) }
    val haptics = rememberFrostedHaptics()
    var activeSheet by remember { mutableStateOf<NutritionSheet?>(null) }
    var toastTitle by remember { mutableStateOf("") }
    var toastSubtitle by remember { mutableStateOf("") }
    var showToast by remember { mutableStateOf(false) }
    var toastNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(showToast, toastNonce) {
        if (showToast) {
            delay(1800L)
            showToast = false
        }
    }

    val nutritionHazeState = remember { HazeState() }
    val themeToggleLabel = stringResource(
        if (darkTheme) R.string.menu_light_mode else R.string.menu_dark_mode,
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("nutrition_tab_screen"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = nutritionHazeState)
                .background(MaterialTheme.colorScheme.background),
        ) {
            ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

            LazyColumn(
            modifier = Modifier
                .physicsBounceOverscroll()
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                top = FrostedSpacing.pageGutter,
                bottom = bottomClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            item(key = "nutrition_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    NutritionHeader(
                        caloriesRemaining = (dailyFueling.calorieGoal - food.totalCalories).coerceAtLeast(0),
                        darkTheme = darkTheme,
                        onOpenFoodLog = onOpenFoodLog,
                        onOpenWaterIntake = onOpenWaterIntake,
                        onEditNutritionGoals = { activeSheet = NutritionSheet.MacroGoals },
                        onEditHydrationGoal = { activeSheet = NutritionSheet.HydrationGoal },
                        onToggleDarkTheme = onToggleDarkTheme,
                    )
                }
            }

            item(key = "nutrition_calories_macros") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    CaloriesAndMacrosCard(
                        food = food,
                        dailyFueling = dailyFueling,
                        onClick = onOpenFoodLog,
                        onEditGoals = { activeSheet = NutritionSheet.MacroGoals },
                    )
                }
            }

            item(key = "nutrition_hydration") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    HydrationSummaryCard(
                        hydration = hydration,
                        effectiveGoalMl = effectiveWaterGoalMl,
                        sweatBonusMl = sweatBonusMl,
                        useMetricUnits = useMetricUnits,
                        onOpenWater = onOpenWaterIntake,
                        onEditGoal = { activeSheet = NutritionSheet.HydrationGoal },
                        onQuickAddWater = { amountMl ->
                            val crossedGoal = hydration.totalMl < effectiveWaterGoalMl && (hydration.totalMl + amountMl) >= effectiveWaterGoalMl
                            haptics.perform(if (crossedGoal) FrostedHapticType.Milestone else FrostedHapticType.Confirm)
                            toastTitle = "Logged +${formatWaterVolume(amountMl, useMetricUnits)} water"
                            toastSubtitle = "${formatWaterVolume(hydration.totalMl + amountMl, useMetricUnits)} / ${formatWaterVolume(effectiveWaterGoalMl, useMetricUnits)} today"
                            showToast = true
                            toastNonce++
                            onQuickAddWater(amountMl)
                        },
                    )
                }
            }

            if (food.savedMeals.isNotEmpty() && onLogSavedMealCombo != null) {
                item(key = "nutrition_saved_meals") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(horizontal = FrostedSpacing.pageGutter),
                    ) {
                        val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        FrostedQuietCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                                ZyqonSectionHeader(
                                    title = "Saved meals",
                                    trailingAction = if (food.savedMeals.size > 4) {
                                        {
                                            ZyqonCompactActionPill(
                                                label = "All saved",
                                                icon = ZyqonIcons.Restaurant,
                                                onClick = onOpenFoodLog,
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                )
                                food.savedMeals.take(4).forEachIndexed { index, combo ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = combo.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${combo.defaultMealType.label} · ${formatCommaNumber(combo.totalCalories)} kcal · P ${combo.totalProteinG}g",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(FrostedSpacing.sm))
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
                                                        onLogSavedMealCombo(combo)
                                                        toastTitle = "Logged ${combo.name}"
                                                        toastSubtitle = "+${formatCommaNumber(combo.totalCalories)} kcal to ${combo.defaultMealType.label}"
                                                        showToast = true
                                                        toastNonce++
                                                    },
                                                )
                                                .semantics { contentDescription = "Log ${combo.name}" }
                                                .testTag("nutrition_log_saved_meal_${combo.id}"),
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
                                    if (index < food.savedMeals.take(4).lastIndex) {
                                        HorizontalDivider(thickness = 1.dp, color = dividerColor)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "nutrition_meals") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    MealsSummaryCard(
                        food = food,
                        onOpenFoodLog = onOpenFoodLog,
                        onAddFoodForMeal = onAddFoodForMeal,
                    )
                }
            }
        }
        }
        ZyqonFloatingOverflowOverlay(
            items = listOf(
                FrostedMorphingMenuItem(
                    label = "Food Log",
                    icon = ZyqonIcons.Restaurant,
                    onClick = onOpenFoodLog,
                ),
                FrostedMorphingMenuItem(
                    label = "Hydration",
                    icon = ZyqonIcons.WaterDrop,
                    onClick = onOpenWaterIntake,
                ),
                FrostedMorphingMenuItem(
                    label = "Nutrition Goals",
                    icon = ZyqonIcons.Edit,
                    onClick = { activeSheet = NutritionSheet.MacroGoals },
                ),
                FrostedMorphingMenuItem(
                    label = "Hydration Goal",
                    icon = ZyqonIcons.Tune,
                    onClick = { activeSheet = NutritionSheet.HydrationGoal },
                ),
                FrostedMorphingMenuItem(
                    label = themeToggleLabel,
                    icon = if (darkTheme) ZyqonIcons.LightMode else ZyqonIcons.DarkMode,
                    onClick = onToggleDarkTheme,
                ),
            ),
            hazeState = nutritionHazeState,
            topPadding = FrostedSpacing.pageGutter,
            contentDescription = stringResource(R.string.cd_more_options),
            testTag = "nutrition_more_menu_button",
        )

        val toastShape = RoundedCornerShape(FrostedRadius.medium)
        FrostedToastContainer(
            isOpen = showToast,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = ZyqonContentMaxWidth)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = if (useNavRail) {
                        FrostedSpacing.md + navigationBottomInset
                    } else {
                        FrostedSpacing.bottomChromeClearance - FrostedSpacing.lg + navigationBottomInset
                    },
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
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ZyqonIcons.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = toastTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = toastSubtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    FrostedModalSheet(
        currentSheet = activeSheet,
        onDismissRequest = { activeSheet = null },
    ) { sheet ->
        when (sheet) {
            NutritionSheet.MacroGoals -> {
                var calGoal by remember(food.calorieGoal) { mutableIntStateOf(food.calorieGoal) }
                var proGoal by remember(food.proteinGoalG) { mutableIntStateOf(food.proteinGoalG) }
                var carbGoal by remember(food.carbsGoalG) { mutableIntStateOf(food.carbsGoalG) }
                var fatGoal by remember(food.fatGoalG) { mutableIntStateOf(food.fatGoalG) }

                ZyqonSheetContainer(
                    title = "Nutrition Goals",
                    subtitle = "Adjust daily calorie and macro targets",
                    primaryActionText = "Save Goals",
                    primaryActionTestTag = "nutrition_save_goals_button",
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
                        modifier = Modifier.testTag("nutrition_goal_calories_stepper"),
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
                        modifier = Modifier.testTag("nutrition_goal_protein_stepper"),
                    )
                    ZyqonStepperRow(
                        label = "Carbs",
                        valueText = "$carbGoal g",
                        canDecrement = carbGoal > 20,
                        canIncrement = carbGoal < 700,
                        onDecrement = { carbGoal = (carbGoal - 5).coerceAtLeast(20) },
                        onIncrement = { carbGoal = (carbGoal + 5).coerceAtMost(700) },
                        directInputText = carbGoal.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { c -> carbGoal = c.coerceIn(20, 700) } },
                        modifier = Modifier.testTag("nutrition_goal_carbs_stepper"),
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
                        modifier = Modifier.testTag("nutrition_goal_fat_stepper"),
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    ZyqonPreferenceToggleRow(
                        title = "Training-day carb cycling",
                        subtitle = "Shifts carbs up on workout days and down on rest days",
                        icon = ZyqonIcons.Bolt,
                        checked = appState.preferences.trainingDayFueling,
                        onCheckedChange = onToggleTrainingDayFueling,
                        switchTestTag = "nutrition_training_day_fueling_toggle",
                    )
                }
            }

            NutritionSheet.HydrationGoal -> {
                var goalMl by remember(hydration.goalMl) { mutableIntStateOf(hydration.goalMl) }
                val stepMl = if (useMetricUnits) 250 else 237

                ZyqonSheetContainer(
                    title = "Hydration Goal",
                    primaryActionText = "Save Goal",
                    primaryActionTestTag = "nutrition_save_hydration_goal_button",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        onUpdateHydrationGoal(goalMl)
                        activeSheet = null
                    },
                ) {
                    ZyqonStepperRow(
                        label = "Daily Target",
                        subtitle = if (useMetricUnits) "Step ±250 ml" else "Step ±8 oz",
                        valueText = formatWaterVolume(goalMl, useMetricUnits),
                        canDecrement = goalMl > 750,
                        canIncrement = goalMl < 6000,
                        onDecrement = { goalMl = (goalMl - stepMl).coerceAtLeast(750) },
                        onIncrement = { goalMl = (goalMl + stepMl).coerceAtMost(6000) },
                        directInputText = if (useMetricUnits) {
                            goalMl.toString()
                        } else {
                            (goalMl / 29.5735).roundToInt().toString()
                        },
                        onDirectInput = { text ->
                            text.toIntOrNull()?.let { parsed ->
                                val ml = if (useMetricUnits) parsed else (parsed * 29.5735).roundToInt()
                                goalMl = ml.coerceIn(750, 6000)
                            }
                        },
                        modifier = Modifier.testTag("nutrition_hydration_goal_stepper"),
                    )
                }
            }
        }
    }
}

@Composable
private fun NutritionHeader(
    caloriesRemaining: Int,
    darkTheme: Boolean,
    onOpenFoodLog: () -> Unit,
    onOpenWaterIntake: () -> Unit,
    onEditNutritionGoals: () -> Unit,
    onEditHydrationGoal: () -> Unit,
    onToggleDarkTheme: () -> Unit,
) {
    val themeToggleLabel = stringResource(
        if (darkTheme) R.string.menu_light_mode else R.string.menu_dark_mode,
    )

    ZyqonScreenHeader(
        eyebrow = "Daily Intake",
        title = "Nutrition",
        subtitle = "${formatCommaNumber(caloriesRemaining)} kcal left today",
        trailing = {
            Spacer(modifier = Modifier.size(FrostedSize.minimumTouchTarget))
        },
    )
}

@Composable
private fun CaloriesAndMacrosCard(
    food: FoodState,
    dailyFueling: DailyFuelingTargets,
    onClick: () -> Unit,
    onEditGoals: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ZyqonInteractiveCard(
        onClick = onClick,
        modifier = modifier.testTag("nutrition_calories_card"),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
                    ZyqonSectionEyebrow(text = "Calories & Macros")
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        FrostedNumberPopInText(
                            value = formatCommaNumber(food.totalCalories),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "/ ${formatCommaNumber(dailyFueling.calorieGoal)} kcal",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                    }
                    if (!dailyFueling.statusLabel.isNullOrBlank()) {
                        ZyqonInfoBadge(
                            text = dailyFueling.statusLabel,
                            highlighted = dailyFueling.isTrainingDay,
                        )
                    }
                }
                ZyqonCompactActionPill(
                    label = "Goals",
                    icon = ZyqonIcons.Edit,
                    onClick = onEditGoals,
                    modifier = Modifier.testTag("nutrition_edit_goals_button"),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                ZyqonVolumeBarRow(
                    label = "Protein",
                    valueLabel = "${food.totalProteinG} / ${dailyFueling.proteinGoalG} g",
                    progressFraction = food.totalProteinG.toFloat() / dailyFueling.proteinGoalG.coerceAtLeast(1),
                    emphasized = true,
                    animationKey = food.totalProteinG,
                )
                ZyqonVolumeBarRow(
                    label = "Carbs",
                    valueLabel = "${food.totalCarbsG} / ${dailyFueling.carbsGoalG} g",
                    progressFraction = food.totalCarbsG.toFloat() / dailyFueling.carbsGoalG.coerceAtLeast(1),
                    animationKey = food.totalCarbsG,
                )
                ZyqonVolumeBarRow(
                    label = "Fat",
                    valueLabel = "${food.totalFatG} / ${dailyFueling.fatGoalG} g",
                    progressFraction = food.totalFatG.toFloat() / dailyFueling.fatGoalG.coerceAtLeast(1),
                    animationKey = food.totalFatG,
                )
            }
        }
    }
}

@Composable
private fun HydrationSummaryCard(
    hydration: HydrationState,
    effectiveGoalMl: Int,
    sweatBonusMl: Int,
    useMetricUnits: Boolean,
    onOpenWater: () -> Unit,
    onEditGoal: () -> Unit,
    onQuickAddWater: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstMl = if (useMetricUnits) 250 else 237
    val secondMl = if (useMetricUnits) 500 else 473
    val todayCount = hydration.todayEntries.size
    val effectiveProgress = if (effectiveGoalMl <= 0) 0f else (hydration.totalMl.toFloat() / effectiveGoalMl).coerceIn(0f, 1f)

    ZyqonInteractiveCard(
        onClick = onOpenWater,
        modifier = modifier.testTag("nutrition_hydration_card"),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = ZyqonIcons.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        ZyqonSectionEyebrow(text = "Hydration")
                        Text(
                            text = "${formatWaterVolume(hydration.totalMl, useMetricUnits)} / ${formatWaterVolume(effectiveGoalMl, useMetricUnits)}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (sweatBonusMl > 0) {
                            Text(
                                text = "+${formatWaterVolume(sweatBonusMl, useMetricUnits)} workout bonus",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                ZyqonCompactActionPill(
                    label = "Edit Goal",
                    icon = ZyqonIcons.Edit,
                    onClick = onEditGoal,
                    modifier = Modifier.testTag("nutrition_edit_water_goal_button"),
                )
            }

            ZyqonVolumeBarRow(
                label = "Daily Water Goal",
                valueLabel = "$todayCount entr${if (todayCount == 1) "y" else "ies"}",
                progressFraction = effectiveProgress,
                emphasized = true,
                animationKey = hydration.totalMl,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                ZyqonSecondaryPillButton(
                    text = "+${formatWaterVolume(firstMl, useMetricUnits)}",
                    leadingIcon = ZyqonIcons.WaterDrop,
                    onClick = { onQuickAddWater(firstMl) },
                    haptic = FrostedHapticType.None,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nutrition_water_250"),
                )
                ZyqonSecondaryPillButton(
                    text = "+${formatWaterVolume(secondMl, useMetricUnits)}",
                    leadingIcon = ZyqonIcons.WaterDrop,
                    onClick = { onQuickAddWater(secondMl) },
                    haptic = FrostedHapticType.None,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nutrition_water_500"),
                )
            }
        }
    }
}

@Composable
private fun MealsSummaryCard(
    food: FoodState,
    onOpenFoodLog: () -> Unit,
    onAddFoodForMeal: (MealType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    FrostedQuietCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
            ZyqonSectionHeader(
                title = "Meals",
                trailingAction = {
                    ZyqonCompactActionPill(
                        label = "Food Log",
                        icon = ZyqonIcons.Restaurant,
                        onClick = onOpenFoodLog,
                    )
                },
            )

            MealType.entries.forEachIndexed { index, meal ->
                val items = food.entriesFor(meal)
                val mealKcal = food.caloriesFor(meal)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(FrostedRadius.small))
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleCard,
                            role = Role.Button,
                            onClick = onOpenFoodLog,
                        )
                        .padding(vertical = FrostedSpacing.xxs),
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
                                "No items logged yet"
                            } else {
                                "${items.size} ${if (items.size == 1) "item" else "items"} · $mealKcal kcal"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.width(FrostedSpacing.sm))

                    Box(
                        modifier = Modifier
                            .size(FrostedSize.minimumTouchTarget)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f))
                            .jellyClick(
                                scaleDownTo = ZyqonMotion.PressScaleCircle,
                                role = Role.Button,
                                onClick = { onAddFoodForMeal(meal) },
                            )
                            .semantics { contentDescription = "Add food to ${meal.label}" }
                            .testTag("nutrition_add_${meal.name.lowercase()}"),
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

                if (index < MealType.entries.lastIndex) {
                    HorizontalDivider(thickness = 1.dp, color = dividerColor)
                }
            }
        }
    }
}
