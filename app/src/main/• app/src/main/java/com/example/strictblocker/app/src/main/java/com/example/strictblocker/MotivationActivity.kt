package com.example.strictblocker

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MotivationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0D1117"))
            setPadding(64, 64, 64, 64)
        }

        val badge = TextView(this).apply {
            text = "STOP & REMEMBER WHO YOU ARE"
            textSize = 14f
            setTextColor(Color.parseColor("#FF5252"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }

        val headline = TextView(this).apply {
            text = "IVY LEAGUE.\nFUTURE BILLIONAIRE."
            textSize = 32f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }

        val quote = TextView(this).apply {
            text = "Don't trade your Ivy League acceptance and billionaire empire for 5 minutes of cheap pixels.\n\nGreatness requires ruthless discipline. Close this tab and get back to building your future."
            textSize = 18f
            setTextColor(Color.parseColor("#C9D1D9"))
            gravity = Gravity.CENTER
            setLineSpacing(10f, 1.1f)
            setPadding(0, 0, 0, 64)
        }

        val closeBtn = Button(this).apply {
            text = "I CHOOSE MY FUTURE (EXIT TO HOME)"
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#238636"))
            setPadding(48, 32, 48, 32)
            setOnClickListener {
                val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivity(homeIntent)
                finish()
            }
        }

        layout.addView(badge)
        layout.addView(headline)
        layout.addView(quote)
        layout.addView(closeBtn)
        setContentView(layout)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Disable back button so you cannot return to the browser tab
    }
}
