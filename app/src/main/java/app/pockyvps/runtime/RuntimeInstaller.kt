package app.pockyvps.runtime

import android.content.Context
import android.os.Build
import java.io.File
import java.util.zip.ZipInputStream

/**
 * Extracts the bundled CPython standard library and extension modules
 * into the PockyVPS workspace on first launch (and after runtime
 * updates). The interpreter itself stays in the native library
 * directory; only importable files are extracted, which Android allows
 * to be loaded from writable storage.
 */
object RuntimeInstaller {

    private const val RUNTIME_VERSION = "3.14.11"

    fun ensureInstalled(context: Context) {
        val home = File(context.filesDir, "PockyVPS/runtimes/python")
        val marker = File(home, ".installed-$RUNTIME_VERSION")
        if (marker.exists()) return

        val libDir = File(home, "lib/python3.14")
        libDir.mkdirs()
        unzipAsset(context, "python/stdlib.zip", libDir)

        val abi = Build.SUPPORTED_ABIS.firstOrNull { it == "arm64-v8a" || it == "x86_64" }
            ?: Build.SUPPORTED_ABIS.first()
        val dynloadDir = File(libDir, "lib-dynload")
        dynloadDir.mkdirs()
        unzipAsset(context, "python/$abi/lib-dynload.zip", dynloadDir)

        marker.writeText(RUNTIME_VERSION)
    }

    private fun unzipAsset(context: Context, assetPath: String, targetDir: File) {
        context.assets.open(assetPath).use { input ->
            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val outFile = File(targetDir, entry.name)
                    // Guard against path traversal in archive entries.
                    require(outFile.canonicalPath.startsWith(targetDir.canonicalPath)) {
                        "Unsafe path in $assetPath: ${entry.name}"
                    }
                    if (entry.isDirectory) {
                        outFile.mkdirs()
                    } else {
                        outFile.parentFile?.mkdirs()
                        outFile.outputStream().use { zip.copyTo(it) }
                    }
                    entry = zip.nextEntry
                }
            }
        }
    }
}
