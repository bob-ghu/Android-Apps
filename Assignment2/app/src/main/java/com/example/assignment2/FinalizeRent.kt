package com.example.assignment2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.chip.Chip
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

class FinalizeRent : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_finalize_rent)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- UI Display Elements ---
        val currentCreditsDisplay = findViewById<TextView>(R.id.currentCredits)
        val instrumentImage = findViewById<ImageView>(R.id.instrumentImage)
        val instrumentName = findViewById<TextView>(R.id.instrumentName)
        val instrumentDesc = findViewById<TextView>(R.id.instrumentDesc)
        val monthsDisplay = findViewById<TextView>(R.id.months)
        val totalCredits = findViewById<TextView>(R.id.totalCredits)

        // --- UI Interactive Elements ---
        val ratingBar = findViewById<RatingBar>(R.id.ratingBar)
        val caseChip = findViewById<Chip>(R.id.instrumentCase)
        val kitChip = findViewById<Chip>(R.id.cleaningKit)
        val seekBar = findViewById<SeekBar>(R.id.seekBar)
        val saveButton = findViewById<Button>(R.id.saveButton)

        var months = seekBar.progress + 1
        monthsDisplay.text = months.toString()

        // Retrieve data passed by intent extras
        val instrumentList = intent.getParcelableArrayListExtra("KEY_INSTRUMENT_LIST", Instrument::class.java)
        val currentCredits = intent.getIntExtra("KEY_CREDITS", 0)
        val currentInstrument = intent.getIntExtra("KEY_CURRENT_INSTRUMENT", 0)
        val instrument = instrumentList?.get(currentInstrument)

        // Update UI elements based on the selected instrument
        if (instrument !== null) {
            currentCreditsDisplay.text = currentCredits.toString()
            instrumentImage.setImageResource(instrument.image)
            instrumentImage.contentDescription = getText(instrument.name)
            instrumentName.setText(instrument.name)
            instrumentDesc.setText(instrument.desc)
            ratingBar.rating = instrument.rating
            when (instrument.addOns) {
                1 -> {
                    caseChip.isChecked = true
                    kitChip.isChecked = false
                }
                2 -> {
                    caseChip.isChecked = false
                    kitChip.isChecked = true
                }
                3 -> {
                    caseChip.isChecked = true
                    kitChip.isChecked = true
                }
                else -> {
                    caseChip.isChecked = false
                    kitChip.isChecked = false
                }
            }
            totalCredits.text = "${months * instrument.cost}"
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                months = progress + 1
                monthsDisplay.text = months.toString()
                totalCredits.text = "${months * instrument!!.cost}"
                Log.i("Debug", "$months, ${months * instrument.cost}")
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) { }
            override fun onStopTrackingTouch(seekBar: SeekBar?) { }
        })

        saveButton.setOnClickListener {
            // Check if the wallet has enough credits for the required rental
            val creditUpdate = currentCredits - (months * instrument!!.cost)
            if (creditUpdate >= 0) {
                instrument.rating = ratingBar.rating
                instrument.addOns = when {
                    caseChip.isChecked == true && kitChip.isChecked == false -> 1
                    caseChip.isChecked == false && kitChip.isChecked == true -> 2
                    caseChip.isChecked == true && kitChip.isChecked == true -> 3
                    else -> 0
                }
                instrument.monthsRented = months

                // Create intent to send data back to previous activity
                val returnIntent = Intent()
                // Add required data to intent extras to return to previous activity
                returnIntent.putExtra("KEY_CREDITS", creditUpdate)
                returnIntent.putParcelableArrayListExtra("KEY_INSTRUMENT_LIST", instrumentList)
                returnIntent.putExtra("KEY_CURRENT_INSTRUMENT", currentInstrument)

                // Return result to calling activity and close this one
                setResult(RESULT_OK, returnIntent)
                finish()
            }
            else
                Toast.makeText(this, "You have insufficient credit", Toast.LENGTH_SHORT).show()
        }

        // Display confirmation dialog box when back button is pressed to cancel rental
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                AlertDialog.Builder(this@FinalizeRent)
                    .setTitle("Cancel Confirmation")
                    .setMessage("Are you sure you want to cancel the rental and go back?")
                    .setPositiveButton("Yes") { _, _ ->
                        setResult(RESULT_CANCELED)
                        finish()
                    }
                    .setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            }
        })
    }
}