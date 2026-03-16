package com.iot.jeevanrakshak.data.model

import com.google.firebase.Timestamp

data class VitalStatus(
    val hr: String = "normal",   // "normal" | "warning" | "critical"
    val spo2: String = "normal",
    val temp: String = "normal",
    val bp: String = "normal"
)

data class Prediction(
    val condition: String = "Normal",
    val conditionConf: Float = 0.87f,
    val fallProb: Float = 0.03f,
    val riskScore: Int = 0,
    val alertLevel: String = "low",   // "low" | "moderate" | "high"
    val pp: Int = 0,
    val map: Int = 0,
    val vitals: VitalStatus = VitalStatus()
)

data class Reading(
    val id: String = "",
    val hr: Float = 0f,
    val spo2: Float = 0f,
    val temp: Float = 0f,
    val sbp: Float = 0f,
    val dbp: Float = 0f,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val activityLevel: String = "Moderate",
    val source: String = "manual",   // "iot" | "manual"
    val timestamp: Timestamp? = null,
    val prediction: Prediction = Prediction()
)
