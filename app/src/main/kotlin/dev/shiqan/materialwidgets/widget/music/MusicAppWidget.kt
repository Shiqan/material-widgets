package dev.shiqan.materialwidgets.widget.music

import android.content.Context
import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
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
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import dev.shiqan.materialwidgets.R
import dev.shiqan.materialwidgets.widget.theme.MaterialYouGlanceTheme
import dev.shiqan.materialwidgets.widget.util.WidgetLaunchTrampolineActivity
import dev.shiqan.materialwidgets.widget.util.decodeDownsampledWidgetBitmap
import dev.shiqan.materialwidgets.widget.util.downsampleBitmapForWidget
import dev.shiqan.materialwidgets.widget.util.isPreviewPin
import dev.shiqan.materialwidgets.widget.util.scallopedBackground
import dev.shiqan.materialwidgets.widget.util.showWidgetErrorFallback
import kotlinx.coroutines.delay
import java.io.File

data class MusicTrack(
    val title: String,
    val artist: String,
    val album: String,
    val elapsedLabel: String,
    val durationLabel: String,
    val progress: Float,
    val isLiveSession: Boolean = false,
)

val SAMPLE_MUSIC_QUEUE = listOf(
    MusicTrack(
        title = "Midnight City",
        artist = "M83",
        album = "Hurry Up, We're Dreaming",
        elapsedLabel = "2:14",
        durationLabel = "4:03",
        progress = 0.55f,
    ),
    MusicTrack(
        title = "Veridis Quo",
        artist = "Daft Punk",
        album = "Discovery",
        elapsedLabel = "3:42",
        durationLabel = "5:45",
        progress = 0.64f,
    ),
    MusicTrack(
        title = "Everything In Its Right Place",
        artist = "Radiohead",
        album = "Kid A",
        elapsedLabel = "1:28",
        durationLabel = "4:11",
        progress = 0.35f,
    ),
)

class MusicAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MusicAppWidget()
}

abstract class BaseMusicAppWidget(
    private val maxArtDp: Int,
    previewSize: DpSize,
    private val errorMessage: String,
) : GlanceAppWidget() {
    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Exact
    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(previewSize))

    @Composable
    protected abstract fun MusicContent(
        prefs: Preferences,
        albumArtBitmap: Bitmap?,
        hasNotificationAccess: Boolean,
    )

    @Composable
    protected abstract fun MusicPreviewContent(
        active: MediaSessionControllerHelper.ActiveSessionSnapshot?,
        albumArtBitmap: Bitmap?,
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        if (isPreviewPin(context, id)) {
            providePreviewContent(context)
            return
        }

        val hasNotificationAccess = MediaSessionControllerHelper.isNotificationListenerEnabled(context)
        if (hasNotificationAccess) {
            // Attempt an initial sync from any active system MediaSession (e.g. Spotify, YouTube Music)
            MediaSessionControllerHelper.syncFromActiveSession(context)
        }

        val artFile = File(context.filesDir, MediaSessionControllerHelper.ALBUM_ART_FILENAME)
        var cachedRevision = -1
        var cachedAlbumArt: Bitmap? = if (hasNotificationAccess) decodeArt(context, artFile) else null

        provideContent {
            val prefs = currentState<Preferences>()
            val hasArt = prefs[MusicAppWidget.KEY_HAS_ALBUM_ART] ?: false
            val revision = prefs[MusicAppWidget.KEY_ART_REVISION] ?: 0

            if (revision != cachedRevision) {
                cachedRevision = revision
                cachedAlbumArt = if (hasNotificationAccess && hasArt) decodeArt(context, artFile) else null
            }

            MaterialYouGlanceTheme {
                MusicContent(
                    prefs = prefs,
                    albumArtBitmap = cachedAlbumArt,
                    hasNotificationAccess = hasNotificationAccess,
                )
            }
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        providePreviewContent(context)
    }

    private suspend fun providePreviewContent(context: Context) {
        val active = MediaSessionControllerHelper.readActiveSessionSnapshot(context)
        val previewArt = downsampleBitmapForWidget(
            context = context,
            source = active?.albumArt,
            maxWidthDp = maxArtDp,
            maxHeightDp = maxArtDp,
        )
        provideContent {
            MaterialYouGlanceTheme {
                MusicPreviewContent(active = active, albumArtBitmap = previewArt)
            }
        }
    }

    private fun decodeArt(context: Context, artFile: File): Bitmap? =
        decodeDownsampledWidgetBitmap(
            context = context,
            sourceFile = artFile,
            distinctImageCount = 1,
            maxWidthDp = maxArtDp,
            maxHeightDp = maxArtDp,
            config = Bitmap.Config.RGB_565,
        )

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable,
    ) {
        showWidgetErrorFallback(context, appWidgetId, errorMessage)
    }
}

class MusicAppWidget : BaseMusicAppWidget(
    maxArtDp = 128,
    previewSize = DpSize(280.dp, 140.dp),
    errorMessage = "Music widget error",
) {
    @Composable
    override fun MusicContent(
        prefs: Preferences,
        albumArtBitmap: Bitmap?,
        hasNotificationAccess: Boolean,
    ) {
        val track = resolveTrackFromPrefs(prefs, hasNotificationAccess = hasNotificationAccess)

        MusicWidgetContent(
            track = track,
            albumArtBitmap = albumArtBitmap,
            isPlaying = if (hasNotificationAccess) prefs[KEY_IS_PLAYING] ?: false else false,
            isFavorite = prefs[KEY_IS_FAVORITE] ?: false,
            hasNotificationAccess = hasNotificationAccess,
            livePackageName = prefs[KEY_LIVE_PACKAGE],
        )
    }

    @Composable
    override fun MusicPreviewContent(
        active: MediaSessionControllerHelper.ActiveSessionSnapshot?,
        albumArtBitmap: Bitmap?,
    ) {
        val track = if (active != null) {
            MusicTrack(
                title = active.title,
                artist = active.artist,
                album = active.album,
                elapsedLabel = active.elapsedLabel,
                durationLabel = active.durationLabel,
                progress = active.progress,
                isLiveSession = true,
            )
        } else {
            SAMPLE_MUSIC_QUEUE.first()
        }
        MusicWidgetContent(
            track = track,
            albumArtBitmap = albumArtBitmap,
            isPlaying = active?.isPlaying ?: true,
            isFavorite = false,
        )
    }

    companion object {
        val KEY_TRACK_INDEX = intPreferencesKey("music_track_index")
        val KEY_IS_PLAYING = booleanPreferencesKey("music_is_playing")
        val KEY_IS_FAVORITE = booleanPreferencesKey("music_is_favorite")

        val KEY_HAS_LIVE_SESSION = booleanPreferencesKey("music_has_live_session")
        val KEY_LIVE_TITLE = stringPreferencesKey("music_live_title")
        val KEY_LIVE_ARTIST = stringPreferencesKey("music_live_artist")
        val KEY_LIVE_ALBUM = stringPreferencesKey("music_live_album")
        val KEY_LIVE_ELAPSED = stringPreferencesKey("music_live_elapsed")
        val KEY_LIVE_DURATION = stringPreferencesKey("music_live_duration")
        val KEY_LIVE_PROGRESS = floatPreferencesKey("music_live_progress")
        val KEY_LIVE_PACKAGE = stringPreferencesKey("music_live_package")
        val KEY_HAS_ALBUM_ART = booleanPreferencesKey("music_has_album_art")
        val KEY_ART_REVISION = intPreferencesKey("music_art_revision")

        internal fun resolveTrackFromPrefs(
            prefs: Preferences,
            hasNotificationAccess: Boolean = true,
        ): MusicTrack {
            if (!hasNotificationAccess) {
                return MusicTrack(
                    title = "Missing permission",
                    artist = "Enable Notification Access",
                    album = "",
                    elapsedLabel = "--:--",
                    durationLabel = "--:--",
                    progress = 0f,
                    isLiveSession = false,
                )
            }
            val hasLive = prefs[KEY_HAS_LIVE_SESSION] ?: false
            return if (hasLive && !prefs[KEY_LIVE_TITLE].isNullOrBlank()) {
                MusicTrack(
                    title = prefs[KEY_LIVE_TITLE] ?: "Unknown Track",
                    artist = prefs[KEY_LIVE_ARTIST] ?: "Unknown Artist",
                    album = prefs[KEY_LIVE_ALBUM] ?: "",
                    elapsedLabel = prefs[KEY_LIVE_ELAPSED] ?: "0:00",
                    durationLabel = prefs[KEY_LIVE_DURATION] ?: "--:--",
                    progress = prefs[KEY_LIVE_PROGRESS] ?: 0f,
                    isLiveSession = true,
                )
            } else {
                MusicTrack(
                    title = "No Music Playing",
                    artist = "Tap to open Spotify",
                    album = "",
                    elapsedLabel = "0:00",
                    durationLabel = "--:--",
                    progress = 0f,
                    isLiveSession = false,
                )
            }
        }
    }
}

private suspend fun dispatchMusicTransportAction(
    context: Context,
    glanceId: GlanceId,
    syncDelayMs: Long,
    dispatchControl: (Context) -> Boolean,
    updateFallbackPrefs: (MutablePreferences) -> Unit,
) {
    if (!MediaSessionControllerHelper.isNotificationListenerEnabled(context)) {
        MediaSessionControllerHelper.refreshAllMusicWidgets(context)
        return
    }
    val hasController = MediaSessionControllerHelper.getPrimaryMediaController(context) != null
    dispatchControl(context)
    if (hasController) {
        delay(syncDelayMs)
        if (MediaSessionControllerHelper.syncFromActiveSession(context)) return
    }
    updateAppWidgetState(context, glanceId, updateFallbackPrefs)
    MusicAppWidget().update(context, glanceId)
    MusicPillAppWidget().update(context, glanceId)
    MusicMinimalPillAppWidget().update(context, glanceId)
    MusicMinimalPillReverseAppWidget().update(context, glanceId)
    VinylMusicAppWidget().update(context, glanceId)
}

class PlayPauseMusicAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        dispatchMusicTransportAction(
            context = context,
            glanceId = glanceId,
            syncDelayMs = 250,
            dispatchControl = MediaSessionControllerHelper::togglePlayPause,
        ) { prefs ->
            val current = prefs[MusicAppWidget.KEY_IS_PLAYING] ?: true
            prefs[MusicAppWidget.KEY_IS_PLAYING] = !current
        }
    }
}

class NextTrackMusicAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        dispatchMusicTransportAction(
            context = context,
            glanceId = glanceId,
            syncDelayMs = 350,
            dispatchControl = MediaSessionControllerHelper::skipToNext,
        ) { prefs ->
            val current = prefs[MusicAppWidget.KEY_TRACK_INDEX] ?: 0
            prefs[MusicAppWidget.KEY_TRACK_INDEX] = (current + 1).mod(SAMPLE_MUSIC_QUEUE.size)
            prefs[MusicAppWidget.KEY_IS_PLAYING] = true
        }
    }
}

class PreviousTrackMusicAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        dispatchMusicTransportAction(
            context = context,
            glanceId = glanceId,
            syncDelayMs = 350,
            dispatchControl = MediaSessionControllerHelper::skipToPrevious,
        ) { prefs ->
            val current = prefs[MusicAppWidget.KEY_TRACK_INDEX] ?: 0
            prefs[MusicAppWidget.KEY_TRACK_INDEX] = (current - 1).mod(SAMPLE_MUSIC_QUEUE.size)
            prefs[MusicAppWidget.KEY_IS_PLAYING] = true
        }
    }
}

class ToggleFavoriteMusicAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = prefs[MusicAppWidget.KEY_IS_FAVORITE] ?: false
            prefs[MusicAppWidget.KEY_IS_FAVORITE] = !current
        }
        MusicAppWidget().update(context, glanceId)
    }
}

@Composable
fun MusicWidgetContent(
    track: MusicTrack,
    albumArtBitmap: Bitmap? = null,
    isPlaying: Boolean = true,
    isFavorite: Boolean = false,
    hasNotificationAccess: Boolean = true,
    livePackageName: String? = null,
) {
    val size = LocalSize.current
    val context = LocalContext.current
    val openAppAction = actionStartActivity(
        WidgetLaunchTrampolineActivity.createIntent(
            context = context,
            target = if (hasNotificationAccess) {
                WidgetLaunchTrampolineActivity.TARGET_MUSIC
            } else {
                WidgetLaunchTrampolineActivity.TARGET_NOTIFICATION_ACCESS
            },
            packageName = if (hasNotificationAccess) livePackageName else null,
        ),
    )
    val playPauseIcon = if (isPlaying) R.drawable.ic_music_pause else R.drawable.ic_music_play
    val favoriteIcon = if (isFavorite) R.drawable.ic_music_heart_filled else R.drawable.ic_music_heart_outline
    val containerColor = if (hasNotificationAccess) {
        GlanceTheme.colors.primaryContainer
    } else {
        GlanceTheme.colors.errorContainer
    }
    val titleColor = if (hasNotificationAccess) {
        GlanceTheme.colors.onPrimaryContainer
    } else {
        GlanceTheme.colors.onErrorContainer
    }
    val subtitleColor = if (hasNotificationAccess) {
        GlanceTheme.colors.primary
    } else {
        GlanceTheme.colors.onErrorContainer
    }

    if (size.width >= 240.dp) {
        // Expressive 4x2 Material You Media Player Widget
        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .background(containerColor)
                .cornerRadius(28.dp)
                .clickable(openAppAction)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val artSize = (size.height - 28.dp).coerceAtMost(112.dp)
            if (albumArtBitmap != null && hasNotificationAccess) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = GlanceModifier
                        .size(artSize)
                        .cornerRadius(24.dp),
                ) {
                    Image(
                        provider = ImageProvider(albumArtBitmap),
                        contentDescription = track.album,
                        contentScale = ContentScale.Crop,
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .cornerRadius(24.dp),
                    )
                }
            } else {
                // Scalloped Vinyl / Album Art Medallion
                val medallionBg = if (hasNotificationAccess) {
                    GlanceTheme.colors.tertiaryContainer
                } else {
                    GlanceTheme.colors.error
                }
                val medallionIconBg = if (hasNotificationAccess) {
                    GlanceTheme.colors.primary
                } else {
                    GlanceTheme.colors.onError
                }
                val medallionIconTint = if (hasNotificationAccess) {
                    GlanceTheme.colors.onPrimary
                } else {
                    GlanceTheme.colors.error
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = GlanceModifier
                        .size(artSize)
                        .background(
                            imageProvider = ImageProvider(R.drawable.bg_scalloped_cookie),
                            colorFilter = ColorFilter.tint(medallionBg),
                        ),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = GlanceModifier
                            .size(44.dp)
                            .background(medallionIconBg)
                            .cornerRadius(22.dp),
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_music_note),
                            contentDescription = track.album,
                            colorFilter = ColorFilter.tint(medallionIconTint),
                            modifier = GlanceModifier.size(24.dp),
                        )
                    }
                }
            }

            Spacer(modifier = GlanceModifier.width(14.dp))

            // Track Info, Progress Bar, and Transport Controls
            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = track.title,
                            style = TextStyle(
                                color = titleColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            maxLines = 1,
                        )
                        val subtitle = if (track.album.isNotBlank()) {
                            "${track.artist} • ${track.album}"
                        } else {
                            track.artist
                        }
                        Text(
                            text = subtitle,
                            style = TextStyle(
                                color = subtitleColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 1,
                        )
                    }

                    if (hasNotificationAccess) {
                        Spacer(modifier = GlanceModifier.width(6.dp))

                        MusicCircleIconButton(
                            iconRes = favoriteIcon,
                            contentDescription = "Favorite track",
                            containerColor = GlanceTheme.colors.secondaryContainer,
                            contentColor = if (isFavorite) GlanceTheme.colors.tertiary else GlanceTheme.colors.onSecondaryContainer,
                            buttonSize = 34.dp,
                            iconSize = 18.dp,
                            onClick = actionRunCallback<ToggleFavoriteMusicAction>(),
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.height(8.dp))

                LinearProgressIndicator(
                    progress = track.progress,
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .cornerRadius(3.dp),
                    color = if (hasNotificationAccess) GlanceTheme.colors.primary else GlanceTheme.colors.error,
                    backgroundColor = GlanceTheme.colors.surfaceVariant,
                )

                Spacer(modifier = GlanceModifier.height(8.dp))

                if (hasNotificationAccess) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${track.elapsedLabel} / ${track.durationLabel}",
                            style = TextStyle(
                                color = titleColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            modifier = GlanceModifier.defaultWeight(),
                        )

                        MusicCircleIconButton(
                            iconRes = R.drawable.ic_music_prev,
                            contentDescription = "Previous track",
                            containerColor = GlanceTheme.colors.secondaryContainer,
                            contentColor = GlanceTheme.colors.onSecondaryContainer,
                            buttonSize = 36.dp,
                            iconSize = 20.dp,
                            onClick = actionRunCallback<PreviousTrackMusicAction>(),
                        )

                        Spacer(modifier = GlanceModifier.width(8.dp))

                        // Expressive Pill Play/Pause FAB
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = GlanceModifier
                                .width(52.dp)
                                .height(36.dp)
                                .background(GlanceTheme.colors.primary)
                                .cornerRadius(18.dp)
                                .clickable(actionRunCallback<PlayPauseMusicAction>()),
                        ) {
                            Image(
                                provider = ImageProvider(playPauseIcon),
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimary),
                                modifier = GlanceModifier.size(22.dp),
                            )
                        }

                        Spacer(modifier = GlanceModifier.width(8.dp))

                        MusicCircleIconButton(
                            iconRes = R.drawable.ic_music_next,
                            contentDescription = "Next track",
                            containerColor = GlanceTheme.colors.secondaryContainer,
                            contentColor = GlanceTheme.colors.onSecondaryContainer,
                            buttonSize = 36.dp,
                            iconSize = 20.dp,
                            onClick = actionRunCallback<NextTrackMusicAction>(),
                        )
                    }
                } else {
                    Text(
                        text = "Tap to grant permission",
                        style = TextStyle(
                            color = titleColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    } else {
        // Compact 2x2 Material You Mini Media Controller
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .background(containerColor)
                .cornerRadius(28.dp)
                .clickable(openAppAction)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (albumArtBitmap != null && hasNotificationAccess) {
                    Image(
                        provider = ImageProvider(albumArtBitmap),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = GlanceModifier
                            .size(40.dp)
                            .cornerRadius(14.dp),
                    )
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = GlanceModifier
                            .size(40.dp)
                            .background(
                                imageProvider = ImageProvider(R.drawable.bg_scalloped_cookie),
                                colorFilter = ColorFilter.tint(
                                    if (hasNotificationAccess) GlanceTheme.colors.tertiaryContainer else GlanceTheme.colors.error,
                                ),
                            ),
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.ic_music_note),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(
                                if (hasNotificationAccess) GlanceTheme.colors.onTertiaryContainer else GlanceTheme.colors.onError,
                            ),
                            modifier = GlanceModifier.size(20.dp),
                        )
                    }
                }

                if (hasNotificationAccess) {
                    Spacer(modifier = GlanceModifier.defaultWeight())

                    MusicCircleIconButton(
                        iconRes = favoriteIcon,
                        contentDescription = "Favorite",
                        containerColor = GlanceTheme.colors.secondaryContainer,
                        contentColor = if (isFavorite) GlanceTheme.colors.tertiary else GlanceTheme.colors.onSecondaryContainer,
                        buttonSize = 32.dp,
                        iconSize = 16.dp,
                        onClick = actionRunCallback<ToggleFavoriteMusicAction>(),
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            Text(
                text = track.title,
                style = TextStyle(
                    color = titleColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Text(
                text = track.artist,
                style = TextStyle(
                    color = subtitleColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
            )

            Spacer(modifier = GlanceModifier.defaultWeight())

            if (hasNotificationAccess) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MusicCircleIconButton(
                        iconRes = R.drawable.ic_music_prev,
                        contentDescription = "Previous",
                        containerColor = GlanceTheme.colors.secondaryContainer,
                        contentColor = GlanceTheme.colors.onSecondaryContainer,
                        buttonSize = 32.dp,
                        iconSize = 18.dp,
                        onClick = actionRunCallback<PreviousTrackMusicAction>(),
                    )

                    Spacer(modifier = GlanceModifier.width(6.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = GlanceModifier
                            .defaultWeight()
                            .height(32.dp)
                            .background(GlanceTheme.colors.primary)
                            .cornerRadius(16.dp)
                            .clickable(actionRunCallback<PlayPauseMusicAction>()),
                    ) {
                        Image(
                            provider = ImageProvider(playPauseIcon),
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimary),
                            modifier = GlanceModifier.size(18.dp),
                        )
                    }

                    Spacer(modifier = GlanceModifier.width(6.dp))

                    MusicCircleIconButton(
                        iconRes = R.drawable.ic_music_next,
                        contentDescription = "Next",
                        containerColor = GlanceTheme.colors.secondaryContainer,
                        contentColor = GlanceTheme.colors.onSecondaryContainer,
                        buttonSize = 32.dp,
                        iconSize = 18.dp,
                        onClick = actionRunCallback<NextTrackMusicAction>(),
                    )
                }
            } else {
                Text(
                    text = "Tap to grant permission",
                    style = TextStyle(
                        color = titleColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MusicCircleIconButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    containerColor: ColorProvider,
    contentColor: ColorProvider,
    buttonSize: Dp,
    iconSize: Dp,
    onClick: Action,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = GlanceModifier
            .size(buttonSize)
            .background(containerColor)
            .cornerRadius(buttonSize / 2)
            .clickable(onClick),
    ) {
        Image(
            provider = ImageProvider(iconRes),
            contentDescription = contentDescription,
            colorFilter = ColorFilter.tint(contentColor),
            modifier = GlanceModifier.size(iconSize),
        )
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 280, heightDp = 140)
@Preview(widthDp = 155, heightDp = 155)
@Composable
fun MusicWidgetPreview() {
    MaterialYouGlanceTheme {
        MusicWidgetContent(track = SAMPLE_MUSIC_QUEUE.first(), isPlaying = true, isFavorite = true)
    }
}
