package com.iot.jeevanrakshak.data.firebase

import android.util.Log
import com.iot.jeevanrakshak.data.model.Reading
import com.iot.jeevanrakshak.data.model.predict
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

// ThingSpeak channel config (mirrors web .env NEXT_PUBLIC_THINGSPEAK_*)
// Users configure their channel via profile → ThingSpeak settings in Firestore
object ThingSpeakRepository {
    suspend fun fetchLatestReading(channelId: String, apiKey: String): Map<String, Float>? {
        return withContext(Dispatchers.IO) {
            try {
                val url = "https://api.thingspeak.com/channels/$channelId/feeds.json?api_key=$apiKey&results=1"
                val json = JSONObject(URL(url).readText())
                val feeds = json.getJSONArray("feeds")
                if (feeds.length() == 0) return@withContext null
                val feed = feeds.getJSONObject(0)
                mapOf<String, Float>(
                    "hr"   to (feed.optString("field1", "0").toFloatOrNull() ?: 0f),
                    "spo2" to (feed.optString("field2", "0").toFloatOrNull() ?: 0f),
                    "temp" to (feed.optString("field3", "0").toFloatOrNull() ?: 0f),
                    "sbp"  to (feed.optString("field4", "0").toFloatOrNull() ?: 0f),
                    "dbp"  to (feed.optString("field5", "0").toFloatOrNull() ?: 0f),
                    "lat"  to (feed.optString("field7", "0").toFloatOrNull() ?: 0f),
                    "lng"  to (feed.optString("field8", "0").toFloatOrNull() ?: 0f)
                )
            } catch (e: Exception) {
                Log.e("ThingSpeak", "Fetch error: ${e.message}")
                null
            }
        }
    }
}
