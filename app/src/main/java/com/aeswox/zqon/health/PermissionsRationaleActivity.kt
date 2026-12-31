package com.aeswox.zqon.health

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.theme.FrostedJellyTheme
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow

/**
 * Required privacy & permissions rationale destination for Android Health Connect.
 */
class PermissionsRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs = getSharedPreferences("zyqon_settings", MODE_PRIVATE)
            val dark = prefs.getBoolean("dark_mode", isSystemInDarkTheme())
            FrostedJellyTheme(darkTheme = dark) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(FrostedSpacing.pageGutter),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .widthIn(max = ZyqonContentMaxWidth)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
                    ) {
                        Text(
                            text = "Health Connect Privacy",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "zqon stores your workouts, nutrition, hydration, sleep, and body metrics locally on your device. Nothing is sent to any external server. General fitness & wellness tracking only — not a medical device.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        FrostedQuietCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(FrostedSpacing.pageGutter),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                                ZyqonSectionEyebrow(text = "What zqon Reads")
                                Text(
                                    text = "• Daily Steps — combines steps from watches or phones cleanly without double-counting.",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "• Sleep & Stages — displays duration and real Deep, REM, Light, and Awake stages when available.",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "• Body Weight — syncs weight check-ins from smart scales.",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "• Cardio Fitness (Optional) — displays VO2max and Resting Heart Rate from wearables in Stats.",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )

                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                )

                                ZyqonSectionEyebrow(text = "What zqon Writes")
                                Text(
                                    text = "• Completed workout sessions & active calories burned",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "• Logged meals (calories & macros), hydration, and weight entries",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    ZyqonPrimaryActionButton(
                        text = "Close",
                        onClick = { finish() },
                        modifier = Modifier.widthIn(max = ZyqonContentMaxWidth),
                    )
                }
            }
        }
    }
}
