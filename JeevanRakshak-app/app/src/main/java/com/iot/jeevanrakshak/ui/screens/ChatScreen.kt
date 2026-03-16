package com.iot.jeevanrakshak.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iot.jeevanrakshak.ui.theme.*
import com.iot.jeevanrakshak.viewmodel.AppViewModel
import com.iot.jeevanrakshak.viewmodel.ChatMessage
import kotlinx.coroutines.launch

private val SUPPORTED_LANGUAGES = listOf(
    "English", "Hindi", "Bengali", "Telugu", "Marathi",
    "Tamil", "Gujarati", "Kannada", "Malayalam", "Odia", "Punjabi", "Spanish", "French"
)

private val QUICK_SUGGESTIONS = listOf(
    "What does my heart rate mean?",
    "Is my SpO2 normal?",
    "Explain my risk score",
    "Tips to lower blood pressure",
    "What is my condition?"
)

private val BOT_GRADIENT = Brush.linearGradient(listOf(Color(0xFF1E3A5F), Color(0xFF0F2342)))
private val USER_GRADIENT = Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF2563EB)))

@Composable
fun ChatScreen(
    vm: AppViewModel,
    onNavigateToDashboard: () -> Unit,
    onNavigateToVitals: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val chatState by vm.chatState.collectAsState()
    val colorScheme = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    var showLanguagePicker by remember { mutableStateOf(false) }

    // Auto-scroll to bottom on new messages
    LaunchedEffect(chatState.messages.size) {
        if (chatState.messages.isNotEmpty()) {
            listState.animateScrollToItem(chatState.messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {
        // ── Header ───────────────────────────────────────────────────────────
        Surface(
            color = colorScheme.surface,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(AccentIndigo, Color(0xFF7C3AED)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("JeevanRakshak AI", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = colorScheme.onBackground)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(SuccessColor))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Online • Health Assistant", fontSize = 12.sp, color = colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Language button
                        IconButton(
                            onClick = { showLanguagePicker = !showLanguagePicker },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AccentIndigo.copy(alpha = 0.1f))
                        ) {
                            Icon(Icons.Default.Translate, contentDescription = "Language", tint = AccentIndigo, modifier = Modifier.size(18.dp))
                        }
                        // Clear chat button
                        IconButton(
                            onClick = { vm.clearChat() },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(DangerColor.copy(alpha = 0.1f))
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Clear", tint = DangerColor, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Language Picker
                AnimatedVisibility(visible = showLanguagePicker) {
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Select Language", fontSize = 12.sp, color = colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SUPPORTED_LANGUAGES) { lang ->
                                val isSelected = chatState.selectedLanguage == lang
                                Surface(
                                    onClick = {
                                        vm.setChatLanguage(lang)
                                        showLanguagePicker = false
                                    },
                                    color = if (isSelected) AccentIndigo else colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Text(
                                        lang,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Current language tag
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = AccentIndigo.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "🌐 Responding in: ${chatState.selectedLanguage}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        color = AccentIndigo,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // ── Messages List ─────────────────────────────────────────────────────
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(chatState.messages, key = { it.id }) { message ->
                ChatBubble(message = message, colorScheme = colorScheme)
            }

            // Typing indicator
            if (chatState.isLoading) {
                item {
                    TypingIndicator(colorScheme = colorScheme)
                }
            }
        }

        // ── Quick Suggestions (only show when chat is fresh) ──────────────────
        if (chatState.messages.size <= 1 && !chatState.isLoading) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("💡 Quick questions", fontSize = 12.sp, color = colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QUICK_SUGGESTIONS) { suggestion ->
                        Surface(
                            onClick = {
                                vm.updateChatInput(suggestion)
                                scope.launch { vm.sendChatMessage() }
                            },
                            color = colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.2f))
                        ) {
                            Text(
                                suggestion,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                fontSize = 12.sp,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // ── Input Bar ─────────────────────────────────────────────────────────
        Surface(
            color = colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = chatState.inputText,
                    onValueChange = { vm.updateChatInput(it) },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            "Ask anything about your health...",
                            fontSize = 14.sp,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentIndigo,
                        unfocusedBorderColor = colorScheme.outline.copy(alpha = 0.3f),
                        focusedTextColor = colorScheme.onBackground,
                        unfocusedTextColor = colorScheme.onBackground,
                        focusedContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        unfocusedContainerColor = colorScheme.surfaceVariant.copy(alpha = 0.1f)
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        focusManager.clearFocus()
                        vm.sendChatMessage()
                    }),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.width(10.dp))

                val canSend = chatState.inputText.isNotBlank() && !chatState.isLoading
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) Brush.linearGradient(listOf(AccentIndigo, Color(0xFF7C3AED)))
                            else Brush.linearGradient(listOf(colorScheme.outline.copy(0.3f), colorScheme.outline.copy(0.3f)))
                        )
                        .clickable(enabled = canSend) {
                            focusManager.clearFocus()
                            vm.sendChatMessage()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage, colorScheme: ColorScheme) {
    val isUser = message.isUser

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(AccentIndigo, Color(0xFF7C3AED)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 280.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 20.dp, topEnd = 20.dp,
                            bottomStart = if (isUser) 20.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 20.dp
                        )
                    )
                    .background(if (isUser) USER_GRADIENT else BOT_GRADIENT)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message.text,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = message.timestamp,
                fontSize = 10.sp,
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(AccentIndigo.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text("👤", fontSize = 16.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun TypingIndicator(colorScheme: ColorScheme) {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(AccentIndigo, Color(0xFF7C3AED)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp))
                .background(BOT_GRADIENT)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(3) { index ->
                    val scale by infiniteTransition.animateFloat(
                        initialValue = 0.6f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(400, delayMillis = index * 120),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot_$index"
                    )
                    Box(
                        modifier = Modifier
                            .size((6 * scale).dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.7f))
                    )
                }
            }
        }
    }
}