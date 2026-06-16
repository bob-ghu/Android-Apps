package com.example.assignment3

import android.os.Parcelable
import com.google.firebase.database.Exclude
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Song(val id: String = "",
                val name: String = "",
                val artist: String = "",
                val genre: String = "",
                var year: Int = 0,
                var favourite: Boolean = false,
                var coverFile: String = "",
                var songFile: String = "",
                var stability: Int = 0 ) : Parcelable { }