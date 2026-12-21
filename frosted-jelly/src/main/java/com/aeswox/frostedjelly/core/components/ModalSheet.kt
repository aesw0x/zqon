package com.aeswox.frostedjelly.core.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> FrostedModalSheet(
    currentSheet: T?,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    onBackPress: (() -> Unit)? = null,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable (T) -> Unit,
) {
    var activeSheet by remember { mutableStateOf<T?>(null) }
    var isContentVisible by remember { mutableStateOf(false) }

    LaunchedEffect(currentSheet) {
        if (currentSheet != null) {
            activeSheet = currentSheet
            isContentVisible = true
        } else {
            isContentVisible = false
            if (sheetState.isVisible) {
                sheetState.hide()
            }
            activeSheet = null
        }
    }

    if (activeSheet != null) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            properties = ModalBottomSheetProperties(
                shouldDismissOnBackPress = onBackPress == null,
            ),
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(
                topStart = FrostedRadius.hero,
                topEnd = FrostedRadius.hero,
            ),
            scrimColor = Color.Black.copy(alpha = 0.4f),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = FrostedSpacing.md, bottom = FrostedSpacing.xs)
                        .size(width = SheetHandleWidth, height = SheetHandleHeight)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        ),
                )
            },
            modifier = modifier,
        ) {
            BackHandler(enabled = onBackPress != null) {
                onBackPress?.invoke()
            }

            val configuration = LocalConfiguration.current
            val density = LocalDensity.current
            val panelEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
            val translateYPx = with(density) { SheetContentTravel.roundToPx() }

            AnimatedVisibility(
                visible = isContentVisible,
                enter = slideInVertically(
                    initialOffsetY = { translateYPx },
                    animationSpec = tween(
                        durationMillis = SheetOpenDurationMillis,
                        easing = panelEase,
                    ),
                ) + fadeIn(
                    animationSpec = tween(
                        durationMillis = SheetOpenDurationMillis,
                        easing = panelEase,
                    ),
                ),
                exit = slideOutVertically(
                    targetOffsetY = { translateYPx },
                    animationSpec = tween(
                        durationMillis = SheetCloseDurationMillis,
                        easing = panelEase,
                    ),
                ) + fadeOut(
                    animationSpec = tween(
                        durationMillis = SheetCloseDurationMillis,
                        easing = panelEase,
                    ),
                ),
            ) {
                val blur by transition.animateDp(
                    transitionSpec = {
                        if (targetState == EnterExitState.Visible) {
                            tween(
                                durationMillis = SheetOpenDurationMillis,
                                easing = panelEase,
                            )
                        } else {
                            tween(
                                durationMillis = SheetCloseDurationMillis,
                                easing = panelEase,
                            )
                        }
                    },
                    label = "modalSheetContentBlur",
                ) { state ->
                    if (state == EnterExitState.Visible) 0.dp else 2.dp
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(
                            max = configuration.screenHeightDp.dp * SheetMaxHeightFraction,
                        )
                        .blur(blur),
                ) {
                    AnimatedContent(
                        targetState = activeSheet,
                        transitionSpec = {
                            fadeIn(
                                animationSpec = tween(SheetContentMorphDurationMillis),
                            ) togetherWith fadeOut(
                                animationSpec = tween(SheetContentMorphDurationMillis),
                            ) using SizeTransform { _, _ ->
                                tween(durationMillis = SheetContentMorphDurationMillis)
                            }
                        },
                        label = "modalSheetContentMorph",
                    ) { targetSheet ->
                        if (targetSheet != null) {
                            content(targetSheet)
                        }
                    }
                }
            }
        }
    }
}

private val SheetHandleWidth = 32.dp
private val SheetHandleHeight = 4.dp
private val SheetContentTravel = 93.5.dp
private const val SheetOpenDurationMillis = 400
private const val SheetCloseDurationMillis = 350
private const val SheetContentMorphDurationMillis = 300
private const val SheetMaxHeightFraction = 0.75f
