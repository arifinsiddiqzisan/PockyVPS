package app.pockyvps

import android.app.Application
import app.pockyvps.data.Workspace
import app.pockyvps.runtime.RuntimeInstaller
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.concurrent.thread

class PockyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        installCrashLogger()
        // Create the managed PockyVPS folder tree on first launch.
        Workspace(this).ensureLayout()
        // Extracting the Python standard library takes a moment on first
        // launch, so keep it off the main thread.
        thread(isDaemon = true, name = "pocky-runtime-install") {
            runCatching { RuntimeInstaller.ensureInstalled(this) }
        }
    }

    /** Save the last crash so it can be shown in Settings for debugging. */
    private fun installCrashLogger() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                val writer = StringWriter()
                error.printStackTrace(PrintWriter(writer))
                File(filesDir, "crash.log").writeText(writer.toString())
            }
            previous?.uncaughtException(thread, error)
        }
    }
}
