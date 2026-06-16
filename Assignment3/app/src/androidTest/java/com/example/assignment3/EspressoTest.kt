package com.example.assignment3

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.espresso.Espresso.*
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.assertion.ViewAssertions.*
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.jvm.java

@LargeTest
@RunWith(AndroidJUnit4::class)
class EspressoTest {
    @Rule
    @JvmField
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testSongAdd() { // Test navigation to Add Song form and confirm cancellation via dialog
        onView(withId(R.id.buttonAdd)).perform(click())

        onView(withText("Add Song")).check(matches(isDisplayed()))
        pressBack()

        onView(withText("Discard Changes?")).inRoot(isDialog()).check(matches(isDisplayed()))
        onView(withText("Discard")).inRoot(isDialog()).check(matches(isDisplayed())).perform(click())

        onView(withId(R.id.buttonAdd)).check(matches(isDisplayed()))
    }
}