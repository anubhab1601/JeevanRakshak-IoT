package com.iot.jeevanrakshak.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iot.jeevanrakshak.data.model.Reading
import com.iot.jeevanrakshak.data.model.predict
import com.iot.jeevanrakshak.ui.components.BottomNavBar
import com.iot.jeevanrakshak.ui.theme.*
import com.iot.jeevanrakshak.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun VitalsHistoryScreen(
    vm: AppViewModel,
    onNavigateToDashboard: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val dashState by vm.dashState.collectAsState()
    val readings = dashState.readings
    val latest = readings.firstOrNull() ?: Reading()
    val prediction = latest.prediction

    val colorScheme = MaterialTheme.colorScheme
    val textPrimary = colorScheme.onBackground
    val textSecondary = colorScheme.onSurfaceVariant
    val cardBg = colorScheme.surface
    val appBg = colorScheme.background
    val border = colorScheme.outline

    var selectedFilter by remember { mutableStateOf("Today") }

    // --- DATA PROCESSING LOGIC ---
    val now = System.currentTimeMillis()
    val twentyHoursAgo = now - (20 * 60 * 60 * 1000)
    
    // Chart data: Recent 20 hours, ascending towards right
    val chartReadings = readings
        .filter { (it.timestamp?.toDate()?.time ?: 0) >= twentyHoursAgo }
        .sortedBy { it.timestamp?.toDate()?.time ?: 0 }

    // Table data based on filters (logic mirrored from web app)
    // Table data based on filters: Aggregates data by date for Week/Month/Year views
    val displayReadings = remember(readings, selectedFilter) {
        when (selectedFilter) {
            "Today" -> {
                val calendar = Calendar.getInstance()
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                val todayStart = calendar.timeInMillis
                readings.filter { (it.timestamp?.toDate()?.time ?: 0) >= todayStart }.take(20)
            }
            else -> {
                val daysLimit = when (selectedFilter) {
                    "Week" -> 7
                    "Month" -> 30
                    "Year" -> 365
                    else -> 7
                }
                val limitDate = now - (daysLimit.toLong() * 24 * 60 * 60 * 1000)
                
                // Group by date string to aggregate into daily summaries
                val grouped = readings
                    .filter { (it.timestamp?.toDate()?.time ?: 0) >= limitDate }
                    .groupBy { 
                        it.timestamp?.toDate()?.let { date -> 
                            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date) 
                        } ?: "" 
                    }
                
                grouped.map { (dateKey, group) ->
                    val latestEntry = group.first()
                    // Aggregate stats for the day
                    val avgHr = group.map { it.hr }.average().toFloat()
                    val avgSpo2 = group.map { it.spo2 }.average().toFloat()
                    val avgTemp = group.map { it.temp }.average().toFloat()
                    val maxSbp = group.maxOf { it.sbp }
                    val minDbp = group.minOf { it.dbp }
                    
                    // Return a representative reading for that day with aggregated values
                    latestEntry.copy(
                        hr = avgHr,
                        spo2 = avgSpo2,
                        temp = avgTemp,
                        sbp = maxSbp,
                        dbp = minDbp
                    )
                }.sortedByDescending { it.timestamp?.toDate()?.time ?: 0 }
            }
        }
    }

    Column(
            modifier = Modifier
                .fillMaxSize()
                
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Clinical Analytics", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = textPrimary)
                    Text("Powered by AI Diagnosis", fontSize = 14.sp, color = textSecondary)
                }
                Surface(
                    color = AccentIndigo.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp),
                    onClick = { vm.exportHealthReport(selectedFilter) }
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PictureAsPdf, null, tint = AccentIndigo, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Report", color = AccentIndigo, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Row 1: Prediction & Risk Assessment (Unified Height)
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PredictionCard(prediction, Modifier.weight(1f).fillMaxHeight())
                RiskAssessmentCard(prediction, Modifier.weight(1f).fillMaxHeight())
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Graphical Trends Section
            Text("Graphical Trends", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = textPrimary)
            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ChartCard(
                    title = "Heart Rate & SpO₂",
                    color1 = HeartRed,
                    color2 = SpO2Blue,
                    label1 = "Heart Rate",
                    label2 = "Oxygen Level",
                    data1 = chartReadings.map { it.hr },
                    data2 = chartReadings.map { it.spo2 },
                    times = chartReadings.map { it.timestamp?.toDate()?.let { SimpleDateFormat("HH:mm", Locale.getDefault()).format(it) } ?: "" }
                )
                
                ChartCard(
                    title = "Blood Pressure",
                    color1 = BPPurple,
                    color2 = AccentIndigo,
                    label1 = "Systolic",
                    label2 = "Diastolic",
                    data1 = chartReadings.map { it.sbp },
                    data2 = chartReadings.map { it.dbp },
                    times = chartReadings.map { it.timestamp?.toDate()?.let { SimpleDateFormat("HH:mm", Locale.getDefault()).format(it) } ?: "" }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Recent Readings Overview (Improved Layout for Visibility)
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Recent Readings Overview", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = textPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${displayReadings.size} entries", fontSize = 13.sp, color = textSecondary)
                    
                    Row(
                        modifier = Modifier
                            .background(cardBg, RoundedCornerShape(12.dp))
                            .border(1.dp, border.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf("Today", "Week", "Month", "Year").forEach { filter ->
                            Surface(
                                onClick = { selectedFilter = filter },
                                color = if (selectedFilter == filter) AccentIndigo else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    filter,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    fontSize = 11.sp,
                                    fontWeight = if (selectedFilter == filter) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedFilter == filter) Color.White else textSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // History Table
            Surface(
                color = cardBg,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, border)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        TableHeader("TIME / DATE", Modifier.weight(1.5f))
                        TableHeader("HR", Modifier.weight(1f))
                        TableHeader("SPO2", Modifier.weight(1f))
                        TableHeader("TEMP", Modifier.weight(1f))
                        TableHeader("BP", Modifier.weight(1.2f))
                        TableHeader("STATUS", Modifier.weight(1.5f))
                    }
                    HorizontalDivider(color = border.copy(alpha = 0.3f))
                    
                    displayReadings.forEach { reading ->
                        TableRow(reading)
                        HorizontalDivider(color = border.copy(alpha = 0.1f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
}

@Composable
fun TableHeader(text: String, modifier: Modifier) {
    Text(text, modifier = modifier, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
}

@Composable
fun TableRow(reading: Reading) {
    val time = reading.timestamp?.toDate()?.let { 
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
    } ?: "--:--"
    val date = reading.timestamp?.toDate()?.let { 
        SimpleDateFormat("MMM dd", Locale.getDefault()).format(it)
    } ?: ""

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1.5f)) {
            Text(time, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(date, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
        }
        Text("${reading.hr.toInt()}", Modifier.weight(1f), fontSize = 13.sp, color = HeartRed, fontWeight = FontWeight.Bold)
        Text("${reading.spo2.toInt()}%", Modifier.weight(1f), fontSize = 13.sp, color = SpO2Blue, fontWeight = FontWeight.Bold)
        Text("${reading.temp}°F", Modifier.weight(1f), fontSize = 13.sp, color = TempYellow, fontWeight = FontWeight.Bold)
        Text("${reading.sbp.toInt()}/${reading.dbp.toInt()}", Modifier.weight(1.2f), fontSize = 13.sp, color = BPPurple, fontWeight = FontWeight.Bold)
        
        val status = reading.prediction.condition
        Surface(
            color = (if (status == "Normal") SuccessColor else DangerColor).copy(alpha = 0.1f),
            shape = CircleShape,
            modifier = Modifier.weight(1.5f)
        ) {
            Text(
                status,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (status == "Normal") SuccessColor else DangerColor,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun PredictionCard(prediction: com.iot.jeevanrakshak.data.model.Prediction, modifier: Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    val condColor = if (prediction.condition == "Normal") SuccessColor else DangerColor
    
    Surface(
        color = colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, colorScheme.outline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("AI Prediction", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
                    Text("Advanced AI model", fontSize = 10.sp, color = colorScheme.onSurfaceVariant)
                }
                Surface(
                    color = (if (prediction.condition == "Normal") SuccessColor else WarnColor).copy(alpha = 0.1f),
                    shape = CircleShape
                ) {
                    Text(
                        if (prediction.condition == "Normal") "All Clear" else "Attention",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (prediction.condition == "Normal") SuccessColor else WarnColor
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(Color.LightGray.copy(alpha=0.1f), 0f, 360f, false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
                        drawArc(condColor, -90f, 360f * prediction.conditionConf, false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
                    }
                    Text("${(prediction.conditionConf * 100).toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = condColor)
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(prediction.condition, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = condColor)
                    Text("${(prediction.conditionConf * 100).toInt()}% confidence", fontSize = 11.sp, color = colorScheme.onSurfaceVariant)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // "Why this prediction?" Section from Web
            Surface(
                color = colorScheme.onSurface.copy(alpha = 0.03f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Why this prediction?", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("• Heart Rate patterns match signature\n• Oxygen/Temp values are ${if (prediction.condition == "Normal") "stable" else "abnormal"}\n• Derived MAP indicates score", 
                        fontSize = 10.sp, color = colorScheme.onSurfaceVariant.copy(alpha = 0.8f), lineHeight = 14.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PredictionDetailBox("PP", "${prediction.pp} mmHg", Modifier.weight(1f))
                PredictionDetailBox("MAP", "${prediction.map} mmHg", Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun PredictionDetailBox(label: String, value: String, modifier: Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        color = colorScheme.onSurface.copy(alpha = 0.03f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.1f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, fontSize = 9.sp, color = colorScheme.onSurfaceVariant)
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
        }
    }
}

@Composable
fun RiskAssessmentCard(prediction: com.iot.jeevanrakshak.data.model.Prediction, modifier: Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    val riskColor = if (prediction.riskScore < 4) SuccessColor else if (prediction.riskScore < 7) WarnColor else DangerColor
    
    Surface(
        color = colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, colorScheme.outline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Risk Assessment", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
            Text("Based on latest reading", fontSize = 10.sp, color = colorScheme.onSurfaceVariant)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(Color.LightGray.copy(alpha=0.1f), 0f, 360f, false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
                        drawArc(riskColor, -90f, 360f * (prediction.riskScore / 10f), false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
                    }
                    Text("${prediction.riskScore}/10", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = riskColor)
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    val riskLabel = if (prediction.riskScore < 4) "Low Risk" else if (prediction.riskScore < 7) "Moderate" else "High Risk"
                    Text(riskLabel, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = riskColor)
                    Text("Risk Score", fontSize = 11.sp, color = colorScheme.onSurfaceVariant)
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Fall Risk", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
                Text("${(prediction.fallProb * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (prediction.fallProb > 0.5f) DangerColor else SuccessColor)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { prediction.fallProb },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = if (prediction.fallProb > 0.5f) DangerColor else SuccessColor,
                trackColor = colorScheme.onSurface.copy(alpha = 0.05f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // GPS Location Box from Web
            Surface(
                color = colorScheme.onSurface.copy(alpha = 0.03f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(10.dp).fillMaxWidth()) {
                    Text("GPS Location", fontSize = 10.sp, color = colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("No GPS data available", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun ChartCard(
    title: String,
    color1: Color,
    color2: Color,
    label1: String,
    label2: String,
    data1: List<Float>,
    data2: List<Float>,
    times: List<String>
) {
    val colorScheme = MaterialTheme.colorScheme
    val isBP = title.contains("Blood Pressure")
    val yLabels = if (isBP) listOf("120", "90", "60", "30", "0") else listOf("100", "75", "50", "25", "0")

    Surface(
        color = colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LegendItem(label1, color1)
                    LegendItem(label2, color2)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                // Y-Axis Labels
                Column(
                    modifier = Modifier.fillMaxHeight().padding(end = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    yLabels.forEach { label ->
                        Text(label, fontSize = 10.sp, color = colorScheme.onSurfaceVariant.copy(alpha=0.5f))
                    }
                }
                
                // Chart Canvas
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    SleekLineChart(data1, color1, data2, color2, isBP)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(start = 28.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                // Show 3 timestamps across the axis
                if (times.isNotEmpty()) {
                    Text(times.first(), fontSize = 9.sp, color = colorScheme.onSurfaceVariant.copy(alpha=0.6f))
                    if (times.size > 2) {
                        Text(times[times.size / 2], fontSize = 9.sp, color = colorScheme.onSurfaceVariant.copy(alpha=0.6f))
                    }
                    Text(times.last(), fontSize = 9.sp, color = colorScheme.onSurfaceVariant.copy(alpha=0.6f))
                }
            }
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun SleekLineChart(data1: List<Float>, color1: Color, data2: List<Float>, color2: Color, isBP: Boolean = false) {
    val colorScheme = MaterialTheme.colorScheme
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Draw Grid Lines (4 horizontal lines)
        val gridLines = 4
        for (i in 0..gridLines) {
            val y = size.height * i / gridLines
            drawLine(
                color = colorScheme.onSurface.copy(alpha = 0.05f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        if (data1.isEmpty()) return@Canvas
        
        val maxScale = if (isBP) 120f else 100f
        val minScale = 0f
        val range = maxScale - minScale
        
        fun drawLine(data: List<Float>, color: Color) {
            val path = Path()
            val points = data
            val stepX = size.width / (points.size - 1).coerceAtLeast(1)
            
            points.forEachIndexed { i, value ->
                val x = i * stepX
                val y = size.height - ((value.coerceIn(minScale, maxScale) - minScale) / range * size.height)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            
            drawPath(path, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            
            // Area gradient
            val fillPath = Path().apply {
                addPath(path)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(fillPath, Brush.verticalGradient(listOf(color.copy(alpha=0.15f), Color.Transparent)))
        }

        drawLine(data1, color1)
        drawLine(data2, color2)
    }
}