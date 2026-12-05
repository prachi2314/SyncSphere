package com.syncsphere.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.syncsphere.app.ui.theme.BrandIndigo
import com.syncsphere.app.ui.theme.BrandTeal

@Composable
fun SyncSphereLogo(
    modifier: Modifier = Modifier,
    logoSize: Dp = 96.dp
) {
    // Decorative only: the app name is always shown next to the logo.
    Canvas(modifier = modifier.size(logoSize)) {
        val side = this.size.minDimension

        drawRoundRect(
            brush = Brush.linearGradient(listOf(BrandIndigo, BrandTeal)),
            cornerRadius = CornerRadius(side * 0.28f, side * 0.28f)
        )

        val inset = side * 0.24f
        val arcSize = Size(side - 2 * inset, side - 2 * inset)
        val stroke = Stroke(width = side * 0.09f, cap = StrokeCap.Round)

        drawArc(
            color = Color.White,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = stroke
        )
        drawArc(
            color = Color.White,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = stroke
        )
        drawCircle(
            color = Color.White,
            radius = side * 0.07f,
            center = center
        )
    }
}