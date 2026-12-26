package app.pockyvps.data

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.util.UUID

/** One user script: metadata in script.json, code in src/main.py. */
data class ScriptItem(
    val id: String,
    val name: String,
    val language: String = "python",
    val entryFile: String = "main.py",
    val environment: Map<String, String> = emptyMap(),
    val createdAtMillis: Long = System.currentTimeMillis(),
)

/**
 * Persists scripts in the managed workspace:
 *   PockyVPS/scripts/<id>/{script.json, src/, packages/, data/, logs/, cache/}
 * Environment values are entered in the app and stored with the script;
 * they are passed to the process at launch, never typed in a terminal.
 */
class ScriptStore(context: Context) {
    private val workspace = Workspace(context)

    fun list(): List<ScriptItem> {
        workspace.ensureLayout()
        return workspace.scriptsDir.listFiles()
            ?.filter { it.isDirectory }
            ?.mapNotNull { readMeta(it) }
            ?.sortedByDescending { it.createdAtMillis }
            ?: emptyList()
    }

    fun get(id: String): ScriptItem? = readMeta(workspace.scriptDir(id))

    fun create(
        name: String,
        code: String,
        environment: Map<String, String>,
        extraFiles: Map<String, ByteArray> = emptyMap(),
        entryFile: String = "main.py",
    ): ScriptItem {
        val id = UUID.randomUUID().toString().take(8)
        val item = ScriptItem(
            id = id, name = name, environment = environment,
            entryFile = entryFile,
        )
        workspace.createScriptDirs(id)
        writeMeta(item)
        codeFile(item).writeText(code)
        val srcDir = File(workspace.scriptDir(id), "src")
        extraFiles.forEach { (relativePath, bytes) ->
            if (relativePath == entryFile) return@forEach
            val target = File(srcDir, relativePath)
            if (target.canonicalPath.startsWith(srcDir.canonicalPath)) {
                target.parentFile?.mkdirs()
                target.writeBytes(bytes)
            }
        }
        return item
    }

    fun update(item: ScriptItem, code: String? = null) {
        writeMeta(item)
        if (code != null) codeFile(item).writeText(code)
    }

    fun delete(item: ScriptItem) {
        val dir = workspace.scriptDir(item.id)
        val trash = File(workspace.trashDir, "${item.id}-${System.currentTimeMillis()}")
        workspace.trashDir.mkdirs()
        if (!dir.renameTo(trash)) dir.deleteRecursively()
    }

    fun scriptDir(item: ScriptItem): File = workspace.scriptDir(item.id)
    fun codeFile(item: ScriptItem): File =
        File(workspace.scriptDir(item.id), "src/${item.entryFile}")

    fun readCode(item: ScriptItem): String =
        codeFile(item).takeIf { it.exists() }?.readText() ?: ""

    private fun readMeta(dir: File): ScriptItem? {
        val file = File(dir, "script.json")
        if (!file.exists()) return null
        return runCatching {
            val json = JSONObject(file.readText())
            val envJson = json.optJSONObject("environment") ?: JSONObject()
            val env = envJson.keys().asSequence()
                .associateWith { envJson.optString(it) }
            ScriptItem(
                id = json.getString("id"),
                name = json.optString("name", "Untitled script"),
                language = json.optString("language", "python"),
                entryFile = json.optString("entryFile", "main.py"),
                environment = env,
                createdAtMillis = json.optLong("createdAtMillis", 0L),
            )
        }.getOrNull()
    }

    private fun writeMeta(item: ScriptItem) {
        val envJson = JSONObject()
        item.environment.forEach { (key, value) -> envJson.put(key, value) }
        val json = JSONObject()
            .put("id", item.id)
            .put("name", item.name)
            .put("language", item.language)
            .put("entryFile", item.entryFile)
            .put("environment", envJson)
            .put("createdAtMillis", item.createdAtMillis)
        File(workspace.scriptDir(item.id), "script.json").writeText(json.toString(2))
    }
}
