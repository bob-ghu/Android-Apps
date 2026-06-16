package com.example.app6_intents_multiplepages

import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import android.widget.Button
import android.widget.EditText
import kotlinx.parcelize.Parcelize
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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

        val btn1 = findViewById<Button>(R.id.btn1)
        val nameTxt = findViewById<EditText>(R.id.name)
        val ageTxt = findViewById<EditText>(R.id.age)

        btn1.setOnClickListener {
            val name = nameTxt.text.toString().ifEmpty { "No Name" } // Null Checking & Default Value
            val age = ageTxt.text.toString().toIntOrNull()?:0 // Null Checking & Default Value

            val intent = Intent(this, Page2::class.java)
            // intent.putExtra("KEY_NAME", name)
            // intent.putExtra("KEY_AGE", age)

            // imgview.setImageResource(cats?.id?: R.drawable.lost) // Elvis Operator

            // val person = Person(name, age)
            val person = PersonClass(name, age)
            intent.putExtra("KEY_PERSON", person)

            // startActivity(intent)

            resultLauncher.launch(intent)
        }
    }

    val resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        result ->
        if (result.resultCode == RESULT_OK) {
            // Fetch updated data from Page 2
            val intent2 = result.data
            val personData2 = intent2?.getParcelableExtra("KEY_PERSON", PersonClass::class.java)
            findViewById<EditText>(R.id.name).setText(personData2?.cName.toString())
            findViewById<EditText>(R.id.age).setText(personData2?.cAge.toString())
        }
    }
}

// Parcelable (Required for Assignment 2)
@Parcelize // Requires entry in build.gradle.kts. Enter in plugins [id("kotlin-parcelize")]. Also, import Parcelize above
data class Person(val name: String, val age: Int) : Parcelable
// END
