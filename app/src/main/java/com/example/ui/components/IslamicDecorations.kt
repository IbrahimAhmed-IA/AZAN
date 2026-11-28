package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.service.AudioPlaybackState
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldContainer
import com.example.ui.theme.BrassGoldLight
import com.example.ui.theme.NightBorder
import com.example.ui.theme.NightCanvas
import com.example.ui.theme.NightCard
import com.example.ui.theme.PearlText
import kotlin.math.cos
import kotlin.math.sin

/**
 * Subtle atmospheric Cairo Twilight background with radial nocturnal lantern glow
 * and faint geometric Islamic 8-point star filigree.
 */
fun Modifier.cairoTwilightBackground(): Modifier = this.drawBehind {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0D1629),
                NightCanvas,
                Color(0xFF060A13)
            )
        )
    )
    // Soft warm brass lantern radial halo near the top center
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                BrassGold.copy(alpha = 0.11f),
                BrassGold.copy(alpha = 0.03f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.5f, size.height * 0.08f),
            radius = size.width * 0.75f
        ),
        center = Offset(size.width * 0.5f, size.height * 0.08f),
        radius = size.width * 0.75f
    )

    // Delicate geometric 8-point Islamic star ornament in the top corners
    val starRadius = size.width * 0.24f
    val centers = listOf(
        Offset(size.width * 0.92f, size.height * 0.06f),
        Offset(size.width * 0.08f, size.height * 0.14f)
    )
    centers.forEach { center ->
        val path = Path()
        val points = 16
        for (i in 0 until points) {
            val angle = Math.toRadians((i * 360.0 / points) - 90.0)
            val r = if (i % 2 == 0) starRadius else starRadius * 0.52f
            val px = center.x + (r * cos(angle)).toFloat()
            val py = center.y + (r * sin(angle)).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        drawPath(
            path = path,
            color = BrassGold.copy(alpha = 0.05f),
            style = Stroke(width = 1.2.dp.toPx())
        )
    }
}

/**
 * Elegant curved countdown progress arc for the next prayer hero card.
 */
@Composable
fun PrayerProgressArc(
    progress: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = 6.dp.toPx()
            val inset = strokePx / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            // Track
            drawArc(
                color = NightBorder.copy(alpha = 0.65f),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Active gilded sweep
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        BrassGold,
                        BrassGoldLight,
                        BrassGold
                    )
                ),
                startAngle = 140f,
                sweepAngle = 260f * progress.coerceIn(0.02f, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        content()
    }
}

/**
 * Persistent animated banner displayed whenever Adhan or Pre-Prayer Alert is actively playing,
 * giving immediate one-tap access to "إيقاف الأذان" from any screen.
 */
@Composable
fun ActiveAdhanBanner(
    playbackState: AudioPlaybackState,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "adhanPulse")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    AnimatedVisibility(
        visible = playbackState.isPlaying,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(18.dp),
            color = BrassGoldContainer,
            border = BorderStroke(1.2.dp, BrassGold.copy(alpha = pulseAlpha)),
            tonalElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(BrassGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = "صوت الأذان يعمل الآن",
                            tint = BrassGoldLight,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = playbackState.labelAr.ifBlank { "جاري تشغيل الأذان الآن" },
                            style = MaterialTheme.typography.titleSmall,
                            color = BrassGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "صوت الأذان نشط الآن",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PearlText.copy(alpha = 0.8f)
                        )
                    }
                }

                Button(
                    onClick = onStop,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlertCrimson,
                        contentColor = PearlText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("banner_stop_adhan_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "إيقاف",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = BrassGoldLight
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
