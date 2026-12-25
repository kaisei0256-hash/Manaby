package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SavedFriend
import com.example.ui.theme.ManabyMotion

private data class ComparisonEntry(
    val id: String,
    val nickname: String,
    val todayMinutes: Int,
    val weeklyMinutes: Int,
    val isMe: Boolean
)

@Composable
fun FriendComparisonList(
    myNickname: String,
    myTodayMinutes: Int,
    myWeeklyMinutes: Int,
    friends: List<SavedFriend>,
    onRemoveFriend: ((code: String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val entries = remember(myNickname, myTodayMinutes, myWeeklyMinutes, friends) {
        val me = ComparisonEntry(
            id = "__me__",
            nickname = myNickname.ifBlank { "ユーザー" },
            todayMinutes = myTodayMinutes,
            weeklyMinutes = myWeeklyMinutes,
            isMe = true
        )
        val friendEntries = friends.map { f ->
            ComparisonEntry(
                id = f.code,
                nickname = f.nickname,
                todayMinutes = f.todayMinutes,
                weeklyMinutes = f.weeklyMinutes,
                isMe = false
            )
        }
        (listOf(me) + friendEntries).sortedWith(
            compareByDescending<ComparisonEntry> { it.todayMinutes }
                .thenByDescending { it.weeklyMinutes }
        )
    }

    val maxToday = remember(entries) {
        (entries.maxOfOrNull { it.todayMinutes } ?: 0).coerceAtLeast(30)
    }
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        entries.forEachIndexed { index, entry ->
            val targetProgress = (entry.todayMinutes.toFloat() / maxToday.toFloat()).coerceIn(0f, 1f)
            val animatedProgress by animateFloatAsState(
                targetValue = targetProgress,
                animationSpec = ManabyMotion.gentleSpring(),
                label = "friend_progress_${entry.id}"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${index + 1}. ${entry.nickname}${if (entry.isMe) "（あなた）" else ""}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (entry.isMe) FontWeight.Bold else FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (entry.isMe) scheme.primary else scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "今日 ${entry.todayMinutes}分 ・ 週 ${entry.weeklyMinutes}分",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = if (entry.isMe) scheme.primary
                        else scheme.primary.copy(alpha = 0.42f),
                        trackColor = scheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }

                if (!entry.isMe && onRemoveFriend != null) {
                    IconButton(onClick = { onRemoveFriend(entry.id) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "${entry.nickname}を削除",
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
