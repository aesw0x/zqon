package com.aeswox.frostedjelly

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aeswox.frostedjelly.core.icons.HugeIcons
import com.aeswox.frostedjelly.core.motion.jellyClick
import com.aeswox.frostedjelly.core.theme.FrostedSpacing

internal enum class TrackOptionsPage {
    Options,
    Playlists,
}

@Composable
internal fun TrackOptionsSheetContent(
    page: TrackOptionsPage,
    title: String,
    artist: String,
    artwork: Painter,
    onAddToPlaylist: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = FrostedSpacing.xl),
    ) {
        when (page) {
            TrackOptionsPage.Options -> TrackOptionsMenu(
                title = title,
                artist = artist,
                artwork = artwork,
                onAddToPlaylist = onAddToPlaylist,
            )

            TrackOptionsPage.Playlists -> AddToPlaylistMenu(onBack = onBack)
        }
    }
}

@Composable
private fun TrackOptionsMenu(
    title: String,
    artist: String,
    artwork: Painter,
    onAddToPlaylist: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = FrostedSpacing.pageGutter)
            .padding(bottom = FrostedSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(TrackOptionsArtworkSize)
                .background(
                    MaterialTheme.colorScheme.surfaceContainer,
                    RoundedCornerShape(TrackOptionsArtworkRadius),
                )
                .clip(RoundedCornerShape(TrackOptionsArtworkRadius)),
        )
        Spacer(modifier = Modifier.width(FrostedSpacing.md))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = artist,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        }
    }

    HorizontalDivider(
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
        modifier = Modifier.padding(horizontal = FrostedSpacing.pageGutter),
    )
    Spacer(modifier = Modifier.height(FrostedSpacing.xs))

    TrackOptionRow(
        icon = HugeIcons.Queue,
        label = "Add to playlist",
        onClick = onAddToPlaylist,
    )
    TrackOptionRow(icon = HugeIcons.Heart, label = "Add to favorites", onClick = {})
    TrackOptionRow(icon = HugeIcons.SleepTimer, label = "Sleep timer", onClick = {})
    TrackOptionRow(icon = HugeIcons.Share, label = "Share", onClick = {})
    TrackOptionRow(icon = HugeIcons.Download, label = "Download", onClick = {})
    TrackOptionRow(icon = HugeIcons.LyricsQuote, label = "Lyrics", onClick = {})
    TrackOptionRow(icon = HugeIcons.MoreHoriz, label = "Details", onClick = {})
}

@Composable
private fun AddToPlaylistMenu(onBack: () -> Unit) {
    Text(
        text = "Add to playlist",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(
            start = FrostedSpacing.pageGutter,
            top = FrostedSpacing.lg,
            bottom = FrostedSpacing.md,
        ),
    )
    HorizontalDivider(
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
        modifier = Modifier.padding(horizontal = FrostedSpacing.pageGutter),
    )
    Spacer(modifier = Modifier.height(FrostedSpacing.xs))
    TrackOptionRow(
        icon = HugeIcons.ArrowLeft,
        label = "Back to track options",
        onClick = onBack,
    )
    TrackOptionRow(icon = HugeIcons.Queue, label = "Choose a playlist", onClick = {})
    TrackOptionRow(icon = HugeIcons.Add, label = "Create a new playlist", onClick = {})
}

@Composable
private fun TrackOptionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val focusColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = TrackOptionRowMinHeight)
            .onFocusChanged { focused = it.isFocused }
            .drawBehind {
                if (focused) {
                    drawRect(focusColor)
                }
            }
            .jellyClick(role = Role.Button, onClick = onClick)
            .padding(
                horizontal = FrostedSpacing.pageGutter,
                vertical = FrostedSpacing.md,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(TrackOptionIconSize),
        )
        Spacer(modifier = Modifier.width(TrackOptionIconTextGap))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private val TrackOptionsArtworkSize = 56.dp
private val TrackOptionsArtworkRadius = 12.dp
private val TrackOptionRowMinHeight = 56.dp
private val TrackOptionIconSize = 24.dp
private val TrackOptionIconTextGap = FrostedSpacing.md
