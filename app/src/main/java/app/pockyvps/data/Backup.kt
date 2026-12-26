package app.pockyvps.data

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Backup export and import. A backup is one zip holding every
 * script's metadata, source files and data folder. Installed
 * packages, logs and caches are left out: packages reinstall from
 * the Library, and logs are disposable. Environment values are
 * included, so a backup file must be kept private.
 */
object Backup {

    fun export(context: Context, output: OutputStream): Int {
        val workspace = Workspace(context)
        val store = ScriptStore(context)
        val scripts = store.list()
        ZipOutputStream(output).use { zip ->
            zip.putNextEntry(ZipEntry("pockyvps-backup.json"))
            zip.write(
                JSONObject()
                    .put("format", 1)
                    .put("exportedAt", System.currentTimeMillis())
                    .put("scripts", scripts.size)
                    .toString()
                    .toByteArray()
            )
            zip.closeEntry()
            scripts.forEach { script ->
                val dir = workspace.scriptDir(script.id)
                listOf("script.json", "src", "data").forEach { part ->
                    val source = File(dir, part)
                    if (source.isFile) {
                        addFile(zip, source, "scripts/${script.id}/$part")
                    } else if (source.isDirectory) {
                        source.walkTopDown()
                            .filter { it.isFile && it.name != "stats.jsonl" }
                            .forEach { file ->
                                val relative = file.relativeTo(dir).path
                                addFile(
                                    zip, file,
                                    "scripts/${script.id}/$relative",
                                )
                            }
                    }
                }
            }
        }
        return scripts.size
    }

    /** Restore scripts from a backup zip. Returns how many came back. */
    fun import(context: Context, input: InputStream): Int {
        val workspace = Workspace(context)
        workspace.ensureLayout()
        // old id -> new id, so restored scripts never clash with
        // scripts already on the phone.
        val idMap = mutableMapOf<String, String>()
        var restored = 0
        ZipInputStream(input).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val name = entry.name
                if (!entry.isDirectory && name.startsWith("scripts/")) {
                    val parts = name.split("/", limit = 3)
                    if (parts.size == 3) {
                        val oldId = parts[1]
                        val relative = parts[2]
                        val newId = idMap.getOrPut(oldId) {
                            UUID.randomUUID().toString().take(8)
                        }
                        val scriptDir = workspace.scriptDir(newId)
                        val target = File(scriptDir, relative)
                        if (target.canonicalPath.startsWith(
                                scriptDir.canonicalPath
                            )
                        ) {
                            target.parentFile?.mkdirs()
                            val bytes = zip.readBytes()
                            if (relative == "script.json") {
                                val json = JSONObject(String(bytes))
                                json.put("id", newId)
                                target.writeText(json.toString())
                                restored++
                            } else {
                                target.writeBytes(bytes)
                            }
                        }
                    }
                }
                entry = zip.nextEntry
            }
        }
        idMap.values.forEach { workspace.createScriptDirs(it) }
        return restored
    }

    private fun addFile(zip: ZipOutputStream, file: File, entryName: String) {
        zip.putNextEntry(ZipEntry(entryName))
        file.inputStream().use { it.copyTo(zip) }
        zip.closeEntry()
    }
}
