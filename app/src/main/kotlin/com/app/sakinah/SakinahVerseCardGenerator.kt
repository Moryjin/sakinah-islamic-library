package com.app.sakinah

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.app.sakinah.core.ui.R as UiR
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class VerseCardStyle(
    val labelAr: String,
    val bgTop: Int,
    val bgBottom: Int,
    val accentColor: Int,
    val textColor: Int,
    val mutedColor: Int,
) {
    EMERALD_NIGHT("زمردي ليلي", Color.parseColor("#0A1F1C"), Color.parseColor("#11352F"), Color.parseColor("#D4AF5A"), Color.parseColor("#F6F3EA"), Color.parseColor("#A7C7BE")),
    GOLD_PARCHMENT("رقّ مذهّب", Color.parseColor("#FBF6EA"), Color.parseColor("#EFE3C8"), Color.parseColor("#9C7324"), Color.parseColor("#1D2622"), Color.parseColor("#635947")),
    ANDALUSIAN_MARBLE("رخام أندلسي", Color.parseColor("#151924"), Color.parseColor("#23293A"), Color.parseColor("#6EE0C6"), Color.parseColor("#F5F6FA"), Color.parseColor("#9DA8BD")),
    DEEP_OBSIDIAN("ليل حالك", Color.parseColor("#08090C"), Color.parseColor("#161820"), Color.parseColor("#F2B84B"), Color.parseColor("#F4F3EE"), Color.parseColor("#A1A5B2")),
}

/**
 * Ayah-Inspired Shareable Islamic Verse & Hadith Art Card Generator (PNG 1080x1350).
 */
object SakinahVerseCardGenerator {
    private const val MAX_CACHED_CARDS = 4

    fun renderCardBitmap(
        verseText: String,
        referenceLabel: String,
        style: VerseCardStyle,
        bodyTypeface: Typeface? = null,
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, height.toFloat(), style.bgTop, style.bgBottom, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Ornamental double Islamic frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.accentColor
            this.style = Paint.Style.STROKE
            strokeWidth = 4f
            alpha = 190
        }
        canvas.drawRoundRect(RectF(56f, 56f, width - 56f, height - 56f), 42f, 42f, framePaint)
        framePaint.strokeWidth = 1.8f
        framePaint.alpha = 110
        canvas.drawRoundRect(RectF(74f, 74f, width - 74f, height - 74f), 32f, 32f, framePaint)

        // Top ornamental divider
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = style.accentColor }
        canvas.drawCircle(width / 2f, 148f, 9f, dotPaint)
        canvas.drawLine(width / 2f - 160f, 148f, width / 2f - 28f, 148f, framePaint)
        canvas.drawLine(width / 2f + 28f, 148f, width / 2f + 160f, 148f, framePaint)

        // Main Verse / Hadith body centered with RTL-safe StaticLayout
        val cleanText = verseText.trim().take(750)
        val dynamicSize = when {
            cleanText.length < 110 -> 54f
            cleanText.length < 260 -> 44f
            cleanText.length < 450 -> 36f
            else -> 30f
        }
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.textColor
            textSize = dynamicSize
            typeface = bodyTypeface ?: Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val textWidth = width - 210
        val layout = StaticLayout.Builder.obtain(cleanText, 0, cleanText.length, textPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(12f, 1.38f)
            .build()

        val textY = ((height - layout.height) / 2f).coerceIn(210f, height - 320f)
        canvas.save()
        canvas.translate(105f, textY)
        layout.draw(canvas)
        canvas.restore()

        // Reference pill & subtle app signature
        val refPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.accentColor
            textSize = 30f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(referenceLabel.take(64), width / 2f, height - 188f, refPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = style.mutedColor
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("مكتبة سكينة الإسلامية · Sakinah", width / 2f, height - 122f, brandPaint)
        return bmp
    }

    private fun pruneOldCards(dir: File) {
        val existing = dir.listFiles { f -> f.isFile && f.name.startsWith("sakinah_card_") && f.name.endsWith(".png") }
            ?.sortedByDescending { it.lastModified() }
            ?: return
        existing.drop(MAX_CACHED_CARDS).forEach { runCatching { it.delete() } }
    }

    private fun writeCardFile(
        context: Context,
        verseText: String,
        referenceLabel: String,
        style: VerseCardStyle,
    ): File {
        val dir = File(context.cacheDir, "verse_cards").apply { mkdirs() }
        pruneOldCards(dir)
        val file = File(dir, "sakinah_card_${System.currentTimeMillis()}.png")
        val amiriTypeface = runCatching { ResourcesCompat.getFont(context, UiR.font.amiri_bold) }.getOrNull()
        val bmp = renderCardBitmap(verseText, referenceLabel, style, bodyTypeface = amiriTypeface)
        try {
            FileOutputStream(file).use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
        } finally {
            bmp.recycle()
        }
        return file
    }

    private fun launchShareIntent(context: Context, file: File, verseText: String, referenceLabel: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$verseText\n— $referenceLabel")
            clipData = ClipData.newRawUri("sakinah_verse_card", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "مشاركة بطاقة الآية").apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
    }

    suspend fun shareVerseCardAsync(
        context: Context,
        verseText: String,
        referenceLabel: String,
        style: VerseCardStyle,
    ): Result<Unit> = runCatching {
        val file = withContext(Dispatchers.IO) {
            writeCardFile(context.applicationContext, verseText, referenceLabel, style)
        }
        withContext(Dispatchers.Main) {
            launchShareIntent(context, file, verseText, referenceLabel)
        }
    }

    fun shareVerseCard(
        context: Context,
        verseText: String,
        referenceLabel: String,
        style: VerseCardStyle,
    ): Result<Unit> = runCatching {
        val file = writeCardFile(context, verseText, referenceLabel, style)
        launchShareIntent(context, file, verseText, referenceLabel)
    }
}
