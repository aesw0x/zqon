package com.aeswox.frostedjelly.core.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt

data class FrostedBouncePhysics(
    val mass: Float = 0.2f,
    val stiffness: Float = 100f,
    val dampingRatio: Float = 0.25f,
    val amplitudeMultiplier: Float = 1f,
    val gravity: Float = 9.81f,
)

val LocalFrostedBouncePhysics = staticCompositionLocalOf { FrostedBouncePhysics() }

fun Modifier.physicsBounceOverscroll(
    isHorizontal: Boolean = false,
    onRefresh: (() -> Unit)? = null,
): Modifier = composed {
    val settings = LocalFrostedBouncePhysics.current
    val scope = rememberCoroutineScope()
    val translation = remember { Animatable(0f) }
    val mass = settings.mass
    val stiffness = settings.stiffness
    val dampingRatio = settings.dampingRatio
    val gravity = settings.gravity
    val frequency = 2.5f
    val omega0Squared = stiffness / mass
    val omega0 = sqrt(omega0Squared)
    val baseFrequency = (omega0 / (2 * Math.PI)).toFloat()
    val baseAmplitude = (mass * gravity) / stiffness
    val frequencyRatio = frequency / baseFrequency
    val term1 = 1f - frequencyRatio * frequencyRatio
    val term2 = 2f * dampingRatio * frequencyRatio
    val amplitude = baseAmplitude / sqrt(term1 * term1 + term2 * term2)
    val decayRate = dampingRatio * omega0
    val angularFrequency = (2 * Math.PI * frequency).toFloat()

    val connection = remember(scope) {
        object : NestedScrollConnection {
            var animationJob: Job? = null

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val sourceName = source.toString()
                val isGesture = !sourceName.contains("Fling") && !sourceName.contains("SideEffect")

                if (isGesture) {
                    animationJob?.cancel()
                    val current = translation.value
                    if (current != 0f) {
                        if (!isHorizontal && available.y != 0f && sign(current) != sign(available.y)) {
                            val proposedStretch = current + available.y * 0.4f
                            val (newStretch, consumedY) = if (sign(proposedStretch) != sign(current)) {
                                0f to -current / 0.4f
                            } else {
                                proposedStretch to available.y
                            }
                            animationJob = scope.launch { translation.snapTo(newStretch) }
                            return Offset(0f, consumedY)
                        } else if (isHorizontal && available.x != 0f && sign(current) != sign(available.x)) {
                            val proposedStretch = current + available.x * 0.4f
                            val (newStretch, consumedX) = if (sign(proposedStretch) != sign(current)) {
                                0f to -current / 0.4f
                            } else {
                                proposedStretch to available.x
                            }
                            animationJob = scope.launch { translation.snapTo(newStretch) }
                            return Offset(consumedX, 0f)
                        }
                    }
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                val sourceName = source.toString()
                if (sourceName.contains("Fling") || sourceName.contains("SideEffect")) {
                    return Offset.Zero
                }

                if (available != Offset.Zero) {
                    val leftover = if (isHorizontal) available.x else available.y
                    if (abs(leftover) > 0f) {
                        val current = translation.value
                        val resistance = (1f - abs(current) / 200f).coerceIn(0.05f, 0.4f)
                        val newStretch = current + leftover * resistance
                        animationJob?.cancel()
                        animationJob = scope.launch { translation.snapTo(newStretch) }
                        return if (isHorizontal) {
                            Offset(available.x, 0f)
                        } else {
                            Offset(0f, available.y)
                        }
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity,
            ): Velocity {
                animationJob?.cancel()
                val leftover = if (isHorizontal) available.x else available.y
                val startDisplacement = translation.value

                if (abs(leftover) > 0f || abs(startDisplacement) > 0f) {
                    if (startDisplacement > 80f && !isHorizontal) {
                        onRefresh?.invoke()
                    }
                    val hitEdge = abs(startDisplacement) < 1f && abs(leftover) > 0f
                    val isFling = hitEdge || abs(leftover) > 500f
                    val direction = if (isFling) sign(leftover) else -sign(startDisplacement)
                    val intensity = if (isFling) {
                        (abs(leftover) / 3000f).coerceIn(0.05f, 1f)
                    } else {
                        (abs(startDisplacement) / 100f).coerceIn(0.1f, 1f)
                    }
                    val pixelScale = 3000f * settings.amplitudeMultiplier

                    // A new drag must be able to cancel the swing from its current displacement.
                    animationJob = scope.launch {
                        val startTime = withFrameNanos { it }
                        while (true) {
                            val elapsed = withFrameNanos { it } - startTime
                            if (elapsed > 1_200_000_000L) {
                                translation.snapTo(0f)
                                break
                            }

                            val time = elapsed / 1_000_000_000f
                            val decay = exp(-decayRate * time)
                            val oscillation = sin(angularFrequency * time)
                            val bounce = intensity * direction * pixelScale * amplitude * decay * oscillation
                            val returning = startDisplacement * decay * cos(angularFrequency * time)
                            translation.snapTo(bounce + returning)
                        }
                    }

                    return if (isHorizontal) Velocity(available.x, 0f) else Velocity(0f, available.y)
                }
                return Velocity.Zero
            }
        }
    }

    nestedScroll(connection).graphicsLayer {
        if (isHorizontal) {
            translationX = translation.value
        } else {
            translationY = translation.value
        }
    }
}
