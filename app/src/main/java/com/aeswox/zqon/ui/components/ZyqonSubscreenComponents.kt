package com.aeswox.zqon.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.SavedMealItem
import com.aeswox.zqon.data.formatCommaNumber
import com.aeswox.zqon.data.computeAgeFromBirthday
import com.aeswox.zqon.data.formatBirthdayDisplay
import com.aeswox.zqon.ui.motion.ZyqonMotion
import com.aeswox.zqon.ui.motion.rememberChartGrowProgress
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 48dp accessible circular icon button matching Frosted Jelly demo HomePlaybackActionButton.
 */
@Composable
fun ZyqonCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    haptic: FrostedHapticType = FrostedHapticType.Tap,
) {
    var focused by remember { mutableStateOf(false) }
    val focusColor = if (highlighted) {
        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    }
    val fillColor by animateColorAsState(
        targetValue = if (highlighted) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "circleBtnFill",
    )
    val tintColor by animateColorAsState(
        targetValue = if (highlighted) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = ZyqonMotion.colorSpring(),
        label = "circleBtnTint",
    )

    Box(
        modifier = modifier
            .size(FrostedSize.minimumTouchTarget)
            .clip(CircleShape)
            .onFocusChanged { focused = it.isFocused }
            .background(fillColor, CircleShape)
            .drawBehind {
                if (focused) {
                    drawCircle(focusColor)
                }
            }
            .jellyClick(
                scaleDownTo = ZyqonMotion.PressScaleCircle,
                role = Role.Button,
                haptic = haptic,
                onClick = onClick,
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tintColor,
            modifier = Modifier.size(22.dp),
        )
    }
}

/**
 * Contextual subscreen top bar with 48dp back/close button, Inter HeadlineMedium title, and trailing slot.
 */
@Composable
fun ZyqonSubscreenHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    useCloseIcon: Boolean = false,
    backContentDescription: String = "Back",
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
        ) {
            ZyqonCircleIconButton(
                icon = if (useCloseIcon) ZyqonIcons.Close else ZyqonIcons.ArrowBack,
                contentDescription = backContentDescription,
                onClick = onBack,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (trailing != null) {
            Spacer(modifier = Modifier.width(FrostedSpacing.sm))
            trailing()
        }
    }
}

/**
 * Full-width 56dp primary capsule CTA with optional leading icon, focus cue, and Jelly press.
 */
@Composable
fun ZyqonPrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    applyNavBarPadding: Boolean = false,
    buttonHeight: Dp = FrostedSize.primaryActionHeight,
    haptic: FrostedHapticType = if (destructive) FrostedHapticType.Reject else FrostedHapticType.PrimaryAction,
) {
    var focused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val containerColor = when {
        destructive -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }
    val contentColor = when {
        destructive -> MaterialTheme.colorScheme.onError
        else -> MaterialTheme.colorScheme.onPrimary
    }
    val focusColor = contentColor.copy(alpha = 0.16f)

    val containerModifier = if (applyNavBarPadding) {
        modifier.navigationBarsPadding()
    } else {
        modifier
    }

    Row(
        modifier = containerModifier
            .fillMaxWidth()
            .heightIn(min = buttonHeight)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(CircleShape)
            .onFocusChanged { focused = it.isFocused }
            .background(containerColor, CircleShape)
            .drawBehind {
                if (focused && enabled) {
                    drawRect(focusColor)
                }
            }
            .semantics {
                if (!enabled) disabled()
            }
            .then(
                if (enabled) {
                    Modifier.jellyClick(
                        scaleDownTo = ZyqonMotion.PressScaleAction,
                        role = Role.Button,
                        haptic = haptic,
                        onClick = {
                            focusManager.clearFocus(force = true)
                            onClick()
                        },
                    )
                } else {
                    Modifier
                },
            )
            .padding(horizontal = FrostedSpacing.md, vertical = FrostedSpacing.sm),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(FrostedSpacing.xs))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(FrostedSpacing.xs))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Secondary neutral 48dp capsule button used inside quiet cards.
 */
@Composable
fun ZyqonSecondaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    haptic: FrostedHapticType = if (destructive) FrostedHapticType.Reject else FrostedHapticType.Tap,
) {
    var focused by remember { mutableStateOf(false) }
    val containerColor = if (destructive) {
        MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    }
    val contentColor = if (destructive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val focusColor = if (destructive) {
        MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = FrostedSize.minimumTouchTarget)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(CircleShape)
            .onFocusChanged { focused = it.isFocused }
            .background(containerColor, CircleShape)
            .drawBehind {
                if (focused && enabled) {
                    drawRect(focusColor)
                }
            }
            .semantics {
                if (!enabled) disabled()
            }
            .then(
                if (enabled) {
                    Modifier.jellyClick(
                        scaleDownTo = ZyqonMotion.PressScaleAction,
                        role = Role.Button,
                        haptic = haptic,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .padding(horizontal = FrostedSpacing.sm, vertical = FrostedSpacing.xs),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(FrostedSpacing.xs))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(FrostedSpacing.xs))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

/**
 * Two-option Frosted Jelly segmented capsule toggle (e.g., Sets & Reps vs Time-Based).
 */
@Composable
fun ZyqonSegmentedToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.7f), CircleShape)
            .padding(if (compact) 2.dp else 4.dp),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            val bg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                animationSpec = ZyqonMotion.colorSpring(),
                label = "segBg_$index",
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = ZyqonMotion.colorSpring(),
                label = "segFg_$index",
            )
            if (compact) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = FrostedSize.minimumTouchTarget)
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleCard,
                            role = Role.Tab,
                            haptic = if (isSelected) FrostedHapticType.None else FrostedHapticType.Selection,
                            onClick = { onSelected(index) },
                        )
                        .semantics { selected = isSelected },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .clip(CircleShape)
                            .background(bg, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(FrostedSize.minimumTouchTarget)
                        .clip(CircleShape)
                        .background(bg, CircleShape)
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleCard,
                            role = Role.Tab,
                            haptic = if (isSelected) FrostedHapticType.None else FrostedHapticType.Selection,
                            onClick = { onSelected(index) },
                        )
                        .semantics { selected = isSelected },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Accessible horizontal numeric stepper row matching Frosted Jelly demo NumberStepperCard.
 */
@Composable
fun ZyqonStepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onDirectInput: ((String) -> Unit)? = null,
    directInputText: String = "",
    allowDecimal: Boolean = false,
    commitOnType: Boolean = true,
    canDecrement: Boolean = true,
    canIncrement: Boolean = true,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0

    var isEditing by remember { mutableStateOf(false) }
    var draftValue by remember { mutableStateOf(TextFieldValue("")) }
    var hadFocus by remember { mutableStateOf(false) }
    var sawImeVisible by remember { mutableStateOf(false) }
    var editTrigger by remember { mutableIntStateOf(0) }
    val focusRequester = remember { FocusRequester() }

    fun commitDirectInput(clearFocus: Boolean = false) {
        val normalized = draftValue.text.trim().replace(',', '.')
        if (normalized.isNotEmpty()) {
            onDirectInput?.invoke(normalized)
        }
        isEditing = false
        hadFocus = false
        sawImeVisible = false
        if (clearFocus) {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }

    LaunchedEffect(isEditing, editTrigger) {
        if (isEditing) {
            hadFocus = false
            sawImeVisible = false
            // Allow any sibling BasicTextField focus cleanup to complete before requesting focus here.
            withFrameNanos {}
            delay(40L)
            runCatching { focusRequester.requestFocus() }
            keyboardController?.show()
        }
    }

    LaunchedEffect(isEditing, imeVisible) {
        if (isEditing) {
            if (imeVisible) {
                sawImeVisible = true
            } else if (sawImeVisible) {
                commitDirectInput(clearFocus = true)
            }
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = FrostedSpacing.sm)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), CircleShape)
                .padding(horizontal = FrostedSpacing.xxs, vertical = FrostedSpacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepperCircleButton(
                icon = ZyqonIcons.Remove,
                contentDescription = "Decrease $label",
                enabled = canDecrement,
                haptic = if (canDecrement) FrostedHapticType.StepperTick else FrostedHapticType.Reject,
                onClick = {
                    if (isEditing) {
                        isEditing = false
                        hadFocus = false
                        sawImeVisible = false
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                    onDecrement()
                },
            )
            if (isEditing && onDirectInput != null) {
                val interactionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 68.dp, minHeight = FrostedSize.minimumTouchTarget)
                        .clip(RoundedCornerShape(FrostedRadius.small))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(FrostedRadius.small),
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                        ) {
                            runCatching { focusRequester.requestFocus() }
                            keyboardController?.show()
                        }
                        .padding(horizontal = FrostedSpacing.xs)
                        .semantics {
                            liveRegion = LiveRegionMode.Polite
                            contentDescription = "$label: $valueText, editing"
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    BasicTextField(
                        value = draftValue,
                        onValueChange = { next ->
                            val filtered = next.text.filter { ch ->
                                ch.isDigit() || (allowDecimal && (ch == '.' || ch == ','))
                            }.take(8)
                            draftValue = next.copy(
                                text = filtered,
                                selection = TextRange(
                                    next.selection.start.coerceIn(0, filtered.length),
                                    next.selection.end.coerceIn(0, filtered.length),
                                ),
                            )
                            if (commitOnType) {
                                val normalized = filtered.trim().replace(',', '.')
                                if (normalized.isNotEmpty() && !normalized.endsWith(".") && normalized.toDoubleOrNull() != null) {
                                    onDirectInput.invoke(normalized)
                                }
                            }
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { commitDirectInput(clearFocus = true) },
                        ),
                        modifier = Modifier
                            .width(68.dp)
                            .focusRequester(focusRequester)
                            .onFocusChanged { state ->
                                if (state.isFocused) {
                                    hadFocus = true
                                } else if (hadFocus && isEditing) {
                                    commitDirectInput(clearFocus = false)
                                }
                            },
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 68.dp, minHeight = FrostedSize.minimumTouchTarget)
                        .clip(RoundedCornerShape(FrostedRadius.small))
                        .then(
                            if (onDirectInput != null) {
                                Modifier.jellyClick(
                                    scaleDownTo = ZyqonMotion.PressScaleCompact,
                                    role = Role.Button,
                                    haptic = FrostedHapticType.Tap,
                                    onClick = {
                                        focusManager.clearFocus(force = true)
                                        val initial = directInputText.ifBlank {
                                            valueText.filter { it.isDigit() || it == '.' || it == ',' }
                                        }
                                        draftValue = TextFieldValue(
                                            text = initial,
                                            selection = TextRange(0, initial.length),
                                        )
                                        isEditing = true
                                        editTrigger++
                                    },
                                )
                            } else {
                                Modifier
                            },
                        )
                        .padding(horizontal = FrostedSpacing.xs)
                        .semantics {
                            liveRegion = LiveRegionMode.Polite
                            contentDescription = if (onDirectInput != null) {
                                "$label: $valueText, tap to type"
                            } else {
                                "$label: $valueText"
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    FrostedNumberPopInText(
                        value = valueText,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            StepperCircleButton(
                icon = ZyqonIcons.Add,
                contentDescription = "Increase $label",
                enabled = canIncrement,
                haptic = if (canIncrement) FrostedHapticType.StepperTick else FrostedHapticType.Reject,
                onClick = {
                    if (isEditing) {
                        isEditing = false
                        hadFocus = false
                        sawImeVisible = false
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                    onIncrement()
                },
            )
        }
    }
}

@Composable
private fun StepperCircleButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean = true,
    haptic: FrostedHapticType = FrostedHapticType.StepperTick,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)

    Box(
        modifier = Modifier
            .size(FrostedSize.minimumTouchTarget)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(CircleShape)
            .onFocusChanged { focused = it.isFocused }
            .drawBehind {
                if (focused && enabled) {
                    drawCircle(focusColor)
                }
            }
            .semantics {
                if (!enabled) disabled()
            }
            .then(
                if (enabled) {
                    Modifier.jellyClick(
                        scaleDownTo = ZyqonMotion.PressScaleCompact,
                        role = Role.Button,
                        haptic = haptic,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

/**
 * Neutral Frosted Jelly search pill field.
 */
@Composable
fun ZyqonSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = ZyqonIcons.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                Box(
                    modifier = Modifier
                        .size(FrostedSize.minimumTouchTarget)
                        .clip(CircleShape)
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleCircle,
                            role = Role.Button,
                            haptic = FrostedHapticType.Tap,
                            onClick = { onQueryChange("") },
                        )
                        .semantics { contentDescription = "Clear search" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ZyqonIcons.Close,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        } else {
            null
        },
        shape = CircleShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * Animated circular progress ring matching Frosted Jelly demo ActivityRings sweep physics.
 */
@Composable
fun ZyqonProgressRing(
    progress: Float,
    centerPrimaryText: String,
    centerSecondaryText: String,
    accessibleSummary: String,
    modifier: Modifier = Modifier,
    ringSize: Dp = 216.dp,
    strokeWidth: Dp = 18.dp,
) {
    val reducedMotion = rememberFrostedReducedMotion()
    val clampedTarget = progress.coerceIn(0f, 1f)
    val animatedProgressState = remember {
        Animatable(if (reducedMotion) clampedTarget else 0f)
    }
    LaunchedEffect(clampedTarget, reducedMotion) {
        if (reducedMotion) {
            animatedProgressState.snapTo(clampedTarget)
        } else {
            animatedProgressState.animateTo(
                targetValue = clampedTarget,
                animationSpec = tween(durationMillis = 780, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
            )
        }
    }
    val animatedProgress = animatedProgressState.value
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
    val activeColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .size(ringSize)
            .clearAndSetSemantics { contentDescription = accessibleSummary },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val strokePx = strokeWidth.toPx()
            val glowRadius = strokePx * 0.75f
            val inset = maxOf(strokePx / 2f, glowRadius)
            val radius = (size.minDimension / 2f - inset).coerceAtLeast(0f)
            val center = Offset(size.width / 2f, size.height / 2f)
            val arcTopLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2f, radius * 2f)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            if (animatedProgress > 0.002f) {
                val sweep = 360f * animatedProgress
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
                val tipRad = (sweep - 90f) * PI / 180.0
                val tipCenter = Offset(
                    x = center.x + radius * cos(tipRad).toFloat(),
                    y = center.y + radius * sin(tipRad).toFloat(),
                )
                val glowAlpha = (animatedProgress / 0.10f).coerceIn(0f, 1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to activeColor.copy(alpha = activeColor.alpha * 0.30f * glowAlpha),
                        0.5f to activeColor.copy(alpha = activeColor.alpha * 0.10f * glowAlpha),
                        1.0f to Color.Transparent,
                        center = tipCenter,
                        radius = glowRadius,
                    ),
                    radius = glowRadius,
                    center = tipCenter,
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
        ) {
            FrostedNumberPopInText(
                value = centerPrimaryText,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = centerSecondaryText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Immutable
data class ZyqonBarSegment(
    val label: String,
    val weight: Float,
    val opacity: Float,
)

/**
 * Multi-segment horizontal capsule bar for Sleep Stages with neutral onSurface tonal hierarchy.
 */
@Composable
fun ZyqonSegmentedBar(
    segments: List<ZyqonBarSegment>,
    accessibleSummary: String,
    modifier: Modifier = Modifier,
    barHeight: Dp = 14.dp,
) {
    val grow by rememberChartGrowProgress()
    val total = segments.sumOf { it.weight.toDouble() }.toFloat().coerceAtLeast(1f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
            .clearAndSetSemantics { contentDescription = accessibleSummary },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        segments.forEach { seg ->
            val fraction = ((seg.weight / total) * grow).coerceAtLeast(0.02f)
            Box(
                modifier = Modifier
                    .weight(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = seg.opacity)),
            )
        }
    }
}

/**
 * Reusable Birthday picker sheet content using fast Year / Month / Day steppers with direct input
 * and automatic day-of-month clamping (e.g., leap years).
 */
@Composable
fun ZyqonBirthdayPickerSheetContent(
    initialBirthdayIso: String?,
    fallbackAgeYears: Int,
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember { LocalDate.now() }
    val minYear = today.year - 99
    val maxYear = today.year - 13
    val initialDate = remember(initialBirthdayIso, fallbackAgeYears, today) {
        val parsed = initialBirthdayIso?.takeIf { it.isNotBlank() }?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        }
        val base = parsed ?: today.minusYears(fallbackAgeYears.coerceIn(13, 99).toLong())
        val clampedYear = base.year.coerceIn(minYear, maxYear)
        val clampedDay = base.dayOfMonth.coerceIn(1, YearMonth.of(clampedYear, base.monthValue).lengthOfMonth())
        LocalDate.of(clampedYear, base.monthValue, clampedDay)
    }

    var year by remember(initialDate) { mutableIntStateOf(initialDate.year) }
    var month by remember(initialDate) { mutableIntStateOf(initialDate.monthValue) }
    var day by remember(initialDate) { mutableIntStateOf(initialDate.dayOfMonth) }

    val maxDayInMonth = YearMonth.of(year, month).lengthOfMonth()
    val safeDay = day.coerceIn(1, maxDayInMonth)
    val selectedDate = LocalDate.of(year, month, safeDay)
    val isoString = selectedDate.toString()
    val displayLabel = formatBirthdayDisplay(isoString) ?: isoString
    val computedAge = computeAgeFromBirthday(isoString, fallbackAgeYears, today)
    val monthLabel = Month.of(month).getDisplayName(TextStyle.SHORT, Locale.US)

    ZyqonSheetContainer(
        title = "Birthday",
        subtitle = "$displayLabel · $computedAge yrs",
        primaryActionText = "Save Birthday",
        primaryActionTestTag = "birthday_save_button",
        primaryActionHaptic = FrostedHapticType.Confirm,
        onPrimaryAction = { onConfirm(isoString) },
        modifier = modifier,
    ) {
        ZyqonStepperRow(
            label = "Year",
            valueText = "$year",
            canDecrement = year > minYear,
            canIncrement = year < maxYear,
            onDecrement = {
                year = (year - 1).coerceAtLeast(minYear)
                day = day.coerceIn(1, YearMonth.of(year, month).lengthOfMonth())
            },
            onIncrement = {
                year = (year + 1).coerceAtMost(maxYear)
                day = day.coerceIn(1, YearMonth.of(year, month).lengthOfMonth())
            },
            directInputText = year.toString(),
            onDirectInput = { text ->
                text.toIntOrNull()?.let { parsed ->
                    year = parsed.coerceIn(minYear, maxYear)
                    day = day.coerceIn(1, YearMonth.of(year, month).lengthOfMonth())
                }
            },
        )
        ZyqonStepperRow(
            label = "Month",
            valueText = monthLabel,
            onDecrement = {
                month = if (month == 1) 12 else month - 1
                day = day.coerceIn(1, YearMonth.of(year, month).lengthOfMonth())
            },
            onIncrement = {
                month = if (month == 12) 1 else month + 1
                day = day.coerceIn(1, YearMonth.of(year, month).lengthOfMonth())
            },
            directInputText = month.toString(),
            onDirectInput = { text ->
                text.toIntOrNull()?.let { parsed ->
                    month = parsed.coerceIn(1, 12)
                    day = day.coerceIn(1, YearMonth.of(year, month).lengthOfMonth())
                }
            },
        )
        ZyqonStepperRow(
            label = "Day",
            valueText = "$safeDay",
            canDecrement = safeDay > 1,
            canIncrement = safeDay < maxDayInMonth,
            onDecrement = { day = (safeDay - 1).coerceAtLeast(1) },
            onIncrement = { day = (safeDay + 1).coerceAtMost(maxDayInMonth) },
            directInputText = safeDay.toString(),
            onDirectInput = { text ->
                text.toIntOrNull()?.let { parsed ->
                    day = parsed.coerceIn(1, maxDayInMonth)
                }
            },
        )
    }
}

@Composable
fun ZyqonExerciseNoteSheetContent(
    exerciseName: String,
    initialNote: String,
    onSave: (String) -> Unit,
    onClear: () -> Unit,
) {
    var draft by remember(exerciseName, initialNote) { mutableStateOf(initialNote) }
    ZyqonSheetContainer(
        title = "Exercise note",
        subtitle = exerciseName,
        primaryActionText = "Save note",
        onPrimaryAction = { onSave(draft) },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.take(200) },
                minLines = 2,
                maxLines = 4,
                placeholder = {
                    Text(
                        text = "Pin seat height, grip width, or form reminders",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exercise_note_input"),
            )
            Text(
                text = "${draft.length}/200",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.End),
            )
        }
        if (initialNote.isNotBlank()) {
            ZyqonSecondaryPillButton(
                text = "Clear note",
                onClick = onClear,
                modifier = Modifier.testTag("exercise_note_clear_button"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZyqonSaveMealComboSheetContent(
    defaultName: String,
    defaultMealType: MealType,
    items: List<SavedMealItem>,
    onSave: (name: String, mealType: MealType) -> Unit,
) {
    var name by remember(defaultName) { mutableStateOf(defaultName) }
    var selectedMeal by remember(defaultMealType) { mutableStateOf(defaultMealType) }
    val totalKcal = remember(items) { items.sumOf { it.calories } }
    val totalProtein = remember(items) { items.sumOf { it.proteinG } }

    ZyqonSheetContainer(
        title = "Save meal combo",
        subtitle = "${items.size} item${if (items.size == 1) "" else "s"} · ${formatCommaNumber(totalKcal)} kcal · P ${totalProtein}g",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
            Text(
                text = "Meal name",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(60) },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Name this meal (e.g. Morning Oats)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_meal_combo_name_input"),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
            Text(
                text = "Default meal",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                MealType.entries.forEach { meal ->
                    ZyqonFilterChip(
                        label = meal.label,
                        selected = selectedMeal == meal,
                        onClick = { selectedMeal = meal },
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                .padding(FrostedSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
        ) {
            items.take(4).forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(FrostedSpacing.xs))
                    Text(
                        text = "${formatCommaNumber(item.calories)} kcal",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (items.size > 4) {
                Text(
                    text = "+${items.size - 4} more",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        ZyqonPrimaryActionButton(
            text = "Save meal",
            enabled = name.trim().isNotEmpty(),
            haptic = FrostedHapticType.Confirm,
            onClick = { onSave(name.trim(), selectedMeal) },
            modifier = Modifier.testTag("save_meal_combo_confirm_button"),
        )
    }
}
