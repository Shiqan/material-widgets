package dev.shiqan.materialwidgets.widget.system

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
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
import dev.shiqan.materialwidgets.widget.util.calculateWidgetMemoryCapBytes
import dev.shiqan.materialwidgets.widget.util.showWidgetErrorFallback
import java.util.Locale
import kotlin.math.min
import kotlin.math.sqrt

class BatteryRingAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BatteryRingAppWidget()
}

/**
 * 2x2 / 4x1 Circular Progress Ring Battery Widget:
 * - High-DPI circular progress arc rendered onto a memory-safe Bitmap
 * - Center percentage + charging bolt + power source & temperature details
 */
class BatteryRingAppWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact
    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(DpSize(160.dp, 160.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = BatteryStatusReader.read(context)
        val ringBitmap = createBatteryRingBitmap(context, snapshot.levelPercent)
        provideContent {
            MaterialYouGlanceTheme {
                BatteryRingWidgetContent(
                    snapshot = snapshot,
                    ringBitmap = ringBitmap,
                )
            }
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val sample = BatterySnapshot(
            levelPercent = 85,
            isCharging = true,
            sourceLabel = "AC Adapter",
            temperatureCelsius = 28.5f,
            isPowerSave = false,
        )
        val ringBitmap = createBatteryRingBitmap(context, sample.levelPercent)
        provideContent {
            MaterialYouGlanceTheme {
                BatteryRingWidgetContent(
                    snapshot = sample,
                    ringBitmap = ringBitmap,
                )
            }
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable,
    ) {
        showWidgetErrorFallback(context, appWidgetId, "Battery ring error")
    }
}

private fun createBatteryRingBitmap(
    context: Context,
    percent: Int,
): Bitmap {
    val density = context.resources.displayMetrics.density
    val desiredPx = (144f * density).toInt().coerceIn(144, 360)
    val maxBytes = calculateWidgetMemoryCapBytes(context) / 2
    val maxSideFromCap = sqrt((maxBytes / 4L).toDouble()).toInt().coerceAtLeast(120)
    val sizePx = min(desiredPx, maxSideFromCap)

    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val strokeWidth = sizePx * 0.11f
    val inset = strokeWidth / 2f + sizePx * 0.04f
    val rect = RectF(inset, inset, sizePx - inset, sizePx - inset)

    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.widget_preview_on_secondary_container)
        alpha = 40
        style = Paint.Style.STROKE
        this.strokeWidth = strokeWidth
        strokeCap = Paint.Cap.ROUND
    }
    canvas.drawArc(rect, 0f, 360f, false, trackPaint)

    val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.widget_preview_primary)
        style = Paint.Style.STROKE
        this.strokeWidth = strokeWidth
        strokeCap = Paint.Cap.ROUND
    }
    val sweepAngle = (percent.coerceIn(0, 100) / 100f) * 360f
    if (sweepAngle > 0f) {
        canvas.drawArc(rect, -90f, sweepAngle, false, progressPaint)
    }

    return bitmap
}

@Composable
fun BatteryRingWidgetContent(
    snapshot: BatterySnapshot,
    ringBitmap: Bitmap? = null,
) {
    val context = LocalContext.current
    val size = LocalSize.current
    val isWide = size.width >= 240.dp && size.height < 120.dp
    val launchIntent = WidgetLaunchTrampolineActivity.createIntent(
        context = context,
        target = WidgetLaunchTrampolineActivity.TARGET_BATTERY,
    )

    if (isWide) {
        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .appWidgetBackground()
                .background(GlanceTheme.colors.secondaryContainer)
                .cornerRadius((size.height / 2).coerceAtLeast(28.dp))
                .clickable(actionStartActivity(launchIntent))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val ringSize = (size.height - 16.dp).coerceIn(48.dp, 76.dp)
            Box(
                contentAlignment = Alignment.Center,
                modifier = GlanceModifier.size(ringSize),
            ) {
                if (ringBitmap != null) {
                    Image(
                        provider = ImageProvider(ringBitmap),
                        contentDescription = "${snapshot.levelPercent}%",
                        modifier = GlanceModifier.fillMaxSize(),
                    )
                }
                Image(
                    provider = ImageProvider(
                        if (snapshot.isCharging) R.drawable.ic_battery_charging else R.drawable.ic_battery_full,
                    ),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(GlanceTheme.colors.primary),
                    modifier = GlanceModifier.size(20.dp),
                )
            }

            Spacer(modifier = GlanceModifier.width(12.dp))

            Column(
                modifier = GlanceModifier.defaultWeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${snapshot.levelPercent}%",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSecondaryContainer,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = "${snapshot.sourceLabel} • ${String.format(Locale.US, "%.0f°C", snapshot.temperatureCelsius)}",
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                )
            }
        }
    } else {
        val cardSize = size.width.coerceAtMost(size.height)
        Box(
            contentAlignment = Alignment.Center,
            modifier = GlanceModifier.fillMaxSize(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = GlanceModifier
                    .size(cardSize)
                    .appWidgetBackground()
                    .background(GlanceTheme.colors.secondaryContainer)
                    .cornerRadius(28.dp)
                    .clickable(actionStartActivity(launchIntent))
                    .padding(12.dp),
            ) {
                if (ringBitmap != null) {
                    Image(
                        provider = ImageProvider(ringBitmap),
                        contentDescription = "${snapshot.levelPercent}%",
                        modifier = GlanceModifier.fillMaxSize(),
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        provider = ImageProvider(
                            if (snapshot.isCharging) R.drawable.ic_battery_charging else R.drawable.ic_battery_full,
                        ),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.primary),
                        modifier = GlanceModifier.size(20.dp),
                    )
                    Spacer(modifier = GlanceModifier.height(2.dp))
                    Text(
                        text = "${snapshot.levelPercent}%",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSecondaryContainer,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = snapshot.sourceLabel,
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
fun BatteryRingWidgetPreview() {
    MaterialYouGlanceTheme {
        BatteryRingWidgetContent(
            snapshot = BatterySnapshot(
                levelPercent = 85,
                isCharging = true,
                sourceLabel = "AC Adapter",
                temperatureCelsius = 28.5f,
                isPowerSave = false,
            ),
        )
    }
}
