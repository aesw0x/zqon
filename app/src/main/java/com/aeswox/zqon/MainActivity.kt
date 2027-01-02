package com.aeswox.zqon

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.app.ActivityCompat
import androidx.core.view.WindowCompat
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aeswox.frostedjelly.core.components.FrostedOverflowMenuHost
import com.aeswox.frostedjelly.core.components.LocalFrostedOverflowMenuController
import com.aeswox.frostedjelly.core.components.rememberFrostedOverflowMenuController
import com.aeswox.frostedjelly.core.motion.FrostedHapticController
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.LocalFrostedHapticsEnabled
import com.aeswox.frostedjelly.core.motion.LocalFrostedReducedMotionOverride
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedJellyTheme
import com.aeswox.zqon.data.CompletedWorkoutLog
import com.aeswox.zqon.data.ExerciseDefinition
import com.aeswox.zqon.data.FoodCatalogItem
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.ThemeMode
import com.aeswox.zqon.data.WorkoutRoutine
import com.aeswox.zqon.data.ZyqonAppStore
import com.aeswox.zqon.data.ZyqonBackupManager
import com.aeswox.zqon.data.ZyqonExerciseCatalogLoader
import com.aeswox.zqon.data.ZyqonFoodCatalogLoader
import com.aeswox.zqon.data.dayKeyFor
import com.aeswox.zqon.data.estimateRoutineDurationMinutes
import com.aeswox.zqon.data.inferWorkoutCategory
import com.aeswox.zqon.health.HealthConnectAvailability
import com.aeswox.zqon.health.ZyqonHealthConnectManager
import com.aeswox.zqon.notifications.ZyqonReminderScheduler
import com.aeswox.zqon.sensors.StepCounterManager
import com.aeswox.zqon.sensors.StepSnapshotWorker
import com.aeswox.zqon.ui.components.AnimatedSplashScreen
import com.aeswox.zqon.ui.components.LocalZyqonUseNavRail
import com.aeswox.zqon.ui.components.ZyqonFloatingNavBar
import com.aeswox.zqon.ui.components.ZyqonFloatingNavRail
import com.aeswox.zqon.ui.components.ZyqonMuscleCatalog
import com.aeswox.zqon.ui.components.ZyqonNavRailClearance
import com.aeswox.zqon.ui.components.ZyqonTab
import com.aeswox.zqon.ui.components.ZyqonUpdaterOverlay
import com.aeswox.zqon.ui.components.isLandscapeTwoPane
import com.aeswox.zqon.updater.UpdateDownloadState
import com.aeswox.zqon.updater.UpdateResult
import com.aeswox.zqon.updater.ZyqonUpdateManager
import com.aeswox.zqon.widget.ZyqonHomeWidgetProvider
import com.aeswox.zqon.ui.history.WeeklyHistoryScreen
import com.aeswox.zqon.ui.home.WorkoutHomeScreen
import com.aeswox.zqon.ui.motion.ZyqonMotion
import com.aeswox.zqon.ui.navigation.AddExerciseTarget
import com.aeswox.zqon.ui.navigation.ZyqonDestination
import com.aeswox.zqon.ui.onboarding.OnboardingPermissionsScreen
import com.aeswox.zqon.ui.onboarding.OnboardingScreen
import com.aeswox.zqon.ui.profile.ProfileScreen
import com.aeswox.zqon.ui.session.ActiveWorkoutScreen
import com.aeswox.zqon.ui.session.WorkoutCompleteScreen
import com.aeswox.zqon.ui.settings.SettingsScreen
import com.aeswox.zqon.ui.stats.MuscleTargetsScreen
import com.aeswox.zqon.ui.stats.StatsScreen
import com.aeswox.zqon.ui.wellness.AddFoodScreen
import com.aeswox.zqon.ui.wellness.FoodTrackingScreen
import com.aeswox.zqon.ui.wellness.MeditationScreen
import com.aeswox.zqon.ui.wellness.MindfulnessScreen
import com.aeswox.zqon.ui.wellness.NutritionScreen
import com.aeswox.zqon.ui.wellness.SleepTrackingScreen
import com.aeswox.zqon.ui.wellness.StepsTrackingScreen
import com.aeswox.zqon.ui.wellness.WaterIntakeScreen
import com.aeswox.zqon.ui.workouts.AddExerciseScreen
import com.aeswox.zqon.ui.workouts.CreateWorkoutDraft
import com.aeswox.zqon.ui.workouts.CreateWorkoutScreen
import com.aeswox.zqon.ui.workouts.ExerciseDetailScreen
import com.aeswox.zqon.ui.workouts.ExerciseLibraryScreen
import com.aeswox.zqon.ui.workouts.WeeklyPlannerScreen
import com.aeswox.zqon.ui.workouts.WorkoutCategory
import com.aeswox.zqon.ui.workouts.WorkoutDetailScreen
import com.aeswox.zqon.ui.workouts.WorkoutsScreen
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Date
import java.util.Locale
import java.util.UUID

private enum class OnboardingGateState { Onboarding, Permissions, Main }

private data class NavLayer(
    val key: String,
    val destination: ZyqonDestination?,
    val depth: Int,
)

class MainActivity : ComponentActivity() {
    private var pendingWidgetRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingWidgetRoute = intent?.getStringExtra(ZyqonHomeWidgetProvider.EXTRA_WIDGET_ROUTE)
        val preferences = getSharedPreferences("zyqon_settings", MODE_PRIVATE)
        setContent {
            ZyqonApp(
                window = window,
                preferences = preferences,
                pendingWidgetRoute = pendingWidgetRoute,
                onConsumeWidgetRoute = {
                    intent?.removeExtra(ZyqonHomeWidgetProvider.EXTRA_WIDGET_ROUTE)
                    pendingWidgetRoute = null
                },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(ZyqonHomeWidgetProvider.EXTRA_WIDGET_ROUTE)?.let {
            pendingWidgetRoute = it
        }
    }
}

@Composable
private fun ZyqonApp(
    window: Window,
    preferences: SharedPreferences,
    pendingWidgetRoute: String? = null,
    onConsumeWidgetRoute: () -> Unit = {},
) {
    val context = LocalContext.current
    val loadedCatalogs by produceState<Pair<List<ExerciseDefinition>, List<FoodCatalogItem>>?>(
        initialValue = null,
        key1 = context,
    ) {
        value = withContext(Dispatchers.Default) {
            coroutineScope {
                val exercisesDeferred = async { ZyqonExerciseCatalogLoader.load(context) }
                val foodDeferred = async { ZyqonFoodCatalogLoader.load(context) }
                exercisesDeferred.await() to foodDeferred.await()
            }
        }
    }
    val catalogs = loadedCatalogs
    val currentCatalogs by rememberUpdatedState(catalogs)
    val systemDark = isSystemInDarkTheme()
    var resolvedDarkTheme by remember { mutableStateOf<Boolean?>(null) }
    val effectiveDarkTheme = resolvedDarkTheme ?: systemDark
    val splashProgress = remember { Animatable(0f) }
    var splashAnimDone by remember { mutableStateOf(false) }
    val reducedMotionForSplash = rememberFrostedReducedMotion()

    LaunchedEffect(effectiveDarkTheme) {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !effectiveDarkTheme
            isAppearanceLightNavigationBars = !effectiveDarkTheme
        }
    }

    LaunchedEffect(Unit) {
        if (reducedMotionForSplash) {
            splashProgress.snapTo(1f)
            while (currentCatalogs == null) {
                delay(16L)
            }
            delay(220L)
            splashProgress.animateTo(
                targetValue = 2f,
                animationSpec = tween(durationMillis = 180),
            )
        } else {
            splashProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            )
            delay(120L)
            while (currentCatalogs == null) {
                delay(16L)
            }
            splashProgress.animateTo(
                targetValue = 2f,
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            )
        }
        splashAnimDone = true
    }

    FrostedJellyTheme(darkTheme = effectiveDarkTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (catalogs != null) {
                ZyqonLoadedApp(
                    window = window,
                    preferences = preferences,
                    catalogs = catalogs,
                    systemDark = systemDark,
                    onDarkThemeResolved = { resolvedDarkTheme = it },
                    pendingWidgetRoute = pendingWidgetRoute,
                    onConsumeWidgetRoute = onConsumeWidgetRoute,
                )
            }
            if (!splashAnimDone || catalogs == null) {
                val splashAlpha = if (catalogs != null && splashProgress.value > 1.8f) {
                    1f - ((splashProgress.value - 1.8f) / 0.2f).coerceIn(0f, 1f)
                } else {
                    1f
                }
                AnimatedSplashScreen(
                    progress = splashProgress.value,
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(10f)
                        .graphicsLayer { alpha = splashAlpha },
                )
            }
        }
    }
}

@Composable
private fun ZyqonLoadedApp(
    window: Window,
    preferences: SharedPreferences,
    catalogs: Pair<List<ExerciseDefinition>, List<FoodCatalogItem>>,
    systemDark: Boolean,
    onDarkThemeResolved: (Boolean) -> Unit,
    pendingWidgetRoute: String? = null,
    onConsumeWidgetRoute: () -> Unit = {},
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val rootView = LocalView.current
    val appContext = context.applicationContext
    val store = remember(preferences, catalogs) {
        ZyqonAppStore(
            preferences = preferences,
            initialCatalog = catalogs.first,
            initialFoodCatalog = catalogs.second,
            onStatePersisted = {
                coroutineScope.launch(Dispatchers.Default) {
                    ZyqonHomeWidgetProvider.requestUpdate(appContext)
                }
            },
        )
    }
    val appState by store.state.collectAsState()
    val activeWorkoutDraft by store.activeWorkoutDraft.collectAsState()
    val darkTheme = when (appState.preferences.themeMode) {
        ThemeMode.System -> systemDark
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    LaunchedEffect(darkTheme) {
        onDarkThemeResolved(darkTheme)
    }

    fun performRootHaptic(type: FrostedHapticType) {
        FrostedHapticController(
            view = rootView,
            context = context,
            enabled = store.state.value.preferences.hapticFeedback,
        ).perform(type)
    }

    val stepCounterManager = remember(context) { StepCounterManager(context) }
    var hasActivityPermission by remember { mutableStateOf(stepCounterManager.hasPermission()) }
    var requestedActivityOnce by rememberSaveable { mutableStateOf(false) }

    val healthConnectManager = remember(context) { ZyqonHealthConnectManager(context) }
    var hcAvailability by remember { mutableStateOf(healthConnectManager.checkAvailability()) }
    var hcGrantedPermissions by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isHcSyncing by remember { mutableStateOf(false) }
    var settingsStatusBanner by remember { mutableStateOf<String?>(null) }

    val updateManager = remember(context) { ZyqonUpdateManager(context.applicationContext) }
    var updateResult by remember { mutableStateOf<UpdateResult?>(null) }
    var lastUpdateResult by remember { mutableStateOf<UpdateResult?>(null) }
    var updateDownloadState by remember { mutableStateOf<UpdateDownloadState>(UpdateDownloadState.Idle) }
    var showActivityRationaleDialog by remember { mutableStateOf(false) }

    LaunchedEffect(updateResult) {
        if (updateResult != null) lastUpdateResult = updateResult
    }

    LaunchedEffect(Unit) {
        if (!BuildConfig.ENABLE_SELF_UPDATE) return@LaunchedEffect
        val result = updateManager.checkForUpdates()
        if (result is UpdateResult.UpdateAvailable) {
            updateDownloadState = UpdateDownloadState.Idle
            updateResult = result
        }
    }

    fun syncHealthConnectNow(showFeedback: Boolean) {
        if (isHcSyncing) return
        coroutineScope.launch {
            hcAvailability = healthConnectManager.checkAvailability()
            if (hcAvailability != HealthConnectAvailability.Available) {
                if (showFeedback) settingsStatusBanner = "Health Connect is not available on this device"
                return@launch
            }
            val granted = withContext(Dispatchers.IO) { healthConnectManager.getGrantedPermissions() }
            hcGrantedPermissions = granted
            val currentPrefs = store.state.value.preferences
            if (!currentPrefs.healthConnectReadEnabled) {
                if (showFeedback) {
                    settingsStatusBanner = "Enable Read Steps, Sleep & Weight to sync"
                }
                return@launch
            }
            if (granted.none { it in healthConnectManager.readPermissions }) {
                if (showFeedback) {
                    settingsStatusBanner = "Grant Health Connect read permissions first"
                }
                return@launch
            }
            isHcSyncing = true
            val result = withContext(Dispatchers.IO) { healthConnectManager.readRecentData(daysBack = 7) }
            isHcSyncing = false
            result.onSuccess { sync ->
                val timeLabel = SimpleDateFormat("h:mm a", Locale.US).format(Date())
                store.mergeHealthConnectData(
                    stepsByDate = sync.stepsByDate,
                    sleepLogs = sync.sleepLogs,
                    weights = sync.weights,
                    cardioFitness = sync.cardioFitness,
                    syncTimeLabel = timeLabel,
                )
                if (showFeedback) {
                    performRootHaptic(FrostedHapticType.Confirm)
                    val cardioParts = buildList {
                        sync.cardioFitness.vo2Max?.let { add("VO2max %.1f".format(it)) }
                        sync.cardioFitness.restingHeartRateBpm?.let { add("RHR ${it}bpm") }
                    }
                    val cardioSuffix = if (cardioParts.isNotEmpty()) ", ${cardioParts.joinToString(" · ")}" else ""
                    settingsStatusBanner =
                        "Synced ${sync.stepsByDate.size}d steps, ${sync.sleepLogs.size} sleep logs & ${sync.weights.size} weigh-ins$cardioSuffix"
                }
            }.onFailure { err ->
                if (showFeedback) {
                    performRootHaptic(FrostedHapticType.Reject)
                    settingsStatusBanner = "Health Connect sync failed: ${err.message ?: "error"}"
                }
            }
        }
    }

    val healthConnectPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract(),
    ) { granted ->
        hcGrantedPermissions = granted
        if (granted.isNotEmpty()) {
            syncHealthConnectNow(showFeedback = true)
        } else {
            settingsStatusBanner = "No Health Connect permissions granted"
        }
    }

    var onboardingRestoreError by remember { mutableStateOf<String?>(null) }
    var replayingOnboarding by rememberSaveable { mutableStateOf(false) }
    var showOnboardingPermissions by rememberSaveable { mutableStateOf(false) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch(Dispatchers.IO) {
            val res = runCatching {
                val content = ZyqonBackupManager.buildBackupDocument(store)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                } ?: error("Unable to open destination file")
            }
            withContext(Dispatchers.Main) {
                res.onSuccess {
                    performRootHaptic(FrostedHapticType.Confirm)
                }.onFailure {
                    performRootHaptic(FrostedHapticType.Reject)
                }
                settingsStatusBanner = res.fold(
                    onSuccess = { "Full backup exported successfully" },
                    onFailure = { "Backup export failed: ${it.message ?: "error"}" },
                )
            }
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val startedFromOnboarding = !store.state.value.preferences.hasCompletedOnboarding || replayingOnboarding
        coroutineScope.launch(Dispatchers.IO) {
            val res = runCatching {
                val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                    ZyqonBackupManager.readBoundedBackupText(input)
                } ?: error("Unable to read backup file")
                ZyqonBackupManager.restoreBackupDocument(store, raw).getOrThrow()
            }
            withContext(Dispatchers.Main) {
                res.onSuccess {
                    performRootHaptic(FrostedHapticType.Confirm)
                    ZyqonReminderScheduler.syncReminders(context, store.state.value.preferences)
                    com.aeswox.zqon.notifications.ActiveWorkoutNotificationController.cancel(context)
                    onboardingRestoreError = null
                    replayingOnboarding = false
                    if (startedFromOnboarding) {
                        showOnboardingPermissions = true
                    }
                }.onFailure { err ->
                    performRootHaptic(FrostedHapticType.Reject)
                    val friendly = (err as? ZyqonBackupManager.BackupValidationException)?.message
                        ?: "Invalid zqon backup file"
                    if (!appState.preferences.hasCompletedOnboarding || replayingOnboarding) {
                        onboardingRestoreError = "Restore failed: $friendly"
                    }
                }
                settingsStatusBanner = res.fold(
                    onSuccess = { summary -> summary },
                    onFailure = { err ->
                        val friendly = (err as? ZyqonBackupManager.BackupValidationException)?.message
                            ?: "Invalid zqon backup file"
                        "Restore failed: $friendly"
                    },
                )
            }
        }
    }

    val exportWorkoutsCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch(Dispatchers.IO) {
            val res = runCatching {
                val csv = ZyqonBackupManager.buildWorkoutsCsv(store.state.value)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                } ?: error("Unable to open destination file")
            }
            withContext(Dispatchers.Main) {
                res.onSuccess {
                    performRootHaptic(FrostedHapticType.Confirm)
                }.onFailure {
                    performRootHaptic(FrostedHapticType.Reject)
                }
                settingsStatusBanner = res.fold(
                    onSuccess = { "Workouts CSV exported" },
                    onFailure = { "CSV export failed: ${it.message ?: "error"}" },
                )
            }
        }
    }

    val exportNutritionCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch(Dispatchers.IO) {
            val res = runCatching {
                val csv = ZyqonBackupManager.buildNutritionCsv(store.state.value)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                } ?: error("Unable to open destination file")
            }
            withContext(Dispatchers.Main) {
                res.onSuccess {
                    performRootHaptic(FrostedHapticType.Confirm)
                }.onFailure {
                    performRootHaptic(FrostedHapticType.Reject)
                }
                settingsStatusBanner = res.fold(
                    onSuccess = { "Nutrition CSV exported" },
                    onFailure = { "CSV export failed: ${it.message ?: "error"}" },
                )
            }
        }
    }

    val activityPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasActivityPermission = granted
        if (granted && store.state.value.preferences.healthSync) {
            stepCounterManager.startListening { raw -> store.recordRawSensorSteps(raw) }
            StepSnapshotWorker.syncPeriodicStepSync(context, enabled = true)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ -> }

    val requestActivityPermissionOrSettings: () -> Unit = {
        val activity = context as? Activity
        val shouldShowRationale = activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.ACTIVITY_RECOGNITION,
        )
        if (!stepCounterManager.hasPermission() && requestedActivityOnce && !shouldShowRationale) {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
            context.startActivity(intent)
        } else if (shouldShowRationale) {
            showActivityRationaleDialog = true
        } else {
            requestedActivityOnce = true
            activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        }
    }

    val ensureNotificationPermissionIfNeeded: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ZyqonReminderScheduler.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val updateBodyWeightWithHc: (Double) -> Unit = { kg ->
        store.updateBodyWeightKg(kg)
        if (store.state.value.preferences.healthConnectWriteEnabled) {
            coroutineScope.launch(Dispatchers.IO) {
                healthConnectManager.writeWeight(store.state.value.bodyWeightKg)
            }
        }
    }

    val addWaterWithHc: (Int) -> Unit = { amountMl ->
        store.addWater(amountMl)
        if (store.state.value.preferences.healthConnectWriteEnabled) {
            coroutineScope.launch(Dispatchers.IO) {
                healthConnectManager.writeHydration(amountMl)
            }
        }
    }

    val logSavedMealWithHc: (String, MealType?, String) -> List<com.aeswox.zqon.data.LoggedFoodEntry> = { comboId, mealType, dateIso ->
        val entries = store.logSavedMealCombo(comboId, mealType, dateIso)
        if (entries.isNotEmpty() && store.state.value.preferences.healthConnectWriteEnabled) {
            coroutineScope.launch(Dispatchers.IO) {
                entries.forEach { healthConnectManager.writeFood(it) }
            }
        }
        entries
    }

    DisposableEffect(lifecycleOwner, stepCounterManager, appState.preferences.healthSync) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    val perm = stepCounterManager.hasPermission()
                    hasActivityPermission = perm
                    store.reloadFromPreferences()
                    store.refreshCurrentDate()
                    if (appState.preferences.healthSync && perm) {
                        stepCounterManager.startListening { raw -> store.recordRawSensorSteps(raw) }
                    }
                    syncHealthConnectNow(showFeedback = false)
                }
                Lifecycle.Event.ON_PAUSE -> {
                    stepCounterManager.stopListening()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (appState.preferences.healthSync && stepCounterManager.hasPermission()) {
            stepCounterManager.startListening { raw -> store.recordRawSensorSteps(raw) }
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stepCounterManager.stopListening()
        }
    }

    LaunchedEffect(Unit) {
        hcAvailability = healthConnectManager.checkAvailability()
        hcGrantedPermissions = withContext(Dispatchers.IO) { healthConnectManager.getGrantedPermissions() }
        syncHealthConnectNow(showFeedback = false)
    }

    LaunchedEffect(
        appState.preferences.hasCompletedOnboarding,
        appState.preferences.workoutReminders,
        appState.preferences.weeklySummaryNotifications,
        appState.preferences.reminderHour,
        appState.preferences.reminderMinute,
        appState.preferences.mealReminders,
        appState.preferences.hydrationReminders,
        appState.preferences.hydrationIntervalHours,
        appState.preferences.weekStartDay,
    ) {
        if (appState.preferences.hasCompletedOnboarding) {
            ZyqonReminderScheduler.syncReminders(context, appState.preferences)
        }
    }

    LaunchedEffect(appState.preferences.healthSync, hasActivityPermission) {
        StepSnapshotWorker.syncPeriodicStepSync(context, appState.preferences.healthSync)
    }

    var currentTab by rememberSaveable { mutableStateOf(ZyqonTab.Home) }
    val rootNavLayer = remember { NavLayer(key = "root", destination = null, depth = 0) }
    var nextNavId by remember { mutableIntStateOf(1) }
    var backStack by remember { mutableStateOf<List<NavLayer>>(emptyList()) }
    val savedNavKeys = remember { mutableStateListOf<String>() }
    var lastTransitionWasPop by remember { mutableStateOf(false) }
    var createDraft by remember { mutableStateOf(CreateWorkoutDraft()) }

    val hazeState = remember { HazeState() }
    val overflowMenuController = rememberFrostedOverflowMenuController()

    val push: (ZyqonDestination) -> Unit = { dest ->
        lastTransitionWasPop = false
        val id = nextNavId++
        val key = "nav_$id"
        savedNavKeys.add(key)
        backStack = backStack + NavLayer(key = key, destination = dest, depth = backStack.size + 1)
    }
    val pop: () -> Unit = {
        if (backStack.isNotEmpty()) {
            lastTransitionWasPop = true
            backStack = backStack.dropLast(1)
        }
    }
    val popToHome: () -> Unit = {
        lastTransitionWasPop = true
        backStack = emptyList()
        currentTab = ZyqonTab.Home
    }
    val openCreateWorkout: (String?) -> Unit = { editingRoutineId ->
        val existing = editingRoutineId?.let { appState.routineById(it) }
        createDraft = if (existing != null) {
            val normalizedMuscles = ZyqonMuscleCatalog.mapToRoutineTargetMuscles(
                exercises = existing.exercises,
                library = appState.exerciseLibrary,
            ).ifEmpty { existing.muscles }
            CreateWorkoutDraft(
                editingRoutineId = existing.id,
                name = existing.title,
                category = existing.category,
                selectedMuscles = normalizedMuscles,
                exercises = existing.exercises,
                musclesManuallyEdited = true,
            )
        } else {
            CreateWorkoutDraft()
        }
        push(ZyqonDestination.CreateWorkout(editingRoutineId))
    }

    LaunchedEffect(darkTheme) {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }

    val activeSubscreen = backStack.lastOrNull()?.destination
    val currentNavLayer = backStack.lastOrNull() ?: rootNavLayer
    val previousNavLayer = when {
        backStack.size > 1 -> backStack[backStack.lastIndex - 1]
        backStack.isNotEmpty() -> rootNavLayer
        else -> null
    }
    val hasCompletedOnboarding = appState.preferences.hasCompletedOnboarding

    LaunchedEffect(Unit) {
        withContext(Dispatchers.Default) {
            ZyqonHomeWidgetProvider.requestUpdate(appContext)
        }
    }

    LaunchedEffect(pendingWidgetRoute, hasCompletedOnboarding, replayingOnboarding, showOnboardingPermissions) {
        val route = pendingWidgetRoute ?: return@LaunchedEffect
        if (!hasCompletedOnboarding || replayingOnboarding || showOnboardingPermissions) return@LaunchedEffect
        onConsumeWidgetRoute()
        if (activeSubscreen is ZyqonDestination.ActiveWorkout) return@LaunchedEffect
        when (route) {
            ZyqonHomeWidgetProvider.ROUTE_HOME -> popToHome()
            ZyqonHomeWidgetProvider.ROUTE_START_WORKOUT -> {
                val draft = activeWorkoutDraft
                if (draft != null) {
                    push(
                        ZyqonDestination.ActiveWorkout(
                            routineTitle = draft.routineTitle,
                            muscles = draft.muscles,
                            exercises = draft.exercises,
                            category = draft.category,
                            initialDraft = draft,
                        ),
                    )
                } else {
                    val todayKey = dayKeyFor(LocalDate.now().dayOfWeek)
                    val todayDay = appState.weeklySplit.firstOrNull { it.key == todayKey }
                    if (todayDay != null && !todayDay.isRecoveryOrRest && todayDay.exercises.isNotEmpty()) {
                        val derivedMuscles = ZyqonMuscleCatalog.mapToRoutineTargetMuscles(
                            todayDay.exercises,
                            appState.exerciseLibrary,
                        )
                        val category = inferWorkoutCategory(
                            title = todayDay.title,
                            muscles = derivedMuscles,
                            exercises = todayDay.exercises,
                            exerciseLookup = appState::exerciseById,
                        )
                        push(
                            ZyqonDestination.ActiveWorkout(
                                routineTitle = todayDay.title,
                                muscles = derivedMuscles,
                                exercises = todayDay.exercises,
                                category = category,
                            ),
                        )
                    } else {
                        lastTransitionWasPop = true
                        backStack = emptyList()
                        currentTab = ZyqonTab.Workouts
                    }
                }
            }
            ZyqonHomeWidgetProvider.ROUTE_LOG_FOOD -> {
                if (activeSubscreen !is ZyqonDestination.AddFood) {
                    val hour = java.time.LocalTime.now().hour
                    val meal = when {
                        hour < 11 -> MealType.Breakfast
                        hour < 15 -> MealType.Lunch
                        hour < 21 -> MealType.Dinner
                        else -> MealType.Snack
                    }
                    push(ZyqonDestination.AddFood(meal, LocalDate.now().toString()))
                }
            }
            ZyqonHomeWidgetProvider.ROUTE_FOOD_LOG -> {
                if (activeSubscreen != ZyqonDestination.FoodTracking) {
                    push(ZyqonDestination.FoodTracking)
                }
            }
            ZyqonHomeWidgetProvider.ROUTE_WATER -> {
                if (activeSubscreen != ZyqonDestination.WaterIntake) {
                    push(ZyqonDestination.WaterIntake)
                }
            }
            ZyqonHomeWidgetProvider.ROUTE_STEPS -> {
                if (activeSubscreen != ZyqonDestination.StepsTracking) {
                    push(ZyqonDestination.StepsTracking)
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalFrostedReducedMotionOverride provides appState.preferences.reduceMotion,
        LocalFrostedHapticsEnabled provides appState.preferences.hapticFeedback,
    ) {
        val reducedMotion = rememberFrostedReducedMotion()
        val saveableStateHolder = rememberSaveableStateHolder()
        val subscreenTransitionState = remember { SeekableTransitionState(currentNavLayer) }
        val tabTransitionState = remember { SeekableTransitionState(currentTab) }
        var isPredictiveBackSubscreen by remember { mutableStateOf(false) }
        var isPredictiveBackTab by remember { mutableStateOf(false) }

        LaunchedEffect(subscreenTransitionState.currentState, subscreenTransitionState.targetState, backStack) {
            if (subscreenTransitionState.currentState == currentNavLayer &&
                subscreenTransitionState.targetState == currentNavLayer
            ) {
                isPredictiveBackSubscreen = false
                val activeKeys = backStack.mapTo(HashSet()) { it.key }
                val staleKeys = savedNavKeys.filter { it !in activeKeys }
                staleKeys.forEach { staleKey ->
                    saveableStateHolder.removeState(staleKey)
                    savedNavKeys.remove(staleKey)
                }
            }
        }

        LaunchedEffect(tabTransitionState.currentState, tabTransitionState.targetState, currentTab) {
            if (tabTransitionState.currentState == currentTab &&
                tabTransitionState.targetState == currentTab
            ) {
                isPredictiveBackTab = false
            }
        }

        LaunchedEffect(currentNavLayer, reducedMotion) {
            if (subscreenTransitionState.currentState != currentNavLayer ||
                subscreenTransitionState.targetState != currentNavLayer
            ) {
                if (reducedMotion) {
                    subscreenTransitionState.snapTo(currentNavLayer)
                } else {
                    subscreenTransitionState.animateTo(currentNavLayer)
                }
            }
        }

        PredictiveBackHandler(
            enabled = hasCompletedOnboarding &&
                !replayingOnboarding &&
                activeSubscreen != null &&
                activeSubscreen !is ZyqonDestination.ActiveWorkout,
        ) { events ->
            val targetLayer = previousNavLayer ?: rootNavLayer
            var committed = false
            var didSeek = false
            try {
                events.collect { event ->
                    if (!reducedMotion) {
                        isPredictiveBackSubscreen = true
                        didSeek = true
                        subscreenTransitionState.seekTo(event.progress.coerceIn(0f, 1f), targetLayer)
                    }
                }
                committed = true
                pop()
            } catch (cancelled: CancellationException) {
                if (!committed && didSeek) {
                    withContext(NonCancellable) {
                        subscreenTransitionState.animateTo(currentNavLayer)
                        isPredictiveBackSubscreen = false
                    }
                }
                throw cancelled
            }
        }

        PredictiveBackHandler(
            enabled = hasCompletedOnboarding &&
                !replayingOnboarding &&
                activeSubscreen == null &&
                currentTab != ZyqonTab.Home,
        ) { events ->
            var committed = false
            var didSeek = false
            try {
                events.collect { event ->
                    if (!reducedMotion) {
                        isPredictiveBackTab = true
                        didSeek = true
                        tabTransitionState.seekTo(event.progress.coerceIn(0f, 1f), ZyqonTab.Home)
                    }
                }
                committed = true
                currentTab = ZyqonTab.Home
            } catch (cancelled: CancellationException) {
                if (!committed && didSeek) {
                    withContext(NonCancellable) {
                        tabTransitionState.animateTo(currentTab)
                        isPredictiveBackTab = false
                    }
                }
                throw cancelled
            }
        }

        LaunchedEffect(
            hasCompletedOnboarding,
            replayingOnboarding,
            appState.preferences.hasSeenPermissionsPrompt,
        ) {
            if (hasCompletedOnboarding && !replayingOnboarding && !appState.preferences.hasSeenPermissionsPrompt) {
                val missingActivity = !stepCounterManager.hasPermission()
                val missingNotifications = !ZyqonReminderScheduler.hasNotificationPermission(context)
                if (missingActivity || missingNotifications) {
                    showOnboardingPermissions = true
                } else {
                    store.markPermissionsPromptSeen()
                }
            }
        }
        val onboardingGateState = when {
            !hasCompletedOnboarding || replayingOnboarding -> OnboardingGateState.Onboarding
            showOnboardingPermissions -> OnboardingGateState.Permissions
            else -> OnboardingGateState.Main
        }
        LaunchedEffect(activeSubscreen, currentTab, onboardingGateState) {
            overflowMenuController.dismissImmediate()
        }
        AnimatedContent(
            targetState = onboardingGateState,
            transitionSpec = {
                ZyqonMotion.subscreenTransition(
                    isPop = targetState.ordinal < initialState.ordinal,
                    reducedMotion = reducedMotion,
                )
            },
            label = "zyqonOnboardingGateTransition",
        ) { gate ->
            when (gate) {
                OnboardingGateState.Onboarding -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
                    ) {
                        OnboardingScreen(
                            appState = appState,
                            isReplay = replayingOnboarding,
                            restoreErrorMessage = onboardingRestoreError,
                            onClearRestoreError = { onboardingRestoreError = null },
                            onRestoreBackup = {
                                onboardingRestoreError = null
                                restoreBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            onSkip = { partial ->
                                onboardingRestoreError = null
                                val wasReplaying = replayingOnboarding
                                if (wasReplaying) {
                                    replayingOnboarding = false
                                } else {
                                    store.skipOnboardingWithPartial(partial)
                                }
                                if (!wasReplaying || !store.state.value.preferences.hasSeenPermissionsPrompt) {
                                    showOnboardingPermissions = true
                                }
                            },
                            onComplete = { result ->
                                onboardingRestoreError = null
                                val wasReplaying = replayingOnboarding
                                store.completeOnboarding(result)
                                replayingOnboarding = false
                                if (!wasReplaying || !store.state.value.preferences.hasSeenPermissionsPrompt) {
                                    showOnboardingPermissions = true
                                }
                            },
                        )
                    }
                }
                OnboardingGateState.Permissions -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
                    ) {
                        OnboardingPermissionsScreen(
                            healthConnectManager = healthConnectManager,
                            healthConnectAvailability = hcAvailability,
                            initialHealthConnectGranted = hcGrantedPermissions,
                            onPermissionsResolved = { activityGranted, hcGranted ->
                                hasActivityPermission = activityGranted
                                requestedActivityOnce = true
                                if (activityGranted && store.state.value.preferences.healthSync) {
                                    stepCounterManager.startListening { raw -> store.recordRawSensorSteps(raw) }
                                    StepSnapshotWorker.syncPeriodicStepSync(context, enabled = true)
                                }
                                hcGrantedPermissions = hcGranted
                                if (hcGranted.isNotEmpty()) {
                                    if (hcGranted.any { it in healthConnectManager.readPermissions }) {
                                        store.setHealthConnectReadEnabled(true)
                                    }
                                    if (hcGranted.any { it in healthConnectManager.writePermissions }) {
                                        store.setHealthConnectWriteEnabled(true)
                                    }
                                    syncHealthConnectNow(showFeedback = false)
                                }
                                ZyqonReminderScheduler.syncReminders(context, store.state.value.preferences)
                            },
                            onFinish = {
                                store.markPermissionsPromptSeen()
                                showOnboardingPermissions = false
                            },
                        )
                    }
                }
                OnboardingGateState.Main -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
                    ) {
                        val useNavRail = isLandscapeTwoPane(maxWidth, maxHeight)
                        CompositionLocalProvider(
                            LocalZyqonUseNavRail provides useNavRail,
                            LocalFrostedOverflowMenuController provides overflowMenuController,
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .hazeSource(state = hazeState),
                                ) {
                                val subscreenTransition = rememberTransition(
                                    transitionState = subscreenTransitionState,
                                    label = "zyqonRootSubscreenTransition",
                                )
                                subscreenTransition.AnimatedContent(
                                    transitionSpec = {
                                        val isPop = targetState.depth < initialState.depth ||
                                            (targetState.depth == initialState.depth && lastTransitionWasPop)
                                        val targetZ = if (targetState.depth == initialState.depth && !isPop) {
                                            targetState.depth.toFloat() + 0.5f
                                        } else {
                                            targetState.depth.toFloat()
                                        }
                                        ZyqonMotion.subscreenTransition(
                                            isPop = isPop,
                                            enteringHome = isPop && targetState.depth == 0,
                                            exitingHome = !isPop && initialState.depth == 0,
                                            targetZIndex = targetZ,
                                            reducedMotion = reducedMotion,
                                            isPredictiveBack = isPredictiveBackSubscreen,
                                        )
                                    },
                                ) { layer ->
                                    saveableStateHolder.SaveableStateProvider(key = layer.key) {
                                    val destination = layer.destination
                                    if (destination == null) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                        ) {
                                        val tabTransition = rememberTransition(
                                            transitionState = tabTransitionState,
                                            label = "zyqonMainTabTransition",
                                        )
                                        var hasSyncedMountedTab by remember(tabTransition) { mutableStateOf(false) }
                                        LaunchedEffect(tabTransition, currentTab, reducedMotion) {
                                            val isInitialMount = !hasSyncedMountedTab
                                            hasSyncedMountedTab = true
                                            if (tabTransitionState.currentState != currentTab ||
                                                tabTransitionState.targetState != currentTab
                                            ) {
                                                if (reducedMotion || isInitialMount) {
                                                    tabTransitionState.snapTo(currentTab)
                                                } else {
                                                    tabTransitionState.animateTo(currentTab)
                                                }
                                            }
                                        }
                                        tabTransition.AnimatedContent(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(start = if (useNavRail) ZyqonNavRailClearance else 0.dp),
                                            transitionSpec = {
                                                val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                                                ZyqonMotion.horizontalTabTransition(
                                                    direction = direction,
                                                    reducedMotion = reducedMotion,
                                                    isPredictiveBack = isPredictiveBackTab,
                                                )
                                            },
                                        ) { tab ->
                                    saveableStateHolder.SaveableStateProvider(key = "tab_${tab.name}") {
                                    when (tab) {
                                        ZyqonTab.Home -> WorkoutHomeScreen(
                                            appState = appState,
                                            darkTheme = darkTheme,
                                            onToggleDarkTheme = store::toggleDarkMode,
                                            onToggleUnits = store::toggleMetricUnits,
                                            onSelectWeeklyGoal = { days ->
                                                store.updatePreferences { it.copy(weeklyGoal = days) }
                                            },
                                            onOpenProfile = { push(ZyqonDestination.Profile) },
                                            onOpenSettings = { push(ZyqonDestination.Settings) },
                                            onOpenStats = { push(ZyqonDestination.Stats) },
                                            onOpenWeeklyPlanner = { dayKey -> push(ZyqonDestination.WeeklyPlanner(dayKey)) },
                                            onOpenWorkoutDetail = { routineId -> push(ZyqonDestination.WorkoutDetail(routineId)) },
                                            onOpenWeeklyHistory = { push(ZyqonDestination.WeeklyHistory) },
                                            onOpenMuscleTargets = { push(ZyqonDestination.MuscleTargets) },
                                            onOpenNutritionTab = { currentTab = ZyqonTab.Nutrition },
                                            onOpenMindfulnessTab = { currentTab = ZyqonTab.Mindfulness },
                                            onOpenSteps = { push(ZyqonDestination.StepsTracking) },
                                            activeWorkoutDraft = activeWorkoutDraft,
                                            onResumeWorkout = { draft ->
                                                push(
                                                    ZyqonDestination.ActiveWorkout(
                                                        routineTitle = draft.routineTitle,
                                                        muscles = draft.muscles,
                                                        exercises = draft.exercises,
                                                        category = draft.category,
                                                        initialDraft = draft,
                                                    ),
                                                )
                                            },
                                            onDiscardWorkoutDraft = store::clearActiveWorkoutDraft,
                                            onQuickLogExercise = { summary, performances ->
                                                store.recordCompletedWorkout(summary, performances)
                                                if (appState.preferences.healthConnectWriteEnabled) {
                                                    coroutineScope.launch(Dispatchers.IO) {
                                                        healthConnectManager.writeWorkout(summary)
                                                    }
                                                }
                                            },
                                            onQuickLogMeal = {
                                                val hour = java.time.LocalTime.now().hour
                                                val meal = when {
                                                    hour < 11 -> MealType.Breakfast
                                                    hour < 16 -> MealType.Lunch
                                                    hour < 22 -> MealType.Dinner
                                                    else -> MealType.Snack
                                                }
                                                push(ZyqonDestination.AddFood(meal))
                                            },
                                            onQuickLogWater = addWaterWithHc,
                                            onQuickLogWeight = updateBodyWeightWithHc,
                                            onApplyWeeklyCalorieGoal = store::applyWeeklyCalorieCheckIn,
                                            onTransitionToMaintenance = {
                                                store.transitionToPhaseAndRecalculate(com.aeswox.zqon.data.TrainingPhase.Maintain)
                                            },
                                            onDismissGoalNudge = store::dismissGoalNudge,
                                        )
                                        ZyqonTab.Workouts -> WorkoutsScreen(
                                            appState = appState,
                                            darkTheme = darkTheme,
                                            onToggleDarkTheme = store::toggleDarkMode,
                                            onOpenWeeklyPlanner = {
                                                push(
                                                    ZyqonDestination.WeeklyPlanner(
                                                        dayKeyFor(java.time.LocalDate.now().dayOfWeek),
                                                    ),
                                                )
                                            },
                                            onOpenExerciseLibrary = { push(ZyqonDestination.ExerciseLibrary()) },
                                            onOpenCreateWorkout = { openCreateWorkout(null) },
                                            onOpenWorkoutDetail = { routineId -> push(ZyqonDestination.WorkoutDetail(routineId)) },
                                            onStartRoutine = { routine ->
                                                push(
                                                    ZyqonDestination.ActiveWorkout(
                                                        routineTitle = routine.title,
                                                        muscles = routine.muscles,
                                                        exercises = routine.exercises,
                                                        category = routine.category,
                                                    ),
                                                )
                                            },
                                        )
                                        ZyqonTab.Nutrition -> NutritionScreen(
                                            appState = appState,
                                            darkTheme = darkTheme,
                                            onToggleDarkTheme = store::toggleDarkMode,
                                            onOpenFoodLog = { push(ZyqonDestination.FoodTracking) },
                                            onOpenWaterIntake = { push(ZyqonDestination.WaterIntake) },
                                            onAddFoodForMeal = { meal -> push(ZyqonDestination.AddFood(meal)) },
                                            onQuickAddWater = addWaterWithHc,
                                            onUpdateNutritionGoals = store::updateNutritionGoals,
                                            onUpdateHydrationGoal = store::updateHydrationGoal,
                                            onToggleTrainingDayFueling = store::setTrainingDayFueling,
                                            onLogSavedMealCombo = { combo ->
                                                logSavedMealWithHc(combo.id, combo.defaultMealType, appState.currentDateIso)
                                            },
                                        )
                                        ZyqonTab.Mindfulness -> MindfulnessScreen(
                                            appState = appState,
                                            darkTheme = darkTheme,
                                            onToggleDarkTheme = store::toggleDarkMode,
                                            onOpenSleep = { push(ZyqonDestination.SleepTracking) },
                                            onOpenMeditation = { push(ZyqonDestination.Meditation) },
                                            onStartPresetMeditation = { durationMins, focus ->
                                                store.updateMeditationSelection(
                                                    durationMinutes = durationMins,
                                                    focus = focus,
                                                )
                                                push(ZyqonDestination.Meditation)
                                            },
                                        )
                                    }
                                    }
                                        }
                        }
                    } else {
                        when (destination) {
                            is ZyqonDestination.WeeklyPlanner -> WeeklyPlannerScreen(
                                days = appState.weeklySplit,
                                initialDayKey = destination.initialDayKey,
                                useMetricUnits = appState.preferences.useMetricUnits,
                                onBack = pop,
                                onAddExerciseToDay = { dayKey ->
                                    push(ZyqonDestination.AddExercise(AddExerciseTarget.ForWeeklyDay(dayKey)))
                                },
                                onExerciseClick = { dayKey, exId ->
                                    push(ZyqonDestination.ExerciseDetail(exId, sourceWeeklyDayKey = dayKey))
                                },
                                presetMatchesSplit = { preset ->
                                    val resolvedPreset = if (!preset.isCustom) {
                                        val equipmentAdapted = com.aeswox.zqon.data.OnboardingLogic.adaptPresetForEquipment(
                                            preset = preset,
                                            gymAccess = appState.preferences.gymAccessMode,
                                            ownedEquipment = appState.preferences.ownedEquipment,
                                            exerciseLibrary = appState.exerciseLibrary,
                                        )
                                        val withMartialArts = if (appState.preferences.selectedMartialArts.isNotEmpty()) {
                                            com.aeswox.zqon.data.OnboardingLogic.integrateMartialArtsIntoPreset(
                                                preset = equipmentAdapted,
                                                selectedArts = appState.preferences.selectedMartialArts,
                                                gymAccess = appState.preferences.gymAccessMode,
                                                ownedEquipment = appState.preferences.ownedEquipment,
                                                goals = appState.preferences.onboardingGoals,
                                                exerciseLibrary = appState.exerciseLibrary,
                                                experience = appState.experienceLevel,
                                            )
                                        } else {
                                            equipmentAdapted
                                        }
                                        if (appState.preferences.priorityMuscles.isNotEmpty()) {
                                            com.aeswox.zqon.data.OnboardingLogic.applyPriorityMusclesToPreset(
                                                preset = withMartialArts,
                                                priorityMuscles = appState.preferences.priorityMuscles,
                                                gymAccess = appState.preferences.gymAccessMode,
                                                ownedEquipment = appState.preferences.ownedEquipment,
                                                exerciseLibrary = appState.exerciseLibrary,
                                                experience = appState.experienceLevel,
                                            )
                                        } else {
                                            withMartialArts
                                        }
                                    } else {
                                        preset
                                    }
                                    resolvedPreset.matchesSplit(appState.weeklySplit)
                                },
                                onMoveExercise = store::moveExerciseInWeeklyDay,
                                onRemoveExercise = store::removeExerciseFromWeeklyDay,
                                onUpdateDayDetails = store::updateWeeklyDayDetails,
                                onClearDayExercises = store::clearWeeklyDayExercises,
                                exerciseLookup = appState::exerciseById,
                                defaultRestSeconds = appState.preferences.defaultRestSeconds,
                                weightStepKg = appState.preferences.weightStepKg,
                                onUpdateExercise = store::updateExerciseInWeeklyDay,
                                onToggleSupersetWithNext = store::toggleSupersetWithNextInWeeklyDay,
                                onUnlinkSuperset = store::unlinkSupersetInWeeklyDay,
                                weeklyPresets = appState.weeklyPresets,
                                activeWeeklyPresetId = appState.activeWeeklyPresetId,
                                onSaveWeekAsPreset = { name, desc -> store.saveCurrentWeekAsPreset(name, desc) },
                                onUpdateWeeklyPreset = { id, name, desc -> store.updateWeeklyPreset(id, name, desc) },
                                onApplyWeeklyPreset = { id, syncGoal -> store.applyWeeklyPreset(id, syncGoal) },
                                onDeleteWeeklyPreset = { id -> store.deleteWeeklyPreset(id) },
                                onStartDay = { day ->
                                    val derivedMuscles = day.exercises
                                        .mapNotNull { appState.exerciseById(it.exerciseId) }
                                        .flatMap { it.primaryMuscles.ifEmpty { it.muscles.take(1) } }
                                        .distinct()
                                        .ifEmpty {
                                            day.focusLabel.substringAfter("· ").split("&").map { it.trim() }
                                        }
                                    push(
                                        ZyqonDestination.ActiveWorkout(
                                            routineTitle = day.title,
                                            muscles = derivedMuscles,
                                            exercises = day.exercises,
                                            category = inferWorkoutCategory(
                                                title = day.title,
                                                muscles = derivedMuscles,
                                                exercises = day.exercises,
                                                exerciseLookup = appState::exerciseById,
                                            ),
                                        ),
                                    )
                                },
                            )

                            is ZyqonDestination.WorkoutDetail -> {
                                val routine = appState.routineById(destination.routineId)
                                if (routine == null) {
                                    LaunchedEffect(destination.routineId) { pop() }
                                } else {
                                    WorkoutDetailScreen(
                                        routine = routine,
                                        useMetricUnits = appState.preferences.useMetricUnits,
                                        athleteGender = appState.preferences.athleteGender,
                                        bodyVisualStyle = appState.preferences.bodyVisualStyle,
                                        exerciseLookup = appState::exerciseById,
                                        onBack = pop,
                                        onEditWorkout = { openCreateWorkout(routine.id) },
                                        onExerciseClick = { exId -> push(ZyqonDestination.ExerciseDetail(exId)) },
                                        onStartWorkout = {
                                            push(
                                                ZyqonDestination.ActiveWorkout(
                                                    routineTitle = routine.title,
                                                    muscles = routine.muscles,
                                                    exercises = routine.exercises,
                                                    category = routine.category,
                                                ),
                                            )
                                        },
                                        priorityMuscles = appState.preferences.priorityMuscles,
                                        onStartWorkoutWithExercises = { chosenExercises ->
                                            push(
                                                ZyqonDestination.ActiveWorkout(
                                                    routineTitle = routine.title,
                                                    muscles = routine.muscles,
                                                    exercises = chosenExercises,
                                                    category = routine.category,
                                                ),
                                            )
                                        },
                                        onDeleteWorkout = if (routine.isCustom) {
                                            {
                                                store.deleteRoutine(routine.id)
                                                pop()
                                            }
                                        } else {
                                            null
                                        },
                                    )
                                }
                            }

                            is ZyqonDestination.ExerciseDetail -> {
                                val exercise = appState.exerciseById(destination.exerciseId)
                                    ?: appState.exerciseLibrary.first()
                                val parentRoutineId = backStack.dropLast(1)
                                    .mapNotNull { it.destination }
                                    .filterIsInstance<ZyqonDestination.WorkoutDetail>()
                                    .lastOrNull()?.routineId
                                val parentDayKey = destination.sourceWeeklyDayKey
                                    ?: backStack.dropLast(1)
                                        .mapNotNull { it.destination }
                                        .filterIsInstance<ZyqonDestination.WeeklyPlanner>()
                                        .lastOrNull()?.initialDayKey
                                val hasImplicitTarget = parentRoutineId != null || parentDayKey != null
                                val target = when {
                                    parentRoutineId != null -> AddExerciseTarget.ForRoutine(parentRoutineId)
                                    parentDayKey != null -> AddExerciseTarget.ForWeeklyDay(parentDayKey)
                                    else -> AddExerciseTarget.ForWeeklyDay("mon")
                                }
                                ExerciseDetailScreen(
                                    exercise = exercise,
                                    useMetricUnits = appState.preferences.useMetricUnits,
                                    athleteGender = appState.preferences.athleteGender,
                                    bodyVisualStyle = appState.preferences.bodyVisualStyle,
                                    onResetBest = { store.resetExerciseBest(exercise.id) },
                                    personalBest = appState.exercisePbs[exercise.id],
                                    personalNote = appState.exerciseNotes[exercise.id].orEmpty(),
                                    sessionHistory = appState.exerciseHistory[exercise.id].orEmpty(),
                                    onSavePersonalNote = { note -> store.setExerciseNote(exercise.id, note) },
                                    needsDestinationPicker = !hasImplicitTarget,
                                    weeklyDays = appState.weeklySplit,
                                    routines = appState.routines,
                                    onSelectWeeklyDayDestination = { dayKey ->
                                        push(
                                            ZyqonDestination.AddExercise(
                                                target = AddExerciseTarget.ForWeeklyDay(dayKey),
                                                preselectedExerciseId = exercise.id,
                                            ),
                                        )
                                    },
                                    onSelectRoutineDestination = { routineId ->
                                        push(
                                            ZyqonDestination.AddExercise(
                                                target = AddExerciseTarget.ForRoutine(routineId),
                                                preselectedExerciseId = exercise.id,
                                            ),
                                        )
                                    },
                                    onBack = pop,
                                    onToggleBookmark = { store.toggleExerciseBookmark(exercise.id) },
                                    onAddToRoutine = {
                                        push(
                                            ZyqonDestination.AddExercise(
                                                target = target,
                                                preselectedExerciseId = exercise.id,
                                            ),
                                        )
                                    },
                                    library = appState.exerciseLibrary,
                                    defaultRestSeconds = appState.preferences.defaultRestSeconds,
                                    weightStepKg = appState.preferences.weightStepKg,
                                    onUpdateCustomExercise = store::updateCustomExercise,
                                    onDeleteCustomExercise = {
                                        if (store.deleteCustomExercise(exercise.id)) {
                                            pop()
                                        }
                                    },
                                    onOpenExercise = { exId ->
                                        push(ZyqonDestination.ExerciseDetail(exId))
                                    },
                                )
                            }

                            is ZyqonDestination.ExerciseLibrary -> {
                                val priorityIds = remember(
                                    appState.exerciseLibrary,
                                    appState.routines,
                                    appState.weeklySplit,
                                    appState.exercisePbs,
                                ) {
                                    appState.priorityExerciseIds()
                                }
                                ExerciseLibraryScreen(
                                    library = appState.exerciseLibrary,
                                    initialMuscleFilter = destination.initialMuscleFilter,
                                    useMetricUnits = appState.preferences.useMetricUnits,
                                    defaultRestSeconds = appState.preferences.defaultRestSeconds,
                                    weightStepKg = appState.preferences.weightStepKg,
                                    priorityExerciseIds = priorityIds,
                                    gymAccessMode = appState.preferences.gymAccessMode,
                                    ownedEquipment = appState.preferences.ownedEquipment,
                                    experienceLevel = appState.experienceLevel,
                                    onAddCustomExercise = { ex ->
                                        val ok = store.addCustomExercise(ex)
                                        if (ok) push(ZyqonDestination.ExerciseDetail(ex.id))
                                        ok
                                    },
                                    onBack = pop,
                                    onExerciseClick = { exId -> push(ZyqonDestination.ExerciseDetail(exId)) },
                                )
                            }

                            is ZyqonDestination.CreateWorkout -> CreateWorkoutScreen(
                                draft = createDraft,
                                useMetricUnits = appState.preferences.useMetricUnits,
                                exerciseLookup = appState::exerciseById,
                                library = appState.exerciseLibrary,
                                defaultRestSeconds = appState.preferences.defaultRestSeconds,
                                weightStepKg = appState.preferences.weightStepKg,
                                onClose = pop,
                                onUpdateDraft = { createDraft = it },
                                onAddExercise = {
                                    push(ZyqonDestination.AddExercise(AddExerciseTarget.ForDraftWorkout))
                                },
                                onSave = {
                                    val routineId = createDraft.editingRoutineId
                                        ?: "custom_${UUID.randomUUID()}"
                                    val existing = createDraft.editingRoutineId?.let { appState.routineById(it) }
                                    val estMin = estimateRoutineDurationMinutes(createDraft.exercises)
                                    val gear = createDraft.exercises
                                        .mapNotNull { appState.exerciseById(it.exerciseId)?.equipment }
                                        .distinct()
                                        .filterNot { it == "Bodyweight" }
                                        .firstOrNull()
                                        ?: if (createDraft.exercises.isNotEmpty()) "Bodyweight" else existing?.gear ?: "Bodyweight"
                                    store.saveRoutine(
                                        WorkoutRoutine(
                                            id = routineId,
                                            title = createDraft.name.trim(),
                                            level = existing?.level ?: "Custom · ${createDraft.category.name}",
                                            category = createDraft.category,
                                            durationMinutes = estMin,
                                            gear = gear,
                                            muscles = createDraft.selectedMuscles,
                                            exercises = createDraft.exercises,
                                            restedLabel = existing?.restedLabel,
                                            iconKey = when (createDraft.category) {
                                                WorkoutCategory.HIIT -> "flame"
                                                WorkoutCategory.Core -> "self_improvement"
                                                WorkoutCategory.Mobility -> "accessibility_new"
                                                else -> "fitness_center"
                                            },
                                            isCustom = true,
                                        ),
                                    )
                                    pop()
                                },
                            )

                            is ZyqonDestination.AddExercise -> {
                                val ctaLabel = when (val t = destination.target) {
                                    AddExerciseTarget.ForDraftWorkout -> "Save to Workout"
                                    is AddExerciseTarget.ForWeeklyDay -> "Add to ${appState.splitDayByKey(t.dayKey).fullName}"
                                    is AddExerciseTarget.ForRoutine -> {
                                        val routineTitle = appState.routineById(t.routineId)?.title
                                        if (routineTitle != null) "Add to $routineTitle" else "Add to Routine"
                                    }
                                }
                                val existingExerciseIds = when (val t = destination.target) {
                                    AddExerciseTarget.ForDraftWorkout -> createDraft.exercises.map { it.exerciseId }.toSet()
                                    is AddExerciseTarget.ForWeeklyDay -> appState.splitDayByKey(t.dayKey).exercises.map { it.exerciseId }.toSet()
                                    is AddExerciseTarget.ForRoutine -> appState.routineById(t.routineId)?.exercises?.map { it.exerciseId }?.toSet().orEmpty()
                                }
                                val priorityIds = remember(
                                    appState.exerciseLibrary,
                                    appState.routines,
                                    appState.weeklySplit,
                                    appState.exercisePbs,
                                ) {
                                    appState.priorityExerciseIds()
                                }
                                AddExerciseScreen(
                                    library = appState.exerciseLibrary,
                                    preselectedExerciseId = destination.preselectedExerciseId,
                                    defaultRestSeconds = appState.preferences.defaultRestSeconds,
                                    useMetricUnits = appState.preferences.useMetricUnits,
                                    ctaLabel = ctaLabel,
                                    existingExerciseIds = existingExerciseIds,
                                    priorityExerciseIds = priorityIds,
                                    weightStepKg = appState.preferences.weightStepKg,
                                    gymAccessMode = appState.preferences.gymAccessMode,
                                    ownedEquipment = appState.preferences.ownedEquipment,
                                    experienceLevel = appState.experienceLevel,
                                    onCreateCustomExercise = store::addCustomExercise,
                                    onClose = pop,
                                    onConfirm = { planned ->
                                        when (val t = destination.target) {
                                            AddExerciseTarget.ForDraftWorkout -> {
                                                val nextExercises = createDraft.exercises + planned
                                                val nextMuscles = if (!createDraft.musclesManuallyEdited) {
                                                    ZyqonMuscleCatalog.mapToRoutineTargetMuscles(
                                                        exercises = nextExercises,
                                                        library = appState.exerciseLibrary,
                                                    )
                                                } else {
                                                    createDraft.selectedMuscles
                                                }
                                                createDraft = createDraft.copy(
                                                    exercises = nextExercises,
                                                    selectedMuscles = nextMuscles,
                                                )
                                            }
                                            is AddExerciseTarget.ForWeeklyDay -> {
                                                store.addExerciseToWeeklyDay(t.dayKey, planned)
                                            }
                                            is AddExerciseTarget.ForRoutine -> {
                                                store.addExerciseToRoutine(t.routineId, planned)
                                            }
                                        }
                                        pop()
                                    },
                                )
                            }

                            is ZyqonDestination.ActiveWorkout -> ActiveWorkoutScreen(
                                routineTitle = destination.routineTitle,
                                muscles = destination.muscles,
                                exercises = destination.exercises,
                                bodyWeightKg = appState.bodyWeightKg,
                                useMetricUnits = appState.preferences.useMetricUnits,
                                athleteGender = appState.preferences.athleteGender,
                                bodyVisualStyle = appState.preferences.bodyVisualStyle,
                                exerciseLookup = appState::exerciseById,
                                restTimerSound = appState.preferences.restTimerSound,
                                intervalAudioCues = appState.preferences.intervalAudioCues,
                                keepScreenAwake = appState.preferences.keepScreenAwake,
                                hapticFeedback = appState.preferences.hapticFeedback,
                                autoStartRestTimer = appState.preferences.autoStartRestTimer,
                                weightStepKg = appState.preferences.weightStepKg,
                                initialDraft = destination.initialDraft,
                                exercisePbs = appState.exercisePbs,
                                lastExerciseSessions = appState.lastExerciseSessions,
                                exerciseNotes = appState.exerciseNotes,
                                onUpdateExerciseNote = store::setExerciseNote,
                                trainingFocus = appState.preferences.trainingFocus,
                                onboardingGoals = appState.preferences.onboardingGoals,
                                experienceLevel = appState.experienceLevel,
                                exerciseLibrary = appState.exerciseLibrary,
                                gymAccessMode = appState.preferences.gymAccessMode,
                                ownedEquipment = appState.preferences.ownedEquipment,
                                fatigueAssessment = remember(appState.history, appState.sleep, appState.experienceLevel) {
                                    com.aeswox.zqon.data.computeFatigueAssessment(
                                        history = appState.history,
                                        sleep = appState.sleep,
                                        experienceLevel = appState.experienceLevel,
                                    )
                                },
                                onSaveDraft = store::saveActiveWorkoutDraft,
                                onDiscard = {
                                    store.clearActiveWorkoutDraft()
                                    pop()
                                },
                                workoutCategory = destination.category,
                                onComplete = { summary, performances ->
                                    store.clearActiveWorkoutDraft()
                                    val brokenPrs = store.recordCompletedWorkout(summary, performances)
                                    if (appState.preferences.healthConnectWriteEnabled) {
                                        coroutineScope.launch(Dispatchers.IO) {
                                            healthConnectManager.writeWorkout(summary)
                                        }
                                    }
                                    lastTransitionWasPop = false
                                    val id = nextNavId++
                                    val key = "nav_$id"
                                    savedNavKeys.add(key)
                                    val newDepth = backStack.size.coerceAtLeast(1)
                                    backStack = backStack.dropLast(1) + NavLayer(
                                        key = key,
                                        destination = ZyqonDestination.WorkoutComplete(
                                            summary = summary,
                                            personalRecords = brokenPrs,
                                        ),
                                        depth = newDepth,
                                    )
                                },
                            )

                            is ZyqonDestination.WorkoutComplete -> {
                                val liveSummary = appState.history.firstOrNull { it.id == destination.summary.id }
                                    ?: destination.summary
                                WorkoutCompleteScreen(
                                    summary = liveSummary,
                                    onDoneHome = popToHome,
                                    useMetricUnits = appState.preferences.useMetricUnits,
                                    selectedMood = liveSummary.mood,
                                    onSelectMood = { mood -> store.updateWorkoutMood(liveSummary.id, mood) },
                                    athleteGender = appState.preferences.athleteGender,
                                    exerciseLookup = appState::exerciseById,
                                    darkTheme = darkTheme,
                                    personalRecords = destination.personalRecords,
                                )
                            }

                            ZyqonDestination.WeeklyHistory -> WeeklyHistoryScreen(
                                history = appState.history,
                                bodyWeightKg = appState.bodyWeightKg,
                                firstDayOfWeek = appState.preferences.weekStartDay.dayOfWeek,
                                useMetricUnits = appState.preferences.useMetricUnits,
                                today = appState.currentDate,
                                onBack = pop,
                                onLogManualWorkout = { title, dateIso, dur, sets, cal, muscles, category ->
                                    store.logManualWorkout(title, dateIso, dur, sets, cal, muscles, category)
                                    if (appState.preferences.healthConnectWriteEnabled) {
                                        val parsed = runCatching { LocalDate.parse(dateIso) }.getOrElse { LocalDate.now() }
                                        val hcSummary = CompletedWorkoutLog(
                                            id = "hc_manual_${UUID.randomUUID()}",
                                            dateIso = parsed.toString(),
                                            dayBadge = parsed.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US).uppercase(),
                                            title = title,
                                            durationMinutes = dur,
                                            setsCompleted = sets,
                                            calories = cal,
                                            muscles = muscles,
                                            category = category,
                                        )
                                        coroutineScope.launch(Dispatchers.IO) {
                                            healthConnectManager.writeWorkout(hcSummary)
                                        }
                                    }
                                },
                                onDeleteLog = store::deleteWorkoutLog,
                            )

                            ZyqonDestination.Stats -> StatsScreen(
                                appState = appState,
                                darkTheme = darkTheme,
                                onBack = pop,
                                onToggleDarkTheme = store::toggleDarkMode,
                                onOpenWeeklyHistory = { push(ZyqonDestination.WeeklyHistory) },
                                onOpenMuscleTargets = { push(ZyqonDestination.MuscleTargets) },
                                onOpenSteps = { push(ZyqonDestination.StepsTracking) },
                            )

                            ZyqonDestination.Profile -> ProfileScreen(
                                appState = appState,
                                onBack = pop,
                                onOpenSettings = {
                                    if (previousNavLayer?.destination == ZyqonDestination.Settings) {
                                        pop()
                                    } else {
                                        push(ZyqonDestination.Settings)
                                    }
                                },
                                onUpdateUserName = store::updateUserName,
                                onSelectAthleteGender = store::setAthleteGender,
                                onUpdateBodyWeightKg = updateBodyWeightWithHc,
                                onUpdateHeightCm = store::updateHeightCm,
                                onUpdateTargetWeightKg = store::updateTargetWeightKg,
                                onUpdateBirthdayIso = store::updateBirthdayIso,
                                onSelectTrainingFocus = store::setTrainingFocus,
                                onSelectTrainingPhase = store::setTrainingPhase,
                                onSelectExperienceLevel = store::setExperienceLevel,
                                onSelectMartialArts = store::setSelectedMartialArts,
                                onUpdateEquipmentProfile = store::setEquipmentProfile,
                                onSelectGoalPace = store::setGoalPace,
                                onToggleTrainingDayFueling = store::setTrainingDayFueling,
                                onUpdatePriorityMuscles = store::setPriorityMuscles,
                                onRecalculateSmartTargets = { store.recalculateSmartTargets() },
                                onApplySmartNutritionGoals = { cal, p, c, f ->
                                    store.updateNutritionGoals(cal, p, c, f)
                                },
                                onSelectWeeklyGoal = store::setWeeklyGoal,
                                onLogBodyMeasurements = { waist, chest, arms, thighs, hips ->
                                    store.logBodyMeasurements(waist, chest, arms, thighs, hips)
                                },
                            )

                            ZyqonDestination.MuscleTargets -> MuscleTargetsScreen(
                                targets = appState.muscleTargets,
                                onBack = pop,
                                onAdjustTarget = store::updateMuscleTargetGoal,
                                priorityMuscles = appState.preferences.priorityMuscles,
                                experienceLevel = appState.experienceLevel,
                                onUpdatePriorityMuscles = store::setPriorityMuscles,
                            )

                            ZyqonDestination.SleepTracking -> SleepTrackingScreen(
                                sleep = appState.sleep,
                                firstDayOfWeek = appState.preferences.weekStartDay.dayOfWeek,
                                onBack = pop,
                                onLogSleep = { dur, score, bedtime, wake ->
                                    store.logSleep(dur, score, bedtime, wake)
                                },
                                onUpdateTarget = store::updateSleepTarget,
                            )

                            ZyqonDestination.FoodTracking -> FoodTrackingScreen(
                                food = appState.food,
                                todayDailyFueling = remember(appState) {
                                    com.aeswox.zqon.data.computeDailyFuelingTargets(appState)
                                },
                                onBack = pop,
                                onAddFoodForMeal = { meal, dateIso ->
                                    push(ZyqonDestination.AddFood(meal, dateIso))
                                },
                                onUpdateEntry = store::updateFoodEntry,
                                onCopyYesterday = { src, tgt ->
                                    val copied = store.copyFoodFromDate(src, tgt)
                                    if (appState.preferences.healthConnectWriteEnabled && copied.isNotEmpty()) {
                                        coroutineScope.launch(Dispatchers.IO) {
                                            copied.forEach { healthConnectManager.writeFood(it) }
                                        }
                                    }
                                },
                                onRemoveEntry = { entryId ->
                                    store.removeFoodEntry(entryId)
                                    if (appState.preferences.healthConnectWriteEnabled) {
                                        coroutineScope.launch(Dispatchers.IO) {
                                            healthConnectManager.deleteFoodByClientId(entryId)
                                        }
                                    }
                                },
                                onRestoreEntry = store::restoreFoodEntry,
                                onUpdateNutritionGoals = store::updateNutritionGoals,
                                onSaveMealCombo = { name, mealType, items ->
                                    store.saveMealCombo(name, mealType, items)
                                },
                                onLogSavedMealCombo = { combo, mealType, dateIso ->
                                    logSavedMealWithHc(combo.id, mealType, dateIso)
                                },
                                onDeleteSavedMealCombo = store::deleteSavedMealCombo,
                            )

                            is ZyqonDestination.AddFood -> {
                                val recentFoodNames = remember(appState.food.entries) {
                                    appState.food.entries.map { it.name }.distinct().take(20)
                                }
                                val frequentMealFoodNames = remember(appState.food.entries, destination.mealType) {
                                    val mealEntries = appState.food.entries.filter { it.mealType == destination.mealType }
                                    val counts = mealEntries.groupingBy { it.name }.eachCount()
                                    val recencyIndex = buildMap<String, Int> {
                                        mealEntries.forEachIndexed { idx, entry ->
                                            if (entry.name !in this) put(entry.name, idx)
                                        }
                                    }
                                    counts.keys
                                        .sortedWith(
                                            compareByDescending<String> { counts[it] ?: 0 }
                                                .thenBy { recencyIndex[it] ?: Int.MAX_VALUE },
                                        )
                                        .take(15)
                                }
                                val dayCalories = appState.food.caloriesOnDate(destination.dateIso)
                                val dayProteinG = appState.food.proteinOnDate(destination.dateIso)
                                fun logFoodEntry(
                                    item: FoodCatalogItem,
                                    servings: Double,
                                    gramsLogged: Int?,
                                ): com.aeswox.zqon.data.LoggedFoodEntry {
                                    val logged = store.logFood(
                                        mealType = destination.mealType,
                                        item = item,
                                        servings = servings,
                                        dateIso = destination.dateIso,
                                        gramsLogged = gramsLogged,
                                    )
                                    if (appState.preferences.healthConnectWriteEnabled) {
                                        coroutineScope.launch(Dispatchers.IO) {
                                            healthConnectManager.writeFood(logged)
                                        }
                                    }
                                    return logged
                                }
                                val dayCalorieGoal = if (destination.dateIso == appState.currentDateIso) {
                                    com.aeswox.zqon.data.computeDailyFuelingTargets(appState).calorieGoal
                                } else {
                                    appState.food.calorieGoal
                                }
                                AddFoodScreen(
                                    mealType = destination.mealType,
                                    catalog = appState.food.catalog,
                                    recentFoodNames = recentFoodNames,
                                    frequentMealFoodNames = frequentMealFoodNames,
                                    todayCalories = dayCalories,
                                    calorieGoal = dayCalorieGoal,
                                    todayProteinG = dayProteinG,
                                    proteinGoalG = appState.food.proteinGoalG,
                                    targetDateIso = destination.dateIso,
                                    currentDateIso = appState.currentDateIso,
                                    existingLoggedEntries = appState.food.entries,
                                    onClose = pop,
                                    onQuickLogFood = { item, servings, gramsLogged ->
                                        logFoodEntry(item, servings, gramsLogged)
                                    },
                                    onUpdateLoggedFood = store::updateFoodEntry,
                                    onRemoveLoggedFood = { entryId ->
                                        store.removeFoodEntry(entryId)
                                        if (appState.preferences.healthConnectWriteEnabled) {
                                            coroutineScope.launch(Dispatchers.IO) {
                                                healthConnectManager.deleteFoodByClientId(entryId)
                                            }
                                        }
                                    },
                                    savedMeals = appState.food.savedMeals,
                                    onSaveMealCombo = { name, mealType, items ->
                                        store.saveMealCombo(name, mealType, items)
                                    },
                                    onLogSavedMealCombo = { combo ->
                                        logSavedMealWithHc(combo.id, destination.mealType, destination.dateIso)
                                    },
                                    onConfirmFood = { item, servings, gramsLogged ->
                                        logFoodEntry(item, servings, gramsLogged)
                                        pop()
                                    },
                                )
                            }

                            ZyqonDestination.WaterIntake -> WaterIntakeScreen(
                                hydration = appState.hydration,
                                useMetricUnits = appState.preferences.useMetricUnits,
                                sweatBonusMl = com.aeswox.zqon.data.computeSweatHydrationBonusMl(appState),
                                onBack = pop,
                                onAddWater = addWaterWithHc,
                                onRemoveEntry = store::removeWaterEntry,
                                onRestoreEntry = store::restoreWaterEntry,
                                onUpdateHydrationGoal = store::updateHydrationGoal,
                            )

                            ZyqonDestination.StepsTracking -> StepsTrackingScreen(
                                steps = appState.steps,
                                heightCm = appState.heightCm,
                                bodyWeightKg = appState.bodyWeightKg,
                                useMetricUnits = appState.preferences.useMetricUnits,
                                firstDayOfWeek = appState.preferences.weekStartDay.dayOfWeek,
                                hasHardwareSensor = stepCounterManager.hasHardwareSensor,
                                hasActivityPermission = hasActivityPermission,
                                healthSyncEnabled = appState.preferences.healthSync,
                                onBack = pop,
                                onRequestActivityPermission = requestActivityPermissionOrSettings,
                                onEnableHealthSync = {
                                    store.updatePreferences { it.copy(healthSync = true) }
                                    if (stepCounterManager.hasHardwareSensor && !stepCounterManager.hasPermission()) {
                                        requestActivityPermissionOrSettings()
                                    }
                                },
                                onAddManualSteps = { delta -> store.addManualSteps(delta) },
                                onSetManualSteps = { totalManual -> store.setManualSteps(totalManual) },
                                onUpdateGoal = store::updateStepsGoal,
                            )

                            ZyqonDestination.Meditation -> MeditationScreen(
                                meditation = appState.meditation,
                                audioCuesEnabled = appState.preferences.intervalAudioCues,
                                keepScreenAwake = appState.preferences.keepScreenAwake,
                                hapticFeedback = appState.preferences.hapticFeedback,
                                onBack = pop,
                                onSelectDuration = { mins -> store.updateMeditationSelection(durationMinutes = mins) },
                                onSelectFocus = { focus -> store.updateMeditationSelection(focus = focus) },
                                onCompleteSession = store::completeMeditationSession,
                            )

                            ZyqonDestination.Settings -> SettingsScreen(
                                appState = appState,
                                onBack = pop,
                                onOpenProfile = {
                                    if (previousNavLayer?.destination == ZyqonDestination.Profile) {
                                        pop()
                                    } else {
                                        push(ZyqonDestination.Profile)
                                    }
                                },
                                onSelectBodyVisualStyle = store::setBodyVisualStyle,
                                onToggleMetricUnits = store::toggleMetricUnits,
                                onSelectDefaultRest = store::setDefaultRestSeconds,
                                onToggleRestTimerSound = { enabled ->
                                    store.updatePreferences { it.copy(restTimerSound = enabled) }
                                },
                                onToggleIntervalAudio = { enabled ->
                                    store.updatePreferences { it.copy(intervalAudioCues = enabled) }
                                },
                                onToggleHapticFeedback = store::setHapticFeedback,
                                onToggleKeepScreenAwake = store::setKeepScreenAwake,
                                onToggleAutoStartRest = store::setAutoStartRestTimer,
                                onSelectWeightStepKg = store::setWeightStepKg,
                                onSelectWeekStartDay = store::setWeekStartDay,
                                onToggleHealthSync = { enabled ->
                                    store.updatePreferences { it.copy(healthSync = enabled) }
                                    if (enabled && stepCounterManager.hasHardwareSensor && !stepCounterManager.hasPermission()) {
                                        requestActivityPermissionOrSettings()
                                    }
                                },
                                healthConnectAvailability = hcAvailability,
                                healthConnectGrantedCount = hcGrantedPermissions.size,
                                healthConnectTotalCount = healthConnectManager.allPermissions.size,
                                isHealthConnectSyncing = isHcSyncing,
                                onConnectHealthConnect = {
                                    when (hcAvailability) {
                                        HealthConnectAvailability.Available -> {
                                            healthConnectPermissionLauncher.launch(healthConnectManager.allPermissions)
                                        }
                                        HealthConnectAvailability.UpdateRequired -> {
                                            healthConnectManager.openHealthConnectSettings(context)
                                        }
                                        HealthConnectAvailability.Unavailable -> {
                                            settingsStatusBanner = "Health Connect is unavailable on this device"
                                        }
                                    }
                                },
                                onSyncHealthConnectNow = { syncHealthConnectNow(showFeedback = true) },
                                onOpenHealthConnectSettings = { healthConnectManager.openHealthConnectSettings(context) },
                                onToggleHealthConnectRead = store::setHealthConnectReadEnabled,
                                onToggleHealthConnectWrite = store::setHealthConnectWriteEnabled,
                                onToggleDarkMode = store::setDarkMode,
                                onSelectThemeMode = store::setThemeMode,
                                onToggleReduceMotion = store::setReduceMotion,
                                onToggleWorkoutReminders = { enabled ->
                                    if (enabled) ensureNotificationPermissionIfNeeded()
                                    store.updatePreferences { it.copy(workoutReminders = enabled) }
                                },
                                onToggleWeeklySummary = { enabled ->
                                    if (enabled) ensureNotificationPermissionIfNeeded()
                                    store.updatePreferences { it.copy(weeklySummaryNotifications = enabled) }
                                },
                                onToggleMealReminders = { enabled ->
                                    if (enabled) ensureNotificationPermissionIfNeeded()
                                    store.setMealReminders(enabled)
                                },
                                onToggleHydrationReminders = { enabled ->
                                    if (enabled) ensureNotificationPermissionIfNeeded()
                                    store.setHydrationReminders(enabled)
                                },
                                onSelectHydrationIntervalHours = store::setHydrationIntervalHours,
                                hasStepSensor = stepCounterManager.hasHardwareSensor,
                                onSelectReminderTime = store::setReminderTime,
                                statusBannerMessage = settingsStatusBanner,
                                onDismissStatusBanner = { settingsStatusBanner = null },
                                onExportBackupJson = {
                                    exportBackupLauncher.launch("zqon_backup_${LocalDate.now()}.json")
                                },
                                onRestoreBackupJson = {
                                    restoreBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                onExportWorkoutsCsv = {
                                    exportWorkoutsCsvLauncher.launch("zqon_workouts_${LocalDate.now()}.csv")
                                },
                                onExportNutritionCsv = {
                                    exportNutritionCsvLauncher.launch("zqon_nutrition_${LocalDate.now()}.csv")
                                },
                                onReplayOnboarding = {
                                    replayingOnboarding = true
                                },
                                onCheckForUpdates = if (BuildConfig.ENABLE_SELF_UPDATE) {
                                    {
                                        updateDownloadState = UpdateDownloadState.Idle
                                        updateResult = UpdateResult.Checking
                                        coroutineScope.launch {
                                            updateResult = updateManager.checkForUpdates()
                                        }
                                    }
                                } else {
                                    null
                                },
                                onResetLocalData = {
                                    store.resetAllData()
                                    popToHome()
                                },
                            )
                        }
                            }
                    }
                }
            }
                                }

            AnimatedVisibility(
                visible = activeSubscreen == null && !useNavRail,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(2f),
                enter = ZyqonMotion.floatingChromeEnter(reducedMotion = reducedMotion),
                exit = ZyqonMotion.floatingChromeExit(reducedMotion = reducedMotion),
            ) {
                ZyqonFloatingNavBar(
                    currentTab = currentTab,
                    onTabSelected = { currentTab = it },
                    hazeState = hazeState,
                )
            }

            AnimatedVisibility(
                visible = activeSubscreen == null && useNavRail,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = com.aeswox.frostedjelly.core.theme.FrostedSpacing.md)
                    .zIndex(2f),
                enter = ZyqonMotion.floatingRailEnter(reducedMotion = reducedMotion),
                exit = ZyqonMotion.floatingRailExit(reducedMotion = reducedMotion),
            ) {
                ZyqonFloatingNavRail(
                    currentTab = currentTab,
                    onTabSelected = { currentTab = it },
                    hazeState = hazeState,
                )
            }

            if (showActivityRationaleDialog) {
                AlertDialog(
                    onDismissRequest = { showActivityRationaleDialog = false },
                    title = { Text("Physical Activity Access") },
                    text = {
                        Text(
                            "zqon uses your device's built-in step counter to track daily steps. Your step data stays on your device unless you enable Health Connect sync.",
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showActivityRationaleDialog = false
                                requestedActivityOnce = true
                                activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                            },
                        ) {
                            Text("Allow Access")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showActivityRationaleDialog = false }) {
                            Text("Not now")
                        }
                    },
                )
            }

            FrostedOverflowMenuHost(
                controller = overflowMenuController,
                hazeState = hazeState,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(4f),
            )

            if (BuildConfig.ENABLE_SELF_UPDATE) {
                lastUpdateResult?.let { result ->
                    ZyqonUpdaterOverlay(
                        isVisible = updateResult != null,
                        updateResult = result,
                        downloadState = updateDownloadState,
                        onDismiss = { updateResult = null },
                        onUpdateClick = { available ->
                            updateDownloadState = UpdateDownloadState.Downloading(0f)
                            updateManager.downloadAndInstall(
                                url = available.downloadUrl,
                                version = available.version,
                                onProgress = { progress ->
                                    updateDownloadState = UpdateDownloadState.Downloading(progress)
                                },
                                onComplete = {
                                    updateDownloadState = UpdateDownloadState.ReadyToInstall
                                },
                                onError = { message ->
                                    updateDownloadState = UpdateDownloadState.Failed(message)
                                },
                            )
                        },
                        onInstallClick = {
                            updateManager.installDownloadedUpdate()
                        },
                        modifier = Modifier.zIndex(5f),
                    )
                }
            }
                        }
                    }
                }
                }
            }
        }
    }
}
