package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ManabyMotion
import com.example.ui.theme.manabyPressScale

data class SimpleNavDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

/**
 * Minimalist floating pill bottom navigation bar aligned with the Manaby visual reference.
 * Uses MaterialTheme semantic tokens, tactile press scale, haptic feedback, and selected semantics.
 */
@Composable
fun FloatingPillNavBar(
    items: List<SimpleNavDestination>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val scheme = MaterialTheme.colorScheme
    val barBg = scheme.surface.copy(alpha = 0.96f)
    val borderColor = scheme.outlineVariant
    val activeChipBg = scheme.onBackground
    val activeIconTint = scheme.background
    val inactiveTint = scheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = barBg,
            shape = RoundedCornerShape(percent = 50),
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = 6.dp,
            tonalElevation = 1.dp,
            modifier = Modifier.height(62.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { idx, item ->
                    val isSelected = idx == selectedIndex
                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) activeChipBg else Color.Transparent,
                        animationSpec = ManabyMotion.snappySpring(),
                        label = "nav_chip_bg"
                    )
                    val chipSize by animateDpAsState(
                        targetValue = if (isSelected) 44.dp else 36.dp,
                        animationSpec = ManabyMotion.dpSpring,
                        label = "nav_chip_size"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) activeIconTint else inactiveTint,
                        animationSpec = ManabyMotion.snappySpring(),
                        label = "nav_icon_tint"
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { selected = isSelected }
                            .manabyPressScale(interactionSource, pressedScale = 0.90f)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, radius = 24.dp),
                                role = Role.Tab,
                                onClick = {
                                    if (!isSelected) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onSelect(idx)
                                }
                            )
                            .testTag(item.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(chipSize)
                                .clip(CircleShape)
                                .background(chipBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Crossfade(
                                targetState = isSelected,
                                animationSpec = tween(durationMillis = 160),
                                label = "nav_icon_crossfade"
                            ) { active ->
                                Icon(
                                    imageVector = if (active) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    tint = iconTint,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
