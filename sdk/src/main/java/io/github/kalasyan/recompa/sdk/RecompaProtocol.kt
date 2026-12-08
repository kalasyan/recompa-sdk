package io.github.kalasyan.recompa.sdk

/**
 * The names Recompa and a port use to talk to each other. They never change within a
 * protocol version; a new version only adds names.
 *
 * Usable from Java: `RecompaProtocol.EXTRA_ASSETS`.
 */
object RecompaProtocol {
    /** This library's protocol version, also declared in its manifest ([META_DATA_VERSION]). */
    const val VERSION: Int = 1

    /** Recompa's package name. */
    const val RECOMPA_PACKAGE: String = "io.github.kalasyan.recompa"

    const val PREFIX: String = "io.github.kalasyan.recompa.sdk."

    /** Meta-data the library adds to the port's manifest, with the protocol version as its value. */
    const val META_DATA_VERSION: String = PREFIX + "VERSION"

    /** Protocol version Recompa speaks (int). */
    const val EXTRA_PROTOCOL: String = PREFIX + "extra.PROTOCOL"

    /** The port's id in the Recompa catalog (String). */
    const val EXTRA_PORT_ID: String = PREFIX + "extra.PORT_ID"

    /** Recompa's version name, for example "0.7.0" (String). */
    const val EXTRA_RECOMPA_VERSION: String = PREFIX + "extra.RECOMPA_VERSION"

    /** Bundle: asset id -> Bundle with [KEY_URI], [KEY_NAME], [KEY_SHA1] and [KEY_SIZE]. */
    const val EXTRA_ASSETS: String = PREFIX + "extra.ASSETS"

    /** The asset a port asks for with [ACTION_PICK_ASSET] (String). */
    const val EXTRA_ASSET_ID: String = PREFIX + "extra.ASSET_ID"

    /** Why [ACTION_PICK_ASSET] failed: one of the ERROR_ values (String). */
    const val EXTRA_ERROR: String = PREFIX + "extra.ERROR"

    /** Ask Recompa for a file: start it for a result with [EXTRA_ASSET_ID], package [RECOMPA_PACKAGE]. */
    const val ACTION_PICK_ASSET: String = PREFIX + "action.PICK_ASSET"

    const val KEY_URI: String = "uri"
    const val KEY_NAME: String = "name"
    const val KEY_SHA1: String = "sha1"
    const val KEY_SIZE: String = "size"

    /** The calling app is not a port of the catalog. */
    const val ERROR_UNKNOWN_PORT: String = "unknown_port"

    /** The calling app is a port of the catalog, but signed with another key than the one Recompa knows. */
    const val ERROR_SIGNER_MISMATCH: String = "signer_mismatch"

    /** The port does not ask for a file with that id. */
    const val ERROR_UNKNOWN_ASSET: String = "unknown_asset"

    /** The player closed Recompa without choosing a file. */
    const val ERROR_CANCELLED: String = "cancelled"

    /** Recompa is not installed, or too old to answer (set by this library, never by Recompa). */
    const val ERROR_NOT_INSTALLED: String = "not_installed"
}
