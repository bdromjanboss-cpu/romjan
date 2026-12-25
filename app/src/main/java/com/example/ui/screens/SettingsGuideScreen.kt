package com.example.ui.screens

import android.content.Intent
import android.os.Build
import android.provider.Settings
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.ReaderSettings
import com.example.ui.components.AiFirebaseNoticeBanner
import com.example.ui.components.StudioCard
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StudioNavyBorder
import com.example.ui.theme.StudioNavyVoid
import com.example.ui.theme.StudioTextSecondary

@Composable
fun SettingsGuideScreen(
    settings: ReaderSettings,
    hasConfiguredBuildKey: Boolean,
    hasNotificationPermission: Boolean,
    aiNoticeBn: String,
    onUpdateSettings: ((ReaderSettings) -> ReaderSettings) -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val context = LocalContext.current
    var apiKeyDraft by remember(settings.customYouTubeApiKey) {
        mutableStateOf(settings.customYouTubeApiKey)
    }
    var showKey by remember { mutableStateOf(false) }
    var savedBanner by remember { mutableStateOf(false) }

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
                    text = "সেটিংস ও সেটআপ গাইড",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // YouTube Data API v3 Key Configuration
            item {
                StudioCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = EmeraldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "YouTube Data API v3 Key",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldBright
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (hasConfiguredBuildKey) {
                            "AI Studio Secrets প্যানেল থেকে YOUTUBE_API_KEY যুক্ত আছে। চাইলে এখানে বিকল্প কী দিতে পারেন।"
                        } else {
                            "রিয়েল-টাইম ইউটিউব লাইভ চ্যাট পড়তে আপনার YouTube Data API v3 Key দিন (অথবা AI Studio Secrets প্যানেলে YOUTUBE_API_KEY সেট করুন)।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioTextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = {
                            apiKeyDraft = it
                            savedBanner = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("youtube_api_key_input"),
                        placeholder = { Text("AIza...") },
                        singleLine = true,
                        visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showKey = !showKey }) {
                                Icon(
                                    imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "API Key দেখুন বা লুকান"
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = StudioNavyBorder,
                            focusedContainerColor = StudioNavyVoid.copy(alpha = 0.6f),
                            unfocusedContainerColor = StudioNavyVoid.copy(alpha = 0.45f)
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = {
                                onUpdateSettings { it.copy(customYouTubeApiKey = apiKeyDraft.trim()) }
                                savedBanner = true
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("save_api_key_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text("সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
                        }
                        if (savedBanner) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text("সংরক্ষিত!", color = EmeraldBright, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // Permissions & Background Operation
            item {
                StudioCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = EmeraldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "ব্যাকগ্রাউন্ড ও নোটিফিকেশন",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldBright
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = "নোটিফিকেশন অনুমতি",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = if (hasNotificationPermission) "অনুমোদিত আছে" else "ফোন লক থাকলে কন্ট্রোল দেখাতে প্রয়োজন",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (hasNotificationPermission) EmeraldBright else StudioTextSecondary
                                )
                            }
                            if (!hasNotificationPermission) {
                                OutlinedButton(
                                    onClick = onRequestNotificationPermission,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("request_notification_button"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("চালু করুন")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("battery_settings_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ব্যাটারি অপ্টিমাইজেশন সেটিংস খুলুন")
                    }
                }
            }

            // Firebase / AI Translation Status
            item {
                StudioCard {
                    Text(
                        text = "AI অনুবাদ স্ট্যাটাস",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldBright
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    AiFirebaseNoticeBanner(text = aiNoticeBn)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "AI Studio-তে তৈরি Android অ্যাপে Gemini স্বয়ংক্রিয় অনুবাদ ও সারসংক্ষেপ চালাতে Firebase AI Logic সক্রিয় করা প্রয়োজন। তবে মূল ভাষায় Android Text-to-Speech (বাংলা, ইংরেজি ও হিন্দি) সরাসরি কাজ করে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioTextSecondary
                    )
                }
            }

            // Help Guide
            item {
                StudioCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = null,
                            tint = EmeraldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "ব্যবহার নির্দেশিকা",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldBright
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val steps = listOf(
                        "১. Google Cloud Console থেকে YouTube Data API v3 চালু করে একটি API Key তৈরি করুন।",
                        "২. উপরের ঘরে API Key সংরক্ষণ করুন অথবা AI Studio Secrets প্যানেলে YOUTUBE_API_KEY দিন।",
                        "৩. ড্যাশবোর্ডে গিয়ে আপনার সক্রিয় ইউটিউব লাইভ লিংক পেস্ট করে 'সংযুক্ত করুন' চাপুন।",
                        "৪. 'START' চাপলে ব্যাকগ্রাউন্ড Foreground Service চালু হবে এবং নোটিফিকেশন বার থেকেই Pause/Stop করা যাবে।",
                        "৫. বাংলা ভয়েস পরিষ্কার শুনতে ফোনের Text-to-Speech সেটিংসে 'Bengali (Bangladesh)' ভয়েস ডাউনলোড রাখুন।"
                    )
                    steps.forEach { step ->
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "BD Live Voice Reader • v1.0",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = SpaceGroteskFont),
                    color = StudioTextSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                )
            }
        }
    }
}
