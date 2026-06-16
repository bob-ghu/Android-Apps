package com.example.db_firebase_persondata

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class InsertActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private lateinit var etName: EditText
    private lateinit var etAge: EditText
    private lateinit var btnSave: Button
    private lateinit var btnView: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_insert)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etName = findViewById(R.id.et_Insert_Name)
        etAge = findViewById(R.id.et_Insert_Age)
        btnSave = findViewById(R.id.btn_Insert_Save)
        btnView = findViewById(R.id.btn_Insert_View)
        database = FirebaseDatabase.getInstance().getReference("Person")

        btnSave.setOnClickListener { savePersonData()}

        btnView.setOnClickListener {
            startActivity(Intent(this, ViewActivity::class.java))
        }
    }//end onCreate

    private fun savePersonData() {
        val personName = etName.text.toString().trim()
        val personAge = etAge.text.toString().trim()

        if (personName.isEmpty()) {
            etName.error = "Please enter name"
        }else if (personAge.isEmpty()) {
            etAge.error = "Please enter age"
        }else {
            //The push() method generates a new child location with a unique key.
            //This is Firebase's way of creating unique IDs for new entries.
            val personId = database.push().key?: "default_id"
            val person = personModel(personId, personName, personAge)
            database.child(personId).setValue(person)
                .addOnCompleteListener {
                    etName.text.clear()
                    etAge.text.clear()
                    finish()
                    Toast.makeText(this, "Data inserted", Toast.LENGTH_SHORT).show()
                }.addOnFailureListener { err ->
                    Toast.makeText(this, "Error ${err.message}", Toast.LENGTH_SHORT).show()
                }
        }//end if else
    }//end savePersonData
}//end InsertActivity