package io.github.kalasyan.recompa.sdk

/** The answer to [RecompaSdk.requestAsset]: the file, or why there is none. */
class RecompaPick(
    /** The file, when Recompa gave one. */
    val asset: RecompaAsset?,
    /** One of RecompaProtocol.ERROR_..., when it did not. */
    val error: String?,
) {
    val isSuccess: Boolean get() = asset != null

    override fun toString(): String = if (asset != null) "RecompaPick($asset)" else "RecompaPick(error=$error)"
}
