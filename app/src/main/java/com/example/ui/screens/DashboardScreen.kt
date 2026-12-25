package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.SavedStreamEntity
import com.example.data.model.ChatComment
import com.example.service.LiveSessionState
import com.example.ui.components.AiFirebaseNoticeBanner
import com.example.ui.components.AnimatedSoundwaveVisualizer
import com.example.ui.components.LiveStatusBadge
import com.example.ui.components.MembershipBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.SuperChatBadge
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LiveCrimsonContainer
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StudioNavyBorder
import com.example.ui.theme.StudioNavyElevated
import com.example.ui.theme.StudioNavySurface
import com.example.ui.theme.StudioNavyVoid
import com.example.ui.theme.StudioTextMuted
import com.example.ui.theme.StudioTextSecondary

@Composable
fun DashboardScreen(
    session: LiveSessionState,
    recentComments: List<ChatComment>,
    recentStreams: List<SavedStreamEntity>,
    isBengaliVoiceAvailable: Boolean,
    aiNoticeBn: String,
    hasApiKey: Boolean,
    onConnectStream: (String) -> Unit,
    onStartReading: () -> Unit,
    onPauseReading: () -> Unit,
    onResumeReading: () -> Unit,
    onStopReading: () -> Unit,
    onRepeatLast: () -> Unit,
    onSampleTest: () -> Unit,
    onGenerateSummary: () -> Unit,
    onDismissError: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var streamUrlInput by remember { mutableStateOf("") }
    val bannerPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_banner_1798114650724)
    } else null

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Branding Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BD LIVE VOICE READER",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = SpaceGroteskFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "আপনার ইউটিউব লাইভের স্মার্ট সহকারী",
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTextSecondary
                        )
                    }
                    LiveStatusBadge(
                        isLive = session.streamInfo?.isLive == true,
                        isReading = session.isReading && !session.isPaused
                    )
                }
            }

            // Missing Bengali TTS engine notice if device lacks bn voice
            if (!isBengaliVoiceAvailable) {
                item {
                    AiFirebaseNoticeBanner(
                        text = "আপনার ফোনে বাংলা ভয়েস ডেটা ইনস্টল নেই। ডিভাইস সেটিংস থেকে Google TTS বাংলা ভয়েস ডাউনলোড করুন।"
                    )
                }
            }

            // Error Alert
            item {
                AnimatedVisibility(visible = session.errorMessageBn != null) {
                    session.errorMessageBn?.let { errMsg ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = LiveCrimsonContainer,
                            border = BorderStroke(1.dp, LiveCrimson.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = errMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onDismissError,
                                    modifier = Modifier.testTag("dismiss_error_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "ত্রুটি বন্ধ করুন",
                                        tint = LiveCrimson
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Hero Studio Live Connection Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = StudioNavySurface,
                    border = BorderStroke(
                        1.dp,
                        if (session.isReading && !session.isPaused) EmeraldPrimary.copy(alpha = 0.6f)
                        else StudioNavyBorder
                    )
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = R.drawable.img_studio_banner_1798114650724,
                            contentDescription = null,
                            placeholder = bannerPreview,
                            error = bannerPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(24.dp))
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            StudioNavyVoid.copy(alpha = 0.45f),
                                            StudioNavySurface.copy(alpha = 0.90f)
                                        )
                                    )
                                )
                        )

                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LiveTv,
                                        contentDescription = "YouTube Live",
                                        tint = EmeraldBright,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.streamInfo?.title ?: "ইউটিউব লাইভ সংযুক্ত করুন",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = session.streamInfo?.channelTitle ?: session.statusMessageBn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (session.streamInfo != null) EmeraldBright else StudioTextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            AnimatedSoundwaveVisualizer(
                                isActive = session.isSpeaking || (session.isReading && !session.isPaused)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = streamUrlInput,
                                onValueChange = { streamUrlInput = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("stream_url_input"),
                                placeholder = {
                                    Text(
                                        "YouTube লাইভ লিংক বা Video ID দিন",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Link,
                                        contentDescription = null,
                                        tint = EmeraldPrimary
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = EmeraldPrimary,
                                    unfocusedBorderColor = StudioNavyBorder,
                                    focusedContainerColor = StudioNavyVoid.copy(alpha = 0.7f),
                                    unfocusedContainerColor = StudioNavyVoid.copy(alpha = 0.55f)
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onConnectStream(streamUrlInput) },
                                    enabled = !session.isConnecting && streamUrlInput.isNotBlank(),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("connect_stream_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldPrimary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    if (session.isConnecting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Link,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("সংযুক্ত করুন", fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (!hasApiKey) {
                                    OutlinedButton(
                                        onClick = onOpenSettings,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("configure_api_key_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.6f))
                                    ) {
                                        Text("API Key", color = EmeraldBright)
                                    }
                                }
                            }

                            if (recentStreams.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(recentStreams, key = { it.videoId }) { stream ->
                                        AssistChip(
                                            onClick = {
                                                streamUrlInput = stream.videoId
                                                onConnectStream(stream.videoId)
                                            },
                                            label = {
                                                Text(
                                                    text = stream.channelTitle.ifBlank { stream.videoId },
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            },
                                            colors = AssistChipDefaults.assistChipColors(
                                                containerColor = StudioNavyVoid.copy(alpha = 0.65f)
                                            ),
                                            border = BorderStroke(1.dp, StudioNavyBorder)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live Statistics Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCounterCard(
                        modifier = Modifier.weight(1f),
                        value = "${session.receivedCount}",
                        label = "প্রাপ্ত কমেন্ট",
                        accent = MaterialTheme.colorScheme.onSurface
                    )
                    StatCounterCard(
                        modifier = Modifier.weight(1f),
                        value = "${session.readCount}",
                        label = "পড়া হয়েছে",
                        accent = EmeraldBright
                    )
                    StatCounterCard(
                        modifier = Modifier.weight(1f),
                        value = "${session.queueSize}",
                        label = "কিউতে আছে",
                        accent = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            // Transport Controls Card
            item {
                StudioCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "লাইভ রিডার কন্ট্রোল",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldBright
                        )
                        Text(
                            text = session.statusMessageBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioTextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onStartReading,
                            enabled = !session.isReading,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("start_reading_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("START", style = MaterialTheme.typography.labelLarge.copy(fontFamily = SpaceGroteskFont))
                        }

                        FilledTonalButton(
                            onClick = { if (session.isPaused) onResumeReading() else onPauseReading() },
                            enabled = session.isReading || session.isSpeaking,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("pause_reading_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = if (session.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (session.isPaused) "RESUME" else "PAUSE",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = SpaceGroteskFont)
                            )
                        }

                        Button(
                            onClick = onStopReading,
                            enabled = session.isReading || session.isSpeaking,
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("stop_reading_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LiveCrimson,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = "Stop reading")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRepeatLast,
                            enabled = session.lastSpoken != null,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("repeat_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, StudioNavyBorder)
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("আবার শুনুন", maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = onSampleTest,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("sample_test_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f))
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = EmeraldBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("টেস্ট TTS", color = EmeraldBright, maxLines = 1)
                        }
                    }
                }
            }

            // Currently Speaking Card
            item {
                AnimatedVisibility(visible = session.currentSpeaking != null) {
                    session.currentSpeaking?.let { speaking ->
                        StudioCard(
                            borderColor = EmeraldPrimary.copy(alpha = 0.7f),
                            containerColor = EmeraldContainer.copy(alpha = 0.55f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = EmeraldBright
                                )
                                Text(
                                    text = "এখন পড়া হচ্ছে",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldBright
                                )
                                if (speaking.isSuperChat) {
                                    SuperChatBadge(speaking.superChatAmount)
                                } else if (speaking.isMembership) {
                                    MembershipBadge()
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = speaking.authorName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = speaking.translatedMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (speaking.isSampleTranslation) {
                                Spacer(modifier = Modifier.height(10.dp))
                                AiFirebaseNoticeBanner(text = aiNoticeBn)
                            }
                        }
                    }
                }
            }

            // AI Stream Summary Card (with Firebase decline notice)
            item {
                StudioCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "AI কমেন্ট সারসংক্ষেপ",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        FilledTonalButton(
                            onClick = onGenerateSummary,
                            enabled = !session.isGeneratingSummary,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("ai_summary_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (session.isGeneratingSummary) "চলছে..." else "সারসংক্ষেপ")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    AiFirebaseNoticeBanner(text = aiNoticeBn)
                    session.aiSummaryText?.let { summary ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Recent Live Feed Preview
            if (recentComments.isNotEmpty()) {
                item {
                    Text(
                        text = "সাম্প্রতিক কমেন্ট",
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioTextSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(recentComments.take(5), key = { it.id }) { comment ->
                    CompactCommentRow(comment = comment)
                }
            } else {
                item {
                    StudioCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RecordVoiceOver,
                                contentDescription = null,
                                tint = StudioTextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "এখনো কোনো কমেন্ট পড়া হয়নি",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "উপরের YouTube লিংক সংযুক্ত করুন অথবা 'টেস্ট TTS' চাপুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioTextSecondary
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun StatCounterCard(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = StudioNavySurface,
        border = BorderStroke(1.dp, StudioNavyBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = SpaceGroteskFont,
                    fontWeight = FontWeight.Bold
                ),
                color = accent,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = StudioTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactCommentRow(comment: ChatComment) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = StudioNavyElevated.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, StudioNavyBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = comment.authorName,
                    style = MaterialTheme.typography.titleSmall,
                    color = EmeraldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (comment.isSuperChat) SuperChatBadge(comment.superChatAmount)
                if (comment.isMembership) MembershipBadge()
                Text(
                    text = comment.status.labelBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioTextMuted
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = comment.originalMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
