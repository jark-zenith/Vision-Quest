package com.teravex.visionquest

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var video: VideoView
    private lateinit var home: View
    private lateinit var status: TextView
    private data class OpeningClip(val title: String, val assetPath: String)
    private val openingSequence = listOf(
        OpeningClip("INTRO", "videos/01-intro.mp4"),
        OpeningClip("WHO AM I", "videos/02-who-am-i.mp4")
    )
    private var nextClipIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        setContentView(R.layout.activity_main)
        video = VideoView(this)
        home = findViewById(R.id.homePanel)
        status = findViewById(R.id.statusText)
        (home.parent as? ViewGroup)?.addView(video, 0, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        video.visibility = View.GONE
        video.setOnCompletionListener { playNextClip() }
        video.setOnErrorListener { _, what, extra ->
            showHome("Opening video unavailable (" + what + "/" + extra + ").")
            true
        }
        bind(R.id.visionCore, "Vision AI", "Vision AI selected. Live AI is not connected yet.")
        bind(R.id.timeLab, "Time Travel Lab", "Time Lab selected. Research backend connection is pending.")
        bind(R.id.experiments, "Experiments", "Experiment desk selected. Storage is not connected yet.")
        bind(R.id.memory, "Memory", "Memory selected. No cloud memory is enabled.")
        bind(R.id.missions, "Missions", "Mission Control selected. System overview is in preview mode.")
        bind(R.id.appLibrary, "App library", "App library selected. More modules are coming.")
        bind(R.id.settingsButton, "Settings", "Settings selected. Native preferences are being built.")
        bind(R.id.deviceHub, "Device hub", "Device hub requires Android permissions and native integrations.")
        playNextClip()
    }

    private fun bind(id: Int, label: String, message: String) {
        findViewById<Button>(id).setOnClickListener {
            showHome(message)
            Toast.makeText(this, label, Toast.LENGTH_SHORT).show()
        }
    }

    private fun playNextClip() {
        if (nextClipIndex >= openingSequence.size) {
            showHome("Your next horizon starts here.")
            return
        }
        val clip = openingSequence[nextClipIndex++]
        try {
            assets.open(clip.assetPath).use { input ->
                if (input.read() == -1) throw IllegalStateException("Empty asset")
            }
            home.visibility = View.GONE
            video.visibility = View.VISIBLE
            video.setVideoURI(Uri.parse("file:///android_asset/" + clip.assetPath))
            video.setOnPreparedListener { player ->
                player.isLooping = false
                player.start()
            }
        } catch (_: Exception) {
            showHome("Opening sequence unavailable: " + clip.title + ".")
        }
    }

    private fun showHome(message: String) {
        video.stopPlayback()
        video.visibility = View.GONE
        home.visibility = View.VISIBLE
        status.text = message
        findViewById<TextView>(R.id.clockText).text =
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (home.visibility == View.VISIBLE) super.onBackPressed()
        else showHome("Opening sequence skipped.")
    }
}