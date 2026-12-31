package com.aeswox.zqon.ui.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.health.connect.client.PermissionController
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.health.HealthConnectAvailability
import com.aeswox.zqon.health.ZyqonHealthConnectManager
import com.aeswox.zqon.notifications.ZyqonReminderScheduler
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonPrimaryActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun OnboardingPermissionsScreen(
    healthConnectManager: ZyqonHealthConnectManager,
    healthConnectAvailability: HealthConnectAvailability,
    initialHealthConnectGranted: Set<String>,
    onPermissionsResolved: (activityGranted: Boolean, hcGranted: Set<String>) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val notificationsNeeded = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    var activityGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var notificationsGranted by remember {
        mutableStateOf(
            !notificationsNeeded || ZyqonReminderScheduler.hasNotificationPermission(context),
        )
    }

    val hcAvailable = healthConnectAvailability == HealthConnectAvailability.Available
    var hcGranted by remember(initialHealthConnectGranted) {
        mutableStateOf(initialHealthConnectGranted)
    }

    LaunchedEffect(hcAvailable) {
        if (hcAvailable) {
            val latest = withContext(Dispatchers.IO) {
                healthConnectManager.getGrantedPermissions()
            }
            hcGranted = latest
        }
    }

    val allHcGranted = !hcAvailable || healthConnectManager.allPermissions.all { it in hcGranted }
    val allGranted = activityGranted && notificationsGranted && allHcGranted

    val hcPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract(),
    ) { granted ->
        hcGranted = granted
        onPermissionsResolved(activityGranted, granted)
        onFinish()
    }

    val launchHealthConnectOrFinish: () -> Unit = {
        val launched = runCatching {
            hcPermissionLauncher.launch(healthConnectManager.allPermissions)
        }.isSuccess
        if (!launched) {
            onFinish()
        }
    }

    val runtimePermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        val nowActivity = results[Manifest.permission.ACTIVITY_RECOGNITION] == true ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION,
            ) == PackageManager.PERMISSION_GRANTED
        val nowNotif = !notificationsNeeded ||
            results[Manifest.permission.POST_NOTIFICATIONS] == true ||
            ZyqonReminderScheduler.hasNotificationPermission(context)

        activityGranted = nowActivity
        notificationsGranted = nowNotif
        onPermissionsResolved(nowActivity, hcGranted)

        val hcStillMissing = hcAvailable && !healthConnectManager.allPermissions.all { it in hcGranted }
        if (hcStillMissing) {
            launchHealthConnectOrFinish()
        } else {
            onFinish()
        }
    }

    val onContinueClick: () -> Unit = {
        val missingRuntime = buildList {
            if (!activityGranted) add(Manifest.permission.ACTIVITY_RECOGNITION)
            if (notificationsNeeded && !notificationsGranted) add(Manifest.permission.POST_NOTIFICATIONS)
        }
        when {
            missingRuntime.isNotEmpty() -> {
                runtimePermissionsLauncher.launch(missingRuntime.toTypedArray())
            }
            hcAvailable && !allHcGranted -> {
                launchHealthConnectOrFinish()
            }
            else -> {
                onPermissionsResolved(activityGranted, hcGranted)
                onFinish()
            }
        }
    }

    BackHandler(enabled = true) {
        onFinish()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("onboarding_permissions_screen"),
    ) {
        ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = ZyqonContentMaxWidth)
                    .physicsBounceOverscroll(),
                contentPadding = PaddingValues(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    top = FrostedSpacing.lg,
                    bottom = FrostedSpacing.lg,
                ),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                item(key = "permissions_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = FrostedSpacing.md, bottom = FrostedSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        Text(
                            text = "Allow permissions",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Turn on a few permissions so zqon can count steps, show live workout timers, and sync your health data.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                item(key = "perm_notifications") {
                    PermissionItemCard(
                        icon = ZyqonIcons.Notifications,
                        title = "Notifications & Live Activity",
                        description = "Shows your live workout timer on the lock screen and alerts you when rest ends.",
                        granted = notificationsGranted,
                    )
                }

                item(key = "perm_activity") {
                    PermissionItemCard(
                        icon = ZyqonIcons.Footsteps,
                        title = "Physical Activity",
                        description = "Counts your daily steps offline using your phone's motion sensor.",
                        granted = activityGranted,
                    )
                }

                if (hcAvailable) {
                    item(key = "perm_health_connect") {
                        PermissionItemCard(
                            icon = ZyqonIcons.Favorite,
                            title = "Health Connect",
                            description = "Syncs your steps, sleep, weight, and completed workouts with other fitness apps.",
                            granted = allHcGranted,
                        )
                    }
                }

                item(key = "permissions_privacy_note") {
                    Spacer(modifier = Modifier.height(FrostedSpacing.xs))
                    Text(
                        text = "Your data stays on this device. You can manage permissions anytime in Settings.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = FrostedSpacing.xs),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = ZyqonContentMaxWidth)
                    .padding(
                        start = FrostedSpacing.pageGutter,
                        end = FrostedSpacing.pageGutter,
                        top = FrostedSpacing.sm,
                        bottom = FrostedSpacing.lg + navBottom,
                    ),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ZyqonPrimaryActionButton(
                    text = if (allGranted) "Enter zqon" else "Continue",
                    onClick = onContinueClick,
                    modifier = Modifier.testTag("onboarding_permissions_continue_button"),
                )

                if (!allGranted) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .jellyClick(
                                role = Role.Button,
                                onClick = onFinish,
                            )
                            .testTag("onboarding_permissions_not_now_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Not now",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionItemCard(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    modifier: Modifier = Modifier,
) {
    FrostedQuietCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(FrostedSpacing.lg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (granted) {
                        PermissionGrantedPill()
                    }
                }

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PermissionGrantedPill() {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = ZyqonIcons.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = "Allowed",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
