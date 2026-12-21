package com.aeswox.frostedjelly

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aeswox.frostedjelly.core.components.FrostedQuietCard
import com.aeswox.frostedjelly.core.icons.HugeIcons
import com.aeswox.frostedjelly.core.icons.LucideMoreHorizontal
import com.aeswox.frostedjelly.core.icons.LucideSettings
import com.aeswox.frostedjelly.core.motion.physicsBounceOverscroll
import com.aeswox.frostedjelly.core.theme.FrostedSpacing

@Composable
fun IconsScreen(extraBottomClearance: Dp = 0.dp) {
    val navigationBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 104.dp),
        modifier = Modifier
            .physicsBounceOverscroll()
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = FrostedSpacing.pageGutter,
            top = FrostedSpacing.pageGutter,
            end = FrostedSpacing.pageGutter,
            bottom = FrostedSpacing.bottomChromeClearance + navigationBottomInset + extraBottomClearance,
        ),
        horizontalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
        verticalArrangement = Arrangement.spacedBy(FrostedSpacing.md),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = "Icons",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            IconSectionTitle("HUGEICONS")
        }
        items(HugeIconEntries, key = { it.name }) { entry ->
            IconTile(entry)
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            IconSectionTitle("LUCIDE")
        }
        items(LucideIconEntries, key = { it.name }) { entry ->
            IconTile(entry)
        }
    }
}

@Composable
private fun IconSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun IconTile(entry: IconEntry) {
    FrostedQuietCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp),
        contentPadding = PaddingValues(FrostedSpacing.sm),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(FrostedSpacing.xs),
            ) {
                Icon(
                    imageVector = entry.vector,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(32.dp),
                )
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private data class IconEntry(
    val name: String,
    val vector: ImageVector,
)

private val HugeIconEntries = listOf(
    IconEntry("LyricsQuote", HugeIcons.LyricsQuote),
    IconEntry("MicVocal", HugeIcons.MicVocal),
    IconEntry("Pause", HugeIcons.Pause),
    IconEntry("Play", HugeIcons.Play),
    IconEntry("Queue", HugeIcons.Queue),
    IconEntry("Next", HugeIcons.Next),
    IconEntry("Previous", HugeIcons.Previous),
    IconEntry("Home", HugeIcons.Home),
    IconEntry("HomeFilled", HugeIcons.HomeFilled),
    IconEntry("Search", HugeIcons.Search),
    IconEntry("SearchFilled", HugeIcons.SearchFilled),
    IconEntry("Library", HugeIcons.Library),
    IconEntry("LibraryFilled", HugeIcons.LibraryFilled),
    IconEntry("Add", HugeIcons.Add),
    IconEntry("Share", HugeIcons.Share),
    IconEntry("Delete", HugeIcons.Delete),
    IconEntry("Repeat", HugeIcons.Repeat),
    IconEntry("RepeatOne", HugeIcons.RepeatOne),
    IconEntry("Autoplay", HugeIcons.Autoplay),
    IconEntry("Shuffle", HugeIcons.Shuffle),
    IconEntry("Heart", HugeIcons.Heart),
    IconEntry("HeartFilled", HugeIcons.HeartFilled),
    IconEntry("HeartCheck", HugeIcons.HeartCheck),
    IconEntry("MoreVert", HugeIcons.MoreVert),
    IconEntry("MoreHoriz", HugeIcons.MoreHoriz),
    IconEntry("Filter", HugeIcons.Filter),
    IconEntry("Settings", HugeIcons.Settings),
    IconEntry("SleepTimer", HugeIcons.SleepTimer),
    IconEntry("Moon", HugeIcons.Moon),
    IconEntry("Sun", HugeIcons.Sun),
    IconEntry("CloudDownload", HugeIcons.CloudDownload),
    IconEntry("Download", HugeIcons.Download),
    IconEntry("Edit", HugeIcons.Edit),
    IconEntry("ArrowLeft", HugeIcons.ArrowLeft),
    IconEntry("ArrowBack", HugeIcons.ArrowBack),
)

private val LucideIconEntries = listOf(
    IconEntry("LucideSettings", LucideSettings),
    IconEntry("LucideMoreHorizontal", LucideMoreHorizontal),
)
