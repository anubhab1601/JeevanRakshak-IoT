package com.iot.jeevanrakshak.data.model

// ── ML Prediction Engine (mirrors web app's predict.ts) ─────────────────────

private fun hrStatus(v: Float): String =
    if (v < 45 || v > 140) "critical" else if (v < 60 || v > 110) "warning" else "normal"

private fun spo2Status(v: Float): String =
    if (v < 90) "critical" else if (v < 95) "warning" else "normal"

private fun tempStatus(v: Float): String =
    if (v < 95 || v > 103) "critical" else if (v < 97 || v > 100.4f) "warning" else "normal"

private fun bpStatus(sbp: Float, dbp: Float): String =
    when {
        sbp > 180 || dbp > 120 || sbp < 80 || dbp < 50 -> "critical"
        sbp > 140 || dbp > 90 || sbp < 90 || dbp < 60 -> "warning"
        else -> "normal"
    }

fun predict(hr: Float, spo2: Float, temp: Float, sbp: Float, dbp: Float, activityLevel: String = "Moderate"): Prediction {
    val pp = sbp - dbp
    val map = (dbp + pp / 3).toInt()

    // Risk Score
    var riskScore = 0
    if (hr > 110 || hr < 55) riskScore += 2
    if (spo2 < 90) riskScore += 3 else if (spo2 < 95) riskScore += 1
    if (temp > 103 || temp < 95) riskScore += 2
    if (sbp > 160 || sbp < 90) riskScore += 2
    riskScore = minOf(riskScore, 10)

    // Fall Probability
    var fallProb = 0.03f
    if (hr > 110 || hr < 55) fallProb += 0.20f
    if (spo2 < 90) fallProb += 0.30f else if (spo2 < 95) fallProb += 0.12f
    if (temp < 96) fallProb += 0.22f
    if (sbp < 90 || dbp < 60) fallProb += 0.28f
    if (riskScore >= 6) fallProb += 0.15f
    if (activityLevel == "Sedentary") fallProb += 0.08f
    if (activityLevel == "Highly Active") fallProb += 0.06f
    fallProb = fallProb.coerceIn(0.01f, 0.99f)

    // Health Condition (13-class)
    val (condition, conditionConf) = when {
        spo2 < 88 -> "Hypoxia" to 0.96f
        temp > 103 -> "High Fever" to 0.94f
        temp < 95 -> "Hypothermia" to 0.93f
        sbp > 180 || dbp > 120 -> "Hypertensive Crisis" to 0.95f
        hr > 130 -> "Severe Tachycardia" to 0.92f
        hr < 45 -> "Severe Bradycardia" to 0.91f
        spo2 < 92 -> "Respiratory Distress" to 0.88f
        sbp < 80 || dbp < 50 -> "Severe Hypotension" to 0.90f
        temp > 100.4f && hr > 100 -> "Sepsis Risk" to 0.84f
        sbp > 160 || dbp > 100 -> "Hypertension Stage 2" to 0.86f
        hr > 100 -> "Tachycardia" to 0.84f
        hr < 60 -> "Bradycardia" to 0.83f
        sbp > 140 || dbp > 90 -> "Hypertension Stage 1" to 0.82f
        sbp < 90 || dbp < 60 -> "Hypotension" to 0.84f
        spo2 < 95 -> "Low SpO\u2082" to 0.80f
        temp > 100.4f -> "Fever" to 0.83f
        sbp >= 120 && sbp < 130 && dbp < 80 -> "Elevated BP" to 0.76f
        else -> "Normal" to 0.87f
    }

    val alertLevel = when {
        riskScore >= 7 || fallProb > 0.60f -> "high"
        riskScore >= 4 || fallProb > 0.30f -> "moderate"
        else -> "low"
    }

    return Prediction(
        condition = condition,
        conditionConf = conditionConf,
        fallProb = fallProb,
        riskScore = riskScore,
        alertLevel = alertLevel,
        pp = pp.toInt(),
        map = map,
        vitals = VitalStatus(
            hr = hrStatus(hr),
            spo2 = spo2Status(spo2),
            temp = tempStatus(temp),
            bp = bpStatus(sbp, dbp)
        )
    )
}

val CONDITION_COLOR = mapOf(
    "Normal" to 0xFF34d399,
    "Elevated BP" to 0xFFfbbf24,
    "Fever" to 0xFFfbbf24,
    "Low SpO\u2082" to 0xFFf97316,
    "Bradycardia" to 0xFFfbbf24,
    "Tachycardia" to 0xFFfbbf24,
    "Hypotension" to 0xFFf87171,
    "Hypertension Stage 1" to 0xFFf87171,
    "Hypertension Stage 2" to 0xFFef4444,
    "Hypertensive Crisis" to 0xFFdc2626,
    "Severe Bradycardia" to 0xFFdc2626,
    "Severe Tachycardia" to 0xFFdc2626,
    "Severe Hypotension" to 0xFFdc2626,
    "Respiratory Distress" to 0xFFdc2626,
    "Hypothermia" to 0xFFdc2626,
    "High Fever" to 0xFFdc2626,
    "Hypoxia" to 0xFF9333ea,
    "Sepsis Risk" to 0xFF9333ea,
)
