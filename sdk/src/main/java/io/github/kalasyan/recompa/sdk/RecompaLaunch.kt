package io.github.kalasyan.recompa.sdk

/** What Recompa sent when it opened the port (see [RecompaSdk.launch]). */
class RecompaLaunch(
    /** The protocol version Recompa speaks. */
    val protocol: Int,
    /** The port's id in the Recompa catalog. */
    val portId: String,
    /** Recompa's version, for example "0.7.0". */
    val recompaVersion: String?,
    /** The files Recompa prepared, by asset id. Empty when the player has not prepared any yet. */
    val assets: Map<String, RecompaAsset>,
) {
    /** The file with that id, or null. */
    fun asset(id: String): RecompaAsset? = assets[id]

    override fun toString(): String = "RecompaLaunch(port=$portId, recompa=$recompaVersion, assets=${assets.values})"
}
