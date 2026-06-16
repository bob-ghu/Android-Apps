package com.example.app4

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import android.util.Log // For Logs
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    var input = 0 // Global saved instance variable

    override fun onSaveInstanceState(outState: Bundle) { // Declare saved instances
        super.onSaveInstanceState(outState)
        outState.putInt("INPUT", input)
        Log.i("mymsg", "outState = $input")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        } // End ViewCompat

        val inputNum = findViewById<EditText>(R.id.etInput)
        val button = findViewById<Button>(R.id.btn)
        val displayText = findViewById<TextView>(R.id.txt1)

        if(savedInstanceState != null) { // Check if an instance saved
            input = savedInstanceState.getInt("INPUT")
            displayText.text = "${input * 2}"
            Log.i("mymsg", "outState = $input")
        }

        button.setOnClickListener {
            if (inputNum.text.toString() == "") {
                inputNum.error = "Please enter a number"
                displayText.text = "Please enter a number"
            }
            else {
                input = inputNum.text.toString().toInt() // Save the input number in the saved instance variable
                displayText.text = "${input * 2}"
            }
        }

    } // End onCreate

    // Log Check: Click on Logcat on Bottom Left Bar, Type "msg" in Search Bar
    override fun onStart() {
        super.onStart()
        Log.d("msg", "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("msg", "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("msg", "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("msg", "onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d("msg", "onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("msg", "onDestroy")
    }

} // End MainActivity