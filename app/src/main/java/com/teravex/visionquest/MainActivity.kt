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
    private val sequence = listOf("videos/01-intro.mp4", "videos/02-who-am-i.mp4")
    private var index = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        setContentView(R.layout.activity_main)
        video = findViewById(R.id.introVideo)
        home = findViewById(R.id.homePanel)
        status = findViewById(R.id.statusText)
        video.setOnCompletionListener { playNext() }
        video.setOnErrorListener { _, _, _ -> playNext(); true }
        playNext()
    }

    private fun playNext() {
        if (index >= sequence.size) { showHome(); return }
        val asset = sequence[index++]
        try {
            assets.open(asset).use { if (it.available() <= 0) { playNext(); return } }
            home.visibility = View.GONE
            video.visibility = View.VISIBLE
            video.setVideoURI(Uri.parse("file:///android_asset/$asset"))
            video.start()
        } catch (_: Exception) { playNext() }
    }

    private fun showHome() {
        video.visibility = View.GONE
        home.visibility = View.VISIBLE
        status.text = "Your journey begins here."
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() { if (home.visibility == View.VISIBLE) super.onBackPressed() else { video.stopPlayback(); showHome() } }
}
