package com.fury.assistant.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fury.assistant.model.AiState
import com.fury.assistant.ui.theme.FuryColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AiCoreOrb(
    state: AiState,
    amplitude: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "fury_core")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (state) {
                    AiState.PROCESSING -> 700
                    AiState.LISTENING -> 900
                    AiState.SPEAKING -> 800
                    else -> 2400
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (state == AiState.PROCESSING) 2200 else 12000,
                easing = LinearEasing
            )
        ),
        label = "rotation"
    )

    val primaryAccent = when (state) {
        AiState.ERROR -> FuryColors.ErrorCoral
        AiState.OFFLINE -> Color(0xFF6B7280)
        AiState.LISTENING -> FuryColors.ElectricBlue
        AiState.EXECUTING -> FuryColors.SuccessMint
        else -> FuryColors.SoftViolet
    }

    val secondaryAccent = when (state) {
        AiState.ERROR -> FuryColors.ErrorCoral.copy(alpha = 0.4f)
        AiState.OFFLINE -> Color(0xFF374151)
        else -> FuryColors.ElectricBlue
    }

    val dynamicScale = pulse + (amplitude * 0.14f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(230.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseRadius = size.minDimension * 0.28f * dynamicScale

                // Outer ambient glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryAccent.copy(alpha = 0.34f),
                            secondaryAccent.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.48f * pulse
                    ),
                    radius = size.minDimension * 0.48f * pulse,
                    center = center
                )

                // Rotating orbital ring
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            FuryColors.Lavender.copy(alpha = 0.7f),
                            secondaryAccent.copy(alpha = 0.85f),
                            Color.Transparent
                        ),
                        center = center
                    ),
                    radius = baseRadius * 1.24f,
                    center = center,
                    style = Stroke(width = 2.5.dp.toPx())
                )

                // Audio-reactive waveform ticks during LISTENING or SPEAKING
                if (state == AiState.LISTENING || state == AiState.SPEAKING) {
                    val barCount = 32
                    for (i in 0 until barCount) {
                        val angleRad = Math.toRadians((i * (360.0 / barCount)) + rotation * 0.3)
                        val wave = (sin(i * 0.9 + rotation * 0.08).toFloat() + 1f) * 0.5f
                        val barLen = (8f + (amplitude * 28f * wave)).dp.toPx()
                        val startR = baseRadius * 1.32f
                        val start = Offset(
                            center.x + (startR * cos(angleRad)).toFloat(),
                            center.y + (startR * sin(angleRad)).toFloat()
                        )
                        val end = Offset(
                            center.x + ((startR + barLen) * cos(angleRad)).toFloat(),
                            center.y + ((startR + barLen) * sin(angleRad)).toFloat()
                        )
                        drawLine(
                            color = secondaryAccent.copy(alpha = 0.75f),
                            start = start,
                            end = end,
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Inner core sphere
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFEDE9FE),
                            FuryColors.Lavender,
                            primaryAccent,
                            FuryColors.DeepNavy
                        ),
                        center = Offset(center.x - baseRadius * 0.2f, center.y - baseRadius * 0.2f),
                        radius = baseRadius * 1.15f
                    ),
                    radius = baseRadius,
                    center = center
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = state.label,
            color = primaryAccent,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.4.sp
        )
    }
}
