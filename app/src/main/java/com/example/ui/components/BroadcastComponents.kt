package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardMembership
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MembershipContainer
import com.example.ui.theme.MembershipTeal
import com.example.ui.theme.SpaceGroteskFont
import com.example.ui.theme.StudioNavyBorder
import com.example.ui.theme.StudioNavySurface
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.theme.SuperChatContainer
import com.example.ui.theme.SuperChatGold
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun StudioCard(
    modifier: Modifier = Modifier,
    borderColor: Color = StudioNavyBorder,
    containerColor: Color = StudioNavySurface,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun LiveStatusBadge(
    isLive: Boolean,
    isReading: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isReading -> MaterialTheme.colorScheme.primaryContainer
        isLive -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val fgColor = when {
        isReading -> EmeraldBright
        isLive -> LiveCrimson
        else -> StudioTextSecondary
    }
    val label = when {
        isReading -> "ON AIR"
        isLive -> "LIVE"
        else -> "OFFLINE"
    }

    val pulse = rememberInfiniteTransition(label = "live_pulse")
    val alpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(fgColor.copy(alpha = if (isLive || isReading) alpha else 0.7f))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = SpaceGroteskFont,
                fontWeight = FontWeight.Bold
            ),
            color = fgColor
        )
    }
}

@Composable
fun AnimatedSoundwaveVisualizer(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 18
) {
    val transition = rememberInfiniteTransition(label = "soundwave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val activeColor = EmeraldBright
    val accentColor = SuperChatGold
    val idleColor = StudioNavyBorder

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
    ) {
        val gap = 6.dp.toPx()
        val totalGap = gap * (barCount - 1)
        val barWidth = ((size.width - totalGap) / barCount).coerceAtLeast(3f)
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val fraction = if (isActive) {
                val wave = sin(phase + i * 0.65f) * 0.5f + 0.5f
                val secondary = sin(phase * 1.4f - i * 0.42f) * 0.5f + 0.5f
                (0.20f + 0.78f * (wave * 0.6f + secondary * 0.4f))
            } else {
                0.16f + 0.08f * sin(i * 0.8f).let { kotlin.math.abs(it) }
            }
            val barHeight = (size.height * fraction).coerceAtLeast(4.dp.toPx())
            val x = i * (barWidth + gap)
            val y = centerY - barHeight / 2f

            val brush = if (isActive) {
                Brush.verticalGradient(
                    colors = listOf(
                        if (i % 5 == 0) accentColor else activeColor,
                        EmeraldPrimary.copy(alpha = 0.7f)
                    )
                )
            } else {
                Brush.verticalGradient(listOf(idleColor, idleColor.copy(alpha = 0.5f)))
            }

            drawRoundRect(
                brush = brush,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun AiFirebaseNoticeBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SuperChatContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, SuperChatGold.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = SuperChatGold,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = SuperChatGold.copy(alpha = 0.95f)
            )
        }
    }
}

@Composable
fun SuperChatBadge(amount: String?) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SuperChatContainer)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Stars,
            contentDescription = null,
            tint = SuperChatGold,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = amount?.takeIf { it.isNotBlank() }?.let { "Super Chat $it" } ?: "Super Chat",
            style = MaterialTheme.typography.labelSmall,
            color = SuperChatGold
        )
    }
}

@Composable
fun MembershipBadge() {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MembershipContainer)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.CardMembership,
            contentDescription = null,
            tint = MembershipTeal,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "Member",
            style = MaterialTheme.typography.labelSmall,
            color = MembershipTeal
        )
    }
}
