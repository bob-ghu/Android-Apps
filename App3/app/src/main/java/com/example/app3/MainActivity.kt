package com.example.app3

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.TextView
import android.widget.Button
import android.graphics.Color
import android.widget.ImageButton
import android.widget.Toast

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Start Here
        val txt1 = findViewById<TextView>(R.id.txt1)
        val btn1 = findViewById<Button>(R.id.btn1)
        var clickCounter = 0
        btn1.setOnClickListener {
            if (clickCounter % 2 == 0) {
                txt1.text = "Button Clicked!"
                txt1.setTextColor(Color.RED)
                // txt1.setTextColor(getColor(R.color.red)) // Create Color in XML (colors.xml)
            }
            else {
                txt1.text = getString(R.string.Test_Hello) // Create String in XML (strings.xml)
                txt1.setTextColor(Color.parseColor("cyan"))
                // txt1.setTextColor(Color.parseColor("#000000")) // Black
                txt1.setBackgroundColor(Color.YELLOW)
            }
            Toast.makeText(this, "Button Clicked", Toast.LENGTH_SHORT).show()
            clickCounter++
        }

    } // onCreate
} // MainActivity