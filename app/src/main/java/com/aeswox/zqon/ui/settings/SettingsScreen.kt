package com.aeswox.zqon.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedMagneticSlider
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedToastContainer
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.BodyVisualStyle
import com.aeswox.zqon.data.ThemeMode
import com.aeswox.zqon.data.WeekStartDay
import com.aeswox.zqon.data.ZyqonAppState
import com.aeswox.zqon.data.formatClock12h
import com.aeswox.zqon.data.formatHeight
import com.aeswox.zqon.data.formatRestSeconds
import com.aeswox.zqon.data.formatWeight
import com.aeswox.zqon.health.HealthConnectAvailability
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.AthletePose
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonInteractiveCard
import com.aeswox.zqon.ui.components.ZyqonPreferenceBadgeRow
import com.aeswox.zqon.ui.components.ZyqonPreferenceToggleRow
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSecondaryPillButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSegmentedToggle
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.components.athleteModelDrawableRes

private enum class SettingsSheet {
    ReminderTime,
    ConfirmReset,
}

private val RestTimerChoices = listOf(30, 45, 60, 90, 120, 180)
private val RestTimerStopLabels = listOf("30s", "45s", "60s", "90s", "2m", "3m")
private val WeightStepChoicesKg = listOf(1.0, 2.5, 5.0)
private val WeightStepLabelsMetric = listOf("1 kg", "2.5 kg", "5 kg")
private val WeightStepLabelsImperial = listOf("2.5 lb", "5 lb", "10 lb")
private val HydrationIntervalChoices = listOf(2, 3, 4)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    appState: ZyqonAppState,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onSelectBodyVisualStyle: (BodyVisualStyle) -> Unit,
    onToggleMetricUnits: () -> Unit,
    onSelectDefaultRest: (Int) -> Unit,
    onToggleRestTimerSound: (Boolean) -> Unit,
    onToggleIntervalAudio: (Boolean) -> Unit,
    onToggleHapticFeedback: (Boolean) -> Unit = {},
    onToggleKeepScreenAwake: (Boolean) -> Unit = {},
    onToggleAutoStartRest: (Boolean) -> Unit = {},
    onSelectWeightStepKg: (Double) -> Unit = {},
    onSelectWeekStartDay: (WeekStartDay) -> Unit = {},
    onToggleHealthSync: (Boolean) -> Unit,
    healthConnectAvailability: HealthConnectAvailability = HealthConnectAvailability.Unavailable,
    healthConnectGrantedCount: Int = 0,
    healthConnectTotalCount: Int = 8,
    isHealthConnectSyncing: Boolean = false,
    onConnectHealthConnect: () -> Unit = {},
    onSyncHealthConnectNow: () -> Unit = {},
    onOpenHealthConnectSettings: () -> Unit = {},
    onToggleHealthConnectRead: (Boolean) -> Unit = {},
    onToggleHealthConnectWrite: (Boolean) -> Unit = {},
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit = { mode -> onToggleDarkMode(mode == ThemeMode.Dark) },
    onToggleReduceMotion: (Boolean) -> Unit = {},
    onToggleWorkoutReminders: (Boolean) -> Unit,
    onToggleWeeklySummary: (Boolean) -> Unit,
    onToggleMealReminders: (Boolean) -> Unit = {},
    onToggleHydrationReminders: (Boolean) -> Unit = {},
    onSelectHydrationIntervalHours: (Int) -> Unit = {},
    hasStepSensor: Boolean = true,
    onSelectReminderTime: (Int, Int) -> Unit = { _, _ -> },
    statusBannerMessage: String? = null,
    onDismissStatusBanner: () -> Unit = {},
    onExportBackupJson: () -> Unit = {},
    onRestoreBackupJson: () -> Unit = {},
    onExportWorkoutsCsv: () -> Unit = {},
    onExportNutritionCsv: () -> Unit = {},
    onReplayOnboarding: () -> Unit = {},
    onCheckForUpdates: (() -> Unit)? = null,
    privacyPolicyUrl: String = "https://aesw0x.github.io/app-privacy-policies/zqon/",
    onResetLocalData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var activeSheet by remember { mutableStateOf<SettingsSheet?>(null) }
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val preferences = appState.preferences

    val genderLabel = if (preferences.athleteGender == AthleteGender.Male) "Male" else "Female"
    val visualStyleLabel = preferences.bodyVisualStyle.label

    val healthConnectBadgeText = when (healthConnectAvailability) {
        HealthConnectAvailability.Unavailable -> "Unavailable"
        HealthConnectAvailability.UpdateRequired -> "Update App"
        HealthConnectAvailability.Available -> when {
            isHealthConnectSyncing -> "Syncing..."
            healthConnectGrantedCount >= healthConnectTotalCount -> "Connected"
            healthConnectGrantedCount > 0 -> "Partial ($healthConnectGrantedCount/$healthConnectTotalCount)"
            else -> "Not Connected"
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("settings_screen"),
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
                bottom = FrostedSpacing.xl + navBottom,
            ),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            item(key = "settings_header") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonSubscreenHeader(
                        title = "Settings",
                        onBack = onBack,
                    )
                }
            }

            item(key = "settings_identity") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonInteractiveCard(
                        onClick = onOpenProfile,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_identity_card"),
                        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Image(
                                    painter = painterResource(
                                        id = athleteModelDrawableRes(
                                            gender = preferences.athleteGender,
                                            pose = AthletePose.Front,
                                        ),
                                    ),
                                    contentDescription = "${appState.userName} profile photo",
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = appState.userName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${formatHeight(appState.heightCm, preferences.useMetricUnits)} · ${formatWeight(appState.bodyWeightKg, preferences.useMetricUnits)} · ${appState.ageYears} yrs",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            ZyqonInfoBadge(text = appState.experienceLevel.label, highlighted = true)
                            Icon(
                                imageVector = ZyqonIcons.ChevronRight,
                                contentDescription = "Open Profile",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            item(key = "settings_connected_health_group") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    ZyqonSectionEyebrow(
                        text = "Connected Health",
                        modifier = Modifier.padding(start = FrostedSpacing.pageGutter),
                    )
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = ZyqonIcons.Favorite,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Google Health Connect",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = when (healthConnectAvailability) {
                                                HealthConnectAvailability.Unavailable -> "Not available on this device"
                                                HealthConnectAvailability.UpdateRequired -> "Install or update Health Connect from Play Store"
                                                HealthConnectAvailability.Available ->
                                                    preferences.lastHealthConnectSyncLabel?.let { "Last synced $it" }
                                                        ?: "Sync steps, sleep stages, workouts & food"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                ZyqonInfoBadge(
                                    text = healthConnectBadgeText,
                                    highlighted = healthConnectGrantedCount > 0 &&
                                        healthConnectAvailability == HealthConnectAvailability.Available,
                                )
                            }

                            if (healthConnectAvailability != HealthConnectAvailability.Unavailable) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                ) {
                                    if (healthConnectAvailability == HealthConnectAvailability.UpdateRequired) {
                                        ZyqonSecondaryPillButton(
                                            text = "Install / Update",
                                            onClick = onOpenHealthConnectSettings,
                                            modifier = Modifier.weight(1f),
                                        )
                                    } else {
                                        ZyqonSecondaryPillButton(
                                            text = if (healthConnectGrantedCount > 0) "Sync Now" else "Connect",
                                            leadingIcon = ZyqonIcons.Check,
                                            onClick = {
                                                if (healthConnectGrantedCount > 0) {
                                                    onSyncHealthConnectNow()
                                                } else {
                                                    onConnectHealthConnect()
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("settings_hc_sync_button"),
                                        )
                                        ZyqonSecondaryPillButton(
                                            text = "Permissions",
                                            leadingIcon = ZyqonIcons.Tune,
                                            onClick = onOpenHealthConnectSettings,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("settings_hc_permissions_button"),
                                        )
                                    }
                                }
                            }

                            if (healthConnectAvailability == HealthConnectAvailability.Available) {
                                HorizontalDivider(thickness = 1.dp, color = dividerColor)
                                ZyqonPreferenceToggleRow(
                                    title = "Read Steps, Sleep & Weight",
                                    subtitle = "Pull watch & phone activity into zqon",
                                    icon = ZyqonIcons.Bedtime,
                                    checked = preferences.healthConnectReadEnabled,
                                    onCheckedChange = onToggleHealthConnectRead,
                                    switchTestTag = "settings_hc_read_switch",
                                )
                                HorizontalDivider(thickness = 1.dp, color = dividerColor)
                                ZyqonPreferenceToggleRow(
                                    title = "Write Workouts, Food & Water",
                                    subtitle = "Share zqon sessions & logs to Health Connect",
                                    icon = ZyqonIcons.FitnessCenter,
                                    checked = preferences.healthConnectWriteEnabled,
                                    onCheckedChange = onToggleHealthConnectWrite,
                                    switchTestTag = "settings_hc_write_switch",
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceToggleRow(
                                title = "Phone Step Sensor",
                                subtitle = if (hasStepSensor) {
                                    "Background hardware step counter fallback"
                                } else {
                                    "No hardware step sensor on this device"
                                },
                                icon = ZyqonIcons.Footsteps,
                                checked = preferences.healthSync,
                                onCheckedChange = onToggleHealthSync,
                                switchTestTag = "settings_health_sync_switch",
                            )
                        }
                    }
                }
            }

            item(key = "settings_training_group") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    ZyqonSectionEyebrow(
                        text = "Training & Session",
                        modifier = Modifier.padding(start = FrostedSpacing.pageGutter),
                    )
                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                Column {
                                    Text(
                                        text = "Body Display",
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Showing $genderLabel $visualStyleLabel on Home & workouts",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                ZyqonSegmentedToggle(
                                    options = listOf("3D Model", "Muscle Map"),
                                    selectedIndex = if (preferences.bodyVisualStyle == BodyVisualStyle.Model) 0 else 1,
                                    onSelected = { idx ->
                                        onSelectBodyVisualStyle(
                                            if (idx == 0) BodyVisualStyle.Model else BodyVisualStyle.MuscleMap,
                                        )
                                    },
                                    modifier = Modifier.testTag("settings_body_display_toggle"),
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceBadgeRow(
                                title = "Weight & Height Units",
                                subtitle = if (preferences.useMetricUnits) "Metric (kg, cm, ml, km)" else "Imperial (lb, ft/in, oz, mi)",
                                icon = ZyqonIcons.Scale,
                                badgeText = if (preferences.useMetricUnits) "Metric" else "Imperial",
                                onClick = onToggleMetricUnits,
                                modifier = Modifier.testTag("settings_units_row"),
                            )

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                Text(
                                    text = "Weight Step Increment",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                val selectedStepIdx = WeightStepChoicesKg.indexOfFirst {
                                    kotlin.math.abs(it - preferences.weightStepKg) < 0.3
                                }.let { if (it >= 0) it else 1 }
                                ZyqonSegmentedToggle(
                                    options = if (preferences.useMetricUnits) WeightStepLabelsMetric else WeightStepLabelsImperial,
                                    selectedIndex = selectedStepIdx,
                                    onSelected = { idx -> onSelectWeightStepKg(WeightStepChoicesKg[idx]) },
                                    modifier = Modifier.testTag("settings_weight_step_toggle"),
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                Text(
                                    text = "First Day of Week",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                ZyqonSegmentedToggle(
                                    options = listOf("Monday", "Sunday"),
                                    selectedIndex = if (preferences.weekStartDay == WeekStartDay.Monday) 0 else 1,
                                    onSelected = { idx ->
                                        onSelectWeekStartDay(
                                            if (idx == 0) WeekStartDay.Monday else WeekStartDay.Sunday,
                                        )
                                    },
                                    modifier = Modifier.testTag("settings_week_start_toggle"),
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceToggleRow(
                                title = "Keep Screen Awake",
                                subtitle = "Stay lit during active workouts & meditation",
                                icon = ZyqonIcons.LightMode,
                                checked = preferences.keepScreenAwake,
                                onCheckedChange = onToggleKeepScreenAwake,
                                switchTestTag = "settings_keep_awake_switch",
                            )

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceToggleRow(
                                title = "Haptic Cues",
                                subtitle = "Tactile feedback on controls, workouts & goals",
                                icon = ZyqonIcons.Bolt,
                                checked = preferences.hapticFeedback,
                                onCheckedChange = onToggleHapticFeedback,
                                switchTestTag = "settings_haptics_switch",
                                forceHapticOnEnable = true,
                            )

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceToggleRow(
                                title = "Auto-Start Rest Timer",
                                subtitle = "Start countdown when checking off a set",
                                icon = ZyqonIcons.Timer,
                                checked = preferences.autoStartRestTimer,
                                onCheckedChange = onToggleAutoStartRest,
                                switchTestTag = "settings_auto_rest_switch",
                            )

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceToggleRow(
                                title = "Rest Timer Sound",
                                subtitle = "Chime after ${formatRestSeconds(preferences.defaultRestSeconds)} rest",
                                icon = ZyqonIcons.Timer,
                                checked = preferences.restTimerSound,
                                onCheckedChange = onToggleRestTimerSound,
                                switchTestTag = "settings_rest_sound_switch",
                            )

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceToggleRow(
                                title = "Interval Audio Cues",
                                subtitle = "Chime on work and rest transitions",
                                icon = ZyqonIcons.VolumeUp,
                                checked = preferences.intervalAudioCues,
                                onCheckedChange = onToggleIntervalAudio,
                                switchTestTag = "settings_audio_cues_switch",
                            )
                        }
                    }

                    val restIndex = RestTimerChoices.indexOf(preferences.defaultRestSeconds)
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
                                text = "Default rest timer",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = formatRestSeconds(preferences.defaultRestSeconds),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        FrostedMagneticSlider(
                            value = restIndex,
                            onValueChange = { idx ->
                                onSelectDefaultRest(RestTimerChoices[idx])
                            },
                            stops = RestTimerStopLabels,
                            contentDescription = "Default rest timer seconds",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = FrostedSpacing.md)
                                .testTag("settings_rest_timer_slider"),
                        )
                    }
                }
            }

            item(key = "settings_notifications_group") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    ZyqonSectionEyebrow(
                        text = "Notifications",
                        modifier = Modifier.padding(start = FrostedSpacing.pageGutter),
                    )
                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                            ZyqonPreferenceToggleRow(
                                title = "Workout Reminders",
                                subtitle = "Daily split nudge at ${formatClock12h(preferences.reminderHour, preferences.reminderMinute)}",
                                icon = ZyqonIcons.Notifications,
                                checked = preferences.workoutReminders,
                                onCheckedChange = onToggleWorkoutReminders,
                                switchTestTag = "settings_reminders_switch",
                            )
                            if (preferences.workoutReminders) {
                                HorizontalDivider(thickness = 1.dp, color = dividerColor)
                                ZyqonPreferenceBadgeRow(
                                    title = "Reminder Time",
                                    subtitle = "Tap to adjust daily reminder clock",
                                    icon = ZyqonIcons.Schedule,
                                    badgeText = formatClock12h(preferences.reminderHour, preferences.reminderMinute),
                                    onClick = { activeSheet = SettingsSheet.ReminderTime },
                                    modifier = Modifier.testTag("settings_reminder_time_row"),
                                )
                            }
                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                            ZyqonPreferenceToggleRow(
                                title = "Weekly Summary",
                                subtitle = "Sunday recap of minutes and sets",
                                icon = ZyqonIcons.CalendarToday,
                                checked = preferences.weeklySummaryNotifications,
                                onCheckedChange = onToggleWeeklySummary,
                                switchTestTag = "settings_weekly_summary_switch",
                            )
                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                            ZyqonPreferenceToggleRow(
                                title = "Meal Reminders",
                                subtitle = "Breakfast, lunch & dinner nudges if not logged yet",
                                icon = ZyqonIcons.Restaurant,
                                checked = preferences.mealReminders,
                                onCheckedChange = onToggleMealReminders,
                                switchTestTag = "settings_meal_reminders_switch",
                            )
                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                            ZyqonPreferenceToggleRow(
                                title = "Hydration Reminders",
                                subtitle = "Gentle water check while behind daily goal",
                                icon = ZyqonIcons.WaterDrop,
                                checked = preferences.hydrationReminders,
                                onCheckedChange = onToggleHydrationReminders,
                                switchTestTag = "settings_hydration_reminders_switch",
                            )
                            if (preferences.hydrationReminders) {
                                HorizontalDivider(thickness = 1.dp, color = dividerColor)
                                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                    Text(
                                        text = "Hydration Check Interval",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    val intervalIdx = HydrationIntervalChoices.indexOf(preferences.hydrationIntervalHours)
                                        .let { if (it >= 0) it else 0 }
                                    ZyqonSegmentedToggle(
                                        options = listOf("Every 2h", "Every 3h", "Every 4h"),
                                        selectedIndex = intervalIdx,
                                        onSelected = { idx ->
                                            onSelectHydrationIntervalHours(HydrationIntervalChoices[idx])
                                        },
                                        modifier = Modifier.testTag("settings_hydration_interval_toggle"),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "settings_appearance_group") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    ZyqonSectionEyebrow(
                        text = "Appearance & Accessibility",
                        modifier = Modifier.padding(start = FrostedSpacing.pageGutter),
                    )
                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                Column {
                                    Text(
                                        text = "Theme",
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = when (preferences.themeMode) {
                                            ThemeMode.System -> "Follows Android system theme"
                                            ThemeMode.Light -> "Warm light surface"
                                            ThemeMode.Dark -> "True black surface"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                ZyqonSegmentedToggle(
                                    options = ThemeMode.entries.map { it.label },
                                    selectedIndex = ThemeMode.entries.indexOf(preferences.themeMode).coerceAtLeast(0),
                                    onSelected = { idx -> onSelectThemeMode(ThemeMode.entries[idx]) },
                                    modifier = Modifier.testTag("settings_theme_mode_toggle"),
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = dividerColor)

                            ZyqonPreferenceToggleRow(
                                title = "Reduce Motion",
                                subtitle = "Minimizes spring bounce and transitions",
                                icon = ZyqonIcons.SelfImprovement,
                                checked = preferences.reduceMotion,
                                onCheckedChange = onToggleReduceMotion,
                                switchTestTag = "settings_reduce_motion_switch",
                            )
                        }
                    }
                }
            }

            item(key = "settings_backup_group") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    ZyqonSectionEyebrow(
                        text = "Data & Backup",
                        modifier = Modifier.padding(start = FrostedSpacing.pageGutter),
                    )
                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                            ZyqonPreferenceBadgeRow(
                                title = "Replay Guided Setup",
                                subtitle = "Re-run onboarding without clearing history",
                                icon = ZyqonIcons.Tune,
                                badgeText = "Start",
                                onClick = onReplayOnboarding,
                                modifier = Modifier.testTag("settings_replay_onboarding_row"),
                            )
                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                            ZyqonPreferenceBadgeRow(
                                title = "Export Full Backup",
                                subtitle = "Save all workouts, routines, food & settings (.json)",
                                icon = ZyqonIcons.Settings,
                                badgeText = "JSON",
                                onClick = onExportBackupJson,
                                modifier = Modifier.testTag("settings_export_json_row"),
                            )
                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                            ZyqonPreferenceBadgeRow(
                                title = "Restore Backup",
                                subtitle = "Load a previously exported zqon .json file",
                                icon = ZyqonIcons.Tune,
                                badgeText = "Import",
                                onClick = onRestoreBackupJson,
                                modifier = Modifier.testTag("settings_restore_json_row"),
                            )
                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                            ZyqonPreferenceBadgeRow(
                                title = "Export Workout History",
                                subtitle = "${appState.history.size} logged sessions",
                                icon = ZyqonIcons.FitnessCenter,
                                badgeText = "CSV",
                                onClick = onExportWorkoutsCsv,
                                modifier = Modifier.testTag("settings_export_workouts_csv_row"),
                            )
                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                            ZyqonPreferenceBadgeRow(
                                title = "Export Nutrition Log",
                                subtitle = "${appState.food.entries.size} logged food entries",
                                icon = ZyqonIcons.Restaurant,
                                badgeText = "CSV",
                                onClick = onExportNutritionCsv,
                                modifier = Modifier.testTag("settings_export_nutrition_csv_row"),
                            )
                        }
                    }
                }
            }

            item(key = "settings_about_group") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    ZyqonSectionEyebrow(
                        text = "About zqon",
                        modifier = Modifier.padding(start = FrostedSpacing.pageGutter),
                    )
                    FrostedQuietCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val context = androidx.compose.ui.platform.LocalContext.current
                                val appVersion = remember(context) {
                                    runCatching {
                                        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.1.0"
                                    }.getOrDefault("0.1.0")
                                }
                                Text(
                                    text = "zqon v$appVersion",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                ZyqonInfoBadge(
                                    text = "${appState.exerciseLibrary.size} exercises · ${appState.food.catalog.size} foods",
                                )
                            }
                            val aboutContext = androidx.compose.ui.platform.LocalContext.current
                            Text(
                                text = "Local-first storage on your device. Optional lookups use Google Health Connect (only data you approve) and Open Food Facts when you scan or search packaged foods. General fitness & wellness only — not a medical device.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = dividerColor,
                                modifier = Modifier.padding(vertical = FrostedSpacing.xs),
                            )
                            ZyqonPreferenceBadgeRow(
                                title = "Privacy Policy",
                                subtitle = "View data & Health Connect disclosures",
                                icon = ZyqonIcons.CheckCircle,
                                badgeText = "Open",
                                onClick = {
                                    runCatching {
                                        aboutContext.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse(privacyPolicyUrl),
                                            ),
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("settings_privacy_policy_row"),
                            )
                            if (onCheckForUpdates != null) {
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = dividerColor,
                                    modifier = Modifier.padding(vertical = FrostedSpacing.xs),
                                )
                                ZyqonPreferenceBadgeRow(
                                    title = "Check for Updates",
                                    subtitle = "Fetch latest release from GitHub",
                                    icon = ZyqonIcons.Bolt,
                                    badgeText = "Check",
                                    onClick = onCheckForUpdates,
                                    modifier = Modifier.testTag("settings_check_updates_row"),
                                )
                            }
                        }
                    }
                }
            }

            item(key = "settings_reset_action") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonPrimaryActionButton(
                        text = "Reset Local Data",
                        destructive = true,
                        onClick = { activeSheet = SettingsSheet.ConfirmReset },
                        modifier = Modifier.testTag("settings_reset_button"),
                    )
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
                    bottom = FrostedSpacing.md + navBottom,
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
                    onClick = onDismissStatusBanner,
                )
            }
        }
    }

    FrostedModalSheet(
        currentSheet = activeSheet,
        onDismissRequest = { activeSheet = null },
    ) { sheet ->
        when (sheet) {
            SettingsSheet.ReminderTime -> {
                var totalMinutes by remember(preferences.reminderHour, preferences.reminderMinute) {
                    mutableIntStateOf((preferences.reminderHour * 60) + preferences.reminderMinute)
                }
                val h24 = totalMinutes / 60
                val min = totalMinutes % 60
                ZyqonSheetContainer(
                    title = "Reminder Time",
                    subtitle = "Choose when daily workout reminders fire",
                    primaryActionText = "Save Time",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        onSelectReminderTime(h24, min)
                        activeSheet = null
                    },
                ) {
                    ZyqonStepperRow(
                        label = "Daily Clock",
                        subtitle = "Step ±15m",
                        valueText = formatClock12h(h24, min),
                        onDecrement = { totalMinutes = (totalMinutes - 15 + 1440) % 1440 },
                        onIncrement = { totalMinutes = (totalMinutes + 15) % 1440 },
                    )
                }
            }

            SettingsSheet.ConfirmReset -> {
                ZyqonSheetContainer(
                    title = "Reset local data?",
                    subtitle = "This restores sample workouts, split schedule, and wellness logs to defaults.",
                ) {
                    ZyqonSecondaryPillButton(
                        text = "Keep current data",
                        onClick = { activeSheet = null },
                    )
                    ZyqonPrimaryActionButton(
                        text = "Reset data",
                        destructive = true,
                        onClick = {
                            activeSheet = null
                            onResetLocalData()
                        },
                    )
                }
            }
        }
    }
}
