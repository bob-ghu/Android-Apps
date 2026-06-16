package com.example.app6_intents_multiplepages

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class PersonClass(val cName: String, val cAge: Int) : Parcelable { }