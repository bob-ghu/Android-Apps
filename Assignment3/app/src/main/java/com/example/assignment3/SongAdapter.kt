package com.example.assignment3

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import java.io.File

// RecyclerView Adapter for displaying a list of songs and handling item clicks
class SongAdapter(private var originalList: List<Song>, private val onItemClick: (Song) -> Unit): RecyclerView.Adapter<CustomViewHolder>() {

    // Mutable copy of the original song list used for filtering and search operations
    private var filteredList = originalList.toMutableList()

    // Inflate the layout for each RecyclerView item and create a ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomViewHolder {
        val cellForRow = LayoutInflater.from(parent.context).inflate(R.layout.song_row_layout, parent, false)
        return CustomViewHolder(cellForRow)
    }

    // Return the number of items currently in the filtered song list
    override fun getItemCount(): Int = filteredList.size

    // Bind song data to each item view and handle item click events
    override fun onBindViewHolder(holder: CustomViewHolder, position: Int) {
        val song = filteredList[position]

        val coverFile = File(song.coverFile)
        if (coverFile.exists()) {
            holder.coverImage.setImageURI(Uri.fromFile(coverFile))
        } else {
            holder.coverImage.setImageResource(R.drawable.placeholder)
        }
        holder.songName.text = song.name
        holder.artistName.text = song.artist
        holder.songGenre.text = song.genre
        holder.releaseYear.text = song.year.toString()

        if (song.favourite) {
            holder.favouriteStar.visibility = View.VISIBLE
        } else {
            holder.favouriteStar.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            onItemClick(song)
        }
    }

    // Update the adapter with a new list of songs and reset any applied filters
    fun updateData(newList: List<Song>) {
        originalList = newList
        filteredList = newList.toMutableList()
        notifyDataSetChanged() // Notify the adapter that the entire dataset has changed and refresh all items
    }

    // Filter the song list based on search query, filter type (artist/genre/year/name), and favourite status
    fun filter(query: String, filterBy: String?, favouritesOnly: Boolean) {
        filteredList = originalList.filter { song ->
            val matchesFilter = when (filterBy) {
                "artist" -> song.artist.contains(query, ignoreCase = true)
                "genre" -> song.genre.contains(query, ignoreCase = true)
                "year" -> song.year.toString().contains(query)
                else -> song.name.contains(query, ignoreCase = true)
            }
            val matchesFavourite = !favouritesOnly || song.favourite
            matchesFilter && matchesFavourite
        }.toMutableList()
        notifyDataSetChanged()
    }
}