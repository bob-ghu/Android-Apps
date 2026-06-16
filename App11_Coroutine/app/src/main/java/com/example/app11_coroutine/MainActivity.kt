package com.example.app11_coroutine

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
        val txtOutput = findViewById<TextView>(R.id.txt_output)

//        txtOutput.text = "Main Thread A is = ${Thread.currentThread().name}"
//        Log.i("Thread", "Main Thread A is = ${Thread.currentThread()}")
//        Thread.sleep(10000)
//        txtOutput.text = "Main Thread B after 10s is = ${Thread.currentThread().name}"
//        Log.i("Thread", "Main Thread B after 10s is = ${Thread.currentThread()}")

        GlobalScope.launch(Dispatchers.IO) {
            txtOutput.text = "This call is from ${Thread.currentThread().name}"
            Log.i("Thread", "This call is from ${Thread.currentThread()}")
            val result = doNetwork()
            withContext(Dispatchers.Main) {
                txtOutput.text = result
            }
        }
    }

    suspend fun doNetwork():String {
        Log.i("Thread", "This suspend function (doing intensive work) is from ${Thread.currentThread()}")
        delay(10000)
        Log.i("Thread", "Intensive work complete - 10s")
        return "Return value from Network Call - 10s"
    }
}