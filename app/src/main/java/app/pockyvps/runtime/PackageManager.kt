package app.pockyvps.runtime

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream
import kotlin.concurrent.thread

data class CatalogPackage(
    val name: String,
    val description: String,
    val importName: String,
)

/** Curated, mostly pure-Python packages that work well on Android. */
val PACKAGE_CATALOG = listOf(
    CatalogPackage("python-telegram-bot", "Telegram Bot API framework", "telegram"),
    CatalogPackage("pyTelegramBotAPI", "Simple Telegram bot library (telebot)", "telebot"),
    CatalogPackage("requests", "HTTP library for humans", "requests"),
    CatalogPackage("httpx", "Modern HTTP client, sync and async", "httpx"),
    CatalogPackage("aiohttp", "Async HTTP client and server", "aiohttp"),
    CatalogPackage("discord.py", "Discord API library", "discord"),
    CatalogPackage("beautifulsoup4", "HTML and XML parser", "bs4"),
    CatalogPackage("python-dotenv", "Load environment variables from .env", "dotenv"),
    CatalogPackage("PyYAML", "YAML parser and emitter", "yaml"),
    CatalogPackage("flask", "Lightweight web framework", "flask"),
    CatalogPackage("fastapi", "Modern async web framework", "fastapi"),
    CatalogPackage("uvicorn", "ASGI web server", "uvicorn"),
    CatalogPackage("schedule", "In-process job scheduling", "schedule"),
    CatalogPackage("pytz", "World timezone definitions", "pytz"),
    CatalogPackage("loguru", "Friendly logging library", "loguru"),
    CatalogPackage("rich", "Rich text and beautiful formatting", "rich"),
    CatalogPackage("click", "Command line interface toolkit", "click"),
    CatalogPackage("pydantic", "Data validation using type hints", "pydantic"),
)

/** Maps an import name from ModuleNotFoundError to its PyPI package. */
val MODULE_TO_PACKAGE = mapOf(
    "telegram" to "python-telegram-bot",
    "telebot" to "pyTelegramBotAPI",
    "bs4" to "beautifulsoup4",
    "yaml" to "PyYAML",
    "dotenv" to "python-dotenv",
    "PIL" to "Pillow",
    "cv2" to "opencv-python-headless",
    "sklearn" to "scikit-learn",
    "discord" to "discord.py",
    "flask" to "flask",
    "fastapi" to "fastapi",
    "requests" to "requests",
    "httpx" to "httpx",
    "aiohttp" to "aiohttp",
    "nacl" to "PyNaCl",
    "Crypto" to "pycryptodome",
    "Cryptodome" to "pycryptodomex",
    "cryptography" to "cryptography",
    "lxml" to "lxml",
    "numpy" to "numpy",
    "pandas" to "pandas",
    "orjson" to "orjson",
    "ujson" to "ujson",
    "bcrypt" to "bcrypt",
    "psutil" to "psutil",
    "regex" to "regex",
    "brotli" to "brotli",
    "greenlet" to "greenlet",
    "msgspec" to "msgspec",
    "markupsafe" to "MarkupSafe",
    "pydantic_core" to "pydantic-core",
)

/**
 * Installs packages into one script's isolated packages directory.
 *
 * Wheels are downloaded from PyPI and unpacked directly (the same thing
 * pip does for pure-Python wheels). Dependencies declared in the wheel
 * metadata are resolved recursively. Native wheels are only accepted
 * when they are built for Android; source distributions cannot be
 * compiled on the phone and are reported clearly instead.
 */
object PackageManager {

    fun installedPackages(scriptDir: File): List<String> {
        val file = File(scriptDir, "installed.json")
        if (!file.exists()) return emptyList()
        return runCatching {
            val json = JSONObject(file.readText())
            json.keys().asSequence().map { key ->
                val value = json.opt(key)
                val version = if (value is JSONObject) {
                    value.optString("version")
                } else {
                    value?.toString() ?: ""
                }
                "$key $version"
            }.sorted().toList()
        }.getOrDefault(emptyList())
    }

    /** Remove a package's files from the script's packages directory. */
    fun uninstall(scriptDir: File, packageName: String): Boolean {
        val packagesDir = File(scriptDir, "packages")
        val recordFile = File(scriptDir, "installed.json")
        val json = if (recordFile.exists()) {
            runCatching { JSONObject(recordFile.readText()) }.getOrDefault(JSONObject())
        } else {
            JSONObject()
        }
        val key = json.keys().asSequence()
            .firstOrNull { it.equals(packageName, ignoreCase = true) }
        val entry = key?.let { json.opt(it) }
        var removed = false
        if (entry is JSONObject) {
            val files = entry.optJSONArray("files")
            if (files != null) {
                for (i in 0 until files.length()) {
                    val target = File(packagesDir, files.optString(i))
                    if (target.canonicalPath.startsWith(packagesDir.canonicalPath) &&
                        target.delete()
                    ) {
                        removed = true
                    }
                }
            }
        }
        if (!removed) {
            // Older installs without a file list: remove matching
            // top-level modules and packages by name.
            val candidates = listOf(
                packageName,
                packageName.replace('-', '_'),
                packageName.replace('-', '_').lowercase(),
            ).distinct()
            candidates.forEach { candidate ->
                val dir = File(packagesDir, candidate)
                if (dir.isDirectory && dir.deleteRecursively()) removed = true
                val module = File(packagesDir, "$candidate.py")
                if (module.delete()) removed = true
            }
        }
        // Prune now-empty directories.
        packagesDir.walkBottomUp()
            .filter { it.isDirectory && it != packagesDir && it.listFiles().isNullOrEmpty() }
            .forEach { it.delete() }
        if (key != null) {
            json.remove(key)
            recordFile.writeText(json.toString(2))
        }
        return removed || key != null
    }

    /** Fetch human-readable details for the package detail view. */
    fun fetchDetails(
        packageName: String,
        onDone: (String) -> Unit,
    ) {
        thread(isDaemon = true, name = "pocky-pypi-details") {
            val text = runCatching {
                val metadata = JSONObject(
                    downloadText("https://pypi.org/pypi/$packageName/json")
                )
                val info = metadata.getJSONObject("info")
                buildString {
                    appendLine("${info.optString("name")} ${info.optString("version")}")
                    appendLine()
                    appendLine(info.optString("summary"))
                    val license = info.optString("license")
                    if (license.isNotBlank() && license.length < 80) {
                        appendLine()
                        appendLine("License: $license")
                    }
                    val home = info.optString("home_page")
                        .ifBlank { info.optString("project_url") }
                    if (home.isNotBlank()) {
                        appendLine("Homepage: $home")
                    }
                }.trim()
            }.getOrElse { "Could not load details: ${it.message}" }
            onDone(text)
        }
    }

    fun install(
        context: Context,
        scriptDir: File,
        packageName: String,
        onProgress: (String) -> Unit,
        onDone: (Boolean, String) -> Unit,
    ) {
        thread(isDaemon = true, name = "pocky-pip") {
            try {
                val installed = mutableSetOf<String>()
                installRecursive(context, scriptDir, packageName, onProgress, installed, depth = 0)
                onDone(true, "Installed ${installed.joinToString(", ")}")
            } catch (error: Exception) {
                onDone(false, error.message ?: "Install failed")
            }
        }
    }

    fun installRequirements(
        context: Context,
        scriptDir: File,
        requirements: List<String>,
        onProgress: (String) -> Unit,
        onDone: (Boolean, String) -> Unit,
    ) {
        thread(isDaemon = true, name = "pocky-pip-req") {
            try {
                val installed = mutableSetOf<String>()
                requirements.forEach { requirement ->
                    val name = requirement.substringBefore("==")
                        .substringBefore(">=").substringBefore("<")
                        .substringBefore("[").trim()
                    if (name.isNotEmpty() && !name.startsWith("#")) {
                        installRecursive(context, scriptDir, name, onProgress, installed, depth = 0)
                    }
                }
                onDone(true, "Installed ${installed.size} packages")
            } catch (error: Exception) {
                onDone(false, error.message ?: "Install failed")
            }
        }
    }

    /** Install a package directly from a GitHub repository zipball. */
    fun installFromGitHub(
        scriptDir: File,
        repoUrl: String,
        onProgress: (String) -> Unit,
        onDone: (Boolean, String) -> Unit,
    ) {
        thread(isDaemon = true, name = "pocky-pip-github") {
            try {
                val cleaned = repoUrl.trim().removeSuffix(".git").removeSuffix("/")
                val parts = cleaned.removePrefix("https://github.com/")
                    .removePrefix("http://github.com/").split("/")
                require(parts.size >= 2) { "Use a GitHub URL like https://github.com/owner/repo" }
                val owner = parts[0]
                val repo = parts[1]
                onProgress("Downloading $owner/$repo from GitHub...")
                val zipBytes = download(
                    "https://api.github.com/repos/$owner/$repo/zipball/HEAD"
                )
                val packagesDir = File(scriptDir, "packages").apply { mkdirs() }
                var copied = 0
                ZipInputStream(zipBytes.inputStream()).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        val name = entry.name
                        // Strip the top-level owner-repo-sha folder, then
                        // keep importable code: src/ layout or top-level
                        // packages and modules.
                        val relative = name.substringAfter("/", "")
                        val target = when {
                            relative.startsWith("src/") ->
                                File(packagesDir, relative.removePrefix("src/"))
                            relative.endsWith(".py") && !relative.contains("/") ->
                                File(packagesDir, relative)
                            relative.contains("/") &&
                                !relative.startsWith("tests/") &&
                                !relative.startsWith("docs/") &&
                                !relative.startsWith(".github/") ->
                                File(packagesDir, relative)
                            else -> null
                        }
                        if (target != null && !entry.isDirectory) {
                            require(
                                target.canonicalPath.startsWith(packagesDir.canonicalPath)
                            ) { "Unsafe path in repository archive" }
                            target.parentFile?.mkdirs()
                            target.outputStream().use { zip.copyTo(it) }
                            copied++
                        }
                        entry = zip.nextEntry
                    }
                }
                require(copied > 0) { "No Python code found in that repository" }
                recordInstalled(scriptDir, "$owner/$repo", "github")
                onDone(true, "Installed $owner/$repo from GitHub ($copied files)")
            } catch (error: Exception) {
                onDone(false, error.message ?: "GitHub install failed")
            }
        }
    }

    private fun installRecursive(
        context: Context,
        scriptDir: File,
        packageName: String,
        onProgress: (String) -> Unit,
        installed: MutableSet<String>,
        depth: Int,
    ) {
        val normalized = packageName.lowercase().replace('_', '-')
        if (normalized in installed || depth > 8) return
        installed.add(normalized)

        // PockyVPS native packs: Android wheels we cross-compiled for
        // packages PyPI does not provide (PyNaCl, cffi, ...). They ship
        // inside the APK, so they install even offline.
        val bundled = findBundledWheel(context, normalized)
        if (bundled != null) {
            onProgress("Installing $packageName from PockyVPS native pack...")
            val (wheelName, wheelBytes) = bundled
            val version = wheelName.split("-").getOrElse(1) { "" }
            val requires = unpackWheel(scriptDir, wheelBytes)
            recordInstalled(
                scriptDir, packageName, version,
                wheelFileNames(wheelBytes),
            )
            onProgress("Installed $packageName $version (native pack)")
            requires.forEach { requirement ->
                val depName = requirement.substringBefore(" ")
                    .substringBefore("(").substringBefore("[")
                    .substringBefore("<").substringBefore(">")
                    .substringBefore("=").substringBefore("!").trim()
                if (depName.isNotEmpty()) {
                    installRecursive(
                        context, scriptDir, depName, onProgress, installed, depth + 1
                    )
                }
            }
            return
        }

        onProgress("Looking up $packageName on PyPI...")
        val metadata = JSONObject(
            downloadText("https://pypi.org/pypi/$packageName/json")
        )
        val info = metadata.getJSONObject("info")
        val version = info.optString("version")
        val files = metadata.getJSONArray("urls")

        var wheelUrl: String? = null
        var wheelName: String? = null
        for (i in 0 until files.length()) {
            val file = files.getJSONObject(i)
            val filename = file.optString("filename")
            if (!filename.endsWith(".whl")) continue
            val isPure = filename.contains("-py3-none-any") ||
                filename.contains("-py2.py3-none-any")
            val isAndroid = filename.contains("android") &&
                (filename.contains("arm64") || filename.contains("aarch64") ||
                    filename.contains("x86_64"))
            if (isPure || isAndroid) {
                wheelUrl = file.optString("url")
                wheelName = filename
                if (isPure) break
            }
        }
        if (wheelUrl == null) {
            throw IllegalStateException(
                "$packageName has no pure-Python or Android wheel. " +
                    "It needs native code that cannot be compiled on the phone."
            )
        }

        onProgress("Downloading $wheelName...")
        val wheelBytes = download(wheelUrl)
        val packagesDir = File(scriptDir, "packages").apply { mkdirs() }
        val writtenFiles = mutableListOf<String>()
        var requiresDist: List<String> = emptyList()
        ZipInputStream(wheelBytes.inputStream()).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val name = entry.name
                if (name.endsWith(".dist-info/METADATA")) {
                    val text = zip.readBytes().decodeToString()
                    requiresDist = text.lines()
                        .filter { it.startsWith("Requires-Dist:") }
                        .map { it.removePrefix("Requires-Dist:").trim() }
                        .filter { !it.contains("extra ==") }
                        .map { it.substringBefore(";").trim() }
                } else if (!entry.isDirectory &&
                    !name.contains(".dist-info/") &&
                    !name.contains(".data/")
                ) {
                    val target = File(packagesDir, name)
                    require(target.canonicalPath.startsWith(packagesDir.canonicalPath)) {
                        "Unsafe path in wheel"
                    }
                    target.parentFile?.mkdirs()
                    target.outputStream().use { zip.copyTo(it) }
                    writtenFiles.add(name)
                }
                entry = zip.nextEntry
            }
        }
        recordInstalled(scriptDir, packageName, version, writtenFiles)
        onProgress("Installed $packageName $version")

        requiresDist.forEach { requirement ->
            val depName = requirement.substringBefore(" ")
                .substringBefore("(").substringBefore("[")
                .substringBefore("<").substringBefore(">")
                .substringBefore("=").substringBefore("!").trim()
            if (depName.isNotEmpty()) {
                runCatching {
                    installRecursive(context, scriptDir, depName, onProgress, installed, depth + 1)
                }.onFailure {
                    onProgress("Skipped dependency $depName: ${it.message}")
                }
            }
        }
    }

    private fun findBundledWheel(
        context: Context,
        normalizedName: String,
    ): Pair<String, ByteArray>? {
        val names = runCatching {
            context.assets.list("native-packs")?.toList() ?: emptyList()
        }.getOrDefault(emptyList())
        val match = names.firstOrNull { fileName ->
            fileName.substringBefore("-").lowercase().replace('_', '-') ==
                normalizedName
        } ?: return null
        val bytes = context.assets.open("native-packs/$match")
            .use { it.readBytes() }
        return match to bytes
    }

    /** Unpack a wheel into packages/, returning its Requires-Dist list. */
    private fun unpackWheel(scriptDir: File, wheelBytes: ByteArray): List<String> {
        val packagesDir = File(scriptDir, "packages").apply { mkdirs() }
        var requiresDist: List<String> = emptyList()
        ZipInputStream(wheelBytes.inputStream()).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val name = entry.name
                if (name.endsWith(".dist-info/METADATA")) {
                    val text = zip.readBytes().decodeToString()
                    requiresDist = text.lines()
                        .filter { it.startsWith("Requires-Dist:") }
                        .map { it.removePrefix("Requires-Dist:").trim() }
                        .filter { !it.contains("extra ==") }
                        .map { it.substringBefore(";").trim() }
                } else if (!entry.isDirectory &&
                    !name.contains(".dist-info/") &&
                    !name.contains(".data/")
                ) {
                    val target = File(packagesDir, name)
                    require(target.canonicalPath.startsWith(packagesDir.canonicalPath)) {
                        "Unsafe path in wheel"
                    }
                    target.parentFile?.mkdirs()
                    target.outputStream().use { zip.copyTo(it) }
                }
                entry = zip.nextEntry
            }
        }
        return requiresDist
    }

    private fun wheelFileNames(wheelBytes: ByteArray): List<String> {
        val names = mutableListOf<String>()
        ZipInputStream(wheelBytes.inputStream()).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory &&
                    !entry.name.contains(".dist-info/") &&
                    !entry.name.contains(".data/")
                ) {
                    names.add(entry.name)
                }
                entry = zip.nextEntry
            }
        }
        return names
    }

    private fun recordInstalled(
        scriptDir: File,
        name: String,
        version: String,
        files: List<String> = emptyList(),
    ) {
        val file = File(scriptDir, "installed.json")
        val json = if (file.exists()) {
            runCatching { JSONObject(file.readText()) }.getOrDefault(JSONObject())
        } else {
            JSONObject()
        }
        val entry = JSONObject().put("version", version)
        if (files.isNotEmpty()) {
            entry.put("files", org.json.JSONArray(files))
        }
        json.put(name, entry)
        file.writeText(json.toString(2))
    }

    private fun downloadText(url: String): String = download(url).decodeToString()

    private fun download(url: String): ByteArray {
        var current = url
        repeat(5) {
            val connection = URL(current).openConnection() as HttpURLConnection
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 20_000
            connection.readTimeout = 60_000
            connection.setRequestProperty("User-Agent", "PockyVPS/0.1")
            val code = connection.responseCode
            if (code in 300..399) {
                current = connection.getHeaderField("Location")
                    ?: throw IllegalStateException("Redirect without location")
                connection.disconnect()
            } else if (code == 200) {
                return connection.inputStream.use { it.readBytes() }
            } else {
                throw IllegalStateException("Download failed with HTTP $code for $url")
            }
        }
        throw IllegalStateException("Too many redirects for $url")
    }
}


/** A script project imported from a zip file or GitHub repository. */
data class ImportedProject(
    val suggestedName: String,
    val entryCode: String,
    val entryName: String,
    val files: Map<String, ByteArray>,
    val requirements: List<String>,
    val envNames: List<String>,
)

/**
 * Turns a zip archive or GitHub repository into a script project:
 * finds the entry file (main.py, bot.py, app.py, or the only .py),
 * collects requirements.txt and .env.example keys, and keeps every
 * project file so imports between modules keep working.
 */
object ProjectImporter {

    fun fromZip(zipBytes: ByteArray, fallbackName: String): ImportedProject {
        val files = linkedMapOf<String, ByteArray>()
        ZipInputStream(zipBytes.inputStream()).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    files[entry.name] = zip.readBytes()
                }
                entry = zip.nextEntry
            }
        }
        return build(files, fallbackName)
    }

    fun fromGitHub(
        repoUrl: String,
        onDone: (ImportedProject?, String?) -> Unit,
    ) {
        thread(isDaemon = true, name = "pocky-import-github") {
            try {
                val cleaned = repoUrl.trim().removeSuffix(".git").removeSuffix("/")
                val parts = cleaned.removePrefix("https://github.com/")
                    .removePrefix("http://github.com/").split("/")
                require(parts.size >= 2) {
                    "Use a GitHub URL like https://github.com/owner/repo"
                }
                val bytes = downloadZip(
                    "https://api.github.com/repos/${parts[0]}/${parts[1]}/zipball/HEAD"
                )
                val project = fromZip(bytes, parts[1])
                android.os.Handler(android.os.Looper.getMainLooper())
                    .post { onDone(project, null) }
            } catch (error: Exception) {
                val message = error.message ?: "GitHub import failed"
                android.os.Handler(android.os.Looper.getMainLooper())
                    .post { onDone(null, message) }
            }
        }
    }

    private fun downloadZip(url: String): ByteArray {
        var current = url
        repeat(5) {
            val connection = URL(current).openConnection() as HttpURLConnection
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 20_000
            connection.readTimeout = 60_000
            connection.setRequestProperty("User-Agent", "PockyVPS/0.2")
            val code = connection.responseCode
            if (code in 300..399) {
                current = connection.getHeaderField("Location")
                    ?: throw IllegalStateException("Redirect without location")
                connection.disconnect()
            } else if (code == 200) {
                return connection.inputStream.use { it.readBytes() }
            } else {
                throw IllegalStateException("Download failed with HTTP $code")
            }
        }
        throw IllegalStateException("Too many redirects")
    }

    private fun build(
        rawFiles: Map<String, ByteArray>,
        fallbackName: String,
    ): ImportedProject {
        // Strip a single shared top-level folder (GitHub zipballs and
        // most project zips have one).
        val firstSegments = rawFiles.keys.map { it.substringBefore("/") }.distinct()
        val stripPrefix = if (firstSegments.size == 1 &&
            rawFiles.keys.all { it.contains("/") }
        ) {
            firstSegments.first() + "/"
        } else {
            ""
        }
        val files = rawFiles.entries.associate { (path, bytes) ->
            path.removePrefix(stripPrefix) to bytes
        }.filterKeys { path ->
            !path.startsWith(".git/") &&
                !path.contains("__pycache__/") &&
                !path.startsWith("venv/") &&
                !path.startsWith(".venv/")
        }

        val pythonFiles = files.keys.filter { it.endsWith(".py") }
        val entryName = listOf("main.py", "bot.py", "app.py", "run.py")
            .firstOrNull { it in files }
            ?: pythonFiles.filter { !it.contains("/") }.singleOrNull()
            ?: pythonFiles.minByOrNull { it.count { ch -> ch == '/' } }
            ?: throw IllegalStateException("No Python file found in this project")

        val requirements = files["requirements.txt"]?.decodeToString()
            ?.lines()
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() && !it.startsWith("#") }
            ?: emptyList()

        val envNames = listOf(".env.example", ".env.sample", "env.example")
            .firstNotNullOfOrNull { files[it] }
            ?.decodeToString()
            ?.lines()
            ?.map { it.substringBefore("=").trim() }
            ?.filter { it.matches(Regex("[A-Za-z_][A-Za-z0-9_]*")) }
            ?: emptyList()

        val extraFiles = files.filterKeys { it != entryName }
        return ImportedProject(
            suggestedName = fallbackName,
            entryCode = files.getValue(entryName).decodeToString(),
            entryName = entryName,
            files = extraFiles,
            requirements = requirements,
            envNames = envNames,
        )
    }
}
