package dev.shiqan.materialwidgets.widget.music

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import dev.shiqan.materialwidgets.R
import dev.shiqan.materialwidgets.widget.theme.MaterialYouGlanceTheme
import dev.shiqan.materialwidgets.widget.util.scallopedBackground

class MusicPillAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MusicPillAppWidget()
}

/**
 * 4x1 Stadium Pill Music Widget inspired by Material You Widgets Pro:
 * - Full-rounded Material You (`secondaryContainer`) capsule bar
 * - Circular album art avatar on the left
 * - Track title / "No Music Playing" & Artist / "Tap to Play" in the middle
 * - Full-height nested tertiary transport pill on the right with Previous / Next
 *   and an oversized 12-lobe scalloped primary play/pause badge extending beyond the pill.
 */
class MusicPillAppWidget : BaseMusicAppWidget(
    maxArtDp = 72,
    previewSize = DpSize(320.dp, 64.dp),
    errorMessage = "Music pill widget error",
) {
    @Composable
    override fun MusicContent(prefs: Preferences, albumArtBitmap: Bitmap?) {
        val isPlaying = prefs[MusicAppWidget.KEY_IS_PLAYING] ?: false
        val (title, subtitle) = resolveTitleAndSubtitleFromPrefs(prefs)

        MusicPillWidgetContent(
            title = title,
            subtitle = subtitle,
            albumArtBitmap = albumArtBitmap,
            isPlaying = isPlaying,
        )
    }

    internal companion object {
        fun resolveTitleAndSubtitleFromPrefs(prefs: Preferences): Pair<String, String> {
            val hasLive = prefs[MusicAppWidget.KEY_HAS_LIVE_SESSION] ?: false
            val liveTitle = prefs[MusicAppWidget.KEY_LIVE_TITLE]
            val liveArtist = prefs[MusicAppWidget.KEY_LIVE_ARTIST]
            val trackIndex = prefs[MusicAppWidget.KEY_TRACK_INDEX]

            return when {
                hasLive && !liveTitle.isNullOrBlank() -> liveTitle to (liveArtist ?: "Tap to Play")
                trackIndex != null -> {
                    val sample = SAMPLE_MUSIC_QUEUE[trackIndex.mod(SAMPLE_MUSIC_QUEUE.size)]
                    sample.title to sample.artist
                }
                else -> "No Music Playing" to "Tap to Play"
            }
        }
    }

    @Composable
    override fun MusicPreviewContent(
        active: MediaSessionControllerHelper.ActiveSessionSnapshot?,
        albumArtBitmap: Bitmap?,
    ) {
        MusicPillWidgetContent(
            title = active?.title ?: "No Music Playing",
            subtitle = active?.artist ?: "Tap to Play",
            albumArtBitmap = albumArtBitmap,
            isPlaying = active?.isPlaying ?: false,
        )
    }
}

@Composable
fun MusicPillWidgetContent(
    title: String,
    subtitle: String,
    albumArtBitmap: Bitmap? = null,
    isPlaying: Boolean = false,
) {
    val size = LocalSize.current
    val playBadgeSize = size.height.coerceIn(52.dp, 88.dp)
    val pillHeight = (playBadgeSize - 12.dp).coerceIn(40.dp, 74.dp)
    val pillRadius = pillHeight / 2
    val avatarSize = (pillHeight - 10.dp).coerceIn(30.dp, 60.dp)
    val transportWidth = (playBadgeSize + 68.dp).coerceIn(120.dp, 156.dp)
    val centerGapWidth = (playBadgeSize - 14.dp).coerceAtLeast(36.dp)
    val playBadgeEndOffset = (transportWidth - playBadgeSize) / 2
    val playPauseIcon = if (isPlaying) R.drawable.ic_music_pause else R.drawable.ic_music_play

    Box(
        contentAlignment = Alignment.Center,
        modifier = GlanceModifier.fillMaxSize(),
    ) {
        // Layer 1: Main Music Pill Bar (shorter than playBadgeSize so the curvy Play button protrudes)
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(pillHeight)
                .appWidgetBackground()
                .background(GlanceTheme.colors.secondaryContainer)
                .cornerRadius(pillRadius),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(modifier = GlanceModifier.width(5.dp))

            // Left Circular Album Art Avatar
            if (albumArtBitmap != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = GlanceModifier
                        .size(avatarSize)
                        .cornerRadius(avatarSize / 2)
                        .clickable(actionRunCallback<PlayPauseMusicAction>()),
                ) {
                    Image(
                        provider = ImageProvider(albumArtBitmap),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .cornerRadius(avatarSize / 2),
                    )
                }
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = GlanceModifier
                        .size(avatarSize)
                        .background(GlanceTheme.colors.primaryContainer)
                        .cornerRadius(avatarSize / 2)
                        .clickable(actionRunCallback<PlayPauseMusicAction>()),
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_music_note),
                        contentDescription = title,
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer),
                        modifier = GlanceModifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = GlanceModifier.width(10.dp))

            // Middle Track Title + Subtitle ("No Music Playing" / "Tap to Play")
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(actionRunCallback<PlayPauseMusicAction>()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSecondaryContainer,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                    ),
                    maxLines = 1,
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            // Right Full-Height Transport Capsule holding Previous (left) and Next (right)
            Row(
                modifier = GlanceModifier
                    .width(transportWidth)
                    .height(pillHeight)
                    .background(GlanceTheme.colors.tertiaryContainer)
                    .cornerRadius(pillRadius),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxHeight()
                        .clickable(actionRunCallback<PreviousTrackMusicAction>()),
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_music_prev),
                        contentDescription = "Previous track",
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onTertiaryContainer),
                        modifier = GlanceModifier.size(20.dp),
                    )
                }

                Spacer(modifier = GlanceModifier.width(centerGapWidth))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxHeight()
                        .clickable(actionRunCallback<NextTrackMusicAction>()),
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_music_next),
                        contentDescription = "Next track",
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onTertiaryContainer),
                        modifier = GlanceModifier.size(20.dp),
                    )
                }
            }
        }

        // Layer 2: Oversized 12-Lobe Curvy Scalloped Play/Pause Button protruding above & below the pill
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .height(playBadgeSize)
                .padding(end = playBadgeEndOffset),
            horizontalAlignment = Alignment.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = GlanceModifier
                    .size(playBadgeSize)
                    .scallopedBackground(
                        R.drawable.bg_scalloped_badge_12,
                        GlanceTheme.colors.primaryContainer,
                    )
                    .clickable(actionRunCallback<PlayPauseMusicAction>()),
            ) {
                Image(
                    provider = ImageProvider(playPauseIcon),
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer),
                    modifier = GlanceModifier.size(22.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 320, heightDp = 64)
@Composable
fun MusicPillWidgetPreview() {
    MaterialYouGlanceTheme {
        MusicPillWidgetContent(
            title = "No Music Playing",
            subtitle = "Tap to Play",
            isPlaying = false,
        )
    }
}
