package com.example.investigation

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.net.Uri
import android.widget.Button
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : AppCompatActivity() {

    // Declare and initialize video playback components for both VideoView and ExoPlayer
    private lateinit var videoView: VideoView
    private lateinit var exoPlayer: ExoPlayer
    private lateinit var exoPlayerView: PlayerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- Bind all UI elements in the Activity ---
        videoView = findViewById(R.id.videoView)
        exoPlayerView = findViewById(R.id.playerView)

        val buttonVideoView = findViewById<Button>(R.id.buttonVideoView)
        val buttonExoPlayer = findViewById<Button>(R.id.buttonExoPlayer)
        val buttonDestroyExoPlayer = findViewById<Button>(R.id.buttonDestroyExoPlayer)
        val buttonDestroyVideoView = findViewById<Button>(R.id.buttonDestroyVideoView)

        // VideoView Test
        buttonVideoView.setOnClickListener {
            val uri = Uri.parse("android.resource://$packageName/${R.raw.sample_video}")
            videoView.setVideoURI(uri)
            videoView.start()
        }

        // Release VideoView resources
        buttonDestroyVideoView.setOnClickListener {
            if (videoView.isPlaying) {
                videoView.stopPlayback()
            }
            videoView.setVideoURI(null)
            videoView.clearFocus()
            Toast.makeText(this, "VideoView cleared", Toast.LENGTH_SHORT).show()
        }

        // ExoPlayer Test
        buttonExoPlayer.setOnClickListener {
            if (exoPlayerView.player == null) {
                val uri = Uri.parse("android.resource://$packageName/${R.raw.sample_video}")
                exoPlayer = ExoPlayer.Builder(this).build()
                exoPlayerView.player = exoPlayer
                val mediaItem = MediaItem.fromUri(uri)
                exoPlayer.setMediaItem(mediaItem)
                exoPlayer.prepare()
                exoPlayer.play()
            }
        }

        // Release ExoPlayer resources
        buttonDestroyExoPlayer.setOnClickListener {
            if (::exoPlayer.isInitialized) {
                exoPlayer.stop()
                exoPlayer.clearMediaItems()
                exoPlayer.release()
                exoPlayerView.player = null

                System.gc()

                Toast.makeText(this, "ExoPlayer released", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Release ExoPlayer resources when app is destroyed
    override fun onDestroy() {
        super.onDestroy()
        if (::exoPlayer.isInitialized) {
            exoPlayer.release()
        }
    }
}