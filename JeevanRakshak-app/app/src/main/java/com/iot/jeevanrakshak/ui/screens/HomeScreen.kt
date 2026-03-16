package com.iot.jeevanrakshak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iot.jeevanrakshak.ui.theme.*
import com.iot.jeevanrakshak.viewmodel.AppViewModel

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToHowToUse: () -> Unit
) {
    val scrollState = rememberScrollState()
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(80.dp))

        // Badge
        Surface(
            color = AccentIndigo.copy(alpha = 0.1f),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(AccentIndigo)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Live IoT Health Monitoring", color = colorScheme.primary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Text(
            text = "Smart Health\nMonitoring",
            color = colorScheme.onBackground,
            fontSize = 42.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 48.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Powered by IoT & AI",
            fontSize = 38.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            style = androidx.compose.ui.text.TextStyle(
                brush = Brush.horizontalGradient(listOf(AccentIndigo, AccentTeal, AccentLightIndigo))
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Real-time vital signs monitoring using ESP32, MAX30102, DS18B20, and MPU6050. Powered by ThingSpeak cloud and AI predictions.",
            color = colorScheme.onSurfaceVariant,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        // CTAs
        Row(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onNavigateToRegister,
                colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                modifier = Modifier
                    .weight(1.3f)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Get Started Free", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    if (vm.authState.value.user != null) onNavigateToDashboard()
                    else onNavigateToLogin()
                },
                modifier = Modifier.weight(1f).height(56.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, colorScheme.primary.copy(alpha=0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Dashboard", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colorScheme.onBackground)
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Stats
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatItem(value = "13+", label = "Conditions")
            StatItem(value = "99.9%", label = "Fall Detect")
            StatItem(value = "6", label = "IoT Sensors")
            StatItem(value = "Live", label = "Cloud Sync")
        }

        Spacer(modifier = Modifier.height(60.dp))

        // Features Section
        Text(
            "Core Features",
            color = AccentTeal,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start).padding(start = 24.dp)
        )
        Text(
            "Advanced Health Hub",
            color = colorScheme.onBackground,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.align(Alignment.Start).padding(start = 24.dp, bottom = 20.dp)
        )

        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item { FeatureCard("❤️", "Vitals Sync", "Continuous heart rate and SpO₂ monitoring.", HeartRed) }
            item { FeatureCard("🌡️", "Temp Sensor", "Precision body temperature tracking ±0.5°C.", TempYellow) }
            item { FeatureCard("⚡", "Fall Alert", "Instant detection and emergency triggering.", BPPurple) }
            item { FeatureCard("🧠", "AI Prediction", "Detects patterns to predict health risks.", AccentTeal) }
            item { FeatureCard("☁️", "Cloud Log", "Securely logs historical data to ThingSpeak.", SpO2Blue) }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun FeatureCard(icon: String, title: String, desc: String, color: Color) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        color = colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colorScheme.outline.copy(alpha=0.2f)),
        modifier = Modifier.width(200.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 22.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(title, color = colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(desc, color = colorScheme.onSurfaceVariant, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
fun StatItem(value: String, label: String) {
    val colorScheme = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = colorScheme.primary
        )
        Text(text = label, fontSize = 13.sp, color = colorScheme.onSurfaceVariant.copy(alpha=0.6f))
    }
}
