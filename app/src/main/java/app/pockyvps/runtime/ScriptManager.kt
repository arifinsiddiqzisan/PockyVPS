package app.pockyvps.runtime

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import app.pockyvps.data.Prefs
import app.pockyvps.data.ScriptItem
import app.pockyvps.data.ScriptStore
import app.pockyvps.service.ScriptService
import java.io.File

/**
 * Owns the running script processes and their live logs.
 * One OS process per script; toggling a script off kills its process.
 * The foreground service runs while at least one script is running.
 */
object ScriptManager {
    private val processes = mutableMapOf<String, RunningProcess>()

    /** Script ids currently running, observable from Compose. */
    val running = mutableStateMapOf<String, Boolean>()

    /** Live log lines per script, observable from Compose. */
    val logs = mutableStateMapOf<String, SnapshotStateList<LogLine>>()

    private const val MAX_LOG_LINES = 500

    /** When each running script started, for uptime display. */
    val startedAt = mutableStateMapOf<String, Long>()

    private val logLimits = mutableMapOf<String, Long>()

    fun isRunning(id: String): Boolean = running[id] == true

    fun runningCount(): Int = running.values.count { it }

    fun logLines(id: String): SnapshotStateList<LogLine> =
        logs.getOrPut(id) { mutableStateListOf() }

    fun start(context: Context, script: ScriptItem) {
        if (isRunning(script.id)) return
        val appContext = context.applicationContext
        val store = ScriptStore(appContext)
        val scriptDir = store.scriptDir(script)
        listOf("src", "packages", "data", "logs", "cache")
            .forEach { File(scriptDir, it).mkdirs() }

        appendLog(script.id, LogLine(now(), false, "Starting ${script.name}..."))
        try {
            RuntimeInstaller.ensureInstalled(appContext)
            val runtime = PythonRuntime(appContext)
            val process = runtime.start(
                spec = LaunchSpec(
                    scriptId = script.id,
                    entryFile = store.codeFile(script),
                    workingDir = scriptDir,
                    packagesDir = File(scriptDir, "packages"),
                    environment = script.environment,
                ),
                onLog = { line -> appendLog(script.id, line, scriptDir) },
                onExit = { code ->
                    processes.remove(script.id)
                    running[script.id] = false
                    startedAt.remove(script.id)
                    appendLog(
                        script.id,
                        LogLine(now(), code != 0, "Process exited with code $code"),
                        scriptDir,
                    )
                    updateService(appContext)
                },
            )
            processes[script.id] = process
            running[script.id] = true
            startedAt[script.id] = now()
            logLimits[script.id] =
                Prefs(appContext).logLimitMb.toLong() * 1024 * 1024
            startSampler(appContext, script.id, process, scriptDir)
            updateService(appContext)
        } catch (error: Exception) {
            running[script.id] = false
            appendLog(
                script.id,
                LogLine(now(), true, "Could not start: ${error.message}"),
                scriptDir,
            )
        }
    }

    fun stop(context: Context, scriptId: String) {
        processes.remove(scriptId)?.stop()
        running[scriptId] = false
        startedAt.remove(scriptId)
        appendLog(scriptId, LogLine(now(), false, "Stopped by user"))
        updateService(context.applicationContext)
    }

    fun stopAll(context: Context) {
        processes.keys.toList().forEach { stop(context, it) }
    }

    fun clearLogs(scriptId: String) {
        logs[scriptId]?.clear()
    }

    private fun updateService(context: Context) {
        val count = runningCount()
        if (count > 0) {
            ScriptService.start(context, count, Prefs(context).notificationMode)
        } else {
            ScriptService.stop(context)
        }
    }

    private fun appendLog(id: String, line: LogLine, scriptDir: File? = null) {
        val list = logLines(id)
        list.add(line)
        while (list.size > MAX_LOG_LINES) list.removeAt(0)
        if (scriptDir != null) {
            runCatching {
                val logFile = File(scriptDir, "logs/output.log")
                logFile.appendText(
                    "${line.timestampMillis} " +
                        "${if (line.isError) "ERR" else "OUT"} ${line.text}\n"
                )
                // Enforce the log storage limit: when a log grows past
                // the budget, drop the oldest half.
                val limit = logLimits[id] ?: (20L * 1024 * 1024)
                if (logFile.length() > limit) {
                    val lines = logFile.readLines()
                    logFile.writeText(
                        lines.takeLast(lines.size / 2)
                            .joinToString("\n") + "\n"
                    )
                }
            }
        }
    }

    /** Sample CPU and memory while the script runs, at the
     *  interval chosen in Settings (15 seconds by default). */
    private fun startSampler(
        context: Context,
        scriptId: String,
        process: RunningProcess,
        scriptDir: File,
    ) {
        val prefs = Prefs(context)
        if (!prefs.statsEnabled) return
        val intervalMillis =
            prefs.statsIntervalSeconds.coerceAtLeast(5) * 1000L
        Thread {
            // The pid can be missing on some Android versions; find
            // the child process by scanning /proc as a fallback.
            var pid = process.pid
            if (pid <= 0) {
                Thread.sleep(500)
                pid = findChildPid()
            }
            if (pid <= 0) return@Thread
            var lastTicks = ProcessStats.cpuTicks(pid)
            var lastTime = System.currentTimeMillis()
            while (isRunning(scriptId) && process.isAlive) {
                Thread.sleep(intervalMillis)
                if (!isRunning(scriptId) || !process.isAlive) break
                val ticks = ProcessStats.cpuTicks(pid)
                val memory = ProcessStats.memoryMb(pid)
                val now = System.currentTimeMillis()
                if (ticks != null && lastTicks != null && memory != null) {
                    val elapsedSeconds = (now - lastTime) / 1000.0
                    // USER_HZ is 100 on Android: 100 ticks = 1 CPU-second.
                    val cpu = if (elapsedSeconds > 0) {
                        (ticks - lastTicks!!) / elapsedSeconds
                    } else {
                        0.0
                    }
                    StatsStore.append(
                        scriptDir,
                        StatSample(now, cpu.coerceAtLeast(0.0), memory),
                    )
                }
                lastTicks = ticks
                lastTime = now
            }
        }.apply {
            isDaemon = true
            name = "pocky-stats-$scriptId"
            start()
        }
    }

    private fun now(): Long = System.currentTimeMillis()
}
