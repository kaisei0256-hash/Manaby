package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ManabyTopBar
import com.example.viewmodel.SimpleManabyViewModel
import kotlin.math.roundToInt

/**
 * Matches the user's attached "今日の目標" screen closely:
 * - Top bar: Manaby wordmark + gold points + flame streak
 * - White rounded card:
 *   - Title: 今日の目標
 *   - 目標時間: dotted blue pill slider bar with vertical bar thumb
 *   - 今日やること: pill-shaped outlined text field
 *   - 今日勉強する範囲: pill-shaped outlined text field + "+" button
 *   - Soft periwinkle rounded list card with horizontal dividers
 *   - Full-width cobalt blue pill CTA: この目標で決定
 */
@Composable
fun TodayGoalScreen(
    viewModel: SimpleManabyViewModel,
    onOpenSettings: () -> Unit,
    onGoalConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.5f

    var draftMinutes by remember(state.dailyGoalMinutes) {
        mutableIntStateOf(((state.dailyGoalMinutes / 10f).roundToInt() * 10).coerceIn(10, 240))
    }
    var toDoText by remember(state.todayToDo) { mutableStateOf(state.todayToDo) }
    var scopeDraft by remember { mutableStateOf("") }
    val scopeItems = remember(state.todayScopeItems) {
        mutableStateListOf<String>().apply { addAll(state.todayScopeItems) }
    }
    var showExactMinutesDialog by remember { mutableStateOf(false) }

    val primaryBlue = Color(0xFF215AD8)
    val scopeCardBg = if (isDark) scheme.primaryContainer else Color(0xFFB5C7F2)
    val scopeDividerColor = if (isDark) scheme.onPrimaryContainer.copy(alpha = 0.25f) else Color(0xFF1F2937)
    val fieldOutline = if (isDark) scheme.outline else Color(0xFF1F2937)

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
                    .weight(1f)
                    .testTag("daily_goal_prompt_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "今日の目標",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 目標時間 + dotted blue pill bar slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "目標時間",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onSurface
                        )
                        Text(
                            text = "${draftMinutes}分",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = primaryBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showExactMinutesDialog = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("goal_minutes_tap_target")
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    DottedGoalSliderBar(
                        minutes = draftMinutes,
                        onMinutesChange = { draftMinutes = it },
                        barColor = primaryBlue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("goal_minutes_slider")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 今日やること
                    Text(
                        text = "今日やること",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = toDoText,
                        onValueChange = { toDoText = it.take(120) },
                        placeholder = { Text("例：数学ワークを終わらせる") },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryBlue,
                            unfocusedBorderColor = fieldOutline,
                            focusedContainerColor = scheme.surface,
                            unfocusedContainerColor = scheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("today_goal_todo_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // 今日勉強する範囲 + "+" button
                    Text(
                        text = "今日勉強する範囲",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = scheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = scopeDraft,
                            onValueChange = { scopeDraft = it.take(80) },
                            placeholder = { Text("例：P.24〜30") },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryBlue,
                                unfocusedBorderColor = fieldOutline,
                                focusedContainerColor = scheme.surface,
                                unfocusedContainerColor = scheme.surface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("today_goal_scope_input")
                        )
                        IconButton(
                            onClick = {
                                val trimmed = scopeDraft.trim()
                                if (trimmed.isNotEmpty() && scopeItems.size < 30) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scopeItems.add(trimmed)
                                    scopeDraft = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("today_goal_add_scope_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "勉強範囲を追加",
                                tint = scheme.onSurface,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Periwinkle-blue rounded list card matching screenshot (scrolls internally only if full)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Surface(
                            color = scopeCardBg,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            if (scopeItems.isEmpty()) {
                                Text(
                                    text = "＋ボタンで範囲を追加できます",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isDark) scheme.onPrimaryContainer.copy(alpha = 0.75f)
                                    else Color(0xFF1E293B).copy(alpha = 0.65f),
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            } else {
                                scopeItems.forEachIndexed { index, item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isDark) scheme.onPrimaryContainer else Color(0xFF0F172A),
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(vertical = 8.dp)
                                        )
                                        IconButton(
                                            onClick = { scopeItems.removeAt(index) }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "範囲を削除",
                                                tint = if (isDark) scheme.onPrimaryContainer.copy(alpha = 0.75f)
                                                else Color(0xFF1E293B).copy(alpha = 0.75f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    if (index < scopeItems.lastIndex) {
                                        HorizontalDivider(
                                            color = scopeDividerColor,
                                            thickness = 1.2.dp
                                        )
                                    }
                                }
                            }
                        }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            val finalDraft = scopeDraft.trim()
                            val combined = if (finalDraft.isNotEmpty()) {
                                scopeItems.toList() + finalDraft
                            } else {
                                scopeItems.toList()
                            }
                            viewModel.confirmTodayGoal(
                                minutes = draftMinutes,
                                toDo = toDoText,
                                scopeItems = combined
                            )
                            onGoalConfirmed()
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("confirm_today_goal_button")
                    ) {
                        Text(
                            text = "この目標で決定",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }

    if (showExactMinutesDialog) {
        var text by remember { mutableStateOf(draftMinutes.toString()) }
        val parsed = text.toIntOrNull()
        val isValid = parsed != null && parsed in 1..600

        AlertDialog(
            onDismissRequest = { showExactMinutesDialog = false },
            title = { Text("目標時間を入力") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { next ->
                        if (next.length <= 3 && next.all { it.isDigit() }) {
                            text = next
                        }
                    },
                    label = { Text("分（1〜600）") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = text.isNotEmpty() && !isValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exact_goal_minutes_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        parsed?.let { draftMinutes = it }
                        showExactMinutesDialog = false
                    },
                    enabled = isValid
                ) {
                    Text("決定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExactMinutesDialog = false }) {
                    Text("キャンセル")
                }
            }
        )
    }
}

/**
 * Custom dotted blue bar slider matching the exact visual in the user's "今日の目標" screenshot:
 * A rounded blue pill track with evenly spaced crisp white dots and a vertical bar indicator thumb.
 */
@Composable
private fun DottedGoalSliderBar(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var widthPx by remember { mutableIntStateOf(1) }
    val minVal = 10f
    val maxVal = 240f
    val stepsCount = 23 // 10, 20, ..., 240 (24 positions -> 23 intervals)
    val fraction = ((minutes.toFloat() - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)

    fun updateFromX(x: Float) {
        val w = widthPx.toFloat().coerceAtLeast(1f)
        val rawFrac = (x / w).coerceIn(0f, 1f)
        val snapped = (minVal + rawFrac * (maxVal - minVal)).let {
            ((it / 10f).roundToInt() * 10).coerceIn(10, 240)
        }
        if (snapped != minutes) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onMinutesChange(snapped)
        }
    }

    Box(
        modifier = modifier
            .height(48.dp)
            .onSizeChanged { widthPx = it.width }
            .pointerInput(Unit) {
                detectTapGestures { offset -> updateFromX(offset.x) }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    updateFromX(change.position.x)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        ) {
            val thumbBarWidth = 5.dp.toPx()
            val gapAfterTrack = 6.dp.toPx()
            val maxTrackWidth = size.width - thumbBarWidth - gapAfterTrack
            val trackHeight = 26.dp.toPx()
            val trackTop = (size.height - trackHeight) / 2f
            val activeWidth = (maxTrackWidth * fraction).coerceAtLeast(24.dp.toPx())

            // Full subtle background track for unfilled range
            drawRoundRect(
                color = barColor.copy(alpha = 0.14f),
                topLeft = Offset(0f, trackTop),
                size = Size(maxTrackWidth, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )

            // Active filled cobalt-blue pill bar
            drawRoundRect(
                color = barColor,
                topLeft = Offset(0f, trackTop),
                size = Size(activeWidth, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )

            // Evenly spaced crisp white dots inside the active blue track
            val dotRadius = 2.6.dp.toPx()
            val paddingX = 12.dp.toPx()
            val usableWidth = (maxTrackWidth - paddingX * 2f).coerceAtLeast(1f)
            val centerY = size.height / 2f
            for (i in 0..stepsCount) {
                val cx = paddingX + (usableWidth * i / stepsCount)
                if (cx <= activeWidth - dotRadius * 1.6f) {
                    drawCircle(
                        color = Color.White,
                        radius = dotRadius,
                        center = Offset(cx, centerY)
                    )
                } else {
                    drawCircle(
                        color = barColor.copy(alpha = 0.35f),
                        radius = dotRadius * 0.85f,
                        center = Offset(cx, centerY)
                    )
                }
            }

            // Crisp vertical bar indicator thumb right beside the active bar edge
            val barLeft = (activeWidth + gapAfterTrack).coerceAtMost(size.width - thumbBarWidth)
            drawRoundRect(
                color = barColor,
                topLeft = Offset(barLeft, 2.dp.toPx()),
                size = Size(thumbBarWidth, size.height - 4.dp.toPx()),
                cornerRadius = CornerRadius(thumbBarWidth / 2f, thumbBarWidth / 2f)
            )
        }
    }
}
