package com.aeswox.zqon.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.BodyVisualStyle
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.MuscleTargetProgress
import com.aeswox.zqon.data.WeeklySplitDay
import com.aeswox.zqon.data.computeMuscleRecovery
import com.aeswox.zqon.ui.components.AthleteGender
import com.aeswox.zqon.ui.components.AthletePose
import com.aeswox.zqon.ui.components.MuscleVolumeGroup
import com.aeswox.zqon.ui.components.ZyqonAthleteMuscleMap
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonInfoBadge
import com.aeswox.zqon.ui.components.ZyqonMuscleCallout
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.motion.ZyqonMotion

enum class HeroMapMode {
    Volume,
    Recovery,
}

@Composable
fun HeroMuscleMapSection(
    muscleTargets: List<MuscleTargetProgress>,
    thisWeekLogs: List<CompletedWorkoutLog>,
    weeklySplit: List<WeeklySplitDay>,
    exerciseLookup: (String) -> ExerciseDefinition?,
    gender: AthleteGender,
    visualStyle: BodyVisualStyle,
    pose: AthletePose,
    onTogglePose: () -> Unit,
    todayEyebrow: String,
    todayTitle: String,
    isPlanExpanded: Boolean,
    onExpandPlan: () -> Unit,
    onOpenWeeklyPlanner: () -> Unit,
    onPlanBoundsChanged: (Rect) -> Unit,
    modifier: Modifier = Modifier,
    history: List<CompletedWorkoutLog> = thisWeekLogs,
    mapMode: HeroMapMode = HeroMapMode.Volume,
    onToggleMapMode: () -> Unit = {},
    onSelectMuscleGroup: (MuscleVolumeGroup) -> Unit = {},
    figureHeight: Dp = 290.dp,
    muscleMapHeight: Dp = 368.dp,
    ageYears: Int = 26,
    sleepScore: Int? = null,
    proteinAdherenceRatio: Float? = null,
) {
    val volumeActivations = remember(thisWeekLogs, weeklySplit, muscleTargets) {
        ZyqonMuscleCatalog.weeklyPlanActivations(
            thisWeekLogs = thisWeekLogs,
            weeklySplit = weeklySplit,
            muscleTargets = muscleTargets,
            exerciseLookup = exerciseLookup,
        )
    }
    val groupProgress = remember(thisWeekLogs, weeklySplit) {
        ZyqonMuscleCatalog.weeklyGroupPlanProgress(
            thisWeekLogs = thisWeekLogs,
            weeklySplit = weeklySplit,
            exerciseLookup = exerciseLookup,
        )
    }
    val recoverySnapshot = remember(history, ageYears, sleepScore, proteinAdherenceRatio) {
        computeMuscleRecovery(
            history = history,
            exerciseLookup = exerciseLookup,
            ageYears = ageYears,
            sleepScore = sleepScore,
            proteinAdherenceRatio = proteinAdherenceRatio,
        )
    }
    val activations = if (mapMode == HeroMapMode.Recovery) {
        recoverySnapshot.fatigueByMuscleId
    } else {
        volumeActivations
    }
    fun groupDetail(group: MuscleVolumeGroup): Pair<String, Boolean> {
        return if (mapMode == HeroMapMode.Recovery) {
            val rec = recoverySnapshot.groupRecovery[group]
            val pct = rec?.recoveryPercent ?: 100
            val label = if (pct >= 100) "Fresh" else "$pct%"
            label to (pct >= 85)
        } else {
            val progress = groupProgress[group]
            val label = progress?.displayLabel ?: "—"
            val isSecondary = (progress?.workedSets ?: 0) == 0
            label to isSecondary
        }
    }

    val callouts = if (visualStyle == BodyVisualStyle.MuscleMap) {
        if (pose == AthletePose.Front) {
            val (armsDetail, armsSecondary) = groupDetail(MuscleVolumeGroup.ShouldersAndArms)
            val (chestDetail, chestSecondary) = groupDetail(MuscleVolumeGroup.Chest)
            val (coreDetail, coreSecondary) = groupDetail(MuscleVolumeGroup.Core)
            val (legsDetail, legsSecondary) = groupDetail(MuscleVolumeGroup.Legs)
            listOf(
                ZyqonMuscleCallout(
                    muscle = MuscleVolumeGroup.ShouldersAndArms.shortLabel,
                    detail = armsDetail,
                    alignLeft = true,
                    labelYFraction = 0.21f,
                    anchorXOffsetDp = (-54).dp,
                    anchorYFraction = 0.21f,
                    isSecondary = armsSecondary,
                    onClick = { onSelectMuscleGroup(MuscleVolumeGroup.ShouldersAndArms) },
                ),
                ZyqonMuscleCallout(
                    muscle = MuscleVolumeGroup.Chest.shortLabel,
                    detail = chestDetail,
                    alignLeft = false,
                    labelYFraction = 0.14f,
                    anchorXOffsetDp = 20.dp,
                    anchorYFraction = 0.23f,
                    isSecondary = chestSecondary,
                    onClick = { onSelectMuscleGroup(MuscleVolumeGroup.Chest) },
                ),
                ZyqonMuscleCallout(
                    muscle = MuscleVolumeGroup.Core.shortLabel,
                    detail = coreDetail,
                    alignLeft = true,
                    labelYFraction = 0.40f,
                    anchorXOffsetDp = (-16).dp,
                    anchorYFraction = 0.40f,
                    isSecondary = coreSecondary,
                    onClick = { onSelectMuscleGroup(MuscleVolumeGroup.Core) },
                ),
                ZyqonMuscleCallout(
                    muscle = MuscleVolumeGroup.Legs.shortLabel,
                    detail = legsDetail,
                    alignLeft = false,
                    labelYFraction = 0.61f,
                    anchorXOffsetDp = 24.dp,
                    anchorYFraction = 0.61f,
                    isSecondary = legsSecondary,
                    onClick = { onSelectMuscleGroup(MuscleVolumeGroup.Legs) },
                ),
            )
        } else {
            val (backDetail, backSecondary) = groupDetail(MuscleVolumeGroup.Back)
            val (armsDetail, armsSecondary) = groupDetail(MuscleVolumeGroup.ShouldersAndArms)
            val (legsDetail, legsSecondary) = groupDetail(MuscleVolumeGroup.Legs)
            listOf(
                ZyqonMuscleCallout(
                    muscle = MuscleVolumeGroup.Back.shortLabel,
                    detail = backDetail,
                    alignLeft = true,
                    labelYFraction = 0.14f,
                    anchorXOffsetDp = (-22).dp,
                    anchorYFraction = 0.27f,
                    isSecondary = backSecondary,
                    onClick = { onSelectMuscleGroup(MuscleVolumeGroup.Back) },
                ),
                ZyqonMuscleCallout(
                    muscle = MuscleVolumeGroup.ShouldersAndArms.shortLabel,
                    detail = armsDetail,
                    alignLeft = false,
                    labelYFraction = 0.22f,
                    anchorXOffsetDp = 54.dp,
                    anchorYFraction = 0.22f,
                    isSecondary = armsSecondary,
                    onClick = { onSelectMuscleGroup(MuscleVolumeGroup.ShouldersAndArms) },
                ),
                ZyqonMuscleCallout(
                    muscle = MuscleVolumeGroup.Legs.shortLabel,
                    detail = legsDetail,
                    alignLeft = true,
                    labelYFraction = 0.61f,
                    anchorXOffsetDp = (-22).dp,
                    anchorYFraction = 0.61f,
                    isSecondary = legsSecondary,
                    onClick = { onSelectMuscleGroup(MuscleVolumeGroup.Legs) },
                ),
            )
        }
    } else if (pose == AthletePose.Front) {
        val (armsDetail, armsSecondary) = groupDetail(MuscleVolumeGroup.ShouldersAndArms)
        val (chestDetail, chestSecondary) = groupDetail(MuscleVolumeGroup.Chest)
        val (coreDetail, coreSecondary) = groupDetail(MuscleVolumeGroup.Core)
        val (legsDetail, legsSecondary) = groupDetail(MuscleVolumeGroup.Legs)
        listOf(
            ZyqonMuscleCallout(
                muscle = MuscleVolumeGroup.ShouldersAndArms.shortLabel,
                detail = armsDetail,
                alignLeft = true,
                labelYFraction = 0.34f,
                anchorXOffsetDp = (-54).dp,
                anchorYFraction = 0.34f,
                isSecondary = armsSecondary,
                onClick = { onSelectMuscleGroup(MuscleVolumeGroup.ShouldersAndArms) },
            ),
            ZyqonMuscleCallout(
                muscle = MuscleVolumeGroup.Chest.shortLabel,
                detail = chestDetail,
                alignLeft = false,
                labelYFraction = 0.26f,
                anchorXOffsetDp = 24.dp,
                anchorYFraction = 0.39f,
                isSecondary = chestSecondary,
                onClick = { onSelectMuscleGroup(MuscleVolumeGroup.Chest) },
            ),
            ZyqonMuscleCallout(
                muscle = MuscleVolumeGroup.Core.shortLabel,
                detail = coreDetail,
                alignLeft = true,
                labelYFraction = 0.64f,
                anchorXOffsetDp = (-18).dp,
                anchorYFraction = 0.64f,
                isSecondary = coreSecondary,
                onClick = { onSelectMuscleGroup(MuscleVolumeGroup.Core) },
            ),
            ZyqonMuscleCallout(
                muscle = MuscleVolumeGroup.Legs.shortLabel,
                detail = legsDetail,
                alignLeft = false,
                labelYFraction = 0.72f,
                anchorXOffsetDp = 24.dp,
                anchorYFraction = 0.80f,
                isSecondary = legsSecondary,
                onClick = { onSelectMuscleGroup(MuscleVolumeGroup.Legs) },
            ),
        )
    } else {
        val (backDetail, backSecondary) = groupDetail(MuscleVolumeGroup.Back)
        val (armsDetail, armsSecondary) = groupDetail(MuscleVolumeGroup.ShouldersAndArms)
        val (legsDetail, legsSecondary) = groupDetail(MuscleVolumeGroup.Legs)
        listOf(
            ZyqonMuscleCallout(
                muscle = MuscleVolumeGroup.Back.shortLabel,
                detail = backDetail,
                alignLeft = true,
                labelYFraction = 0.26f,
                anchorXOffsetDp = (-24).dp,
                anchorYFraction = 0.40f,
                isSecondary = backSecondary,
                onClick = { onSelectMuscleGroup(MuscleVolumeGroup.Back) },
            ),
            ZyqonMuscleCallout(
                muscle = MuscleVolumeGroup.ShouldersAndArms.shortLabel,
                detail = armsDetail,
                alignLeft = false,
                labelYFraction = 0.34f,
                anchorXOffsetDp = 54.dp,
                anchorYFraction = 0.34f,
                isSecondary = armsSecondary,
                onClick = { onSelectMuscleGroup(MuscleVolumeGroup.ShouldersAndArms) },
            ),
            ZyqonMuscleCallout(
                muscle = MuscleVolumeGroup.Legs.shortLabel,
                detail = legsDetail,
                alignLeft = true,
                labelYFraction = 0.72f,
                anchorXOffsetDp = (-22).dp,
                anchorYFraction = 0.80f,
                isSecondary = legsSecondary,
                onClick = { onSelectMuscleGroup(MuscleVolumeGroup.Legs) },
            ),
        )
    }

    val modeLabel = if (mapMode == HeroMapMode.Recovery) "recovery status" else "weekly muscle plan"
    val accessibleSummary = if (pose == AthletePose.Front) {
        "Front $modeLabel: Shoulders and Arms ${groupDetail(MuscleVolumeGroup.ShouldersAndArms).first}, Chest ${groupDetail(MuscleVolumeGroup.Chest).first}, Core ${groupDetail(MuscleVolumeGroup.Core).first}, Legs ${groupDetail(MuscleVolumeGroup.Legs).first}"
    } else {
        "Back $modeLabel: Back ${groupDetail(MuscleVolumeGroup.Back).first}, Shoulders and Arms ${groupDetail(MuscleVolumeGroup.ShouldersAndArms).first}, Legs ${groupDetail(MuscleVolumeGroup.Legs).first}"
    }
    val reducedMotion = rememberFrostedReducedMotion()

    Box(modifier = modifier.fillMaxWidth()) {
        ZyqonAthleteMuscleMap(
            gender = gender,
            pose = pose,
            callouts = callouts,
            accessibleSummary = accessibleSummary,
            visualStyle = visualStyle,
            activations = activations,
            figureHeight = figureHeight,
            muscleMapHeight = muscleMapHeight,
            modifier = Modifier.testTag("hero_muscle_map"),
        )

        AnimatedVisibility(
            visible = !isPlanExpanded,
            enter = if (reducedMotion) {
                fadeIn(tween(1))
            } else {
                fadeIn(tween(180)) + scaleIn(initialScale = 0.85f)
            },
            exit = if (reducedMotion) {
                fadeOut(tween(1))
            } else {
                fadeOut(tween(140)) + scaleOut(targetScale = 0.85f)
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = FrostedSpacing.xxs),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeroMapModeToggleButton(
                    mode = mapMode,
                    onClick = onToggleMapMode,
                )
                HeroPoseToggleButton(
                    pose = pose,
                    onClick = onTogglePose,
                )
            }
        }

        HeroTodayPlanControl(
            eyebrow = todayEyebrow,
            title = todayTitle,
            expanded = isPlanExpanded,
            onExpand = onExpandPlan,
            onOpenWeeklyPlanner = onOpenWeeklyPlanner,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = FrostedSpacing.xxs)
                .onGloballyPositioned { onPlanBoundsChanged(it.boundsInRoot()) },
        )
    }
}

@Composable
private fun HeroTodayPlanControl(
    eyebrow: String,
    title: String,
    expanded: Boolean,
    onExpand: () -> Unit,
    onOpenWeeklyPlanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberFrostedReducedMotion()
    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)

    val outerPad by animateDpAsState(
        targetValue = if (expanded) 0.dp else FrostedSpacing.xxs,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "heroPlanOuterPad",
    )
    val horizontalPad by animateDpAsState(
        targetValue = if (expanded) FrostedSpacing.md else 0.dp,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "heroPlanHorizontalPad",
    )
    val verticalPad by animateDpAsState(
        targetValue = if (expanded) FrostedSpacing.sm else 0.dp,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "heroPlanVerticalPad",
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (expanded) FrostedRadius.large else 20.dp,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "heroPlanCornerRadius",
    )
    val elevation by animateDpAsState(
        targetValue = if (expanded) 12.dp else 0.dp,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "heroPlanElevation",
    )
    val surfaceBg by animateColorAsState(
        targetValue = if (expanded) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.60f)
        },
        animationSpec = if (reducedMotion) snap() else ZyqonMotion.colorSpring(),
        label = "heroPlanSurfaceBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (expanded) {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        } else {
            Color.Transparent
        },
        animationSpec = if (reducedMotion) snap() else ZyqonMotion.colorSpring(),
        label = "heroPlanBorderColor",
    )
    val badgeBg by animateColorAsState(
        targetValue = if (expanded) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = if (reducedMotion) snap() else ZyqonMotion.colorSpring(),
        label = "heroPlanBadgeBg",
    )
    val iconTint by animateColorAsState(
        targetValue = if (expanded) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = if (reducedMotion) snap() else ZyqonMotion.colorSpring(),
        label = "heroPlanIconTint",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = when {
            reducedMotion -> snap()
            expanded -> tween(durationMillis = 180, delayMillis = 50)
            else -> tween(durationMillis = 90)
        },
        label = "heroPlanContentAlpha",
    )

    val shape = RoundedCornerShape(cornerRadius.coerceAtLeast(0.dp))
    val sizeAnimSpec = if (reducedMotion) {
        snap<IntSize>()
    } else {
        spring<IntSize>(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
    }

    Box(
        modifier = modifier
            .defaultMinSize(
                minWidth = FrostedSize.minimumTouchTarget,
                minHeight = FrostedSize.minimumTouchTarget,
            )
            .onFocusChanged { focused = it.isFocused }
            .jellyClick(
                scaleDownTo = if (expanded) ZyqonMotion.PressScaleCard else ZyqonMotion.PressScaleCircle,
                role = Role.Button,
                haptic = FrostedHapticType.Tap,
                onClick = { if (expanded) onOpenWeeklyPlanner() else onExpand() },
            )
            .semantics {
                contentDescription = if (expanded) {
                    "$eyebrow, $title. Open weekly plan"
                } else {
                    "Show today's workout plan"
                }
                stateDescription = if (expanded) "Expanded" else "Collapsed"
            }
            .testTag(if (expanded) "todays_plan_card" else "hero_today_plan_toggle")
            .padding(outerPad.coerceAtLeast(0.dp)),
        contentAlignment = Alignment.BottomStart,
    ) {
        Row(
            modifier = (if (expanded) Modifier.fillMaxWidth() else Modifier)
                .animateContentSize(animationSpec = sizeAnimSpec)
                .shadow(
                    elevation = elevation.coerceAtLeast(0.dp),
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.10f),
                    spotColor = Color.Black.copy(alpha = 0.16f),
                )
                .clip(shape)
                .background(color = surfaceBg, shape = shape)
                .border(width = 1.dp, color = borderColor, shape = shape)
                .drawBehind {
                    if (focused) {
                        drawRect(focusColor)
                    }
                }
                .padding(
                    horizontal = horizontalPad.coerceAtLeast(0.dp),
                    vertical = verticalPad.coerceAtLeast(0.dp),
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(FrostedSpacing.xxl)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = ZyqonIcons.CalendarToday,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.width(FrostedSpacing.sm))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer { alpha = contentAlpha },
                ) {
                    Text(
                        text = eyebrow.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(FrostedSpacing.sm))

                Box(modifier = Modifier.graphicsLayer { alpha = contentAlpha }) {
                    ZyqonInfoBadge(text = "Open plan")
                }
            }
        }
    }
}

@Composable
private fun HeroPoseToggleButton(
    pose: AthletePose,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberFrostedReducedMotion()
    var focused by remember { mutableStateOf(false) }
    val nextPoseName = if (pose == AthletePose.Front) "back" else "front"
    val poseStateLabel = if (pose == AthletePose.Front) "Front view" else "Back view"
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
    val iconTint by animateColorAsState(
        targetValue = if (pose == AthletePose.Back) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = if (reducedMotion) snap() else ZyqonMotion.colorSpring(),
        label = "heroPoseToggleTint",
    )
    val iconRotation by animateFloatAsState(
        targetValue = if (pose == AthletePose.Back) 180f else 0f,
        animationSpec = if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "heroPoseToggleRotation",
    )

    Box(
        modifier = modifier
            .size(FrostedSize.minimumTouchTarget)
            .onFocusChanged { focused = it.isFocused }
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCircle,
                role = Role.Button,
                haptic = FrostedHapticType.Selection,
                onClick = onClick,
            )
            .semantics {
                contentDescription = "Switch to $nextPoseName view"
                stateDescription = poseStateLabel
            }
            .testTag("hero_pose_toggle"),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(FrostedSpacing.xxl)
                .clip(CircleShape)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.60f),
                    shape = CircleShape,
                )
                .drawBehind {
                    if (focused) {
                        drawCircle(focusColor)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = ZyqonIcons.SwapHoriz,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .size(21.dp)
                    .graphicsLayer { rotationZ = iconRotation },
            )
        }
    }
}

@Composable
private fun HeroMapModeToggleButton(
    mode: HeroMapMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = if (mode == HeroMapMode.Recovery) "Recovery" else "Volume"
    val nextMode = if (mode == HeroMapMode.Recovery) "volume" else "recovery"
    val bgColor = if (mode == HeroMapMode.Recovery) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
    }
    val textColor = if (mode == HeroMapMode.Recovery) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = FrostedSize.minimumTouchTarget, minHeight = FrostedSize.minimumTouchTarget)
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCircle,
                role = Role.Button,
                haptic = FrostedHapticType.Selection,
                onClick = onClick,
            )
            .semantics {
                contentDescription = "Switch muscle map to $nextMode view"
                stateDescription = "$label mode"
            }
            .testTag("hero_map_mode_toggle"),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(bgColor, CircleShape)
                .padding(horizontal = FrostedSpacing.sm, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                maxLines = 1,
            )
        }
    }
}
