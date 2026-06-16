package com.example.app7_listview

import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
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
        val listView = findViewById<ListView>(R.id.listView)

        val itemNames = arrayOf (
            "Kotlin", "PHP", "ASP.NET", "Python", "Visual Basic", "Javascript", "SQL",
            "Kotlin", "PHP", "ASP.NET", "Python", "Visual Basic", "Javascript", "SQL",
            "Kotlin", "PHP", "ASP.NET", "Python", "Visual Basic", "Javascript", "SQL"
        )

        // val arrayAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, itemNames)
        // listView.adapter = arrayAdapter

        // listView.onItemClickListener = AdapterView.OnItemClickListener { parent, view, position, id ->
        //    Toast.makeText(this, "P:$position " + itemNames[position], Toast.LENGTH_SHORT).show()
        // }

        listView.adapter = MyCustomAdapter()
    }
}