package com.aeswox.frostedjelly.core.components

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.aeswox.frostedjelly.core.icons.HugeIcons
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedSize
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class FrostedMorphingMenuItem(
    val label: String,
    val icon: ImageVector,
    val destructive: Boolean = false,
    val onClick: () -> Unit,
)

data class FrostedOverflowMenuRequest(
    val anchorId: Any,
    val anchorBoundsInRoot: Rect,
    val items: List<FrostedMorphingMenuItem>,
    val tint: Color,
    val immersive: Boolean,
    val immersiveAccent: Color,
    val reducedMotion: Boolean,
)

class FrostedOverflowMenuController {
    var activeRequest by mutableStateOf<FrostedOverflowMenuRequest?>(null)
        internal set
    var isOpen by mutableStateOf(false)
        internal set
    var morphProgress by mutableFloatStateOf(0f)
        internal set

    private var pendingOnFinished: (() -> Unit)? = null
    internal var isHostMounted: Boolean = false

    fun open(request: FrostedOverflowMenuRequest) {
        if (request.items.isEmpty()) return
        pendingOnFinished = null
        activeRequest = request
        isOpen = true
    }

    fun dismiss(onFinished: (() -> Unit)? = null) {
        if (activeRequest == null) {
            onFinished?.invoke()
            return
        }
        if (!isHostMounted) {
            dismissImmediate()
            onFinished?.invoke()
            return
        }
        pendingOnFinished = onFinished
        isOpen = false
    }

    fun dismissImmediate() {
        activeRequest = null
        isOpen = false
        morphProgress = 0f
        pendingOnFinished = null
    }

    internal fun consumePendingOnFinished(): (() -> Unit)? {
        val action = pendingOnFinished
        pendingOnFinished = null
        return action
    }
}

@Composable
fun rememberFrostedOverflowMenuController(): FrostedOverflowMenuController =
    remember { FrostedOverflowMenuController() }

val LocalFrostedOverflowMenuController =
    staticCompositionLocalOf<FrostedOverflowMenuController?> { null }

@Composable
private fun rememberOverflowFloatingGlassStyle(
    immersive: Boolean,
    immersiveAccent: Color,
): Triple<HazeBlurStyle, Color, Color> {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.05f
    val glassTint = if (immersive) {
        immersiveAccent.copy(alpha = 0.65f)
    } else {
        val tintAlpha = 0.4f
        (if (isDark) Color.Black else Color.White).copy(
            alpha = if (isDark) (tintAlpha + 0.3f).coerceAtMost(0.85f) else tintAlpha,
        )
    }
    val fallbackSurface = if (immersive) {
        immersiveAccent.copy(alpha = 0.92f)
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
    }
    val borderColor = if (isDark || immersive) {
        Color.White.copy(alpha = 0.12f)
    } else {
        Color.Black.copy(alpha = 0.07f)
    }
    val blurStyle = remember(glassTint) {
        HazeBlurStyle {
            blurRadius(24.dp)
            colorEffects(listOf(HazeColorEffect.tint(glassTint)))
            noiseFactor(0.06f)
            blurredEdgeTreatment(BlurredEdgeTreatment.Rectangle)
        }
    }
    return Triple(blurStyle, fallbackSurface, borderColor)
}

@Composable
fun FrostedOverflowMenuHost(
    controller: FrostedOverflowMenuController,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    var hostOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var hostSize by remember { mutableStateOf(IntSize.Zero) }
    val progress = remember { Animatable(0f) }

    val request = controller.activeRequest
    val isOpen = controller.isOpen

    androidx.compose.runtime.DisposableEffect(controller) {
        controller.isHostMounted = true
        onDispose {
            controller.isHostMounted = false
        }
    }

    LaunchedEffect(request?.anchorId, isOpen) {
        val current = controller.activeRequest ?: run {
            progress.snapTo(0f)
            controller.morphProgress = 0f
            return@LaunchedEffect
        }
        val target = if (isOpen) 1f else 0f
        if (current.reducedMotion) {
            progress.snapTo(target)
            controller.morphProgress = target
        } else {
            progress.animateTo(
                targetValue = target,
                animationSpec = if (isOpen) {
                    spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
                } else {
                    spring(dampingRatio = 0.96f, stiffness = Spring.StiffnessMediumLow)
                },
            ) {
                controller.morphProgress = value
            }
        }
        if (!controller.isOpen && controller.activeRequest?.anchorId === current.anchorId) {
            val action = controller.consumePendingOnFinished()
            controller.dismissImmediate()
            action?.invoke()
        }
    }

    BackHandler(enabled = controller.isOpen && request != null) {
        controller.dismiss()
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                hostOriginInRoot = coords.positionInRoot()
                hostSize = coords.size
            },
    ) {
        if (request != null) {
            val rawP = progress.value
            val p = rawP.coerceIn(0f, 1f)
            val anchorSize = FrostedSize.minimumTouchTarget
            val rowHeight = (48f * density.fontScale.coerceIn(1f, 1.35f)).dp
            val expandedWidth = (216f * density.fontScale.coerceIn(1f, 1.25f)).dp
            val expandedHeight = (rowHeight * request.items.size + 16.dp)
                .coerceAtMost(configuration.screenHeightDp.dp * 0.75f)
            val containerWidth = lerp(anchorSize, expandedWidth, rawP.coerceAtLeast(0f))
            val containerHeight = lerp(anchorSize, expandedHeight, rawP.coerceAtLeast(0f))
            val cornerRadius = lerp(anchorSize / 2, 26.dp, p)
            val shape = RoundedCornerShape(cornerRadius)
            val marginPx = with(density) { 8.dp.roundToPx() }
            val localRightPx = (request.anchorBoundsInRoot.right - hostOriginInRoot.x).roundToInt()
            val localTopPx = (request.anchorBoundsInRoot.top - hostOriginInRoot.y).roundToInt()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        controller.dismiss()
                    },
            )

            Box(
                modifier = Modifier
                    .offset {
                        val widthPx = with(density) { containerWidth.roundToPx() }
                        val heightPx = with(density) { containerHeight.roundToPx() }
                        val maxX = (hostSize.width - widthPx - marginPx).coerceAtLeast(marginPx)
                        val maxY = (hostSize.height - heightPx - marginPx).coerceAtLeast(marginPx)
                        val x = (localRightPx - widthPx).coerceIn(marginPx, maxX)
                        val y = localTopPx.coerceIn(marginPx, maxY)
                        IntOffset(x, y)
                    }
                    .size(width = containerWidth, height = containerHeight)
                    .clip(shape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {},
            ) {
                MorphingMenuGlassSurface(
                    rawProgress = rawP,
                    anchorSize = anchorSize,
                    rowHeight = rowHeight,
                    items = request.items,
                    tint = request.tint,
                    immersive = request.immersive,
                    immersiveAccent = request.immersiveAccent,
                    hazeState = hazeState,
                    shape = shape,
                    onItemClick = { item -> controller.dismiss { item.onClick() } },
                )
            }
        }
    }
}

@Composable
fun FrostedMorphingOverflowMenu(
    items: List<FrostedMorphingMenuItem>,
    modifier: Modifier = Modifier,
    contentDescription: String = "More options",
    tint: Color = MaterialTheme.colorScheme.onSurface,
    immersive: Boolean = false,
    immersiveAccent: Color = Color.White,
    reducedMotion: Boolean = false,
    hazeState: HazeState? = null,
) {
    val reduceMotion = reducedMotion || rememberFrostedReducedMotion()
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val scope = rememberCoroutineScope()
    val hostController = LocalFrostedOverflowMenuController.current
    val anchorId = remember { Any() }
    var anchorBoundsInRoot by remember { mutableStateOf(Rect.Zero) }

    val progress = remember { Animatable(0f) }
    var isVisible by remember { mutableStateOf(false) }
    var isOpen by remember { mutableStateOf(false) }

    val anchorSize = FrostedSize.minimumTouchTarget
    val rowHeight = (48f * density.fontScale.coerceIn(1f, 1.35f)).dp
    val menuWidth = (216f * density.fontScale.coerceIn(1f, 1.25f)).dp
    val menuHeight = (rowHeight * items.size + 16.dp)
        .coerceAtMost(configuration.screenHeightDp.dp * 0.75f)
    val overflowPadding = 16.dp
    val outerWidth = menuWidth + overflowPadding * 2
    val outerHeight = menuHeight + overflowPadding * 2

    val isHostedActive = hostController?.activeRequest?.anchorId === anchorId
    val triggerAlpha = if (isHostedActive) {
        (1f - hostController.morphProgress * 3f).coerceIn(0f, 1f)
    } else {
        1f
    }
    val expandedState = if (hostController != null) {
        isHostedActive && hostController.isOpen
    } else {
        isOpen
    }

    fun openMenu() {
        if (items.isEmpty()) return
        if (hostController != null) {
            hostController.open(
                FrostedOverflowMenuRequest(
                    anchorId = anchorId,
                    anchorBoundsInRoot = anchorBoundsInRoot,
                    items = items,
                    tint = tint,
                    immersive = immersive,
                    immersiveAccent = immersiveAccent,
                    reducedMotion = reduceMotion,
                ),
            )
            return
        }
        if (isVisible) return
        isVisible = true
        isOpen = true
        scope.launch {
            if (reduceMotion) {
                progress.snapTo(1f)
            } else {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }
    }

    fun dismissMenu(onFinished: (() -> Unit)? = null) {
        if (!isOpen) return
        isOpen = false
        scope.launch {
            if (reduceMotion) {
                progress.snapTo(0f)
            } else {
                progress.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = 0.96f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
            isVisible = false
            onFinished?.invoke()
        }
    }

    val rawProgress = progress.value
    val clampedProgress = rawProgress.coerceIn(0f, 1f)
    val (blurStyle, fallbackSurface, borderColor) = rememberOverflowFloatingGlassStyle(
        immersive = immersive,
        immersiveAccent = immersiveAccent,
    )

    Box(
        modifier = modifier
            .size(anchorSize)
            .onGloballyPositioned { coords ->
                anchorBoundsInRoot = coords.boundsInRoot()
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(anchorSize)
                .graphicsLayer { alpha = triggerAlpha }
                .clip(CircleShape)
                .jellyClick(role = Role.Button, haptic = FrostedHapticType.Tap) {
                    openMenu()
                }
                .semantics {
                    stateDescription = if (expandedState) "Expanded" else "Collapsed"
                },
            contentAlignment = Alignment.Center,
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && hazeState != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(CircleShape)
                        .hazeBlur(
                            input = HazeInput.Sources(hazeState),
                            style = blurStyle,
                        ),
                )
            } else {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(fallbackSurface, CircleShape),
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(width = 0.75.dp, color = borderColor, shape = CircleShape),
            )
            Icon(
                imageVector = HugeIcons.MoreVert,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }

        if (hostController == null && isVisible) {
            Popup(
                alignment = Alignment.TopEnd,
                onDismissRequest = { dismissMenu() },
                properties = PopupProperties(focusable = true),
            ) {
                val containerWidth = lerp(anchorSize, menuWidth, rawProgress.coerceAtLeast(0f))
                val containerHeight = lerp(anchorSize, menuHeight, rawProgress.coerceAtLeast(0f))
                val cornerRadius = lerp(anchorSize / 2, 26.dp, clampedProgress)
                val shape = RoundedCornerShape(cornerRadius)

                Box(
                    modifier = Modifier
                        .size(outerWidth, outerHeight)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            dismissMenu()
                        },
                    contentAlignment = Alignment.TopEnd,
                ) {
                    Box(
                        modifier = Modifier
                            .size(containerWidth, containerHeight)
                            .clip(shape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {},
                    ) {
                        MorphingMenuGlassSurface(
                            rawProgress = rawProgress,
                            anchorSize = anchorSize,
                            rowHeight = rowHeight,
                            items = items,
                            tint = tint,
                            immersive = immersive,
                            immersiveAccent = immersiveAccent,
                            hazeState = null,
                            shape = shape,
                            onItemClick = { item -> dismissMenu { item.onClick() } },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MorphingMenuGlassSurface(
    rawProgress: Float,
    anchorSize: Dp,
    rowHeight: Dp,
    items: List<FrostedMorphingMenuItem>,
    tint: Color,
    immersive: Boolean,
    immersiveAccent: Color,
    hazeState: HazeState?,
    shape: RoundedCornerShape,
    onItemClick: (FrostedMorphingMenuItem) -> Unit,
) {
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val (blurStyle, fallbackSurface, borderColor) = rememberOverflowFloatingGlassStyle(
        immersive = immersive,
        immersiveAccent = immersiveAccent,
    )
    val p = rawProgress.coerceIn(0f, 1f)
    val iconAlpha = (1f - p / 0.35f).coerceIn(0f, 1f)
    val contentAlpha = ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)
    val contentOffsetPx = -with(density) { 8.dp.toPx() } * (1f - contentAlpha)

    Box(modifier = Modifier.fillMaxSize()) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && hazeState != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape)
                    .hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = blurStyle,
                    ),
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(fallbackSurface, shape),
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .border(width = 0.75.dp, color = borderColor, shape = shape),
        )

        if (p > 0.02f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .verticalScroll(scrollState)
                    .padding(6.dp)
                    .graphicsLayer {
                        alpha = contentAlpha
                        translationY = contentOffsetPx
                    },
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                items.forEach { item ->
                    MorphingMenuItemRow(
                        item = item,
                        rowHeight = rowHeight,
                        immersive = immersive,
                        onClick = { onItemClick(item) },
                    )
                }
            }
        }

        if (iconAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(anchorSize)
                    .graphicsLayer { alpha = iconAlpha },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = HugeIcons.MoreVert,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun MorphingMenuItemRow(
    item: FrostedMorphingMenuItem,
    rowHeight: Dp,
    immersive: Boolean,
    onClick: () -> Unit,
) {
    val textColor = when {
        item.destructive && immersive -> Color(0xFFFFB4AB)
        item.destructive -> MaterialTheme.colorScheme.error
        immersive -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }
    val iconTint = when {
        item.destructive -> textColor
        immersive -> Color.White.copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = rowHeight.coerceAtLeast(FrostedSize.minimumTouchTarget))
            .clip(RoundedCornerShape(18.dp))
            .jellyClick(
                role = Role.Button,
                haptic = if (item.destructive) FrostedHapticType.Reject else FrostedHapticType.Tap,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = item.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
