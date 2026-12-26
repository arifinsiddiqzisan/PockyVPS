package app.pockyvps.data

import java.io.File

/**
 * Code version history: every save archives the previous code, and
 * restoring a version archives the current code first, so the user
 * can always move back and forth between versions. The newest
 * [MAX_VERSIONS] are kept in the script's data folder.
 */
object CodeHistory {
    private const val MAX_VERSIONS = 20

    data class Version(val timestampMillis: Long, val file: File)

    private fun dir(scriptDir: File): File =
        File(scriptDir, "data/history")

    fun archive(scriptDir: File, code: String) {
        if (code.isBlank()) return
        val historyDir = dir(scriptDir)
        historyDir.mkdirs()
        // The same code never enters history twice, wherever it
        // already sits in the timeline.
        val alreadyThere = list(scriptDir).any { version ->
            runCatching { version.file.readText() }.getOrNull() == code
        }
        if (alreadyThere) return
        File(historyDir, "${System.currentTimeMillis()}.py")
            .writeText(code)
        list(scriptDir).drop(MAX_VERSIONS).forEach {
            runCatching { it.file.delete() }
        }
    }

    fun list(scriptDir: File): List<Version> {
        val historyDir = dir(scriptDir)
        if (!historyDir.exists()) return emptyList()
        return historyDir.listFiles()
            ?.filter { it.extension == "py" }
            ?.mapNotNull { file ->
                file.nameWithoutExtension.toLongOrNull()
                    ?.let { Version(it, file) }
            }
            ?.sortedByDescending { it.timestampMillis }
            ?: emptyList()
    }

    fun read(version: Version): String =
        runCatching { version.file.readText() }.getOrDefault("")

    /** Short stable id for a code version, from its content hash.
     *  The same code always gets the same id. */
    fun idOf(code: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(code.toByteArray())
        return digest.take(2).joinToString("") { "%02x".format(it) }
    }
}
