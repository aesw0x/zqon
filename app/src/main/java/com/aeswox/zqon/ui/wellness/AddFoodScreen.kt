package com.aeswox.zqon.ui.wellness

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.components.FrostedModalSheet
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.motion.FrostedHapticType
import com.aeswox.frostedjelly.core.motion.FrostedNumberPopInText
import com.aeswox.frostedjelly.core.motion.FrostedToastContainer
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.motion.rememberFrostedHaptics
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import com.aeswox.zqon.data.FoodBrowseFilter
import com.aeswox.zqon.data.FoodCatalogItem
import com.aeswox.zqon.data.MealType
import com.aeswox.zqon.data.OpenFoodFactsClient
import com.aeswox.zqon.data.ZyqonFoodSearch
import com.aeswox.zqon.data.formatCommaNumber
import com.aeswox.zqon.ui.components.ZyqonAmbientGlow
import com.aeswox.zqon.ui.components.ZyqonBarSegment
import com.aeswox.zqon.ui.components.ZyqonCircleIconButton
import com.aeswox.zqon.ui.components.ZyqonCompactActionPill
import com.aeswox.zqon.ui.components.ZyqonContentMaxWidth
import com.aeswox.zqon.ui.components.ZyqonFilterChip
import com.aeswox.zqon.ui.components.ZyqonIcons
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

private sealed interface AddFoodSheet {
    data class ConfigureFood(val item: FoodCatalogItem) : AddFoodSheet
    data class ReviewOnlineFood(val item: FoodCatalogItem, val sourceLabel: String) : AddFoodSheet
    data object ManualBarcode : AddFoodSheet
    data object CustomFood : AddFoodSheet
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
    onQuickLogFood: ((FoodCatalogItem, Double, Int?) -> Unit)? = null,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val haptics = rememberFrostedHaptics()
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

    var sessionAddedCount by remember { mutableIntStateOf(0) }
    var sessionAddedKcal by remember { mutableIntStateOf(0) }
    var toastTitle by remember { mutableStateOf("") }
    var toastSubtitle by remember { mutableStateOf("") }
    var showToast by remember { mutableStateOf(false) }
    var toastNonce by remember { mutableIntStateOf(0) }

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
        haptics.perform(FrostedHapticType.Confirm)
        val callback = onQuickLogFood
        if (callback != null) {
            callback(item, servings, gramsLogged)
            sessionAddedCount += 1
            sessionAddedKcal += kcal
            toastTitle = "Added ${item.name}"
            toastSubtitle = "+$kcal kcal to ${mealType.label}"
            showToast = true
            toastNonce += 1
        } else {
            onConfirmFood(item, servings, gramsLogged)
        }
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

        val toastShape = RoundedCornerShape(FrostedRadius.medium)
        FrostedToastContainer(
            isOpen = showToast,
            modifier = Modifier
                .align(Alignment.BottomCenter)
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
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = ZyqonContentMaxWidth)
                .padding(
                    start = FrostedSpacing.pageGutter,
                    end = FrostedSpacing.pageGutter,
                    bottom = FrostedSpacing.md + navBottom,
                ),
        ) {
            val barShape = RoundedCornerShape(FrostedRadius.large)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = barShape,
                        ambientColor = Color.Black.copy(alpha = 0.12f),
                        spotColor = Color.Black.copy(alpha = 0.18f),
                    )
                    .clip(barShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, barShape)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        shape = barShape,
                    )
                    .padding(horizontal = FrostedSpacing.md, vertical = FrostedSpacing.xs)
                    .testTag("add_food_session_bar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (sessionAddedCount == 1) "1 item added" else "$sessionAddedCount items added",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${formatCommaNumber(sessionAddedKcal)} kcal to ${mealType.label}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box(
                    modifier = Modifier
                        .height(FrostedSize.minimumTouchTarget)
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleAction,
                            role = Role.Button,
                            onClick = onClose,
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

    FrostedModalSheet(
        currentSheet = activeSheet,
        onDismissRequest = ::closeSheets,
        onBackPress = if (sheetStack.size > 1) ::popSheet else null,
    ) { sheet ->
        when (sheet) {
            is AddFoodSheet.ConfigureFood -> {
                val item = sheet.item
                var useGramsMode by remember(item.id) { mutableStateOf(false) }
                var servings by remember(item.id) { mutableDoubleStateOf(1.0) }
                var grams by remember(item.id) { mutableIntStateOf(item.servingGrams.coerceAtLeast(10)) }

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
                    primaryActionText = "Add to ${mealType.label}",
                    primaryActionTestTag = "add_food_confirm_button",
                    primaryActionHaptic = FrostedHapticType.Confirm,
                    onPrimaryAction = {
                        closeSheets()
                        if (sessionAddedCount > 0 && onQuickLogFood != null) {
                            quickLogWithFeedback(
                                item = item,
                                servings = effectiveFactor,
                                gramsLogged = if (useGramsMode) grams else null,
                            )
                        } else {
                            onConfirmFood(
                                item,
                                effectiveFactor,
                                if (useGramsMode) grams else null,
                            )
                        }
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
                            canIncrement = servings < 10.0,
                            onDecrement = { servings = (servings - 0.5).coerceAtLeast(0.25) },
                            onIncrement = { servings = (servings + 0.5).coerceAtMost(10.0) },
                            directInputText = formatServingsCompact(servings),
                            allowDecimal = true,
                            onDirectInput = { text ->
                                text.toDoubleOrNull()?.let { parsed ->
                                    servings = parsed.coerceIn(0.25, 10.0)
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
                                            "${formatCommaNumber(remainingAfter)} left today"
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
                        onConfirmFood(saved, 1.0, null)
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
                        onConfirmFood(custom, 1.0, null)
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
                Box(
                    modifier = Modifier
                        .size(FrostedSize.minimumTouchTarget)
                        .jellyClick(
                            scaleDownTo = ZyqonMotion.PressScaleCircle,
                            role = Role.Button,
                            haptic = FrostedHapticType.None,
                            onClick = onQuickAdd,
                        )
                        .semantics {
                            contentDescription = "Quick add 1 serving of ${item.name}"
                        }
                        .testTag("quick_add_food_${item.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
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
