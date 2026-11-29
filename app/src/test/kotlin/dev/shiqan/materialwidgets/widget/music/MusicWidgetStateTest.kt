package dev.shiqan.materialwidgets.widget.music

import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicWidgetStateTest {

    @Test
    fun formatDurationMsFormatsMinutesAndSecondsWithZeroPadding() {
        assertEquals("0:00", MediaSessionControllerHelper.formatDurationMs(0L))
        assertEquals("0:00", MediaSessionControllerHelper.formatDurationMs(-1_500L))
        assertEquals("0:05", MediaSessionControllerHelper.formatDurationMs(5_000L))
        assertEquals("0:59", MediaSessionControllerHelper.formatDurationMs(59_999L))
        assertEquals("1:00", MediaSessionControllerHelper.formatDurationMs(60_000L))
        assertEquals("1:05", MediaSessionControllerHelper.formatDurationMs(65_000L))
        assertEquals("61:01", MediaSessionControllerHelper.formatDurationMs(3_661_000L))
    }

    @Test
    fun sampleMusicQueueContainsValidTracks() {
        assertTrue(SAMPLE_MUSIC_QUEUE.isNotEmpty())
        for (track in SAMPLE_MUSIC_QUEUE) {
            assertTrue(track.title.isNotBlank())
            assertTrue(track.artist.isNotBlank())
            assertTrue(track.album.isNotBlank())
            assertTrue(track.elapsedLabel.isNotBlank())
            assertTrue(track.durationLabel.isNotBlank())
            assertTrue(track.progress in 0f..1f)
            assertFalse(track.isLiveSession)
        }
    }

    @Test
    fun musicAppWidgetResolveTrackFromPrefsShowsMissingPermissionWhenAccessDisabled() {
        val prefsWithSampleAndLive = preferencesOf(
            MusicAppWidget.KEY_TRACK_INDEX to 1,
            MusicAppWidget.KEY_HAS_LIVE_SESSION to true,
            MusicAppWidget.KEY_LIVE_TITLE to "Starboy",
            MusicAppWidget.KEY_LIVE_ARTIST to "The Weeknd",
        )
        val resolved = MusicAppWidget.resolveTrackFromPrefs(
            prefs = prefsWithSampleAndLive,
            hasNotificationAccess = false,
        )
        assertEquals("Missing permission", resolved.title)
        assertEquals("Enable Notification Access", resolved.artist)
        assertEquals(0f, resolved.progress, 0.001f)
        assertFalse(resolved.isLiveSession)
    }

    @Test
    fun musicAppWidgetResolveTrackFromPrefsShowsIdleStateWhenNoLiveSession() {
        val resolved = MusicAppWidget.resolveTrackFromPrefs(
            prefs = preferencesOf(MusicAppWidget.KEY_TRACK_INDEX to 1),
            hasNotificationAccess = true,
        )
        assertEquals("No Music Playing", resolved.title)
        assertEquals("Tap to open Spotify", resolved.artist)
        assertFalse(resolved.isLiveSession)
    }

    @Test
    fun musicAppWidgetResolveTrackFromPrefsUsesLiveSessionWhenPresent() {
        val prefs = preferencesOf(
            MusicAppWidget.KEY_HAS_LIVE_SESSION to true,
            MusicAppWidget.KEY_LIVE_TITLE to "Starboy",
            MusicAppWidget.KEY_LIVE_ARTIST to "The Weeknd",
            MusicAppWidget.KEY_LIVE_ALBUM to "Starboy",
            MusicAppWidget.KEY_LIVE_ELAPSED to "1:20",
            MusicAppWidget.KEY_LIVE_DURATION to "3:50",
            MusicAppWidget.KEY_LIVE_PROGRESS to 0.35f,
        )

        val resolved = MusicAppWidget.resolveTrackFromPrefs(prefs)
        assertEquals("Starboy", resolved.title)
        assertEquals("The Weeknd", resolved.artist)
        assertEquals("Starboy", resolved.album)
        assertEquals("1:20", resolved.elapsedLabel)
        assertEquals("3:50", resolved.durationLabel)
        assertEquals(0.35f, resolved.progress, 0.001f)
        assertTrue(resolved.isLiveSession)
    }

    @Test
    fun musicAppWidgetResolveTrackFromPrefsShowsIdleWhenLiveTitleBlank() {
        val prefs = preferencesOf(
            MusicAppWidget.KEY_HAS_LIVE_SESSION to true,
            MusicAppWidget.KEY_LIVE_TITLE to "   ",
            MusicAppWidget.KEY_TRACK_INDEX to 2,
        )
        val resolved = MusicAppWidget.resolveTrackFromPrefs(prefs)
        assertEquals("No Music Playing", resolved.title)
        assertFalse(resolved.isLiveSession)
    }

    @Test
    fun musicPillResolveTitleAndSubtitleHandlesPermissionIdleAndLiveStates() {
        assertEquals(
            "Missing permission" to "Tap to enable notifications",
            MusicPillAppWidget.resolveTitleAndSubtitleFromPrefs(
                prefs = emptyPreferences(),
                hasNotificationAccess = false,
            ),
        )

        assertEquals(
            "No Music Playing" to "Tap to open Spotify",
            MusicPillAppWidget.resolveTitleAndSubtitleFromPrefs(emptyPreferences()),
        )

        val samplePrefs = preferencesOf(MusicAppWidget.KEY_TRACK_INDEX to 1)
        assertEquals(
            "No Music Playing" to "Tap to open Spotify",
            MusicPillAppWidget.resolveTitleAndSubtitleFromPrefs(samplePrefs),
        )

        val livePrefs = preferencesOf(
            MusicAppWidget.KEY_HAS_LIVE_SESSION to true,
            MusicAppWidget.KEY_LIVE_TITLE to "Nights",
            MusicAppWidget.KEY_LIVE_ARTIST to "Frank Ocean",
        )
        assertEquals(
            "Nights" to "Frank Ocean",
            MusicPillAppWidget.resolveTitleAndSubtitleFromPrefs(livePrefs),
        )
    }

    @Test
    fun musicMinimalPillResolveTitleHandlesPermissionIdleAndLiveStates() {
        assertEquals(
            "No permission",
            MusicMinimalPillAppWidget.resolveTitleFromPrefs(
                prefs = emptyPreferences(),
                hasNotificationAccess = false,
            ),
        )

        assertEquals(
            "No Music",
            MusicMinimalPillAppWidget.resolveTitleFromPrefs(emptyPreferences()),
        )

        val samplePrefs = preferencesOf(MusicAppWidget.KEY_TRACK_INDEX to 1)
        assertEquals(
            "No Music",
            MusicMinimalPillAppWidget.resolveTitleFromPrefs(samplePrefs),
        )

        val livePrefs = preferencesOf(
            MusicAppWidget.KEY_HAS_LIVE_SESSION to true,
            MusicAppWidget.KEY_LIVE_TITLE to "Nights",
        )
        assertEquals(
            "Nights",
            MusicMinimalPillAppWidget.resolveTitleFromPrefs(livePrefs),
        )
    }
}
