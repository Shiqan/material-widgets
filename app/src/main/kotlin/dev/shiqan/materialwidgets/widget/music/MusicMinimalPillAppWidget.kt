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
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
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
import dev.shiqan.materialwidgets.widget.util.WidgetLaunchTrampolineActivity

class MusicMinimalPillAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MusicMinimalPillAppWidget()
}

class MusicMinimalPillReverseAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MusicMinimalPillReverseAppWidget()
}

/**
 * Shared base for the 2x1 Minimal Music Pill widgets matching the Storage / RAM pill silhouette:
 * - Rounded `secondaryContainer` capsule
 * - Play/Pause icon button on one side
 * - Flush `tertiaryContainer` pill displaying the active track title on the other side (tap to skip next)
 */
abstract class BaseMusicMinimalPillAppWidget(
    private val pillOnLeft: Boolean,
) : BaseMusicAppWidget(
    maxArtDp = 48,
    previewSize = DpSize(190.dp, 76.dp),
    errorMessage = "Minimal music pill widget error",
) {
    @Composable
    override fun MusicContent(
        prefs: Preferences,
        albumArtBitmap: Bitmap?,
        hasNotificationAccess: Boolean,
    ) {
        val isPlaying = if (hasNotificationAccess) prefs[MusicAppWidget.KEY_IS_PLAYING] ?: false else false
        val title = MusicMinimalPillAppWidget.resolveTitleFromPrefs(
            prefs = prefs,
            hasNotificationAccess = hasNotificationAccess,
        )

        MusicMinimalPillWidgetContent(
            title = title,
            isPlaying = isPlaying,
            pillOnLeft = pillOnLeft,
            hasNotificationAccess = hasNotificationAccess,
            livePackageName = prefs[MusicAppWidget.KEY_LIVE_PACKAGE],
        )
    }

    @Composable
    override fun MusicPreviewContent(
        active: MediaSessionControllerHelper.ActiveSessionSnapshot?,
        albumArtBitmap: Bitmap?,
    ) {
        MusicMinimalPillWidgetContent(
            title = active?.title ?: "No Music",
            isPlaying = active?.isPlaying ?: false,
            pillOnLeft = pillOnLeft,
        )
    }
}

class MusicMinimalPillAppWidget : BaseMusicMinimalPillAppWidget(pillOnLeft = false) {
    internal companion object {
        fun resolveTitleFromPrefs(
            prefs: Preferences,
            hasNotificationAccess: Boolean = true,
        ): String {
            if (!hasNotificationAccess) return "No permission"
            val hasLive = prefs[MusicAppWidget.KEY_HAS_LIVE_SESSION] ?: false
            val liveTitle = prefs[MusicAppWidget.KEY_LIVE_TITLE]

            return when {
                hasLive && !liveTitle.isNullOrBlank() -> liveTitle
                else -> "No Music"
            }
        }
    }
}

class MusicMinimalPillReverseAppWidget : BaseMusicMinimalPillAppWidget(pillOnLeft = true)

@Composable
fun MusicMinimalPillWidgetContent(
    title: String,
    isPlaying: Boolean = false,
    pillOnLeft: Boolean = false,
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
    val pillHeight = (size.height * 0.56f).coerceIn(34.dp, 54.dp)
    val iconSlotWidth = (size.width * 0.30f).coerceIn(48.dp, 64.dp)
    val playPauseIcon = if (isPlaying) R.drawable.ic_music_pause else R.drawable.ic_music_play
    val pillDrawableRes = if (pillOnLeft) R.drawable.bg_pill_flush_left else R.drawable.bg_pill_flush_right

    if (!hasNotificationAccess) {
        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .background(GlanceTheme.colors.errorContainer)
                .cornerRadius(24.dp)
                .clickable(openAppAction)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = TextStyle(
                    color = GlanceTheme.colors.onErrorContainer,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }
        return
    }

    val iconSlot: @Composable () -> Unit = {
        Box(
            contentAlignment = Alignment.Center,
            modifier = GlanceModifier
                .width(iconSlotWidth)
                .fillMaxHeight()
                .clickable(actionRunCallback<PlayPauseMusicAction>()),
        ) {
            Image(
                provider = ImageProvider(playPauseIcon),
                contentDescription = if (isPlaying) "Pause" else "Play",
                colorFilter = ColorFilter.tint(GlanceTheme.colors.primary),
                modifier = GlanceModifier.size(22.dp),
            )
        }
    }

    val pillSlot: @Composable (GlanceModifier) -> Unit = { weightModifier ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = weightModifier
                .height(pillHeight)
                .background(
                    imageProvider = ImageProvider(pillDrawableRes),
                    colorFilter = ColorFilter.tint(GlanceTheme.colors.tertiaryContainer),
                )
                .padding(horizontal = 14.dp)
                .clickable(openAppAction),
        ) {
            Text(
                text = title,
                style = TextStyle(
                    color = GlanceTheme.colors.onTertiaryContainer,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
            )
        }
    }

    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.secondaryContainer)
            .cornerRadius(24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (pillOnLeft) {
            pillSlot(GlanceModifier.defaultWeight())
            iconSlot()
        } else {
            iconSlot()
            pillSlot(GlanceModifier.defaultWeight())
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 190, heightDp = 76)
@Composable
fun MusicMinimalPillWidgetPreview() {
    MaterialYouGlanceTheme {
        MusicMinimalPillWidgetContent(
            title = "Midnight City",
            isPlaying = true,
            pillOnLeft = false,
        )
    }
}
