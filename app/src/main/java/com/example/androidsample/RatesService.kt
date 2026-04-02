package com.example.androidsample

import android.app.Service
import android.content.Intent
import android.os.IBinder
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import androidx.core.content.edit


class RatesService : Service() {

    companion object {
        const val ACTION_RATES_UPDATED = "com.example.androidsample.RATES_UPDATED"

        const val EXTRA_EUR_RATE = "extra_eur_rate"
        const val EXTRA_GBP_RATE = "extra_gbp_rate"
        const val EXTRA_ERROR = "extra_error"

        private const val PREFS_NAME = "rates_prefs"
        private const val KEY_EUR = "eur_rate"
        private const val KEY_GBP = "gbp_rate"
        private const val KEY_UPDATED_AT = "updated_at"
    }

    private val executor = Executors.newSingleThreadExecutor()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        executor.execute {
            val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

            try {
                // Public API example (USD base). Returns JSON with rates including EUR and GBP.
                val url = URL("https://open.er-api.com/v6/latest/USD")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                }

                val responseText = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()

                val json = JSONObject(responseText)

                // Basic validation (many APIs include a "result" field, but we keep it resilient)
                val rates = json.getJSONObject("rates")
                val eur = rates.getDouble("EUR").toFloat()
                val gbp = rates.getDouble("GBP").toFloat()

                // Data Storage: save rates + last updated time
                prefs.edit {
                    putFloat(KEY_EUR, eur)
                    putFloat(KEY_GBP, gbp)
                    putLong(KEY_UPDATED_AT, System.currentTimeMillis())
                }

                // Broadcast: notify app UI (restricted to this app)
                val broadcast = Intent(ACTION_RATES_UPDATED).apply {
                    setPackage(packageName)
                    putExtra(EXTRA_EUR_RATE, eur)
                    putExtra(EXTRA_GBP_RATE, gbp)
                }
                sendBroadcast(broadcast)

            } catch (e: Exception) {
                val broadcast = Intent(ACTION_RATES_UPDATED).apply {
                    setPackage(packageName)
                    putExtra(EXTRA_ERROR, e.message ?: "Unknown error")
                }
                sendBroadcast(broadcast)
            } finally {
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdown()
    }
}
