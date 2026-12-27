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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.Fullscreen
import java.io.File
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Surface
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.mutableStateMapOf
import app.pockyvps.data.CodeHistory
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.AnimatedVisibility
import app.pockyvps.runtime.UpdateInfo
import app.pockyvps.runtime.UpdateChecker
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Path
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Dashboard
import app.pockyvps.runtime.StatsStore
import app.pockyvps.data.Backup
import androidx.compose.foundation.Canvas
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Slider
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Shapes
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import app.pockyvps.ui.accentScheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PockyRoot() }
    }
}

/** Spotlight tour targets, registered by the screens themselves. */
private object TourTargets {
    val rects = mutableStateMapOf<String, androidx.compose.ui.geometry.Rect>()
}

private fun Modifier.tourTarget(key: String): Modifier =
    this.onGloballyPositioned { coords ->
        val pos = coords.positionInRoot()
        TourTargets.rects[key] = androidx.compose.ui.geometry.Rect(
            pos.x, pos.y,
            pos.x + coords.size.width,
            pos.y + coords.size.height,
        )
    }

private enum class Screen { ONBOARDING, HOME, SETTINGS, ADD_SCRIPT, SCRIPT_DETAIL, LIBRARY }

@OptIn(ExperimentalMaterial3Api::class)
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
    var showLanguageSheet by remember { mutableStateOf(false) }
    var tourStep by remember {
        mutableStateOf(if (prefs.tourSeen) -1 else -1)
    }
    val tourTargets = remember {
        mutableStateMapOf<String, androidx.compose.ui.geometry.Rect>()
    }
    fun startTour() {
        screen = Screen.HOME
        tourStep = 0
    }
    val python = remember { PythonRuntime(context) }
    var availableUpdate by remember { mutableStateOf<UpdateInfo?>(null) }

    // Daily update check on app open: at most once every 24 hours,
    // in the background, never blocking the UI.
    LaunchedEffect(Unit) {
        val dayMillis = 24L * 60 * 60 * 1000
        if (System.currentTimeMillis() - prefs.lastUpdateCheckMillis
            >= dayMillis
        ) {
            prefs.lastUpdateCheckMillis = System.currentTimeMillis()
            UpdateChecker.check(BuildConfig.VERSION_NAME) { info ->
                if (info != null &&
                    info.latestVersion != prefs.dismissedUpdateVersion
                ) {
                    availableUpdate = info
                }
            }
        }
    }

    PockyTheme(themeMode, dynamicColor, accent) {
      // The bottom navigation and the New script button live outside
      // the animated content, so they stay fixed while only the page
      // slides underneath them.
      val mainScreen = screen == Screen.HOME ||
          screen == Screen.LIBRARY || screen == Screen.SETTINGS
      Box(Modifier.fillMaxSize()) {
      Scaffold(
        bottomBar = {
            if (mainScreen) {
                Box(
                    Modifier.onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        TourTargets.rects["nav"] =
                            androidx.compose.ui.geometry.Rect(
                                pos.x, pos.y,
                                pos.x + coords.size.width,
                                pos.y + coords.size.height,
                            )
                    }
                ) {
                PockyBottomNav(
                    selected = when (screen) {
                        Screen.LIBRARY -> "library"
                        Screen.SETTINGS -> "settings"
                        else -> "home"
                    },
                    onHome = { screen = Screen.HOME },
                    onLibrary = { screen = Screen.LIBRARY },
                    onSettings = { screen = Screen.SETTINGS },
                )
                }
            }
        },
        floatingActionButton = {
            if (screen == Screen.HOME) {
                androidx.compose.material3.ExtendedFloatingActionButton(
                    onClick = { showLanguageSheet = true },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.onGloballyPositioned { coords ->
                        val pos = coords.positionInRoot()
                        TourTargets.rects["fab"] =
                            androidx.compose.ui.geometry.Rect(
                                pos.x, pos.y,
                                pos.x + coords.size.width,
                                pos.y + coords.size.height,
                            )
                    },
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("New script")
                }
            }
        },
      ) { rootPadding ->
        AnimatedContent(
            modifier = Modifier.padding(rootPadding),
            targetState = screen,
            transitionSpec = {
                // Slide in the direction of travel: bottom-nav order is
                // Home (0), Library (1), Settings (2), so moving right
                // slides right-to-left and moving left slides back.
                fun order(screen: Screen) = when (screen) {
                    Screen.HOME -> 0
                    Screen.LIBRARY -> 1
                    Screen.SETTINGS -> 2
                    Screen.ADD_SCRIPT, Screen.SCRIPT_DETAIL -> 3
                    Screen.ONBOARDING -> -1
                }
                val forward = order(targetState) >= order(initialState)
                val enterFrom = if (forward) 1 else -1
                (slideInHorizontally(tween(350)) { enterFrom * it } +
                    fadeIn(tween(350)))
                    .togetherWith(
                        slideOutHorizontally(tween(350)) { -enterFrom * it } +
                            fadeOut(tween(350))
                    )
            },
            label = "screen",
        ) { currentScreen ->
        when (currentScreen) {
            Screen.ONBOARDING -> OnboardingScreen(
                dark = when (themeMode) {
                    ThemeMode.SYSTEM ->
                        androidx.compose.foundation.isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK, ThemeMode.AMOLED -> true
                },
                onFinish = {
                    prefs.onboardingDone = true
                    screen = Screen.HOME
                    if (!prefs.tourSeen) tourStep = 0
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
                        onReplayTour = { startTour() },
                        tourStep = tourStep,
                onHome = { screen = Screen.HOME },
                onLibrary = { screen = Screen.LIBRARY },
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
            Screen.LIBRARY -> LibraryScreen(
                onHome = { screen = Screen.HOME },
                onSettings = { screen = Screen.SETTINGS },
                onBack = { screen = Screen.HOME },
            )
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

      AnimatedVisibility(
        visible = availableUpdate != null,
        enter = slideInVertically(tween(400)) { it } + fadeIn(tween(400)),
        exit = slideOutVertically(tween(300)) { it } + fadeOut(tween(300)),
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = 16.dp, vertical = 96.dp),
      ) {
        val info = availableUpdate
        if (info != null) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            ) {
                Column(
                    Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Update available",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme
                            .onPrimaryContainer,
                    )
                    Text(
                        "PockyVPS ${info.latestVersion} is ready. " +
                            "You are on ${BuildConfig.VERSION_NAME}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme
                            .onPrimaryContainer,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                prefs.dismissedUpdateVersion =
                                    info.latestVersion
                                availableUpdate = null
                            },
                            modifier = Modifier.weight(1f),
                        ) { Text("Later") }
                        Button(
                            onClick = {
                                val url = info.apkUrl ?: info.releaseUrl
                                runCatching {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse(url),
                                        )
                                    )
                                }
                                availableUpdate = null
                            },
                            modifier = Modifier.weight(1f),
                        ) { Text("Update") }
                    }
                }
            }
        }
      }
      }

      if (tourStep >= 0) {
        // Each step lives on its own screen; the card sits away
        // from the highlighted control so it never covers it.
        data class TourStep(
            val screen: Screen,
            val target: String,
            val cardAtTop: Boolean,
            val title: String,
            val body: String,
        )
        val steps = listOf(
            TourStep(
                Screen.HOME, "fab", cardAtTop = true,
                "Add your first script",
                "This New script button is where it starts. " +
                    "Paste your code, import a file or zip, or " +
                    "pull a project from GitHub.",
            ),
            TourStep(
                Screen.LIBRARY, "library", cardAtTop = false,
                "The Library",
                "This page is empty because you have no scripts " +
                    "yet. Once you add one, you install its " +
                    "Python packages from here, and they stay " +
                    "separate for each script.",
            ),
            TourStep(
                Screen.SETTINGS, "settings-appearance",
                cardAtTop = false,
                "Make it yours",
                "Here you choose how the app looks: light, " +
                    "dark, or AMOLED, colors from your " +
                    "wallpaper, or one of the accent colors.",
            ),
            TourStep(
                Screen.SETTINGS, "settings-storage",
                cardAtTop = true,
                "Storage and backup",
                "Your scripts live inside the app, so this " +
                    "section matters. Set how much space logs " +
                    "may use, and export a backup file you can " +
                    "import again on any phone.",
            ),
            TourStep(
                Screen.HOME, "fab", cardAtTop = true,
                "Run it in the background",
                "Each script gets a toggle on Home. Turn it on " +
                    "and it keeps running. Open the script for " +
                    "its logs, packages, code, and stats.",
            ),
        )
        val step = steps[tourStep.coerceIn(0, steps.lastIndex)]
        LaunchedEffect(tourStep) {
            if (screen != step.screen) screen = step.screen
        }
        val rect = TourTargets.rects[step.target]
        // The overlay swallows every touch, so the navigation bar
        // and buttons underneath cannot be used during the tour.
        Box(
            Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember {
                        androidx.compose.foundation.interaction
                            .MutableInteractionSource()
                    },
                    indication = null,
                ) {}
        ) {
            androidx.compose.foundation.Canvas(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer(alpha = 0.99f)
            ) {
                drawRect(Color.Black.copy(alpha = 0.72f))
                if (rect != null) {
                    drawRoundRect(
                        color = Color.Transparent,
                        topLeft = androidx.compose.ui.geometry.Offset(
                            rect.left - 14f, rect.top - 14f
                        ),
                        size = androidx.compose.ui.geometry.Size(
                            rect.width + 28f, rect.height + 28f
                        ),
                        cornerRadius =
                            androidx.compose.ui.geometry.CornerRadius(
                                48f, 48f
                            ),
                        blendMode =
                            androidx.compose.ui.graphics.BlendMode.Clear,
                    )
                }
            }
            Card(
                Modifier
                    .align(
                        if (step.cardAtTop) Alignment.TopCenter
                        else Alignment.BottomCenter
                    )
                    .padding(
                        horizontal = 24.dp,
                        vertical = if (step.cardAtTop) 72.dp else 120.dp,
                    )
                    .fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            ) {
                Column(Modifier.padding(24.dp)) {
                    Text(
                        "Step ${tourStep + 1} of ${steps.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        step.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        step.body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = {
                            prefs.tourSeen = true
                            tourStep = -1
                            screen = Screen.HOME
                        }) { Text("Skip tour") }
                        Spacer(Modifier.weight(1f))
                        if (tourStep > 0) {
                            TextButton(onClick = { tourStep -= 1 }) {
                                Text("Back")
                            }
                            Spacer(Modifier.width(8.dp))
                        }
                        Button(onClick = {
                            if (tourStep >= steps.lastIndex) {
                                prefs.tourSeen = true
                                tourStep = -1
                                screen = Screen.HOME
                            } else {
                                tourStep += 1
                            }
                        }) {
                            Text(
                                if (tourStep >= steps.lastIndex) {
                                    "Done"
                                } else {
                                    "Next"
                                }
                            )
                        }
                    }
                }
            }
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
                        screen = Screen.ADD_SCRIPT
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
                            Text(
                                "Python",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                if (python.isInstalled()) {
                                    "Python " + python.version()
                                } else {
                                    "Runtime not bundled in this build yet"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme
                                    .onSurfaceVariant,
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
    // Full tonal-spot schemes generated from each accent seed color
    // (see ui/AccentSchemes.kt), so backgrounds, containers and
    // surfaces harmonize with the accent like dynamic color does.
    var scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        else -> accentScheme(accent, dark)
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
    MaterialTheme(
        colorScheme = animated,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(20.dp),
            large = RoundedCornerShape(28.dp),
            extraLarge = RoundedCornerShape(36.dp),
        ),
        content = content,
    )
}

// ---------------------------------------------------------------- onboarding

private data class WelcomePage(val title: String, val body: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OnboardingScreen(dark: Boolean, onFinish: () -> Unit) {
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
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                val forward = targetState > initialState
                (slideInHorizontally { width -> if (forward) width else -width } + fadeIn()) togetherWith
                    (slideOutHorizontally { width -> if (forward) -width else width } + fadeOut())
            },
            label = "welcome-pages",
        ) { currentPage ->
        if (currentPage == pages.size) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Spacer(Modifier.height(12.dp))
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
                Spacer(Modifier.height(24.dp))
            }
        } else {
            // Avatar placement follows the design: page 1 cropped
            // at the top, page 2 low on the right, page 3 centered
            // at the top. White faces on dark, black on light.
            val avatar = when (currentPage) {
                0 -> if (dark) R.drawable.avatar_happy_dark
                    else R.drawable.avatar_happy_light
                1 -> if (dark) R.drawable.avatar_annoyed_dark
                    else R.drawable.avatar_annoyed_light
                else -> if (dark) R.drawable.avatar_calm_dark
                    else R.drawable.avatar_calm_light
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (currentPage) {
                    0 -> Image(
                        painter = painterResource(avatar),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-90).dp)
                            .size(460.dp)
                            .graphicsLayer(rotationZ = -18f, alpha = if (dark) 0.68f else 1f),
                    )
                    1 -> Image(
                        painter = painterResource(avatar),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = 190.dp)
                            .size(460.dp)
                            .graphicsLayer(rotationZ = -18f, scaleX = -1f, alpha = if (dark) 0.68f else 1f),
                    )
                    else -> Image(
                        painter = painterResource(avatar),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-30).dp)
                            .size(420.dp)
                            .graphicsLayer(alpha = if (dark) 0.68f else 1f),
                    )
                }
                Column(
                    Modifier
                        .align(
                            if (currentPage == 1) Alignment.TopStart
                            else Alignment.CenterStart
                        )
                        .padding(horizontal = 32.dp)
                        .padding(top = if (currentPage == 1) 56.dp else 190.dp),
                ) {
                    Text(
                        pages[currentPage].title,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        pages[currentPage].body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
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
private fun PockyBottomNav(
    selected: String,
    onHome: () -> Unit,
    onLibrary: () -> Unit,
    onSettings: () -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = selected == "home",
            onClick = onHome,
            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
            label = { Text("Home") },
        )
        NavigationBarItem(
            selected = selected == "library",
            onClick = onLibrary,
            icon = { Icon(Icons.Filled.LibraryBooks, contentDescription = null) },
            label = { Text("Library") },
        )
        NavigationBarItem(
            selected = selected == "settings",
            onClick = onSettings,
            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
            label = { Text("Settings") },
        )
    }
}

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
    val runningCount = ScriptManager.runningCount()

    Scaffold { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Spacer(Modifier.height(16.dp)) }
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "PockyVPS",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                MaterialTheme.colorScheme.secondaryContainer
                            )
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (python.isInstalled()) "Runtime ready"
                            else "Runtime unavailable",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
            item { SummaryCard(runningCount, scripts.size) }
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

}

@Composable
private fun SummaryCard(runningCount: Int, totalCount: Int) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(
            Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                if (runningCount == 1) "1 script running"
                else "$runningCount scripts running",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                when {
                    totalCount == 0 ->
                        "Add your first script and it runs here, in the background."
                    runningCount == 0 ->
                        "$totalCount script(s) ready. Toggle one on to start it."
                    else ->
                        "Your pocket VPS is working in the background."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun RuntimeStatusCard(installed: Boolean, version: String?) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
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
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = if (installed) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
            )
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
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_python),
                    contentDescription = null,
                    modifier = Modifier.size(34.dp),
                )
            }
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


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FullscreenCodeEditor(
    fileName: String,
    code: String,
    onCodeChange: (String) -> Unit,
    onClose: () -> Unit,
    onDone: (() -> Unit)? = null,
) {
    var search by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    val matchCount = remember(code, search) {
        if (search.isBlank()) 0
        else code.lowercase().split(search.lowercase()).size - 1
    }
    val matchLines = remember(code, search) {
        if (search.isBlank()) emptyList()
        else {
            val result = mutableListOf<Int>()
            var line = 0
            var scanned = 0
            var index = code.indexOf(search, ignoreCase = true)
            while (index >= 0 && result.size < 500) {
                while (scanned < index) {
                    if (code[scanned] == '\n') line++
                    scanned++
                }
                result.add(line)
                index = code.indexOf(search, index + search.length, ignoreCase = true)
            }
            result
        }
    }
    var matchIndex by remember(search) { mutableIntStateOf(-1) }
    val editorScroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val density = androidx.compose.ui.platform.LocalDensity.current
    fun moveMatch(step: Int) {
        if (matchLines.isEmpty()) return
        matchIndex = if (matchIndex < 0) {
            if (step > 0) 0 else matchLines.lastIndex
        } else {
            (matchIndex + step).mod(matchLines.size)
        }
        val targetLine = matchLines[matchIndex]
        scope.launch {
            val targetPx = with(density) { (targetLine * 24).dp.roundToPx() }
            editorScroll.animateScrollTo(targetPx)
        }
    }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onClose,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier.fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp, bottom = 56.dp)
                    .navigationBarsPadding()
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            fileName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "${code.count { it == '\n' } + 1} lines",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { showSearch = !showSearch }) {
                        Icon(Icons.Filled.Search, contentDescription = "Search in code")
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }
                if (showSearch) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        label = { Text("Search in code") },
                        trailingIcon = {
                            if (search.isNotBlank()) {
                                Text(
                                    "$matchCount found",
                                    modifier = Modifier.padding(end = 12.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Box(Modifier.weight(1f)) {
                    CodeEditorCard(
                        fileName, code,
                        onCodeChange = onCodeChange,
                        searchQuery = search,
                        scrollState = editorScroll,
                        selectedMatch = matchIndex,
                    )
                    if (search.isNotBlank() && matchLines.isNotEmpty()) {
                        Column(
                            Modifier.align(Alignment.BottomEnd).padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SmallFloatingActionButton(onClick = { moveMatch(-1) }) {
                                Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Previous match")
                            }
                            SmallFloatingActionButton(onClick = { moveMatch(1) }) {
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Next match")
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = { onDone?.invoke(); onClose() }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Done")
                }
            }
        }
    }
}


@Composable
private fun CodeViewer(
    fileName: String,
    code: String,
    highlightLine: Int? = null,
    modifier: Modifier = Modifier,
) {
    val lines = remember(code) { code.split("\n") }
    var ready by remember(code) { mutableStateOf(lines.size < 500) }
    var showLoader by remember(code) { mutableStateOf(false) }
    LaunchedEffect(code) {
        if (!ready) {
            kotlinx.coroutines.delay(300)
            if (!ready) showLoader = true
            kotlinx.coroutines.delay(50)
            ready = true
            showLoader = false
        }
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                fileName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(12.dp))
            Box(Modifier.weight(1f)) {
                if (!ready) {
                    if (showLoader) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            PockyLoader()
                        }
                    }
                } else {
                    val listState = rememberLazyListState()
                    LaunchedEffect(highlightLine) {
                        if (highlightLine != null && highlightLine in 1..lines.size) {
                            listState.scrollToItem((highlightLine - 3).coerceAtLeast(0))
                        }
                    }
                    androidx.compose.foundation.text.selection.SelectionContainer {
                        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                            items(lines.size) { index ->
                                Row(
                                    Modifier.fillMaxWidth().then(
                                        if (highlightLine == index + 1) {
                                            Modifier.background(
                                                MaterialTheme.colorScheme.errorContainer
                                            )
                                        } else Modifier
                                    )
                                ) {
                                    Text(
                                        "${index + 1}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            lineHeight = 24.sp,
                                        ),
                                        color = if (highlightLine == index + 1) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                                        modifier = Modifier.width(44.dp).padding(end = 12.dp),
                                    )
                                    Text(
                                        lines[index].ifEmpty { " " },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            lineHeight = 24.sp,
                                        ),
                                        softWrap = false,
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    )
                                }
                            }
                        }
                    }
                }
            }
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
    onReplayTour: () -> Unit = {},
    tourStep: Int = -1,
    onHome: () -> Unit,
    onLibrary: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var notificationMode by remember { mutableStateOf(prefs.notificationMode) }
    val python = remember { PythonRuntime(context) }
    val settingsScroll = rememberScrollState()
    LaunchedEffect(tourStep) {
        when (tourStep) {
            2 -> settingsScroll.animateScrollTo(0)
            3 -> settingsScroll.animateScrollTo(
                settingsScroll.maxValue / 2
            )
        }
    }
    BackHandler { onBack() }

    Scaffold { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(settingsScroll),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Settings",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
            SettingsSection("Appearance", tourKey = "settings-appearance") {
                Text("Theme", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        ThemeMode.SYSTEM to "System",
                        ThemeMode.LIGHT to "Light",
                        ThemeMode.DARK to "Dark",
                        ThemeMode.AMOLED to "AMOLED",
                    ).forEach { (mode, label) ->
                        Column(
                            Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(76.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        when (mode) {
                                            ThemeMode.LIGHT -> Color(0xFFF4F6F4)
                                            ThemeMode.DARK -> Color(0xFF202624)
                                            ThemeMode.AMOLED -> Color.Black
                                            ThemeMode.SYSTEM -> Color(0xFFDDE5E0)
                                        }
                                    )
                                    .border(
                                        BorderStroke(
                                            if (themeMode == mode) 3.dp else 1.dp,
                                            if (themeMode == mode) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            },
                                        ),
                                        RoundedCornerShape(18.dp),
                                    )
                                    .clickable { onThemeMode(mode) }
                                    .padding(10.dp),
                            ) {
                                Column(
                                    Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Box(
                                        Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(
                                                MaterialTheme.colorScheme.primary
                                            )
                                    )
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(12.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                MaterialTheme.colorScheme.primary
                                            )
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (themeMode == mode) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                },
                            )
                        }
                    }
                }
                Text("Accent color", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        Triple("blue", "Ocean", Color(0xFF2196F3)),
                        Triple("green", "Meadow", Color(0xFF8BC34A)),
                        Triple("purple", "Violet", Color(0xFF512DA8)),
                        Triple("orange", "Ember", Color(0xFFEF6C00)),
                    ).forEach { (name, label, color) ->
                        AccentBlob(
                            label = label,
                            color = color,
                            selected = !dynamicColor && accent == name,
                            modifier = Modifier.weight(1f),
                        ) {
                            onDynamicColor(false)
                            onAccent(name)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AccentBlob(
                        label = "Glacier",
                        color = Color(0xFFBCEBF0),
                        selected = !dynamicColor && accent == "teal",
                        modifier = Modifier.weight(1f),
                    ) {
                        onDynamicColor(false)
                        onAccent("teal")
                    }
                    AccentBlob(
                        label = "From wallpaper",
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        selected = dynamicColor,
                        modifier = Modifier.weight(1f),
                        icon = true,
                    ) {
                        onDynamicColor(true)
                    }
                    Spacer(Modifier.weight(2f))
                }
            }

            SettingsSection("Notifications") {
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

            // Reserved sections for phase 2 settings (log retention,
            // storage, backup, restart policy) and phase 3 experimental
            // settings (auto-start on boot). They get real controls in
            // those phases; nothing here is a placeholder toggle.
            SettingsSection("Scripts and runtime") {
                var statsEnabled by remember {
                    mutableStateOf(prefs.statsEnabled)
                }
                var statsInterval by remember {
                    mutableStateOf(prefs.statsIntervalSeconds)
                }
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Collect script stats",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            "Sample CPU and memory while scripts run, " +
                                "for the Stats tab.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = statsEnabled,
                        onCheckedChange = {
                            statsEnabled = it
                            prefs.statsEnabled = it
                        },
                    )
                }
                if (statsEnabled) {
                    Text(
                        "Sample interval",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 15, 30).forEach { seconds ->
                            if (statsInterval == seconds) {
                                Button(onClick = {}) {
                                    Text("${seconds}s")
                                }
                            } else {
                                OutlinedButton(onClick = {
                                    statsInterval = seconds
                                    prefs.statsIntervalSeconds = seconds
                                }) { Text("${seconds}s") }
                            }
                        }
                    }
                }
                Text(
                    if (python.isInstalled()) {
                        "Bundled runtime: CPython ${python.version()}, " +
                            "one process per script."
                    } else {
                        "Python runtime not bundled in this build."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SettingsSection("Storage and backup", tourKey = "settings-storage") {
                var logLimit by remember {
                    mutableStateOf(prefs.logLimitMb.toFloat())
                }
                var savedLimit by remember {
                    mutableStateOf(prefs.logLimitMb)
                }
                Text(
                    "Log storage limit",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    "When a script log grows past this size, the " +
                        "oldest lines are removed automatically.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Slider(
                        value = logLimit,
                        onValueChange = { logLimit = it },
                        valueRange = 1f..100f,
                        steps = 98,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "${logLimit.toInt()} MB",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            logLimit = 20f
                            prefs.logLimitMb = 20
                            savedLimit = 20
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text("Reset") }
                    Button(
                        onClick = {
                            prefs.logLimitMb = logLimit.toInt()
                            savedLimit = logLimit.toInt()
                        },
                        enabled = logLimit.toInt() != savedLimit,
                        modifier = Modifier.weight(1f),
                    ) { Text("Save") }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Backup",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    "Export every script (code, data and environment " +
                        "values) into one zip, or restore from a backup. " +
                        "Installed packages are not included; they " +
                        "reinstall from the Library. Keep the backup " +
                        "private, it contains your tokens.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                var backupNote by remember { mutableStateOf<String?>(null) }
                val exportLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("application/zip")
                ) { uri ->
                    if (uri != null) {
                        backupNote = runCatching {
                            context.contentResolver.openOutputStream(uri)
                                ?.use { Backup.export(context, it) }
                                ?: error("Could not open file")
                            "Backup exported."
                        }.getOrElse { "Export failed: ${it.message}" }
                    }
                }
                val importLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        backupNote = runCatching {
                            val count = context.contentResolver
                                .openInputStream(uri)
                                ?.use { Backup.import(context, it) }
                                ?: error("Could not open file")
                            "Restored $count script(s). " +
                                "They are on the Home tab."
                        }.getOrElse { "Import failed: ${it.message}" }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            exportLauncher.launch("pockyvps-backup.zip")
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text("Export backup") }
                    OutlinedButton(
                        onClick = {
                            importLauncher.launch(arrayOf("application/zip"))
                        },
                        modifier = Modifier.weight(1f),
                    ) { Text("Import backup") }
                }
                if (backupNote != null) {
                    Text(
                        backupNote!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            SettingsSection("Permissions") {
                PermissionCards()
            }

            SettingsSection("About") {
                Text(
                    "PockyVPS 1.5.2",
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
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onReplayTour) {
                    Text("Replay feature tour")
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = {
                    runCatching {
                        context.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(
                                    "https://github.com/" +
                                        "arifinsiddiqzisan/PockyVPS"
                                ),
                            )
                        )
                    }
                }) {
                    Text("View on GitHub")
                }
                var updateNote by remember { mutableStateOf<String?>(null) }
                var updateInfo by remember {
                    mutableStateOf<UpdateInfo?>(null)
                }
                var checkingUpdate by remember { mutableStateOf(false) }
                OutlinedButton(
                    enabled = !checkingUpdate,
                    onClick = {
                        checkingUpdate = true
                        updateNote = null
                        UpdateChecker.checkDetailed(
                            BuildConfig.VERSION_NAME
                        ) { result ->
                            checkingUpdate = false
                            when (result) {
                                is app.pockyvps.runtime
                                    .UpdateResult.Available -> {
                                    updateInfo = result.info
                                    updateNote =
                                        "Version " +
                                            "${result.info.latestVersion} " +
                                            "is available."
                                }
                                app.pockyvps.runtime
                                    .UpdateResult.UpToDate -> {
                                    updateInfo = null
                                    updateNote =
                                        "You are on the latest version."
                                }
                                app.pockyvps.runtime
                                    .UpdateResult.Failed -> {
                                    updateInfo = null
                                    updateNote =
                                        "Could not check for updates. " +
                                            "Check your connection " +
                                            "and try again."
                                }
                            }
                        }
                    },
                ) {
                    if (checkingUpdate) {
                        PockyLoader(Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Checking")
                    } else {
                        Text("Check for updates")
                    }
                }
                if (updateNote != null) {
                    Text(
                        updateNote!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (updateInfo != null) {
                    Button(onClick = {
                        val url = updateInfo!!.apkUrl
                            ?: updateInfo!!.releaseUrl
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            )
                        }
                    }) {
                        Text(
                            "Download " + updateInfo!!.latestVersion
                        )
                    }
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
private fun SettingsSection(
    title: String,
    tourKey: String? = null,
    content: @Composable () -> Unit,
) {
    Card(
        Modifier.fillMaxWidth().then(if (tourKey != null) Modifier.tourTarget(tourKey) else Modifier),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
private fun AccentBlob(
    label: String,
    color: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    icon: Boolean = false,
    onClick: () -> Unit,
) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(color)
                .border(
                    BorderStroke(
                        if (selected) 3.dp else 1.dp,
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    RoundedCornerShape(20.dp),
                )
                .clickable { onClick() },
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                )
            } else if (icon) {
                Icon(
                    Icons.Filled.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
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


/** Code editor card with file header, line-number gutter and
 *  sideways scrolling for long lines. Shared by the new-script page
 *  and the script Code tab so both look and behave the same. */
@Composable
private fun CodeEditorCard(
    fileName: String,
    code: String,
    onCodeChange: (String) -> Unit,
    highlightLine: Int? = null,
    readOnly: Boolean = false,
    maxHeight: androidx.compose.ui.unit.Dp? = null,
    onFullscreen: (() -> Unit)? = null,
    searchQuery: String = "",
    scrollState: androidx.compose.foundation.ScrollState? = null,
    selectedMatch: Int = -1,
) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Filled.Description,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    fileName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                if (onFullscreen != null) {
                    IconButton(onClick = onFullscreen) {
                        Icon(
                            Icons.Filled.Fullscreen,
                            contentDescription = "Full screen editor",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            val codeStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = FontFamily.Monospace,
                lineHeight = 24.sp,
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(
                        min = 240.dp,
                        max = maxHeight ?: androidx.compose.ui.unit.Dp.Infinity,
                    )
                    .verticalScroll(scrollState ?: rememberScrollState())
                    .padding(bottom = 16.dp),
            ) {
                Column(
                    Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(start = 12.dp, end = 10.dp, top = 16.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    val lineCount = code.count { it == '\n' } + 1
                    Text(
                        remember(lineCount) {
                            (1..lineCount).joinToString("\n")
                        },
                        style = codeStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End,
                    )
                }
                if (readOnly) {
                    // Plain text: no cursor, no keyboard, ever.
                    Text(
                        code,
                        style = codeStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState())
                            .padding(start = 14.dp, end = 16.dp, top = 16.dp),
                    )
                } else BasicTextField(
                    value = code,
                    onValueChange = onCodeChange,
                    visualTransformation = if (searchQuery.isBlank()) {
                        androidx.compose.ui.text.input
                            .VisualTransformation.None
                    } else {
                        val matchBackground = MaterialTheme.colorScheme.primaryContainer
                        val matchForeground = MaterialTheme.colorScheme.onPrimaryContainer
                        val selectedBackground = MaterialTheme.colorScheme.primary
                        val selectedForeground = MaterialTheme.colorScheme.onPrimary
                        androidx.compose.ui.text.input.VisualTransformation { text ->
                            val builder = androidx.compose.ui.text
                                .AnnotatedString.Builder(text.text)
                            var index = text.text.indexOf(
                                searchQuery, ignoreCase = true
                            )
                            var occurrence = 0
                            while (index >= 0) {
                                val isSelected = occurrence == selectedMatch
                                builder.addStyle(
                                    androidx.compose.ui.text.SpanStyle(
                                        background = if (isSelected) {
                                            selectedBackground
                                        } else {
                                            matchBackground
                                        },
                                        color = if (isSelected) {
                                            selectedForeground
                                        } else {
                                            matchForeground
                                        },
                                    ),
                                    index, index + searchQuery.length,
                                )
                                occurrence++
                                index = text.text.indexOf(
                                    searchQuery,
                                    index + searchQuery.length,
                                    ignoreCase = true,
                                )
                            }
                            androidx.compose.ui.text.input
                                .TransformedText(
                                    builder.toAnnotatedString(),
                                    androidx.compose.ui.text.input
                                        .OffsetMapping.Identity,
                                )
                        }
                    },
                    textStyle = codeStyle.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 16.dp, top = 16.dp),
                )
            }
        }
    }
}

/** Delete button that must be held: the fill sweeps across while
 *  pressed and only a full hold confirms, so a stray tap can never
 *  delete a script. */
@Composable
private fun HoldToDeleteButton(onConfirmed: () -> Unit) {
    var holding by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(holding) {
        if (holding) {
            progress.animateTo(1f, tween(1500))
            if (progress.value >= 1f) onConfirmed()
        } else {
            progress.animateTo(0f, tween(200))
        }
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.errorContainer)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        holding = true
                        tryAwaitRelease()
                        holding = false
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.value)
                .align(Alignment.CenterStart)
                .background(MaterialTheme.colorScheme.error),
        )
        Text(
            if (holding) "Keep holding..." else "Hold to delete",
            color = if (progress.value > 0.5f) {
                MaterialTheme.colorScheme.onError
            } else {
                MaterialTheme.colorScheme.onErrorContainer
            },
            fontWeight = FontWeight.SemiBold,
        )
    }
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
    var showFullscreenEditor by remember { mutableStateOf(false) }
    val envKeys = remember { mutableStateListOf<String>() }
    val envValues = remember { mutableStateListOf<String>() }
    var error by remember { mutableStateOf<String?>(null) }
    var extraFiles by remember { mutableStateOf<Map<String, ByteArray>>(emptyMap()) }
    var importRequirements by remember { mutableStateOf<List<String>>(emptyList()) }
    var githubRepo by remember { mutableStateOf("") }
    var importNote by remember { mutableStateOf<String?>(null) }
    var importing by remember { mutableStateOf(false) }
    var entryName by remember { mutableStateOf("main.py") }
    BackHandler { onBack() }

    fun applyImport(project: app.pockyvps.runtime.ImportedProject) {
        if (name.isBlank()) name = project.suggestedName
        code = project.entryCode
        entryName = project.entryName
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
        val item = store.create(name.trim(), finalCode, env, extraFiles, entryName)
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

    Scaffold { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Spacer(Modifier.width(16.dp))
                Text(
                    "New Python script",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Script name") },
                placeholder = { Text("Enter script name") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TEMPLATES.forEach { (label, template) ->
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                MaterialTheme.colorScheme.secondaryContainer
                            )
                            .clickable { code = template }
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (label.contains("Env")) {
                                Icons.Filled.Description
                            } else {
                                Icons.Filled.Code
                            },
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme
                                .onSecondaryContainer,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme
                                .onSecondaryContainer,
                        )
                    }
                }
            }
            Text(
                "Import",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Row(
                Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .clickable { fileLauncher.launch(arrayOf("*/*")) }
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Filled.Folder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "Python file or zip",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = githubRepo,
                    onValueChange = { githubRepo = it },
                    placeholder = { Text("GitHub repo URL") },
                    leadingIcon = {
                        Icon(Icons.Filled.Link, contentDescription = null)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    enabled = githubRepo.isNotBlank() && !importing,
                    onClick = {
                        importing = true
                        importNote = "Downloading repository..."
                        ProjectImporter.fromGitHub(githubRepo) { project, failure ->
                            importing = false
                            if (project != null) {
                                applyImport(project)
                            } else {
                                error = failure
                            }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(56.dp),
                ) {
                    if (importing) {
                        PockyLoader(Modifier.size(22.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Importing")
                    } else {
                        Text("Import")
                    }
                }
            }
            if (importNote != null) {
                Text(
                    importNote!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (showFullscreenEditor) {
                FullscreenCodeEditor(
                    entryName, code,
                    onCodeChange = { code = it },
                    onClose = { showFullscreenEditor = false },
                )
            }
            if (code.length > 20000) {
                Box(Modifier.height(340.dp)) {
                    CodeViewer(entryName, code, modifier = Modifier.fillMaxSize())
                    IconButton(
                        onClick = { showFullscreenEditor = true },
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                    ) {
                        Icon(
                            Icons.Filled.Fullscreen,
                            contentDescription = "Full screen editor",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            } else {
                CodeEditorCard(
                    entryName, code,
                    onCodeChange = { code = it },
                    maxHeight = 340.dp,
                    onFullscreen = { showFullscreenEditor = true },
                )
            }

            Text(
                "Environment variables",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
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
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = envValues[index],
                        onValueChange = { envValues[index] = it },
                        label = { Text("Value") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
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
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        envKeys.add("")
                        envValues.add("")
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                ) {
                    Icon(Icons.Filled.AddCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add variable")
                }
                OutlinedButton(
                    onClick = {
                        detectEnvNames(code).forEach { key ->
                            if (key !in envKeys) {
                                envKeys.add(key)
                                envValues.add("")
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Detect from code")
                }
            }

            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { create(run = false) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(60.dp),
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Create")
                }
                Button(
                    onClick = { create(run = true) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Create and run")
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

// ------------------------------------------------------------ script detail

private enum class DetailTab { OVERVIEW, LOGS, PACKAGES, CODE, FILES, STATS }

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
    var savedCode by remember {
        mutableStateOf(script?.let { store.readCode(it) } ?: "")
    }
    var tab by remember { mutableStateOf(DetailTab.OVERVIEW) }
    BackHandler(enabled = tab != DetailTab.OVERVIEW) {
        tab = DetailTab.OVERVIEW
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    // Where the user tried to go with unsaved code changes: another
    // tab, or back out of the script page (null tab means back).
    var pendingLeave by remember { mutableStateOf<DetailTab?>(null) }
    var needsRestart by remember { mutableStateOf(false) }
    var highlightLine by remember { mutableStateOf<Int?>(null) }
    var showHistory by remember { mutableStateOf(false) }
    var showCodeEditor by remember { mutableStateOf(false) }
    var showUnsavedDialog by remember { mutableStateOf(false) }
    val current = script
    val codeDirty = code != savedCode

    fun saveCode() {
        val item = current ?: return
        // Archive the previous version so it can be restored later.
        CodeHistory.archive(store.scriptDir(item), savedCode)
        val merged = item.environment.toMutableMap()
        detectEnvNames(code).forEach { key ->
            if (key !in merged) merged[key] = ""
        }
        store.update(item.copy(environment = merged), code)
        script = store.get(item.id)
        savedCode = code
        highlightLine = null
        if (ScriptManager.isRunning(item.id)) {
            needsRestart = true
        }
    }

    fun requestLeave(target: DetailTab?) {
        if (tab == DetailTab.CODE && codeDirty) {
            pendingLeave = target
            showUnsavedDialog = true
        } else if (target == null && tab != DetailTab.OVERVIEW) {
            tab = DetailTab.OVERVIEW
        } else if (target == null) {
            onBack()
        } else {
            tab = target
        }
    }

    BackHandler { requestLeave(null) }

    if (showUnsavedDialog && current != null) {
        AlertDialog(
            onDismissRequest = { showUnsavedDialog = false },
            title = { Text("Unsaved changes") },
            text = {
                Text(
                    "You changed the code but did not save it. " +
                        "Save your changes, or discard them?"
                )
            },
            confirmButton = {
                Button(onClick = {
                    saveCode()
                    showUnsavedDialog = false
                    val target = pendingLeave
                    if (target == null) onBack() else tab = target
                }) { Text("Save changes") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        code = savedCode
                        showUnsavedDialog = false
                        val target = pendingLeave
                        if (target == null) onBack() else tab = target
                    }) { Text("Discard") }
                    TextButton(onClick = {
                        showUnsavedDialog = false
                    }) { Text("Stay") }
                }
            },
        )
    }

    if (showHistory && current != null) {
        val versions = CodeHistory.list(store.scriptDir(current))
        var preview by remember {
            mutableStateOf<CodeHistory.Version?>(null)
        }
        var fullPreview by remember {
            mutableStateOf<CodeHistory.Version?>(null)
        }
        ModalBottomSheet(onDismissRequest = { showHistory = false }) {
            Column(
                Modifier
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    "Code history",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(16.dp))

                @Composable
                fun TimelineRow(
                    dot: @Composable () -> Unit,
                    content: @Composable () -> Unit,
                ) {
                    Row(Modifier.fillMaxWidth()) {
                        Column(
                            Modifier.width(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            dot()
                            Box(
                                Modifier
                                    .width(2.dp)
                                    .height(44.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary
                                            .copy(alpha = 0.5f)
                                    )
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) { content() }
                    }
                }

                if (codeDirty) {
                    TimelineRow(
                        dot = {
                            Box(
                                Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        MaterialTheme.colorScheme
                                            .surfaceVariant
                                    )
                            )
                        },
                    ) {
                        Text(
                            "Unsaved changes",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant,
                        )
                        Text(
                            "Not saved yet",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant,
                        )
                    }
                }

                TimelineRow(
                    dot = {
                        Box(
                            Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Current",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            CodeHistory.idOf(savedCode),
                            style = MaterialTheme.typography.labelMedium
                                .copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    MaterialTheme.colorScheme
                                        .primaryContainer
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        "The code saved now",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (versions.isEmpty()) {
                    Text(
                        "No earlier versions yet. Every save keeps " +
                            "the previous code here.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 40.dp),
                    )
                }

                versions.forEach { version ->
                    val versionCode = CodeHistory.read(version)
                    val label = SimpleDateFormat(
                        "dd MMM, HH:mm", Locale.getDefault()
                    ).format(Date(version.timestampMillis))
                    TimelineRow(
                        dot = {
                            Box(
                                Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(
                                        MaterialTheme.colorScheme.primary
                                            .copy(alpha = 0.7f)
                                    )
                            )
                        },
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment =
                                        Alignment.CenterVertically,
                                ) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography
                                            .titleSmall,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        CodeHistory.idOf(versionCode),
                                        style = MaterialTheme.typography
                                            .labelMedium.copy(
                                                fontFamily =
                                                    FontFamily.Monospace
                                            ),
                                        color = MaterialTheme.colorScheme
                                            .onSurfaceVariant,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                MaterialTheme.colorScheme
                                                    .surfaceContainerHigh
                                            )
                                            .padding(
                                                horizontal = 8.dp,
                                                vertical = 2.dp,
                                            ),
                                    )
                                }
                                Text(
                                    versionCode.lines()
                                        .firstOrNull { it.isNotBlank() }
                                        ?.trim()?.take(48) ?: "",
                                    style = MaterialTheme.typography
                                        .bodySmall.copy(
                                            fontFamily = FontFamily.Monospace
                                        ),
                                    color = MaterialTheme.colorScheme
                                        .onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                            TextButton(onClick = {
                                preview = if (preview == version) {
                                    null
                                } else {
                                    version
                                }
                            }) { Text("View") }
                            Button(onClick = {
                                code = versionCode
                                saveCode()
                                showHistory = false
                            }) { Text("Restore") }
                        }
                        if (preview == version) {
                            Spacer(Modifier.height(8.dp))
                            Card(
                                onClick = { fullPreview = version },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme
                                        .colorScheme.surfaceContainerLow,
                                ),
                            ) {
                                Text(
                                    versionCode.lines().take(20)
                                        .joinToString("\n"),
                                    style = MaterialTheme.typography
                                        .bodySmall.copy(
                                            fontFamily = FontFamily.Monospace
                                        ),
                                    color = MaterialTheme.colorScheme
                                        .onSurfaceVariant,
                                    modifier = Modifier.padding(14.dp),
                                )
                                Text(
                                    "${versionCode.lines().size} lines. " +
                                        "Tap to view the full code.",
                                    style = MaterialTheme.typography
                                        .labelMedium,
                                    color = MaterialTheme.colorScheme
                                        .primary,
                                    modifier = Modifier.padding(
                                        start = 14.dp, bottom = 12.dp
                                    ),
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))
            }
        }
        fullPreview?.let { version ->
            val versionCode = CodeHistory.read(version)
            val label = SimpleDateFormat(
                "dd MMM, HH:mm", Locale.getDefault()
            ).format(Date(version.timestampMillis))
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { fullPreview = null },
                properties = androidx.compose.ui.window.DialogProperties(
                    usePlatformDefaultWidth = false,
                ),
            ) {
                Surface(
                    Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                            .padding(top = 20.dp, bottom = 56.dp)
                            .navigationBarsPadding()
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Version " +
                                        CodeHistory.idOf(versionCode),
                                    style = MaterialTheme.typography
                                        .titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    "$label, " +
                                        "${versionCode.lines().size} lines",
                                    color = MaterialTheme.colorScheme
                                        .onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = { fullPreview = null }
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "Close",
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Box(Modifier.weight(1f)) {
                            CodeEditorCard(
                                current.entryFile, versionCode,
                                onCodeChange = {},
                                readOnly = true,
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                code = versionCode
                                saveCode()
                                fullPreview = null
                                showHistory = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Restore this version") }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && current != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete " + current.name + "?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        "This removes the script, its code, packages, " +
                            "environment values and logs from this phone. " +
                            "This cannot be undone."
                    )
                    HoldToDeleteButton {
                        ScriptManager.stop(context, current.id)
                        store.delete(current)
                        showDeleteConfirm = false
                        onDeleted()
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    Scaffold(
        floatingActionButton = {
            AnimatedVisibility(
                visible = tab == DetailTab.CODE && codeDirty,
                enter = slideInVertically(tween(300)) { it } +
                    fadeIn(tween(300)),
                exit = slideOutVertically(tween(250)) { it } +
                    fadeOut(tween(250)),
            ) {
                androidx.compose.material3.FloatingActionButton(
                    onClick = {
                        saveCode()
                        savedNote = "Saved."
                    },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Save code")
                }
            }
        },
        bottomBar = {
            if (current != null) {
                DetailTabBar(tab) { requestLeave(it) }
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(current?.name ?: "Script", fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    IconButton(onClick = { requestLeave(null) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (current != null) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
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
                    if (needsRestart && running) {
                        Button(onClick = {
                            ScriptManager.stop(context, current.id)
                            ScriptManager.start(context, current)
                            needsRestart = false
                        }) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Restart")
                        }
                    } else {
                        Switch(
                            checked = running,
                            onCheckedChange = { on ->
                                if (on) {
                                    ScriptManager.start(context, current)
                                } else {
                                    ScriptManager.stop(context, current.id)
                                    needsRestart = false
                                }
                            },
                        )
                    }
                }
            }

            when (tab) {
                DetailTab.OVERVIEW -> OverviewTab(
                    script = current,
                    onOpenLogs = { tab = DetailTab.LOGS },
                    onOpenPackages = { tab = DetailTab.PACKAGES },
                )
                DetailTab.LOGS -> LogsTab(
                    script = current,
                    onErrorLine = { line ->
                        highlightLine = line
                        tab = DetailTab.CODE
                    },
                )
                DetailTab.PACKAGES -> PackagesTab(script = current)
                DetailTab.FILES -> FilesTab(script = current)
                DetailTab.STATS -> StatsTab(script = current)
                DetailTab.CODE -> Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            when {
                                codeDirty -> "Unsaved changes"
                                highlightLine != null ->
                                    "Error on line $highlightLine"
                                else -> "Saved"
                            },
                            color = if (highlightLine != null && !codeDirty) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedButton(onClick = { showHistory = true }) {
                            Icon(
                                Icons.Filled.History,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("History")
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        CodeViewer(
                            current.entryFile, code,
                            highlightLine = highlightLine,
                            modifier = Modifier.fillMaxSize(),
                        )
                        FloatingActionButton(
                            onClick = { showCodeEditor = true },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 4.dp, bottom = 24.dp),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit code")
                        }
                    }
                    if (showCodeEditor) {
                        FullscreenCodeEditor(
                            current.entryFile, code,
                            onCodeChange = { code = it },
                            onClose = { showCodeEditor = false },
                            onDone = { saveCode() },
                        )
                    }
                }
            }
        }
    }
}



/** Material expressive loading shape: a scalloped blob that rotates
 *  and breathes inside a soft circle. Used wherever the app waits. */
@Composable
private fun PockyLoader(modifier: Modifier = Modifier.size(48.dp)) {
    val transition = rememberInfiniteTransition(label = "loader")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(2400, easing = LinearEasing)
        ),
        label = "rotation",
    )
    val breathe by transition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(900), RepeatMode.Reverse
        ),
        label = "breathe",
    )
    val blobColor = MaterialTheme.colorScheme.primary
    val circleColor = MaterialTheme.colorScheme.primaryContainer
    Canvas(modifier) {
        drawCircle(color = circleColor, radius = size.minDimension / 2)
        rotate(rotation) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            val baseRadius = size.minDimension / 2 * 0.62f * breathe
            val path = Path()
            val points = 72
            for (i in 0..points) {
                val angle = i.toFloat() / points * 2f * Math.PI.toFloat()
                val wave = 1f + 0.16f * kotlin.math.sin(angle * 9f)
                val x = centerX + baseRadius * wave * kotlin.math.cos(angle)
                val y = centerY + baseRadius * wave * kotlin.math.sin(angle)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = blobColor)
        }
    }
}

/** Floating pill tab bar for the script detail screen: icon circles,
 *  the selected tab expands into a filled pill. Sits above the
 *  bottom edge so tab labels never squeeze. */
@Composable
private fun DetailTabBar(tab: DetailTab, onTab: (DetailTab) -> Unit) {
    val tabs = listOf(
        DetailTab.OVERVIEW to Icons.Filled.Dashboard,
        DetailTab.LOGS to Icons.Filled.Terminal,
        DetailTab.PACKAGES to Icons.Filled.Inventory2,
        DetailTab.CODE to Icons.Filled.Code,
        DetailTab.FILES to Icons.Filled.Folder,
        DetailTab.STATS to Icons.Filled.BarChart,
    )
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { (entry, icon) ->
                val selected = tab == entry
                val label = entry.name.lowercase()
                    .replaceFirstChar { it.uppercase() }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            }
                        )
                        .clickable { onTab(entry) }
                        .padding(
                            horizontal = if (selected) 16.dp else 11.dp,
                            vertical = 12.dp,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        icon,
                        contentDescription = label,
                        tint = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsTab(script: ScriptItem) {
    val context = LocalContext.current
    val store = remember { ScriptStore(context) }
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(script.id) {
        while (true) {
            kotlinx.coroutines.delay(5_000)
            tick++
        }
    }
    val samples = remember(tick, script.id) {
        StatsStore.load(store.scriptDir(script))
    }
    val running = ScriptManager.isRunning(script.id)
    val startedAt = ScriptManager.startedAt[script.id]
    val logCount = ScriptManager.logLines(script.id).size

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (samples.isEmpty()) {
            Text(
                if (running) {
                    "Collecting stats. The first sample appears " +
                        "within a few seconds."
                } else {
                    "No stats yet. Run this script and PockyVPS will " +
                        "sample its CPU and memory every few seconds."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            val latest = samples.last()
            val peakMemory = samples.maxOf { it.memoryMb }
            val averageCpu = samples.map { it.cpuPercent }.average()
            val busiest = samples.maxByOrNull { it.cpuPercent }
            val format = SimpleDateFormat("HH:mm", Locale.getDefault())
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    "Memory now",
                    if (running) {
                        "%.0f MB".format(latest.memoryMb)
                    } else {
                        "Stopped"
                    },
                    Modifier.weight(1f),
                )
                StatCard(
                    "Peak memory",
                    "%.0f MB".format(peakMemory),
                    Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    "Average CPU",
                    "%.1f%%".format(averageCpu),
                    Modifier.weight(1f),
                )
                StatCard(
                    "Busiest at",
                    busiest?.let { format.format(Date(it.timestampMillis)) }
                        ?: "-",
                    Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    "Uptime",
                    if (running && startedAt != null) {
                        val minutes =
                            (System.currentTimeMillis() - startedAt) / 60_000
                        if (minutes < 60) "$minutes min"
                        else "${minutes / 60} h ${minutes % 60} min"
                    } else {
                        "Not running"
                    },
                    Modifier.weight(1f),
                )
                StatCard(
                    "Log lines",
                    logCount.toString(),
                    Modifier.weight(1f),
                )
            }
            Text(
                "Memory over time",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            StatLineChart(
                samples = samples.takeLast(60),
                value = { it.memoryMb },
                unit = "MB",
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                "CPU over time",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            StatLineChart(
                samples = samples.takeLast(60),
                value = { it.cpuPercent },
                unit = "%",
                color = MaterialTheme.colorScheme.tertiary,
            )
            Text(
                "Sampled while running, at the interval in Settings. " +
                    "${samples.size} samples kept.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier) {
    Card(
        modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/** Smooth line chart with gradient fill and a peak marker, in the
 *  style of modern energy and health apps. */
@Composable
private fun StatLineChart(
    samples: List<app.pockyvps.runtime.StatSample>,
    value: (app.pockyvps.runtime.StatSample) -> Double,
    unit: String,
    color: Color,
) {
    val values = samples.map(value)
    val max = (values.maxOrNull() ?: 1.0).coerceAtLeast(1.0)
    val peakIndex = values.indices.maxByOrNull { values[it] } ?: 0
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Peak",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "%.0f %s".format(values.getOrElse(peakIndex) { 0.0 }, unit),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                if (values.size < 2) return@Canvas
                val stepX = size.width / (values.size - 1)
                fun point(index: Int): androidx.compose.ui.geometry.Offset {
                    val x = index * stepX
                    val y = size.height -
                        (values[index] / max).toFloat() *
                        (size.height - 16f) - 8f
                    return androidx.compose.ui.geometry.Offset(x, y)
                }
                val line = Path()
                val first = point(0)
                line.moveTo(first.x, first.y)
                for (i in 1 until values.size) {
                    val previous = point(i - 1)
                    val current = point(i)
                    val controlX = (previous.x + current.x) / 2
                    line.cubicTo(
                        controlX, previous.y,
                        controlX, current.y,
                        current.x, current.y,
                    )
                }
                val fill = Path()
                fill.addPath(line)
                fill.lineTo(size.width, size.height)
                fill.lineTo(0f, size.height)
                fill.close()
                drawPath(
                    fill,
                    brush = Brush.verticalGradient(
                        listOf(
                            color.copy(alpha = 0.35f),
                            color.copy(alpha = 0.02f),
                        )
                    ),
                )
                drawPath(
                    line,
                    color = color,
                    style = Stroke(width = 5f, cap = StrokeCap.Round),
                )
                val peak = point(peakIndex)
                drawCircle(
                    color = color,
                    radius = 9f,
                    center = peak,
                )
                drawCircle(
                    color = Color.White,
                    radius = 4f,
                    center = peak,
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    samples.firstOrNull()?.let {
                        timeFormat.format(Date(it.timestampMillis))
                    } ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    samples.lastOrNull()?.let {
                        timeFormat.format(Date(it.timestampMillis))
                    } ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
private fun LogsTab(
    script: ScriptItem,
    onErrorLine: (Int) -> Unit = {},
) {
    val logLines = ScriptManager.logLines(script.id)
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    var follow by remember { mutableStateOf(true) }
    var filter by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }

    fun isErrorLine(text: String, isError: Boolean): Boolean =
        isError && (
            text.contains("ERROR") || text.contains("Traceback") ||
                text.contains("Exception") || text.contains("Error:") ||
                text.contains("error", ignoreCase = true)
            )

    val visible = logLines.filter { line ->
        val matchesFilter = when (filter) {
            "Errors" -> isErrorLine(line.text, line.isError)
            "Output" -> !line.isError
            else -> true
        }
        val matchesSearch = search.isBlank() ||
            line.text.contains(search, ignoreCase = true)
        matchesFilter && matchesSearch
    }

    LaunchedEffect(visible.size, follow) {
        if (follow && visible.isNotEmpty()) {
            listState.animateScrollToItem(visible.size - 1)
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Errors", "Output").forEach { option ->
                if (filter == option) {
                    Button(onClick = {}) { Text(option) }
                } else {
                    OutlinedButton(onClick = { filter = option }) {
                        Text(option)
                    }
                }
            }
        }
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text("Search logs") },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null)
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        Card(
            Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            if (visible.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (logLines.isEmpty()) {
                            "No output yet. Turn the script on."
                        } else {
                            "No log lines match this filter."
                        },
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
                    items(visible) { line ->
                        val errorLine = isErrorLine(line.text, line.isError)
                        // Python tracebacks name the failing line:
                        //   File ".../bot.py", line 42, in <module>
                        val codeLine = Regex(
                            """line (\d+)"""
                        ).find(line.text)?.groupValues?.get(1)?.toIntOrNull()
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (codeLine != null) {
                                        MaterialTheme.colorScheme
                                            .errorContainer.copy(alpha = 0.45f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .clickable(enabled = codeLine != null) {
                                    codeLine?.let(onErrorLine)
                                }
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                        ) {
                            Text(
                                timeFormat.format(Date(line.timestampMillis)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                redactSecrets(line.text),
                                style = MaterialTheme.typography.bodyMedium
                                    .copy(fontFamily = FontFamily.Monospace),
                                color = if (errorLine) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.weight(1f),
                            )
                            if (codeLine != null) {
                                Icon(
                                    Icons.Filled.Code,
                                    contentDescription =
                                        "Open line $codeLine in code",
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}


// ------------------------------------------------------------------ files

/**
 * Project files, presented like the project root: the script's src
 * folder is the root, with the data folder beside the project files.
 * Packages, logs and cache stay internal and are not shown.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilesTab(script: ScriptItem) {
    val context = LocalContext.current
    val store = remember { ScriptStore(context) }
    val scriptDir = store.scriptDir(script)
    val srcDir = File(scriptDir, "src")
    val dataDir = File(scriptDir, "data")
    var refresh by remember { mutableIntStateOf(0) }
    var path by remember { mutableStateOf<List<File>>(emptyList()) }
    var editing by remember { mutableStateOf<File?>(null) }
    var previewImage by remember { mutableStateOf<File?>(null) }
    var deleteTarget by remember { mutableStateOf<File?>(null) }
    var note by remember { mutableStateOf<String?>(null) }
    var exportTarget by remember { mutableStateOf<File?>(null) }

    BackHandler(enabled = path.isNotEmpty()) { path = path.dropLast(1) }
    val currentDir = path.lastOrNull() ?: srcDir
    val entries = remember(refresh, path) {
        val list = currentDir.listFiles()?.toList() ?: emptyList()
        val withData = if (path.isEmpty() && dataDir.exists()) {
            list + dataDir
        } else {
            list
        }
        withData.sortedWith(
            compareByDescending<File> { it.isDirectory }
                .thenBy { it.name.lowercase() }
        )
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val target = exportTarget
        if (uri != null && target != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    target.inputStream().use { it.copyTo(out) }
                }
            }.isSuccess
            note = if (ok) "Saved ${target.name}." else "Could not save the file."
        }
        exportTarget = null
    }
    val addLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val name = queryDisplayName(context, uri) ?: "added-file"
            val ok = runCatching {
                val dest = File(currentDir, name)
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { input.copyTo(it) }
                }
            }.isSuccess
            note = if (ok) "Added $name." else "Could not add the file."
            refresh++
        }
    }

    fun share(file: File) {
        runCatching {
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context, "app.pockyvps.fileprovider", file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "*/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, file.name))
        }.onFailure { note = "Could not share the file." }
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (path.isNotEmpty()) {
                IconButton(onClick = { path = path.dropLast(1) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Up")
                }
            }
            Text(
                if (path.isEmpty()) script.name
                else path.joinToString(" / ") { it.name },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            Button(onClick = { addLauncher.launch(arrayOf("*/*")) }) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add file")
            }
        }
        if (note != null) {
            Text(note!!, color = MaterialTheme.colorScheme.primary)
        }
        if (entries.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "No files here yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(entries) { file ->
                    var menu by remember { mutableStateOf(false) }
                    Card(
                        onClick = {
                            when {
                                file.isDirectory -> path = path + file
                                isTextFile(file) -> editing = file
                                isImageFile(file) -> previewImage = file
                                else -> note = "${file.name}: use the menu to save or share it."
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                when {
                                    file.isDirectory -> Icons.Filled.Folder
                                    isImageFile(file) -> Icons.Filled.Image
                                    isAudioFile(file) -> Icons.Filled.MusicNote
                                    isTextFile(file) -> Icons.Filled.Description
                                    else -> Icons.Filled.InsertDriveFile
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(file.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                Text(
                                    if (file.isDirectory) "Folder"
                                    else formatBytes(file.length()),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Box {
                                IconButton(onClick = { menu = true }) {
                                    Icon(Icons.Filled.MoreVert, contentDescription = "File actions")
                                }
                                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                    if (!file.isDirectory) {
                                        DropdownMenuItem(
                                            text = { Text("Save to device") },
                                            onClick = {
                                                menu = false
                                                exportTarget = file
                                                exportLauncher.launch(file.name)
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Share") },
                                            onClick = { menu = false; share(file) },
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Delete") },
                                        onClick = { menu = false; deleteTarget = file },
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(96.dp)) }
            }
        }
    }

    editing?.let { file ->
        var text by remember(file) {
            mutableStateOf(runCatching { file.readText() }.getOrDefault(""))
        }
        FullscreenCodeEditor(
            file.name, text,
            onCodeChange = { text = it },
            onClose = { editing = null },
            onDone = {
                runCatching { file.writeText(text) }
                note = "Saved ${file.name}."
                refresh++
            },
        )
    }

    previewImage?.let { file ->
        AlertDialog(
            onDismissRequest = { previewImage = null },
            title = { Text(file.name) },
            text = {
                val bitmap = remember(file) {
                    runCatching {
                        android.graphics.BitmapFactory.decodeFile(file.path)
                            ?.asImageBitmap()
                    }.getOrNull()
                }
                if (bitmap != null) {
                    Image(bitmap, contentDescription = file.name, modifier = Modifier.fillMaxWidth())
                } else {
                    Text("Could not open this image.")
                }
            },
            confirmButton = {
                TextButton(onClick = { previewImage = null }) { Text("Close") }
            },
        )
    }

    deleteTarget?.let { file ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete ${file.name}?") },
            text = {
                Text(
                    if (file.isDirectory) {
                        "This folder and everything inside it will be deleted."
                    } else {
                        "This file will be deleted from the script folder."
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    runCatching { file.deleteRecursively() }
                    note = "Deleted ${file.name}."
                    deleteTarget = null
                    refresh++
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            },
        )
    }
}

private fun isTextFile(file: File): Boolean =
    file.extension.lowercase() in setOf(
        "py", "txt", "md", "json", "toml", "yaml", "yml", "ini",
        "cfg", "env", "csv", "html", "css", "js", "xml", "log",
        "sh", "gitignore", "",
    ) && file.length() < 2_000_000

private fun isImageFile(file: File): Boolean =
    file.extension.lowercase() in setOf("png", "jpg", "jpeg", "gif", "webp", "bmp")

private fun isAudioFile(file: File): Boolean =
    file.extension.lowercase() in setOf("mp3", "wav", "ogg", "m4a", "flac")

private fun formatBytes(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> String.format("%.1f MB", bytes / 1024.0 / 1024.0)
}

private fun queryDisplayName(
    context: android.content.Context,
    uri: android.net.Uri,
): String? = runCatching {
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val index = cursor.getColumnIndex(
            android.provider.OpenableColumns.DISPLAY_NAME
        )
        if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
    }
}.getOrNull()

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
private fun LibraryScreen(
    onHome: () -> Unit,
    onSettings: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val store = remember { ScriptStore(context) }
    val scripts = remember { store.list() }
    var selectedId by remember { mutableStateOf(scripts.firstOrNull()?.id) }
    BackHandler { onBack() }

    Scaffold { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                "Library",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
            )
            if (scripts.isEmpty()) {
                Text(
                    "Create a script first, then install packages into it here.",
                    modifier = Modifier.tourTarget("library"),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    "Install into script",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.tourTarget("library"),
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
    var busyLabel by remember { mutableStateOf<String?>(null) }
    val snackbarHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    fun showDone(message: String) {
        scope.launch {
            snackbarHost.currentSnackbarData?.dismiss()
            snackbarHost.showSnackbar(message)
        }
    }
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
            busyLabel = "requirements"
            PackageManager.installRequirements(
                context = context,
                scriptDir = scriptDir,
                requirements = text.lines(),
                onProgress = {},
                onDone = { ok, message ->
                    busy = false
                    busyLabel = null
                    showDone(if (ok) "Requirements install done" else message)
                    refreshInstalled()
                },
            )
        }.onFailure { showDone(it.message ?: "Could not read file") }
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

    Box(Modifier.fillMaxSize()) {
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
                            showDone(
                                if (removed) "$packageName uninstall done"
                                else "Could not uninstall $packageName"
                            )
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
                                    busyLabel = pkg.name
                                    PackageManager.install(
                                        context = context,
                                        scriptDir = scriptDir,
                                        packageName = pkg.name,
                                        onProgress = {},
                                        onDone = { ok, message ->
                                            busy = false
                                            busyLabel = null
                                            showDone(
                                                if (ok) "${pkg.name} install done"
                                                else message
                                            )
                                            refreshInstalled()
                                        },
                                    )
                                }
                            },
                        ) {
                            if (busyLabel == pkg.name) {
                                PockyLoader(Modifier.size(22.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Installing")
                            } else {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Reinstall")
                            }
                        }
                    } else {
                        Button(
                            enabled = !busy,
                            onClick = {
                                runInstall {
                                    busyLabel = pkg.name
                                    PackageManager.install(
                                        context = context,
                                        scriptDir = scriptDir,
                                        packageName = pkg.name,
                                        onProgress = {},
                                        onDone = { ok, message ->
                                            busy = false
                                            busyLabel = null
                                            showDone(
                                                if (ok) "${pkg.name} install done"
                                                else message
                                            )
                                            refreshInstalled()
                                        },
                                    )
                                }
                            },
                        ) {
                            if (busyLabel == pkg.name) {
                                PockyLoader(Modifier.size(22.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Installing")
                            } else {
                                Text("Install")
                            }
                        }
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
                            val target = query.trim()
                            busyLabel = "pypi"
                            PackageManager.install(
                                context = context,
                                scriptDir = scriptDir,
                                packageName = target,
                                onProgress = {},
                                onDone = { ok, message ->
                                    busy = false
                                    busyLabel = null
                                    showDone(
                                        if (ok) "$target install done" else message
                                    )
                                    refreshInstalled()
                                },
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (busyLabel == "pypi") {
                        PockyLoader(Modifier.size(22.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Installing")
                    } else {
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
                        busyLabel = "github"
                        PackageManager.installFromGitHub(
                            scriptDir = scriptDir,
                            repoUrl = githubUrl,
                            onProgress = {},
                            onDone = { ok, message ->
                                busy = false
                                busyLabel = null
                                showDone(
                                    if (ok) "GitHub package install done"
                                    else message
                                )
                                refreshInstalled()
                            },
                        )
                    }
                },
            ) {
                if (busyLabel == "github") {
                    PockyLoader(Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Installing")
                } else {
                    Text("Install from GitHub")
                }
            }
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
                        busyLabel = "requirements"
                        PackageManager.installRequirements(
                            context = context,
                            scriptDir = scriptDir,
                            requirements = requirements.lines(),
                            onProgress = {},
                            onDone = { ok, message ->
                                busy = false
                                busyLabel = null
                                showDone(
                                    if (ok) "Requirements install done"
                                    else message
                                )
                                refreshInstalled()
                            },
                        )
                    }
                },
            ) {
                if (busyLabel == "requirements") {
                    PockyLoader(Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Installing")
                } else {
                    Text("Install requirements")
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
    SnackbarHost(
        hostState = snackbarHost,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(16.dp),
    ) { data ->
        Snackbar(
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.inversePrimary,
                )
                Spacer(Modifier.width(10.dp))
                Text(data.visuals.message)
            }
        }
    }
    }
}
