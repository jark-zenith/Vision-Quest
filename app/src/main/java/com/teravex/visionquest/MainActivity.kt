package com.teravex.visionquest

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.VideoView

class MainActivity : Activity() {
    private lateinit var video: VideoView
    private lateinit var home: LinearLayout
    private lateinit var status: TextView

    private data class OpeningClip(val title: String, val assetPath: String)

    private val openingSequence = listOf(
        OpeningClip("INTRO", "videos/01-intro.mp4"),
        OpeningClip("WHO AM I", "videos/02-who-am-i.mp4")
    )
    private var nextClipIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
        setContentView(R.layout.activity_main)

        video = findViewById(R.id.introVideo)
        home = findViewById(R.id.homePanel)
        status = findViewById(R.id.statusText)

        video.setOnCompletionListener { playNextClip() }
        video.setOnErrorListener { _, what, extra ->
            val failedClip = openingSequence.getOrNull(nextClipIndex - 1)
            val label = failedClip?.title ?: "Opening video"
            showHome("$label could not be played (media error $what/$extra).")
            true
        }

        playNextClip()
    }

    private fun playNextClip() {
        if (nextClipIndex >= openingSequence.size) {
            showHome("Your journey begins here.")
            return
        }

        val clip = openingSequence[nextClipIndex++]
        try {
            // Validate that the packaged asset exists and is readable before starting playback.
            assets.open(clip.assetPath).use { input ->
                if (input.read() == -1) {
                    throw IllegalStateException("Empty video asset: ${clip.assetPath}")
                }
            }

            home.visibility = View.GONE
            video.visibility = View.VISIBLE
            video.setOnPreparedListener { player ->
                player.isLooping = false
                player.start()
            }
            video.setVideoURI(Uri.parse("file:///android_asset/${clip.assetPath}"))
        } catch (_: Exception) {
            showHome("Opening sequence incomplete: ${clip.title} video is missing or unreadable.")
        }
    }

    private fun showHome(message: String) {
        video.stopPlayback()
        video.visibility = View.GONE
        home.visibility = View.VISIBLE
        status.text = message
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (home.visibility == View.VISIBLE) {
            super.onBackPressed()
        } else {
            showHome("Opening sequence skipped.")
        }
    }
}
