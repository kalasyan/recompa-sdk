package io.github.kalasyan.recompa.sdk

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract

/**
 * Asks Recompa for a file by its asset id (see [RecompaSdk.pickAssetContract]). The result
 * has the file, or why there is none ([RecompaProtocol.ERROR_NOT_INSTALLED] when Recompa
 * is not installed).
 */
class PickAssetContract : ActivityResultContract<String, RecompaPick>() {
    override fun createIntent(context: Context, input: String): Intent = RecompaSdk.pickAssetIntent(input)

    override fun getSynchronousResult(context: Context, input: String): SynchronousResult<RecompaPick>? =
        if (RecompaSdk.isRecompaInstalled(context)) null
        else SynchronousResult(RecompaPick(null, RecompaProtocol.ERROR_NOT_INSTALLED))

    override fun parseResult(resultCode: Int, intent: Intent?): RecompaPick = RecompaSdk.pickResult(resultCode, intent)
}
