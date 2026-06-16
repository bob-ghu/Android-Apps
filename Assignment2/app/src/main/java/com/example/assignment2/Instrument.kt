package com.example.assignment2

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Instrument(val image: Int, val name: Int, val desc: Int, val cost: Int,
                      var rating: Float, var addOns: Int, var monthsRented: Int) : Parcelable { }