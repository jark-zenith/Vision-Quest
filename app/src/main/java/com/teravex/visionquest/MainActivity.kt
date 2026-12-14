package com.teravex.visionquest

import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var video: VideoView
    private lateinit var homeContent: LinearLayout
    private lateinit var statusText: TextView
    private lateinit var appGrid: GridLayout
    private var clipIndex = 0
    private val clips = listOf("videos/01-intro.mp4", "videos/02-who-am-i.mp4")
    private val bg = Color.rgb(8, 9, 18)
    private val white = Color.rgb(244, 243, 255)
    private val muted = Color.rgb(165, 170, 197)
    private val violet = Color.rgb(190, 177, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        setContentView(R.layout.activity_main)
        root = findViewById(R.id.launcherRoot)
        buildLauncher()
        playNextClip()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (::appGrid.isInitialized) {
            appGrid.columnCount = if (newConfig.screenWidthDp >= 600) 5 else 3
        }
    }

    private fun buildLauncher() {
        val scroll = ScrollView(this).apply { isFillViewport = true }
        homeContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(26), dp(22), dp(30))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(25, 23, 48), bg, Color.rgb(10, 20, 31)))
        }
        scroll.addView(homeContent)
        root.addView(scroll, FrameLayout.LayoutParams(-1, -1))
        label(homeContent, "✧  VISION QUEST", 12, violet, true)
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(26), 0, dp(3))
        }
        val time = TextView(this).apply {
            text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            textSize = 43f; setTextColor(white); typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        }
        val settings = button("⚙", false).apply { setOnClickListener { openSettings() } }
        top.addView(time, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(settings)
        homeContent.addView(top)
        label(homeContent, SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()), 12, muted, false)
        val hero = card()
        hero.setPadding(dp(18), dp(20), dp(18), dp(18))
        label(hero, "VISION · YOUR AI COMPANION", 10, violet, true)
        label(hero, "Beyond the known.\nInto the possible.", 27, white, false)
        label(hero, "One interface across your devices. Your gateway to discovery, research and the apps on your phone.", 12, muted, false)
        val heroButtons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        heroButtons.addView(button("OPEN VISION  ✧", true).apply { setOnClickListener { showMessage("Vision AI", "The Vision conversation module will connect to its AI provider in a later build.") } })
        heroButtons.addView(button("TIME LAB  ⌛", false).apply { setOnClickListener { showMessage("Time Travel Lab", "Research connection is not configured yet.") } })
        hero.addView(heroButtons)
        homeContent.addView(hero)
        label(homeContent, "YOUR PHONE APPS", 13, white, true).setPadding(0, dp(24), 0, dp(8))
        label(homeContent, "Tap an app to launch it. This list is discovered from Android.", 11, muted, false)
        appGrid = GridLayout(this).apply { columnCount = if (resources.configuration.screenWidthDp >= 600) 5 else 3 }
        homeContent.addView(appGrid)
        refreshInstalledApps()
        label(homeContent, "VISION QUEST MODULES", 13, white, true).setPadding(0, dp(22), 0, dp(8))
        val modules = GridLayout(this).apply { columnCount = 2 }
        val moduleItems = listOf(
            "✧  Vision AI" to "AI companion interface",
            "⌛  Time Travel Lab" to "Research workspace",
            "◉  Experiments" to "Hypothesis and test desk",
            "▤  Memory Vault" to "Consent-first continuity",
            "⌁  Mission Control" to "System status",
            "▦  App Library" to "Installed phone apps",
            "⚙  Android Settings" to "Device preferences",
            "↻  Refresh Apps" to "Rescan installed apps"
        )
        moduleItems.forEachIndexed { index, item ->
            val b = button(item.first, false)
            b.textSize = 12f
            b.gravity = Gravity.CENTER_VERTICAL
            b.setOnClickListener {
                when (index) {
                    0 -> showMessage("Vision AI", "Vision's AI provider is not connected in this build.")
                    1 -> showMessage("Time Travel Lab", "The Time Lab backend is not connected yet.")
                    2 -> showMessage("Experiments", "Experiment storage will be added with the research backend.")
                    3 -> showMessage("Memory Vault", "Memory is not enabled until consent and storage are configured.")
                    4 -> showMessage("Mission Control", "Launcher interface is active. AI and research integrations are pending.")
                    5 -> showAppLibrary()
                    6 -> openSettings()
                    7 -> refreshInstalledApps()
                }
            }
            val lp = GridLayout.LayoutParams().apply {
                width = 0; height = dp(54); columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(4), dp(4), dp(4), dp(4))
            }
            modules.addView(b, lp)
        }
        homeContent.addView(modules)
        statusText = label(homeContent, "VISION CORE  ·  INTERFACE READY", 10, muted, false)
        statusText.setPadding(0, dp(20), 0, 0)
        statusText.text = "VISION CORE  ·  READY     /     " + appGrid.childCount + " PHONE APPS FOUND"
    }

    private fun refreshInstalledApps() {
        appGrid.removeAllViews()
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps: List<ResolveInfo> = packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
        apps.forEach { info ->
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(10), dp(4), dp(10))
                background = rounded(Color.argb(18, 255, 255, 255), 16)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    val launch = packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
                    if (launch != null) startActivity(launch)
                    else Toast.makeText(this@MainActivity, "Unable to launch this app.", Toast.LENGTH_SHORT).show()
                }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(info.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            tile.addView(icon, LinearLayout.LayoutParams(dp(42), dp(42)))
            val name = TextView(this).apply {
                text = info.loadLabel(packageManager); textSize = 10f; setTextColor(white)
                gravity = Gravity.CENTER; maxLines = 2
            }
            tile.addView(name, LinearLayout.LayoutParams(-1, dp(36)))
            val lp = GridLayout.LayoutParams().apply {
                width = 0; height = dp(94)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(3), dp(3), dp(3), dp(3))
            }
            appGrid.addView(tile, lp)
        }
        if (::statusText.isInitialized) statusText.text = "VISION CORE  ·  READY     /     " + apps.size + " PHONE APPS FOUND"
    }

    private fun showAppLibrary() {
        refreshInstalledApps()
        Toast.makeText(this, "App library refreshed.", Toast.LENGTH_SHORT).show()
    }

    private fun openSettings() {
        try { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        catch (_: Exception) { startActivity(Intent(Settings.ACTION_APPLICATION_SETTINGS)) }
    }

    private fun playNextClip() {
        if (clipIndex >= clips.size) { showHome(); return }
        val path = clips[clipIndex++]
        video = VideoView(this)
        root.addView(video, FrameLayout.LayoutParams(-1, -1))
        video.setBackgroundColor(Color.BLACK)
        video.setOnCompletionListener { (video.tag as? View)?.let { root.removeView(it) }; root.removeView(video); playNextClip() }
        video.setOnErrorListener { _, _, _ -> (video.tag as? View)?.let { root.removeView(it) }; root.removeView(video); playNextClip(); true }
        try {
            assets.open(path).use { if (it.read() == -1) throw IllegalStateException("Empty video") }
            video.setVideoURI(Uri.parse("file:///android_asset/" + path))
            video.setOnPreparedListener { player ->
                player.isLooping = false
                player.setVolume(1f, 1f)
                fitVideoToScreen(video, player.videoWidth, player.videoHeight)
                player.start()
            }
        } catch (_: Exception) {
            root.removeView(video); playNextClip()
        }
        val skip = button("SKIP INTRO  →", false).apply {
            setOnClickListener { clipIndex = clips.size; try { video.stopPlayback() } catch (_: Exception) {}; root.removeView(video); showHome() }
        }
        val overlay = FrameLayout(this)
        val brand = label(LinearLayout(this), "✧  VISION QUEST", 11, white, true)
        val controls = LinearLayout(this).apply { gravity = Gravity.CENTER; setPadding(dp(12), dp(8), dp(12), dp(8)) }
        controls.addView(skip)
        overlay.addView(controls, FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL))
        overlay.addView(brand, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.START).apply { setMargins(dp(20), dp(22), 0, 0) })
        root.addView(overlay, FrameLayout.LayoutParams(-1, -1))
        video.tag = overlay
    }

    private fun fitVideoToScreen(target: VideoView, videoWidth: Int, videoHeight: Int) {
        if (videoWidth <= 0 || videoHeight <= 0) return
        root.post {
            val availableWidth = root.width.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels
            val availableHeight = root.height.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels
            val scale = minOf(
                availableWidth.toFloat() / videoWidth.toFloat(),
                availableHeight.toFloat() / videoHeight.toFloat()
            )
            val fittedWidth = (videoWidth * scale).toInt().coerceAtLeast(1)
            val fittedHeight = (videoHeight * scale).toInt().coerceAtLeast(1)
            target.layoutParams = FrameLayout.LayoutParams(
                fittedWidth, fittedHeight, Gravity.CENTER
            )
        }
    }

    private fun showHome() {
        (video.tag as? View)?.let { root.removeView(it) }
        if (::video.isInitialized) { try { video.stopPlayback() } catch (_: Exception) {}; root.removeView(video) }
        root.getChildAt(0)?.visibility = View.VISIBLE
    }

    private fun showMessage(title: String, message: String) {
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle(title).setMessage(message)
            .setPositiveButton("OK", null)
            .create()
        dialog.show()
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(Color.rgb(31, 28, 54), 22)
        setPadding(dp(15), dp(15), dp(15), dp(15))
        val lp = LinearLayout.LayoutParams(-1, -2); lp.setMargins(0, dp(12), 0, dp(8))
        layoutParams = lp
    }

    private fun button(textValue: String, primary: Boolean): Button = Button(this).apply {
        text = textValue; textSize = 10f; isAllCaps = false; setTextColor(if (primary) bg else white)
        background = rounded(if (primary) Color.rgb(205, 196, 255) else Color.rgb(48, 48, 73), 28)
        val lp = LinearLayout.LayoutParams(-2, dp(46)); lp.setMargins(dp(3), dp(12), dp(5), dp(2))
        layoutParams = lp
    }

    private fun label(parent: LinearLayout, value: String, size: Int, color: Int, bold: Boolean): TextView {
        val t = TextView(this).apply {
            text = value; textSize = size.toFloat(); setTextColor(color)
            if (bold) setTypeface(Typeface.DEFAULT, Typeface.BOLD)
            setPadding(0, dp(4), 0, dp(5))
        }
        parent.addView(t)
        return t
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat(); setStroke(dp(1), Color.argb(28, 255, 255, 255)) }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}