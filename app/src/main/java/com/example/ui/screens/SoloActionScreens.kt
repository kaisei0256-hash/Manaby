package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AiTaskState
import com.example.data.CustomSubject
import com.example.data.LocalReviewCard
import com.example.ui.components.BorderBeam
import com.example.ui.components.InlineAiDock
import com.example.ui.components.ManabyTopBar
import com.example.ui.theme.ManabyMotion
import com.example.ui.theme.contrastOnColor
import com.example.ui.theme.manabyPressScale
import com.example.viewmodel.SimpleManabyViewModel

@Composable
private fun ActionScreenShell(
    title: String,
    points: Int,
    streakDays: Int,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ManabyTopBar(
                points = points,
                streakDays = streakDays,
                onOpenSettings = onOpenSettings
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("action_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "勉強を始めようへ戻る",
                        tint = scheme.onBackground
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onBackground
                )
            }

            content()

            Spacer(modifier = Modifier.height(92.dp))
        }
    }
}

@Composable
private fun ActionSubjectChips(
    subjects: List<CustomSubject>,
    selectedName: String,
    onSelect: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(subjects, key = { it.id }) { subject ->
            val active = subject.name == selectedName
            val chipColor = Color(subject.colorHex)
            val bg by animateColorAsState(
                targetValue = if (active) chipColor else scheme.background,
                animationSpec = ManabyMotion.snappySpring(),
                label = "action_chip_bg_${subject.id}"
            )
            val fg by animateColorAsState(
                targetValue = if (active) contrastOnColor(chipColor) else scheme.onSurfaceVariant,
                animationSpec = ManabyMotion.snappySpring(),
                label = "action_chip_fg_${subject.id}"
            )
            Surface(
                color = bg,
                shape = RoundedCornerShape(50),
                border = if (active) null else BorderStroke(1.dp, scheme.outlineVariant),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .semantics { selected = active }
                    .clip(RoundedCornerShape(50))
                    .clickable { onSelect(subject.name) }
                    .testTag("action_subject_chip_${subject.name}")
            ) {
                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
fun ReviewActionScreen(
    viewModel: SimpleManabyViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onGoNoteScan: () -> Unit,
    onOpenFullAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme
    val selectedChoices = remember { mutableStateMapOf<String, Int>() }

    ActionScreenShell(
        title = "復習",
        points = state.points,
        streakDays = state.streakDays,
        onBack = onBack,
        onOpenSettings = onOpenSettings,
        modifier = modifier
    ) {
        Surface(
            color = scheme.surface,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.dp, scheme.outlineVariant),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("review_cards_container")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val masteredCount = remember(state.reviewCards) {
                    state.reviewCards.count { it.mastered }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "復習カード",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = scheme.onSurface
                    )
                    Text(
                        text = "正解済 $masteredCount / ${state.reviewCards.size}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = scheme.primary
                    )
                }

                if (state.reviewCards.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "まだ復習カードがありません。\nノートを撮影するとAIが自動で復習問題を作ります。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onGoNoteScan,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("review_go_note_scan_button")
                        ) {
                            Text("ノートを撮影する", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    state.reviewCards.forEachIndexed { idx, card ->
                        ReviewCardItem(
                            card = card,
                            pickedIndex = selectedChoices[card.id],
                            onPickChoice = { choiceIdx ->
                                if (!selectedChoices.containsKey(card.id)) {
                                    selectedChoices[card.id] = choiceIdx
                                    val isCorrect = choiceIdx == card.answerIndex
                                    haptics.performHapticFeedback(
                                        if (isCorrect) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                                    )
                                    viewModel.markReviewCardAnswer(card.id, isCorrect)
                                }
                            },
                            onRetry = { selectedChoices.remove(card.id) },
                            onDelete = {
                                selectedChoices.remove(card.id)
                                viewModel.deleteReviewCard(card.id)
                            }
                        )
                        if (idx < state.reviewCards.lastIndex) {
                            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }

        InlineAiDock(
            viewModel = viewModel,
            contextHint = "復習問題のヒントや解説を聞く",
            onOpenFullAi = onOpenFullAi
        )
    }
}

@Composable
private fun ReviewCardItem(
    card: LocalReviewCard,
    pickedIndex: Int?,
    onPickChoice: (Int) -> Unit,
    onRetry: () -> Unit,
    onDelete: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val answered = pickedIndex != null
    val isCorrect = pickedIndex == card.answerIndex

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = scheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = card.subject,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = scheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (card.mastered) {
                    Surface(
                        color = scheme.tertiaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "クリア",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("review_delete_${card.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "復習カードを削除",
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Text(
            text = card.question,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = scheme.onSurface
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            card.choices.forEachIndexed { idx, label ->
                val isPicked = pickedIndex == idx
                val isRightAnswer = idx == card.answerIndex
                val bg = when {
                    !answered -> scheme.background
                    isRightAnswer -> scheme.tertiaryContainer
                    isPicked -> scheme.errorContainer
                    else -> scheme.background
                }
                val fg = when {
                    !answered -> scheme.onSurface
                    isRightAnswer -> scheme.onTertiaryContainer
                    isPicked -> scheme.onErrorContainer
                    else -> scheme.onSurfaceVariant
                }
                val borderColor = when {
                    !answered -> scheme.outlineVariant
                    isRightAnswer -> scheme.tertiary
                    isPicked -> scheme.error
                    else -> scheme.outlineVariant.copy(alpha = 0.5f)
                }

                Surface(
                    color = bg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !answered) { onPickChoice(idx) }
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = fg,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }
        }

        if (answered) {
            Surface(
                color = if (isCorrect) scheme.tertiaryContainer.copy(alpha = 0.55f) else scheme.errorContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isCorrect) "正解！ +5pt" else "おしい！もう一度確認しよう",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (isCorrect) scheme.onTertiaryContainer else scheme.onErrorContainer
                    )
                    if (card.explanation.isNotBlank()) {
                        Text(
                            text = card.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurface
                        )
                    }
                    TextButton(onClick = onRetry) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("解き直す")
                    }
                }
            }
        }
    }
}

@Composable
fun StudyPlanActionScreen(
    viewModel: SimpleManabyViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFullAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val planState by viewModel.studyPlanState.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme

    ActionScreenShell(
        title = "勉強計画",
        points = state.points,
        streakDays = state.streakDays,
        onBack = onBack,
        onOpenSettings = onOpenSettings,
        modifier = modifier
    ) {
        val isLoading = planState is AiTaskState.Loading
        BorderBeam(
            active = isLoading,
            cornerRadius = 26.dp,
            borderWidth = 2.5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("study_plan_card")
        ) {
            Surface(
                color = scheme.surface,
                shape = RoundedCornerShape(26.dp),
                border = if (isLoading) null else BorderStroke(1.dp, scheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "今日の目標まとめ",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface
                )

                Surface(
                    color = scheme.primaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "目標時間：${state.dailyGoalMinutes}分",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = scheme.onPrimaryContainer
                        )
                        if (state.todayToDo.isNotBlank()) {
                            Text(
                                text = "やること：${state.todayToDo}",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onPrimaryContainer
                            )
                        }
                        if (state.todayScopeItems.isNotEmpty()) {
                            Text(
                                text = "範囲：${state.todayScopeItems.joinToString(" / ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onPrimaryContainer
                            )
                        }
                    }
                }

                val btnInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.generateStudyPlan()
                    },
                    enabled = !isLoading,
                    interactionSource = btnInteraction,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .manabyPressScale(btnInteraction, pressedScale = 0.97f)
                        .testTag("generate_study_plan_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = scheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("計画を作成中...")
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AIに勉強計画を提案してもらう", fontWeight = FontWeight.Bold)
                    }
                }

                when (val result = planState) {
                    is AiTaskState.Success -> {
                        val suggestion = result.data
                        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.7f))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "おすすめ目標：${suggestion.goalMinutes}分",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = scheme.primary
                            )
                            Text(
                                text = suggestion.reason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurface
                            )
                            if (suggestion.monthlyFocus.isNotBlank()) {
                                Surface(
                                    color = scheme.surfaceVariant.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "重点テーマ：${suggestion.monthlyFocus}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = scheme.onSurface,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.updateDailyGoal(suggestion.goalMinutes)
                                    viewModel.showToast("目標時間を${suggestion.goalMinutes}分に更新しました")
                                },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("apply_suggested_goal_button")
                            ) {
                                Text("この目標時間（${suggestion.goalMinutes}分）を適用")
                            }
                        }
                    }
                    is AiTaskState.Error -> {
                        Surface(
                            color = scheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = result.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    else -> Unit
                }
            }
        }
        }

        InlineAiDock(
            viewModel = viewModel,
            contextHint = "時間配分や進め方を相談する",
            onOpenFullAi = onOpenFullAi
        )
    }
}

@Composable
fun NoteScanActionScreen(
    viewModel: SimpleManabyViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onGoReview: () -> Unit,
    onOpenFullAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val analysisState by viewModel.noteAnalysisState.collectAsStateWithLifecycle()
    val subjects = remember(state.subjects, state.sessions) { viewModel.recentSortedSubjects(state) }
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull()?.name ?: "数学") }
    var noteText by remember { mutableStateOf("") }
    var pickedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedBitmap = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }?.let { raw ->
                    val maxSide = 1280
                    if (raw.width > maxSide || raw.height > maxSide) {
                        val scale = maxSide.toFloat() / maxOf(raw.width, raw.height).toFloat()
                        Bitmap.createScaledBitmap(
                            raw,
                            (raw.width * scale).toInt().coerceAtLeast(1),
                            (raw.height * scale).toInt().coerceAtLeast(1),
                            true
                        )
                    } else raw
                }
            }.getOrNull()
        }
    }

    val isLoading = analysisState is AiTaskState.Loading
    val canAnalyze = !isLoading && (noteText.isNotBlank() || pickedBitmap != null)
    val scheme = MaterialTheme.colorScheme

    ActionScreenShell(
        title = "ノートを撮影する",
        points = state.points,
        streakDays = state.streakDays,
        onBack = onBack,
        onOpenSettings = onOpenSettings,
        modifier = modifier
    ) {
        BorderBeam(
            active = isLoading,
            cornerRadius = 26.dp,
            borderWidth = 2.5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("note_scan_card")
        ) {
            Surface(
                color = scheme.surface,
                shape = RoundedCornerShape(26.dp),
                border = if (isLoading) null else BorderStroke(1.dp, scheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "教科を選択",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface
                )

                ActionSubjectChips(
                    subjects = subjects,
                    selectedName = selectedSubject,
                    onSelect = { selectedSubject = it }
                )

                val bmp = pickedBitmap
                if (bmp != null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "選択したノート画像",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Surface(
                            color = scheme.surface.copy(alpha = 0.88f),
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(48.dp)
                        ) {
                            IconButton(onClick = { pickedBitmap = null }) {
                                Icon(Icons.Rounded.Close, contentDescription = "画像を削除")
                            }
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("note_pick_photo_button")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ノートの写真を選ぶ", fontWeight = FontWeight.SemiBold)
                    }
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it.take(1000) },
                    label = { Text("メモ・テキスト（任意）") },
                    placeholder = { Text("写真なしのテキストでも解析できます") },
                    minLines = 2,
                    maxLines = 5,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = scheme.background,
                        unfocusedContainerColor = scheme.background,
                        unfocusedBorderColor = scheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_text_input")
                )

                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.analyzeNoteForReview(selectedSubject, noteText, pickedBitmap)
                    },
                    enabled = canAnalyze,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("analyze_note_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = scheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ノートを解析中...")
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AIで復習問題を作る", fontWeight = FontWeight.Bold)
                    }
                }

                when (val result = analysisState) {
                    is AiTaskState.Success -> {
                        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.7f))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = scheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "復習問題を${result.data.questions.size}問保存しました",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = scheme.onSurface
                                )
                            }
                            if (result.data.weakPointsSummary.isNotBlank()) {
                                Text(
                                    text = result.data.weakPointsSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                            if (result.data.questions.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = onGoReview,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("note_go_review_button")
                                ) {
                                    Text("復習カードで解いてみる")
                                }
                            }
                        }
                    }
                    is AiTaskState.Error -> {
                        Surface(
                            color = scheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = result.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    else -> Unit
                }
            }
        }
        }

        InlineAiDock(
            viewModel = viewModel,
            contextHint = "ノートの内容について追加質問する",
            onOpenFullAi = onOpenFullAi
        )
    }
}

@Composable
fun ExplainActionScreen(
    viewModel: SimpleManabyViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFullAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val streamState by viewModel.aiStreamState.collectAsStateWithLifecycle()
    val subjects = remember(state.subjects, state.sessions) { viewModel.recentSortedSubjects(state) }
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull()?.name ?: "数学") }
    var explanation by remember { mutableStateOf("") }
    val isSending = streamState is AiTaskState.Loading || streamState is AiTaskState.Streaming
    val canSend = !isSending && explanation.isNotBlank()
    val scheme = MaterialTheme.colorScheme

    ActionScreenShell(
        title = "学習内容を説明する",
        points = state.points,
        streakDays = state.streakDays,
        onBack = onBack,
        onOpenSettings = onOpenSettings,
        modifier = modifier
    ) {
        BorderBeam(
            active = isSending,
            cornerRadius = 26.dp,
            borderWidth = 2.5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("explain_action_card")
        ) {
            Surface(
                color = scheme.surface,
                shape = RoundedCornerShape(26.dp),
                border = if (isSending) null else BorderStroke(1.dp, scheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "自分の言葉で説明すると記憶が定着します。\n下のAIがフィードバックを返します。",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )

                ActionSubjectChips(
                    subjects = subjects,
                    selectedName = selectedSubject,
                    onSelect = { selectedSubject = it }
                )

                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it.take(1000) },
                    label = { Text("学んだことを説明してみよう") },
                    placeholder = { Text("例：二次関数の平方完成は、xの係数の半分を...") },
                    minLines = 4,
                    maxLines = 8,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = scheme.background,
                        unfocusedContainerColor = scheme.background,
                        unfocusedBorderColor = scheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explain_input_field")
                )

                Button(
                    onClick = {
                        val content = explanation.trim()
                        if (content.isNotEmpty()) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            val prompt = "次の学習内容を自分の言葉で説明してみます。合っている点と、もう少し補うべきポイントを優しくヒント付きで教えてください。\n\n【教科】$selectedSubject\n【説明】$content"
                            explanation = ""
                            viewModel.sendAiMessage(prompt)
                        }
                    },
                    enabled = canSend,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("explain_submit_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AIにチェックしてもらう", fontWeight = FontWeight.Bold)
                }
            }
        }
        }

        InlineAiDock(
            viewModel = viewModel,
            contextHint = "説明のフィードバックがここに届きます",
            onOpenFullAi = onOpenFullAi
        )
    }
}

@Composable
fun QuizBattleScreen(
    viewModel: SimpleManabyViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val quizState by viewModel.quizQuestionsState.collectAsStateWithLifecycle()
    val subjects = remember(state.subjects, state.sessions) { viewModel.recentSortedSubjects(state) }
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull()?.name ?: "数学") }
    var currentIndex by remember { mutableIntStateOf(0) }
    var pickedIndex by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var awardedRound by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme

    LaunchedEffect(finished) {
        if (finished && !awardedRound) {
            awardedRound = true
            viewModel.awardQuizPoints(correctCount)
        }
    }

    ActionScreenShell(
        title = "クイズバトル",
        points = state.points,
        streakDays = state.streakDays,
        onBack = onBack,
        onOpenSettings = onOpenSettings,
        modifier = modifier
    ) {
        val isQuizLoading = quizState is AiTaskState.Loading
        BorderBeam(
            active = isQuizLoading,
            cornerRadius = 26.dp,
            borderWidth = 2.5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quiz_battle_card")
        ) {
            Surface(
                color = scheme.surface,
                shape = RoundedCornerShape(26.dp),
                border = if (isQuizLoading) null else BorderStroke(1.dp, scheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (val result = quizState) {
                    is AiTaskState.Idle, is AiTaskState.Error -> {
                        Text(
                            text = "教科を選んでAIクイズに挑戦しよう。\n1問正解ごとに +10pt 獲得できます。",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                        ActionSubjectChips(
                            subjects = subjects,
                            selectedName = selectedSubject,
                            onSelect = { selectedSubject = it }
                        )
                        if (result is AiTaskState.Error) {
                            Surface(
                                color = scheme.errorContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = result.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                currentIndex = 0
                                pickedIndex = null
                                correctCount = 0
                                finished = false
                                awardedRound = false
                                viewModel.loadQuizBattle(selectedSubject)
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("quiz_start_button")
                        ) {
                            Text("クイズを開始", fontWeight = FontWeight.Bold)
                        }
                    }

                    is AiTaskState.Loading -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = "「$selectedSubject」のクイズを作成中...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }

                    is AiTaskState.Success -> {
                        val questions = result.data
                        if (finished || currentIndex >= questions.size) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "結果発表",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = scheme.onSurface
                                )
                                Text(
                                    text = "$correctCount / ${questions.size} 問正解",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = scheme.primary
                                )
                                Text(
                                    text = "+${correctCount * 10}pt 獲得！",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = Color(0xFFD99B00)
                                )
                                Button(
                                    onClick = {
                                        currentIndex = 0
                                        pickedIndex = null
                                        correctCount = 0
                                        finished = false
                                        awardedRound = false
                                        viewModel.loadQuizBattle(selectedSubject)
                                    },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("quiz_retry_button")
                                ) {
                                    Text("もう一戦する", fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            val q = questions[currentIndex]
                            val progress = (currentIndex + 1).toFloat() / questions.size.toFloat()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Q${currentIndex + 1} / ${questions.size}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = scheme.primary
                                )
                                Text(
                                    text = q.subject.ifBlank { selectedSubject },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = scheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = q.question,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = scheme.onSurface
                            )
                            val answered = pickedIndex != null
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                q.choices.forEachIndexed { idx, label ->
                                    val isPicked = pickedIndex == idx
                                    val isRight = idx == q.answerIndex
                                    val bg = when {
                                        !answered -> scheme.background
                                        isRight -> scheme.tertiaryContainer
                                        isPicked -> scheme.errorContainer
                                        else -> scheme.background
                                    }
                                    val borderColor = when {
                                        !answered -> scheme.outlineVariant
                                        isRight -> scheme.tertiary
                                        isPicked -> scheme.error
                                        else -> scheme.outlineVariant.copy(alpha = 0.5f)
                                    }
                                    Surface(
                                        color = bg,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, borderColor),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !answered) {
                                                pickedIndex = idx
                                                if (idx == q.answerIndex) {
                                                    correctCount += 1
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                } else {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            }
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = scheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                            if (answered) {
                                val isRight = pickedIndex == q.answerIndex
                                Surface(
                                    color = if (isRight) scheme.tertiaryContainer.copy(alpha = 0.55f) else scheme.errorContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isRight) "正解！ +10pt" else "不正解",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = if (isRight) scheme.onTertiaryContainer else scheme.onErrorContainer
                                        )
                                        if (q.explanation.isNotBlank()) {
                                            Text(
                                                text = q.explanation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = scheme.onSurface
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (currentIndex < questions.lastIndex) {
                                            currentIndex += 1
                                            pickedIndex = null
                                        } else {
                                            finished = true
                                        }
                                    },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("quiz_next_button")
                                ) {
                                    Text(
                                        text = if (currentIndex < questions.lastIndex) "次の問題へ" else "結果を見る",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    else -> Unit
                }
            }
        }
        }
    }
}
