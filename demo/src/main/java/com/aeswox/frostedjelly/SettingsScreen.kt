package com.aeswox.frostedjelly

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aeswox.frostedjelly.core.components.FrostedMagneticSlider
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.theme.FrostedSpacing

@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    extraBottomClearance: Dp = 0.dp,
) {
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var magneticSliderValue by rememberSaveable { mutableIntStateOf(2) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = FrostedSpacing.pageGutter),
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(
                top = FrostedSpacing.pageGutter,
                bottom = FrostedSpacing.xs,
            ),
        )
        Text(
            text = "APPEARANCE",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                start = FrostedSpacing.md,
                top = FrostedSpacing.pageGutter,
                bottom = FrostedSpacing.sm,
            ),
        )
        FrostedQuietCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = FrostedSpacing.xs),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = FrostedSpacing.md,
                        vertical = FrostedSpacing.sm,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ArcMoonIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(
                    text = "Dark mode",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                ArcDarkModeToggle(
                    checked = darkTheme,
                    onCheckedChange = onDarkModeChange,
                )
            }
        }
        Spacer(modifier = Modifier.height(FrostedSpacing.md))
        FrostedQuietCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
            ) {
                Text(
                    text = "Magnetic slider",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = MagneticSliderStops[magneticSliderValue],
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "Demo only",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = FrostedSpacing.xxs),
            )
            FrostedMagneticSlider(
                value = magneticSliderValue,
                onValueChange = { magneticSliderValue = it },
                stops = MagneticSliderStops,
                contentDescription = "Magnetic slider demo",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = FrostedSpacing.md),
            )
        }
        Spacer(modifier = Modifier.height(FrostedSpacing.pageGutter))
        Spacer(
            modifier = Modifier.height(
                FrostedSpacing.bottomChromeClearance + navigationBottomInset + extraBottomClearance,
            ),
        )
    }
}

private val MagneticSliderStops = listOf("Off", "Low", "Medium", "High", "Max")
