package com.iot.jeevanrakshak.data.firebase

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.iot.jeevanrakshak.data.model.Prediction
import com.iot.jeevanrakshak.data.model.Reading
import com.iot.jeevanrakshak.data.model.VitalStatus
import com.iot.jeevanrakshak.data.model.predict
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

object FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()

    fun getReadingsFlow(uid: String): Flow<List<Reading>> = callbackFlow {
        val query = db.collection("users").document(uid)
            .collection("readings")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(30)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val readings = snapshot?.documents?.mapNotNull { doc ->
                try {
                    val data = doc.data ?: return@mapNotNull null
                    val predMap = data["prediction"] as? Map<*, *>
                    val vitalsMap = predMap?.get("vitals") as? Map<*, *>
                    val prediction = if (predMap != null) {
                        Prediction(
                            condition = predMap["condition"] as? String ?: "Normal",
                            conditionConf = ((predMap["conditionConf"] as? Number)?.toFloat()) ?: 0.87f,
                            fallProb = ((predMap["fallProb"] as? Number)?.toFloat()) ?: 0.03f,
                            riskScore = ((predMap["riskScore"] as? Number)?.toInt()) ?: 0,
                            alertLevel = predMap["alertLevel"] as? String ?: "low",
                            pp = ((predMap["pp"] as? Number)?.toInt()) ?: 0,
                            map = ((predMap["map"] as? Number)?.toInt()) ?: 0,
                            vitals = VitalStatus(
                                hr = vitalsMap?.get("hr") as? String ?: "normal",
                                spo2 = vitalsMap?.get("spo2") as? String ?: "normal",
                                temp = vitalsMap?.get("temp") as? String ?: "normal",
                                bp = vitalsMap?.get("bp") as? String ?: "normal"
                            )
                        )
                    } else Prediction()

                    Reading(
                        id = doc.id,
                        hr = ((data["hr"] as? Number)?.toFloat()) ?: 0f,
                        spo2 = ((data["spo2"] as? Number)?.toFloat()) ?: 0f,
                        temp = ((data["temp"] as? Number)?.toFloat()) ?: 0f,
                        sbp = ((data["sbp"] as? Number)?.toFloat()) ?: 0f,
                        dbp = ((data["dbp"] as? Number)?.toFloat()) ?: 0f,
                        lat = ((data["lat"] as? Number)?.toDouble()) ?: 0.0,
                        lng = ((data["lng"] as? Number)?.toDouble()) ?: 0.0,
                        activityLevel = data["activityLevel"] as? String ?: "Moderate",
                        source = data["source"] as? String ?: "manual",
                        timestamp = data["timestamp"] as? Timestamp,
                        prediction = prediction
                    )
                } catch (e: Exception) { null }
            } ?: emptyList()
            trySend(readings)
        }
        awaitClose { listener.remove() }
    }

    suspend fun saveReading(uid: String, hr: Float, spo2: Float, temp: Float, sbp: Float, dbp: Float,
                            lat: Double = 0.0, lng: Double = 0.0,
                            activityLevel: String = "Moderate", source: String = "manual") {
        val pred = predict(hr, spo2, temp, sbp, dbp, activityLevel)
        val data = mapOf(
            "hr" to hr, "spo2" to spo2, "temp" to temp, "sbp" to sbp, "dbp" to dbp,
            "lat" to lat, "lng" to lng, "activityLevel" to activityLevel,
            "source" to source, "timestamp" to Timestamp.now(),
            "prediction" to mapOf(
                "condition" to pred.condition,
                "conditionConf" to pred.conditionConf,
                "fallProb" to pred.fallProb,
                "riskScore" to pred.riskScore,
                "alertLevel" to pred.alertLevel,
                "pp" to pred.pp,
                "map" to pred.map,
                "vitals" to mapOf(
                    "hr" to pred.vitals.hr,
                    "spo2" to pred.vitals.spo2,
                    "temp" to pred.vitals.temp,
                    "bp" to pred.vitals.bp
                )
            )
        )
        db.collection("users").document(uid).collection("readings").add(data).await()
    }

    suspend fun getUserData(uid: String): Map<String, Any>? {
        return db.collection("users").document(uid).get().await().data
    }

    suspend fun saveUserData(uid: String, data: Map<String, Any>) {
        db.collection("users").document(uid).set(data, com.google.firebase.firestore.SetOptions.merge()).await()
    }
}
