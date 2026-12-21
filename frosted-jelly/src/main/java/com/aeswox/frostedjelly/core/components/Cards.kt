package com.aeswox.frostedjelly.core.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

@Composable
fun FrostedGlassCard(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    contentPadding: PaddingValues = PaddingValues(FrostedSpacing.pageGutter),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(FrostedRadius.large)
    val tint = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
    val blurStyle = remember(tint) {
        HazeBlurStyle {
            blurRadius(24.dp)
            colorEffects(listOf(HazeColorEffect.tint(tint)))
            noiseFactor(0.06f)
        }
    }
    Box(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.10f),
                spotColor = Color.Black.copy(alpha = 0.16f),
            )
            .clip(shape),
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE && hazeState != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = blurStyle,
                    ),
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(tint, shape),
            )
        }

        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun FrostedQuietCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(FrostedSpacing.pageGutter),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(FrostedRadius.large)

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f), shape)
            .padding(contentPadding),
        content = content,
    )
}
