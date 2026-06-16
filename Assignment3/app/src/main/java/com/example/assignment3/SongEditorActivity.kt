package com.example.assignment3

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.graphics.drawable.toDrawable
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.database.FirebaseDatabase
import java.io.File
import java.io.FileOutputStream

class SongEditorActivity : AppCompatActivity() {

    // Launcher for file picker intent to select files (e.g., audio or image)
    private lateinit var filePickerLauncher: ActivityResultLauncher<Intent>

    // URIs for the selected cover image and song file from the file picker
    private lateinit var uploadedCoverUri : Uri
    private lateinit var uploadedSongUri : Uri
    private var coverUri = ""
    private var songUri = ""

    // Retrieve the display name of a file from its URI using the content resolver
    fun getFileName(context: Context, uri: Uri): String {
        return when (uri.scheme) {
            "content" -> {
                // Try querying the display name from the content provider
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (it.moveToFirst() && nameIndex != -1) {
                        return it.getString(nameIndex)
                    }
                }
                uri.lastPathSegment ?: "Missing"
            }
            else -> { uri.lastPathSegment ?: "Missing" }
        }
    }

    // Validate that the input field is not empty
    fun validateNotEmpty(textInputLayout: TextInputLayout, editText: TextInputEditText): Boolean {
        val text = editText.text?.toString()?.trim()
        return if (text.isNullOrEmpty()) {
            textInputLayout.error = " "
            return false
        }
        else {
            textInputLayout.error = null
            textInputLayout.isErrorEnabled = false
            return true
        }
    }

    // Save a file from a given URI into the app's internal 'uploads' directory and return the saved File
    fun saveFileToAppStorage(context: Context, uri: Uri): File? {
        try {
            val fileName = getFileName(context, uri)

            // Create (or get) the uploads folder inside internal storage
            val uploadsDir = File(context.filesDir, "uploads")
            if (!uploadsDir.exists()) {
                uploadsDir.mkdirs()
            }
            val destFile = File(uploadsDir, fileName)

            // Copy input stream from URI to destination file
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(destFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            Log.d("FileCopy", "File saved to: ${destFile.absolutePath}")
            return destFile

        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_song_editor)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get selected song and editing mode flag from intent extras
        val selectedSong = intent.getParcelableExtra<Song>("SELECTED_SONG")
        var isEditing = intent.getBooleanExtra("IS_EDITING", false)

        // --- Bind all UI elements in the song editor form ---
        val editHeader = findViewById<TextView>(R.id.editHeader)

        val uploadImageLabel = findViewById<TextView>(R.id.uploadImageLabel)
        val buttonUploadImage = findViewById<ImageButton>(R.id.buttonUploadImage)
        val uploadSongLabel = findViewById<TextView>(R.id.uploadSongLabel)
        val buttonUploadSong = findViewById<ImageButton>(R.id.buttonUploadSong)
        val songFileName = findViewById<TextView>(R.id.songFileName)

        val songNameLayout = findViewById<TextInputLayout>(R.id.inputNameLayout)
        val songName = findViewById<TextInputEditText>(R.id.inputName)
        val artistNameLayout = findViewById<TextInputLayout>(R.id.inputArtistLayout)
        val artistName = findViewById<TextInputEditText>(R.id.inputArtist)
        val songGenreLayout = findViewById<TextInputLayout>(R.id.inputGenreLayout)
        val songGenre = findViewById<TextInputEditText>(R.id.inputGenre)
        val releaseYearLayout = findViewById<TextInputLayout>(R.id.inputYearLayout)
        val releaseYear = findViewById<TextInputEditText>(R.id.inputYear)
        val switchFavourite = findViewById<Switch>(R.id.inputFavourite)
        val favouriteDisplay = findViewById<ImageView>(R.id.favouriteDisplay)

        val buttonSave = findViewById<Button>(R.id.buttonSave)

        var imageUploaded = false
        var songUploaded = false
        var fileType = ""

        // Saves a new song or updates an existing one in Firebase
        fun saveOrUpdateSong() {
            val databaseRef = FirebaseDatabase.getInstance().getReference("songs")
            val returnIntent = Intent()

            var coverFileString = "Missing"
            if (::uploadedCoverUri.isInitialized) {
                coverFileString = saveFileToAppStorage(this, uploadedCoverUri).toString()
            } else if (imageUploaded) {
                coverFileString = coverUri
            }

            var songFileString = "Missing"
            if (::uploadedSongUri.isInitialized) {
                songFileString = saveFileToAppStorage(this, uploadedSongUri).toString()
            } else if (songUploaded) {
                songFileString = songUri
            }

            if (isEditing && selectedSong != null) {
                val song = Song(
                    id = selectedSong.id,
                    name = songName.text.toString(),
                    artist = artistName.text.toString(),
                    genre = songGenre.text.toString(),
                    year = releaseYear.text.toString().toInt(),
                    favourite = switchFavourite.isChecked,
                    coverFile = coverFileString,
                    songFile = songFileString
                )

                databaseRef.child(song.id).setValue(song)
                    .addOnCompleteListener {
                        Toast.makeText(this, "Changes Saved", Toast.LENGTH_SHORT).show()
                        returnIntent.putExtra("UPDATED_SONG", song)
                        setResult(RESULT_OK, returnIntent)
                        finish()
                    }
                    .addOnFailureListener { err ->
                        Toast.makeText(this, "Error: ${err.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                val key = databaseRef.push().key
                if (key != null) {
                    val song = Song(
                        id = key,
                        name = songName.text.toString(),
                        artist = artistName.text.toString(),
                        genre = songGenre.text.toString(),
                        year = releaseYear.text.toString().toInt(),
                        favourite = switchFavourite.isChecked,
                        coverFile = coverFileString,
                        songFile = songFileString
                    )

                    databaseRef.child(key).setValue(song)
                        .addOnCompleteListener {
                            Toast.makeText(this, "Song Added", Toast.LENGTH_SHORT).show()
                            returnIntent.putExtra("NEW_SONG", song)
                            setResult(RESULT_OK, returnIntent)
                            finish()
                        }
                        .addOnFailureListener { err ->
                            Toast.makeText(this, "Error: ${err.message}", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(this, "Failed to generate song key", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // If editing, preload song data into UI. Otherwise, leave it empty by default
        if (isEditing) {
            editHeader.text = "Edit Song"
            imageUploaded = true
            songUploaded = true

            if (selectedSong != null) {
                if (selectedSong.coverFile != "Missing" && File(selectedSong.coverFile).exists()) {
                    buttonUploadImage.setImageURI(Uri.fromFile(File(selectedSong.coverFile)))
                }
                coverUri = selectedSong.coverFile

                if (selectedSong.songFile != "Missing" && File(selectedSong.songFile).exists()) {
                    buttonUploadSong.setImageDrawable(ContextCompat.getColor(this,R.color.background_white).toDrawable())
                    songFileName.text = getFileName(this, Uri.fromFile(File(selectedSong.songFile)))
                }
                songUri = selectedSong.songFile

                songName.setText(selectedSong.name)
                artistName.setText(selectedSong.artist)
                songGenre.setText(selectedSong.genre)
                releaseYear.setText(selectedSong.year.toString())

                if (selectedSong.favourite) {
                    switchFavourite.isChecked = true
                    favouriteDisplay.setImageResource(R.drawable.star_full)
                }
            }
        } else {
            editHeader.text = "Add Song"
        }

        // Launch file picker to select an image when the upload image button is clicked
        buttonUploadImage.setOnClickListener {
            fileType = "Image"
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
            }
            filePickerLauncher.launch(Intent.createChooser(intent, "Select a file"))
        }

        // Launch file picker to select a song when the upload song button is clicked
        buttonUploadSong.setOnClickListener {
            fileType = "Song"
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "audio/mpeg"
            }
            filePickerLauncher.launch(Intent.createChooser(intent, "Select a file"))
        }

        // Toggle the favourite star icon based on the switch state
        switchFavourite.setOnClickListener {
            if (switchFavourite.isChecked) favouriteDisplay.setImageResource(R.drawable.star_full)
            else favouriteDisplay.setImageResource(R.drawable.star_empty)
        }

        buttonSave.setOnClickListener {
            // Validate all input fields and required uploads
            var isValid = true

            if (!imageUploaded) {
                uploadImageLabel.setTextColor(ContextCompat.getColor(this, R.color.red))
                buttonUploadImage.background = ContextCompat.getDrawable(this, R.drawable.input_box_error)
            }
            if (!songUploaded) {
                uploadSongLabel.setTextColor(ContextCompat.getColor(this, R.color.red))
                buttonUploadSong.background = ContextCompat.getDrawable(this, R.drawable.input_box_error)
            }

            if (!validateNotEmpty(songNameLayout, songName)) isValid = false
            if (!validateNotEmpty(artistNameLayout, artistName)) isValid = false
            if (!validateNotEmpty(songGenreLayout, songGenre)) isValid = false

            if (releaseYear.text.toString().matches(Regex("\\d{4}"))) {
                releaseYearLayout.error = null
            }
            else {
                releaseYearLayout.error = "Enter a valid year"
                isValid = false
            }

            if ((!imageUploaded || !songUploaded) && isValid) {
                AlertDialog.Builder(this@SongEditorActivity)
                    .setTitle("Missing File Uploads")
                    .setMessage("You have not uploaded either a cover image or a song file. Would you still like to proceed?")
                    .setPositiveButton("Proceed") { _, _ ->
                        saveOrUpdateSong()
                    }.setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }.show()
            }
            else if (isValid) saveOrUpdateSong()
        }

        // Handle result from file picker and update UI for selected image or song file
        filePickerLauncher = registerForActivityResult(ActivityResultContracts
            .StartActivityForResult()) { result ->

            if (result.resultCode == RESULT_OK) {
                val data: Intent? = result.data
                val fileUri: Uri? = data?.data

                if (fileUri != null) {
                    if (fileType == "Image") {
                        buttonUploadImage.setImageURI(fileUri)
                        uploadImageLabel.setTextColor(ContextCompat.getColor(this, R.color.black))
                        buttonUploadImage.background = ContextCompat.getDrawable(this, R.drawable.input_box_outline)
                        imageUploaded = true
                        uploadedCoverUri = fileUri
                    }
                    else {
                        buttonUploadSong.setImageDrawable(ContextCompat.getColor(this,R.color.background_white).toDrawable())
                        songFileName.text = getFileName(this, fileUri)
                        uploadSongLabel.setTextColor(ContextCompat.getColor(this, R.color.black))
                        buttonUploadSong.background = ContextCompat.getDrawable(this, R.drawable.input_box_outline)
                        songUploaded = true
                        uploadedSongUri = fileUri
                    }
                }
            }
        }

        // Show confirmation dialog when back button is pressed to discard song changes or cancel adding
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val alertMsg = if (isEditing) "Are you sure you want to discard your changes to this song?"
                else "Are you sure you want to cancel adding this new song?"

                AlertDialog.Builder(this@SongEditorActivity)
                    .setTitle("Discard Changes?")
                    .setMessage(alertMsg)
                    .setPositiveButton("Discard") { _, _ ->
                        setResult(RESULT_CANCELED)
                        finish()
                    }.setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }.show()
            }
        })
    }
}