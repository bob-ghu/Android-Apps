package com.example.app10_sharedpreference

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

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

        val etName = findViewById<EditText>(R.id.et_name)
        val etAge = findViewById<EditText>(R.id.et_age)
        val btnSave = findViewById<Button>(R.id.btn_save)
        val btnLoad = findViewById<Button>(R.id.btn_load)
        val SharedPref = getSharedPreferences("MyFile", MODE_PRIVATE)
        val editor = SharedPref.edit()

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val age = etAge.text.toString().toInt()
            editor.putString("NAME", name)
            editor.putInt("AGE", age)
            editor.apply()
        }

        btnLoad.setOnClickListener {
            val name = SharedPref.getString("NAME", null)
            val age = SharedPref.getInt("AGE", 0)
            etName.setText(name)
            etAge.setText(age.toString())
        }
    }
}