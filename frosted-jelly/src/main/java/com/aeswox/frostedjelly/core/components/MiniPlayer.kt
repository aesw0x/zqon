package com.aeswox.frostedjelly.core.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.icons.HugeIcons
import com.aeswox.frostedjelly.core.motion.jelly
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun FrostedMiniPlayer(
    title: String,
    artist: String,
    artwork: Painter,
    isPlaying: Boolean,
    onPlayPauseClick: () -> Unit,
    onSkipNextClick: () -> Unit,
    onDismiss: () -> Unit,
    onExpand: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    immersive: Boolean = false,
    immersiveBackground: Color? = null,
    tintTransparency: Float = 0.4f,
    noiseFactor: Float = 0.06f,
    horizontalPadding: androidx.compose.ui.unit.Dp = FrostedSpacing.pageGutter,
    enableSwipeToDismiss: Boolean = true,
) {
    val coroutineScope = rememberCoroutineScope()
    val offsetY = remember { Animatable(0f) }
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val expandInteractionSource = remember { MutableInteractionSource() }
    val expandModifier = if (onExpand != null) {
        Modifier
            .jelly(expandInteractionSource, scaleDownTo = 0.92f)
            .clickable(
                interactionSource = expandInteractionSource,
                indication = null,
                role = Role.Button,
                onClick = onExpand,
            )
    } else {
        Modifier
    }

    val themeIsDark = MaterialTheme.colorScheme.background.luminance() < 0.05f
    val themeTintBase = if (themeIsDark) Color.Black else Color.White
    val themeAlpha = if (themeIsDark) {
        (tintTransparency + 0.3f).coerceAtMost(0.85f)
    } else {
        tintTransparency
    }
    val raisedTarget = immersiveBackground?.let { lerp(it, Color.White, 0.18f) }
    val glassTint by animateColorAsState(
        targetValue = if (immersive && raisedTarget != null) raisedTarget else themeTintBase,
        animationSpec = tween(durationMillis = 600),
        label = "miniPlayerGlassTint",
    )
    val glassAlpha by animateFloatAsState(
        targetValue = if (immersive) tintTransparency else themeAlpha,
        animationSpec = tween(durationMillis = 600),
        label = "miniPlayerGlassAlpha",
    )
    val titleColor by animateColorAsState(
        targetValue = if (immersive) Color.White else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(durationMillis = 600),
        label = "miniPlayerTitleColor",
    )
    val artistColor by animateColorAsState(
        targetValue = if (immersive) {
            Color.White.copy(alpha = 0.6f)
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 600),
        label = "miniPlayerArtistColor",
    )

    val shape = RoundedCornerShape(FrostedRadius.large)
    val tint = glassTint.copy(alpha = glassAlpha)
    val blurStyle = remember(shape, tint, noiseFactor) {
        HazeBlurStyle {
            blurRadius(24.dp)
            colorEffects(listOf(HazeColorEffect.tint(tint)))
            noiseFactor(noiseFactor)
            blurredEdgeTreatment(BlurredEdgeTreatment(shape))
        }
    }
    val swipeModifier = if (enableSwipeToDismiss) {
        Modifier.pointerInput(enableSwipeToDismiss) {
            detectVerticalDragGestures(
                onDragEnd = {
                    coroutineScope.launch {
                        if (offsetY.value > 150f) {
                            currentOnDismiss()
                            offsetY.snapTo(0f)
                        } else {
                            offsetY.animateTo(0f)
                        }
                    }
                },
                onDragCancel = {
                    coroutineScope.launch { offsetY.animateTo(0f) }
                },
                onVerticalDrag = { change, dragAmount ->
                    change.consume()
                    coroutineScope.launch {
                        offsetY.snapTo(offsetY.value + dragAmount)
                    }
                },
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .offset { IntOffset(0, offsetY.value.roundToInt()) }
            .then(expandModifier)
            .then(swipeModifier)
            .padding(horizontal = horizontalPadding)
            .fillMaxWidth()
            .heightIn(min = FrostedSize.miniPlayerHeight)
            .clip(shape)
            .semantics {
                contentDescription = if (onExpand != null) {
                    "Open Now Playing, $title by $artist"
                } else {
                    "$title by $artist"
                }
                customActions = buildList {
                    add(
                        androidx.compose.ui.semantics.CustomAccessibilityAction(
                            label = "Dismiss mini-player",
                            action = {
                                currentOnDismiss()
                                true
                            },
                        ),
                    )
                    if (onExpand != null) {
                        add(
                            androidx.compose.ui.semantics.CustomAccessibilityAction(
                                label = "Expand player",
                                action = {
                                    onExpand()
                                    true
                                },
                            ),
                        )
                    }
                }
            },
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && hazeState != null) {
                        Modifier.hazeBlur(
                            input = HazeInput.Sources(hazeState),
                            style = blurStyle,
                        )
                    } else {
                        Modifier.background(tint, shape)
                    },
                ),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = FrostedSize.miniPlayerHeight)
                .padding(horizontal = FrostedSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = artwork,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(FrostedSize.miniPlayerArtwork)
                    .clip(RoundedCornerShape(FrostedRadius.small)),
            )

            Spacer(modifier = Modifier.width(FrostedSpacing.md))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = artistColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            MiniPlayerAction(
                onClick = onPlayPauseClick,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = titleColor,
            ) {
                Icon(
                    imageVector = if (isPlaying) HugeIcons.Pause else HugeIcons.Play,
                    contentDescription = null,
                    tint = titleColor,
                    modifier = Modifier.size(22.dp),
                )
            }

            MiniPlayerAction(
                onClick = onSkipNextClick,
                contentDescription = "Skip next",
                tint = titleColor,
            ) {
                Icon(
                    imageVector = HugeIcons.Next,
                    contentDescription = null,
                    tint = titleColor,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerAction(
    onClick: () -> Unit,
    contentDescription: String,
    tint: Color,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(FrostedSize.minimumTouchTarget)
            .clip(CircleShape)
            .jelly(interactionSource, scaleDownTo = 0.92f)
            .drawBehind {
                if (focused) {
                    drawCircle(tint.copy(alpha = 0.12f))
                }
            }
            .onFocusChanged { focused = it.isFocused }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
