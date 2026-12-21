package com.aeswox.frostedjelly

import android.graphics.RenderEffect
import android.graphics.Shader
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.aeswox.frostedjelly.core.components.FrostedHeroArtworkSlot
import com.aeswox.frostedjelly.core.components.FrostedHeroMorphOverlay
import com.aeswox.frostedjelly.core.components.FrostedHeroSession
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSpacing

internal data class LibraryEntry(
    val title: String,
    val subtitle: String,
    @DrawableRes val artwork: Int,
)

internal val Albums = listOf(
    LibraryEntry("Keys at Dawn", "2026 • 12 songs", R.drawable.library_photo_piano),
    LibraryEntry("Paper Skies", "2025 • 10 songs", R.drawable.library_photo_score_bright),
    LibraryEntry("Love Notes", "2026 • 8 songs", R.drawable.library_photo_heart),
    LibraryEntry("Little Things", "2024 • 11 songs", R.drawable.library_photo_beetle),
    LibraryEntry("Warm Etudes", "2026 • 9 songs", R.drawable.library_photo_score_warm),
    LibraryEntry("Music in Bloom", "2025 • 14 songs", R.drawable.library_photo_music_heart),
    LibraryEntry("Unfolded", "2026 • 7 songs", R.drawable.library_photo_sheet_rolls),
    LibraryEntry("Glass Tides", "2026 • 8 songs", R.drawable.library_album_03),
    LibraryEntry("After the Rain", "2024 • 10 songs", R.drawable.library_album_01),
    LibraryEntry("Small Hours", "2025 • 13 songs", R.drawable.library_album_04),
    LibraryEntry("Soft Geometry", "2026 • 9 songs", R.drawable.library_album_02),
    LibraryEntry("Open Window", "2026 • 12 songs", R.drawable.library_album_06),
)

internal val Artists = listOf(
    LibraryEntry("Mira Vale", "", R.drawable.library_artist_01),
    LibraryEntry("Noa Sol", "", R.drawable.library_artist_02),
    LibraryEntry("Elio Grey", "", R.drawable.library_artist_03),
    LibraryEntry("Sora Blue", "", R.drawable.library_artist_04),
    LibraryEntry("June Atlas", "", R.drawable.library_artist_05),
    LibraryEntry("Ren Iris", "", R.drawable.library_artist_06),
    LibraryEntry("Ava Lune", "", R.drawable.library_artist_01),
    LibraryEntry("Theo Moss", "", R.drawable.library_artist_02),
    LibraryEntry("Lena Wave", "", R.drawable.library_artist_03),
    LibraryEntry("Kai Noor", "", R.drawable.library_artist_04),
    LibraryEntry("Iris Bloom", "", R.drawable.library_artist_05),
    LibraryEntry("Leo Fern", "", R.drawable.library_artist_06),
)

internal val Playlists = listOf(
    LibraryEntry("Window Seat", "18 songs", R.drawable.library_photo_piano),
    LibraryEntry("Late Night Glass", "24 songs", R.drawable.library_photo_score_bright),
    LibraryEntry("Love Letters", "16 songs", R.drawable.library_photo_heart),
    LibraryEntry("Tiny Wonders", "12 songs", R.drawable.library_photo_beetle),
    LibraryEntry("Slow Mornings", "20 songs", R.drawable.library_photo_score_warm),
    LibraryEntry("Soft Focus", "22 songs", R.drawable.library_photo_music_heart),
    LibraryEntry("Paper Dreams", "15 songs", R.drawable.library_photo_sheet_rolls),
    LibraryEntry("Neon Rain", "19 songs", R.drawable.library_album_03),
    LibraryEntry("Quiet Current", "17 songs", R.drawable.library_album_01),
    LibraryEntry("Sunday Static", "21 songs", R.drawable.library_album_04),
    LibraryEntry("Warm Signal", "14 songs", R.drawable.library_album_02),
    LibraryEntry("Second Light", "23 songs", R.drawable.library_album_06),
)

private data class LibraryHeroSelection(
    val itemId: String,
    val kind: LibraryEntryKind,
    val entry: LibraryEntry,
    val sourceBounds: Rect,
    val sourceCornerRadiusPx: Float,
)

private data class LibraryHeroSession(
    val selection: LibraryHeroSelection,
    val sessionId: Long,
    val isClosing: Boolean = false,
    val reopenTrigger: Int = 0,
)

@Composable
fun LibraryScreen(
    onDetailsVisibilityChanged: (Boolean) -> Unit = {},
    onImmersiveColorChanged: (Color?) -> Unit = {},
    onPlay: () -> Unit = {},
    onShuffle: () -> Unit = {},
    extraBottomClearance: Dp = 0.dp,
) {
    var expandedSections by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var favoriteEntries by rememberSaveable { mutableStateOf(emptySet<String>()) }
    var activeHero by remember { mutableStateOf<LibraryHeroSession?>(null) }
    var closingHeroes by remember { mutableStateOf(emptyList<LibraryHeroSession>()) }
    var nextSessionId by remember { mutableLongStateOf(1L) }
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val artworkSlots = remember {
        val slots = mutableMapOf<String, FrostedHeroArtworkSlot>()
        (Albums + Artists + Playlists).forEach { entry ->
            listOf("collapsed", "expanded").forEach { layout ->
                slots[librarySlotKey(entry, layout)] = movableContentOf<() -> Float> { openFactor ->
                    LibraryArtwork(entry, openFactor)
                }
            }
        }
        slots
    }

    val allHeroSessions = closingHeroes + listOfNotNull(activeHero)
    val hiddenItemIds = allHeroSessions.map { it.selection.itemId }.toSet()
    val detailsVisible = allHeroSessions.isNotEmpty()
    val isInteractive = activeHero == null
    val backgroundBlurProgress = animateFloatAsState(
        targetValue = if (activeHero != null) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.9f,
            stiffness = 310f,
        ),
        label = "libraryBackgroundBlur",
    )
    val maxBackgroundBlurRadiusPx = with(LocalDensity.current) { 12.dp.toPx() }

    LaunchedEffect(detailsVisible) {
        onDetailsVisibilityChanged(detailsVisible)
        if (!detailsVisible) {
            onImmersiveColorChanged(null)
        }
    }

    val toggleSection: (String) -> Unit = { title ->
        expandedSections = if (title in expandedSections) {
            expandedSections - title
        } else {
            expandedSections + title
        }
    }

    fun toggleFavorite(entry: LibraryEntry) {
        favoriteEntries = if (entry.title in favoriteEntries) {
            favoriteEntries - entry.title
        } else {
            favoriteEntries + entry.title
        }
    }

    fun openHero(
        kind: LibraryEntryKind,
        entry: LibraryEntry,
        layout: String,
        bounds: Rect,
        cornerRadiusPx: Float,
    ) {
        val itemId = librarySlotKey(entry, layout)
        val reopening = closingHeroes.firstOrNull { it.selection.itemId == itemId }
        if (reopening != null) {
            activeHero?.let { closingHeroes = closingHeroes + it.copy(isClosing = true) }
            activeHero = null
            closingHeroes = closingHeroes - reopening
            activeHero = reopening.copy(
                isClosing = false,
                reopenTrigger = reopening.reopenTrigger + 1,
            )
            return
        }
        activeHero?.let { closingHeroes = closingHeroes + it.copy(isClosing = true) }
        activeHero = LibraryHeroSession(
            selection = LibraryHeroSelection(
                itemId = itemId,
                kind = kind,
                entry = entry,
                sourceBounds = bounds,
                sourceCornerRadiusPx = cornerRadiusPx,
            ),
            sessionId = nextSessionId++,
        )
    }

    fun beginDismiss(sessionId: Long) {
        val session = activeHero?.takeIf { it.sessionId == sessionId } ?: return
        activeHero = null
        closingHeroes = closingHeroes + session.copy(isClosing = true)
    }

    fun reopenClosing(sessionId: Long) {
        val closing = closingHeroes.firstOrNull { it.sessionId == sessionId } ?: return
        activeHero?.let { closingHeroes = closingHeroes + it.copy(isClosing = true) }
        activeHero = null
        closingHeroes = closingHeroes - closing
        activeHero = closing.copy(
            isClosing = false,
            reopenTrigger = closing.reopenTrigger + 1,
        )
    }

    fun finishDismiss(sessionId: Long) {
        closingHeroes = closingHeroes.filterNot { it.sessionId == sessionId }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            modifier = Modifier
                .physicsBounceOverscroll()
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .graphicsLayer {
                    val radiusPx = maxBackgroundBlurRadiusPx *
                        backgroundBlurProgress.value.coerceIn(0f, 1f)
                    renderEffect = if (radiusPx > 0.1f) {
                        RenderEffect.createBlurEffect(
                            radiusPx,
                            radiusPx,
                            Shader.TileMode.CLAMP,
                        ).asComposeRenderEffect()
                    } else {
                        null
                    }
                }
                .statusBarsPadding(),
            userScrollEnabled = isInteractive,
            contentPadding = PaddingValues(
                top = FrostedSpacing.pageGutter,
                bottom = FrostedSpacing.bottomChromeClearance + navigationBottomInset + extraBottomClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xl),
        ) {
            item {
                LibrarySection(
                    title = "Albums",
                    kind = LibraryEntryKind.Album,
                    entries = Albums,
                    itemSpacing = FrostedSpacing.md,
                    previewWidth = 140.dp,
                    expandedItemMinWidth = 140.dp,
                    expanded = "Albums" in expandedSections,
                    onToggleExpanded = { toggleSection("Albums") },
                    artworkSlots = artworkSlots,
                    hiddenItemIds = hiddenItemIds,
                    isInteractive = isInteractive,
                    onOpen = { entry, layout, bounds, corner ->
                        openHero(LibraryEntryKind.Album, entry, layout, bounds, corner)
                    },
                    content = ::AlbumCard,
                )
            }
            item {
                LibrarySection(
                    title = "Artists",
                    kind = LibraryEntryKind.Artist,
                    entries = Artists,
                    itemSpacing = FrostedSpacing.pageGutter,
                    previewWidth = 100.dp,
                    expandedItemMinWidth = 100.dp,
                    expanded = "Artists" in expandedSections,
                    onToggleExpanded = { toggleSection("Artists") },
                    artworkSlots = artworkSlots,
                    hiddenItemIds = hiddenItemIds,
                    isInteractive = isInteractive,
                    onOpen = { entry, layout, bounds, corner ->
                        openHero(LibraryEntryKind.Artist, entry, layout, bounds, corner)
                    },
                    content = ::ArtistCard,
                )
            }
            item {
                LibrarySection(
                    title = "Playlists",
                    kind = LibraryEntryKind.Playlist,
                    entries = Playlists,
                    itemSpacing = FrostedSpacing.md,
                    previewWidth = 280.dp,
                    expandedItemMinWidth = 280.dp,
                    expanded = "Playlists" in expandedSections,
                    onToggleExpanded = { toggleSection("Playlists") },
                    artworkSlots = artworkSlots,
                    hiddenItemIds = hiddenItemIds,
                    isInteractive = isInteractive,
                    onOpen = { entry, layout, bounds, corner ->
                        openHero(LibraryEntryKind.Playlist, entry, layout, bounds, corner)
                    },
                    content = ::PlaylistCard,
                )
            }
        }

        allHeroSessions.forEachIndexed { index, session ->
            key(session.sessionId) {
                val selection = session.selection
                val immersiveColor = rememberLibraryImmersiveColor(selection.entry.artwork)
                SideEffect {
                    if (!session.isClosing) {
                        onImmersiveColorChanged(immersiveColor)
                    }
                }
                FrostedHeroMorphOverlay(
                    session = FrostedHeroSession(
                        itemId = selection.itemId,
                        sourceBounds = selection.sourceBounds,
                        sourceCornerRadiusPx = selection.sourceCornerRadiusPx,
                        sessionId = session.sessionId,
                        isClosing = session.isClosing,
                        reopenTrigger = session.reopenTrigger,
                    ),
                    artworkSlot = artworkSlots.getValue(selection.itemId),
                    heroContent = {
                        LibraryDetailHeroContent(selection.kind, selection.entry, immersiveColor)
                    },
                    detailContent = {
                        LibraryDetailBody(selection.kind, selection.entry)
                    },
                    header = { onClose ->
                        LibraryDetailHeader(
                            onClose = onClose,
                            accentColor = immersiveColor,
                            isFavorite = selection.entry.title in favoriteEntries,
                            onToggleFavorite = { toggleFavorite(selection.entry) },
                            onPlay = onPlay,
                            onShuffle = onShuffle,
                        )
                    },
                    onBeginDismiss = { beginDismiss(session.sessionId) },
                    onReopenFromClosing = { reopenClosing(session.sessionId) },
                    onFinishDismiss = { finishDismiss(session.sessionId) },
                    backgroundColor = immersiveColor,
                    modifier = Modifier.zIndex(3f + index),
                )
            }
        }
    }
}

@Composable
private fun LibrarySection(
    title: String,
    kind: LibraryEntryKind,
    entries: List<LibraryEntry>,
    itemSpacing: Dp,
    previewWidth: Dp,
    expandedItemMinWidth: Dp,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    artworkSlots: Map<String, FrostedHeroArtworkSlot>,
    hiddenItemIds: Set<String>,
    isInteractive: Boolean,
    onOpen: (LibraryEntry, String, Rect, Float) -> Unit,
    content: @Composable (
        LibraryEntry,
        Modifier,
        FrostedHeroArtworkSlot,
        Boolean,
        Boolean,
        (Rect, Float) -> Unit,
    ) -> Unit,
) {
    Column {
        SectionHeader(
            title = title,
            expanded = expanded,
            onToggleExpanded = onToggleExpanded,
        )
        Spacer(modifier = Modifier.height(FrostedSpacing.md))
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val expandedWidth = (maxWidth - FrostedSpacing.pageGutter * 2).coerceAtLeast(0.dp)
            val expandedColumns = (
                (expandedWidth.value + itemSpacing.value) /
                    (expandedItemMinWidth.value + itemSpacing.value)
                ).toInt().coerceAtLeast(1)

            AnimatedContent(
                targetState = expanded,
                transitionSpec = {
                    val reveal = fadeIn(tween(320)) + scaleIn(
                        initialScale = 0.97f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessLow,
                        ),
                    )
                    val conceal = fadeOut(tween(240)) + scaleOut(
                        targetScale = 0.98f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessLow,
                        ),
                    )
                    (reveal togetherWith conceal).using(
                        SizeTransform(clip = true) { _, _ ->
                            spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessLow,
                            )
                        },
                    )
                },
                label = "${title}ContentExpansion",
            ) { isExpanded ->
                val layout = if (isExpanded) "expanded" else "collapsed"
                if (isExpanded) {
                    Column(
                        modifier = Modifier.padding(horizontal = FrostedSpacing.pageGutter),
                        verticalArrangement = Arrangement.spacedBy(itemSpacing),
                    ) {
                        entries.chunked(expandedColumns).forEach { rowEntries ->
                            Row(horizontalArrangement = Arrangement.spacedBy(itemSpacing)) {
                                rowEntries.forEach { entry ->
                                    val slotKey = librarySlotKey(entry, layout)
                                    content(
                                        entry,
                                        Modifier.weight(1f),
                                        artworkSlots.getValue(slotKey),
                                        slotKey in hiddenItemIds,
                                        isInteractive,
                                    ) { bounds, corner ->
                                        onOpen(entry, layout, bounds, corner)
                                    }
                                }
                                repeat(expandedColumns - rowEntries.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    LazyRow(
                        modifier = Modifier
                            .physicsBounceOverscroll(isHorizontal = true)
                            .fillMaxWidth(),
                        userScrollEnabled = isInteractive,
                        contentPadding = PaddingValues(horizontal = FrostedSpacing.pageGutter),
                        horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                    ) {
                        items(entries, key = { it.title }) { entry ->
                            val slotKey = librarySlotKey(entry, layout)
                            content(
                                entry,
                                Modifier.width(previewWidth),
                                artworkSlots.getValue(slotKey),
                                slotKey in hiddenItemIds,
                                isInteractive,
                            ) { bounds, corner ->
                                onOpen(entry, layout, bounds, corner)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow,
        ),
        label = "${title}ChevronRotation",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FrostedSpacing.pageGutter),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            modifier = Modifier.jellyClick(role = Role.Button, onClick = onToggleExpanded),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (expanded) {
                    "Show fewer ${title.lowercase()}"
                } else {
                    "Show all ${title.lowercase()}"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(FrostedSpacing.xs))
            Icon(
                imageVector = ArcChevronRightIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer { rotationZ = chevronRotation },
            )
        }
    }
}

@Composable
private fun AlbumCard(
    entry: LibraryEntry,
    modifier: Modifier,
    artworkSlot: FrostedHeroArtworkSlot,
    isHidden: Boolean,
    isInteractive: Boolean,
    onArtworkClick: (Rect, Float) -> Unit,
) {
    var artworkCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val cornerRadiusPx = with(LocalDensity.current) { FrostedRadius.artwork.toPx() }

    Column(
        modifier = modifier.clickable(
            enabled = isInteractive,
            role = Role.Button,
            onClick = {
                artworkCoordinates?.takeIf { it.isAttached }
                    ?.unclippedBoundsInRoot()
                    ?.let { onArtworkClick(it, cornerRadiusPx) }
            },
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(FrostedRadius.artwork))
                .onGloballyPositioned { artworkCoordinates = it },
        ) {
            if (!isHidden) {
                artworkSlot { 0f }
            }
        }
        Spacer(modifier = Modifier.height(FrostedSpacing.sm))
        Text(
            text = entry.title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = entry.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ArtistCard(
    entry: LibraryEntry,
    modifier: Modifier,
    artworkSlot: FrostedHeroArtworkSlot,
    isHidden: Boolean,
    isInteractive: Boolean,
    onArtworkClick: (Rect, Float) -> Unit,
) {
    var artworkCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Column(
        modifier = modifier.clickable(
            enabled = isInteractive,
            role = Role.Button,
            onClick = {
                artworkCoordinates?.takeIf { it.isAttached }
                    ?.unclippedBoundsInRoot()
                    ?.let { onArtworkClick(it, it.width / 2f) }
            },
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .onGloballyPositioned { artworkCoordinates = it },
        ) {
            if (!isHidden) {
                artworkSlot { 0f }
            }
        }
        Spacer(modifier = Modifier.height(FrostedSpacing.sm))
        Text(
            text = entry.title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PlaylistCard(
    entry: LibraryEntry,
    modifier: Modifier,
    artworkSlot: FrostedHeroArtworkSlot,
    isHidden: Boolean,
    isInteractive: Boolean,
    onArtworkClick: (Rect, Float) -> Unit,
) {
    var artworkCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val cornerRadiusPx = with(LocalDensity.current) { FrostedRadius.small.toPx() }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(FrostedRadius.artwork))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(
                enabled = isInteractive,
                role = Role.Button,
                onClick = {
                    artworkCoordinates?.takeIf { it.isAttached }
                        ?.unclippedBoundsInRoot()
                        ?.let { onArtworkClick(it, cornerRadiusPx) }
                },
            )
            .padding(FrostedSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(FrostedRadius.small))
                .onGloballyPositioned { artworkCoordinates = it },
        ) {
            if (!isHidden) {
                artworkSlot { 0f }
            }
        }
        Spacer(modifier = Modifier.width(FrostedSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = entry.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LibraryArtwork(
    entry: LibraryEntry,
    openFactor: () -> Float,
) {
    val immersiveColor = rememberLibraryImmersiveColor(entry.artwork)

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(entry.artwork),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val factor = openFactor().coerceIn(0f, 1f)
                    if (factor > 0f) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    immersiveColor.copy(alpha = 0.98f * factor),
                                ),
                                startY = size.height * 0.30f,
                                endY = size.height,
                            ),
                        )
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.62f * factor),
                                    Color.Transparent,
                                ),
                                endY = size.height * 0.32f,
                            ),
                        )
                    }
                },
        )
    }
}

private fun librarySlotKey(entry: LibraryEntry, layout: String): String =
    "${entry.title}:$layout"

private fun LayoutCoordinates.unclippedBoundsInRoot(): Rect {
    val position = positionInRoot()
    return Rect(
        left = position.x,
        top = position.y,
        right = position.x + size.width,
        bottom = position.y + size.height,
    )
}
