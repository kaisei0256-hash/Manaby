package com.example.ui.components

import android.graphics.Matrix
import android.graphics.Shader
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.SweepGradientShader
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Animated sweep-gradient border beam based directly on the user-provided Compose component.
 * Rotates the SweepGradient shader matrix so the glow travels strictly along the rounded border
 * even on non-square cards, and leaves inactive cards untouched with zero idle frame cost.
 */
@Composable
fun BorderBeam(
    modifier: Modifier = Modifier,
    active: Boolean = true,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 2.dp,
    durationMillis: Int = 1960,
    containerColor: Color = Color.Transparent,
    colors: List<Color> = listOf(
        Color.Transparent,
        Color(0xFF38BDF8),
        Color(0xFFA855F7),
        Color(0xFFEC4899),
        Color.Transparent
    ),
    content: @Composable BoxScope.() -> Unit
) {
    val angle = if (active) {
        val infiniteTransition = rememberInfiniteTransition(label = "borderBeam")
        val animatedAngle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMillis, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "beamAngle"
        )
        animatedAngle
    } else {
        0f
    }

    val shape = RoundedCornerShape(cornerRadius)
    val matrix = remember { Matrix() }

    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .drawWithContent {
                drawContent()
                if (active) {
                    val strokePx = borderWidth.toPx()
                    val radiusPx = cornerRadius.toPx()
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val brush = object : ShaderBrush() {
                        override fun createShader(size: Size): Shader {
                            val shader = SweepGradientShader(
                                center = center,
                                colors = colors,
                                colorStops = null
                            )
                            matrix.reset()
                            matrix.setRotate(angle, center.x, center.y)
                            shader.setLocalMatrix(matrix)
                            return shader
                        }
                    }
                    drawRoundRect(
                        brush = brush,
                        topLeft = Offset(strokePx / 2f, strokePx / 2f),
                        size = Size(
                            width = (size.width - strokePx).coerceAtLeast(0f),
                            height = (size.height - strokePx).coerceAtLeast(0f)
                        ),
                        cornerRadius = CornerRadius(
                            (radiusPx - strokePx / 2f).coerceAtLeast(0f),
                            (radiusPx - strokePx / 2f).coerceAtLeast(0f)
                        ),
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }
            }
    ) {
        Box(
            modifier = Modifier.padding(if (active) borderWidth else 0.dp),
            content = content
        )
    }
}
