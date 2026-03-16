package com.iot.jeevanrakshak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.iot.jeevanrakshak.R
import com.iot.jeevanrakshak.ui.theme.*
import com.iot.jeevanrakshak.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    vm: AppViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit
) {
    val authState by vm.authState.collectAsState()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var familyEmail by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    val scrollState = rememberScrollState()

    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .padding(24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))

        Text(
            text = "JeevanRakshak",
            color = colorScheme.onBackground,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "Create your health profile",
            color = colorScheme.primary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            "Get Started Free",
            color = colorScheme.onBackground,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Text(
            "Enter your details to register",
            color = colorScheme.onSurfaceVariant,
            fontSize = 15.sp,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(32.dp))

        if (authState.error != null) {
            Surface(
                color = DangerColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DangerColor.copy(alpha=0.2f))
            ) {
                Text(
                    text = authState.error!!,
                    color = DangerColor,
                    modifier = Modifier.padding(16.dp),
                    fontSize = 14.sp
                )
            }
        }

        // Google Button at Top
        OutlinedButton(
            onClick = {
                coroutineScope.launch {
                    try {
                        val credentialManager = CredentialManager.create(context)
                        val googleIdOption = GetGoogleIdOption.Builder()
                            .setFilterByAuthorizedAccounts(false)
                            .setServerClientId(context.getString(R.string.default_web_client_id))
                            .setAutoSelectEnabled(true)
                            .build()
                        val request = GetCredentialRequest.Builder()
                            .addCredentialOption(googleIdOption)
                            .build()
                        val result = credentialManager.getCredential(context, request)
                        val credential = result.credential
                        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                            vm.signInWithGoogle(googleIdTokenCredential.idToken, onRegisterSuccess)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.onBackground),
            border = androidx.compose.foundation.BorderStroke(1.dp, colorScheme.outline.copy(alpha=0.3f)),
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            enabled = !authState.isLoading
        ) {
            Text(if (authState.isLoading) "Connecting..." else "Sign up with Google", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = colorScheme.outline.copy(alpha=0.2f))
            Text(" or register with details ", color = colorScheme.onSurfaceVariant, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 8.dp))
            HorizontalDivider(modifier = Modifier.weight(1f), color = colorScheme.outline.copy(alpha=0.2f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        RegisterField(value = name, onValueChange = { name = it }, label = "Full Name", placeholder = "John Doe")
        Spacer(modifier = Modifier.height(16.dp))
        RegisterField(value = email, onValueChange = { email = it }, label = "Email Address", placeholder = "john@example.com")
        Spacer(modifier = Modifier.height(16.dp))
        RegisterField(value = phone, onValueChange = { phone = it }, label = "Phone Number", placeholder = "+1 234 567 890")
        Spacer(modifier = Modifier.height(16.dp))
        RegisterField(value = familyEmail, onValueChange = { familyEmail = it }, label = "Family Email (Emergency)", placeholder = "family@example.com")
        Spacer(modifier = Modifier.height(16.dp))
        RegisterField(value = password, onValueChange = { password = it }, label = "Password", placeholder = "••••••••", isPassword = true)

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { vm.register(email, password, name, phone, familyEmail, onRegisterSuccess) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
            enabled = !authState.isLoading && email.isNotBlank() && password.isNotBlank() && name.isNotBlank()
        ) {
            Text(if (authState.isLoading) "Creating account..." else "Create Account", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Already have an account? ", color = colorScheme.onSurfaceVariant, fontSize = 14.sp)
            Text(
                "Sign In",
                color = colorScheme.primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun RegisterField(value: String, onValueChange: (String) -> Unit, label: String, placeholder: String, isPassword: Boolean = false) {
    val colorScheme = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = colorScheme.onSurfaceVariant) },
        placeholder = { Text(placeholder, color = colorScheme.onSurfaceVariant.copy(alpha=0.5f), fontSize = 14.sp) },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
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
}
