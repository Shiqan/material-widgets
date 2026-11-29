package dev.shiqan.materialwidgets.widget.system

import org.junit.Assert.assertEquals
import org.junit.Test

class StorageRamReaderTest {

    private val bytesPerGib = 1024L * 1024L * 1024L

    @Test
    fun computeUsageCalculatesHalfUsageAccurately() {
        val (usedGb, totalGb, percent) = StorageRamReader.computeUsage(
            totalBytes = 128L * bytesPerGib,
            availBytes = 64L * bytesPerGib,
        )

        assertEquals(64f, usedGb, 0.001f)
        assertEquals(128f, totalGb, 0.001f)
        assertEquals(50, percent)
    }

    @Test
    fun computeUsageHandlesZeroAndFullUsage() {
        val (zeroUsed, _, zeroPct) = StorageRamReader.computeUsage(
            totalBytes = 8L * bytesPerGib,
            availBytes = 8L * bytesPerGib,
        )
        assertEquals(0f, zeroUsed, 0.001f)
        assertEquals(0, zeroPct)

        val (fullUsed, fullTotal, fullPct) = StorageRamReader.computeUsage(
            totalBytes = 8L * bytesPerGib,
            availBytes = 0L,
        )
        assertEquals(8f, fullUsed, 0.001f)
        assertEquals(8f, fullTotal, 0.001f)
        assertEquals(100, fullPct)
    }

    @Test
    fun computeUsageClampsOutOfRangeInputsSafely() {
        val (clampedAvailUsed, _, clampedAvailPct) = StorageRamReader.computeUsage(
            totalBytes = 10L * bytesPerGib,
            availBytes = 20L * bytesPerGib,
        )
        assertEquals(0f, clampedAvailUsed, 0.001f)
        assertEquals(0, clampedAvailPct)

        val (negAvailUsed, _, negAvailPct) = StorageRamReader.computeUsage(
            totalBytes = 10L * bytesPerGib,
            availBytes = -500L,
        )
        assertEquals(10f, negAvailUsed, 0.001f)
        assertEquals(100, negAvailPct)

        val (zeroTotalUsed, zeroTotalGb, zeroTotalPct) = StorageRamReader.computeUsage(
            totalBytes = 0L,
            availBytes = 0L,
        )
        assertEquals(1f / bytesPerGib.toFloat(), zeroTotalGb, 1e-6f)
        assertEquals(1f / bytesPerGib.toFloat(), zeroTotalUsed, 1e-6f)
        assertEquals(100, zeroTotalPct)
    }
}
