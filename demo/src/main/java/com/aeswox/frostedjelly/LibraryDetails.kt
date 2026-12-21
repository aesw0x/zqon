package com.aeswox.frostedjelly

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.palette.graphics.Palette
import com.aeswox.frostedjelly.core.components.FrostedMorphingMenuItem
import com.aeswox.frostedjelly.core.components.FrostedMorphingOverflowMenu
import com.aeswox.frostedjelly.core.icons.HugeIcons
import com.aeswox.frostedjelly.core.motion.jelly
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedRadius
import com.aeswox.frostedjelly.core.theme.FrostedSize
import com.aeswox.frostedjelly.core.theme.FrostedSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal enum class LibraryEntryKind { Album, Artist, Playlist }

private data class LibraryDemoTrack(
    val title: String,
    val artist: String,
    val duration: String,
)

private val DemoTrackTitles = listOf(
    "First Light",
    "Paper Windows",
    "Soft Current",
    "Still Awake",
    "Little Satellites",
    "Afterglow",
    "Quiet Geometry",
    "Morning Blue",
)

private object LibraryPaletteCache {
    val colors = LruCache<Int, Color>(64)
}

@Composable
internal fun rememberLibraryImmersiveColor(@DrawableRes artwork: Int): Color {
    val context = LocalContext.current
    var color by remember(artwork) {
        mutableStateOf(LibraryPaletteCache.colors.get(artwork) ?: Color(0xFF080808))
    }

    LaunchedEffect(artwork) {
        LibraryPaletteCache.colors.get(artwork)?.let {
            color = it
            return@LaunchedEffect
        }
        val resolved = withContext(Dispatchers.IO) {
            val bitmap = BitmapFactory.decodeResource(context.resources, artwork) ?: return@withContext null
            val palette = Palette.from(bitmap).generate()
            val rgb = palette.dominantSwatch?.rgb
                ?: palette.mutedSwatch?.rgb
                ?: palette.vibrantSwatch?.rgb
                ?: android.graphics.Color.BLACK
            bitmap.recycle()
            immersiveBackground(Color(rgb))
        }
        if (resolved != null) {
            LibraryPaletteCache.colors.put(artwork, resolved)
            color = resolved
        }
    }
    return color
}

private fun immersiveBackground(color: Color): Color {
    val luminance = 0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue
    val base = if (luminance <= 0.55f) {
        color
    } else {
        val hsl = FloatArray(3)
        rgbToHsl(color.red, color.green, color.blue, hsl)
        hsl[2] = minOf(hsl[2], 0.40f)
        hslToColor(hsl[0], hsl[1], hsl[2])
    }
    return darkenTowardBlack(base)
}

private fun darkenTowardBlack(color: Color): Color {
    val luminance = 0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue
    if (luminance <= 0.30f) return color
    val t = ((luminance - 0.30f) / 0.70f).coerceIn(0f, 1f)
    return lerp(color, Color.Black, t * 0.50f)
}

private fun rgbToHsl(r: Float, g: Float, b: Float, out: FloatArray) {
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val l = (max + min) / 2f
    val d = max - min
    var h = 0f
    var s = 0f
    if (d != 0f) {
        s = if (l < 0.5f) d / (max + min) else d / (2f - max - min)
        h = when (max) {
            r -> ((g - b) / d + if (g < b) 6f else 0f)
            g -> ((b - r) / d + 2f)
            else -> ((r - g) / d + 4f)
        } / 6f
    }
    out[0] = h
    out[1] = s
    out[2] = l
}

private fun hslToColor(h: Float, s: Float, l: Float): Color {
    if (s == 0f) return Color(l, l, l)
    val q = if (l < 0.5f) l * (1f + s) else l + s - l * s
    val p = 2f * l - q
    fun hue(t0: Float): Float {
        var t = t0
        if (t < 0f) t += 1f
        if (t > 1f) t -= 1f
        return when {
            t < 1f / 6f -> p + (q - p) * 6f * t
            t < 1f / 2f -> q
            t < 2f / 3f -> p + (q - p) * (2f / 3f - t) * 6f
            else -> p
        }
    }
    return Color(hue(h + 1f / 3f), hue(h), hue(h - 1f / 3f))
}

@Composable
internal fun LibraryDetailHeader(
    onClose: () -> Unit,
    accentColor: Color,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = FrostedSpacing.md, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ImmersiveHeaderButton(
            icon = HugeIcons.ArrowLeft,
            contentDescription = "Back",
            onClick = onClose,
        )
        FrostedMorphingOverflowMenu(
            items = listOf(
                FrostedMorphingMenuItem(
                    label = "Play",
                    icon = HugeIcons.Play,
                    onClick = onPlay,
                ),
                FrostedMorphingMenuItem(
                    label = "Shuffle",
                    icon = HugeIcons.Shuffle,
                    onClick = onShuffle,
                ),
                FrostedMorphingMenuItem(
                    label = if (isFavorite) "Saved" else "Save",
                    icon = if (isFavorite) HugeIcons.HeartFilled else HugeIcons.Heart,
                    onClick = onToggleFavorite,
                ),
            ),
            tint = Color.White,
            immersive = true,
            immersiveAccent = accentColor,
        )
    }
}

@Composable
private fun ImmersiveHeaderButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(FrostedSize.minimumTouchTarget)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .jellyClick(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
internal fun LibraryDetailHeroContent(
    kind: LibraryEntryKind,
    entry: LibraryEntry,
    accentColor: Color,
) {
    var favorite by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = FrostedSpacing.xl)
            .padding(horizontal = FrostedSpacing.pageGutter),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = entry.title,
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 40.sp,
                lineHeight = 46.sp,
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(FrostedSpacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ImmersiveActionButton(
                text = "Play",
                icon = HugeIcons.Play,
                containerColor = Color.Black,
                onClick = {},
                modifier = Modifier.weight(1f),
            )
            ImmersiveActionButton(
                text = "Shuffle",
                icon = HugeIcons.Shuffle,
                containerColor = accentColor,
                onClick = {},
                modifier = Modifier.weight(1f),
            )
            if (kind == LibraryEntryKind.Artist) {
                Box(
                    modifier = Modifier
                        .size(FrostedSize.primaryActionHeight)
                        .clip(CircleShape)
                        .background(accentColor)
                        .jellyClick(role = Role.Button) { favorite = !favorite },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (favorite) HugeIcons.HeartFilled else HugeIcons.Heart,
                        contentDescription = if (favorite) "Remove from favorites" else "Add to favorites",
                        tint = if (favorite) Color(0xFFE53935) else Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ImmersiveActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier
            .height(FrostedSize.primaryActionHeight)
            .jelly(interactionSource, scaleDownTo = 0.96f),
        shape = RoundedCornerShape(FrostedRadius.medium),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White,
        ),
        elevation = null,
        contentPadding = PaddingValues(horizontal = FrostedSpacing.md),
        interactionSource = interactionSource,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(FrostedSpacing.xs))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
        )
    }
}

@Composable
internal fun LibraryDetailBody(
    kind: LibraryEntryKind,
    entry: LibraryEntry,
) {
    val tracks = remember(kind, entry.title) { libraryTracks(kind, entry) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FrostedSpacing.pageGutter),
    ) {
        Spacer(
            modifier = Modifier.height(
                if (kind == LibraryEntryKind.Artist) FrostedSpacing.xxl else FrostedSpacing.xxxl,
            ),
        )
        when (kind) {
            LibraryEntryKind.Album -> {
                LibraryMetadata(
                    title = "Mira Vale",
                    subtitle = "Ambient • 2026",
                )
                ImmersiveTrackCard(
                    tracks = tracks,
                    showArtist = false,
                )
                Spacer(modifier = Modifier.height(FrostedSpacing.pageGutter))
                ImmersiveMoreAlbums(entry)
            }
            LibraryEntryKind.Artist -> {
                ImmersiveArtistAlbums()
                Spacer(modifier = Modifier.height(FrostedSpacing.md))
                ImmersiveTrackCard(
                    tracks = tracks,
                    showArtist = false,
                )
                ImmersiveAboutSection(entry.title)
            }
            LibraryEntryKind.Playlist -> {
                LibraryMetadata(
                    title = "My Playlist",
                    subtitle = "A slow blend of soft pianos, warm textures, and quiet nights.",
                )
                ImmersiveTrackCard(
                    tracks = tracks,
                    showArtist = true,
                )
            }
        }
    }
}

private fun libraryTracks(kind: LibraryEntryKind, entry: LibraryEntry): List<LibraryDemoTrack> {
    val artists = listOf("Mira Vale", "Noa Sol", "Elio Grey", "Sora Blue")
    return DemoTrackTitles.mapIndexed { index, title ->
        LibraryDemoTrack(
            title = if (kind == LibraryEntryKind.Album && index == 0) entry.title else title,
            artist = artists[index % artists.size],
            duration = "${3 + index % 3}:${((11 + index * 7) % 60).toString().padStart(2, '0')}",
        )
    }
}

@Composable
private fun LibraryMetadata(title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White.copy(alpha = 0.7f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.6f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(FrostedSpacing.pageGutter))
    }
}

@Composable
private fun ImmersiveTrackCard(
    tracks: List<LibraryDemoTrack>,
    showArtist: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }
    val displayedTracks = if (expanded || tracks.size <= 6) tracks else tracks.take(6)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
            )
            .padding(vertical = FrostedSpacing.sm),
    ) {
        displayedTracks.forEachIndexed { index, track ->
            ImmersiveTrackRow(
                number = index + 1,
                track = track,
                showArtist = showArtist,
                onClick = {},
            )
        }
        if (!expanded && tracks.size > 6) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .jellyClick { expanded = true }
                    .padding(horizontal = FrostedSpacing.pageGutter, vertical = FrostedSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Show all tracks",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.6f),
                )
                Spacer(modifier = Modifier.width(FrostedSpacing.xs))
                Icon(
                    imageVector = HugeIcons.ArrowLeft,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = -90f },
                )
            }
        }
    }
}

@Composable
private fun ImmersiveTrackRow(
    number: Int,
    track: LibraryDemoTrack,
    showArtist: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .jellyClick(onClick = onClick)
            .padding(horizontal = FrostedSpacing.pageGutter, vertical = FrostedSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.width(FrostedSpacing.xl), contentAlignment = Alignment.Center) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.6f),
            )
        }
        Spacer(modifier = Modifier.width(FrostedSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (showArtist) {
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(FrostedSpacing.md))
        Text(
            text = track.duration,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.6f),
        )
    }
}

@Composable
private fun ImmersiveMoreAlbums(current: LibraryEntry) {
    val albums = Albums.filter { it.title != current.title }.take(4)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "More by Mira Vale",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(FrostedSpacing.md))
            Text(
                text = "All albums",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.jellyClick { },
            )
        }
        Spacer(modifier = Modifier.height(FrostedSpacing.md))
        LazyRow(
            modifier = Modifier.physicsBounceOverscroll(isHorizontal = true),
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            items(albums, key = { it.title }) { album ->
                ImmersiveAlbumItem(album)
            }
        }
    }
}

@Composable
private fun ImmersiveArtistAlbums() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(vertical = FrostedSpacing.pageGutter),
    ) {
        Text(
            text = "Albums",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = FrostedSpacing.pageGutter),
        )
        Spacer(modifier = Modifier.height(FrostedSpacing.md))
        LazyRow(
            modifier = Modifier.physicsBounceOverscroll(isHorizontal = true),
            contentPadding = PaddingValues(horizontal = FrostedSpacing.pageGutter),
            horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        ) {
            items(Albums.take(4), key = { it.title }) { album ->
                ImmersiveAlbumItem(album)
            }
        }
    }
}

@Composable
private fun ImmersiveAlbumItem(album: LibraryEntry) {
    Column(
        modifier = Modifier
            .width(140.dp)
            .jellyClick { },
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(32.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .padding(FrostedSpacing.xs),
        ) {
            Image(
                painter = painterResource(album.artwork),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(20.dp)),
            )
        }
        Spacer(modifier = Modifier.height(FrostedSpacing.sm))
        Text(
            text = album.title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = FrostedSpacing.xxs),
        )
        Text(
            text = album.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.6f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = FrostedSpacing.xxs),
        )
    }
}

@Composable
private fun ImmersiveAboutSection(artistName: String) {
    var expanded by remember { mutableStateOf(false) }
    val bio = "$artistName makes patient, texture-led music built from felt piano, " +
        "soft electronics, and small field recordings."

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = FrostedSpacing.xxxl, bottom = FrostedSpacing.xl),
    ) {
        Text(
            text = "About",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
        )
        Spacer(modifier = Modifier.height(FrostedSpacing.md))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                )
                .padding(vertical = FrostedSpacing.sm),
        ) {
            Text(
                text = bio,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = FrostedSpacing.pageGutter, vertical = FrostedSpacing.sm),
                maxLines = if (expanded) Int.MAX_VALUE else 5,
                overflow = TextOverflow.Ellipsis,
            )
            if (!expanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .jellyClick { expanded = true }
                        .padding(horizontal = FrostedSpacing.pageGutter, vertical = FrostedSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Read full bio",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.6f),
                    )
                    Spacer(modifier = Modifier.width(FrostedSpacing.xs))
                    Icon(
                        imageVector = HugeIcons.ArrowLeft,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = -90f },
                    )
                }
            }
        }
    }
}
