package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.DailyPrayerSchedule
import com.example.domain.EgyptianPrayerCalculator
import com.example.domain.HijriDateCalculator
import com.example.domain.PrayerType
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldContainer
import com.example.ui.theme.BrassGoldLight
import com.example.ui.theme.NightBorder
import com.example.ui.theme.NightCard
import com.example.ui.theme.NightCardElevated
import com.example.ui.theme.NightSurface
import com.example.ui.theme.PearlText
import com.example.ui.theme.SoftSlateText
import com.example.ui.viewmodel.MuezzinUiState
import java.util.Calendar

@Composable
fun CalendarScreen(
    uiState: MuezzinUiState,
    calculateSchedule: (year: Int, month: Int, day: Int) -> DailyPrayerSchedule,
    modifier: Modifier = Modifier
) {
    val todayYear = uiState.todaySchedule?.year ?: 2026
    val todayMonth = uiState.todaySchedule?.month ?: 11
    val todayDay = uiState.todaySchedule?.day ?: 28

    var selectedYear by remember(todayYear) { mutableIntStateOf(todayYear) }
    var selectedMonth by remember(todayMonth) { mutableIntStateOf(todayMonth) }

    val daysInMonth = remember(selectedYear, selectedMonth) {
        Calendar.getInstance(EgyptianPrayerCalculator.fixedEgyptTimeZone(uiState.settings.isSummerTime)).apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val monthSchedules = remember(
        selectedYear,
        selectedMonth,
        uiState.governorate.id,
        uiState.settings.isSummerTime,
        uiState.settings.offsets
    ) {
        (1..daysInMonth).map { day -> calculateSchedule(selectedYear, selectedMonth, day) }
    }

    val firstDayHijri = remember(selectedYear, selectedMonth, uiState.settings.hijriDayOffset) {
        HijriDateCalculator.gregorianToHijri(selectedYear, selectedMonth, 1, uiState.settings.hijriDayOffset)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            SectionHeader(
                title = "الإمساكية والتقويم الشهري",
                subtitle = "${uiState.governorate.nameAr} • ${if (uiState.settings.isSummerTime) "التوقيت الصيفي UTC+3" else "التوقيت الشتوي UTC+2"}"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Month navigation bar
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NightCard,
                border = BorderStroke(1.dp, NightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            if (selectedMonth == 1) {
                                selectedMonth = 12
                                selectedYear -= 1
                            } else {
                                selectedMonth -= 1
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("calendar_prev_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "الشهر السابق",
                            tint = BrassGoldLight
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${HijriDateCalculator.gregorianMonthName(selectedMonth)} $selectedYear",
                            style = MaterialTheme.typography.titleMedium,
                            color = PearlText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${firstDayHijri.monthNameAr} ${firstDayHijri.year} هـ",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassGold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (selectedYear != todayYear || selectedMonth != todayMonth) {
                            TextButton(
                                onClick = {
                                    selectedYear = todayYear
                                    selectedMonth = todayMonth
                                }
                            ) {
                                Text("اليوم", color = BrassGoldLight)
                            }
                        }
                        IconButton(
                            onClick = {
                                if (selectedMonth == 12) {
                                    selectedMonth = 1
                                    selectedYear += 1
                                } else {
                                    selectedMonth += 1
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("calendar_next_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "الشهر التالي",
                                tint = BrassGoldLight
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sticky table header
            Surface(
                shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                color = NightCardElevated,
                border = BorderStroke(1.dp, NightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderCell("اليوم", Modifier.weight(0.75f))
                    HeaderCell("الفجر", Modifier.weight(1f))
                    HeaderCell("الظهر", Modifier.weight(1f))
                    HeaderCell("العصر", Modifier.weight(1f))
                    HeaderCell("المغرب", Modifier.weight(1f))
                    HeaderCell("العشاء", Modifier.weight(1f))
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NightSurface),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(monthSchedules, key = { "${it.year}-${it.month}-${it.day}" }) { sched ->
                    val isToday = sched.year == todayYear && sched.month == todayMonth && sched.day == todayDay
                    val use24 = uiState.settings.use24HourFormat
                    Surface(
                        color = if (isToday) BrassGoldContainer else NightSurface,
                        border = if (isToday) BorderStroke(1.dp, BrassGold) else BorderStroke(0.5.dp, NightBorder.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${sched.day}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isToday) BrassGoldLight else BrassGold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(0.75f)
                            )
                            TimeCell(sched.entryFor(PrayerType.FAJR), use24, isToday, Modifier.weight(1f))
                            TimeCell(sched.entryFor(PrayerType.DHUHR), use24, isToday, Modifier.weight(1f))
                            TimeCell(sched.entryFor(PrayerType.ASR), use24, isToday, Modifier.weight(1f))
                            TimeCell(sched.entryFor(PrayerType.MAGHRIB), use24, isToday, Modifier.weight(1f))
                            TimeCell(sched.entryFor(PrayerType.ISHA), use24, isToday, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderCell(text: String, modifier: Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = BrassGoldLight,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Composable
private fun TimeCell(
    entry: com.example.domain.PrayerTimeEntry,
    use24Hour: Boolean,
    isToday: Boolean,
    modifier: Modifier
) {
    val compact = if (use24Hour) {
        "%02d:%02d".format(entry.hour24, entry.minute)
    } else {
        val h12 = when {
            entry.hour24 == 0 -> 12
            entry.hour24 > 12 -> entry.hour24 - 12
            else -> entry.hour24
        }
        "%d:%02d".format(h12, entry.minute)
    }
    Text(
        text = compact,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
        color = if (isToday) PearlText else SoftSlateText,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}
