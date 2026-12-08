package com.brewledger.app.ui.theme

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class BrewThemeMode(
    val displayName: String,
    val tagline: String,
    val swatchHex: Long,
    val isLight: Boolean = false
) {
    // Dark Glassmorphism Themes
    OBSIDIAN_COPPER("Obsidian Copper", "Dark · Volcanic charcoal & warm copper", 0xFFE8985E, false),
    MIDNIGHT_SLATE("Midnight Electric", "Dark · Deep navy & arctic ice-blue", 0xFF5CC8FF, false),
    MATCHA_EMERALD("Matcha Emerald", "Dark · Forest obsidian & luminous jade", 0xFF4ADE80, false),
    VELVET_BURGUNDY("Velvet Burgundy", "Dark · Noir espresso & rose-crimson", 0xFFF472B6, false),
    CYBER_VIOLET("Cyber Violet", "Dark · Ultraviolet-black & neon lavender", 0xFFA78BFA, false),
    SMOKED_CHAMPAGNE("Smoked Champagne", "Dark · Dark roast & champagne gold", 0xFFF3D299, false),
    // Light Glassmorphism Themes
    OAT_MILK_LIGHT("Oat Milk Porcelain", "Light · Warm alabaster & caramel copper", 0xFFC2743B, true),
    ARCTIC_MIST_LIGHT("Arctic Mist", "Light · Frosted pearl & crisp steel blue", 0xFF2563EB, true),
    MATCHA_CREAM_LIGHT("Matcha Cream", "Light · Soft sage linen & botanical green", 0xFF15803D, true)
}

object ThemePreferenceStore {
    private const val PREFS = "brewledger_prefs"
    private const val KEY_THEME = "theme_mode"

    private val _themeMode = MutableStateFlow(BrewThemeMode.OBSIDIAN_COPPER)
    val themeMode: StateFlow<BrewThemeMode> = _themeMode.asStateFlow()

    fun init(context: Context) {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_THEME, BrewThemeMode.OBSIDIAN_COPPER.name)
        _themeMode.value = runCatching { BrewThemeMode.valueOf(saved ?: "") }
            .getOrDefault(BrewThemeMode.OBSIDIAN_COPPER)
    }

    fun setTheme(context: Context, mode: BrewThemeMode) {
        _themeMode.value = mode
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME, mode.name)
            .apply()
    }
}

data class BrewGlassTokens(
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val curveAccent: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val glassTop: Color,
    val glassBottom: Color,
    val borderTop: Color,
    val borderBottom: Color
)

val LocalBrewThemeMode = staticCompositionLocalOf { BrewThemeMode.OBSIDIAN_COPPER }
val LocalBrewGlassTokens = staticCompositionLocalOf {
    BrewGlassTokens(
        primaryAccent = Color(0xFFE8985E),
        secondaryAccent = Color(0xFFF4B98A),
        curveAccent = Color(0xFFE8985E),
        textPrimary = Color(0xFFF3ECE6),
        textMuted = Color(0xFFB5A99F),
        glassTop = Color(0xFF231712).copy(alpha = 0.68f),
        glassBottom = Color(0xFF0C0807).copy(alpha = 0.56f),
        borderTop = Color(0xFFE8985E).copy(alpha = 0.35f),
        borderBottom = Color.White.copy(alpha = 0.05f)
    )
}

// Theme-reactive tokens so every screen automatically adapts to Dark & Light themes!
val CopperAccent: Color @Composable get() = LocalBrewGlassTokens.current.primaryAccent
val WarmAmber: Color @Composable get() = LocalBrewGlassTokens.current.secondaryAccent
val SoftCream: Color @Composable get() = LocalBrewGlassTokens.current.textPrimary
val MutedSand: Color @Composable get() = LocalBrewGlassTokens.current.textMuted

val DeepEspresso = Color(0xFF1A1412)
val ObsidianBg = Color(0xFF0B0A0A)
val SubtleGlassBorder = Color.White.copy(alpha = 0.12f)
val GlassCardFill = Color.Black.copy(alpha = 0.52f)
val PositiveSage = Color(0xFF2E9E6B)
val WarningCoral = Color(0xFFE05A47)

@Composable
fun BrewLedgerTheme(
    themeMode: BrewThemeMode = BrewThemeMode.OBSIDIAN_COPPER,
    content: @Composable () -> Unit
) {
    val tokens = when (themeMode) {
        BrewThemeMode.OBSIDIAN_COPPER -> BrewGlassTokens(
            primaryAccent = Color(0xFFE8985E),
            secondaryAccent = Color(0xFFF4B98A),
            curveAccent = Color(0xFFE8985E),
            textPrimary = Color(0xFFF5EFEA),
            textMuted = Color(0xFFB8ACA2),
            glassTop = Color(0xFF231712).copy(alpha = 0.68f),
            glassBottom = Color(0xFF0C0807).copy(alpha = 0.56f),
            borderTop = Color(0xFFE8985E).copy(alpha = 0.35f),
            borderBottom = Color.White.copy(alpha = 0.05f)
        )
        BrewThemeMode.MIDNIGHT_SLATE -> BrewGlassTokens(
            primaryAccent = Color(0xFF5CC8FF),
            secondaryAccent = Color(0xFFA6E1FF),
            curveAccent = Color(0xFF5CC8FF),
            textPrimary = Color(0xFFF0F6FC),
            textMuted = Color(0xFFA4B8CC),
            glassTop = Color(0xFF0E1D30).copy(alpha = 0.70f),
            glassBottom = Color(0xFF060C16).copy(alpha = 0.58f),
            borderTop = Color(0xFF5CC8FF).copy(alpha = 0.38f),
            borderBottom = Color.White.copy(alpha = 0.05f)
        )
        BrewThemeMode.MATCHA_EMERALD -> BrewGlassTokens(
            primaryAccent = Color(0xFF4ADE80),
            secondaryAccent = Color(0xFF9DF5BC),
            curveAccent = Color(0xFF4ADE80),
            textPrimary = Color(0xFFEEF7F1),
            textMuted = Color(0xFFA3BFAE),
            glassTop = Color(0xFF0D2419).copy(alpha = 0.70f),
            glassBottom = Color(0xFF06100B).copy(alpha = 0.58f),
            borderTop = Color(0xFF4ADE80).copy(alpha = 0.36f),
            borderBottom = Color.White.copy(alpha = 0.05f)
        )
        BrewThemeMode.VELVET_BURGUNDY -> BrewGlassTokens(
            primaryAccent = Color(0xFFF472B6),
            secondaryAccent = Color(0xFFFBCFE8),
            curveAccent = Color(0xFFF472B6),
            textPrimary = Color(0xFFFBF0F5),
            textMuted = Color(0xFFC9A7B8),
            glassTop = Color(0xFF2B101E).copy(alpha = 0.70f),
            glassBottom = Color(0xFF12060C).copy(alpha = 0.58f),
            borderTop = Color(0xFFF472B6).copy(alpha = 0.36f),
            borderBottom = Color.White.copy(alpha = 0.05f)
        )
        BrewThemeMode.CYBER_VIOLET -> BrewGlassTokens(
            primaryAccent = Color(0xFFA78BFA),
            secondaryAccent = Color(0xFFDDD6FE),
            curveAccent = Color(0xFFA78BFA),
            textPrimary = Color(0xFFF4F0FF),
            textMuted = Color(0xFFB5A9D6),
            glassTop = Color(0xFF1D1333).copy(alpha = 0.70f),
            glassBottom = Color(0xFF0B0717).copy(alpha = 0.58f),
            borderTop = Color(0xFFA78BFA).copy(alpha = 0.38f),
            borderBottom = Color.White.copy(alpha = 0.05f)
        )
        BrewThemeMode.SMOKED_CHAMPAGNE -> BrewGlassTokens(
            primaryAccent = Color(0xFFF3D299),
            secondaryAccent = Color(0xFFFFECC7),
            curveAccent = Color(0xFFF3D299),
            textPrimary = Color(0xFFF7F2EA),
            textMuted = Color(0xFFC2B7A6),
            glassTop = Color(0xFF241E16).copy(alpha = 0.68f),
            glassBottom = Color(0xFF0E0B08).copy(alpha = 0.56f),
            borderTop = Color(0xFFF3D299).copy(alpha = 0.34f),
            borderBottom = Color.White.copy(alpha = 0.05f)
        )
        BrewThemeMode.OAT_MILK_LIGHT -> BrewGlassTokens(
            primaryAccent = Color(0xFFB8662E),
            secondaryAccent = Color(0xFF8C4A1F),
            curveAccent = Color(0xFFB8662E),
            textPrimary = Color(0xFF1E1612),
            textMuted = Color(0xFF5E5148),
            glassTop = Color(0xFFFFFCF8).copy(alpha = 0.76f),
            glassBottom = Color(0xFFF5ECE2).copy(alpha = 0.68f),
            borderTop = Color(0xFFB8662E).copy(alpha = 0.32f),
            borderBottom = Color.Black.copy(alpha = 0.06f)
        )
        BrewThemeMode.ARCTIC_MIST_LIGHT -> BrewGlassTokens(
            primaryAccent = Color(0xFF1D5FD6),
            secondaryAccent = Color(0xFF2B4C8C),
            curveAccent = Color(0xFF1D5FD6),
            textPrimary = Color(0xFF0F172A),
            textMuted = Color(0xFF475569),
            glassTop = Color(0xFFFFFFFF).copy(alpha = 0.78f),
            glassBottom = Color(0xFFEAF2FA).copy(alpha = 0.70f),
            borderTop = Color(0xFF1D5FD6).copy(alpha = 0.28f),
            borderBottom = Color.Black.copy(alpha = 0.06f)
        )
        BrewThemeMode.MATCHA_CREAM_LIGHT -> BrewGlassTokens(
            primaryAccent = Color(0xFF15803D),
            secondaryAccent = Color(0xFF166534),
            curveAccent = Color(0xFF15803D),
            textPrimary = Color(0xFF102218),
            textMuted = Color(0xFF446150),
            glassTop = Color(0xFFFAFFFC).copy(alpha = 0.78f),
            glassBottom = Color(0xFFE9F5EE).copy(alpha = 0.70f),
            borderTop = Color(0xFF15803D).copy(alpha = 0.30f),
            borderBottom = Color.Black.copy(alpha = 0.06f)
        )
    }

    val colorScheme = if (themeMode.isLight) {
        lightColorScheme(
            primary = tokens.primaryAccent,
            onPrimary = Color.White,
            primaryContainer = tokens.primaryAccent.copy(alpha = 0.14f),
            onPrimaryContainer = tokens.secondaryAccent,
            secondary = tokens.secondaryAccent,
            onSecondary = Color.White,
            tertiary = PositiveSage,
            background = Color(0xFFF7F4F0),
            onBackground = tokens.textPrimary,
            surface = Color(0xFFFFFDF9),
            onSurface = tokens.textPrimary,
            surfaceVariant = Color(0xFFEDE7E0),
            onSurfaceVariant = tokens.textMuted,
            outline = tokens.borderTop,
            error = WarningCoral
        )
    } else {
        darkColorScheme(
            primary = tokens.primaryAccent,
            onPrimary = Color(0xFF100C0A),
            primaryContainer = tokens.primaryAccent.copy(alpha = 0.24f),
            onPrimaryContainer = tokens.secondaryAccent,
            secondary = tokens.secondaryAccent,
            onSecondary = Color(0xFF100C0A),
            tertiary = PositiveSage,
            background = ObsidianBg,
            onBackground = tokens.textPrimary,
            surface = DeepEspresso,
            onSurface = tokens.textPrimary,
            surfaceVariant = Color(0xFF211C19),
            onSurfaceVariant = tokens.textMuted,
            outline = tokens.borderTop,
            error = WarningCoral
        )
    }

    CompositionLocalProvider(
        LocalBrewThemeMode provides themeMode,
        LocalBrewGlassTokens provides tokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BrewTypography,
            content = content
        )
    }
}
