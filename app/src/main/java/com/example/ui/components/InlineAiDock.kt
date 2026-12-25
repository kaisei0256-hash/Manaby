package com.example.ui.components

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AiTaskState
import com.example.ui.theme.ManabyMotion
import com.example.ui.theme.manabyPressScale
import com.example.viewmodel.SimpleManabyViewModel

/**
 * Compact Manaby AI assistant docked directly underneath the Timer and solo study actions.
 * Uses the real Firebase AI Logic streaming chat in SimpleManabyViewModel.
 */
@Composable
fun InlineAiDock(
    viewModel: SimpleManabyViewModel,
    contextHint: String,
    placeholder: String = "わからない所やヒントを聞く",
    onOpenFullAi: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val streamState by viewModel.aiStreamState.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            attachedBitmap = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }?.let { raw ->
                    val maxSide = 1024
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

    val isSending = streamState is AiTaskState.Loading || streamState is AiTaskState.Streaming
    val canSend = !isSending && (inputText.isNotBlank() || attachedBitmap != null)
    val recentMessages = remember(messages) { messages.takeLast(3) }
    val scheme = MaterialTheme.colorScheme

    BorderBeam(
        active = isSending,
        cornerRadius = 24.dp,
        borderWidth = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("inline_ai_dock")
    ) {
        Surface(
            color = scheme.surface,
            shape = RoundedCornerShape(24.dp),
            border = if (isSending) null else BorderStroke(1.dp, scheme.outlineVariant),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_manaby_char),
                        contentDescription = "Manaby AI",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(30.dp)
                    )
                    Column {
                        Text(
                            text = "Manaby AI",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = scheme.onSurface
                        )
                        Text(
                            text = contextHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
                if (onOpenFullAi != null) {
                    TextButton(onClick = onOpenFullAi) {
                        Text("大きく開く", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Manaby AIタブを開く",
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.7f))

            // Recent conversation snippet
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                recentMessages.forEach { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isFromUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (msg.isFromUser) scheme.primary else scheme.surfaceVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(
                                topStart = 14.dp,
                                topEnd = 14.dp,
                                bottomStart = if (msg.isFromUser) 14.dp else 4.dp,
                                bottomEnd = if (msg.isFromUser) 4.dp else 14.dp
                            ),
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (msg.isFromUser) scheme.onPrimary else scheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                when (val state = streamState) {
                    is AiTaskState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "Manaby AIが考えています...",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                    is AiTaskState.Streaming -> {
                        Surface(
                            color = scheme.surfaceVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 4.dp, bottomEnd = 14.dp),
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Text(
                                text = state.partialText,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                    is AiTaskState.Error -> {
                        Surface(
                            color = scheme.errorContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                    else -> Unit
                }
            }

            // Attached photo preview
            val bmp = attachedBitmap
            if (bmp != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "添付した写真",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "写真を添付中",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { attachedBitmap = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "写真を外す", modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Input bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("inline_ai_attach_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = "写真を添付",
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = scheme.background,
                        unfocusedContainerColor = scheme.background,
                        unfocusedBorderColor = scheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("inline_ai_input")
                )

                val sendBg by animateColorAsState(
                    targetValue = if (canSend) scheme.primary else scheme.surfaceVariant,
                    animationSpec = ManabyMotion.snappySpring(),
                    label = "inline_ai_send_bg"
                )
                val sendTint by animateColorAsState(
                    targetValue = if (canSend) scheme.onPrimary else scheme.onSurfaceVariant.copy(alpha = 0.55f),
                    animationSpec = ManabyMotion.snappySpring(),
                    label = "inline_ai_send_tint"
                )
                val sendInteraction = remember { MutableInteractionSource() }

                Surface(
                    color = sendBg,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .manabyPressScale(sendInteraction, pressedScale = 0.92f)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = sendInteraction,
                            indication = null,
                            enabled = canSend
                        ) {
                            val text = inputText
                            val img = attachedBitmap
                            if (text.isNotBlank() || img != null) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                inputText = ""
                                attachedBitmap = null
                                viewModel.sendAiMessage(text, img)
                            }
                        }
                        .testTag("inline_ai_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "送信",
                            tint = sendTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
    }
}
