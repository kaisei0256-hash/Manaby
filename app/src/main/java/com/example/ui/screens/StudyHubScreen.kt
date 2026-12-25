package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ManabyTopBar
import com.example.ui.theme.manabyPressScale
import com.example.viewmodel.SimpleManabyViewModel

/**
 * Compact, non-scrolling "勉強を始めよう" home screen matching the user's attached design:
 * - Top bar: Manaby wordmark + gold points + flame streak
 * - White rounded container card fitting neatly in a single viewport without scrolling:
 *   - Title: 勉強を始めよう
 *   - Cobalt blue box "ひとりで": solid white "タイマー" pill + white dashed-outline pills
 *   - Cobalt blue box "みんなで": solid white "勉強時間バトル", "クイズバトル" pills
 */
@Composable
fun StudyHubScreen(
    viewModel: SimpleManabyViewModel,
    onOpenSettings: () -> Unit,
    onOpenTimer: () -> Unit,
    onOpenReview: () -> Unit,
    onOpenStudyPlan: () -> Unit,
    onOpenNoteScan: () -> Unit,
    onOpenExplain: () -> Unit,
    onOpenTimeBattle: () -> Unit,
    onOpenQuizBattle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme
    val panelBlue = Color(0xFF215AD8)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ManabyTopBar(
                points = state.points,
                streakDays = state.streakDays,
                onOpenSettings = onOpenSettings
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                color = scheme.surface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, scheme.outlineVariant),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("study_hub_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "勉強を始めよう",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    // Blue section 1: ひとりで
                    Surface(
                        color = panelBlue,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = "ひとりで",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            HubSolidWhitePill(
                                label = "タイマー",
                                textColor = panelBlue,
                                onClick = onOpenTimer,
                                testTag = "hub_timer_button"
                            )

                            HubDashedWhitePill(
                                label = "復習",
                                onClick = onOpenReview,
                                testTag = "hub_review_button"
                            )

                            HubDashedWhitePill(
                                label = "勉強計画",
                                onClick = onOpenStudyPlan,
                                testTag = "hub_plan_button"
                            )

                            HubDashedWhitePill(
                                label = "ノートを撮影する",
                                onClick = onOpenNoteScan,
                                testTag = "hub_note_scan_button"
                            )

                            HubDashedWhitePill(
                                label = "学習内容を説明する",
                                onClick = onOpenExplain,
                                testTag = "hub_explain_button"
                            )
                        }
                    }

                    // Blue section 2: みんなで
                    Surface(
                        color = panelBlue,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = "みんなで",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            HubSolidWhitePill(
                                label = "勉強時間バトル",
                                textColor = panelBlue,
                                onClick = onOpenTimeBattle,
                                testTag = "hub_time_battle_button"
                            )

                            HubSolidWhitePill(
                                label = "クイズバトル",
                                textColor = panelBlue,
                                onClick = onOpenQuizBattle,
                                testTag = "hub_quiz_battle_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HubSolidWhitePill(
    label: String,
    textColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .manabyPressScale(interactionSource, pressedScale = 0.97f)
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HubDashedWhitePill(
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .manabyPressScale(interactionSource, pressedScale = 0.97f)
            .clip(RoundedCornerShape(50))
            .drawBehind {
                val strokePx = 1.5.dp.toPx()
                val dashPx = 6.dp.toPx()
                val gapPx = 4.dp.toPx()
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.92f),
                    cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                    style = Stroke(
                        width = strokePx,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, gapPx), 0f)
                    )
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
    }
}
