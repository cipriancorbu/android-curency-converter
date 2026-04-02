package com.example.androidsample

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale
import androidx.core.content.edit



class MainActivity : AppCompatActivity() {

    private lateinit var dollarText: EditText
    private lateinit var resultText: TextView
    private lateinit var buttonEur: Button
    private lateinit var buttonGbp: Button
    private lateinit var buttonReset: Button
    private lateinit var buttonNext: Button

    // NEW (Networking + Service)
    private lateinit var buttonRefreshRates: Button
    private lateinit var ratesStatusText: TextView

    // Rates (mutable so they can be updated)
    private var eurRate = 0.85f
    private var gbpRate = 0.78f

    // Saved state key
    private val keyResult = "savedResult"

    // SharedPreferences keys
    private val prefsName = "rates_prefs"
    private val keyEur = "eur_rate"
    private val keyGbp = "gbp_rate"

    // Receiver that gets updates from RatesService
    private val ratesReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {

            val error = intent.getStringExtra(RatesService.EXTRA_ERROR)
            if (!error.isNullOrBlank()) {
                ratesStatusText.text = getString(R.string.network_error)
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.network_error),
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            eurRate = intent.getFloatExtra(RatesService.EXTRA_EUR_RATE, eurRate)
            gbpRate = intent.getFloatExtra(RatesService.EXTRA_GBP_RATE, gbpRate)
            ratesStatusText.text = getString(
                R.string.rates_updated_format,
                eurRate,
                gbpRate
            )

            Toast.makeText(
                this@MainActivity,
                "EUR=$eurRate  GBP=$gbpRate",
                Toast.LENGTH_LONG
            ).show()

            // Persist new rates

            val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)
            prefs.edit {
                putFloat(keyEur, eurRate)
                putFloat(keyGbp, gbpRate)
            }

        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Bind views (existing)
        dollarText = findViewById(R.id.dollarText)
        resultText = findViewById(R.id.textView)
        buttonEur = findViewById(R.id.buttonEur)
        buttonGbp = findViewById(R.id.buttonGbp)
        buttonReset = findViewById(R.id.buttonReset)
        buttonNext = findViewById(R.id.buttonNext)

        // Bind views (NEW)
        buttonRefreshRates = findViewById(R.id.buttonRefreshRates)
        ratesStatusText = findViewById(R.id.ratesStatusText)

        // Load saved rates from SharedPreferences
        val prefs = getSharedPreferences(prefsName, MODE_PRIVATE)
        eurRate = prefs.getFloat(keyEur, eurRate)
        gbpRate = prefs.getFloat(keyGbp, gbpRate)

        // Restore saved result
        if (savedInstanceState != null) {
            val savedResult = savedInstanceState.getString(keyResult)
            resultText.text = savedResult ?: ""
        }

        // Listeners
        buttonEur.setOnClickListener { convertToEur() }
        buttonGbp.setOnClickListener { convertToGbp() }
        buttonReset.setOnClickListener { resetFields() }
        buttonNext.setOnClickListener { openSecondScreenWithResult() }

        // Start service to refresh rates
        buttonRefreshRates.setOnClickListener {
            ratesStatusText.text = getString(R.string.rates_status)
            startService(Intent(this, RatesService::class.java))
        }
    }

    // Register receiver safely (works correctly on modern APIs)
    override fun onStart() {
        super.onStart()

        val filter = IntentFilter(RatesService.ACTION_RATES_UPDATED)

        ContextCompat.registerReceiver(
            /* context = */ this,
            /* receiver = */ ratesReceiver,
            /* filter = */ filter,
            /* flags = */ ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        super.onStop()
        try {
            unregisterReceiver(ratesReceiver)
        } catch (_: IllegalArgumentException) {
            // receiver wasn't registered (avoid crash)
        }
    }

    private fun convertToEur() {
        val value = readDollarValueOrShowError() ?: return
        val eurValue = value * eurRate
        resultText.text = String.format(Locale.UK, "€%.2f", eurValue)
        hideKeyboardAndClearFocus()
    }

    private fun convertToGbp() {
        val value = readDollarValueOrShowError() ?: return
        val gbpValue = value * gbpRate
        resultText.text = String.format(Locale.UK, "£%.2f", gbpValue)
        hideKeyboardAndClearFocus()
    }

    private fun resetFields() {
        dollarText.text.clear()
        resultText.text = ""
        dollarText.requestFocus()
        hideKeyboardAndClearFocus()
    }

    private fun openSecondScreenWithResult() {
        val resultToSend = resultText.text.toString().trim()

        if (resultToSend.isEmpty()) {
            Toast.makeText(
                this,
                getString(R.string.no_value_string),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val intent = Intent(this, SecondActivity::class.java)
        intent.putExtra("CONVERSION_RESULT", resultToSend)
        startActivity(intent)
    }

    private fun readDollarValueOrShowError(): Float? {
        val input = dollarText.text.toString().trim()
        val value = input.toFloatOrNull()
        if (value == null) {
            resultText.text = getString(R.string.no_value_string)
        }
        return value
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(keyResult, resultText.text.toString())
    }

    private fun hideKeyboardAndClearFocus() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        val token = currentFocus?.windowToken ?: dollarText.windowToken
        imm.hideSoftInputFromWindow(token, 0)
        dollarText.clearFocus()
    }
}
