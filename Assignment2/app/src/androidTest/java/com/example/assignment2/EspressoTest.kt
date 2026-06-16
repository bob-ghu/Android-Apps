package com.example.assignment2

import android.view.View
import android.widget.SeekBar
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.espresso.Espresso.*
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.assertion.ViewAssertions.*
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.filters.LargeTest
import org.hamcrest.Matcher

import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@LargeTest
@RunWith(AndroidJUnit4::class)
class EspressoTest {
    @Rule
    @JvmField
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    var creditWallet = 1500

    var instruments: MutableList<Instrument> = mutableListOf(
        Instrument(R.drawable.clarinet, R.string.clarinet, R.string.clarinet_desc, 200, 0f, 0, 0),
        Instrument(R.drawable.guitar, R.string.guitar, R.string.guitar_desc, 100, 0f, 0, 0),
        Instrument(R.drawable.trumpet, R.string.trumpet, R.string.trumpet_desc, 300, 0f, 0, 0),
        Instrument(R.drawable.violin, R.string.violin, R.string.violin_desc, 150, 0f, 0, 0),
    )

    // Custom ViewAction to set the progress of a SeekBar in Espresso tests
    fun setSeekBarProgress(progress: Int): ViewAction {
        return object : ViewAction {
            override fun getConstraints(): Matcher<View> = isAssignableFrom(SeekBar::class.java)
            override fun getDescription(): String = "Set SeekBar progress to $progress"
            override fun perform(uiController: UiController?, view: View?) {
                val seekBar = view as SeekBar
                seekBar.progress = progress
            }
        }
    }

    @Test
    fun testPageChange() { // Check if UI elements are updated with correct instrument details during browsing
        var currentInstrument = 0 // Clarinet
        for (i in instruments.indices) {
            onView(withId(R.id.instrumentImage)).check(matches(withContentDescription(instruments[currentInstrument].name)))
            onView(withId(R.id.instrumentName)).check(matches(withText(instruments[currentInstrument].name)))
            onView(withId(R.id.instrumentDesc)).check(matches(withText(instruments[currentInstrument].desc)))
            onView(withId(R.id.creditCost)).check(matches(withText(instruments[currentInstrument].cost.toString())))
            onView(withId(R.id.nextButton)).perform(click())

            // Cycle to the beginning if the last instrument has been reached
            if (currentInstrument >= instruments.size) currentInstrument = 0
            else currentInstrument++
        }
    }

    @Test
    fun testParcelable() { // Check if InstrumentList Parcelable object is transmitted accurately between activities
        onView(withId(R.id.nextButton)).perform(click()) // Navigate to the Guitar Page
        onView(withId(R.id.instrumentCase)).perform(click()) // Checking "Instrument Case" Chip for Add-Ons
        onView(withId(R.id.rentButton)).perform(click())

        val currentInstrument = 1 // Guitar
        onView(withId(R.id.instrumentImage)).check(matches(withContentDescription(instruments[currentInstrument].name)))
        onView(withId(R.id.instrumentName)).check(matches(withText(instruments[currentInstrument].name)))
        onView(withId(R.id.instrumentDesc)).check(matches(withText(instruments[currentInstrument].desc)))
        onView(withId(R.id.instrumentCase)).check(matches(isChecked()))
        onView(withId(R.id.cleaningKit)).check(matches(isNotChecked()))
        onView(withId(R.id.totalCredits)).check(matches(withText(instruments[currentInstrument].cost.toString())))
    }

    @Test
    fun testCredit() { // Check if credits are correctly deducted during successful rentals and maintained during blocked rentals
        onView(withId(R.id.nextButton)).perform(click())
        onView(withId(R.id.nextButton)).perform(click()) // Navigate to the Trumpet Page
        onView(withId(R.id.rentButton)).perform(click())

        onView(withId(R.id.seekBar)).perform(setSeekBarProgress(5)) // 6-month rental: ¢1800 (¢300 over budget)
        onView(withId(R.id.saveButton)).perform(click())
        // Check if the wallet balance remains unchanged (Rental was blocked due to insufficient credit)
        onView(withId(R.id.currentCredits)).check(matches(withText(creditWallet.toString())))

        onView(withId(R.id.seekBar)).perform(setSeekBarProgress(2)) // 3-month rental: ¢900 (¢600 under budget)
        onView(withId(R.id.saveButton)).perform(click())
        // Check if the credits were debited correctly
        onView(withId(R.id.currentCredits)).check(matches(withText((creditWallet-900).toString())))
    }

    @Test
    fun testBackButton() { // Check if a confirmation dialog is properly displayed and ensure the credit wallet remains unaffected
        onView(withId(R.id.rentButton)).perform(click())
        pressBack()
        // Check if the cancellation confirmation dialog is displayed
        onView(withText("Cancel Confirmation")).inRoot(isDialog()).check(matches(isDisplayed()))

        // Confirm cancellation and return to the previous screen
        onView(withText("Yes")).inRoot(isDialog()).check(matches(isDisplayed())).perform(click())
        //  Check if the wallet balance remains unchanged (no rental was processed)
        onView(withId(R.id.currentCredits)).check(matches(withText("1500")))
    }
}