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
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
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
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import dev.shiqan.materialwidgets.R
import dev.shiqan.materialwidgets.widget.theme.MaterialYouGlanceTheme
import dev.shiqan.materialwidgets.widget.util.WidgetLaunchTrampolineActivity

class VinylMusicAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VinylMusicAppWidget()
}

/**
 * 2x2 / 4x2 Vinyl & Arched Material You Music Player Widget:
 * - 2x2: Circular vinyl disc with album art (or fallback note), center spindle, and floating transport pill
 * - 4x2: Rounded card with circular vinyl art on the left, track metadata, progress bar, and transport pills on the right
 */
class VinylMusicAppWidget : BaseMusicAppWidget(
    maxArtDp = 128,
    previewSize = DpSize(160.dp, 160.dp),
    errorMessage = "Vinyl music widget error",
) {
    @Composable
    override fun MusicContent(
        prefs: Preferences,
        albumArtBitmap: Bitmap?,
        hasNotificationAccess: Boolean,
    ) {
        val track = MusicAppWidget.resolveTrackFromPrefs(prefs, hasNotificationAccess = hasNotificationAccess)
        VinylMusicWidgetContent(
            track = track,
            albumArtBitmap = albumArtBitmap,
            isPlaying = if (hasNotificationAccess) prefs[MusicAppWidget.KEY_IS_PLAYING] ?: false else false,
            hasNotificationAccess = hasNotificationAccess,
            livePackageName = prefs[MusicAppWidget.KEY_LIVE_PACKAGE],
        )
    }

    @Composable
    override fun MusicPreviewContent(
        active: MediaSessionControllerHelper.ActiveSessionSnapshot?,
        albumArtBitmap: Bitmap?,
    ) {
        val track = active?.let {
            MusicTrack(
                title = it.title,
                artist = it.artist,
                album = it.album,
                elapsedLabel = it.elapsedLabel,
                durationLabel = it.durationLabel,
                progress = it.progress,
                isLiveSession = true,
            )
        } ?: MusicTrack(
            title = "No Music",
            artist = "Tap to play",
            album = "",
            elapsedLabel = "0:00",
            durationLabel = "0:00",
            progress = 0f,
        )
        VinylMusicWidgetContent(
            track = track,
            albumArtBitmap = albumArtBitmap,
            isPlaying = active?.isPlaying ?: false,
        )
    }
}

@Composable
fun VinylMusicWidgetContent(
    track: MusicTrack = SAMPLE_MUSIC_QUEUE.first(),
    albumArtBitmap: Bitmap? = null,
    isPlaying: Boolean = true,
    hasNotificationAccess: Boolean = true,
    livePackageName: String? = null,
) {
    val context = LocalContext.current
    val size = LocalSize.current
    val isWide = size.width >= 240.dp

    val openAction = if (hasNotificationAccess) {
        actionStartActivity(
            WidgetLaunchTrampolineActivity.createIntent(
                context = context,
                target = WidgetLaunchTrampolineActivity.TARGET_MUSIC,
                packageName = livePackageName,
            ),
        )
    } else {
        actionStartActivity(
            WidgetLaunchTrampolineActivity.createIntent(
                context = context,
                target = WidgetLaunchTrampolineActivity.TARGET_NOTIFICATION_ACCESS,
            ),
        )
    }

    if (isWide) {
        // 4x2 Arched/Vinyl Card
        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .background(GlanceTheme.colors.secondaryContainer)
                .cornerRadius(28.dp)
                .clickable(openAction)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val discSize = (size.height - 28.dp).coerceIn(88.dp, 120.dp)
            VinylDiscArt(
                albumArtBitmap = albumArtBitmap,
                discSize = discSize,
                title = track.title,
            )

            Spacer(modifier = GlanceModifier.width(14.dp))

            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = track.title,
                    style = TextStyle(
                        color = GlanceTheme.colors.onSecondaryContainer,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = track.artist,
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )

                Spacer(modifier = GlanceModifier.height(8.dp))

                LinearProgressIndicator(
                    progress = track.progress.coerceIn(0f, 1f),
                    color = GlanceTheme.colors.primary,
                    backgroundColor = GlanceTheme.colors.surfaceVariant,
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(5.dp),
                )

                Spacer(modifier = GlanceModifier.height(10.dp))

                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = GlanceModifier
                            .size(36.dp)
                            .background(GlanceTheme.colors.surface)
                            .cornerRadius(18.dp)
                            .clickable(actionRunCallback<PreviousTrackMusicAction>()),
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_music_prev),
                            contentDescription = "Previous",
                            colorFilter = ColorFilter.tint(GlanceTheme.colors.onSurface),
                            modifier = GlanceModifier.size(18.dp),
                        )
                    }

                    Spacer(modifier = GlanceModifier.width(8.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = GlanceModifier
                            .defaultWeight()
                            .height(36.dp)
                            .background(GlanceTheme.colors.primaryContainer)
                            .cornerRadius(18.dp)
                            .clickable(actionRunCallback<PlayPauseMusicAction>()),
                    ) {
                        Image(
                            provider = ImageProvider(if (isPlaying) R.drawable.ic_music_pause else R.drawable.ic_music_play),
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer),
                            modifier = GlanceModifier.size(20.dp),
                        )
                    }

                    Spacer(modifier = GlanceModifier.width(8.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = GlanceModifier
                            .size(36.dp)
                            .background(GlanceTheme.colors.surface)
                            .cornerRadius(18.dp)
                            .clickable(actionRunCallback<NextTrackMusicAction>()),
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_music_next),
                            contentDescription = "Next",
                            colorFilter = ColorFilter.tint(GlanceTheme.colors.onSurface),
                            modifier = GlanceModifier.size(18.dp),
                        )
                    }
                }
            }
        }
    } else {
        // 2x2 Circular Vinyl Disc
        val discSize = size.width.coerceAtMost(size.height)
        Box(
            contentAlignment = Alignment.Center,
            modifier = GlanceModifier.fillMaxSize(),
        ) {
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = GlanceModifier
                    .size(discSize)
                    .appWidgetBackground()
                    .background(GlanceTheme.colors.tertiaryContainer)
                    .cornerRadius(discSize / 2)
                    .clickable(openAction),
            ) {
                if (albumArtBitmap != null) {
                    Image(
                        provider = ImageProvider(albumArtBitmap),
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .cornerRadius(discSize / 2),
                    )
                }

                // Center spindle & track overlay when no art
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(bottom = 36.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = GlanceModifier.padding(horizontal = 16.dp),
                    ) {
                        if (albumArtBitmap == null) {
                            Image(
                                provider = ImageProvider(R.drawable.ic_music_note),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(GlanceTheme.colors.onTertiaryContainer),
                                modifier = GlanceModifier.size(28.dp),
                            )
                            Spacer(modifier = GlanceModifier.height(4.dp))
                        }
                        Box(
                            modifier = GlanceModifier
                                .background(GlanceTheme.colors.surface)
                                .cornerRadius(12.dp)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = track.title,
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Floating bottom transport pill
                Row(
                    modifier = GlanceModifier
                        .padding(bottom = 12.dp)
                        .background(GlanceTheme.colors.primaryContainer)
                        .cornerRadius(22.dp)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_music_prev),
                        contentDescription = "Previous",
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer),
                        modifier = GlanceModifier
                            .size(20.dp)
                            .clickable(actionRunCallback<PreviousTrackMusicAction>()),
                    )
                    Spacer(modifier = GlanceModifier.width(12.dp))
                    Image(
                        provider = ImageProvider(if (isPlaying) R.drawable.ic_music_pause else R.drawable.ic_music_play),
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer),
                        modifier = GlanceModifier
                            .size(24.dp)
                            .clickable(actionRunCallback<PlayPauseMusicAction>()),
                    )
                    Spacer(modifier = GlanceModifier.width(12.dp))
                    Image(
                        provider = ImageProvider(R.drawable.ic_music_next),
                        contentDescription = "Next",
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer),
                        modifier = GlanceModifier
                            .size(20.dp)
                            .clickable(actionRunCallback<NextTrackMusicAction>()),
                    )
                }
            }
        }
    }
}

@Composable
private fun VinylDiscArt(
    albumArtBitmap: Bitmap?,
    discSize: androidx.compose.ui.unit.Dp,
    title: String,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = GlanceModifier
            .size(discSize)
            .background(GlanceTheme.colors.tertiaryContainer)
            .cornerRadius(discSize / 2),
    ) {
        if (albumArtBitmap != null) {
            Image(
                provider = ImageProvider(albumArtBitmap),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(discSize / 2),
            )
        } else {
            Image(
                provider = ImageProvider(R.drawable.ic_music_note),
                contentDescription = title,
                colorFilter = ColorFilter.tint(GlanceTheme.colors.onTertiaryContainer),
                modifier = GlanceModifier.size(36.dp),
            )
        }

        // Vinyl center spindle dot
        Box(
            modifier = GlanceModifier
                .size(18.dp)
                .background(GlanceTheme.colors.secondaryContainer)
                .cornerRadius(9.dp),
        ) {}
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
fun VinylMusicWidgetPreview() {
    MaterialYouGlanceTheme {
        VinylMusicWidgetContent()
    }
}
