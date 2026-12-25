package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BlockedRuleEntity
import com.example.data.model.BlockedRuleType
import com.example.data.model.OutputLanguage
import com.example.data.model.ReaderSettings
import com.example.ui.components.AiFirebaseNoticeBanner
import com.example.ui.components.StudioCard
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StudioNavyBorder
import com.example.ui.theme.StudioNavyVoid
import com.example.ui.theme.StudioTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceFiltersScreen(
    settings: ReaderSettings,
    blockedRules: List<BlockedRuleEntity>,
    aiNoticeBn: String,
    onSelectLanguage: (OutputLanguage) -> Unit,
    onUpdateSettings: ((ReaderSettings) -> ReaderSettings) -> Unit,
    onTestVoice: () -> Unit,
    onAddBlockedRule: (BlockedRuleType, String) -> Unit,
    onRemoveBlockedRule: (Long) -> Unit
) {
    var blockedWordInput by remember { mutableStateOf("") }
    var blockedUserInput by remember { mutableStateOf("") }

    val blockedWords = blockedRules.filter { it.ruleType == BlockedRuleType.WORD }
    val blockedUsers = blockedRules.filter { it.ruleType == BlockedRuleType.USER }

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
            item {
                Text(
                    text = "ভয়েস ও ফিল্টার সেটিংস",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Output Language & Translation
            item {
                StudioCard {
                    Text(
                        text = "আউটপুট ভাষা",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldBright
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutputLanguage.entries.forEach { lang ->
                            val selected = settings.outputLanguage == lang
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text(lang.labelBn) },
                                modifier = Modifier.testTag("lang_chip_${lang.code}"),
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

                    Spacer(modifier = Modifier.height(10.dp))

                    SettingToggleRow(
                        title = "বাংলায় স্বয়ংক্রিয় অনুবাদ",
                        subtitle = "অন্য ভাষার কমেন্ট অনুবাদ করে পড়ুন",
                        checked = settings.translateToBengali,
                        testTag = "translate_toggle",
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(translateToBengali = enabled) }
                        }
                    )

                    if (settings.translateToBengali) {
                        Spacer(modifier = Modifier.height(8.dp))
                        AiFirebaseNoticeBanner(text = aiNoticeBn)
                    }
                }
            }

            // Voice Tuning Sliders
            item {
                StudioCard {
                    Text(
                        text = "ভয়েস কন্ট্রোল",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldBright
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    SliderRow(
                        label = "কথার গতি (Speed)",
                        valueText = "${"%.2f".format(settings.speechRate)}x",
                        value = settings.speechRate,
                        range = 0.5f..1.8f,
                        onValueChange = { v -> onUpdateSettings { it.copy(speechRate = v) } }
                    )
                    SliderRow(
                        label = "পিচ (Pitch)",
                        valueText = "%.2f".format(settings.pitch),
                        value = settings.pitch,
                        range = 0.6f..1.8f,
                        onValueChange = { v -> onUpdateSettings { it.copy(pitch = v) } }
                    )
                    SliderRow(
                        label = "ভলিউম (Volume)",
                        valueText = "${(settings.volume * 100).toInt()}%",
                        value = settings.volume,
                        range = 0.1f..1.0f,
                        onValueChange = { v -> onUpdateSettings { it.copy(volume = v) } }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onTestVoice,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_voice_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ভয়েস টেস্ট করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Smart Filters
            item {
                StudioCard {
                    Text(
                        text = "স্মার্ট ফিল্টার ও নিয়ম",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldBright
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    SettingToggleRow(
                        title = "লেখকের নাম বলুন",
                        subtitle = "কমেন্ট পড়ার আগে ইউজারের নাম বলবে",
                        checked = settings.readAuthorPrefix,
                        testTag = "author_prefix_toggle",
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(readAuthorPrefix = enabled) }
                        }
                    )
                    SettingToggleRow(
                        title = "ডুপ্লিকেট কমেন্ট বাদ দিন",
                        subtitle = "পরপর একই কমেন্ট এলে এড়িয়ে যাবে",
                        checked = settings.skipDuplicates,
                        testTag = "skip_duplicates_toggle",
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(skipDuplicates = enabled) }
                        }
                    )
                    SettingToggleRow(
                        title = "সুপার চ্যাট পড়ুন",
                        subtitle = "টাকার পরিমাণসহ ঘোষণা করবে",
                        checked = settings.readSuperChats,
                        testTag = "super_chat_toggle",
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(readSuperChats = enabled) }
                        }
                    )
                    SettingToggleRow(
                        title = "শুধু সুপার চ্যাট পড়ুন",
                        subtitle = "সাধারণ কমেন্ট বন্ধ রেখে শুধু সুপার চ্যাট শোনাবে",
                        checked = settings.readSuperChatsOnly,
                        testTag = "super_chat_only_toggle",
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(readSuperChatsOnly = enabled) }
                        }
                    )
                    SettingToggleRow(
                        title = "নতুন মেম্বারশিপ ঘোষণা",
                        subtitle = "চ্যানেলে নতুন মেম্বার যুক্ত হলে জানাবে",
                        checked = settings.readMemberships,
                        testTag = "memberships_toggle",
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(readMemberships = enabled) }
                        }
                    )
                    SettingToggleRow(
                        title = "লাইভ হলে স্বয়ংক্রিয় শুরু",
                        subtitle = "সক্রিয় লাইভ সংযুক্ত হলেই পড়া শুরু করবে",
                        checked = settings.autoStartOnLive,
                        testTag = "auto_start_toggle",
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(autoStartOnLive = enabled) }
                        }
                    )
                }
            }

            // Blocked Words
            item {
                StudioCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Block,
                            contentDescription = null,
                            tint = EmeraldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "ব্লক করা শব্দ",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldBright
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = blockedWordInput,
                            onValueChange = { blockedWordInput = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("blocked_word_input"),
                            placeholder = { Text("স্প্যাম বা নিষিদ্ধ শব্দ লিখুন") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = StudioNavyBorder,
                                focusedContainerColor = StudioNavyVoid.copy(alpha = 0.6f),
                                unfocusedContainerColor = StudioNavyVoid.copy(alpha = 0.45f)
                            )
                        )
                        IconButton(
                            onClick = {
                                if (blockedWordInput.isNotBlank()) {
                                    onAddBlockedRule(BlockedRuleType.WORD, blockedWordInput)
                                    blockedWordInput = ""
                                }
                            },
                            modifier = Modifier.testTag("add_blocked_word_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "শব্দ যোগ করুন", tint = EmeraldBright)
                        }
                    }

                    if (blockedWords.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            blockedWords.forEach { rule ->
                                InputChip(
                                    selected = false,
                                    onClick = { onRemoveBlockedRule(rule.id) },
                                    label = { Text(rule.value) },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "মুছুন",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    border = BorderStroke(1.dp, StudioNavyBorder)
                                )
                            }
                        }
                    }
                }
            }

            // Blocked Users
            item {
                StudioCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonOff,
                            contentDescription = null,
                            tint = EmeraldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "ব্লক করা ইউজার",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldBright
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = blockedUserInput,
                            onValueChange = { blockedUserInput = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("blocked_user_input"),
                            placeholder = { Text("ইউজারের নাম লিখুন") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EmeraldPrimary,
                                unfocusedBorderColor = StudioNavyBorder,
                                focusedContainerColor = StudioNavyVoid.copy(alpha = 0.6f),
                                unfocusedContainerColor = StudioNavyVoid.copy(alpha = 0.45f)
                            )
                        )
                        IconButton(
                            onClick = {
                                if (blockedUserInput.isNotBlank()) {
                                    onAddBlockedRule(BlockedRuleType.USER, blockedUserInput)
                                    blockedUserInput = ""
                                }
                            },
                            modifier = Modifier.testTag("add_blocked_user_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "ইউজার যোগ করুন", tint = EmeraldBright)
                        }
                    }

                    if (blockedUsers.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            blockedUsers.forEach { rule ->
                                InputChip(
                                    selected = false,
                                    onClick = { onRemoveBlockedRule(rule.id) },
                                    label = { Text(rule.value) },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "মুছুন",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    border = BorderStroke(1.dp, StudioNavyBorder)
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

@Composable
private fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = SpaceGroteskFont),
                color = EmeraldBright
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = EmeraldBright,
                activeTrackColor = EmeraldPrimary,
                inactiveTrackColor = StudioNavyBorder
            )
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = StudioTextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = EmeraldPrimary
            )
        )
    }
}
