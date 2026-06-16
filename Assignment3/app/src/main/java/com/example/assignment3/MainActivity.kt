package com.example.assignment3

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView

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

        // Initialize shared ViewModel to observe selected song across fragments
        val sharedViewModel: SharedViewModel by viewModels()

        // Initialize bottom navigation and disable the player tab by default
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        var playerEnabled = false

        // Observe selected song and enable the player tab only when a song is selected
        sharedViewModel.selectedSong.observe(this) { song ->
            playerEnabled = song != null
        }

        // Show SongListFragment as the initial screen when the activity is first created
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainerView, SongListFragment())
                .commit()
        }

        // Handle bottom navigation selection and switch fragments based on the selected tab
        bottomNav.setOnItemSelectedListener { item ->
            if (!item.isEnabled) return@setOnItemSelectedListener false

            val selectedFragment = when (item.itemId) {
                R.id.nav_home -> SongListFragment()
                R.id.nav_player ->
                    if (playerEnabled) {
                        SongPlayerFragment()
                    } else {
                        Toast.makeText(this, "Select a song first", Toast.LENGTH_SHORT).show()
                        return@setOnItemSelectedListener false
                    }
                else -> null
            }
            selectedFragment?.let {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainerView, it)
                    .commit()
            }
            true
        }
    }
}