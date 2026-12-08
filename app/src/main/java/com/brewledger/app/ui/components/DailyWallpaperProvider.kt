package com.brewledger.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.brewledger.app.ui.theme.BrewThemeMode
import com.brewledger.app.ui.theme.LocalBrewThemeMode
import java.time.LocalDate
import java.util.Random

object DailyWallpaperProvider {

    data class WallpaperPalette(
        val baseTop: Color,
        val baseBottom: Color,
        val orbColors: List<Color>,
        val waveAccent: Color
    )

    private val curatedPalettes = listOf(
        WallpaperPalette(
            baseTop = Color(0xFF0A0908),
            baseBottom = Color(0xFF18110D),
            orbColors = listOf(Color(0xFF4A2B18), Color(0xFF251A2E), Color(0xFF7A4B2A), Color(0xFF1F2B38)),
            waveAccent = Color(0xFFD49A6A)
        ),
        WallpaperPalette(
            baseTop = Color(0xFF080A10),
            baseBottom = Color(0xFF121622),
            orbColors = listOf(Color(0xFF1D2944), Color(0xFF3E261A), Color(0xFF162030), Color(0xFF6B4728)),
            waveAccent = Color(0xFFC99B6B)
        ),
        WallpaperPalette(
            baseTop = Color(0xFF0B090C),
            baseBottom = Color(0xFF191217),
            orbColors = listOf(Color(0xFF3A202D), Color(0xFF2A1C15), Color(0xFF5C3A24), Color(0xFF1B1E2B)),
            waveAccent = Color(0xFFD6A074)
        ),
        WallpaperPalette(
            baseTop = Color(0xFF090B0A),
            baseBottom = Color(0xFF131815),
            orbColors = listOf(Color(0xFF1E3028), Color(0xFF3D2516), Color(0xFF21242E), Color(0xFF6E4B2E)),
            waveAccent = Color(0xFFCFA175)
        )
    )

    data class DailyArtworkSpec(
        val palette: WallpaperPalette,
        val orbs: List<OrbSpec>,
        val waves: List<WaveSpec>,
        val grainPoints: List<GrainPoint>
    )

    data class OrbSpec(
        val cxFraction: Float,
        val cyFraction: Float,
        val radiusFraction: Float,
        val color: Color,
        val alpha: Float
    )

    data class WaveSpec(
        val yStart: Float,
        val yCtrl1: Float,
        val yCtrl2: Float,
        val yEnd: Float,
        val strokeWidth: Float,
        val alpha: Float
    )

    data class GrainPoint(
        val xFraction: Float,
        val yFraction: Float,
        val alpha: Float
    )

    private fun paletteForTheme(mode: BrewThemeMode): WallpaperPalette = when (mode) {
        BrewThemeMode.OBSIDIAN_COPPER -> WallpaperPalette(
            baseTop = Color(0xFF0A0706),
            baseBottom = Color(0xFF20120B),
            orbColors = listOf(Color(0xFF7A3B16), Color(0xFF3E1F10), Color(0xFFA85A26), Color(0xFF2A1812)),
            waveAccent = Color(0xFFE8985E)
        )
        BrewThemeMode.MIDNIGHT_SLATE -> WallpaperPalette(
            baseTop = Color(0xFF040A14),
            baseBottom = Color(0xFF0D1F38),
            orbColors = listOf(Color(0xFF12457A), Color(0xFF0D2E54), Color(0xFF2372B8), Color(0xFF143554)),
            waveAccent = Color(0xFF5CC8FF)
        )
        BrewThemeMode.MATCHA_EMERALD -> WallpaperPalette(
            baseTop = Color(0xFF040D08),
            baseBottom = Color(0xFF0E2618),
            orbColors = listOf(Color(0xFF145C36), Color(0xFF0E3D24), Color(0xFF228B52), Color(0xFF164A2F)),
            waveAccent = Color(0xFF4ADE80)
        )
        BrewThemeMode.VELVET_BURGUNDY -> WallpaperPalette(
            baseTop = Color(0xFF0E050A),
            baseBottom = Color(0xFF2B0E1D),
            orbColors = listOf(Color(0xFF7A1E4D), Color(0xFF4A1230), Color(0xFFA82C6A), Color(0xFF3D1329)),
            waveAccent = Color(0xFFF472B6)
        )
        BrewThemeMode.CYBER_VIOLET -> WallpaperPalette(
            baseTop = Color(0xFF080512),
            baseBottom = Color(0xFF1D1138),
            orbColors = listOf(Color(0xFF4F2A96), Color(0xFF2E1861), Color(0xFF7344CC), Color(0xFF3A1E75)),
            waveAccent = Color(0xFFA78BFA)
        )
        BrewThemeMode.SMOKED_CHAMPAGNE -> WallpaperPalette(
            baseTop = Color(0xFF0C0A07),
            baseBottom = Color(0xFF221B11),
            orbColors = listOf(Color(0xFF785E33), Color(0xFF47371D), Color(0xFFA6854B), Color(0xFF362B1A)),
            waveAccent = Color(0xFFF3D299)
        )
        BrewThemeMode.OAT_MILK_LIGHT -> WallpaperPalette(
            baseTop = Color(0xFFFBF7F2),
            baseBottom = Color(0xFFEDE1D4),
            orbColors = listOf(Color(0xFFE7C4A3), Color(0xFFF3DEC8), Color(0xFFD9A97E), Color(0xFFEAD3BC)),
            waveAccent = Color(0xFFB8662E)
        )
        BrewThemeMode.ARCTIC_MIST_LIGHT -> WallpaperPalette(
            baseTop = Color(0xFFF5F9FF),
            baseBottom = Color(0xFFDEEBF9),
            orbColors = listOf(Color(0xFFBDD9F7), Color(0xFFD6E8FC), Color(0xFF9AC5F4), Color(0xFFCDE2FA)),
            waveAccent = Color(0xFF1D5FD6)
        )
        BrewThemeMode.MATCHA_CREAM_LIGHT -> WallpaperPalette(
            baseTop = Color(0xFFF4FBF6),
            baseBottom = Color(0xFFDCEEE2),
            orbColors = listOf(Color(0xFFB3E0C2), Color(0xFFD1EEDB), Color(0xFF92D4A9), Color(0xFFC3E8CF)),
            waveAccent = Color(0xFF15803D)
        )
    }

    fun specForDate(
        date: LocalDate = LocalDate.now(),
        themeMode: BrewThemeMode = BrewThemeMode.OBSIDIAN_COPPER
    ): DailyArtworkSpec {
        val epochDay = date.toEpochDay()
        val rng = Random(epochDay * 31_337L + 17L)
        val palette = paletteForTheme(themeMode)

        val orbs = List(4) { index ->
            OrbSpec(
                cxFraction = 0.12f + rng.nextFloat() * 0.76f,
                cyFraction = 0.10f + rng.nextFloat() * 0.80f,
                radiusFraction = 0.45f + rng.nextFloat() * 0.45f,
                color = palette.orbColors[index % palette.orbColors.size],
                alpha = 0.34f + rng.nextFloat() * 0.24f
            )
        }

        val waves = List(3) { idx ->
            val base = 0.22f + idx * 0.26f + (rng.nextFloat() - 0.5f) * 0.08f
            WaveSpec(
                yStart = base,
                yCtrl1 = (base + (rng.nextFloat() - 0.5f) * 0.28f).coerceIn(0.05f, 0.95f),
                yCtrl2 = (base + (rng.nextFloat() - 0.5f) * 0.28f).coerceIn(0.05f, 0.95f),
                yEnd = (base + (rng.nextFloat() - 0.5f) * 0.18f).coerceIn(0.05f, 0.95f),
                strokeWidth = 1.4f + rng.nextFloat() * 1.6f,
                alpha = 0.08f + rng.nextFloat() * 0.09f
            )
        }

        val grainPoints = List(160) {
            GrainPoint(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                alpha = 0.02f + rng.nextFloat() * 0.04f
            )
        }

        return DailyArtworkSpec(
            palette = palette,
            orbs = orbs,
            waves = waves,
            grainPoints = grainPoints
        )
    }
}

@Composable
fun DailyWallpaperBackground(
    modifier: Modifier = Modifier,
    scrimAlpha: Float = 0.28f,
    date: LocalDate = LocalDate.now(),
    content: @Composable BoxScope.() -> Unit
) {
    val themeMode = LocalBrewThemeMode.current
    val spec = remember(date, themeMode) { DailyWallpaperProvider.specForDate(date, themeMode) }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val maxDim = maxOf(w, h)

            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(spec.palette.baseTop, spec.palette.baseBottom),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
            )

            spec.orbs.forEach { orb ->
                val center = Offset(w * orb.cxFraction, h * orb.cyFraction)
                val radius = maxDim * orb.radiusFraction
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            orb.color.copy(alpha = orb.alpha),
                            orb.color.copy(alpha = orb.alpha * 0.35f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
            }

            spec.waves.forEach { wave ->
                val path = Path().apply {
                    moveTo(-w * 0.05f, h * wave.yStart)
                    cubicTo(
                        w * 0.32f, h * wave.yCtrl1,
                        w * 0.68f, h * wave.yCtrl2,
                        w * 1.05f, h * wave.yEnd
                    )
                }
                drawPath(
                    path = path,
                    color = spec.palette.waveAccent.copy(alpha = wave.alpha),
                    style = Stroke(width = wave.strokeWidth)
                )
            }

            spec.grainPoints.forEach { pt ->
                drawCircle(
                    color = Color.White.copy(alpha = pt.alpha),
                    radius = 1.2f,
                    center = Offset(w * pt.xFraction, h * pt.yFraction)
                )
            }
        }

        if (scrimAlpha > 0f) {
            val scrimColor = if (themeMode.isLight) {
                Color.White.copy(alpha = scrimAlpha * 0.45f)
            } else {
                Color.Black.copy(alpha = scrimAlpha)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimColor)
            )
        }

        content()
    }
}
