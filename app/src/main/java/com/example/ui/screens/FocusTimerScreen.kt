package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CustomSubject
import com.example.data.DailyQuotes
import com.example.ui.components.BorderBeam
import com.example.ui.components.DailyGoalInputControl
import com.example.ui.components.InlineAiDock
import com.example.ui.components.ManabyTopBar
import com.example.ui.theme.ManabyMotion
import com.example.ui.theme.contrastOnColor
import com.example.ui.theme.manabyPressScale
import com.example.viewmodel.SimpleManabyViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun FocusTimerScreen(
    viewModel: SimpleManabyViewModel,
    onOpenSettings: () -> Unit,
    onOpenSubjectSettings: () -> Unit = onOpenSettings,
    onBack: (() -> Unit)? = null,
    onOpenFullAi: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val selectedSubject by viewModel.selectedSubject.collectAsStateWithLifecycle()
    val isRunning by viewModel.timerRunning.collectAsStateWithLifecycle()
    val elapsedSeconds by viewModel.elapsedSeconds.collectAsStateWithLifecycle()

    val todayKey by viewModel.todayKey.collectAsStateWithLifecycle()
    val todayMinutes = remember(state.sessions, todayKey) {
        state.sessions.filter { it.dateKey == todayKey }.sumOf { it.durationMinutes }
    }
    val goalMinutes = state.dailyGoalMinutes.coerceAtLeast(1)
    val streakDays = state.streakDays
    val needsGoalToday = state.goalSetDateKey != todayKey
    var draftGoalMinutes by remember(todayKey, state.dailyGoalMinutes) {
        mutableIntStateOf(((state.dailyGoalMinutes / 10f).roundToInt() * 10).coerceIn(10, 240))
    }

    val sortedSubjects = remember(state.subjects, state.sessions, todayKey) {
        viewModel.recentSortedSubjects(state)
    }
    val activeSubjectObj = remember(sortedSubjects, selectedSubject) {
        sortedSubjects.firstOrNull { it.name == selectedSubject } ?: sortedSubjects.firstOrNull()
    }
    val rawSubjectColor = activeSubjectObj?.let { Color(it.colorHex) } ?: MaterialTheme.colorScheme.primary
    val activeSubjectColor by animateColorAsState(
        targetValue = rawSubjectColor,
        animationSpec = ManabyMotion.gentleSpring(),
        label = "active_subject_color"
    )

    val headerDate = remember(todayKey) { DailyQuotes.formatHeaderDate(todayKey) }
    val dailyQuote = remember(todayKey) { DailyQuotes.quoteForDateKey(todayKey) }

    val liveMinutes = todayMinutes + (elapsedSeconds / 60L).toInt()
    val progressTarget = (liveMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = ManabyMotion.gentleSpring(),
        label = "goal_progress_arc"
    )

    var showManualDialog by remember { mutableStateOf(false) }

    val formattedTime = remember(elapsedSeconds) {
        val h = elapsedSeconds / 3600L
        val m = (elapsedSeconds % 3600L) / 60L
        val s = elapsedSeconds % 60L
        if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
    }

    val scheme = MaterialTheme.colorScheme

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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ManabyTopBar(
                points = state.points,
                streakDays = streakDays,
                onOpenSettings = onOpenSettings
            )

            if (onBack != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("timer_back_to_hub_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "勉強を始めようへ戻る",
                                tint = scheme.onBackground
                            )
                        }
                        Text(
                            text = "タイマー",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onBackground
                        )
                    }
                    Text(
                        text = headerDate,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.testTag("header_today_date")
                    )
                }
                if (state.todayToDo.isNotBlank()) {
                    Surface(
                        color = scheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp, bottom = 8.dp)
                    ) {
                        Text(
                            text = "今日やること：${state.todayToDo}",
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onPrimaryContainer,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                } else {
                    Text(
                        text = dailyQuote,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("daily_quote_text")
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = headerDate,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = scheme.onBackground,
                        modifier = Modifier.testTag("header_today_date")
                    )
                    Text(
                        text = dailyQuote,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .testTag("daily_quote_text")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(
                color = scheme.outlineVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (onBack == null && needsGoalToday) {
                Surface(
                    color = scheme.surface,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, scheme.outlineVariant),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_goal_prompt_card")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "今日の目標を決めよう",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onSurface
                        )
                        DailyGoalInputControl(
                            minutes = draftGoalMinutes,
                            onMinutesChange = { draftGoalMinutes = it },
                            label = "目標時間"
                        )
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.confirmTodayGoal(draftGoalMinutes)
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("confirm_today_goal_button")
                        ) {
                            Text("この目標で決定", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Subject bar sorted by recent study time, color-coded, with rightmost "+" button
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(sortedSubjects, key = { it.id }) { subject ->
                    val isSelected = subject.name == selectedSubject
                    val chipColor = Color(subject.colorHex)
                    val targetBg = if (isSelected) chipColor else scheme.surface
                    val targetFg = if (isSelected) contrastOnColor(chipColor) else scheme.onSurfaceVariant
                    val animatedBg by animateColorAsState(
                        targetValue = targetBg,
                        animationSpec = ManabyMotion.snappySpring(),
                        label = "chip_bg_${subject.id}"
                    )
                    val animatedFg by animateColorAsState(
                        targetValue = targetFg,
                        animationSpec = ManabyMotion.snappySpring(),
                        label = "chip_fg_${subject.id}"
                    )
                    val chipInteraction = remember { MutableInteractionSource() }

                    Surface(
                        color = animatedBg,
                        shape = RoundedCornerShape(50),
                        border = if (isSelected) null else BorderStroke(1.dp, scheme.outlineVariant),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .semantics { selected = isSelected }
                            .manabyPressScale(chipInteraction, pressedScale = 0.94f)
                            .clip(RoundedCornerShape(50))
                            .clickable(
                                interactionSource = chipInteraction,
                                indication = null
                            ) {
                                if (!isSelected) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                viewModel.selectSubject(subject.name)
                            }
                            .testTag("subject_chip_${subject.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) animatedFg.copy(alpha = 0.9f) else chipColor)
                            )
                            Text(
                                text = subject.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = animatedFg
                            )
                        }
                    }
                }

                item(key = "add_subject_button") {
                    val addInteraction = remember { MutableInteractionSource() }
                    Surface(
                        color = scheme.surface,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, scheme.outlineVariant),
                        modifier = Modifier
                            .size(48.dp)
                            .manabyPressScale(addInteraction, pressedScale = 0.92f)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = addInteraction,
                                indication = null
                            ) { onOpenSubjectSettings() }
                            .testTag("add_subject_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "教科・ワークを追加・編集",
                                tint = scheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Elevated serene Focus Card wrapped with BorderBeam while timer is running
            BorderBeam(
                active = isRunning,
                cornerRadius = 28.dp,
                borderWidth = 2.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = scheme.surface,
                    shape = RoundedCornerShape(28.dp),
                    border = if (isRunning) null else BorderStroke(1.dp, scheme.outlineVariant),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val outerTrackColor = scheme.surfaceVariant

                    // Precision concentric circular timer (inset-corrected so stroke never clips)
                    Box(
                        modifier = Modifier.size(268.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val outerTrackWidth = 16.dp.toPx()
                            val outerInset = outerTrackWidth / 2f
                            val outerSize = Size(
                                width = size.width - outerTrackWidth,
                                height = size.height - outerTrackWidth
                            )

                            // Broad soft outer halo track
                            drawArc(
                                color = outerTrackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(outerInset, outerInset),
                                size = outerSize,
                                style = Stroke(width = outerTrackWidth, cap = StrokeCap.Round)
                            )

                            // Crisp inner colored progress arc centered inside the track
                            val arcWidth = 6.dp.toPx()
                            val sweep = 360f * animatedProgress
                            if (sweep > 0.5f) {
                                drawArc(
                                    color = activeSubjectColor,
                                    startAngle = -90f,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = Offset(outerInset, outerInset),
                                    size = outerSize,
                                    style = Stroke(width = arcWidth, cap = StrokeCap.Round)
                                )

                                // Subtle precision head indicator dot on progress arc tip
                                val radius = outerSize.width / 2f
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val tipRad = (-90f + sweep) * (PI / 180.0)
                                val tipCenter = Offset(
                                    x = center.x + (radius * cos(tipRad)).toFloat(),
                                    y = center.y + (radius * sin(tipRad)).toFloat()
                                )
                                drawCircle(
                                    color = activeSubjectColor.copy(alpha = 0.22f),
                                    radius = arcWidth * 1.45f,
                                    center = tipCenter
                                )
                                drawCircle(
                                    color = activeSubjectColor,
                                    radius = arcWidth * 0.72f,
                                    center = tipCenter
                                )
                            } else if (isRunning) {
                                // Show subtle active marker at 12 o'clock even before first minute ticks
                                val startCenter = Offset(size.width / 2f, outerInset)
                                drawCircle(
                                    color = activeSubjectColor.copy(alpha = 0.26f),
                                    radius = arcWidth * 1.4f,
                                    center = startCenter
                                )
                                drawCircle(
                                    color = activeSubjectColor,
                                    radius = arcWidth * 0.65f,
                                    center = startCenter
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isRunning) "$selectedSubject を集中中" else selectedSubject,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = activeSubjectColor
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = formattedTime,
                                fontSize = if (elapsedSeconds >= 3600L) 40.sp else 52.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-1.2).sp,
                                color = scheme.onBackground,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                modifier = Modifier.testTag("timer_display")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "今日 $todayMinutes / $goalMinutes 分",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(30.dp))

                    val toggleInteraction = remember { MutableInteractionSource() }
                    val buttonBg by animateColorAsState(
                        targetValue = if (isRunning) scheme.surfaceVariant else scheme.primary,
                        animationSpec = ManabyMotion.snappySpring(),
                        label = "timer_btn_bg"
                    )
                    val buttonFg by animateColorAsState(
                        targetValue = if (isRunning) scheme.onSurface else scheme.onPrimary,
                        animationSpec = ManabyMotion.snappySpring(),
                        label = "timer_btn_fg"
                    )

                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleTimer()
                        },
                        interactionSource = toggleInteraction,
                        shape = CircleShape,
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = if (isRunning) 0.dp else 3.dp,
                            pressedElevation = 0.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonBg,
                            contentColor = buttonFg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 248.dp)
                            .height(58.dp)
                            .manabyPressScale(toggleInteraction, pressedScale = 0.96f)
                            .testTag("timer_toggle_button")
                    ) {
                        AnimatedContent(
                            targetState = isRunning,
                            transitionSpec = {
                                (fadeIn(ManabyMotion.enterTween) + scaleIn(initialScale = 0.92f)) togetherWith
                                    (fadeOut(ManabyMotion.enterTween) + scaleOut(targetScale = 0.92f))
                            },
                            label = "timer_button_label"
                        ) { running ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (running) "一時停止" else "スタート",
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (running) "一時停止" else "スタート",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = elapsedSeconds > 0L,
                        enter = expandVertically(ManabyMotion.tactileSpring()) + fadeIn(ManabyMotion.enterTween),
                        exit = shrinkVertically(ManabyMotion.snappySpring()) + fadeOut(ManabyMotion.enterTween)
                    ) {
                        Row(
                            modifier = Modifier.padding(top = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.resetTimer()
                                },
                                modifier = Modifier.testTag("timer_reset_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "リセット",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("リセット")
                            }

                            val saveInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.finishTimerAndSave()
                                },
                                interactionSource = saveInteraction,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = scheme.tertiary,
                                    contentColor = scheme.onTertiary
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .manabyPressScale(saveInteraction, pressedScale = 0.96f)
                                    .testTag("timer_save_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "記録する",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("記録する", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    TextButton(
                        onClick = { showManualDialog = true },
                        modifier = Modifier.testTag("manual_log_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "手動で記録",
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "手動で記録",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
            }

            Spacer(modifier = Modifier.height(16.dp))

            InlineAiDock(
                viewModel = viewModel,
                contextHint = "タイマーしながら質問・ヒント相談",
                onOpenFullAi = onOpenFullAi
            )

            Spacer(modifier = Modifier.height(104.dp))
        }
    }

    if (showManualDialog) {
        ManualLogDialog(
            subjects = sortedSubjects,
            initialSubject = selectedSubject,
            onDismiss = { showManualDialog = false },
            onSave = { subject, minutes, note ->
                viewModel.saveSession(subject, minutes, note)
                showManualDialog = false
            }
        )
    }
}

@Composable
private fun ManualLogDialog(
    subjects: List<CustomSubject>,
    initialSubject: String,
    onDismiss: () -> Unit,
    onSave: (subject: String, minutes: Int, note: String) -> Unit
) {
    var subject by remember { mutableStateOf(initialSubject) }
    var minutes by remember { mutableFloatStateOf(30f) }
    var note by remember { mutableStateOf("") }
    val scheme = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("勉強を記録") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(subjects, key = { it.id }) { item ->
                        val active = item.name == subject
                        val chipColor = Color(item.colorHex)
                        Surface(
                            color = if (active) chipColor else scheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .semantics { selected = active }
                                .clip(RoundedCornerShape(50))
                                .clickable { subject = item.name }
                        ) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) contrastOnColor(chipColor) else scheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = "${minutes.toInt()}分",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = scheme.primary
                    )
                    Slider(
                        value = minutes,
                        onValueChange = { minutes = it },
                        valueRange = 5f..180f,
                        steps = 34
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    label = { Text("メモ（任意）") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(subject, minutes.toInt(), note.trim()) }) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("キャンセル")
            }
        }
    )
}
