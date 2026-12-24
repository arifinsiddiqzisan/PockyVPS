package app.pockyvps.data

import android.content.Context
import java.io.File

/**
 * The managed PockyVPS folder tree inside app-private storage.
 *
 * Layout:
 *   PockyVPS/
 *     scripts/<script-id>/{src,packages,data,logs,cache}
 *     runtimes/  templates/  backups/  trash/
 */
class Workspace(context: Context) {

    val root: File = File(context.filesDir, "PockyVPS")
    val scriptsDir: File = File(root, "scripts")
    val runtimesDir: File = File(root, "runtimes")
    val templatesDir: File = File(root, "templates")
    val backupsDir: File = File(root, "backups")
    val trashDir: File = File(root, "trash")

    fun ensureLayout() {
        listOf(scriptsDir, runtimesDir, templatesDir, backupsDir, trashDir)
            .forEach { it.mkdirs() }
    }

    fun scriptDir(scriptId: String): File = File(scriptsDir, scriptId)

    fun createScriptDirs(scriptId: String): File {
        val dir = scriptDir(scriptId)
        listOf("src", "packages", "data", "logs", "cache")
            .forEach { File(dir, it).mkdirs() }
        return dir
    }
}
