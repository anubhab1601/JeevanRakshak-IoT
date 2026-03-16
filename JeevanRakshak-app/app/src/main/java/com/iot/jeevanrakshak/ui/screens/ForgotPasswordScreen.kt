package com.iot.jeevanrakshak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iot.jeevanrakshak.data.firebase.AuthRepository
import com.iot.jeevanrakshak.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()

    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(80.dp))

        Text(
            text = "JeevanRakshak",
            color = colorScheme.onBackground,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "Reset your access",
            color = colorScheme.primary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            "Account Recovery",
            color = colorScheme.onBackground,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Text(
            "Enter your email to receive a reset link",
            color = colorScheme.onSurfaceVariant,
            fontSize = 15.sp,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (errorMessage != null) {
            Surface(
                color = DangerColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DangerColor.copy(alpha=0.2f))
            ) {
                Text(text = errorMessage!!, color = DangerColor, modifier = Modifier.padding(16.dp), fontSize = 14.sp)
            }
        }
        
        if (successMessage != null) {
            Surface(
                color = SuccessColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SuccessColor.copy(alpha=0.2f))
            ) {
                Text(text = successMessage!!, color = SuccessColor, modifier = Modifier.padding(16.dp), fontSize = 14.sp)
            }
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email address", color = colorScheme.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colorScheme.primary,
                unfocusedBorderColor = colorScheme.outline.copy(alpha=0.3f),
                focusedTextColor = colorScheme.onBackground,
                unfocusedTextColor = colorScheme.onBackground,
                focusedContainerColor = colorScheme.surfaceVariant.copy(alpha=0.2f),
                unfocusedContainerColor = colorScheme.surfaceVariant.copy(alpha=0.1f)
            ),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                errorMessage = null
                successMessage = null
                loading = true
                coroutineScope.launch {
                    try {
                        AuthRepository.sendPasswordReset(email)
                        successMessage = "Password reset email sent."
                    } catch (e: Exception) {
                        errorMessage = "Failed to send reset email. Verify your address."
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
            enabled = !loading && email.isNotBlank()
        ) {
            Text(if (loading) "Sending..." else "Send Reset Link", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            "Back to login",
            color = colorScheme.primary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onBack() }
        )
    }
}
