package com.aeswox.zqon.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.ui.motion.rememberChartGrowProgress

/**
 * Reusable Frosted Jelly summary metric tile (e.g., Active Time, Calories) with FrostedNumberPopInText
 * readout and subtle supporting comparison caption.
 */
@Composable
fun ZyqonStatTileCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val content: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            FrostedNumberPopInText(
                value = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!caption.isNullOrBlank()) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    if (onClick != null) {
        ZyqonInteractiveCard(
            onClick = onClick,
            modifier = modifier,
            contentPadding = PaddingValues(FrostedSpacing.lg),
        ) {
            content()
        }
    } else {
        FrostedQuietCard(
            modifier = modifier.fillMaxWidth(),
            contentPadding = PaddingValues(FrostedSpacing.lg),
        ) {
            content()
        }
    }
}

/**
 * Reusable Frosted Jelly horizontal volume/progress bar row with 1000ms grow-in animation,
 * tabular value readout, and semantic accessibility summary.
 */
@Composable
fun ZyqonVolumeBarRow(
    label: String,
    valueLabel: String,
    progressFraction: Float,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    empty: Boolean = false,
    animationKey: Any = Unit,
) {
    val growProgress by rememberChartGrowProgress(animationKey = animationKey)
    val clamped = progressFraction.coerceIn(0f, 1f)
    val animatedFraction = if (clamped <= 0f) 0f else (clamped * growProgress).coerceIn(0f, 1f)

    val fillColor = when {
        empty -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
        emphasized -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = "$label: $valueLabel"
            },
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(FrostedSpacing.sm))
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
        ) {
            if (animatedFraction > 0.001f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(fillColor, CircleShape),
                )
            }
        }
    }
}
