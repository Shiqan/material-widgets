package dev.shiqan.materialwidgets.widget.clock

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.size
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import dev.shiqan.materialwidgets.R
import dev.shiqan.materialwidgets.widget.theme.MaterialYouGlanceTheme
import dev.shiqan.materialwidgets.widget.util.clockAppIntent
import dev.shiqan.materialwidgets.widget.util.calculateWidgetMemoryCapBytes
import dev.shiqan.materialwidgets.widget.util.isPreviewPin
import dev.shiqan.materialwidgets.widget.util.scallopedBackground
import dev.shiqan.materialwidgets.widget.util.showWidgetErrorFallback
import java.time.LocalTime
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

class FlowerAnalogClockAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FlowerAnalogClockAppWidget()
}

/**
 * 2x2 8-Petal Flower Analog Clock Widget:
 * - 8-petal flower shape (`tertiaryContainer`)
 * - Minimalist 4-cardinal + 8-hour tick dots with center cap
 * - Live rotating rounded Material You hands via `widget_analog_clock_hands`
 */
class FlowerAnalogClockAppWidget : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Exact
    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(DpSize(160.dp, 160.dp)))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val previewPin = isPreviewPin(context, id)
        val overlayBitmap = createFlowerDialBitmap(
            context = context,
            staticHandsTime = if (previewPin) LocalTime.now() else null,
        )

        provideContent {
            MaterialYouGlanceTheme {
                FlowerAnalogClockWidgetContent(
                    overlayBitmap = overlayBitmap,
                    packageName = if (previewPin) null else context.packageName,
                )
            }
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val previewBitmap = createFlowerDialBitmap(
            context = context,
            staticHandsTime = LocalTime.of(10, 10),
        )

        provideContent {
            MaterialYouGlanceTheme {
                FlowerAnalogClockWidgetContent(
                    overlayBitmap = previewBitmap,
                    packageName = null,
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
        showWidgetErrorFallback(context, appWidgetId, "Flower clock error")
    }
}

private fun createFlowerDialBitmap(
    context: Context,
    staticHandsTime: LocalTime? = null,
): Bitmap {
    val density = context.resources.displayMetrics.density
    val desiredPx = (160f * density).toInt().coerceIn(160, 400)
    val maxBytes = calculateWidgetMemoryCapBytes(context) / 2
    val maxSideFromCap = sqrt((maxBytes / 4L).toDouble()).toInt().coerceAtLeast(120)
    val sizePx = min(desiredPx, maxSideFromCap)

    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f

    val dotColor = ContextCompat.getColor(context, R.color.widget_preview_on_tertiary_container)
    val accentColor = ContextCompat.getColor(context, R.color.widget_preview_primary)

    val cardinalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColor
        style = Paint.Style.FILL
    }
    val minorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = dotColor
        alpha = 110
        style = Paint.Style.FILL
    }

    val ringRadius = sizePx * 0.35f
    for (hour in 0 until 12) {
        val angleRad = Math.toRadians(hour * 30.0 - 90.0)
        val x = cx + (cos(angleRad) * ringRadius).toFloat()
        val y = cy + (sin(angleRad) * ringRadius).toFloat()
        val isCardinal = hour % 3 == 0
        canvas.drawCircle(
            x,
            y,
            if (isCardinal) sizePx * 0.026f else sizePx * 0.014f,
            if (isCardinal) cardinalPaint else minorPaint,
        )
    }

    if (staticHandsTime != null) {
        val minuteAngleRad = Math.toRadians((staticHandsTime.minute * 6.0) - 90.0)
        val hourAngleRad = Math.toRadians(((staticHandsTime.hour % 12) * 30.0 + staticHandsTime.minute * 0.5) - 90.0)

        val minutePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            alpha = 225
            strokeWidth = sizePx * 0.08f
            strokeCap = Paint.Cap.ROUND
        }
        val minuteLength = sizePx * 0.27f
        canvas.drawLine(
            cx,
            cy,
            cx + (cos(minuteAngleRad) * minuteLength).toFloat(),
            cy + (sin(minuteAngleRad) * minuteLength).toFloat(),
            minutePaint,
        )

        val hourPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dotColor
            strokeWidth = sizePx * 0.095f
            strokeCap = Paint.Cap.ROUND
        }
        val hourLength = sizePx * 0.20f
        canvas.drawLine(
            cx,
            cy,
            cx + (cos(hourAngleRad) * hourLength).toFloat(),
            cy + (sin(hourAngleRad) * hourLength).toFloat(),
            hourPaint,
        )
    }

    // Center pin
    canvas.drawCircle(cx, cy, sizePx * 0.038f, cardinalPaint)

    return bitmap
}

@Composable
fun FlowerAnalogClockWidgetContent(
    overlayBitmap: Bitmap? = null,
    packageName: String? = null,
) {
    val size = LocalSize.current
    val flowerSize = size.width.coerceAtMost(size.height)
    val clockIntent = clockAppIntent(LocalContext.current)

    Box(
        contentAlignment = Alignment.Center,
        modifier = GlanceModifier.fillMaxSize(),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = GlanceModifier
                .size(flowerSize)
                .appWidgetBackground()
                .scallopedBackground(
                    R.drawable.bg_flower_clock,
                    GlanceTheme.colors.tertiaryContainer,
                )
                .clickable(actionStartActivity(clockIntent)),
        ) {
            if (overlayBitmap != null) {
                Image(
                    provider = ImageProvider(overlayBitmap),
                    contentDescription = "Flower analog clock",
                    modifier = GlanceModifier.fillMaxSize(),
                )
            }

            if (packageName != null) {
                AndroidRemoteViews(
                    remoteViews = RemoteViews(packageName, R.layout.widget_analog_clock_hands),
                    modifier = GlanceModifier.fillMaxSize(),
                )
            }
        }
    }
}

@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 160, heightDp = 160)
@Composable
fun FlowerAnalogClockWidgetPreview() {
    MaterialYouGlanceTheme {
        FlowerAnalogClockWidgetContent()
    }
}
