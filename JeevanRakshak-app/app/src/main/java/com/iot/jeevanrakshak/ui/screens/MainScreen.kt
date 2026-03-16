package com.iot.jeevanrakshak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.iot.jeevanrakshak.ui.components.BottomNavBar
import com.iot.jeevanrakshak.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    vm: AppViewModel,
    onNavigateToHome: () -> Unit,
    onLogout: () -> Unit,
    initialPage: Int = 0
) {
    val pagerState = rememberPagerState(initialPage = initialPage) { 4 }
    val scope = rememberCoroutineScope()
    val dashState by vm.dashState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                BottomNavBar(
                    activeScreen = when (pagerState.currentPage) {
                        0 -> "dashboard"
                        1 -> "vitals"
                        2 -> "chat"
                        3 -> "profile"
                        else -> "dashboard"
                    },
                    onNavigateToDashboard = { scope.launch { pagerState.animateScrollToPage(0) } },
                    onNavigateToVitals = { scope.launch { pagerState.animateScrollToPage(1) } },
                    onNavigateToChat = { scope.launch { pagerState.animateScrollToPage(2) } },
                    onNavigateToProfile = { scope.launch { pagerState.animateScrollToPage(3) } }
                )
            }
        ) { padding ->
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize().padding(padding),
                userScrollEnabled = true
            ) { page ->
                when (page) {
                    0 -> DashboardScreen(
                        vm = vm,
                        onNavigateToProfile = { scope.launch { pagerState.animateScrollToPage(3) } },
                        onNavigateToVitals = { scope.launch { pagerState.animateScrollToPage(1) } },
                        onNavigateToChat = { scope.launch { pagerState.animateScrollToPage(2) } },
                        onNavigateToHome = onNavigateToHome,
                        onLogout = onLogout
                    )
                    1 -> VitalsHistoryScreen(
                        vm = vm,
                        onNavigateToDashboard = { scope.launch { pagerState.animateScrollToPage(0) } },
                        onNavigateToChat = { scope.launch { pagerState.animateScrollToPage(2) } },
                        onNavigateToProfile = { scope.launch { pagerState.animateScrollToPage(3) } }
                    )
                    2 -> ChatScreen(
                        vm = vm,
                        onNavigateToDashboard = { scope.launch { pagerState.animateScrollToPage(0) } },
                        onNavigateToVitals = { scope.launch { pagerState.animateScrollToPage(1) } },
                        onNavigateToProfile = { scope.launch { pagerState.animateScrollToPage(3) } }
                    )
                    3 -> ProfileScreen(
                        vm = vm,
                        onNavigateToDashboard = { scope.launch { pagerState.animateScrollToPage(0) } },
                        onNavigateToVitals = { scope.launch { pagerState.animateScrollToPage(1) } },
                        onNavigateToChat = { scope.launch { pagerState.animateScrollToPage(2) } },
                        onBack = { /* Perhaps do nothing or move to prev page */ },
                        onLogout = onLogout
                    )
                }
            }
        }

        // Fall Alert Overlay
        if (dashState.isFallAlertActive) {
            FallAlertOverlay(
                countDown = dashState.fallCountDown,
                onAcknowledge = { vm.acknowledgeFall() }
            )
        }
    }
}

@Composable
fun FallAlertOverlay(countDown: Int, onAcknowledge: () -> Unit) {
    Dialog(
        onDismissRequest = { /* No dismiss by clicking outside */ },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF7F1D1D), Color(0xFF450A0A))))
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = "Fall Warning",
                        modifier = Modifier.size(64.dp),
                        tint = Color.White
                    )
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    "Fall Detected!",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    "Are you okay? If you don't respond, we will send an emergency alert to your family.",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
                
                Spacer(modifier = Modifier.height(48.dp))
                
                // Pulsing Countdown Circle
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        countDown.toString(),
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF7F1D1D)
                    )
                }
                
                Spacer(modifier = Modifier.height(64.dp))
                
                Button(
                    onClick = onAcknowledge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF7F1D1D)
                    )
                ) {
                    Text("I'M OKAY / ACKNOWLEDGE", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
            }
        }
    }
}

