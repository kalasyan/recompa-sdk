package io.github.kalasyan.recompa.sdk

import android.content.Context
import android.net.Uri
import android.os.Bundle
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream

/**
 * A file Recompa hands to the port: the player's own copy, already checked against the
 * hashes in the catalog (and converted when the port asked for it).
 *
 * The read permission lasts while the port's task lives: copy the file to the port's own
 * storage ([copyTo]) the first time.
 */
class RecompaAsset(
    /** The asset's id in the catalog, for example "rom". */
    val id: String,
    val uri: Uri,
    /** The file's name, for example "Majora's Mask (USA).z64". */
    val name: String,
    /** Lowercase SHA-1 of the file, one of the catalog's accepted versions. */
    val sha1: String,
    /** Size in bytes, or -1 if Recompa did not say. */
    val size: Long,
) {
    /** Opens the file. Throws when the permission is gone (the task was closed). */
    @Throws(IOException::class)
    fun open(context: Context): InputStream =
        context.contentResolver.openInputStream(uri) ?: throw FileNotFoundException(uri.toString())

    /**
     * Copies the file to [target] (replacing it) and returns [target]. Files under 1 GB are
     * checked against [sha1] while they are copied; on a mismatch [target] is deleted and an
     * IOException thrown.
     */
    @Throws(IOException::class)
    fun copyTo(context: Context, target: File): File {
        target.parentFile?.mkdirs()
        val partial = File(target.path + ".part")
        try {
            open(context).use { input ->
                partial.outputStream().use { output ->
                    copyChecked(input, output, sha1.takeIf { size in 0 until CHECK_LIMIT })
                }
            }
            if (target.exists() && !target.delete()) throw IOException("cannot replace $target")
            if (!partial.renameTo(target)) throw IOException("cannot write $target")
        } finally {
            partial.delete()
        }
        return target
    }

    override fun toString(): String = "RecompaAsset(id=$id, name=$name, sha1=$sha1, size=$size)"

    internal companion object {
        /** Bigger files are copied without hashing them again: it would take too long on a phone. */
        const val CHECK_LIMIT = 1L shl 30

        @Suppress("DEPRECATION")
        fun from(id: String, bundle: Bundle?): RecompaAsset? {
            bundle ?: return null
            val uri = bundle.getParcelable<Uri>(RecompaProtocol.KEY_URI) ?: return null
            return RecompaAsset(
                id = id,
                uri = uri,
                name = bundle.getString(RecompaProtocol.KEY_NAME) ?: uri.lastPathSegment ?: id,
                sha1 = bundle.getString(RecompaProtocol.KEY_SHA1).orEmpty().lowercase(),
                size = bundle.getLong(RecompaProtocol.KEY_SIZE, -1L),
            )
        }
    }
}
