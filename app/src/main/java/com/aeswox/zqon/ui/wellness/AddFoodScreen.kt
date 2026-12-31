package com.aeswox.zqon.ui.wellness

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.zIndex
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.motion.FrostedToastContainer
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics
import com.aeswox.frostedjelly.core.motion.rememberFrostedReducedMotion
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.FoodBrowseFilter
import com.aeswox.zqon.data.FoodCatalogItem
import com.aeswox.zqon.data.LoggedFoodEntry
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.OpenFoodFactsClient
import com.aeswox.zqon.data.SavedMealCombo
import com.aeswox.zqon.data.SavedMealItem
import com.aeswox.zqon.data.ZyqonFoodSearch
import com.aeswox.zqon.data.formatCommaNumber
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonBarSegment
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
import com.aeswox.zqon.ui.components.ZyqonSaveMealComboSheetContent
import com.aeswox.zqon.ui.components.ZyqonSearchField
import com.aeswox.zqon.ui.components.ZyqonSectionEyebrow
import com.aeswox.zqon.ui.components.ZyqonSegmentedBar
import com.aeswox.zqon.ui.components.ZyqonSegmentedToggle
import com.aeswox.zqon.ui.components.ZyqonSheetContainer
import com.aeswox.zqon.ui.components.ZyqonStepperRow
import com.aeswox.zqon.ui.components.ZyqonSubscreenHeader
import com.aeswox.zqon.ui.motion.ZyqonMotion
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private data class SessionAddedFood(
    val entryId: String,
    val item: FoodCatalogItem,
    val servings: Double,
    val gramsLogged: Int?,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
)

private sealed interface AddFoodSheet {
    data class ConfigureFood(val item: FoodCatalogItem) : AddFoodSheet
    data class EditSessionFood(val entry: SessionAddedFood) : AddFoodSheet
    data class ReviewOnlineFood(val item: FoodCatalogItem, val sourceLabel: String) : AddFoodSheet
    data object ManualBarcode : AddFoodSheet
    data object CustomFood : AddFoodSheet
    data object SaveSessionAsCombo : AddFoodSheet
}

private val ServingsPresets = listOf(0.5, 1.0, 1.5, 2.0)
private val GramsPresets = listOf(50, 100, 150, 200)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFoodScreen(
    mealType: MealType,
    catalog: List<FoodCatalogItem>,
    onClose: () -> Unit,
    onConfirmFood: (FoodCatalogItem, Double, Int?) -> Unit,
    modifier: Modifier = Modifier,
    recentFoodNames: List<String> = emptyList(),
    frequentMealFoodNames: List<String> = emptyList(),
    todayCalories: Int = 0,
    calorieGoal: Int = 0,
    todayProteinG: Int = 0,
    proteinGoalG: Int = 0,
    onQuickLogFood: ((FoodCatalogItem, Double, Int?) -> LoggedFoodEntry?)? = null,
    onUpdateLoggedFood: ((
        entryId: String,
        mealType: MealType,
        servings: Double,
        gramsLogged: Int?,
        calories: Int,
        proteinG: Int,
        carbsG: Int,
        fatG: Int,
    ) -> Unit)? = null,
    onRemoveLoggedFood: ((entryId: String) -> Unit)? = null,
    savedMeals: List<SavedMealCombo> = emptyList(),
    onSaveMealCombo: ((name: String, mealType: MealType, items: List<SavedMealItem>) -> Unit)? = null,
    onLogSavedMealCombo: ((SavedMealCombo) -> List<LoggedFoodEntry>)? = null,
    targetDateIso: String = "",
    currentDateIso: String = "",
    existingLoggedEntries: List<LoggedFoodEntry> = emptyList(),
) {
    val isTargetToday = targetDateIso.isEmpty() || currentDateIso.isEmpty() || targetDateIso == currentDateIso
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val haptics = rememberFrostedHaptics()
    val reducedMotion = rememberFrostedReducedMotion()
    val foodListHazeState = remember { HazeState() }
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf(FoodBrowseFilter.MealSuggested) }
    var sheetStack by remember { mutableStateOf<List<AddFoodSheet>>(emptyList()) }
    val activeSheet = sheetStack.lastOrNull()
    fun openRootSheet(sheet: AddFoodSheet) {
        sheetStack = listOf(sheet)
    }
    fun pushSheet(sheet: AddFoodSheet) {
        sheetStack = sheetStack + sheet
    }
    fun popSheet() {
        sheetStack = sheetStack.dropLast(1)
    }
    fun closeSheets() {
        sheetStack = emptyList()
    }

    var sessionEntryIds by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var sessionItems by remember {
        mutableStateOf<List<SessionAddedFood>>(emptyList())
    }
    LaunchedEffect(sessionEntryIds, existingLoggedEntries, catalog) {
        if (sessionItems.isEmpty() && sessionEntryIds.isNotEmpty() && existingLoggedEntries.isNotEmpty()) {
            val byId = existingLoggedEntries.associateBy { it.id }
            val rehydrated = sessionEntryIds.mapNotNull { id ->
                val e = byId[id] ?: return@mapNotNull null
                val catalogMatch = catalog.firstOrNull { it.name.equals(e.name, ignoreCase = true) }
                val safeServings = e.servings.coerceAtLeast(0.05)
                val perServingGrams = catalogMatch?.servingGrams
                    ?: e.gramsLogged?.let { (it / safeServings).roundToInt().coerceAtLeast(1) }
                    ?: 100
                SessionAddedFood(
                    entryId = e.id,
                    item = catalogMatch ?: FoodCatalogItem(
                        id = "restored_${e.id}",
                        name = e.name,
                        servingLabel = e.servingLabel,
                        servingGrams = perServingGrams,
                        caloriesPerServing = (e.calories / safeServings).roundToInt().coerceAtLeast(0),
                        proteinG = (e.proteinG / safeServings).roundToInt().coerceAtLeast(0),
                        carbsG = (e.carbsG / safeServings).roundToInt().coerceAtLeast(0),
                        fatG = (e.fatG / safeServings).roundToInt().coerceAtLeast(0),
                    ),
                    servings = e.servings,
                    gramsLogged = e.gramsLogged,
                    calories = e.calories,
                    proteinG = e.proteinG,
                    carbsG = e.carbsG,
                    fatG = e.fatG,
                )
            }
            if (rehydrated.isNotEmpty()) {
                sessionItems = rehydrated
            }
        }
    }
    var isSessionExpanded by remember { mutableStateOf(false) }
    val sessionCountByFoodId = remember(sessionItems) {
        sessionItems.groupingBy { it.item.id }.eachCount()
    }
    val expandProgress = remember { Animatable(0f) }
    var isDraggingSessionBar by remember { mutableStateOf(false) }
    var pendingReleaseVelocity by remember { mutableFloatStateOf(0f) }
    val barAddPulse = remember { Animatable(1f) }
    var barPulseNonce by remember { mutableIntStateOf(0) }
    val sessionAddedCount = sessionItems.size
    val sessionAddedKcal = sessionItems.sumOf { it.calories }
    val sessionAddedProtein = sessionItems.sumOf { it.proteinG }
    val sessionAddedCarbs = sessionItems.sumOf { it.carbsG }
    val sessionAddedFat = sessionItems.sumOf { it.fatG }
    var toastTitle by remember { mutableStateOf("") }
    var toastSubtitle by remember { mutableStateOf("") }
    var showToast by remember { mutableStateOf(false) }
    var toastNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(isSessionExpanded, isDraggingSessionBar, reducedMotion) {
        if (isDraggingSessionBar) return@LaunchedEffect
        val target = if (isSessionExpanded) 1f else 0f
        val initialVel = pendingReleaseVelocity
        pendingReleaseVelocity = 0f
        if (reducedMotion) {
            expandProgress.snapTo(target)
        } else if (isSessionExpanded) {
            expandProgress.animateTo(
                targetValue = 1f,
                initialVelocity = initialVel,
                animationSpec = spring(
                    dampingRatio = 0.60f,
                    stiffness = 300f,
                ),
            )
        } else {
            expandProgress.animateTo(
                targetValue = 0f,
                initialVelocity = initialVel,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = 360f,
                ),
            )
        }
    }

    LaunchedEffect(barPulseNonce, reducedMotion) {
        if (barPulseNonce == 0 || reducedMotion) {
            barAddPulse.snapTo(1f)
            return@LaunchedEffect
        }
        barAddPulse.animateTo(1.035f, tween(90, easing = FastOutSlowInEasing))
        barAddPulse.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.55f, stiffness = 450f),
        )
    }

    LaunchedEffect(sessionItems.isEmpty()) {
        if (sessionItems.isEmpty() && isSessionExpanded) {
            isSessionExpanded = false
        }
    }

    BackHandler(enabled = isSessionExpanded && activeSheet == null) {
        isSessionExpanded = false
    }

    LaunchedEffect(showToast, toastNonce) {
        if (showToast) {
            delay(1800L)
            showToast = false
        }
    }

    fun quickLogWithFeedback(item: FoodCatalogItem, servings: Double = 1.0, gramsLogged: Int? = null) {
        val factor = if (gramsLogged != null) {
            gramsLogged.toDouble() / item.servingGrams.coerceAtLeast(1)
        } else {
            servings
        }
        val kcal = (item.caloriesPerServing * factor).roundToInt()
        val protein = (item.proteinG * factor).roundToInt()
        val carbs = (item.carbsG * factor).roundToInt()
        val fat = (item.fatG * factor).roundToInt()
        haptics.perform(FrostedHapticType.Confirm)
        val callback = onQuickLogFood
        if (callback != null) {
            val logged = callback(item, factor, gramsLogged)
            val entryId = logged?.id ?: "session_${UUID.randomUUID()}"
            sessionEntryIds = sessionEntryIds + entryId
            sessionItems = sessionItems + SessionAddedFood(
                entryId = entryId,
                item = item,
                servings = factor,
                gramsLogged = gramsLogged,
                calories = logged?.calories ?: kcal,
                proteinG = logged?.proteinG ?: protein,
                carbsG = logged?.carbsG ?: carbs,
                fatG = logged?.fatG ?: fat,
            )
            barPulseNonce += 1
            if (!isSessionExpanded) {
                toastTitle = "Added ${item.name}"
                toastSubtitle = "+${logged?.calories ?: kcal} kcal to ${mealType.label}"
                showToast = true
                toastNonce += 1
            }
        } else {
            onConfirmFood(item, factor, gramsLogged)
        }
    }

    fun updateSessionFood(entryId: String, newServings: Double, newGramsLogged: Int?) {
        val existing = sessionItems.firstOrNull { it.entryId == entryId } ?: return
        val factor = if (newGramsLogged != null) {
            newGramsLogged.toDouble() / existing.item.servingGrams.coerceAtLeast(1)
        } else {
            newServings.coerceAtLeast(0.05)
        }
        val kcal = (existing.item.caloriesPerServing * factor).roundToInt()
        val protein = (existing.item.proteinG * factor).roundToInt()
        val carbs = (existing.item.carbsG * factor).roundToInt()
        val fat = (existing.item.fatG * factor).roundToInt()
        sessionItems = sessionItems.map { entry ->
            if (entry.entryId == entryId) {
                entry.copy(
                    servings = factor,
                    gramsLogged = newGramsLogged,
                    calories = kcal,
                    proteinG = protein,
                    carbsG = carbs,
                    fatG = fat,
                )
            } else {
                entry
            }
        }
        onUpdateLoggedFood?.invoke(entryId, mealType, factor, newGramsLogged, kcal, protein, carbs, fat)
    }

    fun removeSessionFood(entryId: String) {
        haptics.perform(FrostedHapticType.StepperTick)
        val remaining = sessionItems.filterNot { it.entryId == entryId }
        sessionEntryIds = sessionEntryIds.filterNot { it == entryId }
        sessionItems = remaining
        if (remaining.isEmpty()) {
            isSessionExpanded = false
        }
        onRemoveLoggedFood?.invoke(entryId)
    }

    fun logSavedMealWithFeedback(combo: SavedMealCombo) {
        val logged = onLogSavedMealCombo?.invoke(combo).orEmpty()
        if (logged.isEmpty()) return
        val mapped = logged.map { e ->
            val catalogMatch = catalog.firstOrNull { it.name.equals(e.name, ignoreCase = true) }
            val safeServings = e.servings.coerceAtLeast(0.05)
            val perServingGrams = catalogMatch?.servingGrams
                ?: e.gramsLogged?.let { (it / safeServings).roundToInt().coerceAtLeast(1) }
                ?: 100
            SessionAddedFood(
                entryId = e.id,
                item = catalogMatch ?: FoodCatalogItem(
                    id = "combo_item_${e.id}",
                    name = e.name,
                    servingLabel = e.servingLabel,
                    servingGrams = perServingGrams,
                    caloriesPerServing = (e.calories / safeServings).roundToInt().coerceAtLeast(0),
                    proteinG = (e.proteinG / safeServings).roundToInt().coerceAtLeast(0),
                    carbsG = (e.carbsG / safeServings).roundToInt().coerceAtLeast(0),
                    fatG = (e.fatG / safeServings).roundToInt().coerceAtLeast(0),
                ),
                servings = e.servings,
                gramsLogged = e.gramsLogged,
                calories = e.calories,
                proteinG = e.proteinG,
                carbsG = e.carbsG,
                fatG = e.fatG,
            )
        }
        haptics.perform(FrostedHapticType.Confirm)
        sessionEntryIds = sessionEntryIds + mapped.map { it.entryId }
        sessionItems = sessionItems + mapped
        barPulseNonce += 1
        if (!isSessionExpanded) {
            toastTitle = "Added ${combo.name}"
            toastSubtitle = "+${formatCommaNumber(combo.totalCalories)} kcal to ${mealType.label}"
            showToast = true
            toastNonce += 1
        }
    }

    val sortedSavedMeals = remember(savedMeals, mealType) {
        savedMeals.sortedByDescending { it.defaultMealType == mealType }
    }

    var isOnlineSearching by remember { mutableStateOf(false) }
    var onlineError by remember { mutableStateOf<String?>(null) }
    var onlineResults by remember { mutableStateOf<List<FoodCatalogItem>?>(null) }
    var lastOnlineQuery by remember { mutableStateOf("") }
    var barcodeStatusMessage by remember { mutableStateOf<String?>(null) }
    var isBarcodeLookingUp by remember { mutableStateOf(false) }

    fun lookupBarcodeCode(rawCode: String) {
        val clean = rawCode.filter { it.isDigit() }
        if (clean.length < 6) {
            barcodeStatusMessage = "Enter a valid barcode (at least 6 digits)."
            return
        }
        isBarcodeLookingUp = true
        barcodeStatusMessage = "Looking up barcode $clean..."
        coroutineScope.launch {
            val res = OpenFoodFactsClient.lookupBarcode(clean)
            isBarcodeLookingUp = false
            res.onSuccess { item ->
                if (item != null) {
                    barcodeStatusMessage = null
                    pushSheet(AddFoodSheet.ReviewOnlineFood(item, "Barcode $clean"))
                } else {
                    barcodeStatusMessage = "Barcode $clean not found in Open Food Facts. You can add it as a custom food."
                }
            }.onFailure {
                barcodeStatusMessage = "Couldn't reach Open Food Facts. Check connection or add a custom food."
            }
        }
    }

    fun launchBarcodeScan() {
        focusManager.clearFocus()
        keyboardController?.hide()
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E,
            )
            .enableAutoZoom()
            .build()
        runCatching {
            GmsBarcodeScanning.getClient(context, options)
                .startScan()
                .addOnSuccessListener { barcode ->
                    val raw = barcode.rawValue
                    if (!raw.isNullOrBlank()) {
                        lookupBarcodeCode(raw)
                    } else {
                        openRootSheet(AddFoodSheet.ManualBarcode)
                    }
                }
                .addOnCanceledListener {
                    // User dismissed scanner; keep screen intact
                }
                .addOnFailureListener {
                    openRootSheet(AddFoodSheet.ManualBarcode)
                }
        }.onFailure {
            openRootSheet(AddFoodSheet.ManualBarcode)
        }
    }

    fun runOnlineSearch() {
        val q = searchQuery.trim()
        if (q.length < 2 || isOnlineSearching) return
        focusManager.clearFocus()
        keyboardController?.hide()
        isOnlineSearching = true
        onlineError = null
        lastOnlineQuery = q
        coroutineScope.launch {
            val res = OpenFoodFactsClient.searchPackagedFoods(q)
            isOnlineSearching = false
            res.onSuccess { hits ->
                onlineResults = hits
            }.onFailure {
                onlineError = "Couldn't reach Open Food Facts. Check your connection and try again."
                onlineResults = null
            }
        }
    }

    val foodIndex = remember(catalog) { ZyqonFoodSearch.buildIndex(catalog) }
    val allSearchMatches = remember(foodIndex, searchQuery, mealType, recentFoodNames, frequentMealFoodNames) {
        ZyqonFoodSearch.search(
            index = foodIndex,
            query = searchQuery,
            mealType = mealType,
            recentFoodNames = recentFoodNames,
            frequentMealFoodNames = frequentMealFoodNames,
        )
    }

    val recentKeySet = remember(recentFoodNames, frequentMealFoodNames) {
        (frequentMealFoodNames + recentFoodNames)
            .map { ZyqonFoodSearch.canonicalKey(it) }
            .filter { it.isNotEmpty() }
            .toSet()
    }

    val isSearching = searchQuery.isNotBlank()
    val recentSectionItems = remember(allSearchMatches, recentKeySet, isSearching, selectedFilter) {
        if (!isSearching && selectedFilter == FoodBrowseFilter.MealSuggested && recentKeySet.isNotEmpty()) {
            allSearchMatches
                .filter { ZyqonFoodSearch.canonicalKey(it.name) in recentKeySet }
                .take(4)
        } else {
            emptyList()
        }
    }
    val recentSectionIds = remember(recentSectionItems) {
        recentSectionItems.mapTo(HashSet()) { it.id }
    }

    val filteredCatalog = remember(allSearchMatches, isSearching, selectedFilter, mealType, recentKeySet, recentSectionIds) {
        if (isSearching) {
            allSearchMatches
        } else {
            when (selectedFilter) {
                FoodBrowseFilter.MealSuggested -> allSearchMatches.filter { item ->
                    item.id !in recentSectionIds &&
                        (mealType in item.suggestedMeals || ZyqonFoodSearch.isCuratedStaple(item))
                }
                FoodBrowseFilter.Recent -> allSearchMatches.filter { item ->
                    ZyqonFoodSearch.canonicalKey(item.name) in recentKeySet
                }
                FoodBrowseFilter.HighProtein -> allSearchMatches.filter { ZyqonFoodSearch.isHighProtein(it) }
                FoodBrowseFilter.Indian -> allSearchMatches.filter { ZyqonFoodSearch.isIndianFood(it) }
                FoodBrowseFilter.All -> allSearchMatches
            }
        }
    }

    val listState = rememberLazyListState()
    var lastScrollKey by rememberSaveable { mutableStateOf("${searchQuery}_${selectedFilter.name}") }
    val scrollKey = "${searchQuery}_${selectedFilter.name}"
    LaunchedEffect(scrollKey) {
        if (lastScrollKey != scrollKey) {
            lastScrollKey = scrollKey
            listState.scrollToItem(0)
        }
        if (searchQuery.trim() != lastOnlineQuery) {
            onlineResults = null
            onlineError = null
        }
    }

    val sessionBarClearance = if (sessionAddedCount > 0) 80.dp else 0.dp
    val mainSectionTitle = when {
        isSearching -> "Matches"
        selectedFilter == FoodBrowseFilter.MealSuggested -> "${mealType.label} staples"
        selectedFilter == FoodBrowseFilter.Recent -> "Recently logged"
        selectedFilter == FoodBrowseFilter.HighProtein -> "High protein"
        selectedFilter == FoodBrowseFilter.Indian -> "Indian foods"
        else -> "All foods"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("add_food_screen"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(state = foodListHazeState)
                .background(MaterialTheme.colorScheme.background),
        ) {
            ZyqonAmbientGlow(modifier = Modifier.align(Alignment.TopCenter))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
            // Pinned top controls: header, search, and quick browse filters
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = FrostedSpacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonSubscreenHeader(
                        eyebrow = "Nutrition",
                        title = "Add to ${mealType.label}",
                        useCloseIcon = true,
                        backContentDescription = "Close add food",
                        onBack = onClose,
                        trailing = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ZyqonCircleIconButton(
                                    icon = ZyqonIcons.BarcodeScanner,
                                    contentDescription = "Scan food barcode",
                                    onClick = { launchBarcodeScan() },
                                    modifier = Modifier.testTag("scan_barcode_button"),
                                )
                                ZyqonCircleIconButton(
                                    icon = ZyqonIcons.Add,
                                    contentDescription = "Create custom food",
                                    onClick = {
                                        focusManager.clearFocus()
                                        keyboardController?.hide()
                                        openRootSheet(AddFoodSheet.CustomFood)
                                    },
                                    modifier = Modifier.testTag("custom_food_button"),
                                )
                            }
                        },
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = ZyqonContentMaxWidth)
                        .padding(horizontal = FrostedSpacing.pageGutter),
                ) {
                    ZyqonSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search ${formatCommaNumber(catalog.size)} foods",
                        modifier = Modifier.testTag("add_food_search"),
                    )
                }

                if (!isSearching) {
                    LazyRow(
                        modifier = Modifier
                            .physicsBounceOverscroll(isHorizontal = true)
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .testTag("add_food_filter_chips"),
                        contentPadding = PaddingValues(horizontal = FrostedSpacing.pageGutter),
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                    ) {
                        items(FoodBrowseFilter.entries, key = { it.name }) { filter ->
                            val chipLabel = if (filter == FoodBrowseFilter.MealSuggested) {
                                "For ${mealType.label}"
                            } else {
                                filter.label
                            }
                            ZyqonFilterChip(
                                label = chipLabel,
                                selected = filter == selectedFilter,
                                onClick = { selectedFilter = filter },
                                modifier = Modifier.testTag("add_food_filter_${filter.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(FrostedSpacing.xs))

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .physicsBounceOverscroll()
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(
                    top = FrostedSpacing.xxs,
                    bottom = FrostedSpacing.xl + sessionBarClearance + navBottom,
                ),
            ) {
                if (barcodeStatusMessage != null) {
                    item(key = "add_food_barcode_status") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(
                                    start = FrostedSpacing.pageGutter,
                                    end = FrostedSpacing.pageGutter,
                                    bottom = FrostedSpacing.md,
                                ),
                        ) {
                            FrostedQuietCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                    Text(
                                        text = barcodeStatusMessage.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (!isBarcodeLookingUp) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                            ZyqonCompactActionPill(
                                                label = "Type Barcode",
                                                icon = ZyqonIcons.BarcodeScanner,
                                                onClick = {
                                                    barcodeStatusMessage = null
                                                    openRootSheet(AddFoodSheet.ManualBarcode)
                                                },
                                            )
                                            ZyqonCompactActionPill(
                                                label = "Add Custom",
                                                icon = ZyqonIcons.Add,
                                                onClick = {
                                                    barcodeStatusMessage = null
                                                    openRootSheet(AddFoodSheet.CustomFood)
                                                },
                                            )
                                            ZyqonCompactActionPill(
                                                label = "Dismiss",
                                                icon = ZyqonIcons.Close,
                                                onClick = { barcodeStatusMessage = null },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (searchQuery.trim().length >= 2 && filteredCatalog.isNotEmpty()) {
                    item(key = "add_food_online_search_action") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(
                                    start = FrostedSpacing.pageGutter,
                                    end = FrostedSpacing.pageGutter,
                                    bottom = FrostedSpacing.md,
                                ),
                        ) {
                            FrostedQuietCard(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = FrostedSpacing.md, vertical = FrostedSpacing.sm),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isOnlineSearching) "Searching Open Food Facts..." else "Packaged Foods Online",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (onlineError != null) {
                                            Text(
                                                text = onlineError.orEmpty(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.error,
                                            )
                                        }
                                    }
                                    if (!isOnlineSearching) {
                                        ZyqonCompactActionPill(
                                            label = if (onlineError != null) "Retry" else "Search Online",
                                            icon = ZyqonIcons.Search,
                                            onClick = { runOnlineSearch() },
                                            modifier = Modifier.testTag("search_online_foods_button"),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                val currentOnline = onlineResults
                if (currentOnline != null) {
                    item(key = "add_food_online_header") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(
                                    start = FrostedSpacing.pageGutter,
                                    end = FrostedSpacing.pageGutter,
                                    bottom = FrostedSpacing.xs,
                                ),
                        ) {
                            ZyqonSectionEyebrow(text = "Online Results")
                        }
                    }
                    if (currentOnline.isEmpty()) {
                        item(key = "add_food_online_empty") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(
                                        start = FrostedSpacing.pageGutter,
                                        end = FrostedSpacing.pageGutter,
                                        bottom = FrostedSpacing.md,
                                    ),
                            ) {
                                FrostedQuietCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "No matching packaged foods found online for \"$lastOnlineQuery\".",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(currentOnline, key = { _, it -> "online_${it.id}" }) { index, item ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = ZyqonContentMaxWidth)
                                    .padding(
                                        start = FrostedSpacing.pageGutter,
                                        end = FrostedSpacing.pageGutter,
                                        bottom = if (index == currentOnline.lastIndex) FrostedSpacing.md else 0.dp,
                                    ),
                            ) {
                                FoodCatalogGroupedRow(
                                    item = item,
                                    isFirst = index == 0,
                                    isLast = index == currentOnline.lastIndex,
                                    onRowClick = {
                                        focusManager.clearFocus()
                                        keyboardController?.hide()
                                        openRootSheet(AddFoodSheet.ReviewOnlineFood(item, "Open Food Facts"))
                                    },
                                    onQuickAdd = null,
                                    modifier = Modifier.testTag("pick_online_${item.id}"),
                                )
                            }
                        }
                    }
                }

                if (!isSearching && sortedSavedMeals.isNotEmpty() && onLogSavedMealCombo != null) {
                    item(key = "add_food_saved_meals_header") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(
                                    start = FrostedSpacing.pageGutter,
                                    end = FrostedSpacing.pageGutter,
                                    bottom = FrostedSpacing.xs,
                                ),
                        ) {
                            ZyqonSectionEyebrow(text = "Saved Meals")
                        }
                    }
                    itemsIndexed(sortedSavedMeals, key = { _, it -> "saved_meal_${it.id}" }) { index, combo ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(
                                    start = FrostedSpacing.pageGutter,
                                    end = FrostedSpacing.pageGutter,
                                    bottom = if (index == sortedSavedMeals.lastIndex) FrostedSpacing.md else 0.dp,
                                ),
                        ) {
                            SavedMealComboGroupedRow(
                                combo = combo,
                                isFirst = index == 0,
                                isLast = index == sortedSavedMeals.lastIndex,
                                onLog = { logSavedMealWithFeedback(combo) },
                                modifier = Modifier.testTag("pick_saved_meal_${combo.id}"),
                            )
                        }
                    }
                }

                if (recentSectionItems.isNotEmpty()) {
                    item(key = "add_food_recent_header") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(
                                    start = FrostedSpacing.pageGutter,
                                    end = FrostedSpacing.pageGutter,
                                    bottom = FrostedSpacing.xs,
                                ),
                        ) {
                            ZyqonSectionEyebrow(text = "Recently logged")
                        }
                    }
                    itemsIndexed(recentSectionItems, key = { _, it -> "recent_${it.id}" }) { index, item ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(
                                    start = FrostedSpacing.pageGutter,
                                    end = FrostedSpacing.pageGutter,
                                    bottom = if (index == recentSectionItems.lastIndex) FrostedSpacing.md else 0.dp,
                                ),
                        ) {
                            FoodCatalogGroupedRow(
                                item = item,
                                isFirst = index == 0,
                                isLast = index == recentSectionItems.lastIndex,
                                addedCount = sessionCountByFoodId[item.id] ?: 0,
                                reducedMotion = reducedMotion,
                                onRowClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    openRootSheet(AddFoodSheet.ConfigureFood(item))
                                },
                                onQuickAdd = { quickLogWithFeedback(item) },
                                modifier = Modifier.testTag("pick_recent_food_${item.id}"),
                            )
                        }
                    }
                }

                item(key = "add_food_catalog_header") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = ZyqonContentMaxWidth)
                            .padding(
                                start = FrostedSpacing.pageGutter,
                                end = FrostedSpacing.pageGutter,
                                bottom = FrostedSpacing.xs,
                            ),
                    ) {
                        ZyqonSectionEyebrow(text = mainSectionTitle)
                    }
                }

                if (filteredCatalog.isEmpty()) {
                    item(key = "add_food_empty_search") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(horizontal = FrostedSpacing.pageGutter),
                        ) {
                            FrostedQuietCard(modifier = Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                                    Text(
                                        text = when {
                                            selectedFilter == FoodBrowseFilter.Recent && !isSearching ->
                                                "Foods you log will appear here for quick access."
                                            isSearching ->
                                                "No offline matches for \"${searchQuery.trim()}\"."
                                            else ->
                                                "No matching foods in this filter."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs)) {
                                        if (searchQuery.trim().length >= 2 && !isOnlineSearching) {
                                            ZyqonCompactActionPill(
                                                label = "Search Online",
                                                icon = ZyqonIcons.Search,
                                                onClick = { runOnlineSearch() },
                                                modifier = Modifier.testTag("empty_search_online_button"),
                                            )
                                        }
                                        ZyqonCompactActionPill(
                                            label = "Custom Food",
                                            icon = ZyqonIcons.Add,
                                            onClick = {
                                                focusManager.clearFocus()
                                                keyboardController?.hide()
                                                openRootSheet(AddFoodSheet.CustomFood)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(filteredCatalog, key = { _, it -> it.id }) { index, item ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = ZyqonContentMaxWidth)
                                .padding(horizontal = FrostedSpacing.pageGutter),
                        ) {
                            FoodCatalogGroupedRow(
                                item = item,
                                isFirst = index == 0,
                                isLast = index == filteredCatalog.lastIndex,
                                addedCount = sessionCountByFoodId[item.id] ?: 0,
                                reducedMotion = reducedMotion,
                                onRowClick = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    openRootSheet(AddFoodSheet.ConfigureFood(item))
                                },
                                onQuickAdd = { quickLogWithFeedback(item) },
                                modifier = Modifier.testTag("pick_food_${item.id}"),
                            )
                        }
                    }
                }
            }
        }
        }

        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.05f
        val scrimProgress = expandProgress.value.coerceIn(0f, 1f)
        if (scrimProgress > 0.005f && sessionAddedCount > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1f)
                    .graphicsLayer { alpha = scrimProgress }
                    .background(Color.Black.copy(alpha = if (isDark) 0.26f else 0.08f))
                    .let { base ->
                        if (isSessionExpanded) {
                            base.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { isSessionExpanded = false },
                            )
                        } else {
                            base
                        }
                    }
                    .testTag("add_food_session_scrim"),
            )
        }

        val toastShape = RoundedCornerShape(FrostedRadius.medium)
        FrostedToastContainer(
            isOpen = showToast,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(3f)
                .fillMaxWidth()
                .widthIn(max = ZyqonContentMaxWidth)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = if (sessionAddedCount > 0) {
                        84.dp + navBottom
                    } else {
                        FrostedSpacing.md + navBottom
                    },
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = toastShape,
                        ambientColor = Color.Black.copy(alpha = 0.10f),
                        spotColor = Color.Black.copy(alpha = 0.16f),
                    )
                    .clip(toastShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, toastShape)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        shape = toastShape,
                    )
                    .padding(horizontal = FrostedSpacing.md, vertical = FrostedSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ZyqonIcons.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = toastTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = toastSubtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = sessionAddedCount > 0,
            enter = if (reducedMotion) {
                fadeIn(tween(1))
            } else {
                slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ) + fadeIn(tween(200))
            },
            exit = if (reducedMotion) {
                fadeOut(tween(1))
            } else {
                slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200)) + fadeOut(tween(160))
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(2f)
                .fillMaxWidth()
                .widthIn(max = ZyqonContentMaxWidth)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = FrostedSpacing.md + navBottom,
                ),
        ) {
            ExpandableSessionFoodBar(
                mealLabel = mealType.label,
                items = sessionItems,
                totalKcal = sessionAddedKcal,
                totalProtein = sessionAddedProtein,
                totalCarbs = sessionAddedCarbs,
                totalFat = sessionAddedFat,
                expanded = isSessionExpanded,
                hazeState = foodListHazeState,
                expandProgress = expandProgress.value,
                addPulseScale = barAddPulse.value,
                reducedMotion = reducedMotion,
                onToggleExpanded = {
                    haptics.perform(FrostedHapticType.Selection)
                    showToast = false
                    isSessionExpanded = !isSessionExpanded
                },
                onDragStart = {
                    isDraggingSessionBar = true
                    pendingReleaseVelocity = 0f
                    coroutineScope.launch { expandProgress.stop() }
                },
                onDragDelta = { deltaFraction ->
                    coroutineScope.launch {
                        val cur = expandProgress.value
                        val next = if (reducedMotion) {
                            (cur + deltaFraction).coerceIn(0f, 1f)
                        } else if (cur >= 1f && deltaFraction > 0f) {
                            val resistance = (1f - (cur - 1f) / 0.25f).coerceIn(0.15f, 1f)
                            (cur + deltaFraction * resistance).coerceAtMost(1.22f)
                        } else if (cur <= 0f && deltaFraction < 0f) {
                            val resistance = (1f - (-cur) / 0.10f).coerceIn(0.15f, 1f)
                            (cur + deltaFraction * resistance).coerceAtLeast(-0.08f)
                        } else {
                            (cur + deltaFraction).coerceIn(-0.08f, 1.22f)
                        }
                        expandProgress.snapTo(next)
                    }
                },
                onDragEnd = { velocityY, measuredHeightPx ->
                    pendingReleaseVelocity = (-velocityY / measuredHeightPx.coerceAtLeast(1f)).coerceIn(-8f, 8f)
                    isDraggingSessionBar = false
                    val target = when {
                        velocityY < -450f -> true
                        velocityY > 450f -> false
                        else -> expandProgress.value >= (if (isSessionExpanded) 0.70f else 0.25f)
                    }
                    if (target != isSessionExpanded) {
                        haptics.perform(FrostedHapticType.Selection)
                        if (target) showToast = false
                        isSessionExpanded = target
                    }
                },
                onQuickStepFood = { entry, deltaSign ->
                    haptics.perform(FrostedHapticType.StepperTick)
                    if (entry.gramsLogged != null) {
                        val nextGrams = (entry.gramsLogged + deltaSign * 25).coerceIn(25, 2000)
                        if (nextGrams != entry.gramsLogged) {
                            updateSessionFood(
                                entryId = entry.entryId,
                                newServings = nextGrams.toDouble() / entry.item.servingGrams.coerceAtLeast(1),
                                newGramsLogged = nextGrams,
                            )
                        }
                    } else {
                        val nextServings = (((entry.servings + deltaSign * 0.5) * 2.0).roundToInt() / 2.0)
                            .coerceIn(0.5, 20.0)
                        if (kotlin.math.abs(nextServings - entry.servings) > 0.01) {
                            updateSessionFood(
                                entryId = entry.entryId,
                                newServings = nextServings,
                                newGramsLogged = null,
                            )
                        }
                    }
                },
                onEditFood = { entry ->
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    openRootSheet(AddFoodSheet.EditSessionFood(entry))
                },
                onRemoveFood = { entry ->
                    removeSessionFood(entry.entryId)
                },
                onSaveAsCombo = if (onSaveMealCombo != null && sessionItems.isNotEmpty()) {
                    {
                        isSessionExpanded = false
                        openRootSheet(AddFoodSheet.SaveSessionAsCombo)
                    }
                } else {
                    null
                },
                onDone = onClose,
            )
        }
    }

    FrostedModalSheet(
        currentSheet = activeSheet,
        onDismissRequest = ::closeSheets,
        onBackPress = if (sheetStack.size > 1) ::popSheet else null,
    ) { sheet ->
        when (sheet) {
            is AddFoodSheet.ConfigureFood -> {
                FoodPortionConfigSheetContent(
                    item = sheet.item,
                    initialServings = 1.0,
                    initialGrams = sheet.item.servingGrams.coerceAtLeast(10),
                    initialUseGramsMode = false,
                    primaryActionText = "Add to ${mealType.label}",
                    primaryActionTestTag = "add_food_confirm_button",
                    todayCalories = todayCalories,
                    calorieGoal = calorieGoal,
                    todayProteinG = todayProteinG,
                    proteinGoalG = proteinGoalG,
                    isTargetToday = isTargetToday,
                    onConfirm = { effectiveFactor, gramsLogged ->
                        closeSheets()
                        if (sessionAddedCount > 0 && onQuickLogFood != null) {
                            quickLogWithFeedback(
                                item = sheet.item,
                                servings = effectiveFactor,
                                gramsLogged = gramsLogged,
                            )
                        } else {
                            onConfirmFood(sheet.item, effectiveFactor, gramsLogged)
                        }
                    },
                )
            }

            is AddFoodSheet.EditSessionFood -> {
                val entry = sheet.entry
                val adjustedTodayCal = (todayCalories - entry.calories).coerceAtLeast(0)
                val adjustedTodayProtein = (todayProteinG - entry.proteinG).coerceAtLeast(0)
                FoodPortionConfigSheetContent(
                    item = entry.item,
                    initialServings = entry.servings,
                    initialGrams = entry.gramsLogged ?: (entry.item.servingGrams * entry.servings).roundToInt().coerceAtLeast(10),
                    initialUseGramsMode = entry.gramsLogged != null,
                    primaryActionText = "Save changes",
                    primaryActionTestTag = "edit_session_food_save_button",
                    todayCalories = adjustedTodayCal,
                    calorieGoal = calorieGoal,
                    todayProteinG = adjustedTodayProtein,
                    proteinGoalG = proteinGoalG,
                    isTargetToday = isTargetToday,
                    onConfirm = { effectiveFactor, gramsLogged ->
                        updateSessionFood(
                            entryId = entry.entryId,
                            newServings = effectiveFactor,
                            newGramsLogged = gramsLogged,
                        )
                        closeSheets()
                    },
                )
            }

            is AddFoodSheet.ReviewOnlineFood -> {
                val item = sheet.item
                var editedName by remember(item.id) { mutableStateOf(item.name) }
                var editedServingLabel by remember(item.id) { mutableStateOf(item.servingLabel) }
                var editedServingGrams by remember(item.id) { mutableIntStateOf(item.servingGrams.coerceIn(1, 1000)) }
                var editedProtein by remember(item.id) { mutableIntStateOf(item.proteinG.coerceIn(0, 200)) }
                var editedCarbs by remember(item.id) { mutableIntStateOf(item.carbsG.coerceIn(0, 300)) }
                var editedFat by remember(item.id) { mutableIntStateOf(item.fatG.coerceIn(0, 150)) }
                var editedCalories by remember(item.id) { mutableIntStateOf(item.caloriesPerServing.coerceIn(0, 2500)) }

                ZyqonSheetContainer(
                    title = "Verify Packaged Food",
                    subtitle = "From ${sheet.sourceLabel} · Edit any label value before saving offline",
                    primaryActionText = "Save & Add",
                    primaryActionTestTag = "save_online_food_button",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        val saved = FoodCatalogItem(
                            id = item.id,
                            name = editedName.trim().ifEmpty { item.name },
                            servingLabel = editedServingLabel.trim().ifEmpty { "$editedServingGrams g" },
                            servingGrams = editedServingGrams.coerceAtLeast(1),
                            caloriesPerServing = editedCalories.coerceAtLeast(0),
                            proteinG = editedProtein.coerceAtLeast(0),
                            carbsG = editedCarbs.coerceAtLeast(0),
                            fatG = editedFat.coerceAtLeast(0),
                            suggestedMeals = listOf(mealType),
                        )
                        closeSheets()
                        if (sessionAddedCount > 0 && onQuickLogFood != null) {
                            quickLogWithFeedback(saved, 1.0, null)
                        } else {
                            onConfirmFood(saved, 1.0, null)
                        }
                    },
                ) {
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        singleLine = true,
                        placeholder = { Text("Product name") },
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = editedServingLabel,
                        onValueChange = { editedServingLabel = it },
                        singleLine = true,
                        placeholder = { Text("Serving label") },
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ZyqonStepperRow(
                        label = "Serving Weight",
                        valueText = "$editedServingGrams g",
                        canDecrement = editedServingGrams > 5,
                        canIncrement = editedServingGrams < 1000,
                        onDecrement = { editedServingGrams = (editedServingGrams - 10).coerceAtLeast(5) },
                        onIncrement = { editedServingGrams = (editedServingGrams + 10).coerceAtMost(1000) },
                        directInputText = editedServingGrams.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { g -> editedServingGrams = g.coerceIn(1, 1000) } },
                    )
                    ZyqonStepperRow(
                        label = "Calories",
                        valueText = "$editedCalories kcal",
                        canDecrement = editedCalories > 0,
                        canIncrement = editedCalories < 2500,
                        onDecrement = { editedCalories = (editedCalories - 10).coerceAtLeast(0) },
                        onIncrement = { editedCalories = (editedCalories + 10).coerceAtMost(2500) },
                        directInputText = editedCalories.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { k -> editedCalories = k.coerceIn(0, 2500) } },
                    )
                    ZyqonStepperRow(
                        label = "Protein",
                        valueText = "${editedProtein}g",
                        canDecrement = editedProtein > 0,
                        canIncrement = editedProtein < 200,
                        onDecrement = { editedProtein = (editedProtein - 1).coerceAtLeast(0) },
                        onIncrement = { editedProtein = (editedProtein + 1).coerceAtMost(200) },
                        directInputText = editedProtein.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { p -> editedProtein = p.coerceIn(0, 200) } },
                    )
                    ZyqonStepperRow(
                        label = "Carbs",
                        valueText = "${editedCarbs}g",
                        canDecrement = editedCarbs > 0,
                        canIncrement = editedCarbs < 300,
                        onDecrement = { editedCarbs = (editedCarbs - 1).coerceAtLeast(0) },
                        onIncrement = { editedCarbs = (editedCarbs + 1).coerceAtMost(300) },
                        directInputText = editedCarbs.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { c -> editedCarbs = c.coerceIn(0, 300) } },
                    )
                    ZyqonStepperRow(
                        label = "Fat",
                        valueText = "${editedFat}g",
                        canDecrement = editedFat > 0,
                        canIncrement = editedFat < 150,
                        onDecrement = { editedFat = (editedFat - 1).coerceAtLeast(0) },
                        onIncrement = { editedFat = (editedFat + 1).coerceAtMost(150) },
                        directInputText = editedFat.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { f -> editedFat = f.coerceIn(0, 150) } },
                    )
                }
            }

            AddFoodSheet.ManualBarcode -> {
                var barcodeDraft by remember { mutableStateOf("") }
                ZyqonSheetContainer(
                    title = "Enter Barcode",
                    subtitle = "Type or paste the EAN/UPC digits on the package",
                    primaryActionText = "Look Up Product",
                    primaryActionTestTag = "lookup_barcode_confirm_button",
                    onPrimaryAction = {
                        val code = barcodeDraft
                        closeSheets()
                        lookupBarcodeCode(code)
                    },
                ) {
                    OutlinedTextField(
                        value = barcodeDraft,
                        onValueChange = { next -> barcodeDraft = next.filter { it.isDigit() }.take(18) },
                        singleLine = true,
                        placeholder = { Text("e.g. 8901262260374") },
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            AddFoodSheet.CustomFood -> {
                var customName by remember { mutableStateOf("") }
                var customServingLabel by remember { mutableStateOf("1 serving") }
                var customServingGrams by remember { mutableIntStateOf(100) }
                var customProtein by remember { mutableIntStateOf(20) }
                var customCarbs by remember { mutableIntStateOf(25) }
                var customFat by remember { mutableIntStateOf(8) }
                var manualKcalOverride by remember { mutableStateOf<Int?>(null) }

                val autoKcal = (customProtein * 4) + (customCarbs * 4) + (customFat * 9)
                val effectiveKcal = manualKcalOverride ?: autoKcal

                ZyqonSheetContainer(
                    title = "Custom Food",
                    subtitle = "Auto-calculates kcal from macros (4P + 4C + 9F)",
                    primaryActionText = "Log Custom Food",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        val safeName = customName.trim().ifEmpty { "Custom Meal" }
                        val safeLabel = customServingLabel.trim().ifEmpty { "1 serving" }
                        val custom = FoodCatalogItem(
                            id = "custom_${UUID.randomUUID()}",
                            name = safeName,
                            servingLabel = safeLabel,
                            servingGrams = customServingGrams.coerceAtLeast(1),
                            caloriesPerServing = effectiveKcal.coerceAtLeast(0),
                            proteinG = customProtein.coerceAtLeast(0),
                            carbsG = customCarbs.coerceAtLeast(0),
                            fatG = customFat.coerceAtLeast(0),
                            suggestedMeals = listOf(mealType),
                        )
                        closeSheets()
                        if (sessionAddedCount > 0 && onQuickLogFood != null) {
                            quickLogWithFeedback(custom, 1.0, null)
                        } else {
                            onConfirmFood(custom, 1.0, null)
                        }
                    },
                ) {
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        singleLine = true,
                        placeholder = { Text("Food name (e.g. Berry Smoothie)") },
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = customServingLabel,
                        onValueChange = { customServingLabel = it },
                        singleLine = true,
                        placeholder = { Text("Serving label (e.g. 1 bowl)") },
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.65f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ZyqonStepperRow(
                        label = "Serving Weight",
                        subtitle = "Used when scaling by grams",
                        valueText = "$customServingGrams g",
                        canDecrement = customServingGrams > 5,
                        canIncrement = customServingGrams < 1000,
                        onDecrement = { customServingGrams = (customServingGrams - 10).coerceAtLeast(5) },
                        onIncrement = { customServingGrams = (customServingGrams + 10).coerceAtMost(1000) },
                        directInputText = customServingGrams.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { g -> customServingGrams = g.coerceIn(1, 1000) } },
                    )
                    ZyqonStepperRow(
                        label = "Protein",
                        valueText = "${customProtein}g",
                        canDecrement = customProtein > 0,
                        canIncrement = customProtein < 200,
                        onDecrement = { customProtein = (customProtein - 5).coerceAtLeast(0) },
                        onIncrement = { customProtein = (customProtein + 5).coerceAtMost(200) },
                        directInputText = customProtein.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { p -> customProtein = p.coerceIn(0, 200) } },
                    )
                    ZyqonStepperRow(
                        label = "Carbs",
                        valueText = "${customCarbs}g",
                        canDecrement = customCarbs > 0,
                        canIncrement = customCarbs < 300,
                        onDecrement = { customCarbs = (customCarbs - 5).coerceAtLeast(0) },
                        onIncrement = { customCarbs = (customCarbs + 5).coerceAtMost(300) },
                        directInputText = customCarbs.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { c -> customCarbs = c.coerceIn(0, 300) } },
                    )
                    ZyqonStepperRow(
                        label = "Fat",
                        valueText = "${customFat}g",
                        canDecrement = customFat > 0,
                        canIncrement = customFat < 150,
                        onDecrement = { customFat = (customFat - 2).coerceAtLeast(0) },
                        onIncrement = { customFat = (customFat + 2).coerceAtMost(150) },
                        directInputText = customFat.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { f -> customFat = f.coerceIn(0, 150) } },
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (manualKcalOverride == null) "Auto calories from macros" else "Manual calories override",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (manualKcalOverride != null) {
                            ZyqonCompactActionPill(
                                label = "Use Auto ($autoKcal)",
                                icon = ZyqonIcons.Check,
                                onClick = { manualKcalOverride = null },
                            )
                        }
                    }
                    ZyqonStepperRow(
                        label = "Calories",
                        subtitle = "Supports 0 kcal drinks",
                        valueText = "$effectiveKcal kcal",
                        canDecrement = effectiveKcal > 0,
                        canIncrement = effectiveKcal < 2500,
                        onDecrement = { manualKcalOverride = (effectiveKcal - 25).coerceAtLeast(0) },
                        onIncrement = { manualKcalOverride = (effectiveKcal + 25).coerceAtMost(2500) },
                        directInputText = effectiveKcal.toString(),
                        onDirectInput = { it.toIntOrNull()?.let { k -> manualKcalOverride = k.coerceIn(0, 2500) } },
                    )
                }
            }

            AddFoodSheet.SaveSessionAsCombo -> {
                val comboItems = sessionItems.map { entry ->
                    SavedMealItem(
                        name = entry.item.name,
                        servings = entry.servings,
                        servingLabel = entry.item.servingLabel,
                        gramsLogged = entry.gramsLogged,
                        calories = entry.calories,
                        proteinG = entry.proteinG,
                        carbsG = entry.carbsG,
                        fatG = entry.fatG,
                    )
                }
                val defaultComboName = if (sessionItems.size == 1) {
                    sessionItems.first().item.name
                } else {
                    "My ${mealType.label}"
                }
                ZyqonSaveMealComboSheetContent(
                    defaultName = defaultComboName,
                    defaultMealType = mealType,
                    items = comboItems,
                    onSave = { comboName, comboMealType ->
                        onSaveMealCombo?.invoke(comboName, comboMealType, comboItems)
                        closeSheets()
                        toastTitle = "Saved $comboName"
                        toastSubtitle = "Ready for 1-tap logging"
                        showToast = true
                        toastNonce += 1
                    },
                )
            }
        }
    }
}

@Composable
private fun SavedMealComboGroupedRow(
    combo: SavedMealCombo,
    isFirst: Boolean,
    isLast: Boolean,
    onLog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(
        topStart = if (isFirst) FrostedRadius.large else 0.dp,
        topEnd = if (isFirst) FrostedRadius.large else 0.dp,
        bottomStart = if (isLast) FrostedRadius.large else 0.dp,
        bottomEnd = if (isLast) FrostedRadius.large else 0.dp,
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .jellyClick(
                    scaleDownTo = ZyqonMotion.PressScaleCard,
                    role = Role.Button,
                    haptic = FrostedHapticType.Confirm,
                    onClick = onLog,
                )
                .padding(
                    start = FrostedSpacing.lg,
                    end = FrostedSpacing.xs,
                    top = FrostedSpacing.sm,
                    bottom = FrostedSpacing.sm,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = combo.name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${combo.items.size} item${if (combo.items.size == 1) "" else "s"} · ${combo.totalProteinG}P · ${combo.totalCarbsG}C · ${combo.totalFatG}F",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCommaNumber(combo.totalCalories),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "kcal",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Box(
                modifier = Modifier
                    .size(FrostedSize.minimumTouchTarget)
                    .clip(CircleShape)
                    .semantics { contentDescription = "Log ${combo.name}" },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ZyqonIcons.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
        if (!isLast) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                modifier = Modifier.padding(horizontal = FrostedSpacing.lg),
            )
        }
    }
}

@Composable
private fun FoodCatalogGroupedRow(
    item: FoodCatalogItem,
    isFirst: Boolean,
    isLast: Boolean,
    onRowClick: () -> Unit,
    onQuickAdd: (() -> Unit)?,
    modifier: Modifier = Modifier,
    addedCount: Int = 0,
    reducedMotion: Boolean = false,
) {
    val shape = RoundedCornerShape(
        topStart = if (isFirst) FrostedRadius.large else 0.dp,
        topEnd = if (isFirst) FrostedRadius.large else 0.dp,
        bottomStart = if (isLast) FrostedRadius.large else 0.dp,
        bottomEnd = if (isLast) FrostedRadius.large else 0.dp,
    )
    val servingSummary = remember(item.servingLabel, item.servingGrams) {
        ZyqonFoodSearch.formatServingSummary(item.servingLabel, item.servingGrams)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .jellyClick(
                    scaleDownTo = ZyqonMotion.PressScaleCard,
                    role = Role.Button,
                    onClick = onRowClick,
                )
                .padding(
                    start = FrostedSpacing.lg,
                    end = if (onQuickAdd != null) FrostedSpacing.xs else FrostedSpacing.lg,
                    top = FrostedSpacing.sm,
                    bottom = FrostedSpacing.sm,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$servingSummary · ${item.proteinG}P · ${item.carbsG}C · ${item.fatG}F",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCommaNumber(item.caloriesPerServing),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "kcal",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (onQuickAdd != null) {
                var justAddedNonce by remember(item.id) { mutableIntStateOf(0) }
                var showAddedCheck by remember(item.id) { mutableStateOf(false) }
                val buttonScale = remember(item.id) { Animatable(1f) }

                LaunchedEffect(justAddedNonce, reducedMotion) {
                    if (justAddedNonce == 0) return@LaunchedEffect
                    showAddedCheck = true
                    if (!reducedMotion) {
                        buttonScale.snapTo(0.82f)
                        buttonScale.animateTo(1.18f, tween(110, easing = FastOutSlowInEasing))
                        buttonScale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.52f, stiffness = 520f),
                        )
                    } else {
                        buttonScale.snapTo(1f)
                    }
                    delay(850L)
                    showAddedCheck = false
                }

                val circleBg by animateColorAsState(
                    targetValue = when {
                        showAddedCheck -> MaterialTheme.colorScheme.primary
                        addedCount > 0 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    },
                    animationSpec = if (reducedMotion) snap() else tween(180),
                    label = "quickAddCircleBg",
                )
                val iconTint by animateColorAsState(
                    targetValue = when {
                        showAddedCheck -> MaterialTheme.colorScheme.onPrimary
                        addedCount > 0 -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    animationSpec = if (reducedMotion) snap() else tween(180),
                    label = "quickAddIconTint",
                )

                Box(
                    modifier = Modifier
                        .size(FrostedSize.minimumTouchTarget)
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleCircle,
                            role = Role.Button,
                            haptic = FrostedHapticType.None,
                            onClick = {
                                justAddedNonce += 1
                                onQuickAdd()
                            },
                        )
                        .semantics {
                            contentDescription = if (addedCount > 0) {
                                "Quick add another serving of ${item.name} ($addedCount added)"
                            } else {
                                "Quick add 1 serving of ${item.name}"
                            }
                        }
                        .testTag("quick_add_food_${item.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .graphicsLayer {
                                val s = buttonScale.value
                                scaleX = s
                                scaleY = s
                            }
                            .clip(CircleShape)
                            .background(circleBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        AnimatedContent(
                            targetState = showAddedCheck,
                            transitionSpec = {
                                if (reducedMotion) {
                                    fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                                } else {
                                    (fadeIn(tween(140)) + scaleIn(initialScale = 0.5f, animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f))) togetherWith
                                        (fadeOut(tween(100)) + scaleOut(targetScale = 0.5f))
                                }
                            },
                            label = "quickAddIconMorph",
                        ) { checked ->
                            Icon(
                                imageVector = if (checked) ZyqonIcons.Check else ZyqonIcons.Add,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    if (addedCount > 0 && !showAddedCheck) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 4.dp, end = 4.dp)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (addedCount > 9) "9+" else "$addedCount",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        if (!isLast) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
                modifier = Modifier.padding(horizontal = FrostedSpacing.lg),
            )
        }
    }
}

private fun formatServingsCompact(value: Double): String =
    if (value % 1.0 == 0.0) {
        "${value.toInt()}"
    } else {
        "%.2f".format(value).trimEnd('0').trimEnd('.')
    }

@Composable
private fun MacroMiniReadout(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
        if (detail != null) {
            Text(
                text = detail,
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FoodPortionConfigSheetContent(
    item: FoodCatalogItem,
    initialServings: Double,
    initialGrams: Int,
    initialUseGramsMode: Boolean,
    primaryActionText: String,
    primaryActionTestTag: String,
    todayCalories: Int,
    calorieGoal: Int,
    todayProteinG: Int,
    proteinGoalG: Int,
    onConfirm: (effectiveFactor: Double, gramsLogged: Int?) -> Unit,
    isTargetToday: Boolean = true,
) {
    var useGramsMode by remember(item.id, initialUseGramsMode) { mutableStateOf(initialUseGramsMode) }
    var servings by remember(item.id, initialServings) { mutableDoubleStateOf(initialServings.coerceIn(0.25, 20.0)) }
    var grams by remember(item.id, initialGrams) { mutableIntStateOf(initialGrams.coerceIn(5, 2000)) }

    val effectiveFactor = if (useGramsMode) {
        grams.toDouble() / item.servingGrams.coerceAtLeast(1)
    } else {
        servings
    }
    val computedKcal = (item.caloriesPerServing * effectiveFactor).roundToInt()
    val computedProtein = (item.proteinG * effectiveFactor).roundToInt()
    val computedCarbs = (item.carbsG * effectiveFactor).roundToInt()
    val computedFat = (item.fatG * effectiveFactor).roundToInt()
    val totalGrams = if (useGramsMode) grams else (item.servingGrams * servings).roundToInt()
    val servingSummary = ZyqonFoodSearch.formatServingSummary(item.servingLabel, item.servingGrams)
    val remainingAfter = calorieGoal - (todayCalories + computedKcal)
    val macroEnergyTotal = (computedProtein * 4f) + (computedCarbs * 4f) + (computedFat * 9f)
    val macroSegments = remember(computedProtein, computedCarbs, computedFat) {
        listOf(
            ZyqonBarSegment("Protein", computedProtein * 4f, 0.92f),
            ZyqonBarSegment("Carbs", computedCarbs * 4f, 0.56f),
            ZyqonBarSegment("Fat", computedFat * 9f, 0.28f),
        ).filter { it.weight > 0f }
    }

    ZyqonSheetContainer(
        title = item.name,
        subtitle = servingSummary,
        primaryActionText = primaryActionText,
        primaryActionTestTag = primaryActionTestTag,
        primaryActionHaptic = FrostedHapticType.Confirm,
        onPrimaryAction = {
            onConfirm(effectiveFactor, if (useGramsMode) grams else null)
        },
    ) {
        ZyqonSegmentedToggle(
            options = listOf("Servings", "Grams (g)"),
            selectedIndex = if (useGramsMode) 1 else 0,
            onSelected = { idx -> useGramsMode = idx == 1 },
            compact = true,
            modifier = Modifier.testTag("add_food_portion_mode_toggle"),
        )

        LazyRow(
            modifier = Modifier
                .physicsBounceOverscroll(isHorizontal = true)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
        ) {
            if (useGramsMode) {
                items(GramsPresets, key = { "g_$it" }) { presetG ->
                    ZyqonFilterChip(
                        label = "${presetG}g",
                        selected = grams == presetG,
                        onClick = { grams = presetG },
                        modifier = Modifier.testTag("add_food_preset_${presetG}g"),
                    )
                }
            } else {
                items(ServingsPresets, key = { "s_$it" }) { presetS ->
                    val label = if (presetS % 1.0 == 0.0) {
                        "${presetS.toInt()}×"
                    } else {
                        "${"%.1f".format(presetS)}×"
                    }
                    ZyqonFilterChip(
                        label = label,
                        selected = kotlin.math.abs(servings - presetS) < 0.01,
                        onClick = { servings = presetS },
                        modifier = Modifier.testTag("add_food_preset_${label}"),
                    )
                }
            }
        }

        if (useGramsMode) {
            val equivServings = grams.toDouble() / item.servingGrams.coerceAtLeast(1)
            ZyqonStepperRow(
                label = "Weight",
                subtitle = "${formatServingsCompact(equivServings)} servings",
                valueText = "$grams g",
                canDecrement = grams > 5,
                canIncrement = grams < 2000,
                onDecrement = { grams = (grams - 10).coerceAtLeast(5) },
                onIncrement = { grams = (grams + 10).coerceAtMost(2000) },
                directInputText = grams.toString(),
                onDirectInput = { text ->
                    text.toIntOrNull()?.let { parsed ->
                        grams = parsed.coerceIn(5, 2000)
                    }
                },
            )
        } else {
            ZyqonStepperRow(
                label = "Servings",
                subtitle = "$totalGrams g total",
                valueText = formatServingsCompact(servings),
                canDecrement = servings > 0.25,
                canIncrement = servings < 20.0,
                onDecrement = { servings = (servings - 0.5).coerceAtLeast(0.25) },
                onIncrement = { servings = (servings + 0.5).coerceAtMost(20.0) },
                directInputText = formatServingsCompact(servings),
                allowDecimal = true,
                onDirectInput = { text ->
                    text.toDoubleOrNull()?.let { parsed ->
                        servings = parsed.coerceIn(0.25, 20.0)
                    }
                },
            )
        }

        FrostedQuietCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(FrostedSpacing.md),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(FrostedSpacing.sm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xxs),
                    ) {
                        FrostedNumberPopInText(
                            value = formatCommaNumber(computedKcal),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "kcal",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 3.dp),
                        )
                    }
                    if (calorieGoal > 0) {
                        Text(
                            text = if (remainingAfter >= 0) {
                                if (isTargetToday) {
                                    "${formatCommaNumber(remainingAfter)} left today"
                                } else {
                                    "${formatCommaNumber(remainingAfter)} left"
                                }
                            } else {
                                "${formatCommaNumber(-remainingAfter)} over goal"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (remainingAfter >= 0) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                            modifier = Modifier.padding(bottom = 4.dp),
                        )
                    }
                }

                if (macroEnergyTotal > 0f && macroSegments.isNotEmpty()) {
                    ZyqonSegmentedBar(
                        segments = macroSegments,
                        barHeight = 6.dp,
                        accessibleSummary = "Macro split: Protein ${computedProtein}g, Carbs ${computedCarbs}g, Fat ${computedFat}g",
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    MacroMiniReadout(
                        label = "Protein",
                        value = "${computedProtein}g",
                        detail = if (proteinGoalG > 0) {
                            "${todayProteinG + computedProtein}/$proteinGoalG g"
                        } else {
                            null
                        },
                        modifier = Modifier.weight(1f),
                    )
                    MacroMiniReadout(
                        label = "Carbs",
                        value = "${computedCarbs}g",
                        modifier = Modifier.weight(1f),
                    )
                    MacroMiniReadout(
                        label = "Fat",
                        value = "${computedFat}g",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandableSessionFoodBar(
    mealLabel: String,
    items: List<SessionAddedFood>,
    totalKcal: Int,
    totalProtein: Int,
    totalCarbs: Int,
    totalFat: Int,
    expanded: Boolean,
    hazeState: HazeState,
    expandProgress: Float,
    addPulseScale: Float,
    reducedMotion: Boolean,
    onToggleExpanded: () -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: (Float, Float) -> Unit,
    onQuickStepFood: (SessionAddedFood, Int) -> Unit,
    onEditFood: (SessionAddedFood) -> Unit,
    onRemoveFood: (SessionAddedFood) -> Unit,
    onDone: () -> Unit,
    onSaveAsCombo: (() -> Unit)? = null,
) {
    val density = LocalDensity.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.05f
    val clampedP = expandProgress.coerceIn(0f, 1f)
    val contentAlpha = smoothstep(0.06f, 0.42f, clampedP)
    val maxOvershootPx = with(density) { 26.dp.toPx() }
    val overshoot = (expandProgress - 1f).coerceIn(0f, 0.25f)
    val squish = (-expandProgress).coerceIn(0f, 0.10f)
    val jellyScaleY = if (reducedMotion) 1f else 1f + overshoot * 0.12f - squish * 0.25f
    val jellyScaleX = if (reducedMotion) 1f else 1f - overshoot * 0.045f + squish * 0.08f
    var measuredExpandedHeightPx by remember { mutableFloatStateOf(with(density) { 240.dp.toPx() }) }
    val onDragStartState = rememberUpdatedState(onDragStart)
    val onDragDeltaState = rememberUpdatedState(onDragDelta)
    val onDragEndState = rememberUpdatedState(onDragEnd)
    val measuredHeightState = rememberUpdatedState(measuredExpandedHeightPx)

    // Match FrostedBottomNavigation's exact frosted glass recipe (24dp blur, 0.06 noise,
    // white@0.40 light / black@0.70 dark). Keep HazeBlurStyle stable across morph frames.
    val tintAlpha = 0.4f
    val glassTint = (if (isDark) Color.Black else Color.White).copy(
        alpha = if (isDark) (tintAlpha + 0.3f).coerceAtMost(0.85f) else tintAlpha,
    )
    val fallbackSurface = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
    val blurStyle = remember(glassTint) {
        HazeBlurStyle {
            blurRadius(24.dp)
            colorEffects(listOf(HazeColorEffect.tint(glassTint)))
            noiseFactor(0.06f)
            blurredEdgeTreatment(BlurredEdgeTreatment.Rectangle)
        }
    }
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        Color.Black.copy(alpha = 0.07f)
    }

    val cornerRadius = lerpDp(32.dp, 26.dp, clampedP)
    val shape = RoundedCornerShape(cornerRadius)
    val chevronRotation = 180f * clampedP
    val showExpandedPanel = expanded || expandProgress > 0.005f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 1f)
                scaleX = addPulseScale * jellyScaleX
                scaleY = addPulseScale * jellyScaleY
            }
            .clip(shape)
            .testTag("add_food_session_bar"),
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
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

        Column(modifier = Modifier.fillMaxWidth()) {
            if (showExpandedPanel) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clipToBounds()
                        .layout { measurable, constraints ->
                            val placeable = measurable.measure(constraints)
                            if (placeable.height > 0) {
                                measuredExpandedHeightPx = placeable.height.toFloat()
                            }
                            val clampedH = (placeable.height * expandProgress.coerceIn(0f, 1f)).roundToInt()
                            val overshootTopPx = ((expandProgress - 1f).coerceAtLeast(0f) * maxOvershootPx).roundToInt()
                            layout(placeable.width, (clampedH + overshootTopPx).coerceAtLeast(0)) {
                                placeable.placeRelative(0, overshootTopPx)
                            }
                        },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = contentAlpha
                            }
                            .testTag("add_food_session_expanded_list"),
                    ) {
                        // Handle + header (live vertical drag to resize/collapse)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    val velocityTracker = VelocityTracker()
                                    var cumulativeDragY = 0f
                                    detectVerticalDragGestures(
                                        onDragStart = {
                                            velocityTracker.resetTracking()
                                            cumulativeDragY = 0f
                                            onDragStartState.value()
                                        },
                                        onVerticalDrag = { change, dragAmount ->
                                            cumulativeDragY += dragAmount
                                            velocityTracker.addPosition(
                                                change.uptimeMillis,
                                                Offset(0f, cumulativeDragY),
                                            )
                                            val h = measuredHeightState.value.coerceAtLeast(1f)
                                            onDragDeltaState.value(-dragAmount / h)
                                        },
                                        onDragEnd = {
                                            onDragEndState.value(
                                                velocityTracker.calculateVelocity().y,
                                                measuredHeightState.value.coerceAtLeast(1f),
                                            )
                                        },
                                        onDragCancel = {
                                            onDragEndState.value(
                                                0f,
                                                measuredHeightState.value.coerceAtLeast(1f),
                                            )
                                        },
                                    )
                                }
                                .padding(
                                    start = FrostedSpacing.md,
                                    end = FrostedSpacing.md,
                                    top = FrostedSpacing.sm,
                                    bottom = FrostedSpacing.xs,
                                ),
                            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 36.dp, height = 4.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Added to $mealLabel",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${totalProtein}P · ${totalCarbs}C · ${totalFat}F",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                                if (onSaveAsCombo != null) {
                                    ZyqonCompactActionPill(
                                        label = "Save meal",
                                        icon = ZyqonIcons.BookmarkOutlined,
                                        onClick = onSaveAsCombo,
                                        modifier = Modifier.testTag("add_food_save_combo_button"),
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            modifier = Modifier.padding(horizontal = FrostedSpacing.md),
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp)
                                .clipToBounds()
                                .let { base -> if (reducedMotion) base else base.physicsBounceOverscroll() }
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = FrostedSpacing.xxs),
                        ) {
                            items.forEachIndexed { index, entry ->
                                SessionAddedFoodRow(
                                    entry = entry,
                                    isLast = index == items.lastIndex,
                                    onDecrement = { onQuickStepFood(entry, -1) },
                                    onIncrement = { onQuickStepFood(entry, 1) },
                                    onEdit = { onEditFood(entry) },
                                    onRemove = { onRemoveFood(entry) },
                                )
                            }
                        }

                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            modifier = Modifier.padding(horizontal = FrostedSpacing.md),
                        )
                    }
                }
            }

            // Bottom anchored summary + expand toggle + Done CTA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        val velocityTracker = VelocityTracker()
                        var cumulativeDragY = 0f
                        detectVerticalDragGestures(
                            onDragStart = {
                                velocityTracker.resetTracking()
                                cumulativeDragY = 0f
                                onDragStartState.value()
                            },
                            onVerticalDrag = { change, dragAmount ->
                                cumulativeDragY += dragAmount
                                velocityTracker.addPosition(
                                    change.uptimeMillis,
                                    Offset(0f, cumulativeDragY),
                                )
                                val h = measuredHeightState.value.coerceAtLeast(1f)
                                onDragDeltaState.value(-dragAmount / h)
                            },
                            onDragEnd = {
                                onDragEndState.value(
                                    velocityTracker.calculateVelocity().y,
                                    measuredHeightState.value.coerceAtLeast(1f),
                                )
                            },
                            onDragCancel = {
                                onDragEndState.value(
                                    0f,
                                    measuredHeightState.value.coerceAtLeast(1f),
                                )
                            },
                        )
                    }
                    .padding(
                        start = FrostedSpacing.md,
                        end = FrostedSpacing.xs,
                        top = FrostedSpacing.xs,
                        bottom = FrostedSpacing.xs,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = FrostedSize.minimumTouchTarget)
                        .clip(RoundedCornerShape(FrostedRadius.medium))
                        .jellyClick(
                            scaleDownTo = 0.97f,
                            role = Role.Button,
                            haptic = FrostedHapticType.None,
                            onClick = onToggleExpanded,
                        )
                        .semantics {
                            onClick(
                                label = if (expanded) "Collapse added items" else "Expand to edit added items",
                                action = null,
                            )
                        }
                        .padding(horizontal = FrostedSpacing.xxs)
                        .testTag("add_food_session_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (items.size == 1) "1 item added" else "${items.size} items added",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            FrostedNumberPopInText(
                                value = formatCommaNumber(totalKcal),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "kcal to $mealLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Icon(
                        imageVector = ZyqonIcons.ArrowUp,
                        contentDescription = if (expanded) "Collapse added foods" else "Expand added foods",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = chevronRotation },
                    )
                }

                Box(
                    modifier = Modifier
                        .height(FrostedSize.minimumTouchTarget)
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleAction,
                            role = Role.Button,
                            onClick = onDone,
                        )
                        .testTag("add_food_done_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .padding(horizontal = FrostedSpacing.lg, vertical = FrostedSpacing.xs),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionAddedFoodRow(
    entry: SessionAddedFood,
    isLast: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
) {
    val portionLabel = if (entry.gramsLogged != null) {
        "${entry.gramsLogged} g"
    } else {
        val totalG = (entry.item.servingGrams * entry.servings).roundToInt()
        "${formatServingsCompact(entry.servings)}× · ${totalG}g"
    }
    val canDecrement = if (entry.gramsLogged != null) entry.gramsLogged > 25 else entry.servings > 0.5
    val canIncrement = if (entry.gramsLogged != null) entry.gramsLogged < 2000 else entry.servings < 20.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FrostedSpacing.md),
    ) {
        // Row 1: name (tap to open full edit sheet) + kcal + delete
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(FrostedRadius.small))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Edit ${entry.item.name}",
                        onClick = onEdit,
                    )
                    .padding(vertical = FrostedSpacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                Text(
                    text = entry.item.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${formatCommaNumber(entry.calories)} kcal",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
            Box(
                modifier = Modifier
                    .size(FrostedSize.minimumTouchTarget)
                    .jellyClick(
                        scaleDownTo = ZyqonMotion.PressScaleCompact,
                        role = Role.Button,
                        onClick = onRemove,
                    )
                    .semantics { contentDescription = "Remove ${entry.item.name}" }
                    .testTag("session_food_remove_${entry.entryId}"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = ZyqonIcons.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // Row 2: inline portion stepper + macro readout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = FrostedSpacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(FrostedSize.minimumTouchTarget)
                        .let { base ->
                            if (canDecrement) {
                                base.jellyClick(
                                    scaleDownTo = ZyqonMotion.PressScaleCompact,
                                    role = Role.Button,
                                    haptic = FrostedHapticType.None,
                                    onClick = onDecrement,
                                )
                            } else {
                                base
                            }
                        }
                        .semantics { contentDescription = "Decrease ${entry.item.name} portion" }
                        .testTag("session_food_dec_${entry.entryId}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = if (canDecrement) 0.08f else 0.04f,
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = ZyqonIcons.Remove,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(
                                alpha = if (canDecrement) 1f else 0.35f,
                            ),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .heightIn(min = FrostedSize.minimumTouchTarget)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Adjust ${entry.item.name} portion",
                            onClick = onEdit,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f))
                            .padding(horizontal = FrostedSpacing.sm),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = portionLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(FrostedSize.minimumTouchTarget)
                        .let { base ->
                            if (canIncrement) {
                                base.jellyClick(
                                    scaleDownTo = ZyqonMotion.PressScaleCompact,
                                    role = Role.Button,
                                    haptic = FrostedHapticType.None,
                                    onClick = onIncrement,
                                )
                            } else {
                                base
                            }
                        }
                        .semantics { contentDescription = "Increase ${entry.item.name} portion" }
                        .testTag("session_food_inc_${entry.entryId}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.onSurface.copy(
                                    alpha = if (canIncrement) 0.08f else 0.04f,
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = ZyqonIcons.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(
                                alpha = if (canIncrement) 1f else 0.35f,
                            ),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            Text(
                text = "${entry.proteinG}P · ${entry.carbsG}C · ${entry.fatG}F",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }

        if (!isLast) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
            )
        }
    }
}
