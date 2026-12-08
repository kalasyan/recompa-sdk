# recompa-sdk

*[Leer en español](README.es.md)*

A small Android library (Apache-2.0, no dependencies) for game ports in the
[Recompa](https://recompa.app) catalog. With it, your port receives the game file the
player already chose and checked in Recompa, with no file picker:

- **When Recompa opens your port**, it passes the files it prepared for it.
- **When your port asks**, with a "Pick with Recompa" button, Recompa lets the player
  choose the file, checks its hash against the catalog and hands it over.

Recompa only sends files to apps of its catalog signed with the key it knows, and only
files that match one of the hashes the catalog lists for your port.

To get your port into the catalog at all you don't need this library: a `recompa.json`
in your release is enough. See https://recompa.app/sdk/.

## Install

The library is built by [JitPack](https://jitpack.io/#kalasyan/recompa-sdk) from this
repository:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

// app/build.gradle.kts
dependencies {
    implementation("com.github.kalasyan:recompa-sdk:0.1.0")
}
```

That's all the setup: the library's manifest declares the protocol version
(`io.github.kalasyan.recompa.sdk.VERSION`) and lets your app see Recompa on Android 11
and later. minSdk 24.

## Receive the files when Recompa opens your port

In the activity Recompa opens (your launcher activity):

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    RecompaSdk.launch(intent)?.asset("rom")?.let { rom ->
        // The read permission lasts while your task lives: copy the file the first time.
        thread { rom.copyTo(this, File(filesDir, "rom.z64")) }   // checks the SHA-1 on the way
    }
}
```

`"rom"` is the asset id of your port in the catalog (the `id` of each entry of `assets`
in your `recompa.json`). `RecompaAsset` also has `name`, `sha1`, `size`, `uri` and
`open(context)`.

If your app was already running, Android brings it to the front without a new intent:
ask for the file instead (below).

## Ask Recompa for a file

With AndroidX Activity:

```kotlin
private val pickRom = registerForActivityResult(RecompaSdk.pickAssetContract()) { pick ->
    val rom = pick.asset
    if (rom != null) thread { rom.copyTo(this, File(filesDir, "rom.z64")) }
    else Log.i("port", "No ROM from Recompa: ${pick.error}")
}

// on the "Pick with Recompa" button:
pickRom.launch("rom")
```

Without AndroidX (a plain `Activity`, as in many ports):

```kotlin
RecompaSdk.requestAsset(this, "rom", REQUEST_ROM)   // false if Recompa is not installed

override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    if (requestCode == REQUEST_ROM) {
        val pick = RecompaSdk.pickResult(resultCode, data)
        pick.asset?.let { /* copy it */ }
    }
}
```

`pick.error` is one of:

| Error | Meaning |
| --- | --- |
| `unknown_port` | Your app is not in the catalog (yet), or Recompa has no catalog. |
| `signer_mismatch` | Your installed app is signed with another key than the one the catalog knows. |
| `unknown_asset` | Your port doesn't ask for a file with that id. |
| `cancelled` | The player closed Recompa without choosing a file. |
| `not_installed` | Recompa is not installed (only with the contract). |

Show the button only when `RecompaSdk.isRecompaInstalled(context)`.

## Other calls

- `RecompaSdk.openInRecompa(context, "your-port-id")` opens your port's page in Recompa.
- `RecompaProtocol` has every name of the protocol, also for Java.

## Sample

[`sample/`](sample) is a minimal app that shows the file it received and has a "Pick with
Recompa" button. To try it against a preview build of Recompa:
`./gradlew :sample:assembleDebug -PrecompaPackage=io.github.kalasyan.recompa.<suffix>`.

## The protocol

Everything goes through Android intents and `content://` URIs with read permission; no
service, network or special permission. Prefix of every name:
`io.github.kalasyan.recompa.sdk.`

- The library adds `<meta-data android:name="io.github.kalasyan.recompa.sdk.VERSION" android:value="1"/>`.
- Opening the port, Recompa adds the extras `extra.PROTOCOL` (int), `extra.PORT_ID`,
  `extra.RECOMPA_VERSION` and `extra.ASSETS` (Bundle: asset id → Bundle with `uri`, `name`,
  `sha1`, `size`), a `ClipData` with every URI and `FLAG_GRANT_READ_URI_PERMISSION`.
- Asking: action `action.PICK_ASSET`, package `io.github.kalasyan.recompa`, extra
  `extra.ASSET_ID`. The answer is `RESULT_OK` with the URI as data and the same Bundle, or
  `RESULT_CANCELED` with `extra.ERROR`.

## License

Apache License 2.0. See [LICENSE](LICENSE).
