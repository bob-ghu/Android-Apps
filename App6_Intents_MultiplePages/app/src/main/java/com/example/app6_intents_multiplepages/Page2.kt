package com.example.app6_intents_multiplepages

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText

class Page2 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_page2)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val txtDisplay = findViewById<TextView>(R.id.textView3)
        val txtName = findViewById<TextInputEditText>(R.id.TextInputEditText_Name)
        val txtAge = findViewById<TextInputEditText>(R.id.textInputLayout2)
        // val msgName = intent.getStringExtra("KEY_NAME")
        // val msgAge = intent.getStringExtra("KEY_AGE")

        // val userData = intent.getParcelableExtra("KEY_PERSON", Person::class.java)
        val userData = intent.getParcelableExtra("KEY_PERSON", PersonClass::class.java)

        if (userData !== null) {
            // txtDisplay.text = "Hello ${userData.name} \nYour age is ${userData.age}"
            // txtDisplay.text = "Hello ${userData.cName} \nYour age is ${userData.cAge}"

            txtName.setText(userData.cName.toString())
            txtAge.setText(userData.cAge.toString())
        }

        val intent2 = Intent(this, MainActivity::class.java)

        // --- Back Press Handling ---
//        onBackPressedDispatcher.addCallback(this, object: OnBackPressedCallback(true) {
//            override fun handleOnBackPressed() {
//                if (nameValidation() && ageValidation()) {
//                    val person2 // TODO: Check Code at Gallery
//                }
//            }
//        })
    }
}