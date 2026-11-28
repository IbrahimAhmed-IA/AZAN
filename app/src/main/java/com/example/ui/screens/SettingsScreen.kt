package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.domain.PrayerType
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldContainer
import com.example.ui.theme.BrassGoldLight
import com.example.ui.theme.CrescentTeal
import com.example.ui.theme.NightBorder
import com.example.ui.theme.NightCanvas
import com.example.ui.theme.NightCard
import com.example.ui.theme.NightCardElevated
import com.example.ui.theme.NightSurface
import com.example.ui.theme.PearlText
import com.example.ui.theme.SoftSlateText
import com.example.ui.theme.SummerAmber
import com.example.ui.theme.WinterSky
import com.example.ui.viewmodel.MuezzinUiState
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    uiState: MuezzinUiState,
    onOpenGovernoratePicker: () -> Unit,
    onSetSummerTime: (Boolean) -> Unit,
    onSetUse24Hour: (Boolean) -> Unit,
    onAdjustPrayerOffset: (PrayerType, Int) -> Unit,
    onResetAllOffsets: () -> Unit,
    onSetHijriOffset: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSetPrePrayerMinutes: (Int) -> Unit,
    onTestAdhan: () -> Unit,
    onTestPreAlert: () -> Unit,
    onStopAudio: () -> Unit,
    onCustomAudioPicked: (Uri) -> Unit,
    onRestoreDefaultAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Zero-permission SAF Audio Picker (Google Play Policy compliant)
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onCustomAudioPicked(uri)
        }
    }

    var notificationsGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsGranted = granted
    }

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
            item {
                SectionHeader(
                    title = "إعدادات مؤذن",
                    subtitle = "تحكم كامل بالتوقيت المصري والصوت وتعديلات الدقائق بدون إنترنت"
                )
            }

            // 1. Strict Manual DST & Clock Format
            item {
                SettingsCard(title = "التوقيت الصيفي والشتوي (يدوي بالكامل)") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.settings.isSummerTime) {
                                    "التوقيت الصيفي مفعل (UTC+3)"
                                } else {
                                    "التوقيت الشتوي مفعل (UTC+2)"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (uiState.settings.isSummerTime) SummerAmber else WinterSky
                            )
                            Text(
                                text = "عند تفعيل الصيفي تُضاف ساعة واحدة فقط على جميع المواقيت. يُحفظ اختيارك محلياً ولا يتأثر بالإنترنت.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftSlateText
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = uiState.settings.isSummerTime,
                            onCheckedChange = onSetSummerTime,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NightCanvas,
                                checkedTrackColor = SummerAmber,
                                uncheckedThumbColor = PearlText,
                                uncheckedTrackColor = NightCardElevated
                            ),
                            modifier = Modifier.testTag("settings_summer_time_switch")
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = NightBorder
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "نظام 24 ساعة",
                                style = MaterialTheme.typography.titleSmall,
                                color = PearlText
                            )
                            Text(
                                text = if (uiState.settings.use24HourFormat) "عرض الساعات بنظام 24 ساعة (16:55)" else "عرض الساعات بنظام 12 ساعة (4:55 م)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftSlateText
                            )
                        }
                        Switch(
                            checked = uiState.settings.use24HourFormat,
                            onCheckedChange = onSetUse24Hour,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NightCanvas,
                                checkedTrackColor = BrassGold
                            ),
                            modifier = Modifier.testTag("settings_24h_switch")
                        )
                    }
                }
            }

            // 2. Egyptian Governorate Selector
            item {
                SettingsCard(title = "المحافظة والإحداثيات الثابتة") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationCity,
                                contentDescription = null,
                                tint = BrassGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${uiState.governorate.nameAr} (${uiState.governorate.regionAr})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PearlText
                                )
                                Text(
                                    text = "خط العرض %.4f • خط الطول %.4f".format(
                                        uiState.governorate.latitude,
                                        uiState.governorate.longitude
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftSlateText
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenGovernoratePicker,
                            border = BorderStroke(1.dp, BrassGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("settings_change_governorate_button")
                        ) {
                            Text("تغيير", color = BrassGoldLight)
                        }
                    }
                }
            }

            // 3. Adhan Audio Studio & Pre-Prayer Alert
            item {
                SettingsCard(title = "صوت الأذان وتنبيه ما قبل الصلاة") {
                    Text(
                        text = "ملف الأذان الحالي:",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftSlateText
                    )
                    Text(
                        text = uiState.settings.customAudioName ?: "الأذان الأساسي المرفق (مدمج بالتطبيق)",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrassGoldLight
                    )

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
                                .testTag("settings_test_adhan_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تجربة الأذان")
                        }

                        Button(
                            onClick = onStopAudio,
                            enabled = uiState.playbackState.isPlaying,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AlertCrimson,
                                contentColor = PearlText,
                                disabledContainerColor = NightCardElevated,
                                disabledContentColor = SoftSlateText
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_stop_adhan_button")
                        ) {
                            Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إيقاف الأذان")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Volume Control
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
                            value = uiState.settings.adhanVolume,
                            onValueChange = onVolumeChange,
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = BrassGoldLight,
                                activeTrackColor = BrassGold,
                                inactiveTrackColor = NightBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_volume_slider")
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${(uiState.settings.adhanVolume * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = PearlText
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Pick Custom Audio / Restore Default
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                            border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_pick_audio_button")
                        ) {
                            Icon(Icons.Filled.AudioFile, contentDescription = null, tint = BrassGoldLight, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("اختيار صوت من الجهاز", color = PearlText, style = MaterialTheme.typography.labelMedium)
                        }

                        if (uiState.settings.customAudioUri != null) {
                            OutlinedButton(
                                onClick = onRestoreDefaultAudio,
                                border = BorderStroke(1.dp, CrescentTeal.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("settings_restore_audio_button")
                            ) {
                                Icon(Icons.Filled.Restore, contentDescription = "استعادة الافتراضي", tint = CrescentTeal)
                            }
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 14.dp),
                        color = NightBorder
                    )

                    // Pre-prayer reminder ("اقترب موعد الصلاة")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تنبيه «اقترب موعد الصلاة»",
                                style = MaterialTheme.typography.titleSmall,
                                color = PearlText
                            )
                            Text(
                                text = "يشغّل الصوت التنبيهي المرفق قبل دخول وقت الصلاة",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftSlateText
                            )
                        }
                        TextButton(onClick = onTestPreAlert) {
                            Text("تجربة", color = BrassGoldLight)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val preOptions = listOf(0 to "إيقاف", 5 to "5 د", 10 to "10 د", 15 to "15 د")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        preOptions.forEach { (mins, label) ->
                            val selected = uiState.settings.prePrayerAlertMinutes == mins
                            FilterChip(
                                selected = selected,
                                onClick = { onSetPrePrayerMinutes(mins) },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrassGoldContainer,
                                    selectedLabelColor = BrassGoldLight,
                                    containerColor = NightSurface,
                                    labelColor = SoftSlateText
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = NightBorder,
                                    selectedBorderColor = BrassGold
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 4. Manual Per-Prayer Minute Adjustments
            item {
                SettingsCard(
                    title = "تعديل يدوي بالدقائق (± دقائق)",
                    trailingAction = {
                        TextButton(
                            onClick = onResetAllOffsets,
                            modifier = Modifier.testTag("settings_reset_offsets_button")
                        ) {
                            Text("إعادة ضبط", color = CrescentTeal)
                        }
                    }
                ) {
                    Text(
                        text = "احتياط سريع لتقديم أو تأخير أي صلاة بدقائق محددة (-30 إلى +30 دقيقة)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftSlateText
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    PrayerType.entries.forEachIndexed { index, type ->
                        val offset = uiState.settings.offsets.offsetFor(type)
                        MinuteOffsetRow(
                            label = type.nameAr,
                            value = offset,
                            onDecrement = { onAdjustPrayerOffset(type, -1) },
                            onIncrement = { onAdjustPrayerOffset(type, +1) },
                            tagPrefix = "offset_${type.id}"
                        )
                        if (index < PrayerType.entries.lastIndex) {
                            HorizontalDivider(color = NightBorder.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            // 5. Hijri Date Sighting Adjustment
            item {
                SettingsCard(title = "ضبط التاريخ الهجري (رؤية الهلال)") {
                    MinuteOffsetRow(
                        label = "تعديل اليوم الهجري (${uiState.hijriDate.formatArabic()})",
                        value = uiState.settings.hijriDayOffset,
                        unitAr = "يوم",
                        onDecrement = { onSetHijriOffset(uiState.settings.hijriDayOffset - 1) },
                        onIncrement = { onSetHijriOffset(uiState.settings.hijriDayOffset + 1) },
                        tagPrefix = "hijri_offset"
                    )
                }
            }

            // 6. Permissions & Background Reliability
            item {
                SettingsCard(title = "صلاحيات الأذان التلقائي في الخلفية") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Notifications, contentDescription = null, tint = BrassGold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("إشعارات الأذان", style = MaterialTheme.typography.titleSmall, color = PearlText)
                                Text(
                                    text = if (notificationsGranted) "مفعلة وجاهزة للتنبيه" else "يلزم تفعيلها لعرض إشعار الأذان",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (notificationsGranted) CrescentTeal else SummerAmber
                                )
                            }
                        }
                        if (!notificationsGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            OutlinedButton(
                                onClick = {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                border = BorderStroke(1.dp, BrassGold),
                                modifier = Modifier.height(44.dp)
                            ) {
                                Text("تفعيل", color = BrassGoldLight)
                            }
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            color = NightBorder
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Alarm, contentDescription = null, tint = BrassGold)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("المنبه الدقيق للصلوات", style = MaterialTheme.typography.titleSmall, color = PearlText)
                                    Text(
                                        text = if (uiState.exactAlarmsAllowed) "يعمل بدقة متناهية عند دخول الوقت" else "فعّل الإذن لضمان دقة الأذان بالثانية",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (uiState.exactAlarmsAllowed) CrescentTeal else SummerAmber
                                    )
                                }
                            }
                            if (!uiState.exactAlarmsAllowed) {
                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        context.startActivity(intent)
                                    },
                                    border = BorderStroke(1.dp, BrassGold),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Text("الإعدادات", color = BrassGoldLight)
                                }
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
private fun SettingsCard(
    title: String,
    trailingAction: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NightCard,
        border = BorderStroke(1.dp, NightBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = BrassGoldLight,
                    fontWeight = FontWeight.Bold
                )
                trailingAction?.invoke()
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun MinuteOffsetRow(
    label: String,
    value: Int,
    unitAr: String = "د",
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    tagPrefix: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = PearlText,
            modifier = Modifier.weight(1f)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onDecrement,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("${tagPrefix}_minus")
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "إنقاص",
                    tint = BrassGoldLight
                )
            }

            val sign = if (value > 0) "+" else ""
            Text(
                text = "$sign$value $unitAr",
                style = MaterialTheme.typography.titleSmall,
                color = if (value == 0) SoftSlateText else CrescentTeal,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(64.dp)
            )

            IconButton(
                onClick = onIncrement,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("${tagPrefix}_plus")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "زيادة",
                    tint = BrassGoldLight
                )
            }
        }
    }
}
