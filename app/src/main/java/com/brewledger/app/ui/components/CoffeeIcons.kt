package com.brewledger.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.brewledger.app.ui.theme.LocalBrewGlassTokens

/**
 * Custom minimalist thin-line coffee vector icons drawn directly in Compose Canvas.
 */
@Composable
fun V60DripperIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = LocalBrewGlassTokens.current.primaryAccent
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val cone = Path().apply {
            moveTo(w * 0.16f, h * 0.22f)
            lineTo(w * 0.84f, h * 0.22f)
            lineTo(w * 0.58f, h * 0.66f)
            lineTo(w * 0.42f, h * 0.66f)
            close()
        }
        drawPath(cone, color = tint, style = stroke)
        // Base flange
        drawLine(tint, Offset(w * 0.30f, h * 0.68f), Offset(w * 0.70f, h * 0.68f), strokeWidth = w * 0.085f, cap = StrokeCap.Round)
        // Handle arc
        drawArc(
            color = tint,
            startAngle = -65f,
            sweepAngle = 145f,
            useCenter = false,
            topLeft = Offset(w * 0.68f, h * 0.28f),
            size = Size(w * 0.22f, h * 0.30f),
            style = stroke
        )
        // Falling coffee drop
        drawCircle(color = tint, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.84f))
    }
}

@Composable
fun GooseneckKettleIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = LocalBrewGlassTokens.current.primaryAccent
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // Kettle body
        val body = Path().apply {
            moveTo(w * 0.36f, h * 0.32f)
            lineTo(w * 0.74f, h * 0.32f)
            lineTo(w * 0.80f, h * 0.80f)
            lineTo(w * 0.30f, h * 0.80f)
            close()
        }
        drawPath(body, color = tint, style = stroke)
        // Lid knob
        drawLine(tint, Offset(w * 0.50f, h * 0.24f), Offset(w * 0.60f, h * 0.24f), strokeWidth = w * 0.085f, cap = StrokeCap.Round)
        // Gooseneck spout
        val spout = Path().apply {
            moveTo(w * 0.32f, h * 0.70f)
            cubicTo(w * 0.14f, h * 0.70f, w * 0.22f, h * 0.34f, w * 0.08f, h * 0.32f)
        }
        drawPath(spout, color = tint, style = stroke)
        // Handle
        val handle = Path().apply {
            moveTo(w * 0.75f, h * 0.40f)
            cubicTo(w * 0.94f, h * 0.40f, w * 0.94f, h * 0.70f, w * 0.79f, h * 0.70f)
        }
        drawPath(handle, color = tint, style = stroke)
    }
}

@Composable
fun CoffeeBeanIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = LocalBrewGlassTokens.current.primaryAccent
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
        drawOval(
            color = tint,
            topLeft = Offset(w * 0.20f, h * 0.12f),
            size = Size(w * 0.60f, h * 0.76f),
            style = stroke
        )
        val crease = Path().apply {
            moveTo(w * 0.52f, h * 0.14f)
            cubicTo(w * 0.38f, h * 0.38f, w * 0.62f, h * 0.62f, w * 0.48f, h * 0.86f)
        }
        drawPath(crease, color = tint, style = stroke)
    }
}

@Composable
fun WaterDropletIcon(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tint: Color = LocalBrewGlassTokens.current.curveAccent
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val drop = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            cubicTo(w * 0.78f, h * 0.46f, w * 0.82f, h * 0.84f, w * 0.50f, h * 0.88f)
            cubicTo(w * 0.18f, h * 0.84f, w * 0.22f, h * 0.46f, w * 0.50f, h * 0.12f)
            close()
        }
        drawPath(drop, color = tint, style = stroke)
    }
}

@Composable
fun ThermometerMiniIcon(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tint: Color = LocalBrewGlassTokens.current.secondaryAccent
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.09f
        drawLine(tint, Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.62f), strokeWidth = sw, cap = StrokeCap.Round)
        drawCircle(tint, radius = w * 0.18f, center = Offset(w * 0.50f, h * 0.74f), style = Stroke(width = sw))
    }
}
