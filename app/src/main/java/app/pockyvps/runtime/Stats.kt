package app.pockyvps.runtime

import org.json.JSONObject
import java.io.File

/** One resource sample of a running script process. */
data class StatSample(
    val timestampMillis: Long,
    val cpuPercent: Double,
    val memoryMb: Double,
)

/**
 * Per-script resource history. While a script runs, ScriptManager
 * samples its process every few seconds (CPU from /proc/<pid>/stat,
 * memory from /proc/<pid>/status) and appends here, so the Stats tab
 * can show when the script was busiest and how much memory it used.
 * Samples are kept in the script folder and capped.
 */
object StatsStore {
    private const val MAX_SAMPLES = 2000

    fun file(scriptDir: File): File = File(scriptDir, "data/stats.jsonl")

    fun append(scriptDir: File, sample: StatSample) {
        runCatching {
            val target = file(scriptDir)
            target.parentFile?.mkdirs()
            target.appendText(
                JSONObject()
                    .put("t", sample.timestampMillis)
                    .put("cpu", sample.cpuPercent)
                    .put("mem", sample.memoryMb)
                    .toString() + "\n"
            )
            if (target.length() > 512 * 1024) {
                val lines = target.readLines().takeLast(MAX_SAMPLES)
                target.writeText(lines.joinToString("\n") + "\n")
            }
        }
    }

    fun load(scriptDir: File): List<StatSample> {
        val target = file(scriptDir)
        if (!target.exists()) return emptyList()
        return runCatching {
            target.readLines().mapNotNull { line ->
                runCatching {
                    val json = JSONObject(line)
                    StatSample(
                        timestampMillis = json.optLong("t"),
                        cpuPercent = json.optDouble("cpu"),
                        memoryMb = json.optDouble("mem"),
                    )
                }.getOrNull()
            }
        }.getOrDefault(emptyList())
    }
}

/** Read CPU ticks (utime + stime) and resident memory for a process. */
object ProcessStats {
    fun cpuTicks(pid: Long): Long? = runCatching {
        val stat = File("/proc/$pid/stat").readText()
        // Fields after the closing paren of comm: state is field 3,
        // utime field 14, stime field 15.
        val fields = stat.substringAfterLast(") ").split(" ")
        fields[11].toLong() + fields[12].toLong()
    }.getOrNull()

    fun memoryMb(pid: Long): Double? = runCatching {
        File("/proc/$pid/status").useLines { lines ->
            lines.firstOrNull { it.startsWith("VmRSS:") }
                ?.filter { it.isDigit() }
                ?.toLongOrNull()
                ?.div(1024.0)
        }
    }.getOrNull()
}

/** Find a child process of this app by scanning /proc. Fallback for
 *  when the process id cannot be read from the Process object. */
fun findChildPid(): Long {
    val myPid = android.os.Process.myPid()
    return runCatching {
        java.io.File("/proc").listFiles()
            ?.filter { it.name.all { c -> c.isDigit() } }
            ?.firstOrNull { dir ->
                runCatching {
                    val stat = java.io.File(dir, "stat").readText()
                    val fields = stat.substringAfterLast(") ").split(" ")
                    // ppid is field 4, index 1 after comm.
                    fields[1].toInt() == myPid
                }.getOrDefault(false)
            }
            ?.name?.toLong() ?: -1
    }.getOrDefault(-1)
}
