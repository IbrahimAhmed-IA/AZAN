package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.EgyptianPrayerCalculator
import com.example.domain.PrayerTimeEntry
import com.example.domain.PrayerType
import com.example.ui.components.PrayerProgressArc
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldContainer
import com.example.ui.theme.BrassGoldLight
import com.example.ui.theme.CrescentTeal
import com.example.ui.theme.CrescentTealContainer
import com.example.ui.theme.NightBorder
import com.example.ui.theme.NightCanvas
import com.example.ui.theme.NightCard
import com.example.ui.theme.NightCardElevated
import com.example.ui.theme.NightSurface
import com.example.ui.theme.PearlText
import com.example.ui.theme.SoftSlateText
import com.example.ui.theme.SummerAmber
import com.example.ui.theme.SummerAmberContainer
import com.example.ui.theme.WinterSky
import com.example.ui.theme.WinterSkyContainer
import com.example.ui.viewmodel.MuezzinUiState
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    uiState: MuezzinUiState,
    onOpenGovernoratePicker: () -> Unit,
    onSetSummerTime: (Boolean) -> Unit,
    onTogglePrayerAdhan: (PrayerType) -> Unit,
    onTestAdhan: () -> Unit,
    onTestPreAlert: () -> Unit,
    onStopAudio: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header") {
                HomeTopHeader(
                    governorateName = uiState.governorate.nameAr,
                    onOpenGovernoratePicker = onOpenGovernoratePicker
                )
            }

            item(key = "dst_control") {
                ManualDstControlCard(
                    isSummerTime = uiState.settings.isSummerTime,
                    onSetSummerTime = onSetSummerTime
                )
            }

            item(key = "hero_countdown") {
                HeroCountdownCard(uiState = uiState)
            }

            item(key = "prayer_schedule") {
                PrayerScheduleSection(
                    uiState = uiState,
                    onTogglePrayerAdhan = onTogglePrayerAdhan
                )
            }

            item(key = "quick_audio") {
                QuickAudioControlCard(
                    isPlaying = uiState.playbackState.isPlaying,
                    volume = uiState.settings.adhanVolume,
                    audioTitle = uiState.settings.customAudioName ?: "الأذان الأساسي المرفق",
                    onTestAdhan = onTestAdhan,
                    onTestPreAlert = onTestPreAlert,
                    onStopAudio = onStopAudio,
                    onVolumeChange = onVolumeChange
                )
            }

            item(key = "night_and_method") {
                NightTimesAndMethodCard(uiState = uiState)
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun HomeTopHeader(
    governorateName: String,
    onOpenGovernoratePicker: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "مؤذن",
                    style = MaterialTheme.typography.headlineLarge,
                    fontFamily = AmiriFontFamily,
                    color = BrassGoldLight
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CrescentTealContainer,
                    border = BorderStroke(1.dp, CrescentTeal.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WifiOff,
                            contentDescription = "يعمل بدون إنترنت",
                            tint = CrescentTeal,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "أوفلاين 100%",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrescentTeal
                        )
                    }
                }
            }
            Text(
                text = "الهيئة المصرية العامة للمساحة",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftSlateText
            )
        }

        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenGovernoratePicker)
                .testTag("governorate_picker_button"),
            shape = RoundedCornerShape(14.dp),
            color = NightCardElevated,
            border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "اختيار المحافظة",
                    tint = BrassGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = governorateName,
                    style = MaterialTheme.typography.labelLarge,
                    color = PearlText
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = BrassGoldLight,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ManualDstControlCard(
    isSummerTime: Boolean,
    onSetSummerTime: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NightCard,
        border = BorderStroke(1.dp, NightBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DstModePill(
                    title = "التوقيت الشتوي",
                    badge = "UTC+2",
                    icon = Icons.Filled.AcUnit,
                    selected = !isSummerTime,
                    activeColor = WinterSky,
                    activeBg = WinterSkyContainer,
                    onClick = { onSetSummerTime(false) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("winter_time_toggle")
                )
                DstModePill(
                    title = "التوقيت الصيفي",
                    badge = "UTC+3 (+1 س)",
                    icon = Icons.Filled.WbSunny,
                    selected = isSummerTime,
                    activeColor = SummerAmber,
                    activeBg = SummerAmberContainer,
                    onClick = { onSetSummerTime(true) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("summer_time_toggle")
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "تحكم يدوي صارم ومستقل تماماً عن التوقيت التلقائي للنظام أو الإنترنت",
                style = MaterialTheme.typography.labelSmall,
                color = SoftSlateText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DstModePill(
    title: String,
    badge: String,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    activeBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) activeBg else NightSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) activeColor else NightBorder.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) activeColor else SoftSlateText,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) PearlText else SoftSlateText
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) activeColor else SoftSlateText.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCountdownCard(uiState: MuezzinUiState) {
    val nextPrayer = uiState.nextPrayer
    val nextTimeText = nextPrayer?.let {
        EgyptianPrayerCalculator.formatTime(it.hour24, it.minute, uiState.settings.use24HourFormat)
    } ?: "--:--"

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF17243D),
                        Color(0xFF10192D),
                        Color(0xFF161F33)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Current Live Egypt Clock & Dates
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = uiState.hijriDate.formatArabic(),
                        style = MaterialTheme.typography.titleSmall,
                        color = BrassGoldLight
                    )
                    Text(
                        text = uiState.gregorianDateAr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftSlateText
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = uiState.clockTimeFormatted,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = PearlText,
                                modifier = Modifier.testTag("live_clock_text")
                            )
                        }
                        if (uiState.clockPeriodAr.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = uiState.clockPeriodAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassGold
                            )
                        }
                    }
                    Text(
                        text = if (uiState.settings.isSummerTime) "توقيت مصر الصيفي" else "توقيت مصر الشتوي",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (uiState.settings.isSummerTime) SummerAmber else WinterSky
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Arc Countdown Centerpiece
            PrayerProgressArc(
                progress = uiState.progressBetweenPrayers,
                modifier = Modifier.size(214.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = if (uiState.isNextPrayerTomorrow) "الصلاة القادمة (غداً)" else "الصلاة القادمة",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftSlateText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = nextPrayer?.type?.nameAr ?: "الفجر",
                        style = MaterialTheme.typography.headlineLarge,
                        fontFamily = AmiriFontFamily,
                        fontSize = 32.sp,
                        color = BrassGoldLight,
                        modifier = Modifier.testTag("next_prayer_name")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = uiState.countdownFormatted,
                            style = MaterialTheme.typography.displayMedium,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = PearlText,
                            modifier = Modifier.testTag("countdown_timer_text")
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BrassGoldContainer,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "الموعد: $nextTimeText",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrassGoldLight,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerScheduleSection(
    uiState: MuezzinUiState,
    onTogglePrayerAdhan: (PrayerType) -> Unit
) {
    val schedule = uiState.todaySchedule ?: return
    val nextType = if (!uiState.isNextPrayerTomorrow) uiState.nextPrayer?.type else null

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "مواقيت الصلاة اليوم",
                style = MaterialTheme.typography.titleLarge,
                color = PearlText
            )
            Text(
                text = "المذهب الشافعي للعصر",
                style = MaterialTheme.typography.labelMedium,
                color = SoftSlateText
            )
        }

        schedule.prayers.forEach { entry ->
            val isNext = entry.type == nextType
            val adhanEnabled = uiState.settings.enabledAdhanPrayers.contains(entry.type)
            val offsetMinutes = uiState.settings.offsets.offsetFor(entry.type)
            PrayerRowCard(
                entry = entry,
                isNext = isNext,
                adhanEnabled = adhanEnabled,
                offsetMinutes = offsetMinutes,
                use24Hour = uiState.settings.use24HourFormat,
                onToggleAdhan = { onTogglePrayerAdhan(entry.type) }
            )
        }
    }
}

@Composable
private fun PrayerRowCard(
    entry: PrayerTimeEntry,
    isNext: Boolean,
    adhanEnabled: Boolean,
    offsetMinutes: Int,
    use24Hour: Boolean,
    onToggleAdhan: () -> Unit
) {
    val formattedTime = EgyptianPrayerCalculator.formatTime(entry.hour24, entry.minute, use24Hour)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isNext) BrassGoldContainer else NightCard,
        border = BorderStroke(
            width = if (isNext) 1.5.dp else 1.dp,
            color = if (isNext) BrassGold else NightBorder.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_row_${entry.type.id}")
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
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isNext) BrassGold.copy(alpha = 0.2f)
                            else NightCardElevated
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = prayerIcon(entry.type),
                        contentDescription = entry.type.nameAr,
                        tint = if (isNext) BrassGoldLight else SoftSlateText,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = entry.type.nameAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (isNext) BrassGoldLight else PearlText
                        )
                        if (isNext) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BrassGold
                            ) {
                                Text(
                                    text = "القادمة",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NightCanvas,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (offsetMinutes != 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            val sign = if (offsetMinutes > 0) "+" else ""
                            Text(
                                text = "(${sign}${offsetMinutes} د)",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrescentTeal
                            )
                        }
                    }
                    if (!entry.type.isObligatoryPrayer) {
                        Text(
                            text = "شروق الشمس (بدون أذان)",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftSlateText
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isNext) BrassGoldLight else PearlText
                )

                Spacer(modifier = Modifier.width(8.dp))

                if (entry.type.isObligatoryPrayer) {
                    IconButton(
                        onClick = onToggleAdhan,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("toggle_adhan_${entry.type.id}")
                    ) {
                        Icon(
                            imageVector = if (adhanEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                            contentDescription = if (adhanEnabled) "الأذان مفعل لصلاة ${entry.type.nameAr}" else "الأذان صامت لصلاة ${entry.type.nameAr}",
                            tint = if (adhanEnabled) BrassGold else SoftSlateText.copy(alpha = 0.45f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(44.dp))
                }
            }
        }
    }
}

@Composable
private fun QuickAudioControlCard(
    isPlaying: Boolean,
    volume: Float,
    audioTitle: String,
    onTestAdhan: () -> Unit,
    onTestPreAlert: () -> Unit,
    onStopAudio: () -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NightCard,
        border = BorderStroke(1.dp, NightBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "التحكم في صوت الأذان",
                        style = MaterialTheme.typography.titleMedium,
                        color = PearlText
                    )
                    Text(
                        text = audioTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftSlateText
                    )
                }
                Text(
                    text = "${(volume * 100).roundToInt()}%",
                    style = MaterialTheme.typography.titleSmall,
                    color = BrassGoldLight
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTestAdhan,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = NightCanvas
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_test_adhan_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تجربة الأذان", style = MaterialTheme.typography.labelLarge)
                }

                if (isPlaying) {
                    Button(
                        onClick = onStopAudio,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlertCrimson,
                            contentColor = PearlText
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_stop_adhan_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إيقاف الأذان", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    OutlinedButton(
                        onClick = onTestPreAlert,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrassGoldLight),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_test_pre_alert_button")
                    ) {
                        Text("تجربة التنبيه", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.VolumeUp,
                    contentDescription = "مستوى الصوت",
                    tint = BrassGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = BrassGoldLight,
                        activeTrackColor = BrassGold,
                        inactiveTrackColor = NightBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_volume_slider")
                )
            }
        }
    }
}

@Composable
private fun NightTimesAndMethodCard(uiState: MuezzinUiState) {
    val schedule = uiState.todaySchedule ?: return
    val midnightText = EgyptianPrayerCalculator.formatTime(
        schedule.midnightHour,
        schedule.midnightMinute,
        uiState.settings.use24HourFormat
    )
    val lastThirdText = EgyptianPrayerCalculator.formatTime(
        schedule.lastThirdHour,
        schedule.lastThirdMinute,
        uiState.settings.use24HourFormat
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NightSurface,
        border = BorderStroke(1.dp, NightBorder.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NightCard)
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "منتصف الليل الشرعي",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftSlateText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = midnightText,
                        style = MaterialTheme.typography.titleMedium,
                        color = BrassGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NightCard)
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "الثلث الأخير (قيام الليل)",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftSlateText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = lastThirdText,
                        style = MaterialTheme.typography.titleMedium,
                        color = CrescentTeal,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "الحساب الفلكي المحلي: الهيئة المصرية العامة للمساحة • الفجر 19.5° • العشاء 17.5° • العصر الشافعي",
                style = MaterialTheme.typography.labelSmall,
                color = SoftSlateText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun prayerIcon(type: PrayerType): ImageVector = when (type) {
    PrayerType.FAJR -> Icons.Filled.WbTwilight
    PrayerType.SUNRISE -> Icons.Filled.Brightness6
    PrayerType.DHUHR -> Icons.Filled.WbSunny
    PrayerType.ASR -> Icons.Filled.Brightness5
    PrayerType.MAGHRIB -> Icons.Filled.NightsStay
    PrayerType.ISHA -> Icons.Filled.Bedtime
}
