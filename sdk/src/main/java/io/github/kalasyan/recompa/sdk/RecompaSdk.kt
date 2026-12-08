package io.github.kalasyan.recompa.sdk

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle

/**
 * Entry point of the library.
 *
 * ```kotlin
 * // In the activity Recompa opens (the launcher one):
 * RecompaSdk.launch(intent)?.asset("rom")?.let { rom -> rom.copyTo(this, File(filesDir, "rom.z64")) }
 * ```
 */
object RecompaSdk {
    /**
     * The package the library talks to. Only change it to test against a preview build of
     * Recompa (and declare that package in your manifest's `<queries>`).
     */
    @JvmStatic
    var recompaPackage: String = RecompaProtocol.RECOMPA_PACKAGE

    /** The files Recompa sent when it opened the port, or null when it was opened another way. */
    @JvmStatic
    fun launch(intent: Intent?): RecompaLaunch? {
        intent ?: return null
        if (!intent.hasExtra(RecompaProtocol.EXTRA_PROTOCOL)) return null
        val portId = intent.getStringExtra(RecompaProtocol.EXTRA_PORT_ID) ?: return null
        return RecompaLaunch(
            protocol = intent.getIntExtra(RecompaProtocol.EXTRA_PROTOCOL, 0),
            portId = portId,
            recompaVersion = intent.getStringExtra(RecompaProtocol.EXTRA_RECOMPA_VERSION),
            assets = assets(intent.getBundleExtra(RecompaProtocol.EXTRA_ASSETS)),
        )
    }

    /** Whether Recompa is installed (needs the library's `<queries>`, already in its manifest). */
    @JvmStatic
    fun isRecompaInstalled(context: Context): Boolean = try {
        context.packageManager.getPackageInfo(recompaPackage, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }

    /** The intent that asks Recompa for the asset [assetId]. */
    @JvmStatic
    fun pickAssetIntent(assetId: String): Intent =
        Intent(RecompaProtocol.ACTION_PICK_ASSET)
            .setPackage(recompaPackage)
            .putExtra(RecompaProtocol.EXTRA_ASSET_ID, assetId)

    /**
     * Asks Recompa for the asset [assetId] with `startActivityForResult`, for activities that
     * don't use AndroidX Activity. Pass the result to [pickResult] in `onActivityResult`.
     * Returns false when Recompa is not installed.
     */
    @JvmStatic
    @Suppress("DEPRECATION")
    fun requestAsset(activity: Activity, assetId: String, requestCode: Int): Boolean = try {
        activity.startActivityForResult(pickAssetIntent(assetId), requestCode)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }

    /** What [requestAsset] (or [pickAssetIntent]) got back. */
    @JvmStatic
    fun pickResult(resultCode: Int, data: Intent?): RecompaPick {
        if (resultCode == Activity.RESULT_OK && data != null) {
            val assets = assets(data.getBundleExtra(RecompaProtocol.EXTRA_ASSETS))
            val asked = data.getStringExtra(RecompaProtocol.EXTRA_ASSET_ID)
            val asset = (asked?.let(assets::get) ?: assets.values.firstOrNull())
                ?: data.data?.let { RecompaAsset(asked ?: "", it, it.lastPathSegment ?: "", "", -1) }
            if (asset != null) return RecompaPick(asset, null)
        }
        return RecompaPick(null, data?.getStringExtra(RecompaProtocol.EXTRA_ERROR) ?: RecompaProtocol.ERROR_CANCELLED)
    }

    /**
     * The same as [requestAsset] for AndroidX Activity's result API:
     * `registerForActivityResult(RecompaSdk.pickAssetContract()) { pick -> ... }.launch("rom")`.
     * Needs `androidx.activity` in the app (every AndroidX app has it).
     */
    @JvmStatic
    fun pickAssetContract(): PickAssetContract = PickAssetContract()

    /** Opens the port's page in Recompa (`recompa://port/<id>`). Returns false when nothing can open it. */
    @JvmStatic
    fun openInRecompa(context: Context, portId: String): Boolean = try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("recompa://port/" + Uri.encode(portId)))
            .setPackage(recompaPackage)
        if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }

    private fun assets(bundle: Bundle?): Map<String, RecompaAsset> {
        bundle ?: return emptyMap()
        val out = LinkedHashMap<String, RecompaAsset>()
        for (id in bundle.keySet().sorted()) {
            RecompaAsset.from(id, bundle.getBundle(id))?.let { out[id] = it }
        }
        return out
    }
}
