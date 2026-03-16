package com.iot.jeevanrakshak.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun BottomNavBar(
    activeScreen: String,
    onNavigateToDashboard: () -> Unit,
    onNavigateToVitals: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val textSecondary = colorScheme.onSurfaceVariant
    val border = colorScheme.outline
    val cardBg = colorScheme.surface

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = cardBg,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            shadowElevation = 24.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, border)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavBarIcon(
                    icon = Icons.Default.Home,
                    label = "Home",
                    isSelected = activeScreen == "dashboard",
                    onClick = onNavigateToDashboard
                )
                NavBarIcon(
                    icon = Icons.Default.Favorite,
                    label = "Vitals",
                    isSelected = activeScreen == "vitals",
                    onClick = onNavigateToVitals
                )
                NavBarIcon(
                    icon = Icons.Default.ChatBubble,
                    label = "Chat",
                    isSelected = activeScreen == "chat",
                    onClick = onNavigateToChat
                )
                NavBarIcon(
                    icon = Icons.Default.Person,
                    label = "Profile",
                    isSelected = activeScreen == "profile",
                    onClick = onNavigateToProfile
                )
            }
        }
    }
}

@Composable
fun NavBarIcon(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val textSecondary = colorScheme.onSurfaceVariant
    val accentColor = Color(0xFF3B82F6) // Bright blue from reference

    if (isSelected) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(accentColor)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White)
        }
    } else {
        Icon(
            icon,
            contentDescription = label,
            tint = textSecondary,
            modifier = Modifier
                .padding(12.dp)
                .clickable { onClick() }
        )
    }
}
