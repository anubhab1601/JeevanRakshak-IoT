package com.iot.jeevanrakshak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iot.jeevanrakshak.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowToUseScreen(
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("How to Use", color = colorScheme.onBackground, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = colorScheme.onBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.background)
            )
        },
        containerColor = colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            
            Column {
                Text("Setup Guide", color = colorScheme.primary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Get your device ready", color = colorScheme.onBackground, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            StepCard("1", "Hardware Assembly", "Connect sensors (MAX30102, DS18B20, etc.) to your ESP32 following our standard wiring diagram.")
            StepCard("2", "ThingSpeak Setup", "Create a channel with 8 fields for HR, SpO2, Temp, SBP, DBP, Extra, Lat, and Lng.")
            StepCard("3", "Flash Firmware", "Update WiFi and API keys in the code, then flash to your ESP32 device.")
            StepCard("4", "Account Link", "Navigate to Profile and sync your Channel ID and Read API Key for cloud data.")
            StepCard("5", "Start Monitoring", "Put on sensors and view your Dashboard for live AI-driven health analytics.")

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun StepCard(num: String, title: String, desc: String) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        color = colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, colorScheme.outline.copy(alpha=0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(num, color = colorScheme.primary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(title, color = colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(desc, color = colorScheme.onSurfaceVariant, fontSize = 14.sp, lineHeight = 22.sp)
            }
        }
    }
}
