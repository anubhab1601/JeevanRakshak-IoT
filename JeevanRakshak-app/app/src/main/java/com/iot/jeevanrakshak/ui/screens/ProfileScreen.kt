package com.iot.jeevanrakshak.ui.screens

import com.iot.jeevanrakshak.ui.components.BottomNavBar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iot.jeevanrakshak.data.firebase.AuthRepository
import com.iot.jeevanrakshak.data.firebase.FirestoreRepository
import com.iot.jeevanrakshak.ui.theme.*
import com.iot.jeevanrakshak.viewmodel.AppViewModel
import com.iot.jeevanrakshak.viewmodel.ThemeMode
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    vm: AppViewModel,
    onNavigateToDashboard: () -> Unit,
    onNavigateToVitals: () -> Unit,
    onNavigateToChat: () -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val authState by vm.authState.collectAsState()
    val user = authState.user
    
    var name by remember { mutableStateOf(user?.displayName ?: "") }
    var phone by remember { mutableStateOf("") }
    var familyEmail by remember { mutableStateOf("") }
    
    var activeTab by remember { mutableStateOf("account") }
    var saving by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val colorScheme = MaterialTheme.colorScheme

    LaunchedEffect(user) {
        if (user != null) {
            try {
                val data = FirestoreRepository.getUserData(user.uid)
                if (data != null) {
                    name = data["name"] as? String ?: user.displayName ?: ""
                    phone = data["phone"] as? String ?: ""
                    familyEmail = data["familyEmail"] as? String ?: ""
                }
            } catch (e: Exception) {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile & Settings", color = colorScheme.onBackground, fontWeight = FontWeight.Bold) },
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
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.take(1).uppercase().ifEmpty { user?.email?.take(1)?.uppercase() ?: "U" },
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(name.ifEmpty { "User" }, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = colorScheme.onBackground)
            Text(user?.email ?: "", fontSize = 14.sp, color = colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(32.dp))

            // Tab Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileTab("Account", activeTab == "account") { activeTab = "account" }
                ProfileTab("Device Health", activeTab == "device") { activeTab = "device" }
                ProfileTab("Family Contacts", activeTab == "family") { activeTab = "family" }
                ProfileTab("Appearance", activeTab == "appearance") { activeTab = "appearance" }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Content Area
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                when (activeTab) {
                    "account" -> AccountSection(
                        name = name,
                        onNameChange = { name = it },
                        email = user?.email ?: "",
                        onSave = {
                            saving = true
                            coroutineScope.launch {
                                vm.updateUserProfile(name, familyEmail, phone)
                                saving = false
                            }
                        },
                        saving = saving
                    )
                    "device" -> DeviceHealthSection()
                    "family" -> FamilySection(
                        email = familyEmail,
                        onEmailChange = { familyEmail = it },
                        phone = phone,
                        onPhoneChange = { phone = it },
                        onSave = {
                            saving = true
                            coroutineScope.launch {
                                vm.updateUserProfile(name, familyEmail, phone)
                                saving = false
                            }
                        },
                        saving = saving
                    )
                    "appearance" -> AppearanceSection(
                        currentMode = authState.themeMode,
                        onSelectMode = { vm.setTheme(it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
            
            // Sign Out
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = colorScheme.errorContainer, contentColor = colorScheme.error),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(56.dp)
            ) {
                Text("Sign Out", fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(100.dp)) // Space for bottom bar
        }
    }


}

@Composable
fun ProfileTab(label: String, selected: Boolean, onClick: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        color = if (selected) colorScheme.primary else colorScheme.surfaceVariant.copy(alpha = 0.5f),
        contentColor = if (selected) Color.White else colorScheme.onSurfaceVariant,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun AccountSection(name: String, onNameChange: (String) -> Unit, email: String, onSave: () -> Unit, saving: Boolean) {
    val colorScheme = MaterialTheme.colorScheme
    Column {
        Text("Account Settings", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colorScheme.onBackground)
        Text("Update your personal identification", fontSize = 14.sp, color = colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
        
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = email,
            onValueChange = {},
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp), enabled = !saving) {
            Text(if (saving) "Saving..." else "Save Changes")
        }
    }
}

@Composable
fun DeviceHealthSection() {
    val colorScheme = MaterialTheme.colorScheme
    val backgroundLuminance = colorScheme.background.luminance()
    val isDark = backgroundLuminance < 0.5f 
    
    val success = if (isDark) SuccessColor else SuccessLight
    val warn = if (isDark) WarnColor else WarnLight

    Column {
        Text("Device & Hardware", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colorScheme.onBackground)
        Text("Live diagnostics of your ESP32 sensors", fontSize = 14.sp, color = colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
        
        Surface(
            color = success.copy(alpha = 0.1f),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, success.copy(alpha = 0.3f))
        ) {
            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(success))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Device Active", fontWeight = FontWeight.ExtraBold, color = colorScheme.onBackground)
                    Text("ESP32 transmitting data securely", fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        Text("Sensor Diagnostics", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = colorScheme.onBackground)
        Spacer(modifier = Modifier.height(12.dp))
        
        SensorItem("MAX30102 (HR & SpO2)", "Optimal", success)
        SensorItem("DS18B20 (Temperature)", "Optimal", success)
        SensorItem("Blood Pressure Module", "Optimal", success)
        SensorItem("MPU6050 (Fall Detection)", "Optimal", success)
        SensorItem("NEO-6M GPS", "Searching...", warn)
    }
}

@Composable
fun SensorItem(name: String, status: String, color: Color) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(status, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = color)
        }
    }
}

@Composable
fun FamilySection(email: String, onEmailChange: (String) -> Unit, phone: String, onPhoneChange: (String) -> Unit, onSave: () -> Unit, saving: Boolean) {
    val colorScheme = MaterialTheme.colorScheme
    Column {
        Text("Family Contacts", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colorScheme.onBackground)
        Text("Emergency notification recipients", fontSize = 14.sp, color = colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
        
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Family Email") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = onPhoneChange,
            label = { Text("Family Phone") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp), enabled = !saving) {
            Text(if (saving) "Saving..." else "Save Contacts")
        }
    }
}

@Composable
fun AppearanceSection(currentMode: ThemeMode, onSelectMode: (ThemeMode) -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Column {
        Text("Visual Experience", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colorScheme.onBackground)
        Text("Switch between visual themes", fontSize = 14.sp, color = colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(24.dp))
        
        ThemeOption("Bright Mode", currentMode == ThemeMode.LIGHT) { onSelectMode(ThemeMode.LIGHT) }
        ThemeOption("Dark Mode", currentMode == ThemeMode.DARK) { onSelectMode(ThemeMode.DARK) }
        ThemeOption("Device Default", currentMode == ThemeMode.SYSTEM) { onSelectMode(ThemeMode.SYSTEM) }
    }
}

@Composable
fun ThemeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        color = if (selected) colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) colorScheme.primary else colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).clickable { onClick() }
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = colorScheme.primary))
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = colorScheme.onBackground)
        }
    }
}
