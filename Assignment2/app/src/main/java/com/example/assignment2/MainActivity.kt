package com.example.assignment2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.chip.Chip

class MainActivity : AppCompatActivity() {
    var instruments: MutableList<Instrument> = mutableListOf(
        Instrument(R.drawable.clarinet, R.string.clarinet, R.string.clarinet_desc, 200, 0f, 0, 0),
        Instrument(R.drawable.guitar, R.string.guitar, R.string.guitar_desc, 100, 0f, 0, 0),
        Instrument(R.drawable.trumpet, R.string.trumpet, R.string.trumpet_desc, 300, 0f, 0, 0),
        Instrument(R.drawable.violin, R.string.violin, R.string.violin_desc, 150, 0f, 0, 0),
    )

    // --- UI Display Elements ---
    private lateinit var currentCreditsDisplay: TextView
    private lateinit var instrumentImage: ImageView
    private lateinit var instrumentName: TextView
    private lateinit var instrumentDesc: TextView
    private lateinit var creditCost: TextView

    // --- UI Interactive Elements ---
    private lateinit var ratingBar: RatingBar
    private lateinit var caseChip: Chip
    private lateinit var kitChip: Chip
    private lateinit var previousButton: Button
    private lateinit var nextButton: Button
    private lateinit var rentButton: Button

    // --- Internal State Variables ---
    var currentCredits = 1500
    var currentInstrument = 0

    /// Function to update UI elements based on the selected instrument
    fun setInstrument(instrumentNum: Int) {
        val instrument = instruments[instrumentNum]
        instrumentImage.setImageResource(instrument.image)
        instrumentImage.contentDescription = getText(instrument.name)
        instrumentName.setText(instrument.name)
        instrumentDesc.setText(instrument.desc)
        creditCost.text = instrument.cost.toString()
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
        if (instrument.monthsRented > 0) {
            rentButton.text = buildString {
                append("Rented: ")
                append(instrument.monthsRented)
                append(" month(s)")
            }
            rentButton.isEnabled = false
            ratingBar.setIsIndicator(true)
            caseChip.isEnabled = false
            kitChip.isEnabled = false
        }
        else {
            rentButton.setText(R.string.rent)
            rentButton.isEnabled = true
            ratingBar.setIsIndicator(false)
            caseChip.isEnabled = true
            kitChip.isEnabled = true
        }
        return
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- UI Display Elements ---
        currentCreditsDisplay = findViewById(R.id.currentCredits)
        instrumentImage = findViewById(R.id.instrumentImage)
        instrumentName = findViewById(R.id.instrumentName)
        instrumentDesc = findViewById(R.id.instrumentDesc)
        creditCost = findViewById(R.id.creditCost)

        // --- UI Interactive Elements ---
        ratingBar = findViewById(R.id.ratingBar)
        caseChip = findViewById(R.id.instrumentCase)
        kitChip = findViewById(R.id.cleaningKit)
        previousButton = findViewById(R.id.previousButton)
        nextButton = findViewById(R.id.nextButton)
        rentButton = findViewById(R.id.rentButton)

        // Set initial UI state
        currentCreditsDisplay.text = currentCredits.toString()
        setInstrument(currentInstrument)

        ratingBar.setOnRatingBarChangeListener { ratingBar, rating, fromUser ->
            if (fromUser) {
                val instrument = instruments[currentInstrument]
                instrument.rating = ratingBar.rating
                Log.i("Debug", "${instrument.rating}")
            }
        }

        caseChip.setOnClickListener {
            val instrument = instruments[currentInstrument]
            instrument.addOns = when {
                caseChip.isChecked == true && kitChip.isChecked == false -> 1
                caseChip.isChecked == false && kitChip.isChecked == true -> 2
                caseChip.isChecked == true && kitChip.isChecked == true -> 3
                else -> 0
            }
            Log.i("Debug", "${instrument.addOns}")
        }

        kitChip.setOnClickListener {
            val instrument = instruments[currentInstrument]
            instrument.addOns = when {
                caseChip.isChecked == true && kitChip.isChecked == false -> 1
                caseChip.isChecked == false && kitChip.isChecked == true -> 2
                caseChip.isChecked == true && kitChip.isChecked == true -> 3
                else -> 0
            }
            Log.i("Debug", "${instrument.addOns}")
        }

        previousButton.setOnClickListener {
            // Cycle to the beginning if the last instrument has been reached
            if (currentInstrument <= 0) currentInstrument = 3
            else currentInstrument--
            setInstrument(currentInstrument)
            Log.i("Debug", "$currentInstrument")
        }

        nextButton.setOnClickListener {
            // Cycle to the end if the first instrument has been reached
            if (currentInstrument >= 3) currentInstrument = 0
            else currentInstrument++
            setInstrument(currentInstrument)
            Log.i("Debug", "$currentInstrument")
        }

        rentButton.setOnClickListener {
            Log.i("Debug", "$currentInstrument")
            // Check if the wallet has enough credits for at least 1-month rental
            val creditUpdate = currentCredits - instruments[currentInstrument].cost
            if (creditUpdate >= 0) {
                // Create intent to launch the next activity to finalize the rent
                val intent = Intent(this, FinalizeRent::class.java)

                // Add required data to intent extras to be passed to the next activity
                val instrumentList: ArrayList<Instrument> = ArrayList(instruments)
                intent.putParcelableArrayListExtra("KEY_INSTRUMENT_LIST", instrumentList)
                intent.putExtra("KEY_CREDITS", currentCredits)
                intent.putExtra("KEY_CURRENT_INSTRUMENT", currentInstrument)

                resultLauncher.launch(intent) // Launch FinalizeRent activity and wait for result
            }
            else
                Toast.makeText(this, "You have insufficient credit", Toast.LENGTH_SHORT).show()
        }
    }

    // Receive and process data from FinalizeRent
    val resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        result ->
        if (result.resultCode == RESULT_OK) {
            val returnIntent = result.data

            if (returnIntent !== null) {
                currentCredits = returnIntent.getIntExtra("KEY_CREDITS", 0)
                currentCreditsDisplay.text = currentCredits.toString()
                Log.i("Debug", "$currentCredits")

                val instrumentList = returnIntent.getParcelableArrayListExtra("KEY_INSTRUMENT_LIST", Instrument::class.java)
                if (instrumentList !== null) {
                    instruments = instrumentList.toMutableList()
                }
                currentInstrument = returnIntent.getIntExtra("KEY_CURRENT_INSTRUMENT", 0)
                setInstrument(currentInstrument)
                Log.i("Debug", "$currentInstrument")
            }
        }
    }
}