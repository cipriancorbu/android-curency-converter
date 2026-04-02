package com.example.androidsample

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class SecondActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_second)

        // Get value from MainActivity
        val receivedValue: TextView = findViewById(R.id.receivedValue)
        val valueFromMain = intent.getStringExtra("CONVERSION_RESULT")

        // Show value (or fallback text)
        val finalText = if (!valueFromMain.isNullOrBlank()) {
            valueFromMain
        } else {
            getString(R.string.no_value_received)
        }
        receivedValue.text = finalText

        // Share button
        val buttonShare: Button = findViewById(R.id.buttonShare)
        buttonShare.setOnClickListener {

            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, finalText)
                type = "text/plain"
            }

            val shareIntent =
                Intent.createChooser(sendIntent, getString(R.string.share_via))
            startActivity(shareIntent)
        }

        // Back button
        val buttonBack: Button = findViewById(R.id.buttonBack)
        buttonBack.setOnClickListener {
            finish()
        }
    }
}
