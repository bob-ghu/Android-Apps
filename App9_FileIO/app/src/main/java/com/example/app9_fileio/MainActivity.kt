package com.example.app9_fileio

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.BufferedReader
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader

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
        val fileName = findViewById<EditText>(R.id.et_filename)
        val fileData = findViewById<EditText>(R.id.et_data)
        val btnsave = findViewById<Button>(R.id.btn_save)
        val btnview = findViewById<Button>(R.id.btn_view)
        val txtoutput = findViewById<TextView>(R.id.txt_output)

        btnsave.setOnClickListener {
            val file: String = fileName.text.toString()
            val data: String = fileData.text.toString()
            val fileOutputStream: FileOutputStream

            fileOutputStream = openFileOutput(file, MODE_PRIVATE)
            fileOutputStream.write(data.toByteArray())
            fileOutputStream.flush()
            fileOutputStream.close()
            Log.i("msg", "Successfully saved file: $file")

            Toast.makeText(applicationContext, "data save", Toast.LENGTH_SHORT).show()
            // fileName.text.clear()
            fileData.text.clear()
        }

        btnview.setOnClickListener {
            val filename = fileName.text.toString()
            val fileInputStream: FileInputStream? = openFileInput(filename)
            val inputStreamReader = InputStreamReader(fileInputStream)
            val bufferedReader = BufferedReader(inputStreamReader)
            val stringBuilder: StringBuilder = StringBuilder()
            bufferedReader.forEachLine {
                stringBuilder.append(it)
            }
            //Displaying data on EditText
            txtoutput.setText(stringBuilder.toString()).toString()
        }
    }
}