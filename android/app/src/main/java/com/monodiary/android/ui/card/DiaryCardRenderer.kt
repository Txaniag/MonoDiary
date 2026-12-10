package com.monodiary.android.ui.card

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb
import com.monodiary.android.model.DiaryEntry
import com.monodiary.android.ui.theme.ThemeColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.min

enum class CardStyle(val label: String) {
    MINIMAL("留白"),
    MIDNIGHT("墨夜"),
    PAPER("信纸")
}

object DiaryCardRenderer {
    private const val WIDTH = 1080
    private const val HEIGHT = 1440

    fun render(entry: DiaryEntry, cardStyle: CardStyle, colors: ThemeColors): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val background = when (cardStyle) {
            CardStyle.MINIMAL -> colors.surface.toArgb()
            CardStyle.MIDNIGHT -> colors.text.toArgb()
            CardStyle.PAPER -> colors.background.toArgb()
        }
        canvas.drawColor(background)

        if (cardStyle == CardStyle.MIDNIGHT) {
            val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.surface.toArgb()
                alpha = 18
            }
            canvas.drawCircle(930f, 110f, 480f, glow)
        }

        if (cardStyle == CardStyle.PAPER) {
            val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = colors.accent.toArgb()
            }
            canvas.drawRoundRect(RectF(900f, 1320f, 990f, 1380f), 12f, 12f, tagPaint)
        }

        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = colors.separator.toArgb()
        }
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), border)

        val foreground = if (cardStyle == CardStyle.MIDNIGHT) colors.surface.toArgb() else colors.text.toArgb()
        val secondary = if (cardStyle == CardStyle.MIDNIGHT) colors.surface.copy(alpha = 0.72f).toArgb() else colors.secondaryText.toArgb()

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            textSize = 34f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            letterSpacing = 0.12f
        }
        val date = Instant.ofEpochMilli(entry.date)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("yyyy.MM.dd", Locale.SIMPLIFIED_CHINESE))
        canvas.drawText(date, 120f, 150f, headerPaint)

        val moodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            textSize = 32f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        canvas.drawText(entry.mood.label, 960f, 150f, moodPaint)

        val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = foreground
            alpha = 90
            textSize = 150f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        canvas.drawText("“", 108f, 410f, quotePaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = foreground
            textSize = 86f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        drawCenteredLines(
            canvas = canvas,
            text = entry.displayTitle,
            paint = titlePaint,
            centerX = WIDTH / 2f,
            startY = 510f,
            lineHeight = 106f,
            maxLines = 2
        )

        val excerptPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = foreground
            alpha = 215
            textSize = 42f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        drawCenteredLines(
            canvas = canvas,
            text = entry.excerpt,
            paint = excerptPaint,
            centerX = WIDTH / 2f,
            startY = 760f,
            lineHeight = 68f,
            maxLines = 6
        )

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondary
            textSize = 28f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            letterSpacing = 0.25f
        }
        canvas.drawText("墨 记", WIDTH / 2f, 1325f, footerPaint)

        if (cardStyle == CardStyle.PAPER) {
            val tagText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 22f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            canvas.drawText("记", 945f, 1362f, tagText)
        }

        return bitmap
    }

    private fun drawCenteredLines(
        canvas: Canvas,
        text: String,
        paint: Paint,
        centerX: Float,
        startY: Float,
        lineHeight: Float,
        maxLines: Int
    ) {
        val maxWidth = 820f
        val lines = mutableListOf<String>()
        var current = ""

        text.lines().forEach { paragraph ->
            paragraph.forEach { char ->
                val next = current + char
                if (paint.measureText(next) > maxWidth && current.isNotEmpty()) {
                    lines += current
                    current = char.toString()
                } else {
                    current = next
                }
            }
            if (current.isNotEmpty()) {
                lines += current
                current = ""
            }
        }
        if (current.isNotEmpty()) lines += current

        lines.take(maxLines).forEachIndexed { index, line ->
            val display = if (index == maxLines - 1 && lines.size > maxLines) {
                line.dropLast(min(1, line.length)) + "…"
            } else line
            canvas.drawText(display, centerX, startY + index * lineHeight, paint)
        }
    }
}
