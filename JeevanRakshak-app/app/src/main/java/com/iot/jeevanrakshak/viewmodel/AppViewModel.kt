package com.iot.jeevanrakshak.viewmodel

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.iot.jeevanrakshak.data.firebase.AuthRepository
import com.iot.jeevanrakshak.data.firebase.FirestoreRepository
import com.iot.jeevanrakshak.data.firebase.ThingSpeakRepository
import com.iot.jeevanrakshak.data.model.Reading
import com.iot.jeevanrakshak.data.model.predict
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Properties
import javax.mail.*
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

import org.json.JSONArray
import org.json.JSONObject

enum class ThemeMode { LIGHT, DARK, SYSTEM }

data class AuthState(
    val user: FirebaseUser? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val themeMode: ThemeMode = ThemeMode.DARK
)

data class DashboardState(
    val readings: List<Reading> = emptyList(),
    val isDemo: Boolean = true,
    val isSyncing: Boolean = false,
    val thingSpeakChannelId: String = "",
    val thingSpeakApiKey: String = "",
    val isFallAlertActive: Boolean = false,
    val fallCountDown: Int = 10,
    val error: String? = null
)

data class ManualEntryState(
    val hr: String = "",
    val spo2: String = "",
    val temp: String = "",
    val sbp: String = "",
    val dbp: String = "",
    val activityLevel: String = "Moderate",
    val isLoading: Boolean = false,
    val success: Boolean = false,
    val error: String? = null
)

data class ChatMessage(
    val id: String = System.currentTimeMillis().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
)

data class ChatState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            text = "\ud83d\udc4b Hi! I'm JeevanRakshak AI, your multilingual health assistant. I can help you understand your vitals, answer health questions, and provide wellness guidance.\n\nSelect a language above or just ask me anything!",
            isUser = false
        )
    ),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val selectedLanguage: String = "English"
)

class AppViewModel : ViewModel() {

    // ── Auth ─────────────────────────────────────────────────────────────────
    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // ── Dashboard ─────────────────────────────────────────────────────────────
    private val _dashState = MutableStateFlow(DashboardState())
    val dashState: StateFlow<DashboardState> = _dashState.asStateFlow()

    // ── Manual Entry ─────────────────────────────────────────────────────────
    private val _manualState = MutableStateFlow(ManualEntryState())
    val manualState: StateFlow<ManualEntryState> = _manualState.asStateFlow()

    // ── Chatbot ──────────────────────────────────────────────────────────────
    private val _chatState = MutableStateFlow(ChatState())
    val chatState: StateFlow<ChatState> = _chatState.asStateFlow()

    private var readingsJob: Job? = null
    private var pollJob: Job? = null
    private var fallTimerJob: Job? = null

    init {
        checkAuth()
    }

    private fun checkAuth() {
        val user = AuthRepository.currentUser
        _authState.value = AuthState(user = user, isLoading = false)
        if (user != null) startListeningToReadings(user.uid)
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            try {
                AuthRepository.login(email, password)
                val user = AuthRepository.currentUser
                _authState.value = AuthState(user = user, isLoading = false)
                user?.uid?.let { startListeningToReadings(it) }
                onSuccess()
            } catch (e: Exception) {
                val msg = when {
                    e.message?.contains("invalid-credential") == true ||
                    e.message?.contains("wrong-password") == true -> "Incorrect email or password."
                    e.message?.contains("user-not-found") == true -> "No account found with this email."
                    else -> "Login failed. Please try again."
                }
                _authState.value = _authState.value.copy(isLoading = false, error = msg)
            }
        }
    }

    fun register(email: String, password: String, name: String, phone: String, familyEmail: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            try {
                AuthRepository.register(email, password, name)
                val user = AuthRepository.currentUser
                if (user != null) {
                    FirestoreRepository.saveUserData(user.uid, mapOf(
                        "phone" to phone,
                        "familyEmail" to familyEmail,
                        "name" to name,
                        "email" to email
                    ))
                }
                _authState.value = AuthState(user = user, isLoading = false)
                user?.uid?.let { startListeningToReadings(it) }
                onSuccess()
            } catch (e: Exception) {
                val msg = when {
                    e.message?.contains("email-already-in-use") == true -> "This email is already registered."
                    e.message?.contains("invalid-email") == true -> "Please enter a valid email address."
                    else -> "Registration failed. Please try again."
                }
                _authState.value = _authState.value.copy(isLoading = false, error = msg)
            }
        }
    }

    fun signInWithGoogle(idToken: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            try {
                AuthRepository.signInWithGoogle(idToken)
                val user = AuthRepository.currentUser
                if (user != null) {
                    // Initialize user record if not exists
                    try {
                        val existing = FirestoreRepository.getUserData(user.uid)
                        if (existing == null) {
                            FirestoreRepository.saveUserData(user.uid, mapOf(
                                "name" to (user.displayName ?: "New User"),
                                "email" to (user.email ?: ""),
                                "phone" to "",
                                "familyEmail" to ""
                            ))
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                _authState.value = AuthState(user = user, isLoading = false)
                user?.uid?.let { startListeningToReadings(it) }
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
                val msg = when {
                    e.message?.contains("canceled") == true -> "Sign-in canceled."
                    e.message?.contains("network-error") == true -> "Network error. Check your connection."
                    else -> "Google sign-in failed."
                }
                _authState.value = _authState.value.copy(isLoading = false, error = msg)
            }
        }
    }

    fun logout() {
        readingsJob?.cancel()
        pollJob?.cancel()
        fallTimerJob?.cancel()
        AuthRepository.logout()
        _authState.value = AuthState(user = null, isLoading = false)
        _dashState.value = DashboardState(readings = getDemoReadings(), isDemo = true)
    }

    fun clearAuthError() {
        _authState.value = _authState.value.copy(error = null)
    }

    fun setTheme(mode: ThemeMode) {
        _authState.value = _authState.value.copy(themeMode = mode)
    }

    fun updateUserProfile(name: String, familyEmail: String, phone: String) {
        val uid = _authState.value.user?.uid ?: return
        viewModelScope.launch {
            try {
                FirestoreRepository.saveUserData(uid, mapOf(
                    "name" to name,
                    "familyEmail" to familyEmail,
                    "phone" to phone
                ))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // ── Dashboard ─────────────────────────────────────────────────────────────
    private fun startListeningToReadings(uid: String) {
        readingsJob?.cancel()
        readingsJob = viewModelScope.launch {
            FirestoreRepository.getReadingsFlow(uid).collect { readings ->
                if (readings.isNotEmpty()) {
                    _dashState.value = _dashState.value.copy(readings = readings, isDemo = false)
                    
                    // Fall Detection Check
                    val latest = readings.first()
                    if (latest.prediction.fallProb > 0.70f && !_dashState.value.isFallAlertActive) {
                        triggerFallAlert()
                    }
                } else {
                    _dashState.value = _dashState.value.copy(readings = getDemoReadings(), isDemo = true)
                }
            }
        }
        // Load ts config
        viewModelScope.launch {
            try {
                val userData = FirestoreRepository.getUserData(uid)
                val chId = userData?.get("thingSpeakChannelId") as? String ?: ""
                val key = userData?.get("thingSpeakApiKey") as? String ?: ""
                _dashState.value = _dashState.value.copy(thingSpeakChannelId = chId, thingSpeakApiKey = key)
                if (chId.isNotBlank()) startThingSpeakPolling(uid, chId, key)
            } catch (_: Exception) {}
        }
    }

    private fun startThingSpeakPolling(uid: String, channelId: String, apiKey: String) {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (isActive) {
                syncThingSpeak(uid, channelId, apiKey)
                delay(15_000)
            }
        }
    }

    fun syncThingSpeak() {
        val uid = AuthRepository.currentUser?.uid ?: return
        val ch = _dashState.value.thingSpeakChannelId
        val key = _dashState.value.thingSpeakApiKey
        if (ch.isBlank()) return
        syncThingSpeak(uid, ch, key)
    }

    private fun syncThingSpeak(uid: String, channelId: String, apiKey: String) {
        viewModelScope.launch {
            _dashState.value = _dashState.value.copy(isSyncing = true)
            try {
                val data = ThingSpeakRepository.fetchLatestReading(channelId, apiKey)
                if (data != null) {
                    FirestoreRepository.saveReading(
                        uid = uid,
                        hr = data["hr"] ?: 0f, spo2 = data["spo2"] ?: 0f,
                        temp = data["temp"] ?: 0f, sbp = data["sbp"] ?: 0f,
                        dbp = data["dbp"] ?: 0f, lat = (data["lat"] ?: 0f).toDouble(),
                        lng = (data["lng"] ?: 0f).toDouble(), source = "iot"
                    )
                }
            } catch (_: Exception) {}
            finally { _dashState.value = _dashState.value.copy(isSyncing = false) }
        }
    }

    // ── Fall Alert ───────────────────────────────────────────────────────────
    private fun triggerFallAlert() {
        _dashState.value = _dashState.value.copy(isFallAlertActive = true, fallCountDown = 10)
        fallTimerJob?.cancel()
        fallTimerJob = viewModelScope.launch {
            while (_dashState.value.fallCountDown > 0) {
                delay(1000)
                _dashState.value = _dashState.value.copy(fallCountDown = _dashState.value.fallCountDown - 1)
            }
            // If we reached 0, send critical alert
            sendFallAlertEmail()
            _dashState.value = _dashState.value.copy(isFallAlertActive = false)
        }
    }

    fun acknowledgeFall() {
        fallTimerJob?.cancel()
        _dashState.value = _dashState.value.copy(isFallAlertActive = false)
    }

    private fun sendFallAlertEmail() {
        val user = _authState.value.user ?: return
        val latest = _dashState.value.readings.firstOrNull() ?: return
        
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val userData = FirestoreRepository.getUserData(user.uid)
                val familyEmail = userData?.get("familyEmail") as? String ?: ""
                val userName = userData?.get("name") as? String ?: user.displayName ?: "User"
                val timeNow = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

                // 1. Direct Email Attempt (JavaMail - The "Nodemailer" way for Android)
                try {
                    val props = Properties()
                    props["mail.smtp.host"] = "smtp.gmail.com"
                    props["mail.smtp.socketFactory.port"] = "465"
                    props["mail.smtp.socketFactory.class"] = "javax.net.ssl.SSLSocketFactory"
                    props["mail.smtp.auth"] = "true"
                    props["mail.smtp.port"] = "465"

                    val session = Session.getInstance(props, object : Authenticator() {
                        override fun getPasswordAuthentication(): PasswordAuthentication {
                            // Using the credentials found in .env.local
                            return PasswordAuthentication("anubhabmishra2006@gmail.com", "ttoe bizh ewph mlpd")
                        }
                    })

                    val mm = MimeMessage(session)
                    mm.setFrom(InternetAddress("anubhabmishra2006@gmail.com", "JeevanRakshak Alert"))
                    mm.addRecipient(Message.RecipientType.TO, InternetAddress(user.email ?: "anubhabmishra2006@gmail.com"))
                    if (familyEmail.isNotBlank()) {
                        mm.addRecipient(Message.RecipientType.TO, InternetAddress(familyEmail))
                    }
                    mm.subject = "🚨 URGENT: Critical Health Alert for $userName"
                    
                    val htmlContent = """
                        <div style="font-family: sans-serif; padding: 20px; background-color: #f8f9fc; border-radius: 8px; max-width: 500px; margin: auto; border: 1px solid #e1e7f0;">
                          <h2 style="color: #f43f5e; margin-bottom: 20px;">🚨 Critical Health Alert</h2>
                          <div style="background: white; padding: 15px; border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05);">
                            <p style="margin: 8px 0;"><strong>Patient:</strong> $userName</p>
                            <p style="margin: 8px 0;"><strong>Condition Detected:</strong> Fall Detected (High Probability)</p>
                            <p style="margin: 8px 0;"><strong>Risk Score:</strong> ${latest.prediction.riskScore}/10</p>
                            <p style="margin: 8px 0;"><strong>Time:</strong> $timeNow</p>
                          </div>
                          <hr style="border: none; border-top: 1px solid #d1d5db; margin: 20px 0;" />
                          <p style="color: #64748b; font-size: 13px; line-height: 1.6;">
                            This is an automated alert generated by the <strong>JeevanRakshak Smart Health Monitoring Dashboard</strong>. 
                            Please check on the patient immediately or call emergency services if required.
                          </p>
                          <div style="margin-top: 20px; text-align: center; font-size: 11px; color: #94a3b8;">
                            &copy; 2026 JeevanRakshak IoT. All rights reserved.
                          </div>
                        </div>
                    """.trimIndent()

                    mm.setContent(htmlContent, "text/html; charset=utf-8")

                    Transport.send(mm)
                    println("FALL ALERT: Direct email sent successfully!")
                    return@launch // Success, no need for API fallback
                } catch (emailEx: Exception) {
                    println("FALL ALERT: Direct email failed, falling back to API: ${emailEx.message}")
                    emailEx.printStackTrace()
                }

                // 2. Fallback to Web API
                val url = URL("https://jeevanrakshak-iot.vercel.app/api/send-alert")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("Accept", "application/json")
                conn.connectTimeout = 10000
                conn.readTimeout = 10000
                conn.doOutput = true
                
                val json = """
                    {
                      "userName": "$userName",
                      "userEmail": "${user.email}",
                      "familyEmail": "$familyEmail",
                      "condition": "Fall Detected (High Probability)",
                      "riskScore": ${latest.prediction.riskScore},
                      "time": "$timeNow"
                    }
                """.trimIndent()
                
                conn.outputStream.use { it.write(json.toByteArray()) }
                val responseCode = conn.responseCode
                println("FALL ALERT: API fallback response code `$responseCode`")
            } catch (e: Exception) {
                println("FALL ALERT: Total failure in email system:")
                e.printStackTrace()
            }
        }
    }

    fun exportHealthReport(period: String) {
        val user = _authState.value.user ?: return
        val currentReadings = _dashState.value.readings
        
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val userData = FirestoreRepository.getUserData(user.uid)
                val userName = userData?.get("name") as? String ?: user.displayName ?: "User"
                val dateNow = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                val timeNow = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

                // 1. Generate CSV Data
                val csvHeader = "Report Generated by JeevanRakshak - Smart Health Monitoring\n" +
                                "Patient Name:, $userName\n" +
                                "Date Generated:, $dateNow\n\n" +
                                "Time,Heart Rate (bpm),SpO2 (%),Temperature (F),Systolic BP,Diastolic BP,Condition,Risk Score,Source\n"
                                
                val csvRows = currentReadings.joinToString("\n") { r ->
                    val rTime = r.timestamp?.toDate()?.let { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(it) } ?: ""
                    "$rTime,${r.hr},${r.spo2},${r.temp},${r.sbp},${r.dbp},${r.prediction.condition},${r.prediction.riskScore},${r.source}"
                }
                val fullCsv = csvHeader + csvRows

                // 2. Generate Chart URL (QuickChart)
                val chartData = currentReadings.take(10).reversed()
                val labels = chartData.map { "'${it.timestamp?.toDate()?.let { d -> SimpleDateFormat("HH:mm", Locale.getDefault()).format(d) } ?: ""}'" }
                val hrVals = chartData.map { it.hr }
                val spo2Vals = chartData.map { it.spo2 }
                val sbpVals = chartData.map { it.sbp }
                val tempVals = chartData.map { it.temp }

                val chartUrl = "https://quickchart.io/chart?width=500&height=300&c=" + java.net.URLEncoder.encode("""
                    {
                      type: 'line',
                      data: {
                        labels: [${labels.joinToString(",")}],
                        datasets: [
                          { label: 'Heart Rate', data: [${hrVals.joinToString(",")}], borderColor: 'rgb(244, 63, 94)', fill: false, tension: 0.4 },
                          { label: 'SpO2', data: [${spo2Vals.joinToString(",")}], borderColor: 'rgb(14, 165, 233)', fill: false, tension: 0.4 },
                          { label: 'Sys BP', data: [${sbpVals.joinToString(",")}], borderColor: 'rgb(139, 92, 246)', fill: false, tension: 0.4 },
                          { label: 'Temp', data: [${tempVals.joinToString(",")}], borderColor: 'rgb(234, 179, 8)', fill: false, tension: 0.4 }
                        ]
                      },
                      options: {
                        plugins: { title: { display: true, text: 'Vitals Timeline ($period)' } },
                        scales: { y: { suggestedMin: 40, suggestedMax: 140 } }
                      }
                    }
                """.trimIndent(), "UTF-8")

                // 3. Prepare Email
                val props = Properties()
                props["mail.smtp.host"] = "smtp.gmail.com"
                props["mail.smtp.socketFactory.port"] = "465"
                props["mail.smtp.socketFactory.class"] = "javax.net.ssl.SSLSocketFactory"
                props["mail.smtp.auth"] = "true"
                props["mail.smtp.port"] = "465"

                val session = Session.getInstance(props, object : Authenticator() {
                    override fun getPasswordAuthentication(): PasswordAuthentication {
                        return PasswordAuthentication("anubhabmishra2006@gmail.com", "ttoe bizh ewph mlpd")
                    }
                })

                val message = MimeMessage(session)
                message.setFrom(InternetAddress("anubhabmishra2006@gmail.com", "JeevanRakshak Reports"))
                message.addRecipient(Message.RecipientType.TO, InternetAddress(user.email ?: "anubhabmishra2006@gmail.com"))
                message.subject = "📊 Healthcare Data Export: $userName ($period)"

                // Multi-part for attachment
                val multipart = javax.mail.internet.MimeMultipart()

                // HTML Part
                val htmlPart = javax.mail.internet.MimeBodyPart()
                val htmlContent = """
                    <div style="font-family: sans-serif; padding: 20px; background-color: #f1f5f9; border-radius: 12px; max-width: 600px; margin: auto;">
                      <h2 style="color: #2563eb; margin-bottom: 8px;">Healthcare Data Export</h2>
                      <p style="color: #475569; margin-bottom: 24px;">Hello <strong>$userName</strong>,<br/>Your requested health report for the <strong>$period</strong> period has been successfully generated by <strong>JeevanRakshak</strong>.</p>
                      
                      <div style="background: #1e293b; color: white; padding: 20px; border-radius: 12px; margin-bottom: 24px;">
                        <h3 style="margin-top: 0; color: #94a3b8; font-size: 16px;">Vitals Trend Graph</h3>
                        <img src="$chartUrl" style="width: 100%; border-radius: 8px; margin-top: 12px;" alt="Vitals Trend Graph" />
                      </div>

                      <p style="color: #475569; font-size: 14px; line-height: 1.6;">
                        We have also attached your complete, detailed vitals log as a secure CSV file. This file can be securely shared with your primary care physician.
                      </p>
                      
                      <hr style="border: none; border-top: 1px solid #cbd5e1; margin: 24px 0;" />
                      <p style="color: #64748b; font-size: 13px;">
                        Stay Healthy,<br/><strong>The JeevanRakshak Team</strong>
                      </p>
                    </div>
                """.trimIndent()
                htmlPart.setContent(htmlContent, "text/html; charset=utf-8")
                multipart.addBodyPart(htmlPart)

                // CSV Attachment Part
                val csvPart = javax.mail.internet.MimeBodyPart()
                val source = javax.mail.util.ByteArrayDataSource(fullCsv.toByteArray(), "text/csv")
                csvPart.dataHandler = javax.activation.DataHandler(source)
                csvPart.fileName = "JeevanRakshak_Report_${dateNow.replace("/", "_")}.csv"
                multipart.addBodyPart(csvPart)

                message.setContent(multipart)
                Transport.send(message)
                println("REPORT EXPORT: Email with attachment sent successfully!")

            } catch (e: Exception) {
                println("REPORT EXPORT: Failed to send report:")
                e.printStackTrace()
            }
        }
    }

    // ── Chatbot ──────────────────────────────────────────────────────────────
    fun updateChatInput(text: String) {
        _chatState.value = _chatState.value.copy(inputText = text)
    }

    fun setChatLanguage(language: String) {
        _chatState.value = _chatState.value.copy(selectedLanguage = language)
    }

    fun clearChat() {
        _chatState.value = ChatState(selectedLanguage = _chatState.value.selectedLanguage)
    }

    fun sendChatMessage() {
        val input = _chatState.value.inputText.trim()
        if (input.isBlank() || _chatState.value.isLoading) return

        val language = _chatState.value.selectedLanguage
        val latest = _dashState.value.readings.firstOrNull()
        val vitalsContext = if (latest != null) {
            "Patient's latest vitals: HR=${latest.hr.toInt()} bpm, SpO2=${latest.spo2.toInt()}%, Temp=${latest.temp}°F, BP=${latest.sbp.toInt()}/${latest.dbp.toInt()} mmHg, Condition=${latest.prediction.condition}, Risk Score=${latest.prediction.riskScore}/10."
        } else {
            "No patient vitals data available yet."
        }

        val userMsg = ChatMessage(text = input, isUser = true)
        _chatState.value = _chatState.value.copy(
            messages = _chatState.value.messages + userMsg,
            inputText = "",
            isLoading = true
        )

        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val systemPrompt = """You are JeevanRakshak AI, a friendly multilingual health assistant for the JeevanRakshak Smart Health Monitoring app.
You help patients understand their vital signs, answer health questions, and provide wellness advice.
$vitalsContext
IMPORTANT: Always respond in $language language. Be warm, empathetic, and professional. Keep replies concise and easy to understand."""

                // OpenAI Chat Completions API format
                val requestBody = JSONObject().apply {
                    put("model", "gpt-4o-mini")
                    put("messages", JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "system")
                            put("content", systemPrompt)
                        })
                        put(JSONObject().apply {
                            put("role", "user")
                            put("content", input)
                        })
                    })
                    put("max_tokens", 512)
                    put("temperature", 0.7)
                }.toString()

                val apiKey = ""
                if (apiKey.isBlank()) {
                    val botMsg = ChatMessage(
                        text = "\u274c AI service is not configured. Add your API key in app configuration.",
                        isUser = false
                    )
                    _chatState.value = _chatState.value.copy(
                        messages = _chatState.value.messages + botMsg,
                        isLoading = false
                    )
                    return@launch
                }
                val url = URL("https://api.openai.com/v1/chat/completions")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("Authorization", "Bearer $apiKey")
                conn.connectTimeout = 20000
                conn.readTimeout = 20000
                conn.doOutput = true
                conn.outputStream.use { it.write(requestBody.toByteArray()) }

                val responseCode = conn.responseCode
                val responseText = if (responseCode in 200..299) {
                    conn.inputStream.bufferedReader().readText()
                } else {
                    conn.errorStream?.bufferedReader()?.readText() ?: ""
                }

                println("CHATBOT: Response code=$responseCode")

                val reply = if (responseCode in 200..299) {
                    val json = JSONObject(responseText)
                    json.getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content")
                } else {
                    val errorMsg = runCatching {
                        JSONObject(responseText).getJSONObject("error").getString("message")
                    }.getOrElse { "Unknown error (HTTP $responseCode)" }
                    "\u274c API Error: $errorMsg"
                }

                val botMsg = ChatMessage(text = reply, isUser = false)
                _chatState.value = _chatState.value.copy(
                    messages = _chatState.value.messages + botMsg,
                    isLoading = false
                )
            } catch (e: Exception) {
                val errMsg = ChatMessage(text = "\u274c Connection error: ${e.message}. Please check your internet and try again.", isUser = false)
                _chatState.value = _chatState.value.copy(
                    messages = _chatState.value.messages + errMsg,
                    isLoading = false
                )
            }
        }
    }

    // ── Manual Entry ─────────────────────────────────────────────────────────
    fun updateManualField(field: String, value: String) {
        _manualState.value = when (field) {
            "hr" -> _manualState.value.copy(hr = value)
            "spo2" -> _manualState.value.copy(spo2 = value)
            "temp" -> _manualState.value.copy(temp = value)
            "sbp" -> _manualState.value.copy(sbp = value)
            "dbp" -> _manualState.value.copy(dbp = value)
            "activityLevel" -> _manualState.value.copy(activityLevel = value)
            else -> _manualState.value
        }
    }

    fun submitManualEntry(onSuccess: () -> Unit) {
        val uid = AuthRepository.currentUser?.uid ?: return
        val state = _manualState.value
        viewModelScope.launch {
            _manualState.value = state.copy(isLoading = true, error = null)
            try {
                val hr = state.hr.toFloatOrNull() ?: throw Exception("Invalid HR")
                val spo2 = state.spo2.toFloatOrNull() ?: throw Exception("Invalid SpO₂")
                val temp = state.temp.toFloatOrNull() ?: throw Exception("Invalid Temp")
                val sbp = state.sbp.toFloatOrNull() ?: throw Exception("Invalid SBP")
                val dbp = state.dbp.toFloatOrNull() ?: throw Exception("Invalid DBP")
                FirestoreRepository.saveReading(uid, hr, spo2, temp, sbp, dbp,
                    activityLevel = state.activityLevel, source = "manual")
                _manualState.value = ManualEntryState(success = true)
                onSuccess()
            } catch (e: Exception) {
                _manualState.value = state.copy(isLoading = false, error = e.message ?: "Entry failed")
            }
        }
    }

    fun resetManualEntry() {
        _manualState.value = ManualEntryState()
    }

    // ── Demo data ─────────────────────────────────────────────────────────────
    private fun getDemoReadings(): List<Reading> {
        return (0 until 20).map { i ->
            val hr = 70f + (kotlin.math.sin(i * 0.5) * 10).toFloat()
            val spo2 = 97f + (kotlin.math.sin(i * 0.3) * 1.5).toFloat()
            val temp = 98.4f + (kotlin.math.sin(i * 0.2) * 0.5).toFloat()
            val sbp = 116f + (kotlin.math.sin(i * 0.4) * 8).toFloat()
            val dbp = 76f + (kotlin.math.sin(i * 0.4) * 5).toFloat()
            Reading(
                id = "demo_$i", hr = hr, spo2 = spo2, temp = temp, sbp = sbp, dbp = dbp,
                lat = 23.0225, lng = 72.5714, source = "iot",
                prediction = predict(hr, spo2, temp, sbp, dbp)
            )
        }
    }
}