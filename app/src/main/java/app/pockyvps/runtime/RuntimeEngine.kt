package app.pockyvps.runtime

import java.io.File

/** A single line of script output, tagged with its stream. */
data class LogLine(
    val timestampMillis: Long,
    val isError: Boolean,
    val text: String,
)

/** Everything needed to launch one script process. */
data class LaunchSpec(
    val scriptId: String,
    val entryFile: File,
    val workingDir: File,
    val packagesDir: File,
    val arguments: List<String> = emptyList(),
    val environment: Map<String, String> = emptyMap(),
)

/**
 * A pluggable language runtime. Python is the first engine; Rust, C, and Go
 * engines will implement the same interface later.
 */
interface RuntimeEngine {
    val languageId: String
    val displayName: String

    /** True when the interpreter binary is present and executable. */
    fun isInstalled(): Boolean

    /** Human-readable runtime version, or null when not installed. */
    fun version(): String?

    /**
     * Start the script as its own OS process. Output lines are delivered to
     * [onLog]; [onExit] receives the process exit code.
     */
    fun start(
        spec: LaunchSpec,
        onLog: (LogLine) -> Unit,
        onExit: (Int) -> Unit,
    ): RunningProcess
}

interface RunningProcess {
    val isAlive: Boolean

    /** OS process id, or -1 when unknown. Used for resource stats. */
    val pid: Long get() = -1

    /** Ask the process to stop, then force-kill it if it does not. */
    fun stop()
}
