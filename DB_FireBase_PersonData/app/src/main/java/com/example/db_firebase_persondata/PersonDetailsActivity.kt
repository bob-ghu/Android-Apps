package com.example.db_firebase_persondata

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class PersonDetailsActivity : AppCompatActivity() {

    private lateinit var tvName: TextView
    private lateinit var tvAge: TextView
    private lateinit var btnUpdate: Button
    private lateinit var btnDelete: Button
    private lateinit var btnBackToView: Button
    private lateinit var btnBackToMain: Button
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_person_details)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initView()
        setValuesToViews()

        btnUpdate.setOnClickListener {
            openUpdateDialog(
                intent.getStringExtra("KEY_personId").toString(),
                intent.getStringExtra("KEY_personName").toString()
            )
        }//end btnUpdate

        btnDelete.setOnClickListener {
            deleteRecord(
                intent.getStringExtra("KEY_personId").toString()
            )
        }//end btnDelete

        btnBackToView.setOnClickListener {
            val intent = Intent(this, ViewActivity::class.java)
            startActivity(intent)
        }

        btnBackToMain.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
    }//end onCreate

    private fun initView() {
        tvName = findViewById(R.id.TV_Name)
        tvAge = findViewById(R.id.TV_Age)
        btnUpdate = findViewById(R.id.btnUpdate)
        btnDelete = findViewById(R.id.btnDelete)
        btnBackToView = findViewById(R.id.btnBackToView)
        btnBackToMain = findViewById(R.id.btn_back_to_main)
    }

    private fun setValuesToViews() {
        tvName.text = intent.getStringExtra("KEY_personName")
        tvAge.text = intent.getStringExtra("KEY_personAge")
    }

    private fun openUpdateDialog(
        personId: String,
        personName: String
    ){
        val mDialog = AlertDialog.Builder(this)
        val inflater = layoutInflater
        val mDialogView = inflater.inflate(R.layout.update_dialog, null)
        mDialog.setView(mDialogView)

        val etUpdatePersonName = mDialogView.findViewById<TextView>(R.id.etUpdatePersonName)
        val etUpdatePersonAge = mDialogView.findViewById<TextView>(R.id.etUpdatePersonAge)
        val btnUpdateData = mDialogView.findViewById<Button>(R.id.btnUpdateData)

        etUpdatePersonName.setText(intent.getStringExtra("KEY_personName").toString())
        etUpdatePersonAge.setText(intent.getStringExtra("KEY_personAge").toString())
        mDialog.setTitle("Updating $personName Record")
        val alertDialog = mDialog.create()
        alertDialog.show()

        btnUpdateData.setOnClickListener {
            updatePersonData(
                personId,
                etUpdatePersonName.text.toString(),
                etUpdatePersonAge.text.toString()
            )
            Toast.makeText(applicationContext, "Data Updated", Toast.LENGTH_SHORT).show()
            alertDialog.dismiss()

            //Go back to ViewActivity
            val intent = Intent(this, ViewActivity::class.java)
            startActivity(intent)
            finish()//close activity and Removes it from the back stack

        }//end btnUpdateData
    }//end openUpdateDialog

    private fun updatePersonData(
        id: String,
        name: String,
        age: String
    ){
        database = FirebaseDatabase.getInstance().getReference("Person").child(id)
        val personInfo = personModel(id, name, age)
        database.setValue(personInfo)
    }//end updatePersonData

    private fun deleteRecord(
        id: String
    ) {
        val dbRef = FirebaseDatabase.getInstance().getReference("Person").child(id)
        val mTask = dbRef.removeValue()
        mTask.addOnSuccessListener {
            Toast.makeText(this, "Data Deleted", Toast.LENGTH_LONG).show()
            val intent = Intent(this, ViewActivity::class.java)
            startActivity(intent)
            finish()//close avtivity and Removes it from the back stack
        }
        mTask.addOnFailureListener { error ->
            Toast.makeText(this, "DEL ERR ${error.message}", Toast.LENGTH_LONG).show()
        }
    }//end deleteRecord

}//end PersonDetailsActivity