package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ChatComment
import com.example.data.model.CommentStatus
import com.example.ui.components.MembershipBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.SuperChatBadge
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StudioNavyBorder
import com.example.ui.theme.StudioNavySurface
import com.example.ui.theme.StudioNavyVoid
import com.example.ui.theme.StudioTextMuted
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.theme.SuperChatGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HistoryFilter(val labelBn: String) {
    ALL("সব"),
    SUPER_CHAT("সুপার চ্যাট"),
    MEMBERSHIP("মেম্বারশিপ"),
    READ("পড়া হয়েছে"),
    SKIPPED("স্কিপড")
}

@Composable
fun HistoryScreen(
    comments: List<ChatComment>,
    onReplayComment: (ChatComment) -> Unit,
    onClearHistory: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(HistoryFilter.ALL) }
    var showClearDialog by remember { mutableStateOf(false) }

    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    val filteredComments by remember(comments, searchQuery, selectedFilter) {
        derivedStateOf {
            comments.filter { c ->
                val matchesFilter = when (selectedFilter) {
                    HistoryFilter.ALL -> true
                    HistoryFilter.SUPER_CHAT -> c.isSuperChat
                    HistoryFilter.MEMBERSHIP -> c.isMembership
                    HistoryFilter.READ -> c.status == CommentStatus.READ
                    HistoryFilter.SKIPPED -> c.status == CommentStatus.SKIPPED
                }
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    c.authorName.contains(q, ignoreCase = true) ||
                    c.originalMessage.contains(q, ignoreCase = true) ||
                    c.translatedMessage.contains(q, ignoreCase = true)
                matchesFilter && matchesQuery
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("হিস্ট্রি মুছে ফেলবেন?") },
            text = { Text("সংরক্ষিত সব লাইভ কমেন্ট স্থায়ীভাবে মুছে ফেলা হবে।") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearDialog = false
                    },
                    modifier = Modifier.testTag("confirm_clear_history_button")
                ) {
                    Text("মুছুন", color = LiveCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "কমেন্ট হিস্ট্রি",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (comments.isNotEmpty()) {
                        IconButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier.testTag("clear_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "সব হিস্ট্রি মুছুন",
                                tint = LiveCrimson
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_search_input"),
                    placeholder = { Text("নাম বা কমেন্ট খুঁজুন...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = StudioNavyBorder,
                        focusedContainerColor = StudioNavyVoid.copy(alpha = 0.7f),
                        unfocusedContainerColor = StudioNavySurface
                    )
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HistoryFilter.entries) { filter ->
                        val selected = selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.labelBn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = EmeraldBright
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                selectedBorderColor = EmeraldPrimary,
                                borderColor = StudioNavyBorder
                            )
                        )
                    }
                }
            }

            if (filteredComments.isEmpty()) {
                item {
                    StudioCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = StudioTextMuted,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "কোনো কমেন্ট পাওয়া যায়নি",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "লাইভ সেশন চালু করলে বা টেস্ট কমেন্ট চালালে এখানে সংরক্ষিত হবে।",
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioTextSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredComments, key = { it.id }) { comment ->
                    val borderColor = when {
                        comment.isSuperChat -> SuperChatGold.copy(alpha = 0.55f)
                        comment.status == CommentStatus.SPEAKING -> EmeraldPrimary
                        else -> StudioNavyBorder
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = StudioNavySurface,
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = comment.authorName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = EmeraldBright,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (comment.isSuperChat) SuperChatBadge(comment.superChatAmount)
                                    if (comment.isMembership) MembershipBadge()
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = comment.originalMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (comment.translatedMessage != comment.originalMessage) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = comment.translatedMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (comment.isSampleTranslation) SuperChatGold else StudioTextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = comment.status.labelBn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StudioTextMuted
                                    )
                                    Text(
                                        text = timeFormat.format(Date(comment.receivedAtMillis)),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = SpaceGroteskFont),
                                        color = StudioTextMuted
                                    )
                                    if (comment.isDemoComment) {
                                        Text(
                                            text = "নমুনা",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SuperChatGold
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { onReplayComment(comment) },
                                modifier = Modifier.testTag("replay_comment_${comment.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "কমেন্ট আবার শুনুন",
                                    tint = EmeraldBright
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
