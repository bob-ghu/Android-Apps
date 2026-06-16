package com.example.db_firebase_persondata

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ViewActivity : AppCompatActivity() {

    private lateinit var personRecyclerView: RecyclerView
    private lateinit var personList: ArrayList<personModel>
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_view)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        personRecyclerView = findViewById(R.id.personRecyclerView)
        personRecyclerView.layoutManager = LinearLayoutManager(this)
        database = FirebaseDatabase.getInstance().getReference("Person")
        personList = arrayListOf<personModel>()
        getPersonData()
    }//end onCreate

    private fun getPersonData(){
        database.addValueEventListener(object: ValueEventListener{
            override fun onDataChange(snapshot: DataSnapshot) {
                personList.clear()
                if (snapshot.exists()) {
                    for (personSnap in snapshot.children) {
                        val personData = personSnap.getValue(personModel::class.java)
                        personList.add(personData!!)
                    }
                    val mAdapter = personAdapter(personList)
                    personRecyclerView.adapter = mAdapter
                    mAdapter.setOnItemClickListener(object : personAdapter.onItemClickListener{
                        override fun onItemClick(position: Int) {
                            val intent = Intent(this@ViewActivity, PersonDetailsActivity::class.java)
                            intent.putExtra("KEY_personId", personList[position].id)
                            intent.putExtra("KEY_personName", personList[position].name)
                            intent.putExtra("KEY_personAge", personList[position].age)
                            startActivity(intent)
                        }
                    })
                }
            }//en onDataChange

            override fun onCancelled(error: DatabaseError) {
                TODO("Not yet implemented")
            }//end onCancelled
        })//end addValueEventListener
    }//end getPersonData
}//end ViewActivity