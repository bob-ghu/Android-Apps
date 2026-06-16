package com.example.assignment3

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity.RESULT_OK
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.activityViewModels
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.database.FirebaseDatabase
import java.io.File
import java.util.Locale

class SongPlayerFragment : Fragment() {
    // Access shared ViewModel for song data
    private val sharedViewModel: SharedViewModel by activityViewModels()

    // Animation objects for vinyl and cover rotation
    private lateinit var rotateAnimatorVinyl: ObjectAnimator
    private lateinit var rotateAnimatorCover: ObjectAnimator

    // File reference for the current song
    private lateinit var songFile: File

    // Inflate and return the layout for the song player fragment
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_song_player, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //  Bind all UI elements in the fragment
        val vinyl = view.findViewById<ImageView>(R.id.vinyl)
        val vinylStylus = view.findViewById<ImageView>(R.id.vinylStylus)
        val coverImage = view.findViewById<ImageView>(R.id.vinylCoverImage)

        val songName = view.findViewById<TextView>(R.id.songName)
        val artistName = view.findViewById<TextView>(R.id.artistName)
        val songGenre = view.findViewById<TextView>(R.id.songGenre)
        val releaseYear = view.findViewById<TextView>(R.id.releaseYear)

        val buttonFavourite = view.findViewById<ImageButton>(R.id.buttonFavourite)
        val buttonOptions = view.findViewById<ImageButton>(R.id.buttonOptions)

        val songDuration = view.findViewById<TextView>(R.id.songDuration)

        val buttonPlayPause = view.findViewById<ImageButton>(R.id.buttonPlayPause)
        val buttonNext = view.findViewById<ImageButton>(R.id.buttonNext)
        val buttonPrevious = view.findViewById<ImageButton>(R.id.buttonPrevious)

        // Variables for animations and playback state
        val rotationDurationVinyl = 5000L
        val rotationDurationCover = 10000L
        var currentRotationVinyl = 0f
        var currentRotationCover = 0f
        var isPlaying = false

        // Observe selected song data and update UI elements
        sharedViewModel.selectedSong.observe(viewLifecycleOwner) { song ->
            song?.let {
                songName.text = it.name
                artistName.text = it.artist
                songGenre.text = it.genre
                releaseYear.text = it.year.toString()
                buttonFavourite.setImageResource(
                    if (it.favourite) R.drawable.star_full else R.drawable.star_empty
                )

                val coverFile = File(it.coverFile)
                if (coverFile.exists()) {
                    coverImage.setImageURI(Uri.fromFile(coverFile))
                } else {
                    coverImage.setImageResource(R.drawable.placeholder)
                }

                songFile = File(it.songFile)
                if (songFile.exists()) {
                    val retriever = MediaMetadataRetriever()
                    retriever.setDataSource(songFile.absolutePath)
                    val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    retriever.release()

                    val durationMillis = durationStr?.toLongOrNull() ?: 0L
                    val minutes = durationMillis / 1000 / 60
                    val seconds = (durationMillis / 1000) % 60
                    songDuration.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
                }
            }
        }

        // Toggle favourite status visually and update it in ViewModel when favourite button is clicked
        buttonFavourite.setOnClickListener {
            val song = sharedViewModel.selectedSong.value ?: return@setOnClickListener
            buttonFavourite.setImageResource(
                if (song.favourite) R.drawable.star_empty else R.drawable.star_full
            )
            val updateFavourite = !song.favourite
            sharedViewModel.updateFavourite(song.id, updateFavourite)
        }

        // Show popup menu with options to edit or delete the selected song
        buttonOptions.setOnClickListener { view ->
            val popup = PopupMenu(requireContext(), view, Gravity.END)
            popup.menuInflater.inflate(R.menu.song_options_menu, popup.menu)

            // Force icons to show in the popup menu using reflection
            val fields = popup.javaClass.declaredFields
            for (field in fields) {
                if (field.name == "mPopup") {
                    field.isAccessible = true
                    val menuPopupHelper = field.get(popup)
                    val classPopupHelper = Class.forName(menuPopupHelper.javaClass.name)
                    val setForceIcons = classPopupHelper.getMethod("setForceShowIcon", Boolean::class.java)
                    setForceIcons.invoke(menuPopupHelper, true)
                    break
                }
            }

            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.songEdit -> {
                        // Launch the SongEditorActivity to edit the selected song
                        val intent = Intent(requireContext(), SongEditorActivity::class.java)
                        intent.putExtra("IS_EDITING", true)
                        intent.putExtra("SELECTED_SONG", sharedViewModel.selectedSong.value)
                        resultLauncher.launch(intent)
                        true
                    }
                    R.id.songDelete -> {
                        // Show confirmation dialog before deleting the song and its file
                        AlertDialog.Builder(requireContext())
                            .setTitle("Delete Song?")
                            .setMessage("Are you sure you want to delete this song?")
                            .setPositiveButton("Delete") { _, _ ->
                                val song = sharedViewModel.selectedSong.value ?: return@setPositiveButton
                                try {
                                    val songAudioFile = File(song.songFile)
                                    val songCoverFile = File(song.coverFile)

                                    if (songAudioFile.exists()) songAudioFile.delete()
                                    if (songCoverFile.exists()) songCoverFile.delete()
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    Toast.makeText(requireContext(), "Failed to delete song files", Toast.LENGTH_SHORT).show()
                                }

                                // Remove song entry from Firebase
                                val databaseRef = FirebaseDatabase.getInstance().getReference("songs").child(song.id)
                                databaseRef.removeValue()
                                    .addOnSuccessListener {
                                        Toast.makeText(requireContext(), "Song deleted successfully", Toast.LENGTH_SHORT).show()
                                        // Navigate back to song list fragment after deletion
                                        requireActivity().supportFragmentManager.beginTransaction()
                                            .replace(R.id.fragmentContainerView, SongListFragment())
                                            .commit()

                                        requireActivity().findViewById<BottomNavigationView>(R.id.bottomNavigationView)
                                            .selectedItemId = R.id.nav_home
                                    }
                                    .addOnFailureListener {
                                        Toast.makeText(requireContext(), "Failed to delete song from database", Toast.LENGTH_SHORT).show()
                                    }
                            }.setNegativeButton("Cancel") { dialog, _ ->
                                dialog.dismiss()
                            }.show()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        // Skip to the next song and reset animations and UI to initial state
        buttonNext.setOnClickListener {
            sharedViewModel.playNext()
            buttonPlayPause.setImageResource(R.drawable.play)

            if (::rotateAnimatorVinyl.isInitialized && rotateAnimatorVinyl.isRunning) {
                rotateAnimatorVinyl.cancel()
            }
            if (::rotateAnimatorCover.isInitialized && rotateAnimatorCover.isRunning) {
                rotateAnimatorCover.cancel()
            }
            coverImage.rotation = 0f
            vinyl.rotation = 0f
            vinylStylus.rotation = -35f
        }

        // Return to the previous song and reset animations and UI to initial state
        buttonPrevious.setOnClickListener {
            sharedViewModel.playPrevious()
            buttonPlayPause.setImageResource(R.drawable.play)

            if (::rotateAnimatorVinyl.isInitialized && rotateAnimatorVinyl.isRunning) {
                rotateAnimatorVinyl.cancel()
            }
            if (::rotateAnimatorCover.isInitialized && rotateAnimatorCover.isRunning) {
                rotateAnimatorCover.cancel()
            }
            coverImage.rotation = 0f
            vinyl.rotation = 0f
            vinylStylus.rotation = -35f
        }

        buttonPlayPause.setOnClickListener {
            if (isPlaying) {
                // Pause playback animation and stop vinyl/cover rotation, and save rotation states
                isPlaying = false
                vinylStylus.animate().rotation(-35f).setDuration(100).start()
                buttonPlayPause.setImageResource(R.drawable.play)

                currentRotationVinyl = vinyl.rotation % 360
                currentRotationCover = coverImage.rotation % 360
                if (::rotateAnimatorVinyl.isInitialized && rotateAnimatorVinyl.isRunning) {
                    rotateAnimatorVinyl.cancel()
                }
                if (::rotateAnimatorCover.isInitialized && rotateAnimatorCover.isRunning) {
                    rotateAnimatorCover.cancel()
                }
            }
            else {
                // Resume playback animation and rotate vinyl/cover continuously from current angles
                isPlaying = true
                vinylStylus.animate().rotation(-10f).setDuration(100).start()
                buttonPlayPause.setImageResource(R.drawable.pause)

                // Create and start vinyl/cover rotation animation from current angle, looping infinitely
                rotateAnimatorVinyl = ObjectAnimator.ofFloat(vinyl, "rotation", currentRotationVinyl, currentRotationVinyl + 360f).apply {
                    duration = rotationDurationVinyl
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = LinearInterpolator()
                    addUpdateListener {
                        currentRotationVinyl = vinyl.rotation % 360
                    }
                    start()
                }
                rotateAnimatorCover = ObjectAnimator.ofFloat(coverImage, "rotation", currentRotationCover, currentRotationCover + 360f).apply {
                    duration = rotationDurationCover
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = LinearInterpolator()
                    addUpdateListener {
                        currentRotationCover = coverImage.rotation % 360
                    }
                    start()
                }
            }
        }
    }

    // Handle result from SongEditorActivity: update selected song in ViewModel if an existing song was edited
    val resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            result ->
        if (result.resultCode == RESULT_OK) {
            val songId = result.data?.getParcelableExtra<Song>("UPDATED_SONG")?.id
            sharedViewModel.selectSongById(songId.toString())
        }
    }
}