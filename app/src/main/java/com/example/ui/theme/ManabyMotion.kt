package com.example.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset

/**
 * Shared motion tokens inspired by physical, quiet, purposeful spring ergonomics.
 * Fast feedback, zero excessive bounce, consistent feel across every interaction.
 */
object ManabyMotion {
    fun <T> snappySpring() = spring<T>(
        dampingRatio = 0.82f,
        stiffness = 520f
    )

    fun <T> tactileSpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = 420f
    )

    fun <T> gentleSpring() = spring<T>(
        dampingRatio = 0.88f,
        stiffness = Spring.StiffnessMediumLow
    )

    val subtleFadeDurationMs = 180
    val enterTween = tween<Float>(durationMillis = subtleFadeDurationMs)
    val layoutIntSpring = spring<IntOffset>(
        dampingRatio = 0.85f,
        stiffness = 420f
    )
    val dpSpring = spring<Dp>(
        dampingRatio = 0.78f,
        stiffness = 440f
    )
}

/**
 * Subtle tactile press compression (0.97f) driven by the same interaction source as clickable/Button.
 */
fun Modifier.manabyPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = ManabyMotion.snappySpring(),
        label = "manaby_press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Chooses crisp readable ink (dark slate or pure white) against custom subject accent chips.
 */
@Composable
fun contrastOnColor(background: Color): Color {
    return if (background.luminance() > 0.56f) InkPrimary else Color.White
}
