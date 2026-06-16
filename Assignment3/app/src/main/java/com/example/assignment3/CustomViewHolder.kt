package com.example.assignment3

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CustomViewHolder(view: View): RecyclerView.ViewHolder(view) {
    // Holds view references for each element in the RecyclerView song item
    val coverImage: ImageView = view.findViewById<ImageView>(R.id.rowCoverImage)
    val songName: TextView = view.findViewById<TextView>(R.id.rowSongName)
    val artistName: TextView = view.findViewById<TextView>(R.id.rowArtistName)
    val songGenre: TextView = view.findViewById<TextView>(R.id.rowSongGenre)
    val releaseYear: TextView = view.findViewById<TextView>(R.id.rowReleaseYear)
    val favouriteStar: ImageView = view.findViewById<ImageView>(R.id.favouriteStar)
}