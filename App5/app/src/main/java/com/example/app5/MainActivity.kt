package com.example.app5

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModel

class MainActivity : AppCompatActivity() {

    /* --- */
    private val myVModel: ViewModelClass by viewModels()
    /* --- */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val addButton = findViewById<Button>(R.id.addButton)
        val subButton = findViewById<Button>(R.id.subButton)
        val counterDisplay = findViewById<TextView>(R.id.textView)

        // var counter = 0
        counterDisplay.text = myVModel.answer.toString()

        addButton.setOnClickListener {
            // counter += 3
            // counterDisplay.text = counter.toString()
            myVModel.toAdd()
            counterDisplay.text = myVModel.answer.toString()

        }

        subButton.setOnClickListener {
            // counter -= 2
            // counterDisplay.text = counter.toString()
            myVModel.toSub()
            counterDisplay.text = myVModel.answer.toString()
        }
    }

    /* --- */
    class ViewModelClass : ViewModel() {
        var answer: Int = 0

        fun toAdd() {
            answer += 3
        }

        fun toSub() {
            answer -= 2
            if (answer < 0) answer = 0
        }
    }
    /* --- */
}