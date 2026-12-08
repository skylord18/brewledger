package com.brewledger.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.brewledger.app.ui.theme.LocalBrewGlassTokens
import java.util.Locale

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    containerColor: Color = Color.Transparent,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalBrewGlassTokens.current
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = if (borderColor != null) {
        Brush.linearGradient(listOf(borderColor, borderColor.copy(alpha = 0.25f)))
    } else {
        Brush.linearGradient(listOf(tokens.borderTop, tokens.borderBottom))
    }
    val border = BorderStroke(0.9.dp, borderBrush)
    val glassBg = Brush.verticalGradient(listOf(tokens.glassTop, tokens.glassBottom))

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = border
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(glassBg)
                    .padding(contentPadding),
                content = content
            )
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = border
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(glassBg)
                    .padding(contentPadding),
                content = content
            )
        }
    }
}

fun formatDurationMmSs(totalSeconds: Int): String {
    val clamped = totalSeconds.coerceAtLeast(0)
    val minutes = clamped / 60
    val seconds = clamped % 60
    return String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
}

fun formatRatio(doseGrams: Float, waterGrams: Float): String {
    if (doseGrams <= 0f) return "1:—"
    val ratio = waterGrams / doseGrams
    return if (kotlin.math.abs(ratio - kotlin.math.round(ratio)) < 0.05f) {
        "1:${kotlin.math.round(ratio).toInt()}"
    } else {
        String.format(Locale.ROOT, "1:%.1f", ratio)
    }
}
