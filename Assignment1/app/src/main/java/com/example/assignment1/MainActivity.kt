package com.example.assignment1

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    var savedHold = 0 // Global saved instance variables
    var savedScore = 0
    var savedfall = false

    override fun onSaveInstanceState(outState: Bundle) { // Declare saved instance variables
        super.onSaveInstanceState(outState)
        outState.putInt("HOLD", savedHold)
        outState.putInt("SCORE", savedScore)
        outState.putBoolean("FALLEN", savedfall)

        Log.i("Saved", "Hold = $savedHold | Score = $savedScore | Fallen? = $savedfall")
        // Log to check the values saved after configuration change
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Apply padding to mainLayout to account for system bars (status & navigation bars)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        } // The wood wall image is outside mainLayout, so it ignores system bar insets

        // Function to convert dp units to px, needed because most Kotlin UI functions (like translation) use px
        fun dpToPx(dp: Float, context: Context): Float {
            return dp * context.resources.displayMetrics.density
        }

        if (savedInstanceState != null) { // Check if there's a previously saved instance state (e.g. after rotation)
            savedHold = savedInstanceState.getInt("HOLD")  // Restore state after configuration change
            savedScore = savedInstanceState.getInt("SCORE")
            savedfall = savedInstanceState.getBoolean("FALLEN")
        }

        // Determine if the device is in portrait orientation
        var handPortrait = true
        val orientation = resources.configuration.orientation // Get the current device orientation
        handPortrait = orientation != Configuration.ORIENTATION_LANDSCAPE // True if portrait

        val holds = listOf( // Store all the holds in an immutable list for read-only
            findViewById<View>(R.id.hold1),
            findViewById<View>(R.id.hold2),
            findViewById<View>(R.id.hold3),
            findViewById<View>(R.id.hold4),
            findViewById<View>(R.id.hold5),
            findViewById<View>(R.id.hold6),
            findViewById<View>(R.id.hold7),
            findViewById<View>(R.id.hold8),
            findViewById<View>(R.id.hold9)
        )

        // Initialize UI elements from layout
        val hand = findViewById<ImageView?>(R.id.hand)

        val scoreDisplay = findViewById<TextView>(R.id.scoreNum)
        val climbButton = findViewById<Button>(R.id.climbButton)
        val fallButton = findViewById<Button>(R.id.fallButton)
        val resetButton = findViewById<Button>(R.id.resetButton)

        // Update UI elements to reflect saved score and hold
        var currentScore = savedScore
        var currentHold = savedHold

        scoreDisplay.text = "$savedScore"

        when (currentHold) { // Change score color based on current hold zone
            in 1..3 -> scoreDisplay.setTextColor(getColor(R.color.green))
            in 4..6 -> scoreDisplay.setTextColor(getColor(R.color.purple))
            in 6..9 -> scoreDisplay.setTextColor(getColor(R.color.red))
        }

        if (currentHold in 1..8) { // Disable the fall button if not on any hold or the last hold
            fallButton.isEnabled = true
            fallButton.alpha = 1.0f // Restore the button's full opacity
        }
        else {
            fallButton.isEnabled = false
            fallButton.alpha = 0.4f // Reduce the button's opacity
        }

        for (i in 1..currentHold) {
            holds[i - 1].setBackgroundResource(R.drawable.checkmark) // Display checkmark for each hold reached

            if (handPortrait) { // Each device orientation has a different hand movement logic
                if ((i - 1) % 2 == 1) { // Move hand right on odd steps and vice versa
                    hand.translationX += dpToPx(60f, hand.context)
                }
                else {
                    hand.translationX -= dpToPx(60f, hand.context)
                }
                hand.translationY -= dpToPx(80f, hand.context) // Move hand upward
            }
            else {
                hand.translationX += dpToPx(85f, hand.context) // Move the hand right only for landscape
            }
        }
        if (currentHold > 0) hand.visibility = View.VISIBLE // Show hand only when on a hold

        if (savedfall) { // Restore fallen state if saved
            holds[currentHold].setBackgroundResource(R.drawable.crossmark) // Mark the failed hold with a cross
            hand.visibility = View.INVISIBLE // Hide the hand when fallen
        }
        // Disable both climb and fall buttons after falling or reaching the last hold
        if (currentHold >= 9 || savedfall) {
            climbButton.isEnabled = false
            fallButton.isEnabled = false
            climbButton.alpha = 0.4f
            fallButton.alpha = 0.4f
        }
        // Log current hold and score for debugging purposes
        Log.d("Setup", "Hold: $currentHold | Score: $currentScore")

        climbButton.setOnClickListener { // Climb Button clicked
            // Replace the hold's background with a checkmark to indicate completion
            holds[currentHold].setBackgroundResource(R.drawable.checkmark)

            if (handPortrait) { // Each device orientation has a different hand movement logic
                if (currentHold % 2 == 1) { // Move hand right on odd steps and vice versa
                    hand.translationX += dpToPx(60f, hand.context)
                }
                else {
                    hand.translationX -= dpToPx(60f, hand.context)
                }
                hand.translationY -= dpToPx(80f, hand.context) // Move hand upward
            }
            else {
                hand.translationX += dpToPx(85f, hand.context) // Move the hand right only for landscape
            }
            hand.visibility = View.VISIBLE  // Show hand only when on a hold

            fallButton.isEnabled = true // Enable the fall button after climbing on a hold
            fallButton.alpha = 1.0f // Restore the button's full opacity to indicate it is clickable

            // Increment the score and change its text color by the corresponding zones
            if (currentHold < 3) { // Green Zone: +1 point
                scoreDisplay.setTextColor(getColor(R.color.green))
                currentHold += 1
                currentScore += 1
            }
            else if (currentHold < 6) { // Purple Zone: +2 points
                scoreDisplay.setTextColor(getColor(R.color.purple))
                currentHold += 1
                currentScore += 2
            }
            else if (currentHold < 9) { // Red Zone: +3 points
                scoreDisplay.setTextColor(getColor(R.color.red))
                currentHold += 1
                currentScore += 3

                if (currentHold == 9) { // If the climb makes it to the last hold, disable both climb and fall buttons
                    climbButton.isEnabled = false
                    fallButton.isEnabled = false
                    climbButton.alpha = 0.4f // Reduce the button's opacity to indicate it is disabled
                    fallButton.alpha = 0.4f
                }
            }
            else { // Log an error if an invalid hold is encountered
                Log.d("Error", "Hold: $currentHold | Score: $currentScore")
            }

            if (currentScore < 0 || currentScore > 18) { // Log an error if an invalid score is encountered
                Log.d("Error", "Hold: $currentHold | Score: $currentScore")
            }

            // Log the current hold and score after a successful climb for a debug trace
            Log.d("Climb", "Hold: $currentHold | Score: $currentScore")
            scoreDisplay.text = "$currentScore" // Display the current score

            savedHold = currentHold // Save the updated values to preserve the state
            savedScore = currentScore
        }

        fallButton.setOnClickListener { // Fall Button clicked
            // Replace the next hold's background with a cross mark to indicate failure
            holds[currentHold].setBackgroundResource(R.drawable.crossmark)

            hand.setImageResource(R.drawable.hand_open) /// Change the hand image to an open hand
            hand.animate() // Animate the hand falling from the hold
                .translationY(dpToPx(1000f, hand.context)) // Moves 1000dp downwards
                .setDuration(2000) // Duration in milliseconds (2 seconds)
                .start() // Start the animation

            if (currentHold > 0) { // Ensure the user can only fall after reaching the first hold
                if (currentScore < 3) { // Ensure the -3 point deduction from falling does not make the score negative
                    currentScore = 0
                }
                else {
                    currentScore -= 3
                }
                climbButton.isEnabled = false // Disable both climb and fall buttons after falling
                fallButton.isEnabled = false
                climbButton.alpha = 0.4f
                fallButton.alpha = 0.4f
            }

            // Log the current hold and score after a fall for a debug trace
            Log.d("Fall", "Hold: $currentHold | Score: $currentScore")
            scoreDisplay.text = "$currentScore"

            savedScore = currentScore // Save the updated values to preserve the state
            savedfall = true
        }

        resetButton.setOnClickListener { // Reset Button clicked
            for (i in 0..8) { // Reset the background of each hold based on its zone color
                if (i < 3) {
                    holds[i].setBackgroundResource(R.drawable.circle_green)
                }
                else if (i < 6) {
                    holds[i].setBackgroundResource(R.drawable.circle_purple)
                }
                else {
                    holds[i].setBackgroundResource(R.drawable.circle_red)
                }
            }

            // Reset the hand
            hand.visibility = View.INVISIBLE
            hand.setImageResource(R.drawable.hand)
            hand.animate().cancel() // Stop the hand's falling animation if it's still running
            hand.translationX = 0f // Reset the hand's position
            hand.translationY = 0f

            // Reset the score and hold values
            currentScore = 0
            currentHold = 0
            scoreDisplay.setTextColor(getColor(R.color.black))

            // Reset the button states
            climbButton.isEnabled = true
            fallButton.isEnabled = false
            climbButton.alpha = 1.0f
            fallButton.alpha = 0.4f

            // Log the current hold and score after a reset for a debug trace
            Log.d("Reset", "Hold: $currentHold | Score: $currentScore")
            scoreDisplay.text = "$currentScore"

            savedHold = currentHold // Save the updated values to preserve the state
            savedScore = currentScore
            savedfall = false
        }
    }
}