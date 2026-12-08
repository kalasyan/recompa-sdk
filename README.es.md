# recompa-sdk

*[Read in English](README.md)*

Una librería de Android pequeña (Apache-2.0, sin dependencias) para los ports del
catálogo de [Recompa](https://recompa.app). Con ella, tu port recibe el archivo del juego
que el jugador ya eligió y comprobó en Recompa, sin selector de archivos:

- **Cuando Recompa abre tu port**, le pasa los archivos que preparó para él.
- **Cuando tu port lo pide**, con un botón «Elegir con Recompa», Recompa deja que el
  jugador elija el archivo, comprueba su hash con el catálogo y se lo entrega.

Recompa solo envía archivos a apps de su catálogo firmadas con la clave que conoce, y
solo archivos que coinciden con uno de los hashes que el catálogo tiene para tu port.

Para entrar en el catálogo no hace falta la librería: basta con un `recompa.json` en tu
release. Mira https://recompa.app/sdk/.

## Instalación

La compila [JitPack](https://jitpack.io/#kalasyan/recompa-sdk) desde este repositorio:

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

No hay que configurar nada más: el manifiesto de la librería declara la versión del
protocolo (`io.github.kalasyan.recompa.sdk.VERSION`) y deja que tu app vea Recompa en
Android 11 o superior. minSdk 24.

## Recibir los archivos cuando Recompa abre tu port

En la actividad que abre Recompa (la del lanzador):

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    RecompaSdk.launch(intent)?.asset("rom")?.let { rom ->
        // El permiso de lectura dura mientras viva tu tarea: copia el archivo la primera vez.
        thread { rom.copyTo(this, File(filesDir, "rom.z64")) }   // comprueba el SHA-1 al copiar
    }
}
```

`"rom"` es el id del asset de tu port en el catálogo (el `id` de cada entrada de `assets`
en tu `recompa.json`). `RecompaAsset` también tiene `name`, `sha1`, `size`, `uri` y
`open(context)`.

Si tu app ya estaba abierta, Android la trae al frente sin un intent nuevo: en ese caso,
pide el archivo (abajo).

## Pedir un archivo a Recompa

Con AndroidX Activity:

```kotlin
private val pickRom = registerForActivityResult(RecompaSdk.pickAssetContract()) { pick ->
    val rom = pick.asset
    if (rom != null) thread { rom.copyTo(this, File(filesDir, "rom.z64")) }
    else Log.i("port", "Recompa no ha dado la ROM: ${pick.error}")
}

// en el botón «Elegir con Recompa»:
pickRom.launch("rom")
```

Sin AndroidX (una `Activity` normal, como en muchos ports):

```kotlin
RecompaSdk.requestAsset(this, "rom", REQUEST_ROM)   // false si Recompa no está instalado

override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    if (requestCode == REQUEST_ROM) {
        val pick = RecompaSdk.pickResult(resultCode, data)
        pick.asset?.let { /* cópialo */ }
    }
}
```

`pick.error` es uno de estos:

| Error | Qué significa |
| --- | --- |
| `unknown_port` | Tu app no está (todavía) en el catálogo, o Recompa no tiene catálogo. |
| `signer_mismatch` | Tu app instalada está firmada con otra clave que la que conoce el catálogo. |
| `unknown_asset` | Tu port no pide ningún archivo con ese id. |
| `cancelled` | El jugador cerró Recompa sin elegir archivo. |
| `not_installed` | Recompa no está instalado (solo con el contract). |

Enseña el botón solo si `RecompaSdk.isRecompaInstalled(context)`.

## Otras llamadas

- `RecompaSdk.openInRecompa(context, "id-de-tu-port")` abre la ficha de tu port en Recompa.
- `RecompaProtocol` tiene todos los nombres del protocolo, también para Java.

## Ejemplo

[`sample/`](sample) es una app mínima que enseña el archivo que recibe y tiene un botón
«Elegir con Recompa» («Pick with Recompa»).

## El protocolo

Todo va por intents de Android y URIs `content://` con permiso de lectura; sin servicios,
red ni permisos especiales. Prefijo de todos los nombres: `io.github.kalasyan.recompa.sdk.`

- La librería añade `<meta-data android:name="io.github.kalasyan.recompa.sdk.VERSION" android:value="1"/>`.
- Al abrir el port, Recompa añade los extras `extra.PROTOCOL` (int), `extra.PORT_ID`,
  `extra.RECOMPA_VERSION` y `extra.ASSETS` (Bundle: id de asset → Bundle con `uri`, `name`,
  `sha1`, `size`), un `ClipData` con todas las URIs y `FLAG_GRANT_READ_URI_PERMISSION`.
- Al pedir: acción `action.PICK_ASSET`, paquete `io.github.kalasyan.recompa`, extra
  `extra.ASSET_ID`. La respuesta es `RESULT_OK` con la URI en data y el mismo Bundle, o
  `RESULT_CANCELED` con `extra.ERROR`.

## Licencia

Apache License 2.0. Mira [LICENSE](LICENSE).
