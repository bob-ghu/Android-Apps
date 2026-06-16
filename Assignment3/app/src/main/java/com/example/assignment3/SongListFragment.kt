package com.example.assignment3

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.SearchView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.ChipGroup
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase

class SongListFragment : Fragment() {
    // Initialize RecyclerView, its adapter, and access shared ViewModel for song data
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: SongAdapter
    private val sharedViewModel: SharedViewModel by activityViewModels()

    // Track current filter settings for search query, type, and favourites-only mode
    private var currentFilterType: String? = null
    private var currentQuery = ""
    private var filterFavouritesOnly = false
    private var isFavouriteFiltered = false

    // Load all songs from Firebase once, update adapter, and apply active filters
    private fun loadSongs() {
        val databaseRef = FirebaseDatabase.getInstance().getReference("songs")

        databaseRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val songList = mutableListOf<Song>()
                for (child in snapshot.children) {
                    val song = child.getValue(Song::class.java)
                    song?.let { songList.add(it) }
                }
                adapter.updateData(songList)
                applyFilter()
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Failed to read songs", error.toException())
            }
        })
    }

    // Inflate and return the layout for the song list fragment
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_song_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //  Bind all UI elements in the fragment
        val buttonAdd = view.findViewById<Button>(R.id.buttonAdd)
        val searchView = view.findViewById<SearchView>(R.id.searchView)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroup)
        val buttonFavourite = view.findViewById<ImageButton>(R.id.buttonFavouriteFilter)

        // Initialize RecyclerView and set its layout manager to a vertical linear layout
        recyclerView = view.findViewById(R.id.musicList)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Create adapter with click handler to select song and navigate to player
        adapter = SongAdapter(emptyList()) { selectedSong ->
            sharedViewModel.selectSongById(selectedSong.id)

            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainerView, SongPlayerFragment())
                .addToBackStack(null)
                .commit()

            requireActivity().findViewById<BottomNavigationView>(R.id.bottomNavigationView)
                .selectedItemId = R.id.nav_player
        }

        recyclerView.adapter = adapter // Assign the adapter to RecyclerView

        // Launch SongEditorActivity to add a new song
        buttonAdd.setOnClickListener {
            val intent = Intent(requireContext(), SongEditorActivity::class.java)
            intent.putExtra("IS_EDITING", false)
            intent.putExtra("SELECTED_SONG", sharedViewModel.selectedSong.value)
            resultLauncher.launch(intent)
        }

        // Update search query and apply filter whenever the search text changes or is submitted
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                currentQuery = query ?: ""
                applyFilter()
                return true
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                currentQuery = newText ?: ""
                applyFilter()
                return true
            }
        })

        // Update current filter type based on selected chip and apply filter
        chipGroup.setOnCheckedChangeListener { _, checkedId ->
            currentFilterType = when (checkedId) {
                R.id.chipArtist -> "artist"
                R.id.chipGenre -> "genre"
                R.id.chipYear -> "year"
                else -> null
            }
            applyFilter()
        }

        // Toggle favourites filter on button click, update icon, and apply filter accordingly
        buttonFavourite.setOnClickListener {
            if (isFavouriteFiltered) {
                buttonFavourite.setImageResource(R.drawable.star_empty)
                filterFavouritesOnly = !isFavouriteFiltered
                isFavouriteFiltered = false
            } else {
                buttonFavourite.setImageResource(R.drawable.star_full)
                filterFavouritesOnly = !isFavouriteFiltered
                isFavouriteFiltered = true
            }
            applyFilter()
        }
    }

    // Apply current search query, filter type, and favourites-only setting to adapter’s filter
    private fun applyFilter() {
        adapter.filter(currentQuery, currentFilterType, filterFavouritesOnly)
    }

    // Reload songs from database whenever fragment resumes to refresh displayed list
    override fun onResume() {
        super.onResume()
        loadSongs()
    }

    // Handle result from SongEditorActivity: update selected song in ViewModel if a new song was added
    val resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            result ->
        if (result.resultCode == RESULT_OK) {
            val songId = result.data?.getParcelableExtra<Song>("ADD_SONG")?.id
            sharedViewModel.selectSongById(songId.toString())
        }
    }
}