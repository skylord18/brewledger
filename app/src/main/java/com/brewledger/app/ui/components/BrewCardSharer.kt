package com.brewledger.app.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.brewledger.app.data.local.entity.BrewLog
import com.brewledger.app.ui.theme.BrewThemeMode
import java.io.File
import java.io.FileOutputStream
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Generates an editorial 1080x1560 glassmorphic Brew Card PNG matched to all 9 app themes,
 * featuring a 6-axis hexagonal taste radar chart, thin-line coffee icons, recipe overview,
 * descriptor pills, and a curated specialty coffee quote.
 */
object BrewCardSharer {

    private data class CardPalette(
        val bgStart: Int,
        val bgMid: Int,
        val bgEnd: Int,
        val orbColor: Int,
        val cardFill: Int,
        val cardBorder: Int,
        val pillFill: Int,
        val accent: Int,
        val radarFill: Int,
        val radarWeb: Int,
        val textPrimary: Int,
        val textMuted: Int
    )

    private val coffeeQuotes = listOf(
        "Good coffee is a quiet ritual — water, heat, patience, and nothing rushed.",
        "Extraction is science; the first sip is art.",
        "Between the bloom and the final drop, the whole morning slows down.",
        "Every click on the grinder tells a different story of the same bean.",
        "Life is too short for flat, under-extracted mornings.",
        "A great pour-over rewards steady hands and unhurried curiosity.",
        "From high-altitude soil to a warm ceramic cup — taste the origin.",
        "Precision in the pour, poetry in the cup.",
        "Dialed in is not a destination; it is the joy of paying attention.",
        "Great coffee does not shout — it unfolds from hot to cool."
    )

    private fun paletteFor(mode: BrewThemeMode): CardPalette = when (mode) {
        BrewThemeMode.OBSIDIAN_COPPER -> CardPalette(
            bgStart = Color.parseColor("#0A0706"), bgMid = Color.parseColor("#1E120C"), bgEnd = Color.parseColor("#0E0B0A"),
            orbColor = Color.argb(95, 194, 102, 46), cardFill = Color.argb(175, 24, 17, 14),
            cardBorder = Color.argb(105, 232, 152, 94), pillFill = Color.argb(34, 255, 255, 255),
            accent = Color.parseColor("#E8985E"), radarFill = Color.argb(78, 232, 152, 94),
            radarWeb = Color.argb(55, 255, 255, 255), textPrimary = Color.parseColor("#F5EFEA"), textMuted = Color.parseColor("#B8ACA2")
        )
        BrewThemeMode.MIDNIGHT_SLATE -> CardPalette(
            bgStart = Color.parseColor("#040914"), bgMid = Color.parseColor("#0C1E38"), bgEnd = Color.parseColor("#070E1A"),
            orbColor = Color.argb(95, 56, 152, 235), cardFill = Color.argb(178, 12, 24, 42),
            cardBorder = Color.argb(110, 92, 200, 255), pillFill = Color.argb(34, 255, 255, 255),
            accent = Color.parseColor("#5CC8FF"), radarFill = Color.argb(74, 92, 200, 255),
            radarWeb = Color.argb(55, 255, 255, 255), textPrimary = Color.parseColor("#F0F6FC"), textMuted = Color.parseColor("#9EB5CC")
        )
        BrewThemeMode.MATCHA_EMERALD -> CardPalette(
            bgStart = Color.parseColor("#040D08"), bgMid = Color.parseColor("#0D2618"), bgEnd = Color.parseColor("#06120B"),
            orbColor = Color.argb(90, 42, 175, 98), cardFill = Color.argb(178, 12, 32, 21),
            cardBorder = Color.argb(105, 74, 222, 128), pillFill = Color.argb(34, 255, 255, 255),
            accent = Color.parseColor("#4ADE80"), radarFill = Color.argb(72, 74, 222, 128),
            radarWeb = Color.argb(55, 255, 255, 255), textPrimary = Color.parseColor("#EEF7F1"), textMuted = Color.parseColor("#A0BEA9")
        )
        BrewThemeMode.VELVET_BURGUNDY -> CardPalette(
            bgStart = Color.parseColor("#0E050A"), bgMid = Color.parseColor("#2B0E1D"), bgEnd = Color.parseColor("#14060D"),
            orbColor = Color.argb(95, 198, 48, 118), cardFill = Color.argb(178, 38, 14, 26),
            cardBorder = Color.argb(110, 244, 114, 182), pillFill = Color.argb(34, 255, 255, 255),
            accent = Color.parseColor("#F472B6"), radarFill = Color.argb(76, 244, 114, 182),
            radarWeb = Color.argb(55, 255, 255, 255), textPrimary = Color.parseColor("#FBF0F5"), textMuted = Color.parseColor("#C9A5B7")
        )
        BrewThemeMode.CYBER_VIOLET -> CardPalette(
            bgStart = Color.parseColor("#080512"), bgMid = Color.parseColor("#1E123B"), bgEnd = Color.parseColor("#0C0818"),
            orbColor = Color.argb(95, 128, 76, 230), cardFill = Color.argb(178, 26, 17, 48),
            cardBorder = Color.argb(115, 167, 139, 250), pillFill = Color.argb(34, 255, 255, 255),
            accent = Color.parseColor("#A78BFA"), radarFill = Color.argb(78, 167, 139, 250),
            radarWeb = Color.argb(55, 255, 255, 255), textPrimary = Color.parseColor("#F4F0FF"), textMuted = Color.parseColor("#B5A9D6")
        )
        BrewThemeMode.SMOKED_CHAMPAGNE -> CardPalette(
            bgStart = Color.parseColor("#0C0A07"), bgMid = Color.parseColor("#241C11"), bgEnd = Color.parseColor("#120E09"),
            orbColor = Color.argb(90, 184, 146, 82), cardFill = Color.argb(178, 32, 26, 18),
            cardBorder = Color.argb(110, 243, 210, 153), pillFill = Color.argb(34, 255, 255, 255),
            accent = Color.parseColor("#F3D299"), radarFill = Color.argb(76, 243, 210, 153),
            radarWeb = Color.argb(55, 255, 255, 255), textPrimary = Color.parseColor("#F7F2EA"), textMuted = Color.parseColor("#C2B7A6")
        )
        BrewThemeMode.OAT_MILK_LIGHT -> CardPalette(
            bgStart = Color.parseColor("#F4EFE6"), bgMid = Color.parseColor("#EAE2D5"), bgEnd = Color.parseColor("#F7F3EC"),
            orbColor = Color.argb(80, 206, 154, 110), cardFill = Color.argb(205, 255, 252, 247),
            cardBorder = Color.argb(95, 138, 42, 54), pillFill = Color.argb(18, 30, 22, 18),
            accent = Color.parseColor("#7D2234"), radarFill = Color.argb(56, 125, 34, 52),
            radarWeb = Color.argb(52, 30, 22, 18), textPrimary = Color.parseColor("#1C1511"), textMuted = Color.parseColor("#5C4F46")
        )
        BrewThemeMode.ARCTIC_MIST_LIGHT -> CardPalette(
            bgStart = Color.parseColor("#F2F7FD"), bgMid = Color.parseColor("#E0ECF9"), bgEnd = Color.parseColor("#F6FAFF"),
            orbColor = Color.argb(80, 118, 174, 242), cardFill = Color.argb(210, 255, 255, 255),
            cardBorder = Color.argb(90, 29, 95, 214), pillFill = Color.argb(16, 15, 23, 42),
            accent = Color.parseColor("#1D5FD6"), radarFill = Color.argb(54, 29, 95, 214),
            radarWeb = Color.argb(48, 15, 23, 42), textPrimary = Color.parseColor("#0F172A"), textMuted = Color.parseColor("#475569")
        )
        BrewThemeMode.MATCHA_CREAM_LIGHT -> CardPalette(
            bgStart = Color.parseColor("#F1FAF4"), bgMid = Color.parseColor("#DEEFE3"), bgEnd = Color.parseColor("#F5FBF7"),
            orbColor = Color.argb(80, 116, 204, 148), cardFill = Color.argb(210, 252, 255, 253),
            cardBorder = Color.argb(95, 21, 128, 61), pillFill = Color.argb(16, 16, 34, 24),
            accent = Color.parseColor("#15803D"), radarFill = Color.argb(54, 21, 128, 61),
            radarWeb = Color.argb(48, 16, 34, 24), textPrimary = Color.parseColor("#102218"), textMuted = Color.parseColor("#446150")
        )
    }

    fun shareBrewCard(
        context: Context,
        themeMode: BrewThemeMode,
        coffeeName: String,
        roaster: String,
        originMeta: String,
        log: BrewLog,
        recipeName: String? = null
    ) {
        runCatching {
            val w = 1080
            val h = 1560
            val p = paletteFor(themeMode)
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // 1. Atmospheric theme backdrop + glowing orbs + subtle wave
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), intArrayOf(p.bgStart, p.bgMid, p.bgEnd), null, Shader.TileMode.CLAMP)
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

            val orb1 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(w * 0.85f, h * 0.14f, 440f, p.orbColor, Color.TRANSPARENT, Shader.TileMode.CLAMP)
            }
            canvas.drawCircle(w * 0.85f, h * 0.14f, 440f, orb1)

            val orb2 = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(w * 0.15f, h * 0.86f, 460f, p.orbColor, Color.TRANSPARENT, Shader.TileMode.CLAMP)
            }
            canvas.drawCircle(w * 0.15f, h * 0.86f, 460f, orb2)

            val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
                color = Color.argb(48, Color.red(p.accent), Color.green(p.accent), Color.blue(p.accent))
            }
            val wavePath = Path().apply {
                moveTo(-40f, h * 0.30f)
                cubicTo(w * 0.32f, h * 0.22f, w * 0.68f, h * 0.38f, w + 40f, h * 0.27f)
            }
            canvas.drawPath(wavePath, wavePaint)

            // 2. Main frosted glass container
            val cardRect = RectF(56f, 64f, w - 56f, h - 64f)
            canvas.drawRoundRect(cardRect, 48f, 48f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = p.cardFill })
            canvas.drawRoundRect(cardRect, 48f, 48f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
                color = p.cardBorder
            })

            // Shared typography paints
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = p.accent
                textSize = 26f
                letterSpacing = 0.14f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = p.textPrimary
                textSize = 62f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = p.textMuted
                textSize = 30f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val ratingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = p.accent
                textSize = 60f
                textAlign = Paint.Align.RIGHT
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }

            // 3. Top Header: Thin-line V60 Dripper icon + Roaster + Rating
            drawV60Icon(canvas, 108f, 118f, 44f, p.accent)
            canvas.drawText(roaster.uppercase(Locale.ROOT).take(26), 168f, 150f, labelPaint)
            canvas.drawText(String.format(Locale.ROOT, "★ %.1f", log.overallRating), w - 108f, 162f, ratingPaint)

            canvas.drawText(coffeeName.take(24), 108f, 236f, titlePaint)
            canvas.drawText(originMeta.take(48), 108f, 282f, subPaint)

            // 4. Four Minimalist Stat Tiles (with custom thin-line icons)
            val ratio = formatRatio(log.doseGrams, log.waterGrams)
            val stats = listOf(
                Triple("RATIO", "${log.doseGrams}g : ${log.waterGrams.roundToInt()}g", ratio),
                Triple("GRIND", "${log.grindClicks} clicks", log.grinderName.ifBlank { "Hand" }.take(12)),
                Triple("TEMP", "${log.waterTempC.roundToInt()}°C", log.waterType.take(12)),
                Triple("TIME", formatDurationMmSs(log.totalDrawdownSec), "Bloom ${log.bloomTimeSec}s")
            )
            val tileTop = 320f
            val tileH = 148f
            val gap = 16f
            val totalInnerW = w - 216f
            val tileW = (totalInnerW - gap * 3f) / 4f
            val tileFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = p.pillFill }
            val tileStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
                color = p.radarWeb
            }
            val statValPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = p.textPrimary
                textSize = 31f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val statSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = p.textMuted
                textSize = 22f
            }

            stats.forEachIndexed { idx, (k, mainVal, subVal) ->
                val left = 108f + idx * (tileW + gap)
                val rect = RectF(left, tileTop, left + tileW, tileTop + tileH)
                canvas.drawRoundRect(rect, 24f, 24f, tileFillPaint)
                canvas.drawRoundRect(rect, 24f, 24f, tileStrokePaint)
                drawMiniStatIcon(canvas, idx, left + 20f, tileTop + 22f, 24f, p.accent)
                canvas.drawText(k, left + 52f, tileTop + 42f, Paint(labelPaint).apply { textSize = 19f })
                canvas.drawText(mainVal, left + 20f, tileTop + 92f, statValPaint)
                canvas.drawText(subVal, left + 20f, tileTop + 126f, statSubPaint)
            }

            // 5. Short Recipe Overview Strip
            val recStripTop = 492f
            val recRect = RectF(108f, recStripTop, w - 108f, recStripTop + 86f)
            canvas.drawRoundRect(recRect, 22f, 22f, tileFillPaint)
            canvas.drawRoundRect(recRect, 22f, 22f, tileStrokePaint)
            val recTitle = recipeName?.takeIf { it.isNotBlank() }?.let { "$it · " } ?: ""
            val recSummary = "$recTitle${log.brewer} · ${log.pourCount} pours · ${log.agitationLevel.label} agitation · ${log.filterPaper}"
            canvas.drawText("RECIPE OVERVIEW", 136f, recStripTop + 32f, Paint(labelPaint).apply { textSize = 19f })
            canvas.drawText(recSummary.take(62), 136f, recStripTop + 66f, Paint(subPaint).apply {
                color = p.textPrimary
                textSize = 26f
            })

            // 6. Hexagonal 6-Axis Taste Radar Chart (Editorial Spider Web)
            val cx = w / 2f
            val cy = 890f
            val maxR = 225f
            val axes = listOf(
                "SWEETNESS" to log.sweetness,
                "ACIDITY" to log.acidity,
                "BITTERNESS" to log.bitterness,
                "BODY" to log.body,
                "CLARITY" to log.clarity,
                "ASTRINGENCY" to log.astringency
            )

            val webPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = p.radarWeb
            }
            // 5 concentric hexagonal rings
            for (ring in 1..5) {
                val r = maxR * (ring / 5f)
                val hex = Path()
                for (i in 0 until 6) {
                    val angle = Math.toRadians((-90 + i * 60).toDouble())
                    val px = cx + (r * cos(angle)).toFloat()
                    val py = cy + (r * sin(angle)).toFloat()
                    if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
                }
                hex.close()
                canvas.drawPath(hex, webPaint)
            }
            // 6 radial spokes + vertex axis labels
            val axisLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = p.textPrimary
                textSize = 25f
                letterSpacing = 0.08f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            for (i in 0 until 6) {
                val angle = Math.toRadians((-90 + i * 60).toDouble())
                val ex = cx + (maxR * cos(angle)).toFloat()
                val ey = cy + (maxR * sin(angle)).toFloat()
                canvas.drawLine(cx, cy, ex, ey, webPaint)

                val lx = cx + ((maxR + 46f) * cos(angle)).toFloat()
                val ly = cy + ((maxR + 46f) * sin(angle)).toFloat()
                axisLabelPaint.textAlign = when (i) {
                    0, 3 -> Paint.Align.CENTER
                    1, 2 -> Paint.Align.LEFT
                    else -> Paint.Align.RIGHT
                }
                val yAdjust = when (i) {
                    0 -> -6f
                    3 -> 24f
                    else -> 8f
                }
                canvas.drawText(axes[i].first, lx, ly + yAdjust, axisLabelPaint)
            }

            // Filled taste polygon + stroke + vertex dots
            val dataPoly = Path()
            val dotCoords = mutableListOf<Pair<Float, Float>>()
            axes.forEachIndexed { i, (_, score) ->
                val angle = Math.toRadians((-90 + i * 60).toDouble())
                val r = maxR * (score.coerceIn(1, 5) / 5f)
                val px = cx + (r * cos(angle)).toFloat()
                val py = cy + (r * sin(angle)).toFloat()
                dotCoords.add(px to py)
                if (i == 0) dataPoly.moveTo(px, py) else dataPoly.lineTo(px, py)
            }
            dataPoly.close()
            canvas.drawPath(dataPoly, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = p.radarFill
            })
            canvas.drawPath(dataPoly, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 5f
                color = p.accent
            })
            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = p.accent }
            dotCoords.forEach { (dx, dy) -> canvas.drawCircle(dx, dy, 11f, dotPaint) }

            // 7. Descriptor Tag Pills
            var yCursor = 1210f
            if (log.defectTags.isNotEmpty()) {
                val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = p.accent
                    textSize = 25f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                var xCursor = 108f
                log.defectTags.take(5).forEach { tag ->
                    val tw = tagPaint.measureText(tag)
                    val pw = tw + 44f
                    if (xCursor + pw < w - 108f) {
                        val pr = RectF(xCursor, yCursor - 34f, xCursor + pw, yCursor + 18f)
                        canvas.drawRoundRect(pr, 26f, 26f, tileFillPaint)
                        canvas.drawRoundRect(pr, 26f, 26f, tileStrokePaint)
                        canvas.drawText(tag, xCursor + 22f, yCursor + 2f, tagPaint)
                        xCursor += pw + 14f
                    }
                }
                yCursor += 64f
            }

            // 8. Curated Coffee Quote (Editorial Italic Serif)
            val quote = coffeeQuotes[(log.id.toInt().coerceAtLeast(0) + log.grindClicks) % coffeeQuotes.size]
            val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = p.textMuted
                textSize = 28f
                typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            }
            drawWrappedText(canvas, "“$quote”", 108f, yCursor + 20f, w - 216f, 40f, quotePaint)

            // 9. Minimalist Footer
            val dividerY = h - 150f
            canvas.drawLine(108f, dividerY, w - 108f, dividerY, webPaint)
            val dateLabel = log.timestamp.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault())).uppercase(Locale.ROOT)
            canvas.drawText("BREWLEDGER · SPECIALTY COFFEE JOURNAL", 108f, h - 104f, Paint(labelPaint).apply { textSize = 21f })
            canvas.drawText(dateLabel, w - 108f, h - 104f, Paint(subPaint).apply {
                textSize = 22f
                textAlign = Paint.Align.RIGHT
            })

            val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val file = File(dir, "brewledger_card.png")
            FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 95, out) }

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "$coffeeName ($roaster) — ★${String.format(Locale.ROOT, "%.1f", log.overallRating)} · Brewed with BrewLedger")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Brew Card"))
        }
    }

    private fun drawV60Icon(canvas: Canvas, x: Float, y: Float, size: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val cone = Path().apply {
            moveTo(x + size * 0.12f, y + size * 0.16f)
            lineTo(x + size * 0.88f, y + size * 0.16f)
            lineTo(x + size * 0.60f, y + size * 0.68f)
            lineTo(x + size * 0.40f, y + size * 0.68f)
            close()
        }
        canvas.drawPath(cone, paint)
        canvas.drawLine(x + size * 0.28f, y + size * 0.72f, x + size * 0.72f, y + size * 0.72f, paint)
        canvas.drawCircle(x + size * 0.50f, y + size * 0.90f, 3.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }

    private fun drawMiniStatIcon(canvas: Canvas, index: Int, x: Float, y: Float, s: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = 2.8f
            strokeCap = Paint.Cap.ROUND
        }
        when (index) {
            0 -> { // Bean
                canvas.drawOval(RectF(x + 3f, y, x + s - 3f, y + s), paint)
                canvas.drawLine(x + s * 0.5f, y + 2f, x + s * 0.5f, y + s - 2f, paint)
            }
            1 -> { // Grinder circle + dial
                canvas.drawCircle(x + s * 0.5f, y + s * 0.5f, s * 0.42f, paint)
                canvas.drawLine(x + s * 0.5f, y + s * 0.5f, x + s * 0.75f, y + s * 0.25f, paint)
            }
            2 -> { // Thermometer
                canvas.drawLine(x + s * 0.5f, y + 2f, x + s * 0.5f, y + s * 0.62f, paint)
                canvas.drawCircle(x + s * 0.5f, y + s * 0.78f, s * 0.20f, paint)
            }
            else -> { // Droplet / Timer
                canvas.drawCircle(x + s * 0.5f, y + s * 0.55f, s * 0.38f, paint)
                canvas.drawLine(x + s * 0.5f, y + s * 0.55f, x + s * 0.5f, y + s * 0.30f, paint)
            }
        }
    }

    private fun drawWrappedText(canvas: Canvas, text: String, x: Float, startY: Float, maxW: Float, lineH: Float, paint: Paint) {
        val words = text.split(" ")
        var line = ""
        var y = startY
        words.forEach { word ->
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) <= maxW) {
                line = candidate
            } else {
                canvas.drawText(line, x, y, paint)
                line = word
                y += lineH
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line, x, y, paint)
        }
    }
}
