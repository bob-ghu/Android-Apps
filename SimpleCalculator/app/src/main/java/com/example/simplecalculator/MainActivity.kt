package com.example.simplecalculator

import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button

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

        val inputNum1 = findViewById(R.id.inputNum1) as EditText
        val inputNum2 = findViewById<EditText>(R.id.inputNum2)
        val buttonSum = findViewById<Button>(R.id.buttonSum)
        val textSum = findViewById<TextView>(R.id.textSum)

        buttonSum.setOnClickListener {
            val num1:Int = inputNum1.text.toString().toInt()
            val num2:Int = inputNum2.text.toString().toInt()
            textSum.text = "Sum: ${num1 + num2}"
        }

    }
}