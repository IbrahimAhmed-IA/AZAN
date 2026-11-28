package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AdhkarData
import com.example.domain.DhikrCategory
import com.example.ui.components.SectionHeader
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
import com.example.ui.viewmodel.MuezzinUiState
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class SpiritualTab(val labelAr: String) {
    QIBLA("بوصلة القبلة"),
    TASBIH("المسبحة"),
    ADHKAR("الأذكار")
}

@Composable
fun QiblaAndAdhkarScreen(
    uiState: MuezzinUiState,
    onIncrementTasbih: () -> Unit,
    onSelectTasbihPreset: (Int) -> Unit,
    onResetTasbih: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(SpiritualTab.QIBLA) }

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
                title = "القبلة والأذكار",
                subtitle = "أدوات روحانية تعمل بالكامل بدون إنترنت لمحافظة ${uiState.governorate.nameAr}"
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpiritualTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { activeTab = tab }
                            .testTag("spiritual_tab_${tab.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) BrassGold else NightCard,
                        border = BorderStroke(1.dp, if (selected) BrassGold else NightBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tab.labelAr,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) NightCanvas else PearlText
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (activeTab) {
                SpiritualTab.QIBLA -> QiblaCompassPane(uiState = uiState)
                SpiritualTab.TASBIH -> TasbihPane(
                    uiState = uiState,
                    onIncrement = onIncrementTasbih,
                    onSelectPreset = onSelectTasbihPreset,
                    onReset = onResetTasbih
                )
                SpiritualTab.ADHKAR -> AdhkarPane()
            }
        }
    }
}

@Composable
private fun QiblaCompassPane(uiState: MuezzinUiState) {
    val context = LocalContext.current
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var hasCompassSensor by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        hasCompassSensor = rotationSensor != null || (accelSensor != null && magnetSensor != null)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        azimuthDeg = deg
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            azimuthDeg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelSensor != null && magnetSensor != null) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val qiblaBearing = uiState.qiblaBearingDeg.toFloat()
    val needleAngle = if (hasCompassSensor) (qiblaBearing - azimuthDeg + 360f) % 360f else qiblaBearing
    val animatedNeedle by animateFloatAsState(
        targetValue = needleAngle,
        animationSpec = spring(stiffness = 220f),
        label = "qiblaNeedle"
    )
    val deltaFromFacing = minOf(abs(needleAngle), 360f - abs(needleAngle))
    val isAligned = hasCompassSensor && deltaFromFacing <= 6f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = NightCard,
                border = BorderStroke(
                    width = if (isAligned) 2.dp else 1.dp,
                    color = if (isAligned) CrescentTeal else NightBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isAligned) "أنت متجه نحو القبلة الشريفة" else "اتجاه القبلة من ${uiState.governorate.nameAr}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isAligned) CrescentTeal else BrassGoldLight
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "زاوية القبلة: ${qiblaBearing.roundToInt()}° (جنوب شرق)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftSlateText
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Box(
                        modifier = Modifier.size(230.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val radius = size.minDimension / 2f - 10.dp.toPx()
                            val center = Offset(size.width / 2f, size.height / 2f)

                            // Outer compass ring
                            drawCircle(
                                color = NightSurface,
                                radius = radius,
                                center = center
                            )
                            drawCircle(
                                color = if (isAligned) CrescentTeal else BrassGold.copy(alpha = 0.5f),
                                radius = radius,
                                center = center,
                                style = Stroke(width = 3.dp.toPx())
                            )

                            // Degree ticks
                            for (deg in 0 until 360 step 15) {
                                rotate(degrees = deg.toFloat(), pivot = center) {
                                    val isMajor = deg % 90 == 0
                                    val tickLen = if (isMajor) 14.dp.toPx() else 7.dp.toPx()
                                    drawLine(
                                        color = if (isMajor) BrassGold else NightBorder,
                                        start = Offset(center.x, center.y - radius + 4.dp.toPx()),
                                        end = Offset(center.x, center.y - radius + 4.dp.toPx() + tickLen),
                                        strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.2.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                }
                            }

                            // Rotating Qibla Pointer
                            rotate(degrees = animatedNeedle, pivot = center) {
                                val pointer = Path().apply {
                                    moveTo(center.x, center.y - radius + 22.dp.toPx())
                                    lineTo(center.x - 14.dp.toPx(), center.y + 10.dp.toPx())
                                    lineTo(center.x, center.y - 4.dp.toPx())
                                    lineTo(center.x + 14.dp.toPx(), center.y + 10.dp.toPx())
                                    close()
                                }
                                drawPath(
                                    path = pointer,
                                    color = if (isAligned) CrescentTeal else BrassGold
                                )
                            }

                            // Center hub
                            drawCircle(
                                color = NightCanvas,
                                radius = 10.dp.toPx(),
                                center = center
                            )
                            drawCircle(
                                color = BrassGoldLight,
                                radius = 5.dp.toPx(),
                                center = center
                            )
                        }

                        // Cardinal markers
                        Text(
                            text = "ش",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrassGoldLight,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 24.dp)
                        )
                        Text(
                            text = "ج",
                            style = MaterialTheme.typography.labelMedium,
                            color = SoftSlateText,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NightSurface,
                        border = BorderStroke(1.dp, NightBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Explore,
                                contentDescription = null,
                                tint = BrassGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (hasCompassSensor) {
                                    "حرّك الهاتف أفقياً بشكل رقم 8 لمعايرة البوصلة بدقة"
                                } else {
                                    "مستشعر البوصلة غير متوفر على هذا الجهاز؛ اتجاه الكعبة ثابت بزاوية ${qiblaBearing.roundToInt()}° من الشمال"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftSlateText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TasbihPane(
    uiState: MuezzinUiState,
    onIncrement: () -> Unit,
    onSelectPreset: (Int) -> Unit,
    onReset: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val presetIdx = uiState.settings.tasbihPresetIndex.coerceIn(0, AdhkarData.tasbihPresets.lastIndex)
    val preset = AdhkarData.tasbihPresets[presetIdx]
    val count = uiState.settings.tasbihCurrentCount
    val progress = (count.toFloat() / preset.targetCount.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(AdhkarData.tasbihPresets) { index, item ->
                    FilterChip(
                        selected = index == presetIdx,
                        onClick = { onSelectPreset(index) },
                        label = {
                            Text(
                                text = "${item.titleAr} (${item.targetCount})",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrassGoldContainer,
                            selectedLabelColor = BrassGoldLight,
                            containerColor = NightCard,
                            labelColor = SoftSlateText
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = index == presetIdx,
                            borderColor = NightBorder,
                            selectedBorderColor = BrassGold
                        )
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = NightCard,
                border = BorderStroke(1.dp, NightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = preset.titleAr,
                        style = MaterialTheme.typography.headlineLarge,
                        fontFamily = AmiriFontFamily,
                        color = BrassGoldLight,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = preset.virtueAr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftSlateText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Box(
                        modifier = Modifier
                            .size(204.dp)
                            .clip(CircleShape)
                            .background(NightCardElevated)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onIncrement()
                            }
                            .testTag("tasbih_tap_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 8.dp.toPx()
                            drawCircle(
                                color = NightBorder,
                                style = Stroke(width = stroke)
                            )
                            drawArc(
                                color = BrassGold,
                                startAngle = -90f,
                                sweepAngle = 360f * progress,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.displayLarge,
                                color = PearlText,
                                fontSize = 50.sp
                            )
                            Text(
                                text = "من ${preset.targetCount}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrassGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = "اضغط للتسبيح",
                                tint = SoftSlateText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NightSurface,
                            border = BorderStroke(1.dp, NightBorder)
                        ) {
                            Text(
                                text = "إجمالي التسبيحات: ${uiState.settings.tasbihTotalCount}",
                                style = MaterialTheme.typography.labelLarge,
                                color = CrescentTeal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }

                        IconButton(
                            onClick = onReset,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("tasbih_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "تصفير العداد الحالي",
                                tint = BrassGoldLight
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdhkarPane() {
    var selectedCategory by remember { mutableStateOf(DhikrCategory.MORNING) }
    val progressMap = remember { mutableStateMapOf<String, Int>() }
    val items = remember(selectedCategory) {
        AdhkarData.adhkarList.filter { it.category == selectedCategory }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DhikrCategory.entries.forEach { cat ->
                val selected = selectedCategory == cat
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.titleAr, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrassGoldContainer,
                        selectedLabelColor = BrassGoldLight,
                        containerColor = NightCard,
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

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(items, key = { it.id }) { dhikr ->
                val doneCount = progressMap[dhikr.id] ?: 0
                val isCompleted = doneCount >= dhikr.repeatCount

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            val next = if (isCompleted) 0 else doneCount + 1
                            progressMap[dhikr.id] = next
                        },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isCompleted) CrescentTealContainer else NightCard,
                    border = BorderStroke(
                        1.dp,
                        if (isCompleted) CrescentTeal else NightBorder
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = dhikr.textAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 32.sp,
                            color = PearlText
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = SoftSlateText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = dhikr.noteAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftSlateText
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isCompleted) CrescentTeal else BrassGoldContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isCompleted) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "مكتمل",
                                            tint = NightCanvas,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = "$doneCount / ${dhikr.repeatCount}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCompleted) NightCanvas else BrassGoldLight
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
