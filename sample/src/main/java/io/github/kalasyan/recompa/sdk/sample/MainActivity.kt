package io.github.kalasyan.recompa.sdk.sample

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import io.github.kalasyan.recompa.sdk.RecompaAsset
import io.github.kalasyan.recompa.sdk.RecompaSdk
import java.io.File
import kotlin.concurrent.thread

/**
 * The smallest port that uses recompa-sdk: it shows the file Recompa sent when it opened
 * the app, and asks Recompa for one with "Pick with Recompa". Plain Activity and views, so
 * it works the same in ports that don't use AndroidX (see PickAssetContract for those that do).
 */
class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RecompaSdk.recompaPackage = BuildConfig.RECOMPA_PACKAGE
        status = TextView(this).apply { textSize = 16f; setPadding(0, 0, 0, 32) }
        val pick = Button(this).apply {
            text = "Pick with Recompa"
            setOnClickListener {
                if (!RecompaSdk.requestAsset(this@MainActivity, ASSET_ID, REQUEST_PICK)) {
                    show("Recompa is not installed.")
                }
            }
        }
        val open = Button(this).apply {
            text = "Open in Recompa"
            setOnClickListener { RecompaSdk.openInRecompa(this@MainActivity, BuildConfig.PORT_ID) }
        }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
            addView(TextView(context).apply { text = "Recompa SDK sample"; textSize = 24f })
            addView(status, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            addView(pick)
            addView(open)
        }
        setContentView(ScrollView(this).apply { addView(column) })
        handle(intent)
        // For tests over adb: `am start -n <sample>/.MainActivity --ez pick true` presses the button.
        if (savedInstanceState == null && intent.getBooleanExtra("pick", false)) pick.performClick()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent) {
        val launch = RecompaSdk.launch(intent)
        when {
            launch == null -> show("Not opened from Recompa. Recompa installed: ${RecompaSdk.isRecompaInstalled(this)}")
            launch.assets.isEmpty() -> show("Opened from Recompa ${launch.recompaVersion} for ${launch.portId}, without files.")
            else -> {
                show("Opened from Recompa ${launch.recompaVersion} for ${launch.portId}.")
                launch.assets.values.forEach(::receive)
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_PICK) return
        val pick = RecompaSdk.pickResult(resultCode, data)
        val asset = pick.asset
        if (asset == null) show("Recompa answered: ${pick.error}") else receive(asset)
    }

    /** Copies the file to the app's own storage, as a port should the first time. */
    private fun receive(asset: RecompaAsset) {
        append("Received ${asset.id}: ${asset.name} (${asset.size} bytes, SHA-1 ${asset.sha1}). Copying…")
        thread {
            val result = runCatching { asset.copyTo(this, File(filesDir, "assets/${asset.id}/${asset.name}")) }
            runOnUiThread {
                result.onSuccess { append("Copied and checked: ${it.path} (${it.length()} bytes).") }
                    .onFailure { append("Copy failed: ${it.message}") }
            }
        }
    }

    private fun show(text: String) { status.text = text }
    private fun append(text: String) { status.append("\n\n$text") }

    private companion object {
        const val ASSET_ID = "rom"
        const val REQUEST_PICK = 1
    }
}
