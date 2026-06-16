package com.example.assignment3

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class SharedViewModel : ViewModel() {

    // LiveData to hold and expose the currently selected song
    private val _selectedSong = MutableLiveData<Song?>()
    val selectedSong: LiveData<Song?> get() = _selectedSong

    // Reference to the "songs" node in Firebase
    private val databaseRef = FirebaseDatabase.getInstance().getReference("songs")

    // Firebase listener and reference for tracking the currently selected song in the database
    private var songListener: ValueEventListener? = null
    private var currentSongRef: DatabaseReference? = null

    // Local list of songs and index to track the currently selected song
    private val songList = mutableListOf<Song>()
    private var currentIndex: Int = -1

    // Automatically load all songs from Firebase when the ViewModel is created
    init {
        loadAllSongs()
    }

    // Fetch all songs from Firebase and store them in the local song list
    private fun loadAllSongs() {
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                songList.clear()
                for (child in snapshot.children) {
                    val song = child.getValue(Song::class.java)
                    if (song != null) {
                        songList.add(song)
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e("ViewModel", "Failed to load songs", error.toException())
            }
        })
    }

    // Select a song by ID from the local list or fetch from Firebase if not loaded
    fun selectSongById(songId: String) {
        currentIndex = songList.indexOfFirst { it.id == songId }
        if (currentIndex != -1) {
            val song = songList[currentIndex]
            _selectedSong.value = song
            observeRealtimeUpdates(song.id)
        }
        else {
            // Fallback for first-time access or when songList not yet loaded
            val songRef = databaseRef.child(songId)
            songRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val song = snapshot.getValue(Song::class.java)
                    if (song != null) {
                        _selectedSong.value = song
                        loadAllSongs() // Refresh full list
                        observeRealtimeUpdates(song.id)
                    }
                }
                override fun onCancelled(error: DatabaseError) {
                    Log.e("ViewModel", "Failed to fetch song by ID", error.toException())
                }
            })
        }
    }

    // Update the 'favourite' status of a song in Firebase
    fun updateFavourite(songId: String, newValue: Boolean) {
        databaseRef.child(songId).child("favourite").setValue(newValue)
    }

    // Move to the next song in the list, wrap around if at the end
    fun playNext() {
        if (songList.isEmpty()) return
        currentIndex = (currentIndex + 1) % songList.size
        val nextSong = songList[currentIndex]
        _selectedSong.value = nextSong
        observeRealtimeUpdates(nextSong.id)
    }

    // Move to the previous song in the list, wrap around if at the beginning
    fun playPrevious() {
        if (songList.isEmpty()) return
        currentIndex = if (currentIndex - 1 < 0) songList.size - 1 else currentIndex - 1
        val prevSong = songList[currentIndex]
        _selectedSong.value = prevSong
        observeRealtimeUpdates(prevSong.id)
    }

    // Listen for real-time updates to a specific song and update LiveData when changes occur
    private fun observeRealtimeUpdates(songId: String) {
        currentSongRef?.removeEventListener(songListener!!)

        val songRef = databaseRef.child(songId)
        songListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val updatedSong = snapshot.getValue(Song::class.java)
                if (updatedSong != null) {
                    _selectedSong.postValue(updatedSong)
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e("ViewModel", "Real-time update cancelled", error.toException())
            }
        }
        songRef.addValueEventListener(songListener!!)
        currentSongRef = songRef
    }

    // Remove Firebase listener to prevent memory leaks when ViewModel is destroyed
    override fun onCleared() {
        super.onCleared()
        // Cleanup when ViewModel is destroyed
        currentSongRef?.removeEventListener(songListener!!)
    }
}