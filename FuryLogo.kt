package com.fury.assistant.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fury.assistant.ui.theme.FuryColors

@Composable
fun FuryLogo(
    size: Dp = 32.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Subtle lavender-blue radial halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    FuryColors.SoftViolet.copy(alpha = 0.28f),
                    FuryColors.ElectricBlue.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        val path = Path().apply {
            moveTo(w * 0.24f, h * 0.14f)
            lineTo(w * 0.82f, h * 0.14f)
            lineTo(w * 0.72f, h * 0.28f)
            lineTo(w * 0.39f, h * 0.28f)
            lineTo(w * 0.39f, h * 0.44f)
            lineTo(w * 0.66f, h * 0.44f)
            lineTo(w * 0.57f, h * 0.57f)
            lineTo(w * 0.39f, h * 0.57f)
            lineTo(w * 0.39f, h * 0.86f)
            lineTo(w * 0.24f, h * 0.86f)
            close()
        }

        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE9D5FF),
                    FuryColors.Lavender,
                    FuryColors.ElectricBlue
                ),
                start = Offset(w * 0.2f, h * 0.1f),
                end = Offset(w * 0.8f, h * 0.9f)
            )
        )
    }
}
