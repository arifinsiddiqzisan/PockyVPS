package app.pockyvps

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager as AndroidPackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import app.pockyvps.data.Prefs
import app.pockyvps.data.ScriptItem
import app.pockyvps.data.ScriptStore
import app.pockyvps.data.ThemeMode
import app.pockyvps.runtime.MODULE_TO_PACKAGE
import app.pockyvps.runtime.PACKAGE_CATALOG
import app.pockyvps.runtime.PackageManager
import app.pockyvps.runtime.ProjectImporter
import app.pockyvps.runtime.PythonRuntime
import app.pockyvps.runtime.ScriptManager
import app.pockyvps.service.NotificationMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PockyRoot() }
    }
}

private enum class Screen { ONBOARDING, HOME, SETTINGS, ADD_SCRIPT, SCRIPT_DETAIL, LIBRARY }

@Composable
private fun PockyRoot() {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var themeMode by remember { mutableStateOf(prefs.themeMode) }
    var dynamicColor by remember { mutableStateOf(prefs.dynamicColor) }
    var accent by remember { mutableStateOf(prefs.accent) }
    var screen by remember {
        mutableStateOf(if (prefs.onboardingDone) Screen.HOME else Screen.ONBOARDING)
    }
    var detailId by remember { mutableStateOf<String?>(null) }

    PockyTheme(themeMode, dynamicColor, accent) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                (slideInHorizontally(tween(300)) { it / 4 } + fadeIn(tween(300)))
                    .togetherWith(
                        slideOutHorizontally(tween(300)) { -it / 4 } + fadeOut(tween(300))
                    )
            },
            label = "screen",
        ) { currentScreen ->
        when (currentScreen) {
            Screen.ONBOARDING -> OnboardingScreen(
                onFinish = {
                    prefs.onboardingDone = true
                    screen = Screen.HOME
                },
            )
            Screen.HOME -> HomeScreen(
                onSettings = { screen = Screen.SETTINGS },
                onAddScript = { screen = Screen.ADD_SCRIPT },
                onOpenScript = { detailId = it; screen = Screen.SCRIPT_DETAIL },
                onLibrary = { screen = Screen.LIBRARY },
            )
            Screen.SETTINGS -> SettingsScreen(
                themeMode = themeMode,
                onThemeMode = { themeMode = it; prefs.themeMode = it },
                dynamicColor = dynamicColor,
                onDynamicColor = { dynamicColor = it; prefs.dynamicColor = it },
                accent = accent,
                onAccent = { accent = it; prefs.accent = it },
                onReplayWelcome = { screen = Screen.ONBOARDING },
                onBack = { screen = Screen.HOME },
            )
            Screen.ADD_SCRIPT -> AddScriptScreen(
                onBack = { screen = Screen.HOME },
                onCreated = { id, run ->
                    if (run) {
                        ScriptStore(context).get(id)?.let {
                            ScriptManager.start(context, it)
                        }
                    }
                    detailId = id
                    screen = Screen.SCRIPT_DETAIL
                },
            )
            Screen.LIBRARY -> LibraryScreen(onBack = { screen = Screen.HOME })
            Screen.SCRIPT_DETAIL -> {
                val id = detailId
                if (id == null) {
                    screen = Screen.HOME
                } else {
                    ScriptDetailScreen(
                        scriptId = id,
                        onBack = { screen = Screen.HOME },
                        onDeleted = { screen = Screen.HOME },
                    )
                }
            }
        }
        }
    }
}

@Composable
fun PockyTheme(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    accent: String,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }
    val accentColor = when (accent) {
        "green" -> Color(0xFF2E7D32)
        "purple" -> Color(0xFF6A1B9A)
        "orange" -> Color(0xFFEF6C00)
        "teal" -> Color(0xFF00838F)
        else -> Color(0xFF1565C0)
    }
    var scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> darkColorScheme(primary = accentColor)
        else -> lightColorScheme(primary = accentColor)
    }
    if (themeMode == ThemeMode.AMOLED) {
        scheme = scheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceVariant = Color(0xFF111111),
        )
    }
    // Smoothly animate every color when the theme changes, so switching
    // Light / Dark / AMOLED / accent feels like a Material transition
    // instead of a hard cut.
    val animated = scheme.copy(
        primary = animateColorAsState(scheme.primary, tween(600), label = "primary").value,
        onPrimary = animateColorAsState(scheme.onPrimary, tween(600), label = "onPrimary").value,
        primaryContainer = animateColorAsState(scheme.primaryContainer, tween(600), label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(scheme.onPrimaryContainer, tween(600), label = "onPrimaryContainer").value,
        secondary = animateColorAsState(scheme.secondary, tween(600), label = "secondary").value,
        onSecondary = animateColorAsState(scheme.onSecondary, tween(600), label = "onSecondary").value,
        secondaryContainer = animateColorAsState(scheme.secondaryContainer, tween(600), label = "secondaryContainer").value,
        onSecondaryContainer = animateColorAsState(scheme.onSecondaryContainer, tween(600), label = "onSecondaryContainer").value,
        tertiary = animateColorAsState(scheme.tertiary, tween(600), label = "tertiary").value,
        onTertiary = animateColorAsState(scheme.onTertiary, tween(600), label = "onTertiary").value,
        background = animateColorAsState(scheme.background, tween(600), label = "background").value,
        onBackground = animateColorAsState(scheme.onBackground, tween(600), label = "onBackground").value,
        surface = animateColorAsState(scheme.surface, tween(600), label = "surface").value,
        onSurface = animateColorAsState(scheme.onSurface, tween(600), label = "onSurface").value,
        surfaceVariant = animateColorAsState(scheme.surfaceVariant, tween(600), label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(scheme.onSurfaceVariant, tween(600), label = "onSurfaceVariant").value,
        outline = animateColorAsState(scheme.outline, tween(600), label = "outline").value,
        outlineVariant = animateColorAsState(scheme.outlineVariant, tween(600), label = "outlineVariant").value,
        error = animateColorAsState(scheme.error, tween(600), label = "error").value,
        onError = animateColorAsState(scheme.onError, tween(600), label = "onError").value,
    )
    MaterialTheme(colorScheme = animated, content = content)
}

// ---------------------------------------------------------------- onboarding

private data class WelcomePage(val title: String, val body: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OnboardingScreen(onFinish: () -> Unit) {
    val pages = listOf(
        WelcomePage(
            "Welcome to PockyVPS",
            "Run Python scripts in the background on your phone, " +
                "without renting a separate VPS.",
        ),
        WelcomePage(
            "Scripts that keep running",
            "Each script runs as its own process. Toggle it on and it keeps " +
                "working with the screen off; toggle it off and it really stops.",
        ),
        WelcomePage(
            "Config inside the app",
            "Enter tokens and environment values in simple forms inside " +
                "PockyVPS. No terminal, no manual file editing.",
        ),
    )
    var page by remember { mutableIntStateOf(0) }
    val isPermissionPage = page == pages.size
    BackHandler(enabled = page > 0) { page-- }

    Scaffold(
        bottomBar = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(horizontalArrangement = Arrangement.Center) {
                    repeat(pages.size + 1) { index ->
                        Box(
                            Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (index == page) 10.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == page) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (page > 0) {
                        TextButton(onClick = { page-- }) { Text("Back") }
                    } else {
                        TextButton(onClick = onFinish) { Text("Skip") }
                    }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { if (isPermissionPage) onFinish() else page++ }) {
                        Text(if (isPermissionPage) "Get started" else "Next")
                    }
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(12.dp))
            Image(
                // Not R.mipmap.ic_launcher: that is an adaptive-icon XML,
                // which Compose painterResource cannot load and crashes on.
                painter = painterResource(R.drawable.app_icon),
                contentDescription = "PockyVPS icon",
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(24.dp)),
            )
            Spacer(Modifier.height(20.dp))
            if (!isPermissionPage) {
                Text(
                    pages[page].title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    pages[page].body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    "Permissions",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "These keep your scripts alive in the background. " +
                        "You can change them later in Settings.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                PermissionCards()
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PermissionCards() {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { refresh++ }

    val notificationsGranted = remember(refresh) {
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == AndroidPackageManager.PERMISSION_GRANTED
    }
    val batteryUnrestricted = remember(refresh) {
        val power = context.getSystemService(PowerManager::class.java)
        power?.isIgnoringBatteryOptimizations(context.packageName) == true
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PermissionRow(
            icon = { Icon(Icons.Filled.Notifications, contentDescription = null) },
            title = "Notifications",
            detail = if (notificationsGranted) {
                "Allowed. You will see which scripts are running."
            } else {
                "Shows the running-scripts notification and crash alerts."
            },
            granted = notificationsGranted,
            actionLabel = "Allow",
            onAction = {
                if (Build.VERSION.SDK_INT >= 33) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
        )
        PermissionRow(
            icon = { Icon(Icons.Filled.BatteryChargingFull, contentDescription = null) },
            title = "Battery optimization",
            detail = if (batteryUnrestricted) {
                "Unrestricted. Android will not stop your scripts to save battery."
            } else {
                "Allow unrestricted battery so scripts survive in the background."
            },
            granted = batteryUnrestricted,
            actionLabel = "Allow",
            onAction = {
                runCatching {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:${context.packageName}"),
                        )
                    )
                }
            },
        )
        PermissionRow(
            icon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
            title = "Auto-start",
            detail = "Allow Auto-start in system settings so scripts " +
                "can restart after reboot.",
            granted = false,
            actionLabel = "Open settings",
            onAction = { openAppSettings(context) },
        )
    }
}

@Composable
private fun PermissionRow(
    icon: @Composable () -> Unit,
    title: String,
    detail: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) { icon() }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(14.dp))
            if (granted) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = "Allowed",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            } else {
                OutlinedButton(onClick = onAction) { Text(actionLabel) }
            }
        }
    }
}

private fun openAppSettings(context: Context) {
    runCatching {
        context.startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}"),
            )
        )
    }
}

// ---------------------------------------------------------------------- home

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    onSettings: () -> Unit,
    onAddScript: () -> Unit,
    onOpenScript: (String) -> Unit,
    onLibrary: () -> Unit,
) {
    val context = LocalContext.current
    val python = remember { PythonRuntime(context) }
    val store = remember { ScriptStore(context) }
    var scripts by remember { mutableStateOf(store.list()) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    val runningCount = ScriptManager.runningCount()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PockyVPS", fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = onLibrary) {
                        Icon(Icons.Filled.LibraryBooks, contentDescription = "Package library")
                    }
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showLanguageSheet = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add script")
            }
        },
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Spacer(Modifier.height(4.dp)) }
            item { SummaryCard(runningCount) }
            item {
                RuntimeStatusCard(python.isInstalled(), python.version())
            }
            if (scripts.isEmpty()) {
                item {
                    Text(
                        "No scripts yet. Tap + to add your first Python script.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            }
            items(scripts, key = { it.id }) { script ->
                ScriptCard(
                    script = script,
                    running = ScriptManager.isRunning(script.id),
                    onToggle = { on ->
                        if (on) ScriptManager.start(context, script)
                        else ScriptManager.stop(context, script.id)
                    },
                    onClick = { onOpenScript(script.id) },
                )
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showLanguageSheet) {
        ModalBottomSheet(onDismissRequest = { showLanguageSheet = false }) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                Text(
                    "New script",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(16.dp))
                Card(
                    onClick = {
                        showLanguageSheet = false
                        onAddScript()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_python),
                            contentDescription = "Python logo",
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("Python", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (python.isInstalled()) {
                                    "Python ${python.version()}"
                                } else {
                                    "Runtime not bundled in this build yet"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Rust, C and Go are planned for later versions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun SummaryCard(runningCount: Int) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                if (runningCount == 1) "1 script running"
                else "$runningCount scripts running",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "Your pocket VPS is ready.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RuntimeStatusCard(installed: Boolean, version: String?) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_python),
                contentDescription = "Python logo",
                modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Python runtime", style = MaterialTheme.typography.titleSmall)
                Text(
                    if (installed) "CPython $version, process per script"
                    else "Not bundled yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = installed, onCheckedChange = null, enabled = false)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScriptCard(
    script: ScriptItem,
    running: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_python),
                contentDescription = null,
                modifier = Modifier.size(36.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    script.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (running) Color(0xFF2E7D32)
                                else MaterialTheme.colorScheme.outline
                            )
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (running) "Running" else "Stopped",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Switch(checked = running, onCheckedChange = onToggle)
        }
    }
}

// ------------------------------------------------------------------ settings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeMode: (ThemeMode) -> Unit,
    dynamicColor: Boolean,
    onDynamicColor: (Boolean) -> Unit,
    accent: String,
    onAccent: (String) -> Unit,
    onReplayWelcome: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var notificationMode by remember { mutableStateOf(prefs.notificationMode) }
    val python = remember { PythonRuntime(context) }
    BackHandler { onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingsSection("Appearance") {
                ThemeMode.entries.forEach { mode ->
                    RadioRow(
                        label = when (mode) {
                            ThemeMode.SYSTEM -> "System default"
                            ThemeMode.LIGHT -> "Light"
                            ThemeMode.DARK -> "Dark"
                            ThemeMode.AMOLED -> "AMOLED black"
                        },
                        selected = themeMode == mode,
                        onClick = { onThemeMode(mode) },
                    )
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onDynamicColor(!dynamicColor) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Dynamic color", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Use colors from your wallpaper (Material You).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = dynamicColor, onCheckedChange = onDynamicColor)
                }
                if (!dynamicColor) {
                    Text("Accent color", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(
                            "blue" to Color(0xFF1565C0),
                            "green" to Color(0xFF2E7D32),
                            "purple" to Color(0xFF6A1B9A),
                            "orange" to Color(0xFFEF6C00),
                            "teal" to Color(0xFF00838F),
                        ).forEach { (name, color) ->
                            Box(
                                Modifier
                                    .size(if (accent == name) 40.dp else 34.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            ) {
                                TextButton(onClick = { onAccent(name) }) { Text("") }
                            }
                        }
                    }
                }
            }

            SettingsSection("Running-scripts notification") {
                NotificationMode.entries.forEach { mode ->
                    RadioRow(
                        label = when (mode) {
                            NotificationMode.DETAILED -> "Detailed"
                            NotificationMode.MINIMAL -> "Minimal (default)"
                            NotificationMode.HIDDEN -> "Hidden"
                        },
                        detail = when (mode) {
                            NotificationMode.DETAILED ->
                                "Full notification with Stop all and Open actions."
                            NotificationMode.MINIMAL ->
                                "Silent and collapsed by Android."
                            NotificationMode.HIDDEN ->
                                "As hidden as Android allows. A foreground service " +
                                    "must always supply a notification; on Android 13+ " +
                                    "turn off notifications for PockyVPS in system " +
                                    "settings to remove it from the drawer. Crash " +
                                    "alerts will also stay hidden."
                        },
                        selected = notificationMode == mode,
                        onClick = {
                            notificationMode = mode
                            prefs.notificationMode = mode
                        },
                    )
                }
                if (notificationMode == NotificationMode.HIDDEN) {
                    OutlinedButton(onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            )
                        }
                    }) { Text("Open notification settings") }
                }
            }

            SettingsSection("Permissions") {
                PermissionCards()
            }

            SettingsSection("About") {
                Text(
                    "PockyVPS 1.0.3",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    if (python.isInstalled()) {
                        "Bundled runtime: CPython ${python.version()}"
                    } else {
                        "Python runtime not bundled in this build."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(onClick = onReplayWelcome) {
                    Text("Replay welcome pages")
                }
                val crashLog = remember {
                    java.io.File(context.filesDir, "crash.log")
                        .takeIf { it.exists() }?.readText()
                }
                if (crashLog != null) {
                    Text(
                        "Last crash",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        crashLog.lines().take(12).joinToString("\n"),
                        style = MaterialTheme.typography.bodySmall
                            .copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            content()
        }
    }
}

@Composable
private fun RadioRow(
    label: String,
    detail: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (detail != null) {
                Text(
                    detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// --------------------------------------------------------------- add script

private val TEMPLATES = listOf(
    "Hello loop" to """
        import time

        count = 0
        while True:
            count += 1
            print(f"Hello from PockyVPS, tick {count}", flush=True)
            time.sleep(5)
    """.trimIndent(),
    "Env example" to """
        import os
        import time

        token = os.environ.get("BOT_TOKEN", "")
        print("Token configured:", bool(token), flush=True)
        while True:
            time.sleep(60)
    """.trimIndent(),
)

/** Hide bot tokens and similar secrets that scripts print into logs. */
private fun redactSecrets(text: String): String =
    text.replace(Regex("""bot\d+:[A-Za-z0-9_-]{20,}"""), "bot***")
        .replace(Regex("""\b\d{8,}:[A-Za-z0-9_-]{30,}\b"""), "***")

/** Find environment variable names a script reads, in all common styles. */
private fun detectEnvNames(code: String): List<String> {
    val patterns = listOf(
        Regex("""os\.environ\.get\(\s*["']([A-Za-z_][A-Za-z0-9_]*)["']"""),
        Regex("""os\.getenv\(\s*["']([A-Za-z_][A-Za-z0-9_]*)["']"""),
        Regex("""environ\[\s*["']([A-Za-z_][A-Za-z0-9_]*)["']\s*\]"""),
        Regex("""getenv\(\s*["']([A-Za-z_][A-Za-z0-9_]*)["']"""),
        // Hardcoded config constants: TOKEN = "YOUR_BOT_TOKEN"
        Regex(
            """(?m)^\s*([A-Z][A-Z0-9_]*(?:TOKEN|KEY|SECRET|PASSWORD|API_ID|API_HASH|CHAT_ID|DATABASE_URL)[A-Z0-9_]*)\s*=\s*["'][^"']*["']"""
        ),
        Regex(
            """(?m)^\s*((?:TOKEN|API_KEY|SECRET|PASSWORD|BOT_TOKEN|API_ID|API_HASH))\s*=\s*["'][^"']*["']"""
        ),
    )
    return patterns.flatMap { it.findAll(code).map { m -> m.groupValues[1] } }
        .distinct()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddScriptScreen(
    onBack: () -> Unit,
    onCreated: (String, Boolean) -> Unit,
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf(TEMPLATES[0].second) }
    val envKeys = remember { mutableStateListOf<String>() }
    val envValues = remember { mutableStateListOf<String>() }
    var error by remember { mutableStateOf<String?>(null) }
    var extraFiles by remember { mutableStateOf<Map<String, ByteArray>>(emptyMap()) }
    var importRequirements by remember { mutableStateOf<List<String>>(emptyList()) }
    var githubRepo by remember { mutableStateOf("") }
    var importNote by remember { mutableStateOf<String?>(null) }
    BackHandler { onBack() }

    fun applyImport(project: app.pockyvps.runtime.ImportedProject) {
        if (name.isBlank()) name = project.suggestedName
        code = project.entryCode
        extraFiles = project.files
        importRequirements = project.requirements
        project.envNames.forEach { key ->
            if (key !in envKeys) {
                envKeys.add(key)
                envValues.add("")
            }
        }
        importNote = "Imported ${project.entryName}" +
            if (project.requirements.isNotEmpty()) {
                " with ${project.requirements.size} requirements to install."
            } else {
                "."
            }
    }

    val fileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)
                ?.use { it.readBytes() } ?: error("Could not read file")
            // SAF document URIs often hide the real file name in the
            // path, so ask the provider for the display name first.
            var displayName = ""
            runCatching {
                context.contentResolver.query(
                    uri,
                    arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                    null, null, null,
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        displayName = cursor.getString(0) ?: ""
                    }
                }
            }
            if (displayName.isBlank()) {
                displayName = uri.lastPathSegment
                    ?.substringAfterLast("/") ?: "imported"
            }
            val isZip = displayName.endsWith(".zip", ignoreCase = true) ||
                (bytes.size > 2 && bytes[0] == 'P'.code.toByte() &&
                    bytes[1] == 'K'.code.toByte())
            val isPython = displayName.endsWith(".py", ignoreCase = true) ||
                displayName.endsWith(".py.txt", ignoreCase = true) ||
                displayName.endsWith(".txt", ignoreCase = true)
            when {
                isZip ->
                    applyImport(
                        ProjectImporter.fromZip(
                            bytes,
                            displayName.removeSuffix(".zip"),
                        )
                    )
                isPython -> {
                    if (name.isBlank()) {
                        name = displayName
                            .removeSuffix(".txt").removeSuffix(".py")
                    }
                    code = bytes.decodeToString()
                    importNote = "Imported $displayName"
                }
                else -> error(
                    "Choose a .py file or a .zip project " +
                        "(got $displayName)"
                )
            }
        }.onFailure { error = it.message }
    }

    // Scan the code continuously: variables like TOKEN appear as fields
    // automatically, ready for the user to fill in.
    LaunchedEffect(code) {
        detectEnvNames(code).forEach { key ->
            if (key !in envKeys) {
                envKeys.add(key)
                envValues.add("")
            }
        }
    }

    fun create(run: Boolean) {
        if (name.isBlank()) {
            error = "Give your script a name."
            return
        }
        if (code.isBlank()) {
            error = "Paste or write some Python code first."
            return
        }
        val env = envKeys.indices
            .map { envKeys[it].trim() to envValues[it] }
            .filter { it.first.isNotEmpty() }
            .toMap()
        // If the code hardcodes TOKEN = "..." and the user entered a
        // value in the form, move the secret out of the code.
        var finalCode = code
        env.forEach { (key, value) ->
            if (value.isNotEmpty()) {
                val pattern = Regex(
                    """(?m)^(\s*)""" + Regex.escape(key) +
                        """\s*=\s*["'][^"']*["']"""
                )
                if (pattern.containsMatchIn(finalCode)) {
                    finalCode = pattern.replace(finalCode) { match ->
                        match.groupValues[1] +
                            key + " = os.environ.get(\"" + key + "\", \"\")"
                    }
                    if (!finalCode.contains("import os")) {
                        finalCode = "import os\n" + finalCode
                    }
                }
            }
        }
        val store = ScriptStore(context)
        val item = store.create(name.trim(), finalCode, env, extraFiles)
        if (importRequirements.isNotEmpty()) {
            importNote = "Installing requirements..."
            PackageManager.installRequirements(
                context = context,
                scriptDir = store.scriptDir(item),
                requirements = importRequirements,
                onProgress = { importNote = it },
                onDone = { _, _ -> onCreated(item.id, run) },
            )
        } else {
            onCreated(item.id, run)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Python script", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ic_python),
                    contentDescription = "Python logo",
                    modifier = Modifier.size(40.dp),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "Python ${PythonRuntime(context).version() ?: ""}",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Script name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TEMPLATES.forEach { (label, template) ->
                    OutlinedButton(onClick = { code = template }) { Text(label) }
                }
            }
            Text(
                "Import",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    fileLauncher.launch(arrayOf("*/*"))
                }) { Text("Python file or zip") }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = githubRepo,
                    onValueChange = { githubRepo = it },
                    label = { Text("GitHub repo URL") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    enabled = githubRepo.isNotBlank(),
                    onClick = {
                        importNote = "Downloading repository..."
                        ProjectImporter.fromGitHub(githubRepo) { project, failure ->
                            if (project != null) {
                                applyImport(project)
                            } else {
                                error = failure
                            }
                        }
                    },
                ) { Text("Import") }
            }
            if (importNote != null) {
                Text(
                    importNote!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("main.py") },
                textStyle = MaterialTheme.typography.bodyMedium
                    .copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 220.dp),
            )

            Text(
                "Environment variables",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "Tokens and config values, entered here in the app and " +
                    "passed to your script when it starts.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            envKeys.indices.forEach { index ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = envKeys[index],
                        onValueChange = { envKeys[index] = it },
                        label = { Text("KEY") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = envValues[index],
                        onValueChange = { envValues[index] = it },
                        label = { Text("Value") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = {
                        envKeys.removeAt(index)
                        envValues.removeAt(index)
                    }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Remove variable")
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    envKeys.add("")
                    envValues.add("")
                }) { Text("Add variable") }
                OutlinedButton(onClick = {
                    detectEnvNames(code).forEach { key ->
                        if (key !in envKeys) {
                            envKeys.add(key)
                            envValues.add("")
                        }
                    }
                }) { Text("Detect from code") }
            }

            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { create(run = false) }) {
                    Text("Create")
                }
                Button(onClick = { create(run = true) }) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Create and run")
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ------------------------------------------------------------ script detail

private enum class DetailTab { OVERVIEW, LOGS, PACKAGES, CODE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScriptDetailScreen(
    scriptId: String,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
) {
    val context = LocalContext.current
    val store = remember { ScriptStore(context) }
    var script by remember { mutableStateOf(store.get(scriptId)) }
    var code by remember { mutableStateOf(script?.let { store.readCode(it) } ?: "") }
    var savedNote by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableStateOf(DetailTab.OVERVIEW) }
    val current = script
    BackHandler { onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(current?.name ?: "Script", fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (current != null) {
                        IconButton(onClick = {
                            ScriptManager.stop(context, current.id)
                            store.delete(current)
                            onDeleted()
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete script")
                        }
                    }
                },
            )
        },
    ) { padding ->
        if (current == null) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Text("This script no longer exists.")
                Button(onClick = onBack) { Text("Back") }
            }
            return@Scaffold
        }
        val running = ScriptManager.isRunning(current.id)

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_python),
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            current.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            if (running) "Running" else "Stopped",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = running,
                        onCheckedChange = { on ->
                            if (on) ScriptManager.start(context, current)
                            else ScriptManager.stop(context, current.id)
                        },
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DetailTab.entries.forEach { entry ->
                    val selected = tab == entry
                    val label = entry.name.lowercase()
                        .replaceFirstChar { it.uppercase() }
                    if (selected) {
                        Button(
                            onClick = { tab = entry },
                            modifier = Modifier.weight(1f),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 4.dp, vertical = 10.dp
                            ),
                        ) { Text(label, maxLines = 1) }
                    } else {
                        OutlinedButton(
                            onClick = { tab = entry },
                            modifier = Modifier.weight(1f),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 4.dp, vertical = 10.dp
                            ),
                        ) { Text(label, maxLines = 1) }
                    }
                }
            }

            when (tab) {
                DetailTab.OVERVIEW -> OverviewTab(
                    script = current,
                    onOpenLogs = { tab = DetailTab.LOGS },
                    onOpenPackages = { tab = DetailTab.PACKAGES },
                )
                DetailTab.LOGS -> LogsTab(script = current)
                DetailTab.PACKAGES -> PackagesTab(script = current)
                DetailTab.CODE -> Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("main.py") },
                        textStyle = MaterialTheme.typography.bodyMedium
                            .copy(fontFamily = FontFamily.Monospace),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 320.dp),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(onClick = {
                            // Pick up any new env vars the edited code reads.
                            val merged = current.environment.toMutableMap()
                            detectEnvNames(code).forEach { key ->
                                if (key !in merged) merged[key] = ""
                            }
                            val updated = current.copy(environment = merged)
                            store.update(updated, code)
                            script = store.get(current.id)
                            savedNote = if (running) {
                                "Saved. Restart the script to apply changes."
                            } else {
                                "Saved."
                            }
                        }) { Text("Save code") }
                        if (savedNote != null) {
                            Text(
                                savedNote!!,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun OverviewTab(
    script: ScriptItem,
    onOpenLogs: () -> Unit,
    onOpenPackages: () -> Unit,
) {
    val context = LocalContext.current
    val store = remember { ScriptStore(context) }
    var envState by remember { mutableStateOf(script.environment) }
    val logLines = ScriptManager.logLines(script.id)
    val missingModule = remember(logLines.size) {
        logLines.asReversed().firstNotNullOfOrNull { line ->
            Regex("""ModuleNotFoundError: No module named '([^']+)'""")
                .find(line.text)?.groupValues?.get(1)?.substringBefore(".")
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (missingModule != null) {
            val packageName = MODULE_TO_PACKAGE[missingModule] ?: missingModule
            var installing by remember { mutableStateOf(false) }
            var installNote by remember { mutableStateOf<String?>(null) }
            Card(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Missing package: $missingModule",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        "This script needs the $packageName package. " +
                            "Install it into this script and run again.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (installNote != null) {
                        Text(installNote!!, style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        enabled = !installing,
                        onClick = {
                            installing = true
                            installNote = "Installing $packageName..."
                            PackageManager.install(
                                context = context,
                                scriptDir = store.scriptDir(script),
                                packageName = packageName,
                                onProgress = { installNote = it },
                                onDone = { ok, message ->
                                    installing = false
                                    installNote = message
                                    if (ok) {
                                        ScriptManager.clearLogs(script.id)
                                        ScriptManager.start(context, script)
                                    }
                                },
                            )
                        },
                    ) {
                        Text(
                            if (installing) "Installing..."
                            else "Install $packageName and run"
                        )
                    }
                }
            }
        }

        Text(
            "Environment variables",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        if (envState.isEmpty()) {
            Text(
                "No variables yet. Variables your code reads, like TOKEN, " +
                    "are detected automatically when you save code.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        envState.entries.toList().forEach { (key, value) ->
            var fieldValue by remember(key, value) { mutableStateOf(value) }
            Card(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(key, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = fieldValue,
                        onValueChange = { fieldValue = it },
                        label = { Text("Value") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedButton(onClick = {
                        val updated = script.copy(
                            environment = envState + (key to fieldValue)
                        )
                        store.update(updated)
                        envState = updated.environment
                    }) { Text("Save $key") }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun LogsTab(script: ScriptItem) {
    val logLines = ScriptManager.logLines(script.id)
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    var follow by remember { mutableStateOf(true) }

    LaunchedEffect(logLines.size, follow) {
        if (follow && logLines.isNotEmpty()) {
            listState.animateScrollToItem(logLines.size - 1)
        }
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Live logs",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text("Follow", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.width(8.dp))
            Switch(checked = follow, onCheckedChange = { follow = it })
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = { ScriptManager.clearLogs(script.id) }) {
                Text("Clear")
            }
        }
        Card(
            Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            if (logLines.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "No output yet. Turn the script on.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(logLines.toList()) { line ->
                        Row {
                            Text(
                                timeFormat.format(Date(line.timestampMillis)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(10.dp))
                            val looksLikeError = line.isError && (
                                line.text.contains("ERROR") ||
                                    line.text.contains("Traceback") ||
                                    line.text.contains("Exception") ||
                                    line.text.contains("Error:")
                                )
                            Text(
                                redactSecrets(line.text),
                                style = MaterialTheme.typography.bodyMedium
                                    .copy(fontFamily = FontFamily.Monospace),
                                color = if (looksLikeError) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

// ----------------------------------------------------------------- packages

@Composable
private fun PackagesTab(script: ScriptItem) {
    val context = LocalContext.current
    val store = remember { ScriptStore(context) }
    PackageInstaller(
        script = script,
        scriptDir = store.scriptDir(script),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LibraryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember { ScriptStore(context) }
    val scripts = remember { store.list() }
    var selectedId by remember { mutableStateOf(scripts.firstOrNull()?.id) }
    BackHandler { onBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Package library", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (scripts.isEmpty()) {
                Text(
                    "Create a script first, then install packages into it here.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    "Install into script",
                    style = MaterialTheme.typography.titleSmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    scripts.forEach { script ->
                        if (script.id == selectedId) {
                            Button(onClick = { selectedId = script.id }) {
                                Text(script.name)
                            }
                        } else {
                            OutlinedButton(onClick = { selectedId = script.id }) {
                                Text(script.name)
                            }
                        }
                    }
                }
                val selected = scripts.firstOrNull { it.id == selectedId }
                if (selected != null) {
                    PackageInstaller(
                        script = selected,
                        scriptDir = store.scriptDir(selected),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PackageInstaller(script: ScriptItem, scriptDir: java.io.File) {
    var query by remember { mutableStateOf("") }
    var githubUrl by remember { mutableStateOf("") }
    var requirements by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    var installed by remember {
        mutableStateOf(PackageManager.installedPackages(scriptDir))
    }
    var showInstalled by remember { mutableStateOf(false) }
    var expandedPackage by remember { mutableStateOf<String?>(null) }
    var detailText by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    fun refreshInstalled() {
        installed = PackageManager.installedPackages(scriptDir)
    }

    fun isInstalled(packageName: String): Boolean {
        val wanted = packageName.lowercase().replace('_', '-')
        return installed.any { entry ->
            entry.substringBefore(" ").lowercase().replace('_', '-') == wanted
        }
    }
    val requirementsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val text = context.contentResolver.openInputStream(uri)
                ?.bufferedReader()?.use { it.readText() }
                ?: error("Could not read file")
            busy = true
            note = "Installing from requirements file..."
            PackageManager.installRequirements(
                context = context,
                scriptDir = scriptDir,
                requirements = text.lines(),
                onProgress = { note = it },
                onDone = { _, message ->
                    busy = false
                    note = message
                    refreshInstalled()
                },
            )
        }.onFailure { note = it.message }
    }

    fun runInstall(block: () -> Unit) {
        busy = true
        block()
    }

    val results = PACKAGE_CATALOG.filter {
        query.isBlank() ||
            it.name.contains(query, ignoreCase = true) ||
            it.importName.contains(query, ignoreCase = true) ||
            it.description.contains(query, ignoreCase = true)
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!showInstalled) {
                    Button(
                        onClick = { showInstalled = false },
                        modifier = Modifier.weight(1f),
                    ) { Text("Store") }
                    OutlinedButton(
                        onClick = { showInstalled = true },
                        modifier = Modifier.weight(1f),
                    ) { Text("Installed (${installed.size})") }
                } else {
                    OutlinedButton(
                        onClick = { showInstalled = false },
                        modifier = Modifier.weight(1f),
                    ) { Text("Store") }
                    Button(
                        onClick = { showInstalled = true },
                        modifier = Modifier.weight(1f),
                    ) { Text("Installed (${installed.size})") }
                }
            }
        }
        if (showInstalled) {
            if (installed.isEmpty()) {
                item {
                    Text(
                        "Nothing installed in ${script.name} yet. " +
                            "Open the Store tab to add packages.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(installed, key = { it }) { entry ->
                val packageName = entry.substringBefore(" ")
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            entry,
                            style = MaterialTheme.typography.bodyLarge
                                .copy(fontFamily = FontFamily.Monospace),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(onClick = {
                            val removed = PackageManager.uninstall(
                                scriptDir, packageName
                            )
                            note = if (removed) {
                                "Uninstalled $packageName"
                            } else {
                                "Could not uninstall $packageName"
                            }
                            refreshInstalled()
                        }) { Text("Uninstall") }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
            return@LazyColumn
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search packages") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (note != null) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Text(note!!, Modifier.padding(14.dp))
                }
            }
        }
        items(results, key = { it.name }) { pkg ->
            Card(
                onClick = {
                    if (expandedPackage == pkg.name) {
                        expandedPackage = null
                    } else {
                        expandedPackage = pkg.name
                        detailText = "Loading details..."
                        PackageManager.fetchDetails(pkg.name) { detailText = it }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            pkg.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            pkg.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "import ${pkg.importName}",
                            style = MaterialTheme.typography.bodySmall
                                .copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    if (isInstalled(pkg.name)) {
                        OutlinedButton(
                            enabled = !busy,
                            onClick = {
                                runInstall {
                                    note = "Reinstalling ${pkg.name}..."
                                    PackageManager.install(
                                        context = context,
                                        scriptDir = scriptDir,
                                        packageName = pkg.name,
                                        onProgress = { note = it },
                                        onDone = { _, message ->
                                            busy = false
                                            note = message
                                            refreshInstalled()
                                        },
                                    )
                                }
                            },
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Reinstall")
                        }
                    } else {
                        Button(
                            enabled = !busy,
                            onClick = {
                                runInstall {
                                    note = "Installing ${pkg.name}..."
                                    PackageManager.install(
                                        context = context,
                                        scriptDir = scriptDir,
                                        packageName = pkg.name,
                                        onProgress = { note = it },
                                        onDone = { _, message ->
                                            busy = false
                                            note = message
                                            refreshInstalled()
                                        },
                                    )
                                }
                            },
                        ) { Text("Install") }
                    }
                }
                if (expandedPackage == pkg.name) {
                    Text(
                        detailText ?: "Loading details...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(
                            start = 16.dp, end = 16.dp, bottom = 16.dp
                        ),
                    )
                }
            }
        }
        if (query.isNotBlank() && results.none { it.name.equals(query, true) }) {
            item {
                OutlinedButton(
                    enabled = !busy,
                    onClick = {
                        runInstall {
                            note = "Installing $query from PyPI..."
                            PackageManager.install(
                                context = context,
                                scriptDir = scriptDir,
                                packageName = query.trim(),
                                onProgress = { note = it },
                                onDone = { _, message ->
                                    busy = false
                                    note = message
                                    refreshInstalled()
                                },
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        if (isInstalled(query.trim())) {
                            "Reinstall \"$query\" from PyPI"
                        } else {
                            "Install \"$query\" from PyPI"
                        }
                    )
                }
            }
        }
        item {
            Text(
                "Install from GitHub",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        item {
            OutlinedTextField(
                value = githubUrl,
                onValueChange = { githubUrl = it },
                label = { Text("https://github.com/owner/repo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            OutlinedButton(
                enabled = !busy && githubUrl.isNotBlank(),
                onClick = {
                    runInstall {
                        note = "Downloading from GitHub..."
                        PackageManager.installFromGitHub(
                            scriptDir = scriptDir,
                            repoUrl = githubUrl,
                            onProgress = { note = it },
                            onDone = { _, message ->
                                busy = false
                                note = message
                                refreshInstalled()
                            },
                        )
                    }
                },
            ) { Text("Install from GitHub") }
        }
        item {
            Text(
                "Requirements",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
        item {
            OutlinedTextField(
                value = requirements,
                onValueChange = { requirements = it },
                label = { Text("One package per line") },
                textStyle = MaterialTheme.typography.bodyMedium
                    .copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 90.dp),
            )
        }
        item {
            OutlinedButton(
                enabled = !busy,
                onClick = { requirementsLauncher.launch(arrayOf("*/*")) },
            ) { Text("Upload requirements.txt / .md") }
        }
        item {
            OutlinedButton(
                enabled = !busy && requirements.isNotBlank(),
                onClick = {
                    runInstall {
                        note = "Installing requirements..."
                        PackageManager.installRequirements(
                            context = context,
                            scriptDir = scriptDir,
                            requirements = requirements.lines(),
                            onProgress = { note = it },
                            onDone = { _, message ->
                                busy = false
                                note = message
                                refreshInstalled()
                            },
                        )
                    }
                },
            ) { Text("Install requirements") }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
