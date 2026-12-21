package com.aeswox.zqon.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedActivityTimelineChart
import com.aeswox.frostedjelly.core.components.FrostedChartEntry
import com.aeswox.frostedjelly.core.components.FrostedMagneticSlider
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedToastContainer
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.R
import com.aeswox.zqon.data.ExperienceLevel
import com.aeswox.zqon.data.MartialArtStyle
import com.aeswox.zqon.data.TrainingFocus
import com.aeswox.zqon.data.TrainingPhase
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.estimateSmartNutritionGoals
import com.aeswox.zqon.data.formatBirthdayDisplay
import com.aeswox.zqon.data.formatCommaNumber
import com.aeswox.zqon.data.formatHeight
import com.aeswox.zqon.data.formatWeight
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.AthletePose
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonBirthdayPickerSheetContent
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonPreferenceBadgeRow
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSegmentedToggle
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.components.athleteModelDrawableRes
import com.aeswox.zqon.ui.motion.ZyqonMotion
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class ProfileSheet {
    DisplayName,
    Height,
    BodyWeight,
    TargetWeight,
    Birthday,
    TrainingFocusPicker,
    ExperienceLevelPicker,
    MartialArtsPicker,
    SmartNutrition,
}

private val WeeklyGoalChoices = listOf(2, 3, 4, 5, 6, 7)
private val WeeklyGoalStopLabels = listOf("2d", "3d", "4d", "5d", "6d", "7d")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    appState: ZyqonAppState,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onUpdateUserName: (String) -> Unit,
    onSelectAthleteGender: (AthleteGender) -> Unit,
    onUpdateBodyWeightKg: (Double) -> Unit,
    onUpdateHeightCm: (Int) -> Unit,
    onUpdateTargetWeightKg: (Double) -> Unit,
    onUpdateBirthdayIso: (String) -> Unit,
    onSelectTrainingFocus: (TrainingFocus) -> Unit,
    onSelectTrainingPhase: (TrainingPhase) -> Unit,
    onSelectExperienceLevel: (ExperienceLevel) -> Unit,
    onSelectMartialArts: (Set<MartialArtStyle>) -> Unit = {},
    onApplySmartNutritionGoals: (Int, Int, Int, Int) -> Unit,
    onSelectWeeklyGoal: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val prefs = appState.preferences
    var activeSheet by remember { mutableStateOf<ProfileSheet?>(null) }
    var statusBannerMessage by remember { mutableStateOf<String?>(null) }
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val bmiText = "BMI ${"%.1f".format(appState.bmi)} · ${appState.bmiCategory}"

    val smartSuggestion = remember(
        prefs.athleteGender,
        appState.ageYears,
        appState.heightCm,
        appState.bodyWeightKg,
        appState.targetWeightKg,
        prefs.weeklyGoal,
        prefs.trainingFocus,
        prefs.trainingPhase,
    ) {
        estimateSmartNutritionGoals(
            gender = prefs.athleteGender,
            ageYears = appState.ageYears,
            heightCm = appState.heightCm,
            bodyWeightKg = appState.bodyWeightKg,
            targetWeightKg = appState.targetWeightKg,
            weeklyWorkouts = prefs.weeklyGoal,
            trainingFocus = prefs.trainingFocus,
            trainingPhase = prefs.trainingPhase,
        )
    }

    LaunchedEffect(statusBannerMessage) {
        if (!statusBannerMessage.isNullOrBlank()) {
            delay(3000L)
            statusBannerMessage = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("profile_tab_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        LazyColumn(
            modifier = Modifier
                .physicsBounceOverscroll()
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(
                top = FrostedSpacing.sm,
                bottom = FrostedSpacing.xl + navigationBottomInset,
            ),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            item(key = "profile_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ProfileHeader(
                        onBack = onBack,
                        onOpenSettings = onOpenSettings,
                    )
                }
            }

            item(key = "profile_identity_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ProfileIdentityCard(
                        appState = appState,
                    )
                }
            }

            item(key = "profile_weight_trend") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ProfileWeightTrendCard(
                        appState = appState,
                        onLogWeight = { activeSheet = ProfileSheet.BodyWeight },
                    )
                }
            }

            item(key = "profile_personal_details") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    ZyqonSectionEyebrow(
                        text = "Personal Details",
                        modifier = Modifier.padding(start = FrostedSpacing.pageGutter),
                    )
                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                            ZyqonPreferenceBadgeRow(
                                title = "Display Name",
                                subtitle = "Shown on Home greeting & profile",
                                icon = ZyqonIcons.ProfileOutlined,
                                badgeText = appState.userName,
                                onClick = { activeSheet = ProfileSheet.DisplayName },
                                modifier = Modifier.testTag("profile_name_row"),
                            )

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                Column {
                                    Text(
                                        text = "Gender",
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Sets male or female 3D model & muscle map",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                ZyqonSegmentedToggle(
                                    options = listOf("Male", "Female"),
                                    selectedIndex = if (prefs.athleteGender == AthleteGender.Male) 0 else 1,
                                    onSelected = { idx ->
                                        onSelectAthleteGender(
                                            if (idx == 0) AthleteGender.Male else AthleteGender.Female,
                                        )
                                    },
                                    modifier = Modifier.testTag("profile_gender_toggle"),
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceBadgeRow(
                                title = "Birthday",
                                subtitle = formatBirthdayDisplay(appState.birthdayIso) ?: "Auto-updates your age each year",
                                icon = ZyqonIcons.CalendarToday,
                                badgeText = "${appState.ageYears} yrs",
                                onClick = { activeSheet = ProfileSheet.Birthday },
                                modifier = Modifier.testTag("profile_birthday_row"),
                            )

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceBadgeRow(
                                title = "Height",
                                subtitle = if (prefs.useMetricUnits) "Centimeters (cm)" else "Feet & inches",
                                icon = ZyqonIcons.AccessibilityNew,
                                badgeText = formatHeight(appState.heightCm, prefs.useMetricUnits),
                                onClick = { activeSheet = ProfileSheet.Height },
                                modifier = Modifier.testTag("profile_height_row"),
                            )

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceBadgeRow(
                                title = "Weight",
                                subtitle = "$bmiText · Muscle mass can raise BMI",
                                icon = ZyqonIcons.Scale,
                                badgeText = formatWeight(appState.bodyWeightKg, prefs.useMetricUnits),
                                onClick = { activeSheet = ProfileSheet.BodyWeight },
                                modifier = Modifier.testTag("profile_weight_row"),
                            )

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceBadgeRow(
                                title = "Target Weight",
                                subtitle = "Goal body weight reference",
                                icon = ZyqonIcons.Tune,
                                badgeText = formatWeight(appState.targetWeightKg, prefs.useMetricUnits),
                                onClick = { activeSheet = ProfileSheet.TargetWeight },
                                modifier = Modifier.testTag("profile_target_weight_row"),
                            )
                        }
                    }
                }
            }

            item(key = "profile_training_goals") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    ZyqonSectionEyebrow(
                        text = "Training & Goals",
                        modifier = Modifier.padding(start = FrostedSpacing.pageGutter),
                    )
                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                            ZyqonPreferenceBadgeRow(
                                title = "Training Focus",
                                subtitle = prefs.trainingFocus.subtitle,
                                icon = ZyqonIcons.iconForKey(prefs.trainingFocus.iconKey),
                                badgeText = prefs.trainingFocus.title,
                                onClick = { activeSheet = ProfileSheet.TrainingFocusPicker },
                                modifier = Modifier.testTag("profile_focus_row"),
                            )

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceBadgeRow(
                                title = "Experience Level",
                                subtitle = "Adjusts routine complexity",
                                icon = ZyqonIcons.Bolt,
                                badgeText = appState.experienceLevel.label,
                                onClick = { activeSheet = ProfileSheet.ExperienceLevelPicker },
                                modifier = Modifier.testTag("profile_experience_row"),
                            )

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            val maCount = prefs.selectedMartialArts.size
                            ZyqonPreferenceBadgeRow(
                                title = "Martial Arts Styles",
                                subtitle = if (maCount == 0) {
                                    "Choose styles to bundle with training"
                                } else {
                                    prefs.selectedMartialArts.take(3).joinToString(", ") { it.label } +
                                        if (maCount > 3) " +${maCount - 3} more" else ""
                                },
                                icon = ZyqonIcons.FitnessCenter,
                                badgeText = if (maCount == 0) "None" else "$maCount selected",
                                onClick = { activeSheet = ProfileSheet.MartialArtsPicker },
                                modifier = Modifier.testTag("profile_martial_arts_row"),
                            )

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                Column {
                                    Text(
                                        text = "Nutrition Phase",
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = prefs.trainingPhase.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                ZyqonSegmentedToggle(
                                    options = TrainingPhase.entries.map { it.label },
                                    selectedIndex = TrainingPhase.entries.indexOf(prefs.trainingPhase),
                                    onSelected = { idx ->
                                        onSelectTrainingPhase(TrainingPhase.entries[idx])
                                    },
                                    modifier = Modifier.testTag("profile_training_phase_toggle"),
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceBadgeRow(
                                title = "Smart Macro Estimator",
                                subtitle = "${smartSuggestion.goalSummary} · TDEE ${formatCommaNumber(smartSuggestion.tdee)} kcal",
                                icon = ZyqonIcons.Restaurant,
                                badgeText = "${formatCommaNumber(smartSuggestion.calorieGoal)} kcal",
                                onClick = { activeSheet = ProfileSheet.SmartNutrition },
                                modifier = Modifier.testTag("profile_smart_nutrition_row"),
                            )
                        }
                    }

                    val goalIndex = WeeklyGoalChoices.indexOf(prefs.weeklyGoal)
                        .let { if (it >= 0) it else 2 }
                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                        ) {
                            Text(
                                text = "Weekly goal",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "${prefs.weeklyGoal} workouts / wk",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        FrostedMagneticSlider(
                            value = goalIndex,
                            onValueChange = { idx ->
                                onSelectWeeklyGoal(WeeklyGoalChoices[idx])
                            },
                            stops = WeeklyGoalStopLabels,
                            contentDescription = "Weekly workout goal",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = FrostedSpacing.md)
                                .testTag("profile_weekly_goal_slider"),
                        )
                    }
                }
            }
        }

        val toastShape = RoundedCornerShape(FrostedRadius.medium)
        FrostedToastContainer(
            isOpen = !statusBannerMessage.isNullOrBlank(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = ZyqonContentMaxWidth)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = FrostedSpacing.md + navigationBottomInset,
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
                    text = statusBannerMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                ZyqonCompactActionPill(
                    label = "Dismiss",
                    icon = ZyqonIcons.Close,
                    onClick = { statusBannerMessage = null },
                )
            }
        }
    }

    FrostedModalSheet(
        currentSheet = activeSheet,
        onDismissRequest = { activeSheet = null },
    ) { sheet ->
        when (sheet) {
            ProfileSheet.DisplayName -> {
                var draftName by remember(appState.userName) { mutableStateOf(appState.userName) }
                val canSaveName = draftName.trim().isNotEmpty()
                ZyqonSheetContainer(
                    title = "Display Name",
                    subtitle = "Update the name shown on your Home screen and profile",
                ) {
                    Text(
                        text = "Name",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it },
                        singleLine = true,
                        isError = !canSaveName,
                        supportingText = if (!canSaveName) {
                            { Text("Enter a display name.") }
                        } else {
                            null
                        },
                        placeholder = { Text("Your name") },
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input"),
                    )
                    ZyqonPrimaryActionButton(
                        text = "Save Name",
                        enabled = canSaveName,
                        onClick = {
                            onUpdateUserName(draftName.trim())
                            activeSheet = null
                        },
                        modifier = Modifier.testTag("profile_save_name_button"),
                    )
                }
            }

            ProfileSheet.Height -> {
                val useMetric = prefs.useMetricUnits
                ZyqonSheetContainer(
                    title = "Height",
                    subtitle = "BMI ${"%.1f".format(appState.bmi)} · ${appState.bmiCategory}",
                    primaryActionText = stringResource(R.string.sheet_close),
                    primaryActionTestTag = "profile_height_done_button",
                    onPrimaryAction = { activeSheet = null },
                ) {
                    ZyqonStepperRow(
                        label = "Current Height",
                        subtitle = if (useMetric) "±1 cm" else "±1 in (total inches)",
                        valueText = formatHeight(appState.heightCm, useMetric),
                        onDecrement = {
                            val nextCm = if (useMetric) {
                                appState.heightCm - 1
                            } else {
                                (((appState.heightCm / 2.54).roundToInt() - 1) * 2.54).roundToInt()
                            }
                            onUpdateHeightCm(nextCm)
                        },
                        onIncrement = {
                            val nextCm = if (useMetric) {
                                appState.heightCm + 1
                            } else {
                                (((appState.heightCm / 2.54).roundToInt() + 1) * 2.54).roundToInt()
                            }
                            onUpdateHeightCm(nextCm)
                        },
                        directInputText = if (useMetric) {
                            appState.heightCm.toString()
                        } else {
                            (appState.heightCm / 2.54).roundToInt().toString()
                        },
                        onDirectInput = { text ->
                            text.toIntOrNull()?.let { parsed ->
                                val cm = if (useMetric) parsed else (parsed * 2.54).roundToInt()
                                onUpdateHeightCm(cm)
                            }
                        },
                        modifier = Modifier.testTag("profile_height_stepper"),
                    )
                }
            }

            ProfileSheet.BodyWeight -> {
                val useMetric = prefs.useMetricUnits
                val stepKg = if (useMetric) 0.5 else (1.0 / 2.20462)
                ZyqonSheetContainer(
                    title = "Body Weight",
                    subtitle = "$bmiText · Logs one daily entry for your weight trend",
                    primaryActionText = stringResource(R.string.sheet_close),
                    primaryActionTestTag = "profile_weight_done_button",
                    onPrimaryAction = { activeSheet = null },
                ) {
                    ZyqonStepperRow(
                        label = "Current Weight",
                        subtitle = if (useMetric) "±0.5 kg" else "±1 lb",
                        valueText = formatWeight(appState.bodyWeightKg, useMetric),
                        onDecrement = { onUpdateBodyWeightKg(appState.bodyWeightKg - stepKg) },
                        onIncrement = { onUpdateBodyWeightKg(appState.bodyWeightKg + stepKg) },
                        allowDecimal = true,
                        commitOnType = false,
                        directInputText = if (useMetric) {
                            "%.1f".format(appState.bodyWeightKg).trimEnd('0').trimEnd('.')
                        } else {
                            (appState.bodyWeightKg * 2.20462).roundToInt().toString()
                        },
                        onDirectInput = { text ->
                            text.toDoubleOrNull()?.let { parsed ->
                                val kg = if (useMetric) parsed else parsed / 2.20462
                                onUpdateBodyWeightKg(kg)
                            }
                        },
                        modifier = Modifier.testTag("profile_weight_stepper"),
                    )
                }
            }

            ProfileSheet.TargetWeight -> {
                val useMetric = prefs.useMetricUnits
                val stepKg = if (useMetric) 0.5 else (1.0 / 2.20462)
                ZyqonSheetContainer(
                    title = "Target Weight",
                    subtitle = "Set your goal body weight",
                    primaryActionText = stringResource(R.string.sheet_close),
                    primaryActionTestTag = "profile_target_weight_done_button",
                    onPrimaryAction = { activeSheet = null },
                ) {
                    ZyqonStepperRow(
                        label = "Goal Weight",
                        subtitle = if (useMetric) "±0.5 kg" else "±1 lb",
                        valueText = formatWeight(appState.targetWeightKg, useMetric),
                        onDecrement = { onUpdateTargetWeightKg(appState.targetWeightKg - stepKg) },
                        onIncrement = { onUpdateTargetWeightKg(appState.targetWeightKg + stepKg) },
                        allowDecimal = true,
                        commitOnType = false,
                        directInputText = if (useMetric) {
                            "%.1f".format(appState.targetWeightKg).trimEnd('0').trimEnd('.')
                        } else {
                            (appState.targetWeightKg * 2.20462).roundToInt().toString()
                        },
                        onDirectInput = { text ->
                            text.toDoubleOrNull()?.let { parsed ->
                                onUpdateTargetWeightKg(if (useMetric) parsed else parsed / 2.20462)
                            }
                        },
                        modifier = Modifier.testTag("profile_target_weight_stepper"),
                    )
                }
            }

            ProfileSheet.Birthday -> {
                ZyqonBirthdayPickerSheetContent(
                    initialBirthdayIso = appState.birthdayIso,
                    fallbackAgeYears = appState.ageYears,
                    onConfirm = { pickedIso ->
                        onUpdateBirthdayIso(pickedIso)
                        activeSheet = null
                    },
                    modifier = Modifier.testTag("profile_birthday_stepper"),
                )
            }

            ProfileSheet.TrainingFocusPicker -> {
                ZyqonSheetContainer(
                    title = "Training Focus",
                    subtitle = "Guides your recommended workouts and weekly balance",
                    primaryActionText = "Done",
                    onPrimaryAction = { activeSheet = null },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                        TrainingFocus.entries.forEach { focus ->
                            val isSelected = prefs.trainingFocus == focus
                            ProfileSelectableOptionRow(
                                title = focus.title,
                                subtitle = focus.subtitle,
                                selected = isSelected,
                                onClick = { onSelectTrainingFocus(focus) },
                            )
                        }
                    }
                }
            }

            ProfileSheet.ExperienceLevelPicker -> {
                ZyqonSheetContainer(
                    title = "Experience Level",
                    subtitle = "Choose the training tier that matches your background",
                    primaryActionText = "Done",
                    onPrimaryAction = { activeSheet = null },
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        ExperienceLevel.entries.forEach { level ->
                            ZyqonFilterChip(
                                label = level.label,
                                selected = appState.experienceLevel == level,
                                onClick = { onSelectExperienceLevel(level) },
                                modifier = Modifier.heightIn(min = FrostedSize.minimumTouchTarget),
                            )
                        }
                    }
                }
            }

            ProfileSheet.MartialArtsPicker -> {
                ZyqonSheetContainer(
                    title = "Martial Arts Styles",
                    subtitle = "All chosen styles are paired with matching muscle-group days",
                    primaryActionText = "Done",
                    onPrimaryAction = { activeSheet = null },
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        MartialArtStyle.entries.forEach { style ->
                            val isSelected = style in prefs.selectedMartialArts
                            ZyqonFilterChip(
                                label = style.label,
                                selected = isSelected,
                                onClick = {
                                    val next = if (isSelected) {
                                        prefs.selectedMartialArts - style
                                    } else {
                                        prefs.selectedMartialArts + style
                                    }
                                    onSelectMartialArts(next)
                                },
                                modifier = Modifier.heightIn(min = FrostedSize.minimumTouchTarget),
                            )
                        }
                    }
                }
            }

            ProfileSheet.SmartNutrition -> {
                ZyqonSheetContainer(
                    title = "Smart Calorie & Macro Estimate",
                    subtitle = "Mifflin-St Jeor estimate from your age, height, weight, phase & ${prefs.weeklyGoal}d/wk goal",
                    primaryActionText = "Apply to Nutrition Goals",
                    primaryActionTestTag = "profile_apply_smart_goals_button",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        onApplySmartNutritionGoals(
                            smartSuggestion.calorieGoal,
                            smartSuggestion.proteinGoalG,
                            smartSuggestion.carbsGoalG,
                            smartSuggestion.fatGoalG,
                        )
                        statusBannerMessage =
                            "Applied smart nutrition goals (${formatCommaNumber(smartSuggestion.calorieGoal)} kcal)"
                        activeSheet = null
                    },
                ) {
                    ZyqonSegmentedToggle(
                        options = TrainingPhase.entries.map { it.label },
                        selectedIndex = TrainingPhase.entries.indexOf(prefs.trainingPhase),
                        onSelected = { idx -> onSelectTrainingPhase(TrainingPhase.entries[idx]) },
                        modifier = Modifier.testTag("profile_smart_phase_toggle"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                    ) {
                        ProfileSmartGoalMetric("BMR", "${formatCommaNumber(smartSuggestion.bmr)} kcal", Modifier.weight(1f))
                        ProfileSmartGoalMetric("TDEE", "${formatCommaNumber(smartSuggestion.tdee)} kcal", Modifier.weight(1f))
                        ProfileSmartGoalMetric("Target", "${formatCommaNumber(smartSuggestion.calorieGoal)} kcal", Modifier.weight(1f))
                    }
                    HorizontalDivider(thickness = 1.dp, color = dividerColor)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                    ) {
                        ProfileSmartGoalMetric("Protein", "${smartSuggestion.proteinGoalG} g", Modifier.weight(1f))
                        ProfileSmartGoalMetric("Carbs", "${smartSuggestion.carbsGoalG} g", Modifier.weight(1f))
                        ProfileSmartGoalMetric("Fat", "${smartSuggestion.fatGoalG} g", Modifier.weight(1f))
                    }
                    Text(
                        text = smartSuggestion.goalSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    ZyqonSubscreenHeader(
        title = stringResource(R.string.profile_title),
        onBack = onBack,
        trailing = {
            ZyqonCircleIconButton(
                icon = ZyqonIcons.Settings,
                contentDescription = "Open Settings",
                onClick = onOpenSettings,
                modifier = Modifier.testTag("profile_settings_button"),
            )
        },
    )
}

@Composable
private fun ProfileIdentityCard(
    appState: ZyqonAppState,
    modifier: Modifier = Modifier,
) {
    val useMetricUnits = appState.preferences.useMetricUnits
    val weightValue = if (useMetricUnits) {
        if (appState.bodyWeightKg % 1.0 == 0.0) {
            appState.bodyWeightKg.toInt().toString()
        } else {
            "%.1f".format(appState.bodyWeightKg)
        }
    } else {
        (appState.bodyWeightKg * 2.20462).roundToInt().toString()
    }
    val weightLabel = stringResource(
        if (useMetricUnits) R.string.profile_stat_weight_kg_label else R.string.profile_stat_weight_lb_label,
    )

    FrostedQuietCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_identity_card"),
        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(
                            id = athleteModelDrawableRes(
                                gender = appState.preferences.athleteGender,
                                pose = AthletePose.Front,
                            ),
                        ),
                        contentDescription = stringResource(R.string.cd_profile_avatar),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = 2.0f
                                scaleY = 2.0f
                                transformOrigin = TransformOrigin(0.5f, 0.14f)
                            },
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                ) {
                    Text(
                        text = appState.userName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${appState.experienceLevel.label} · ${appState.preferences.trainingFocus.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                ProfileSummaryMetric(
                    value = "${appState.totalLifetimeWorkouts}",
                    label = stringResource(R.string.profile_stat_workouts_label),
                    modifier = Modifier.weight(1f),
                )
                ProfileSummaryMetric(
                    value = "${appState.streakDays}d",
                    label = stringResource(R.string.profile_stat_streak_label),
                    modifier = Modifier.weight(1f),
                )
                ProfileSummaryMetric(
                    value = weightValue,
                    label = weightLabel,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ProfileSummaryMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ProfileWeightTrendCard(
    appState: ZyqonAppState,
    onLogWeight: () -> Unit,
) {
    val useMetric = appState.preferences.useMetricUnits
    val diffKg = appState.bodyWeightKg - appState.targetWeightKg
    val goalDeltaText = when {
        abs(diffKg) < 0.25 -> "At target weight"
        diffKg > 0 -> "${formatWeight(abs(diffKg), useMetric)} above target"
        else -> "${formatWeight(abs(diffKg), useMetric)} below target"
    }

    val chartEntries = remember(appState.weightHistory, useMetric) {
        val fmt = DateTimeFormatter.ofPattern("M/d", Locale.US)
        appState.weightHistory.takeLast(7).map { point ->
            val label = runCatching { LocalDate.parse(point.dateIso).format(fmt) }.getOrElse { point.dateIso }
            val displayVal = if (useMetric) point.weightKg.roundToInt() else (point.weightKg * 2.20462).roundToInt()
            FrostedChartEntry(label = label, value = displayVal.toLong())
        }
    }

    if (chartEntries.size >= 2) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    ZyqonSectionEyebrow(text = "Weight Trend")
                    Text(
                        text = "${formatWeight(appState.bodyWeightKg, useMetric)} · BMI ${"%.1f".format(appState.bmi)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = goalDeltaText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ZyqonCompactActionPill(
                    label = "Log Weight",
                    icon = ZyqonIcons.Edit,
                    onClick = onLogWeight,
                    modifier = Modifier.testTag("profile_log_weight_pill"),
                )
            }

            FrostedActivityTimelineChart(
                entries = chartEntries,
                rangeLabel = "Recent Check-ins",
                animationKey = chartEntries.size,
                title = "Weight History",
                unitLabel = if (useMetric) "kg" else "lb",
                showValues = true,
                chartHeight = 192.dp,
                trailingBadge = {
                    ZyqonInfoBadge(text = "${appState.weightHistory.size} days")
                },
            )
        }
    } else {
        FrostedQuietCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        ZyqonSectionEyebrow(text = "Weight Trend")
                        Text(
                            text = "${formatWeight(appState.bodyWeightKg, useMetric)} · BMI ${"%.1f".format(appState.bmi)}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = goalDeltaText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ZyqonCompactActionPill(
                        label = "Log Weight",
                        icon = ZyqonIcons.Edit,
                        onClick = onLogWeight,
                        modifier = Modifier.testTag("profile_log_weight_pill"),
                    )
                }

                Text(
                    text = "Update your weight on different days to build a weight trend chart.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ProfileSmartGoalMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ProfileSelectableOptionRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(FrostedRadius.medium)
    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val bg = if (selected) {
        MaterialTheme.colorScheme.surfaceContainerHighest
    } else {
        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = FrostedSize.minimumTouchTarget)
            .clip(shape)
            .onFocusChanged { focused = it.isFocused }
            .background(bg, shape)
            .drawBehind {
                if (focused) {
                    drawRect(focusColor)
                }
            }
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCard,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .semantics { this.selected = selected }
            .padding(horizontal = FrostedSpacing.md, vertical = FrostedSpacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = if (selected) ZyqonIcons.CheckCircle else ZyqonIcons.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}
