package com.iot.jeevanrakshak.ui.screens

import com.iot.jeevanrakshak.ui.components.BottomNavBar

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iot.jeevanrakshak.data.model.Reading
import com.iot.jeevanrakshak.data.model.predict
import com.iot.jeevanrakshak.ui.theme.*
import com.iot.jeevanrakshak.viewmodel.AppViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DashboardScreen(
    vm: AppViewModel,
    onNavigateToProfile: () -> Unit,
    onNavigateToVitals: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToHome: () -> Unit,
    onLogout: () -> Unit
) {
    val dashState by vm.dashState.collectAsState()
    val authState by vm.authState.collectAsState()
    val scrollState = rememberScrollState()

    val latest = dashState.readings.firstOrNull() ?: Reading()
    val user = authState.user
    val name = user?.displayName ?: "User"

    var showManualEntry by remember { mutableStateOf(false) }
    
    // Recalculate status locally just in case Firestore/ThingSpeak didn't update predictions
    val livePrediction = predict(latest.hr, latest.spo2, latest.temp, latest.sbp, latest.dbp, latest.activityLevel)
    val vitals = livePrediction.vitals

    // Background from reference (very light blueish white)
    val colorScheme = MaterialTheme.colorScheme
    val textPrimary = colorScheme.onBackground
    val textSecondary = colorScheme.onSurfaceVariant
    val cardBg = colorScheme.surface
    val appBg = colorScheme.background
    val border = colorScheme.outline

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appBg)
            .padding(horizontal = 20.dp)
            .verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(AccentIndigo)
                        .clickable { onNavigateToProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        user?.displayName?.take(1) ?: user?.email?.take(1)?.uppercase() ?: "P",
                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("JeevanRakshak", color = textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(name, color = textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Surface(
                modifier = Modifier,
                color = AccentIndigo.copy(alpha = 0.1f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(AccentTeal))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("LIVE SYNC", color = AccentIndigo, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Health Hero (AI Prediction)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Health Overview", color = textSecondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(latest.prediction.condition, color = textPrimary, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(AccentTeal.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${(latest.prediction.conditionConf * 100).toInt()}%", color = AccentTeal, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                LinearProgressIndicator(
                    progress = latest.prediction.conditionConf,
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = AccentTeal,
                    trackColor = AccentTeal.copy(alpha = 0.1f)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Condition detected with high confidence based on real-time sensor data analysis.",
                    color = textSecondary, fontSize = 12.sp, lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActionChip("Sync IoT", Icons.Default.Notifications, colorScheme.primary) {
                vm.syncThingSpeak()
            }
            ActionChip("Manual Entry", Icons.Default.ChatBubble, textSecondary) {
                showManualEntry = true
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Vital Signs", color = textPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(16.dp))

        // Grid (2x2)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                VitalCard("HEART RATE", latest.hr.toInt().toString(), "bpm", vitals.hr, HeartRed, Modifier.weight(1f))
                VitalCard("OXYGEN (SpO₂)", latest.spo2.toInt().toString(), "%", vitals.spo2, SpO2Blue, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                VitalCard("TEMPERATURE", latest.temp.toString(), "°F", vitals.temp, TempYellow, Modifier.weight(1f))
                VitalCard("BLOOD PRESSURE", "${latest.sbp.toInt()}/${latest.dbp.toInt()}", "mmHg", vitals.bp, BPPurple, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        // Detailed Assessment
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = cardBg,
            shape = RoundedCornerShape(28.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, border)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("AI Risk Assessment", color = textPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(color = border, startAngle = 135f, sweepAngle = 270f, useCenter = false, style = Stroke(12.dp.toPx(), cap = StrokeCap.Round))
                            drawArc(color = DangerColor, startAngle = 135f, sweepAngle = 270f * latest.prediction.riskScore / 10f, useCenter = false, style = Stroke(12.dp.toPx(), cap = StrokeCap.Round))
                        }
                        Text("${latest.prediction.riskScore * 10}%", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = textPrimary)
                    }
                    Spacer(modifier = Modifier.width(24.dp))
                    Column {
                        Text("Cardiac Risk", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        Text("Medium Alert", fontSize = 12.sp, color = textSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Risk factors analyzed based on heart rhythm and age patterns.", fontSize = 11.sp, color = textSecondary.copy(alpha=0.7f), lineHeight = 16.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(100.dp)) // Nav bar padding
    }



    if (showManualEntry) {
        ManualEntrySheet(vm = vm, onDismiss = { showManualEntry = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualEntrySheet(vm: AppViewModel, onDismiss: () -> Unit) {
    val state by vm.manualState.collectAsState()
    
    val colorScheme = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Manual Vital Entry", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = colorScheme.onSurface)
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ManualField("HR", state.hr, { vm.updateManualField("hr", it) }, Modifier.weight(1f))
                ManualField("SpO2", state.spo2, { vm.updateManualField("spo2", it) }, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ManualField("Temp", state.temp, { vm.updateManualField("temp", it) }, Modifier.weight(1f))
                ManualField("BP (e.g. 120/80)", "${state.sbp}/${state.dbp}", { val parts = it.split("/"); if(parts.size==2) { vm.updateManualField("sbp", parts[0]); vm.updateManualField("dbp", parts[1]) } }, Modifier.weight(1f))
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = { vm.submitManualEntry { onDismiss() } },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                enabled = !state.isLoading
            ) {
                Text(if (state.isLoading) "Saving..." else "Submit Reading", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ManualField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentIndigo,
            unfocusedBorderColor = Color(0xFFE2E8F0)
        )
    )
}

@Composable
fun HealthPill(title: String, percent: String, bgColor: Color) {
    Surface(
        color = bgColor.copy(alpha=0.6f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.width(100.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, color = Color(0xFF1E293B).copy(0.7f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(percent, color = Color(0xFF1E293B), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun ActionChip(label: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.height(44.dp).clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun VitalCard(label: String, value: String, unit: String, status: String, color: Color, modifier: Modifier = Modifier) {
    val statusColor = when(status.lowercase()) {
        "normal" -> SuccessColor
        "warning" -> WarnColor
        else -> DangerColor
    }
    
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        color = colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=0.6f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusColor))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = color)
                Text(unit, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=0.6f), modifier = Modifier.padding(bottom=4.dp, start=2.dp))
            }
            Text(status.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = statusColor)
        }
    }
}

private val textPrimaryColor = Color(0xFF1E293B)

@Composable
fun CircleIconButton(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.dp, Color(0xFFE2E8F0), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF1E293B), modifier = Modifier.size(20.dp))
    }
}
