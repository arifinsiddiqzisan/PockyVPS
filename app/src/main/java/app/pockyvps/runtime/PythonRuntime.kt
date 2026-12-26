package app.pockyvps.runtime

import android.content.Context
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import kotlin.concurrent.thread

/**
 * PockyVPS's own CPython distribution.
 *
 * The interpreter ships inside the APK as a native executable named
 * `libpocky_python.so` (the `lib*.so` naming is what makes Android extract
 * it into the native library directory, the one location an app may
 * execute binaries from). Each script runs as a separate OS process with
 * its own packages directory, environment, and working directory, so a
 * crash or infinite loop in one script cannot take down the others, and
 * toggling a script off really kills its process.
 */
class PythonRuntime(private val context: Context) : RuntimeEngine {

    override val languageId: String = "python"
    override val displayName: String = "Python"

    private val interpreter: File
        get() = File(context.applicationInfo.nativeLibraryDir, INTERPRETER_NAME)

    /** Extracted standard library root inside the workspace. */
    private val pythonHome: File
        get() = File(context.filesDir, "PockyVPS/runtimes/python")

    override fun isInstalled(): Boolean =
        interpreter.exists() && interpreter.canExecute()

    override fun version(): String? =
        if (isInstalled()) PYTHON_VERSION else null

    override fun start(
        spec: LaunchSpec,
        onLog: (LogLine) -> Unit,
        onExit: (Int) -> Unit,
    ): RunningProcess {
        check(isInstalled()) { "Python runtime is not installed in this build" }

        val command = listOf(interpreter.absolutePath, "-u", spec.entryFile.absolutePath) +
            spec.arguments

        val builder = ProcessBuilder(command)
            .directory(spec.workingDir)
            .redirectErrorStream(false)

        val env = builder.environment()
        env["PYTHONHOME"] = pythonHome.absolutePath
        env["LD_LIBRARY_PATH"] = context.applicationInfo.nativeLibraryDir
        // The script's own packages come first: full per-script isolation.
        env["PYTHONPATH"] = spec.packagesDir.absolutePath
        env["PYTHONDONTWRITEBYTECODE"] = "1"
        env["PYTHONUNBUFFERED"] = "1"
        env["HOME"] = spec.workingDir.absolutePath
        env["TMPDIR"] = File(spec.workingDir, "cache").absolutePath
        // User-provided config and env values from the in-app editor.
        env.putAll(spec.environment)

        val process = builder.start()

        fun pump(reader: BufferedReader, isError: Boolean) {
            thread(isDaemon = true, name = "pocky-log-${spec.scriptId}") {
                try {
                    reader.forEachLine { line ->
                        onLog(LogLine(System.currentTimeMillis(), isError, line))
                    }
                } catch (_: Exception) {
                    // Stream closed because the process ended.
                }
            }
        }
        pump(BufferedReader(InputStreamReader(process.inputStream)), isError = false)
        pump(BufferedReader(InputStreamReader(process.errorStream)), isError = true)

        thread(isDaemon = true, name = "pocky-wait-${spec.scriptId}") {
            onExit(process.waitFor())
        }

        return object : RunningProcess {
            override val isAlive: Boolean get() = process.isAlive

            override val pid: Long
                get() = runCatching {
                    // java.lang.Process.pid() where available.
                    (process.javaClass.getMethod("pid")
                        .invoke(process) as Number).toLong()
                }.getOrElse {
                    // Android's UNIXProcess keeps the pid in a field.
                    runCatching {
                        val field = process.javaClass
                            .getDeclaredField("pid")
                        field.isAccessible = true
                        (field.get(process) as Number).toLong()
                    }.getOrDefault(-1)
                }

            override fun stop() {
                process.destroy()
                thread(isDaemon = true) {
                    Thread.sleep(STOP_GRACE_MILLIS)
                    if (process.isAlive) process.destroyForcibly()
                }
            }
        }
    }

    companion object {
        const val INTERPRETER_NAME = "libpocky_python.so"
        const val PYTHON_VERSION = "3.14.11"
        private const val STOP_GRACE_MILLIS = 3_000L
    }
}
