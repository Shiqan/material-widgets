package dev.shiqan.materialwidgets.widget.toggles

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuickToggleStyleTest {

    @Test
    fun defaultStyleIsRoundCircle() {
        assertEquals(QuickButtonStyle.ROUND, QuickButtonStyle.DEFAULT)
        assertEquals(QuickButtonShape.CIRCLE, QuickButtonStyle.ROUND.toShape())
    }

    @Test
    fun curvyStyleMapsToScallopShape() {
        assertEquals(QuickButtonShape.SCALLOP_8, QuickButtonStyle.CURVY.toShape())
    }

    @Test
    fun fromIdResolvesKnownIdsAndFallsBackToDefault() {
        assertEquals(QuickButtonStyle.ROUND, QuickButtonStyle.fromId("round"))
        assertEquals(QuickButtonStyle.CURVY, QuickButtonStyle.fromId("curvy"))
        assertEquals(QuickButtonStyle.DEFAULT, QuickButtonStyle.fromId(null))
        assertEquals(QuickButtonStyle.DEFAULT, QuickButtonStyle.fromId(""))
        assertEquals(QuickButtonStyle.DEFAULT, QuickButtonStyle.fromId("ROUND"))
        assertEquals(QuickButtonStyle.DEFAULT, QuickButtonStyle.fromId("unknown"))
    }

    @Test
    fun allButtonStylesHaveUniqueNonBlankIdsAndLabels() {
        val ids = QuickButtonStyle.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        for (style in QuickButtonStyle.entries) {
            assertTrue(style.id.isNotBlank())
            assertTrue(style.label.isNotBlank())
        }
    }

    @Test
    fun allQuickToggleTypesHaveUniquePreferenceKeys() {
        val keys = QuickToggleType.entries.map { it.prefKey }
        assertEquals(9, keys.size)
        assertEquals(keys.size, keys.toSet().size)
        for (key in keys) {
            assertTrue(key.startsWith("style_"))
        }
    }
}
