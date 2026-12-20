package com.one.root

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.one.root.ui.ActionRow
import com.one.root.ui.Glyph
import com.one.root.ui.GlyphIcon
import com.one.root.ui.Group
import com.one.root.ui.GroupDivider
import com.one.root.ui.GroupHeader
import com.one.root.ui.InfoRow
import com.one.root.ui.MonoFamily
import com.one.root.ui.PageTitle
import com.one.root.ui.Palette
import com.one.root.ui.PrimaryButton
import com.one.root.ui.officialColorScheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import com.one.root.ui.SecondaryButton
import com.one.root.ui.StatusDot
import com.one.root.ui.Text
import com.one.root.ui.textStyle
import com.one.root.ui.AppThemeStyle
import com.one.root.ui.ThemeConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { request, result ->
        ExploitController.onShizukuPermissionResult(request, result)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        val prefs = getSharedPreferences("theme", MODE_PRIVATE)
        val dark = prefs.getBoolean(
            "dark",
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        )
        val config = ThemeConfig(
            AppThemeStyle.fromId(prefs.getString("style", AppThemeStyle.ONEUI.id)),
            dark,
            prefs.getBoolean("amoled", false),
            prefs.getBoolean("mono", false)
        )
        Palette.apply(config)
        window.setBackgroundDrawable(ColorDrawable(Palette.Bg.toArgb()))
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }

        ExploitController.initialize(this)
        Shizuku.addRequestPermissionResultListener(permissionListener)

        setContent {
            MagicRootApp()
        }
    }

    override fun onResume() {
        super.onResume()
        ExploitController.refreshShizuku()
        ExploitController.refreshSuManagers()
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        super.onDestroy()
    }
}

@Composable
private fun MagicRootApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("theme", Context.MODE_PRIVATE) }
    var themeStyle by rememberSaveable { mutableStateOf(prefs.getString("style", AppThemeStyle.ONEUI.id) ?: AppThemeStyle.ONEUI.id) }
    var themeDark by rememberSaveable { mutableStateOf(prefs.getBoolean("dark", true)) }
    var themeAmoled by rememberSaveable { mutableStateOf(prefs.getBoolean("amoled", false)) }
    var themeMono by rememberSaveable { mutableStateOf(prefs.getBoolean("mono", false)) }
    var themeMode by rememberSaveable { mutableStateOf(prefs.getString("mode", "material3") ?: "material3") }
    val themeConfig = ThemeConfig(AppThemeStyle.fromId(themeStyle), themeDark, themeAmoled, themeMono)
    LaunchedEffect(themeConfig) {
        Palette.apply(themeConfig)
        prefs.edit().putString("style", themeConfig.style.id).putBoolean("dark", themeConfig.dark)
            .putBoolean("amoled", themeConfig.amoled).putBoolean("mono", themeConfig.monochrome).apply()
        (context as? ComponentActivity)?.window?.let { w ->
            w.setBackgroundDrawable(ColorDrawable(Palette.Bg.toArgb()))
            WindowInsetsControllerCompat(w, w.decorView).apply {
                isAppearanceLightStatusBars = !themeConfig.dark
                isAppearanceLightNavigationBars = !themeConfig.dark
            }
        }
    }
    LaunchedEffect(themeMode) {
        prefs.edit().putString("mode", themeMode).apply()
    }
    val materialScheme = remember(themeMode, themeDark) {
        if (themeMode == "material3") officialColorScheme(context, themeDark) else null
    }
    LaunchedEffect(materialScheme) {
        Palette.applyMaterialScheme(materialScheme)
    }
    val logs by ExploitController.logs.collectAsState()
    val busy by ExploitController.busy.collectAsState()
    val outcome by ExploitController.outcome.collectAsState()
    val shizukuStatus by ExploitController.shizukuStatus.collectAsState()
    val managers by ExploitController.managers.collectAsState()
    val selectedManager by ExploitController.selectedManager.collectAsState()
    val disableModules by ExploitController.disableModules.collectAsState()
    val autoSoftReboot by ExploitController.autoSoftReboot.collectAsState()
    val advancedMode by ExploitController.advancedMode.collectAsState()

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showClean by remember { mutableStateOf(false) }
    var showManagers by remember { mutableStateOf(false) }
    var showExploitPicker by remember { mutableStateOf(false) }
    var showDisclaimer by remember { mutableStateOf(true) }
    var disclaimerCountdown by remember { mutableIntStateOf(5) }
    LaunchedEffect(showDisclaimer) {
        if (showDisclaimer) {
            disclaimerCountdown = 5
            while (disclaimerCountdown > 0) {
                kotlinx.coroutines.delay(1000)
                disclaimerCountdown--
            }
        }
    }
    var showProfilePicker by remember { mutableStateOf(false) }
    var exploitMode by rememberSaveable { mutableStateOf(prefs.getString("exploit_mode", "98260") ?: "98260") }
    var selectedProfile by rememberSaveable { mutableStateOf(prefs.getString("profile_override", "auto") ?: "auto") }
    var settingsSub by rememberSaveable { mutableStateOf("root") }
    var pendingProfileKey by remember { mutableStateOf<String?>(null) }
    var showFirstRunManagerPrompt by remember { mutableStateOf(false) }
    var firstRunManagerPromptDone by remember { mutableStateOf(false) }
    LaunchedEffect(selectedManager, managers) {
        if (!firstRunManagerPromptDone && selectedManager == null && managers.isNotEmpty()) {
            showFirstRunManagerPrompt = true
        }
    }

    LaunchedEffect(Unit) {
        ExploitController.exploitMode = exploitMode
        ExploitController.profileOverride = selectedProfile
    }

    BackHandler(enabled = tab != 0) { tab = 0 }

    val themedContent: @Composable () -> Unit = {
    Box(
        Modifier
            .fillMaxSize()
            .background(Palette.Bg)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            Crossfade(
                targetState = tab,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                animationSpec = tween(180),
                label = "page"
            ) { page ->
                when (page) {
                    0 -> RootScreen(
                        busy = busy,
                        version = appVersion(context),
                        shizukuStatus = shizukuStatus,
                        managers = managers,
                        selectedManager = selectedManager,
                        disableModules = disableModules,
                        autoSoftReboot = autoSoftReboot,
                        exploitMode = exploitMode,
                        selectedProfile = selectedProfile,
                        logs = logs,
                        onGrant = { ExploitController.requestShizuku() },
                        onDeploy = { ExploitController.deploy() },
                        onRun = { ExploitController.run() },
                        onClean = { showClean = true },
                        onPickManager = {
                            ExploitController.refreshSuManagers()
                            showManagers = true
                        },
                        onOpenManager = { ExploitController.openKernelSu(context) },
                        onToggleModules = {
                            ExploitController.setDisableModules(!disableModules)
                        },
                        onToggleAutoSoftReboot = {
                            ExploitController.setAutoSoftReboot(!autoSoftReboot)
                        },
                        onPickExploit = { showExploitPicker = true },
                        onPickProfile = { showProfilePicker = true },
                        onCopyLog = { ExploitController.copyLog(context) }
                    )
                    else -> SettingsScreen(
                        version = appVersion(context),
                        sub = settingsSub,
                        onSubChange = { settingsSub = it },
                        themeConfig = themeConfig,
                        themeMode = themeMode,
                        onThemeMode = { themeMode = it },
                        onThemeStyle = { themeStyle = it.id },
                        onThemeDark = { themeDark = it },
                        onThemeAmoled = { themeAmoled = it },
                        onThemeMono = { themeMono = it },
                        managers = managers,
                        selectedManager = selectedManager,
                        exploitMode = exploitMode,
                        selectedProfile = selectedProfile,
                        disableModules = disableModules,
                        autoSoftReboot = autoSoftReboot,
                        advancedMode = advancedMode,
                        busy = busy,
                        onPickManager = {
                            ExploitController.refreshSuManagers()
                            showManagers = true
                        },
                        onOpenManager = { ExploitController.openKernelSu(context) },
                        onPickProfile = { showProfilePicker = true },
                        onToggleModules = {
                            ExploitController.setDisableModules(!disableModules)
                        },
                        onToggleAutoSoftReboot = {
                            ExploitController.setAutoSoftReboot(!autoSoftReboot)
                        },
                        onToggleAdvanced = { ExploitController.setAdvancedMode(it) },
                        onClean = { showClean = true }
                    )
                }
            }

            BottomNav(
                useMaterial3 = themeMode == "material3",
                selected = tab,
                onSelect = { tab = it },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    }
    if (themeMode == "material3") {
        androidx.compose.material3.MaterialTheme(
            colorScheme = materialScheme ?: officialColorScheme(context, themeDark),
            content = themedContent
        )
    } else {
        themedContent()
    }

    if (showDisclaimer) {
        DisclaimerDialog(
            countdown = disclaimerCountdown,
            onAccept = { showDisclaimer = false },
            onClose = { (context as? android.app.Activity)?.finish() }
        )
    }

    if (showExploitPicker) {
        SimplePickerDialog(
            title = "Exploit",
            subtitle = "Select exploit mode",
            items = listOf("98260" to "CVE-2026-98260 (timer/UAF)", "99491" to "CVE-2026-99491 (Wacom HID UAF)"),
            selected = exploitMode,
            onSelect = {
                exploitMode = it
                ExploitController.exploitMode = it
                // reset profile when switching exploit mode
                selectedProfile = "auto"
                ExploitController.profileOverride = "auto"
                prefs.edit().putString("exploit_mode", it).putString("profile_override", "auto").apply()
                showExploitPicker = false
            },
            onDismiss = { showExploitPicker = false }
        )
    }

    if (showProfilePicker) {
        ProfilePickerDialog(
            exploitMode = exploitMode,
            selected = selectedProfile,
            onSelect = { key ->
                if (advancedMode && key != "auto" && key != detectAutoProfile(exploitMode).key) {
                    pendingProfileKey = key
                } else {
                    selectedProfile = key
                    ExploitController.profileOverride = key
                    prefs.edit().putString("profile_override", key).apply()
                    showProfilePicker = false
                }
            },
            onDismiss = { showProfilePicker = false }
        )
    }

    pendingProfileKey?.let { key ->
        androidx.compose.ui.window.Dialog(onDismissRequest = { pendingProfileKey = null }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Palette.SurfaceHigh)
                    .padding(20.dp)
            ) {
                Text(stringResource(R.string.payload_warning_title), textStyle(21f, Palette.Danger, FontWeight.Bold))
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.payload_warning_body), textStyle(14f, Palette.TextDim, lineHeight = 20f))
                Spacer(Modifier.height(12.dp))
                Text(key, textStyle(13f, Palette.Muted))
                Spacer(Modifier.height(20.dp))
                PrimaryButton(
                    stringResource(R.string.payload_warning_continue),
                    onClick = {
                        selectedProfile = key
                        ExploitController.profileOverride = key
                        prefs.edit().putString("profile_override", key).apply()
                        pendingProfileKey = null
                        showProfilePicker = false
                    }
                )
                Spacer(Modifier.height(10.dp))
                SecondaryButton(stringResource(R.string.cancel), Modifier.fillMaxWidth(), onClick = { pendingProfileKey = null })
            }
        }
    }

    if (showFirstRunManagerPrompt) {
        ManagerPickerDialog(
            managers = managers,
            selected = selectedManager,
            onSelect = { pkg ->
                ExploitController.selectSuManager(pkg)
                showFirstRunManagerPrompt = false
                firstRunManagerPromptDone = true
            },
            onDismiss = {
                showFirstRunManagerPrompt = false
                firstRunManagerPromptDone = true
            }
        )
    }

    if (showClean) {
        ConfirmCleanDialog(
            onConfirm = {
                showClean = false
                ExploitController.clean()
            },
            onDismiss = { showClean = false }
        )
    }

    if (showManagers) {
        ManagerPickerDialog(
            managers = managers,
            selected = selectedManager,
            onSelect = { pkg ->
                ExploitController.selectSuManager(pkg)
                showManagers = false
            },
            onDismiss = { showManagers = false }
        )
    }

    outcome?.let { result ->
        OutcomeDialog(
            outcome = result,
            autoSoftReboot = autoSoftReboot,
            onDismiss = { ExploitController.dismissOutcome() },
            onOpenKernelSu = { ExploitController.openKernelSu(context) }
        )
    }
}

@Composable
private fun RootScreen(
    busy: Boolean,
    version: String,
    shizukuStatus: ShizukuStatus,
    managers: List<SuManager>,
    selectedManager: SuManager?,
    disableModules: Boolean,
    autoSoftReboot: Boolean,
    exploitMode: String,
    selectedProfile: String,
    logs: List<LogEntry>,
    onGrant: () -> Unit,
    onDeploy: () -> Unit,
    onRun: () -> Unit,
    onClean: () -> Unit,
    onPickManager: () -> Unit,
    onOpenManager: () -> Unit,
    onToggleModules: () -> Unit,
    onToggleAutoSoftReboot: () -> Unit,
    onPickExploit: () -> Unit,
    onPickProfile: () -> Unit,
    onCopyLog: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        // Fixed header (stays visible while content scrolls)
        Column(
            Modifier
                .fillMaxWidth()
                .background(Palette.Bg)
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 10.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.app_title),
                            textStyle(28f, Palette.Text, FontWeight.Bold, letterSpacing = -0.3f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Palette.Accent.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("v$version", textStyle(11f, Palette.Accent, FontWeight.Bold))
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text("${Build.MANUFACTURER} ${Build.MODEL}", textStyle(13f, Palette.Muted))
                }
                Spacer(Modifier.width(12.dp))
                Box {
                    StatusDot(
                        if (busy) Palette.Warn else Palette.Success,
                        if (busy) stringResource(R.string.status_running) else stringResource(R.string.status_ready)
                    )
                }
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
        ) {
        Group {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Palette.Accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    GlyphIcon(Glyph.Shield, Palette.Accent, Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("${Build.MODEL}  ${Build.DISPLAY}", textStyle(13f, Palette.Text, FontWeight.SemiBold, lineHeight = 17f))
                    Spacer(Modifier.height(2.dp))
                    Text(System.getProperty("os.version") ?: stringResource(R.string.unknown), textStyle(11f, Palette.Muted, lineHeight = 14f))
                }
            }
            GroupDivider(startPadding = 14.dp)
            InfoRow("Android / App", "Android ${Build.VERSION.RELEASE}  ·  v$version", divider = false)
        }

        GroupHeader(stringResource(R.string.header_setup))
        Group {
            ActionRow(
                glyph = Glyph.Bolt,
                title = "Exploit",
                subtitle = if (exploitMode == "99491") "CVE-2026-99491 (Wacom HID UAF)" else "CVE-2026-98260 (timer/UAF)",
                trailing = exploitMode,
                trailingColor = Palette.Accent,
                enabled = !busy,
                onClick = onPickExploit
            )
            GroupDivider(startPadding = 16.dp)
            ActionRow(
                glyph = Glyph.Info,
                title = "Profile",
                subtitle = if (selectedProfile == "auto") "Auto → ${resolveAutoProfileLabel(exploitMode)}" else selectedProfile,
                trailing = if (selectedProfile == "auto") "Auto" else "Custom",
                trailingColor = if (selectedProfile == "auto") Palette.Success else Palette.Accent,
                enabled = !busy,
                onClick = onPickProfile
            )
            GroupDivider(startPadding = 16.dp)
            ActionRow(
                glyph = Glyph.Shield,
                title = stringResource(R.string.shizuku_access),
                subtitle = when (shizukuStatus) {
                    ShizukuStatus.GRANTED -> stringResource(R.string.shizuku_granted)
                    ShizukuStatus.NOT_GRANTED -> stringResource(R.string.shizuku_not_granted)
                    ShizukuStatus.NOT_RUNNING -> stringResource(R.string.shizuku_not_running)
                },
                trailing = when (shizukuStatus) {
                    ShizukuStatus.GRANTED -> stringResource(R.string.action_granted)
                    ShizukuStatus.NOT_GRANTED -> stringResource(R.string.action_grant)
                    ShizukuStatus.NOT_RUNNING -> stringResource(R.string.action_not_running)
                },
                trailingColor = if (shizukuStatus == ShizukuStatus.GRANTED) Palette.Success else Palette.Accent,
                enabled = !busy && shizukuStatus == ShizukuStatus.NOT_GRANTED,
                onClick = onGrant
            )
            ActionRow(
                glyph = Glyph.Download,
                title = stringResource(R.string.deploy_payload),
                subtitle = stringResource(R.string.deploy_subtitle),
                trailing = stringResource(R.string.action_deploy),
                enabled = !busy && shizukuStatus == ShizukuStatus.GRANTED,
                divider = false,
                onClick = onDeploy
            )
        }

        GroupHeader(stringResource(R.string.header_root_manager))
        Group {
            ActionRow(
                glyph = Glyph.Shield,
                title = stringResource(R.string.su_manager),
                subtitle = selectedManager?.let { "${it.label} · ${it.packageName}" }
                    ?: if (managers.isEmpty()) {
                        stringResource(R.string.no_manager_found)
                    } else {
                        stringResource(R.string.select_manager)
                    },
                trailing = if (selectedManager != null) stringResource(R.string.action_change) else stringResource(R.string.action_select),
                trailingColor = if (selectedManager != null) Palette.Success else Palette.Accent,
                iconTint = if (selectedManager != null) Palette.Success else Palette.Accent,
                enabled = !busy,
                divider = selectedManager != null,
                onClick = onPickManager
            )
            if (selectedManager != null) {
                ActionRow(
                    glyph = Glyph.Bolt,
                    title = stringResource(R.string.open_manager),
                    subtitle = stringResource(R.string.open_manager_subtitle),
                    trailing = stringResource(R.string.action_open),
                    enabled = !busy,
                    onClick = onOpenManager
                )
            }
            ActionRow(
                glyph = Glyph.Box,
                title = stringResource(R.string.disable_modules),
                subtitle = stringResource(R.string.disable_modules_subtitle),
                trailing = if (disableModules) stringResource(R.string.action_on) else stringResource(R.string.action_off),
                trailingColor = if (disableModules) Palette.Warn else Palette.Muted,
                iconTint = if (disableModules) Palette.Warn else Palette.Muted,
                enabled = !busy,
                onClick = onToggleModules
            )
            ActionRow(
                glyph = Glyph.Power,
                title = stringResource(R.string.auto_soft_reboot),
                subtitle = stringResource(R.string.auto_soft_reboot_subtitle),
                trailing = if (autoSoftReboot) stringResource(R.string.action_on) else stringResource(R.string.action_off),
                trailingColor = if (autoSoftReboot) Palette.Success else Palette.Muted,
                iconTint = if (autoSoftReboot) Palette.Success else Palette.Muted,
                enabled = !busy,
                divider = false,
                onClick = onToggleAutoSoftReboot
            )
        }

        val progress = exploitProgress(logs)
        var verifyMsg by remember(exploitMode, selectedProfile) { mutableStateOf<String?>(null) }
        var verifyOk by remember(exploitMode, selectedProfile) { mutableStateOf<Boolean?>(null) }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            SecondaryButton("Verify profile", Modifier.weight(1f), onClick = {
                val d = detectAutoProfile(exploitMode)
                val ok = when {
                    selectedProfile == "auto" && d.key != null -> true
                    selectedProfile == "auto" && d.key == null -> false
                    d.key == null -> false
                    else -> selectedProfile == d.key
                }
                verifyOk = ok
                verifyMsg = if (ok) "Matched" else "Warning wrong profile"
            })
            Box(
                Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Palette.Surface),
                contentAlignment = Alignment.Center
            ) {
                val msg = verifyMsg
                Text(
                    msg ?: "Not checked",
                    textStyle(13f, when (verifyOk) { true -> Palette.Success; false -> Palette.Warn; null -> Palette.Muted2 }, FontWeight.SemiBold)
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (busy) "Exploit running..." else "Ready", textStyle(12.5f, Palette.TextDim, FontWeight.Medium))
            Text("$progress%", textStyle(12.5f, if (progress >= 100) Palette.Success else Palette.Accent, FontWeight.Bold, family = MonoFamily))
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Palette.Line)
        ) {
            Box(
                Modifier
                    .fillMaxWidth((progress / 100f).coerceIn(0f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (progress >= 100) Palette.Success else Palette.Accent)
            )
        }

        Spacer(Modifier.height(14.dp))
        PrimaryButton(
            stringResource(R.string.start_exploit),
            enabled = !busy && shizukuStatus == ShizukuStatus.GRANTED && selectedManager != null,
            onClick = onRun
        )
        Spacer(Modifier.height(8.dp))
        Text(
            when {
                selectedManager == null ->
                    stringResource(R.string.start_hint_no_manager)
                shizukuStatus == ShizukuStatus.GRANTED -> stringResource(R.string.start_hint_ready)
                shizukuStatus == ShizukuStatus.NOT_GRANTED -> stringResource(R.string.start_hint_grant)
                else -> stringResource(R.string.start_hint_shizuku)
            },
            textStyle(12.5f, Palette.Muted2),
            Modifier.padding(start = 4.dp)
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton("Copy log", Modifier.fillMaxWidth(), onClick = onCopyLog)

        GroupHeader(stringResource(R.string.header_maintenance))
        Group {
            ActionRow(
                glyph = Glyph.Trash,
                title = stringResource(R.string.clean_workspace),
                subtitle = stringResource(R.string.clean_subtitle),
                trailing = stringResource(R.string.action_clean),
                trailingColor = Palette.Muted,
                iconTint = Palette.Muted,
                enabled = !busy,
                divider = false,
                onClick = onClean
            )
        }

        Spacer(Modifier.height(24.dp))
        }
    }
}

private fun exploitProgress(logs: List<LogEntry>): Int {
    if (logs.isEmpty()) return 0
    val all = logs.joinToString("\n") { it.message }
    return when {
        all.contains("KSU_CHAIN_OK") || (all.contains("DONE") && !all.contains("FAIL=")) -> 100
        all.contains("FAIL=") || all.contains("KSU_CHAIN_FAIL") -> 100
        all.contains("defex plant") || all.contains("plant5") -> 92
        all.contains("evict plant euid") || all.contains("plant4") -> 86
        all.contains("loader uid/gid plant") || all.contains("plant3") -> 76
        all.contains("cap plant landed") || all.contains("plant2") -> 64
        all.contains("selinux permissive") || all.contains("plant1") -> 54
        all.contains("[+] evict") || all.contains("child=") -> 44
        all.contains("PATCHED=") || all.contains("ko_patch") -> 34
        all.contains("cred-site") -> 26
        all.contains("base]") || all.contains("timer_site=") -> 18
        all.contains("trace-ids") -> 12
        all.contains("precheck") -> 8
        else -> 0
    }
}

private fun logTone(level: LogLevel) = when (level) {
    LogLevel.SUCCESS -> Palette.Success
    LogLevel.WARN -> Palette.Warn
    LogLevel.DANGER -> Palette.Danger
    LogLevel.MUTED -> Palette.Muted
    LogLevel.INFO -> Palette.Log
}

@Composable
private fun CreditLine(name: String, role: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(name, textStyle(14f, Palette.Text, FontWeight.SemiBold))
        Text(role, textStyle(12f, Palette.Muted, lineHeight = 17f))
    }
}

@Composable
private fun ThemeBar(
    config: ThemeConfig,
    onStyle: (AppThemeStyle) -> Unit,
    onDark: (Boolean) -> Unit,
    onAmoled: (Boolean) -> Unit,
    onMono: (Boolean) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Palette.SurfaceHigh)
            .padding(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Theme", textStyle(14f, Palette.Text, FontWeight.SemiBold))
            Spacer(Modifier.weight(1f))
            Text(config.style.label, textStyle(12f, Palette.Accent, FontWeight.Medium))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            AppThemeStyle.entries.forEach { style ->
                val selected = config.style == style
                val color = when (style) {
                    AppThemeStyle.ONEUI -> Color(0xFF387AFF)
                    AppThemeStyle.DFROOT -> Color(0xFF4EA6FF)
                    AppThemeStyle.OCEAN -> Color(0xFF00A9C7)
                    AppThemeStyle.SUNSET -> Color(0xFFFF7A45)
                    AppThemeStyle.FOREST -> Color(0xFF34B26B)
                    AppThemeStyle.VIOLET -> Color(0xFF9A7BFF)
                    AppThemeStyle.ROSE -> Color(0xFFFF5D8A)
                    AppThemeStyle.MIDNIGHT -> Color(0xFF7AA2FF)
                    AppThemeStyle.GOLD -> Color(0xFFE0B04A)
                    AppThemeStyle.CRIMSON -> Color(0xFFD1001F)
                }
                Box(
                    modifier = Modifier
                        .size(if (selected) 28.dp else 24.dp)
                        .clip(RoundedCornerShape(50))
                        .background(color)
                        .clickable { onStyle(style) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(Color.White))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeToggle("Dark", config.dark, { onDark(it) }, Modifier.weight(1f))
            ThemeToggle("AMOLED", config.amoled, { onAmoled(it) }, Modifier.weight(1f), enabled = config.dark)
            ThemeToggle("Mono", config.monochrome, { onMono(it) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ThemeToggle(
    label: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val bg = if (checked) Palette.Accent.copy(alpha = 0.18f) else Palette.Surface
    val fg = when {
        !enabled -> Palette.Muted2
        checked -> Palette.Accent
        else -> Palette.Muted
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(enabled = enabled) { onChecked(!checked) }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, textStyle(12f, fg, FontWeight.Medium))
    }
}


@Composable
private fun ToggleRow(
    glyph: Glyph,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    divider: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlyphIcon(glyph, if (checked) Palette.Accent else Palette.Muted, Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, textStyle(16f, Palette.Text, FontWeight.SemiBold))
            Spacer(Modifier.height(3.dp))
            Text(subtitle, textStyle(13f, Palette.Muted))
        }
        Spacer(Modifier.width(12.dp))
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
    if (divider) GroupDivider(startPadding = 20.dp)
}

@Composable
private fun SettingsScreen(
    version: String,
    sub: String,
    onSubChange: (String) -> Unit,
    themeConfig: ThemeConfig,
    themeMode: String,
    onThemeMode: (String) -> Unit,
    onThemeStyle: (AppThemeStyle) -> Unit,
    onThemeDark: (Boolean) -> Unit,
    onThemeAmoled: (Boolean) -> Unit,
    onThemeMono: (Boolean) -> Unit,
    managers: List<SuManager>,
    selectedManager: SuManager?,
    exploitMode: String,
    selectedProfile: String,
    disableModules: Boolean,
    autoSoftReboot: Boolean,
    advancedMode: Boolean,
    busy: Boolean,
    onPickManager: () -> Unit,
    onOpenManager: () -> Unit,
    onPickProfile: () -> Unit,
    onToggleModules: () -> Unit,
    onToggleAutoSoftReboot: () -> Unit,
    onToggleAdvanced: (Boolean) -> Unit,
    onClean: () -> Unit
) {
    BackHandler(enabled = sub != "root") { onSubChange("root") }
    when (sub) {
        "about" -> AboutScreen(version) { onSubChange("root") }
        "device" -> DeviceInfoScreen(version, exploitMode, selectedProfile) { onSubChange("root") }
        "logs" -> RunLogsScreen { onSubChange("root") }
        else -> {
            var showTheme by remember { mutableStateOf(false) }
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 16.dp)
            ) {
                PageTitle(stringResource(R.string.tab_settings), stringResource(R.string.settings_subtitle))

                GroupHeader(stringResource(R.string.settings_appearance))
                Group {
                    ActionRow(
                        glyph = Glyph.Bolt,
                        title = stringResource(R.string.settings_theme_mode),
                        subtitle = if (themeMode == "material3") "Material 3" else "Traditional (legacy)",
                        trailing = if (themeMode == "material3") "Material 3" else "Traditional",
                        trailingColor = Palette.Accent,
                        iconTint = Palette.Accent,
                        divider = true,
                        onClick = { onThemeMode(if (themeMode == "material3") "traditional" else "material3") }
                    )
                    ActionRow(
                        glyph = Glyph.Bolt,
                        title = "Theme",
                        subtitle = if (showTheme) "Tap to hide theme settings" else "${themeConfig.style.label} · live preview",
                        trailing = if (showTheme) "Close" else "Open",
                        trailingColor = Palette.Accent,
                        iconTint = Palette.Accent,
                        divider = false,
                        onClick = { showTheme = !showTheme }
                    )
                    androidx.compose.animation.AnimatedVisibility(visible = showTheme) {
                        Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)) {
                            ThemeBar(themeConfig, onThemeStyle, onThemeDark, onThemeAmoled, onThemeMono)
                        }
                    }
                }

                GroupHeader(stringResource(R.string.header_root_manager))
                Group {
                    ActionRow(
                        glyph = Glyph.Shield,
                        title = stringResource(R.string.su_manager),
                        subtitle = selectedManager?.let { "${it.label} · ${it.packageName}" }
                            ?: if (managers.isEmpty()) {
                                stringResource(R.string.no_manager_found)
                            } else {
                                stringResource(R.string.select_manager)
                            },
                        trailing = if (selectedManager != null) stringResource(R.string.action_change) else stringResource(R.string.action_select),
                        trailingColor = if (selectedManager != null) Palette.Success else Palette.Accent,
                        iconTint = if (selectedManager != null) Palette.Success else Palette.Accent,
                        enabled = !busy,
                        divider = selectedManager != null,
                        onClick = onPickManager
                    )
                    if (selectedManager != null) {
                        ActionRow(
                            glyph = Glyph.Bolt,
                            title = stringResource(R.string.open_manager),
                            subtitle = stringResource(R.string.open_manager_subtitle),
                            trailing = stringResource(R.string.action_open),
                            enabled = !busy,
                            divider = false,
                            onClick = onOpenManager
                        )
                    }
                }

                GroupHeader(stringResource(R.string.settings_run_logs))
                Group {
                    ActionRow(
                        glyph = Glyph.Terminal,
                        title = stringResource(R.string.settings_run_logs),
                        subtitle = stringResource(R.string.settings_run_logs_subtitle),
                        trailing = "Open",
                        trailingColor = Palette.Accent,
                        iconTint = Palette.Accent,
                        divider = false,
                        onClick = { onSubChange("logs") }
                    )
                }

                GroupHeader(stringResource(R.string.settings_run_options))
                Group {
                    ToggleRow(
                        glyph = Glyph.Box,
                        title = stringResource(R.string.disable_modules),
                        subtitle = stringResource(R.string.disable_modules_subtitle),
                        checked = disableModules,
                        enabled = !busy,
                        onCheckedChange = { onToggleModules() }
                    )
                    ToggleRow(
                        glyph = Glyph.Power,
                        title = stringResource(R.string.auto_soft_reboot),
                        subtitle = stringResource(R.string.auto_soft_reboot_subtitle),
                        checked = autoSoftReboot,
                        enabled = !busy,
                        onCheckedChange = { onToggleAutoSoftReboot() }
                    )
                    ToggleRow(
                        glyph = Glyph.Bolt,
                        title = stringResource(R.string.advanced_mode),
                        subtitle = stringResource(R.string.advanced_mode_subtitle),
                        checked = advancedMode,
                        enabled = !busy,
                        divider = false,
                        onCheckedChange = { onToggleAdvanced(it) }
                    )
                }

                if (advancedMode) {
                    GroupHeader(stringResource(R.string.settings_payload))
                    Group {
                        ActionRow(
                            glyph = Glyph.Info,
                            title = "Profile",
                            subtitle = if (selectedProfile == "auto") "Auto → ${resolveAutoProfileLabel(exploitMode)}" else selectedProfile,
                            trailing = if (selectedProfile == "auto") "Auto" else "Custom",
                            trailingColor = if (selectedProfile == "auto") Palette.Success else Palette.Accent,
                            enabled = !busy,
                            divider = true,
                            onClick = onPickProfile
                        )
                        Text(
                            stringResource(R.string.payload_warning_body),
                            textStyle(12.5f, Palette.Danger, lineHeight = 18f),
                            Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp)
                        )
                    }
                }

                GroupHeader("Info")
                Group {
                    ActionRow(
                        glyph = Glyph.Info,
                        title = stringResource(R.string.settings_about),
                        subtitle = "v$version",
                        trailing = "Open",
                        trailingColor = Palette.Accent,
                        iconTint = Palette.Accent,
                        divider = true,
                        onClick = { onSubChange("about") }
                    )
                    ActionRow(
                        glyph = Glyph.Shield,
                        title = stringResource(R.string.settings_device_info),
                        subtitle = "${Build.MANUFACTURER} ${Build.MODEL}",
                        trailing = "Open",
                        trailingColor = Palette.Accent,
                        iconTint = Palette.Accent,
                        divider = false,
                        onClick = { onSubChange("device") }
                    )
                }

                GroupHeader(stringResource(R.string.header_maintenance))
                Group {
                    ActionRow(
                        glyph = Glyph.Trash,
                        title = stringResource(R.string.clean_workspace),
                        subtitle = stringResource(R.string.clean_subtitle),
                        trailing = stringResource(R.string.action_clean),
                        trailingColor = Palette.Muted,
                        iconTint = Palette.Muted,
                        enabled = !busy,
                        divider = false,
                        onClick = onClean
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun AboutScreen(version: String, onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 16.dp)
    ) {
        PageTitle(stringResource(R.string.settings_about), "v$version")
        Spacer(Modifier.height(16.dp))
        SecondaryButton(stringResource(R.string.back), Modifier.fillMaxWidth(), onClick = onBack)
        Spacer(Modifier.height(8.dp))

        GroupHeader(stringResource(R.string.header_target))
        Group {
            InfoRow(stringResource(R.string.label_app), "v$version", divider = false)
        }

        GroupHeader("Credits")
        Group {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                CreditLine("woshigenm", "CVE-2026-99491 original PoC")
                Spacer(Modifier.height(10.dp))
                CreditLine("gsmchen", "CVE-2026-99491 Samsung S25 (SM-S936U) PoC")
                Spacer(Modifier.height(10.dp))
                CreditLine("jonrazta89", "S26U port and app integration")
                Spacer(Modifier.height(10.dp))
                CreditLine("thecaticorn01", "Manager-agnostic KO extraction, Shizuku compatibility fixes, and app redesign")
                Spacer(Modifier.height(10.dp))
                Text("Thank You", textStyle(13f, Palette.Muted, FontWeight.SemiBold))
                Spacer(Modifier.height(4.dp))
                Text(
                    "@fahadalijaved  @wr3cckl3ss  @Vikramaditya015",
                    textStyle(13f, Palette.TextDim, lineHeight = 19f)
                )
                Spacer(Modifier.height(10.dp))
                Text(stringResource(R.string.credits_body), textStyle(12.5f, Palette.Muted2, lineHeight = 18f))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DeviceInfoScreen(
    version: String,
    exploitMode: String,
    selectedProfile: String,
    onBack: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 16.dp)
    ) {
        PageTitle(stringResource(R.string.settings_device_info), "${Build.MANUFACTURER} ${Build.MODEL}")
        Spacer(Modifier.height(16.dp))
        SecondaryButton(stringResource(R.string.back), Modifier.fillMaxWidth(), onClick = onBack)
        Spacer(Modifier.height(8.dp))

        GroupHeader(stringResource(R.string.header_target))
        Group {
            InfoRow(stringResource(R.string.label_device), "${Build.MANUFACTURER} ${Build.MODEL}")
            InfoRow("Codename", Build.DEVICE)
            InfoRow("Product", Build.PRODUCT)
            InfoRow("Hardware", Build.HARDWARE)
            InfoRow(stringResource(R.string.label_android), "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            InfoRow(stringResource(R.string.label_build), Build.DISPLAY)
            InfoRow("Build ID", Build.ID)
            InfoRow("Incremental", Build.VERSION.INCREMENTAL)
            InfoRow(stringResource(R.string.label_kernel), System.getProperty("os.version") ?: stringResource(R.string.unknown))
            InfoRow("ABI", Build.SUPPORTED_ABIS.firstOrNull()?.toString() ?: stringResource(R.string.unknown))
            InfoRow(stringResource(R.string.label_workdir), ExploitController.WORK)
            InfoRow(stringResource(R.string.label_app), "v$version")
            InfoRow(
                "Payload profile",
                "$exploitMode · $selectedProfile",
                divider = false
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

private fun formatLogDate(ms: Long): String =
    java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).format(java.util.Date(ms))

private fun formatLogSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> "%.1f MB".format(bytes / 1048576.0)
}

@Composable
private fun RunLogsScreen(onBack: () -> Unit) {
    var logs by remember { mutableStateOf<List<RunLog>>(emptyList()) }
    var viewing by remember { mutableStateOf<RunLog?>(null) }
    var deleteTarget by remember { mutableStateOf<RunLog?>(null) }

    LaunchedEffect(Unit) {
        logs = withContext(Dispatchers.IO) { ExploitController.listRunLogs() }
    }

    val current = viewing
    if (current != null) {
        RunLogViewerScreen(
            run = current,
            onBack = { viewing = null },
            onDeleteRequest = { deleteTarget = current }
        )
    } else {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 16.dp)
        ) {
            PageTitle(
                stringResource(R.string.settings_run_logs),
                stringResource(R.string.settings_run_logs_subtitle)
            )
            Spacer(Modifier.height(16.dp))
            SecondaryButton(stringResource(R.string.back), Modifier.fillMaxWidth(), onClick = onBack)
            Spacer(Modifier.height(16.dp))
            if (logs.isEmpty()) {
                Group {
                    Text(
                        stringResource(R.string.run_logs_empty),
                        textStyle(14f, Palette.TextDim, lineHeight = 20f),
                        Modifier.padding(20.dp)
                    )
                }
            } else {
                logs.forEach { run ->
                    Group {
                        ActionRow(
                            glyph = Glyph.Terminal,
                            title = run.name,
                            subtitle = "${formatLogSize(run.sizeBytes)} · ${formatLogDate(run.modified)}",
                            trailing = "View",
                            trailingColor = Palette.Accent,
                            iconTint = Palette.Accent,
                            divider = false,
                            onClick = { viewing = run }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    deleteTarget?.let { target ->
        androidx.compose.ui.window.Dialog(onDismissRequest = { deleteTarget = null }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Palette.SurfaceHigh)
                    .padding(20.dp)
            ) {
                Text(stringResource(R.string.log_delete_title), textStyle(20f, Palette.Text, FontWeight.Bold))
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.log_delete_body, target.name),
                    textStyle(14f, Palette.TextDim, lineHeight = 20f)
                )
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton(stringResource(R.string.cancel), Modifier.weight(1f), onClick = { deleteTarget = null })
                    PrimaryButton(
                        stringResource(R.string.log_delete),
                        Modifier.weight(1f),
                        onClick = {
                            ExploitController.deleteRunLog(target.file)
                            deleteTarget = null
                            viewing = null
                            logs = ExploitController.listRunLogs()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RunLogViewerScreen(
    run: RunLog,
    onBack: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    val context = LocalContext.current
    var content by remember(run.file) { mutableStateOf("") }
    LaunchedEffect(run.file) {
        content = withContext(Dispatchers.IO) { ExploitController.readRunLog(run.file) }
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 16.dp)
    ) {
        PageTitle(run.name, "${formatLogSize(run.sizeBytes)} · ${formatLogDate(run.modified)}")
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(stringResource(R.string.back), Modifier.weight(1f), onClick = onBack)
            SecondaryButton(
                stringResource(R.string.copy_log),
                Modifier.weight(1f),
                onClick = { ExploitController.copyRunLog(context, run.file) }
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(
                stringResource(R.string.export),
                Modifier.weight(1f),
                onClick = { ExploitController.exportRunLog(run.file) }
            )
            SecondaryButton(
                stringResource(R.string.log_delete),
                Modifier.weight(1f),
                onClick = onDeleteRequest
            )
        }
        Spacer(Modifier.height(16.dp))
        Group {
            Text(
                content.ifBlank { "(empty log)" },
                textStyle(12f, Palette.Log, family = MonoFamily, lineHeight = 17f),
                Modifier.padding(16.dp)
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun BottomNav(
    useMaterial3: Boolean,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (useMaterial3) {
        NavigationBar(modifier = modifier) {
            NavigationBarItem(
                selected = selected == 0,
                onClick = { onSelect(0) },
                icon = {
                    GlyphIcon(
                        Glyph.Shield,
                        if (selected == 0) Palette.Accent else Palette.Muted,
                        Modifier.size(24.dp)
                    )
                },
                label = { androidx.compose.material3.Text(stringResource(R.string.tab_root)) }
            )
            NavigationBarItem(
                selected = selected == 1,
                onClick = { onSelect(1) },
                icon = {
                    GlyphIcon(
                        Glyph.Info,
                        if (selected == 1) Palette.Accent else Palette.Muted,
                        Modifier.size(24.dp)
                    )
                },
                label = { androidx.compose.material3.Text(stringResource(R.string.tab_settings)) }
            )
        }
        return
    }
    Column(modifier.background(Palette.Surface)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(Palette.Line)
        )
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                glyph = Glyph.Shield,
                label = stringResource(R.string.tab_root),
                selected = selected == 0,
                modifier = Modifier.weight(1f),
                onClick = { onSelect(0) }
            )
            NavItem(
                glyph = Glyph.Info,
                label = stringResource(R.string.tab_settings),
                selected = selected == 1,
                modifier = Modifier.weight(1f),
                onClick = { onSelect(1) }
            )
        }
    }
}

@Composable
private fun NavItem(
    glyph: Glyph,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        DockTab(glyph, label, selected)
    }
}

@Composable
private fun DockTab(glyph: Glyph, label: String, selected: Boolean) {
    GlyphIcon(
        glyph = glyph,
        tint = if (selected) Palette.Accent else Palette.Muted,
        modifier = Modifier.size(22.dp)
    )
    Text(
        label,
        textStyle(
            11f,
            if (selected) Palette.Accent else Palette.Muted,
            if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    )
}

@Composable
private fun ManagerPickerDialog(
    managers: List<SuManager>,
    selected: SuManager?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Palette.SurfaceHigh)
                .padding(20.dp)
        ) {
            Text(stringResource(R.string.dialog_root_manager), textStyle(21f, Palette.Text, FontWeight.Bold))
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.picker_hint),
                textStyle(13f, Palette.Muted)
            )
            Spacer(Modifier.height(16.dp))
            if (managers.isEmpty()) {
                Text(
                    stringResource(R.string.picker_empty),
                    textStyle(14f, Palette.TextDim, lineHeight = 20f)
                )
            } else {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    managers.forEachIndexed { index, manager ->
                        val current = manager.packageName == selected?.packageName
                        ActionRow(
                            glyph = if (current) Glyph.Check else Glyph.Shield,
                            title = manager.label,
                            subtitle = manager.packageName,
                            trailing = if (current) stringResource(R.string.selected) else null,
                            trailingColor = Palette.Success,
                            iconTint = if (current) Palette.Success else Palette.Accent,
                            divider = index != managers.lastIndex,
                            onClick = { onSelect(manager.packageName) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            SecondaryButton(stringResource(R.string.close), Modifier.fillMaxWidth(), onClick = onDismiss)
        }
    }
}

@Composable
private fun SimplePickerDialog(
    title: String,
    subtitle: String,
    items: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Palette.Surface)
                .padding(20.dp)
        ) {
            Text(title, textStyle(22f, Palette.Text, FontWeight.Bold))
            Spacer(Modifier.height(4.dp))
            Text(subtitle, textStyle(13f, Palette.Muted))
            Spacer(Modifier.height(14.dp))
            items.forEach { (key, label) ->
                val isSelected = key == selected
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) Palette.Accent.copy(alpha = 0.12f) else Color.Transparent)
                        .clickable { onSelect(key) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(label, textStyle(14f, if (isSelected) Palette.Accent else Palette.Text, FontWeight.Medium))
                    }
                    if (isSelected) {
                        Text("✓", textStyle(16f, Palette.Accent, FontWeight.Bold))
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            Spacer(Modifier.height(8.dp))
            SecondaryButton("Close", Modifier.fillMaxWidth(), onClick = onDismiss)
        }
    }
}

@Composable
private fun DisclaimerDialog(
    countdown: Int,
    onAccept: () -> Unit,
    onClose: () -> Unit
) {
    val scroll = rememberScrollState()
    var reachedBottom by remember { mutableStateOf(false) }
    LaunchedEffect(scroll.value, scroll.maxValue) {
        if (scroll.maxValue > 0 && scroll.value >= scroll.maxValue - 20) reachedBottom = true
    }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(350)
        if (scroll.maxValue == 0) reachedBottom = true
    }
    val canAccept = countdown <= 0 && reachedBottom

    Dialog(
        onDismissRequest = { /* must choose */ },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Palette.Surface)
                .padding(20.dp)
        ) {
            Column {
                Text("⚠ DISCLAIMER — USE AT YOUR OWN RISK", textStyle(16f, Palette.Danger, FontWeight.Bold, lineHeight = 22f))
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Palette.SurfaceHigh)
                        .padding(12.dp)
                ) {
                    Column(Modifier.verticalScroll(scroll)) {
                        Text(
                            "Proceed at your own risk. I am not responsible for any device damage, data loss, bootloops, or bricked devices resulting from the use or misuse of these methods.\n\n" +
                            "Rooting Methods\n\n" +
                            "- If one rooting method fails, try the alternative method. Compatibility may vary depending on your device configuration and firmware version.\n" +
                            "- The Patching Zombie method may still successfully grant root access, even if another method fails.\n\n" +
                            "Important — Parked Status\n\n" +
                            "If your device shows as PARKED, check your root manager to verify whether root access is functioning.\n\n" +
                            "- Root working: If root access is working in your root manager, no further action is needed.\n" +
                            "- Root not working: Switch to the CVE method and try again.\n\n" +
                            "Final Reminder\n\n" +
                            "Always follow the instructions carefully and back up your important data before proceeding.\n\n" +
                            "Your device, your responsibility. Proceed with caution!\n\n" +
                            "1Root",
                            textStyle(13.5f, Palette.TextDim, lineHeight = 20f)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("↓ Scroll to bottom to continue", textStyle(11.5f, Palette.Muted2, FontWeight.Medium))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    when {
                        countdown > 0 && !reachedBottom -> "Wait ${countdown}s and scroll to bottom"
                        countdown > 0 -> "Wait ${countdown}s..."
                        !reachedBottom -> "Scroll to bottom to enable ACCEPT"
                        else -> "You may continue"
                    },
                    textStyle(11.5f, if (canAccept) Palette.Success else Palette.Warn, FontWeight.Medium)
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton("CLOSE", Modifier.weight(1f), onClick = onClose)
                    PrimaryButton(
                        when {
                            countdown > 0 -> "ACCEPT (${countdown}s)"
                            !reachedBottom -> "ACCEPT"
                            else -> "ACCEPT"
                        },
                        Modifier.weight(1f),
                        enabled = canAccept,
                        onClick = onAccept
                    )
                }
            }
        }
    }
}

private fun profileBuildTag(key: String): String? {
    if (key == "auto" || key.isBlank()) return null
    // strip trailing -4k/-16k etc
    val base = key.replace(Regex("-\\d+k$"), "")
    // for generic GKI key like 6.1.162-android14-11 (no build token), return null
    if (!base.contains("ab") && !base.contains("-user-") && !base.contains("-34343818-")) return null
    val tag = base.takeLast(4)
    return if (tag.length == 4) tag.uppercase() else null
}

private data class ProfileOption(
    val key: String,
    val family: String,
    val model: String,
    val android: String,
    val kernel: String,
    val verified: Boolean?,
    val isNew: Boolean = false,
    val note: String? = null
)

@Composable
private fun ProfilePickerDialog(
    exploitMode: String,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val profiles = when (exploitMode) {
        "99491" -> listOf(
            ProfileOption("auto", "Auto", "Auto-detect", "-", "Match device kernel", null),
            ProfileOption("6.1.162-android14-11", "A55 / GKI", "SM-A556E", "Android 14", "[6.1.162-android14-11]", false),
            ProfileOption("6.1.162-android14-11-abX230XXS8CZL2", "Tab A11+", "SM-X230 (Wi-Fi)", "Android 14", "[6.1.162-android14-11-abX230XXS8CZL2]", false, true),
            ProfileOption("6.1.162-android14-11-abX920XXSBEZK3", "Tab S10 Ultra", "SM-X920 (Wi-Fi)", "Android 14", "[6.1.162-android14-11-abX920XXSBEZK3]", false, true),
            ProfileOption("6.1.162-android14-11-34343818-abS921USQU6EZIF", "S24", "SM-S921U", "Android 14 (One UI 6.1)", "[6.1.162-android14-11-34343818-abS921USQU6EZIF]", false, true, "⚠ UNVERIFIED (6.1.162). May fail/panic."),
            ProfileOption("6.1.162-android14-11-34343818-abS921USQS6EZK1", "S24", "SM-S921U", "Android 14 (One UI 6.1)", "[6.1.162-android14-11-34343818-abS921USQS6EZK1]", false, true, "⚠ UNVERIFIED (6.1.162). May fail/panic."),
            ProfileOption("6.1.162-android14-11-34343818-abS928BXXS6EZK1", "S24 Ultra", "SM-S928B", "Android 14", "[6.1.162-android14-11-34343818-abS928BXXS6EZK1]", false, true),
            ProfileOption("6.1.162-android14-11-34343818-abS928BXXU6EZIF", "S24 Ultra", "SM-S928B", "Android 14", "[6.1.162-android14-11-34343818-abS928BXXU6EZIF]", false, true),
            ProfileOption("5.15.197-android13-8-34343818-abS9110ZHS8GZK4", "S23", "SM-S9110", "Android 13", "[5.15.197-android13-8-34343818-abS9110ZHS8GZK4]", false, true, "⚠ EXPERIMENTAL/UNVERIFIED (5.15). May panic/fail."),
            ProfileOption("6.6.118-android15-8-34442516-user-abA366EXXSDDZK4-4k", "A36", "SM-A366E (A366EXXSDDZK4)", "Android 15", "[6.6.118-android15-8-34442516-user-abA366EXXSDDZK4-4k]", false),
            ProfileOption("6.6.118-android15-8-34442516-user-abA366BXXSDDZK4-4k", "A36", "SM-A366B", "Android 15 (One UI 7)", "[6.6.118-android15-8-34442516-user-abA366BXXSDDZK4-4k]", false, true, "⚠ UNVERIFIED (6.6.118). May fail/panic."),
            ProfileOption("6.12.69-android16-6-abA165FXXSCEZL2-4k", "A16", "SM-A165F", "Android 16", "[6.12.69-android16-6-abA165FXXSCEZL2-4k]", false, true),
            ProfileOption("6.12.69-android16-6-abA245FXXSEGZK2-4k", "A24", "SM-A245F", "Android 16", "[6.12.69-android16-6-abA245FXXSEGZK2-4k]", false, true, "⚠ UNVERIFIED (6.12.69). May fail/panic."),
            ProfileOption("6.6.127-android15-8-abogkiS741USQS4AZL3-4k", "S24 FE", "SM-S741U", "Android 15 (One UI 8)", "[6.6.127-android15-8-abogkiS741USQS4AZL3-4k]", false),
            ProfileOption("6.6.77-android15-8-31998796-abogkiS938BXXU5BYI3-4k", "S25 Ultra", "SM-S938B", "Android 15 (One UI 7)", "[6.6.77-android15-8-31998796-abogkiS938BXXU5BYI3-4k]", false, true, "⚠ UNVERIFIED (6.6.77). May fail/panic."),
            ProfileOption("6.6.127-android15-8-p51d15ae-abogkiS938BXXSEDZL1-4k", "S25 Ultra", "SM-S938B", "Android 15 (One UI 7)", "[6.6.127-android15-8-p51d15ae-abogkiS938BXXSEDZL1-4k]", false, true, "⚠ UNVERIFIED (6.6.127). May fail/panic."),
            ProfileOption("6.6.127-android15-8-p33f4ffe-abogkiS938BXXUCDZIF-4k", "S25 Ultra", "SM-S938B", "Android 15 (One UI 7)", "[6.6.127-android15-8-p33f4ffe-abogkiS938BXXUCDZIF-4k]", false, true, "⚠ UNVERIFIED (6.6.127). May fail/panic."),
            ProfileOption("6.6.127-android15-8-pe50fe77-abogkiS936USQSEDZK6-4k", "S25+", "SM-S936U", "Android 15 (One UI 7)", "[6.6.127-android15-8-pe50fe77-abogkiS936USQSEDZK6-4k]", false, true, "⚠ UNVERIFIED (6.6.127). May fail/panic."),
            ProfileOption("6.12.58-android16-6-p3cde1d4-abogkiF971BXXS5AZL5-4k", "Z Fold", "SM-F971B", "Android 16", "[6.12.58-android16-6-p3cde1d4-abogkiF971BXXS5AZL5-4k]", false, true),
            ProfileOption("6.12.58-android16-6-p3cde1d4-abogkiF971USQS5AZL7-4k", "Z Fold", "SM-F971U", "Android 16", "[6.12.58-android16-6-p3cde1d4-abogkiF971USQS5AZL7-4k]", false, true),
            ProfileOption("6.12.58-android16-6-p3cde1d4-abogkiF976BXXS5AZL5-4k", "Z Fold", "SM-F976B", "Android 16", "[6.12.58-android16-6-p3cde1d4-abogkiF976BXXS5AZL5-4k]", true, true),
            ProfileOption("6.12.69-android16-6-pef2bbf9-abogkiS942BXXU7ZZLC-4k", "S26", "SM-S942B", "Android 16", "[6.12.69-android16-6-pef2bbf9-abogkiS942BXXU7ZZLC-4k]", false),
            ProfileOption("6.12.69-android16-6-pc8e829d-abogkiS942BXXS7BZL3-4k", "S26", "SM-S942B", "Android 16", "[6.12.69-android16-6-pc8e829d-abogkiS942BXXS7BZL3-4k]", false, true),
            ProfileOption("6.12.69-android16-6-p84ec37b-abogkiS942USQS7BZL5-4k", "S26", "SM-S942U / S942U1", "Android 16", "[6.12.69-android16-6-p84ec37b-abogkiS942USQS7BZL5-4k]", false, true, "Uses S942U BZL5 profile. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS942USQU7ZZLF-4k", "S26", "SM-S942U / S942U1", "Android 17 (One UI 9.5 Beta 3 Hotfix)", "[6.12.69-android16-6-p79489ee-abogkiS942USQU7ZZLF-4k]", false, true, "PWND · Beta 3 Hotfix (ZZLF). Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-pef2bbf9-abogkiS947BXXU7ZZLF-4k", "S26+", "SM-S947B", "Android 17 (One UI 9.5 Beta 3 Hotfix)", "[6.12.69-android16-6-pef2bbf9-abogkiS947BXXU7ZZLF-4k]", false, true, "PWND · Beta 3 Hotfix (ZZLF). Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-pef2bbf9-abogkiS947BXXU7ZZLC-4k", "S26+", "SM-S947B", "Android 17 (One UI 9.5 Beta 3)", "[6.12.69-android16-6-pef2bbf9-abogkiS947BXXU7ZZLC-4k]", false),
            ProfileOption("6.12.69-android16-6-p84ec37b-abogkiS947USQS7BZL5-4k", "S26+", "SM-S947U / S947U1", "Android 16", "[6.12.69-android16-6-p84ec37b-abogkiS947USQS7BZL5-4k]", false, true, "Uses S947U BZL5 profile. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS947USQU7ZZLF-4k", "S26+", "SM-S947U / S947U1", "Android 17 (One UI 9.5 Beta 3 Hotfix)", "[6.12.69-android16-6-p79489ee-abogkiS947USQU7ZZLF-4k]", false, true, "PWND · Beta 3 Hotfix (ZZLF). Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p84ec37b-abogkiS948BXXS7BZL3-4k", "S26 Ultra", "SM-S948B", "Android 16 (One UI 9.0)", "[6.12.69-android16-6-p84ec37b-abogkiS948BXXS7BZL3-4k]", true, false, "99491 verified on device."),
            ProfileOption("6.12.69-android16-6-pb4d3caf-abogkiS948BXXS4BZIG-4k", "S26 Ultra", "SM-S948B", "Android 16", "[6.12.69-android16-6-pb4d3caf-abogkiS948BXXS4BZIG-4k]", false, true, "⚠ UNVERIFIED (6.12.69). May fail/panic."),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS948BXXU7ZZLC-4k", "S26 Ultra", "SM-S948B", "Android 17 (One UI 9.5 Beta 3)", "[6.12.69-android16-6-p79489ee-abogkiS948BXXU7ZZLC-4k]", true),
            ProfileOption("6.12.69-android16-6-pb4d3caf-abogkiS948BXXS4BZIG-4k", "S26 Ultra", "SM-S948B", "Android 16", "[6.12.69-android16-6-pb4d3caf-abogkiS948BXXS4BZIG-4k]", false, true, "⚠ UNVERIFIED (6.12.69). May fail/panic."),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS948BXXU7ZZLF-4k", "S26 Ultra", "SM-S948B", "Android 17 (One UI 9.5 Beta 3 Hotfix)", "[6.12.69-android16-6-p79489ee-abogkiS948BXXU7ZZLF-4k]", false, true, "PWND · Beta 3 Hotfix (ZZLF). Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p84ec37b-abogkiS948NKSS7BZL5-4k", "S26 Ultra", "SM-S948N", "Android 16", "[6.12.69-android16-6-p84ec37b-abogkiS948NKSS7BZL5-4k]", false, true),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS948NKSU7ZZLF-4k", "S26 Ultra", "SM-S948N", "Android 17 (One UI 9.5 Beta 3 Hotfix)", "[6.12.69-android16-6-p79489ee-abogkiS948NKSU7ZZLF-4k]", false, true, "PWND · Beta 3 Hotfix (ZZLF). Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p84ec37b-abogkiS948USQS7BZL3-4k", "S26 Ultra", "SM-S948U / S948U1", "Android 16", "[6.12.69-android16-6-p84ec37b-abogkiS948USQS7BZL3-4k]", false, true, "Uses S948U BZL3 profile. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p84ec37b-abogkiS948USQS7BZL5-4k", "S26 Ultra", "SM-S948U / S948U1", "Android 17 (One UI 9.0)", "[6.12.69-android16-6-p84ec37b-abogkiS948USQS7BZL5-4k]", true, false, "Uses S948U BZL5 profile. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS948USQU7ZZLC-4k", "S26 Ultra", "SM-S948U / S948U1", "Android 17 (One UI 9.5 Beta 3)", "[6.12.69-android16-6-p79489ee-abogkiS948USQU7ZZLC-4k]", true, false, "Uses S948U ZZLC profile. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS948USQU7ZZLF-4k", "S26 Ultra", "SM-S948U / S948U1", "Android 17 (One UI 9.5 Beta 3 Hotfix)", "[6.12.69-android16-6-p79489ee-abogkiS948USQU7ZZLF-4k]", true, true, "PWND · Beta 3 Hotfix (ZZLF). Verified both CVEs."),
        )
        else -> listOf(
            ProfileOption("auto", "Auto", "Auto-detect", "-", "Match device kernel", null),
            ProfileOption("6.1.162-android14-11", "A55 / GKI", "SM-A556E / A566x", "Android 14", "[6.1.162-android14-11]", true),
            ProfileOption("6.1.162-android14-11-abX230XXS8CZL2", "Tab A11+", "SM-X230 (Wi-Fi)", "Android 14", "[6.1.162-android14-11-abX230XXS8CZL2]", false, true),
            ProfileOption("6.1.162-android14-11-abX920XXSBEZK3", "Tab S10 Ultra", "SM-X920 (Wi-Fi)", "Android 14", "[6.1.162-android14-11-abX920XXSBEZK3]", false, true),
            ProfileOption("6.1.162-android14-11-34343818-abS921USQU6EZIF", "S24", "SM-S921U", "Android 14 (One UI 6.1)", "[6.1.162-android14-11-34343818-abS921USQU6EZIF]", false, true, "⚠ UNVERIFIED (6.1.162). May fail/panic."),
            ProfileOption("6.1.162-android14-11-34343818-abS921USQS6EZK1", "S24", "SM-S921U", "Android 14 (One UI 6.1)", "[6.1.162-android14-11-34343818-abS921USQS6EZK1]", false, true, "⚠ UNVERIFIED (6.1.162). May fail/panic."),
            ProfileOption("6.1.162-android14-11-34343818-abS928BXXS6EZK1", "S24 Ultra", "SM-S928B", "Android 14", "[6.1.162-android14-11-34343818-abS928BXXS6EZK1]", false, true),
            ProfileOption("6.1.162-android14-11-34343818-abS928BXXU6EZIF", "S24 Ultra", "SM-S928B", "Android 14", "[6.1.162-android14-11-34343818-abS928BXXU6EZIF]", false, true),
            ProfileOption("5.15.197-android13-8-34343818-abS9110ZHS8GZK4", "S23", "SM-S9110", "Android 13", "[5.15.197-android13-8-34343818-abS9110ZHS8GZK4]", false, true, "⚠ EXPERIMENTAL/UNVERIFIED (5.15). May panic/fail."),
            ProfileOption("6.6.127-android15-8-abA566BXXUEDZJ1-4k", "A56", "SM-A566B", "Android 15 (One UI 8)", "[6.6.127-android15-8-abA566BXXUEDZJ1-4k]", true),
            ProfileOption("6.6.127-android15-8-abogkiS741USQS4AZL3-4k", "S24 FE", "SM-S741U", "Android 15 (One UI 8)", "[6.6.127-android15-8-abogkiS741USQS4AZL3-4k]", true),
            ProfileOption("6.6.77-android15-8-31998796-abogkiS938BXXU5BYI3-4k", "S25 Ultra", "SM-S938B", "Android 15 (One UI 7)", "[6.6.77-android15-8-31998796-abogkiS938BXXU5BYI3-4k]", false, true, "⚠ UNVERIFIED (6.6.77). May fail/panic."),
            ProfileOption("6.6.127-android15-8-p51d15ae-abogkiS938BXXSEDZL1-4k", "S25 Ultra", "SM-S938B", "Android 15 (One UI 7)", "[6.6.127-android15-8-p51d15ae-abogkiS938BXXSEDZL1-4k]", false, true),
            ProfileOption("6.6.127-android15-8-p33f4ffe-abogkiS938BXXUCDZIF-4k", "S25 Ultra", "SM-S938B", "Android 15 (One UI 7)", "[6.6.127-android15-8-p33f4ffe-abogkiS938BXXUCDZIF-4k]", false, true, "⚠ UNVERIFIED (6.6.127). May fail/panic."),
            ProfileOption("6.6.127-android15-8-pe50fe77-abogkiS936USQSEDZK6-4k", "S25+", "SM-S936U", "Android 15 (One UI 7)", "[6.6.127-android15-8-pe50fe77-abogkiS936USQSEDZK6-4k]", false, true, "⚠ UNVERIFIED (6.6.127). May fail/panic."),
            ProfileOption("6.6.118-android15-8-34442516-user-abA366BXXSDDZK4-4k", "A36", "SM-A366B", "Android 15 (One UI 7)", "[6.6.118-android15-8-34442516-user-abA366BXXSDDZK4-4k]", false, true),
            ProfileOption("6.12.69-android16-6-abA165FXXSCEZL2-4k", "A16", "SM-A165F", "Android 16", "[6.12.69-android16-6-abA165FXXSCEZL2-4k]", false, true),
            ProfileOption("6.12.69-android16-6-abA245FXXSEGZK2-4k", "A24", "SM-A245F", "Android 16", "[6.12.69-android16-6-abA245FXXSEGZK2-4k]", false, true),
            ProfileOption("6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k", "S26 Ultra", "SM-S948 (S26U)", "Android 16", "[6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k]", false),
            ProfileOption("6.12.58-android16-6-p3cde1d4-abogkiF971BXXS5AZL5-4k", "Z Fold", "SM-F971B", "Android 16", "[6.12.58-android16-6-p3cde1d4-abogkiF971BXXS5AZL5-4k]", false, true),
            ProfileOption("6.12.58-android16-6-p3cde1d4-abogkiF971USQS5AZL7-4k", "Z Fold", "SM-F971U", "Android 16", "[6.12.58-android16-6-p3cde1d4-abogkiF971USQS5AZL7-4k]", false, true),
            ProfileOption("6.12.58-android16-6-p3cde1d4-abogkiF976BXXS5AZL5-4k", "Z Fold", "SM-F976B", "Android 16", "[6.12.58-android16-6-p3cde1d4-abogkiF976BXXS5AZL5-4k]", false, true, "⚠ Reported: 98260 kernel panic on this build (99491 root works). Use 99491."),
            ProfileOption("6.12.69-android16-6-p84ec37b-abogkiS942USQS7BZL5-4k", "S26", "SM-S942U / S942U1", "Android 16", "[6.12.69-android16-6-p84ec37b-abogkiS942USQS7BZL5-4k]", false, true, "Uses S942U BZL5 profile. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS942USQU7ZZLF-4k", "S26", "SM-S942U / S942U1", "Android 17 (One UI 9.5 Beta 3 Hotfix)", "[6.12.69-android16-6-p79489ee-abogkiS942USQU7ZZLF-4k]", true, true, "PWND · Beta 3 Hotfix (ZZLF). 98260 verified. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p84ec37b-abogkiS947USQS7BZL5-4k", "S26+", "SM-S947U / S947U1", "Android 16", "[6.12.69-android16-6-p84ec37b-abogkiS947USQS7BZL5-4k]", false, true, "Uses S947U BZL5 profile. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS947USQU7ZZLF-4k", "S26+", "SM-S947U / S947U1", "Android 17 (One UI 9.5 Beta 3 Hotfix)", "[6.12.69-android16-6-p79489ee-abogkiS947USQU7ZZLF-4k]", true, true, "PWND · Beta 3 Hotfix (ZZLF). 98260 verified. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-pef2bbf9-abogkiS947BXXU7ZZLF-4k", "S26+", "SM-S947B", "Android 17 (One UI 9.5 Beta 3 Hotfix)", "[6.12.69-android16-6-pef2bbf9-abogkiS947BXXU7ZZLF-4k]", false, true, "PWND · Beta 3 Hotfix (ZZLF). Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p964381c-abogkiS948USQU6ZZKU-4k", "S26 Ultra", "SM-S948U1", "Android 16", "[6.12.69-android16-6-p964381c-abogkiS948USQU6ZZKU-4k]", false),
            ProfileOption("6.12.69-android16-6-p84ec37b-abogkiS948NKSS7BZL5-4k", "S26 Ultra", "SM-S948N", "Android 16", "[6.12.69-android16-6-p84ec37b-abogkiS948NKSS7BZL5-4k]", false, true),
            ProfileOption("6.12.69-android16-6-pb4d3caf-abogkiS948BXXS4BZIG-4k", "S26 Ultra", "SM-S948B", "Android 16", "[6.12.69-android16-6-pb4d3caf-abogkiS948BXXS4BZIG-4k]", false, true, "⚠ UNVERIFIED (6.12.69). May fail/panic."),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS948BXXU7ZZLF-4k", "S26 Ultra", "SM-S948B", "Android 17 (One UI 9.5 Beta 3 Hotfix)", "[6.12.69-android16-6-p79489ee-abogkiS948BXXU7ZZLF-4k]", true, true, "PWND · Beta 3 Hotfix (ZZLF). 98260 verified. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS948NKSU7ZZLF-4k", "S26 Ultra", "SM-S948N", "Android 17 (One UI 9.5 Beta 3 Hotfix)", "[6.12.69-android16-6-p79489ee-abogkiS948NKSU7ZZLF-4k]", true, true, "PWND · Beta 3 Hotfix (ZZLF). 98260 verified. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p84ec37b-abogkiS948USQS7BZL3-4k", "S26 Ultra", "SM-S948U / S948U1", "Android 16", "[6.12.69-android16-6-p84ec37b-abogkiS948USQS7BZL3-4k]", false, true, "Uses S948U BZL3 profile. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p84ec37b-abogkiS948USQS7BZL5-4k", "S26 Ultra", "SM-S948U / S948U1", "Android 16", "[6.12.69-android16-6-p84ec37b-abogkiS948USQS7BZL5-4k]", false, true, "Uses S948U BZL5 profile. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS948USQU7ZZLC-4k", "S26 Ultra", "SM-S948U / S948U1", "Android 17 (One UI 9.5 Beta 3)", "[6.12.69-android16-6-p79489ee-abogkiS948USQU7ZZLC-4k]", true, false, "Uses S948U ZZLC profile. Use only if same uname -r/build."),
            ProfileOption("6.12.69-android16-6-p79489ee-abogkiS948USQU7ZZLF-4k", "S26 Ultra", "SM-S948U / S948U1", "Android 17 (One UI 9.5 Beta 3 Hotfix)", "[6.12.69-android16-6-p79489ee-abogkiS948USQU7ZZLF-4k]", true, true, "PWND · Beta 3 Hotfix (ZZLF). Verified both CVEs."),
        )
    }
    val detected = detectAutoProfile(exploitMode)
    val orderedProfiles = run {
        val auto = profiles.firstOrNull { it.key == "auto" }
        val detectedRow = profiles.firstOrNull { it.key == detected.key && it.key != "auto" }
        val rest = profiles.filter { it.key != "auto" && it.key != detected.key }
        listOfNotNull(auto, detectedRow) + rest
    }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Palette.Surface)
                .padding(18.dp)
        ) {
            Text("Profile", textStyle(22f, Palette.Text, FontWeight.Bold))
            Spacer(Modifier.height(4.dp))
            Text(
                if (exploitMode == "99491") "CVE-2026-99491 (Wacom) profiles · auto-detect recommended"
                else "CVE-2026-98260 profiles · auto-detect recommended",
                textStyle(12f, Palette.Muted)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Detected: ${detected.label}" + if (detected.key != null) when (detected.verified) {
                    true -> "  ✓ verified"
                    false -> "  ✕ not verified"
                    null -> ""
                } else "",
                textStyle(11f, if (detected.key != null) Palette.Accent else Palette.Warn, FontWeight.Medium, lineHeight = 15f)
            )
            Spacer(Modifier.height(10.dp))

            @Composable
            fun ProfileRow(p: ProfileOption, indent: Boolean = false) {
                val isSelected = p.key == selected
                val isDetected = detected.key != null && p.key == detected.key
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = if (indent) 14.dp else 0.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when {
                                isSelected -> Palette.Accent.copy(alpha = 0.10f)
                                isDetected -> Palette.Success.copy(alpha = 0.07f)
                                else -> Color.Transparent
                            }
                        )
                        .clickable { onSelect(p.key) }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        when (p.verified) {
                            true -> "✓"
                            false -> "✕"
                            null -> "•"
                        },
                        textStyle(16f, when (p.verified) {
                            true -> Palette.Success
                            false -> Palette.Danger
                            null -> Palette.Accent
                        }, FontWeight.Bold),
                        modifier = Modifier.padding(top = 1.dp, end = 10.dp)
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            "${p.family} · ${p.model}",
                            textStyle(13f, if (isSelected) Palette.Accent else Palette.Text, FontWeight.SemiBold)
                        )
                        val buildTag = profileBuildTag(p.key)
                        val androidTag = Regex("Android\\s*(\\d+)").find(p.android)?.groupValues?.get(1)?.let { "A$it" }
                        val oneUiTag = Regex("One UI\\s*([0-9.]+(?:\\s*Beta\\s*\\d+)?)", RegexOption.IGNORE_CASE).find(p.android)?.groupValues?.get(1)?.let { "UI$it" }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (buildTag != null) {
                                val pulse = rememberInfiniteTransition(label = "tagPulse")
                                val glow by pulse.animateFloat(
                                    initialValue = 0.55f,
                                    targetValue = 1f,
                                    animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                                    label = "tagGlow"
                                )
                                val tagColor = when {
                                    buildTag.endsWith("ZL5") || buildTag.endsWith("ZL3") -> Color(0xFF38BDF8)
                                    buildTag.endsWith("ZLC") -> Color(0xFFA78BFA)
                                    buildTag.endsWith("ZK4") || buildTag.endsWith("ZK1") -> Color(0xFFF59E0B)
                                    buildTag.endsWith("ZL2") -> Color(0xFF34D399)
                                    else -> Palette.Accent
                                }
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(tagColor.copy(alpha = 0.14f * glow + 0.06f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(buildTag, textStyle(9f, tagColor.copy(alpha = 0.75f + 0.25f * glow), FontWeight.Bold, letterSpacing = 0.4f))
                                }
                                Spacer(Modifier.width(4.dp))
                            }
                            if (androidTag != null) {
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF22C55E).copy(alpha = 0.14f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(androidTag, textStyle(9f, Color(0xFF4ADE80), FontWeight.Bold, letterSpacing = 0.3f))
                                }
                                Spacer(Modifier.width(4.dp))
                            }
                            if (oneUiTag != null) {
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFF472B6).copy(alpha = 0.14f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(oneUiTag, textStyle(9f, Color(0xFFF9A8D4), FontWeight.Bold, letterSpacing = 0.3f))
                                }
                                Spacer(Modifier.width(4.dp))
                            }
                            if (p.family.contains("Tab", ignoreCase = true) || p.model.contains("Tab", ignoreCase = true)) {
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF06B6D4).copy(alpha = 0.14f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("TAB", textStyle(9f, Color(0xFF67E8F9), FontWeight.Bold, letterSpacing = 0.3f))
                                }
                                Spacer(Modifier.width(4.dp))
                            }
                            if (p.note?.contains("PWND", ignoreCase = true) == true || p.kernel.contains("ZZLF")) {
                                val pulseX = rememberInfiniteTransition(label = "pwndPulse")
                                val glowX by pulseX.animateFloat(
                                    initialValue = 0.35f,
                                    targetValue = 1f,
                                    animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                                    label = "pwndGlow"
                                )
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFEF4444).copy(alpha = 0.18f * glowX + 0.08f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("PWND", textStyle(9f, Color(0xFFFCA5A5).copy(alpha = 0.75f + 0.25f * glowX), FontWeight.Bold, letterSpacing = 0.4f))
                                }
                                Spacer(Modifier.width(4.dp))
                            }
                            if (p.isNew) {
                                val pulseN = rememberInfiniteTransition(label = "newPulse")
                                val glowN by pulseN.animateFloat(
                                    initialValue = 0.45f,
                                    targetValue = 1f,
                                    animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                                    label = "newGlow"
                                )
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Palette.Accent.copy(alpha = 0.14f * glowN + 0.06f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("NEW", textStyle(9f, Palette.Accent.copy(alpha = 0.7f + 0.3f * glowN), FontWeight.Bold, letterSpacing = 0.4f))
                                }
                                Spacer(Modifier.width(4.dp))
                            }
                            if (isDetected) {
                                Text("DETECTED", textStyle(9f, Palette.Success, FontWeight.Bold, letterSpacing = 0.4f))
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(p.android, textStyle(11f, Palette.Muted))
                        Text(p.kernel, textStyle(10f, Palette.Muted2, family = MonoFamily, lineHeight = 13f))
                        if (p.note != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(p.note, textStyle(10f, Palette.Warn, FontWeight.SemiBold, lineHeight = 13f))
                        }
                    }
                    if (isSelected) {
                        Text("●", textStyle(10f, Palette.Accent, FontWeight.Bold), modifier = Modifier.padding(start = 8.dp, top = 4.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
            }

            val autoRow = profiles.firstOrNull { it.key == "auto" }
            val detectedRow = profiles.firstOrNull { it.key == detected.key && it.key != "auto" }
            val rest = profiles.filter { it.key != "auto" && it.key != detected.key }
            val tablets = rest.filter { it.family.contains("Tab", ignoreCase = true) || it.model.contains("Tab", ignoreCase = true) }
            val phones = rest.filterNot { it.family.contains("Tab", ignoreCase = true) || it.model.contains("Tab", ignoreCase = true) }
            val phoneGroups = linkedMapOf<String, MutableList<ProfileOption>>()
            phones.forEach { p -> phoneGroups.getOrPut(p.family) { mutableListOf() }.add(p) }

            val expanded = remember { mutableStateOf(mapOf<String, Boolean>()) }
            fun isExpanded(name: String, items: List<ProfileOption>): Boolean {
                val hasSelected = items.any { it.key == selected }
                val hasDetected = detected.key != null && items.any { it.key == detected.key }
                return expanded.value[name] ?: (hasSelected || hasDetected)
            }
            fun toggleExpanded(name: String, items: List<ProfileOption>) {
                val current = isExpanded(name, items)
                expanded.value = expanded.value.toMutableMap().apply { put(name, !current) }
            }

            Column(Modifier.verticalScroll(rememberScrollState())) {
                autoRow?.let { ProfileRow(it) }
                detectedRow?.let { ProfileRow(it) }

                if (tablets.isNotEmpty()) {
                    val name = "Tablets"
                    val open = isExpanded(name, tablets)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF06B6D4).copy(alpha = 0.10f))
                            .clickable { toggleExpanded(name, tablets) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (open) "📂" else "📁", textStyle(15f, Palette.Text))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Tablets", textStyle(14f, Color(0xFF67E8F9), FontWeight.Bold))
                            Text("${tablets.size} profile${if (tablets.size == 1) "" else "s"} · separate folder", textStyle(10.5f, Palette.Muted))
                        }
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF06B6D4).copy(alpha = 0.16f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) { Text("TAB", textStyle(9f, Color(0xFF67E8F9), FontWeight.Bold)) }
                        Spacer(Modifier.width(8.dp))
                        Text(if (open) "▾" else "▸", textStyle(14f, Palette.Muted))
                    }
                    if (open) {
                        Spacer(Modifier.height(4.dp))
                        tablets.forEach { ProfileRow(it, indent = true) }
                    }
                }

                if (phoneGroups.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text("PHONE FAMILIES", textStyle(10f, Palette.Muted2, FontWeight.Bold, letterSpacing = 1.1f), modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
                }

                phoneGroups.forEach { (family, items) ->
                    val open = isExpanded(family, items)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Palette.SurfaceHigh.copy(alpha = 0.75f))
                            .clickable { toggleExpanded(family, items) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (open) "▾" else "▸", textStyle(13f, Palette.Accent, FontWeight.Bold))
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(family, textStyle(13.5f, Palette.Text, FontWeight.SemiBold))
                            Text("${items.size} profile${if (items.size == 1) "" else "s"}", textStyle(10.5f, Palette.Muted))
                        }
                        if (items.any { it.isNew }) {
                            Box(
                                Modifier.clip(RoundedCornerShape(6.dp)).background(Palette.Accent.copy(alpha = 0.14f)).padding(horizontal = 6.dp, vertical = 2.dp)
                            ) { Text("NEW", textStyle(9f, Palette.Accent, FontWeight.Bold)) }
                            Spacer(Modifier.width(6.dp))
                        }
                        Text("${items.size}", textStyle(11f, Palette.Muted2, FontWeight.Medium))
                    }
                    if (open) {
                        Spacer(Modifier.height(4.dp))
                        items.forEach { ProfileRow(it, indent = true) }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            SecondaryButton("Close", Modifier.fillMaxWidth(), onClick = onDismiss)
        }
    }
}

@Composable
private fun ConfirmCleanDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Palette.SurfaceHigh)
                .padding(20.dp)
        ) {
            Text(stringResource(R.string.clean_dialog_title), textStyle(21f, Palette.Text, FontWeight.Bold))
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.clean_dialog_body, ExploitController.WORK),
                textStyle(14f, Palette.TextDim, lineHeight = 20f)
            )
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(stringResource(R.string.cancel), Modifier.weight(1f), onClick = onDismiss)
                PrimaryButton(stringResource(R.string.action_clean), Modifier.weight(1f), onClick = onConfirm)
            }
        }
    }
}

@Composable
private fun OutcomeDialog(
    outcome: RunOutcome,
    autoSoftReboot: Boolean,
    onDismiss: () -> Unit,
    onOpenKernelSu: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Palette.SurfaceHigh)
                    .padding(20.dp)
            ) {
                val accent = when (outcome) {
                    RunOutcome.ROOTED -> Palette.Success
                    RunOutcome.PARKED -> Palette.Warn
                    RunOutcome.FAILED -> Palette.Danger
                }
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    GlyphIcon(
                        if (outcome == RunOutcome.ROOTED) Glyph.Check else Glyph.Warning,
                        accent,
                        Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    when (outcome) {
                        RunOutcome.ROOTED -> stringResource(R.string.outcome_root_active)
                        RunOutcome.PARKED -> stringResource(R.string.outcome_parked)
                        RunOutcome.FAILED -> stringResource(R.string.outcome_failed)
                    },
                    textStyle(22f, Palette.Text, FontWeight.Bold)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    when (outcome) {
                        RunOutcome.ROOTED ->
                            stringResource(
                                if (autoSoftReboot) R.string.outcome_message_rooted_auto
                                else R.string.outcome_message_rooted
                            )
                        RunOutcome.PARKED ->
                            stringResource(R.string.outcome_message_parked)
                        RunOutcome.FAILED ->
                            stringResource(R.string.outcome_message_failed)
                    },
                    textStyle(14f, Palette.TextDim, lineHeight = 20f)
                )
                Spacer(Modifier.height(20.dp))
                if (outcome == RunOutcome.ROOTED) {
                    PrimaryButton(
                        stringResource(R.string.open_kernelsu),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onOpenKernelSu
                    )
                    Spacer(Modifier.height(10.dp))
                    SecondaryButton(
                        "Close",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onDismiss
                    )
                } else {
                    PrimaryButton(
                        stringResource(R.string.ok),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}

private data class AutoProfileMatch(
    val key: String?,
    val label: String,
    val verified: Boolean?,
    val release: String
)

private fun detectAutoProfile(exploitMode: String): AutoProfileMatch {
    val release = System.getProperty("os.version") ?: return AutoProfileMatch(null, "Unknown kernel", null, "unknown")
    val version = try { java.io.File("/proc/version").readText().trim() } catch (_: Throwable) { "" }
    val model = Build.MODEL ?: ""
    val device = Build.DEVICE ?: ""

    data class P(val key: String, val label: String, val verHint: String?, val modelHint: String?, val verified98260: Boolean?, val verified99491: Boolean?)
    val profiles = listOf(
        P("5.15.197-android13-8-34343818-abS9110ZHS8GZK4", "SM-S9110 (S23)", null, "S911", false, false),
        P("6.1.162-android14-11-abX230XXS8CZL2", "SM-X230 (Tab A11+)", null, "X230", false, false),
        P("6.1.162-android14-11-abX920XXSBEZK3", "SM-X920 (Tab S10 Ultra)", null, "X920", false, false),
        P("6.1.162-android14-11-34343818-abS921USQU6EZIF", "SM-S921U (S24)", null, "S921", false, false),
        P("6.1.162-android14-11-34343818-abS921USQS6EZK1", "SM-S921U (S24)", null, "S921", false, false),
        P("6.1.162-android14-11-34343818-abS928BXXS6EZK1", "SM-S928B (S24 Ultra)", null, "S928", false, false),
        P("6.1.162-android14-11-34343818-abS928BXXU6EZIF", "SM-S928B (S24 Ultra)", null, "S928", false, false),
        P("6.6.127-android15-8-abA566BXXUEDZJ1-4k", "SM-A566B (A56)", null, "A566", true, false),
        P("6.6.127-android15-8-abogkiS741USQS4AZL3-4k", "SM-S741U (S24 FE)", null, "S741", true, false),
        P("6.6.77-android15-8-31998796-abogkiS938BXXU5BYI3-4k", "SM-S938B (S25 Ultra)", null, "S938", false, false),
        P("6.6.127-android15-8-p51d15ae-abogkiS938BXXSEDZL1-4k", "SM-S938B (S25 Ultra)", null, "S938", false, false),
        P("6.6.127-android15-8-p33f4ffe-abogkiS938BXXUCDZIF-4k", "SM-S938B (S25 Ultra)", null, "S938", false, false),
        P("6.6.127-android15-8-pe50fe77-abogkiS936USQSEDZK6-4k", "SM-S936U (S25+)", null, "S936", false, false),
        P("6.6.118-android15-8-34442516-user-abA366EXXSDDZK4-4k", "SM-A366E (A36)", null, "A366", false, false),
        P("6.6.118-android15-8-34442516-user-abA366BXXSDDZK4-4k", "SM-A366B (A36)", null, "A366", false, false),
        P("6.12.38-android16-5-gfde7767f6ef6-abogki481467632-4k", "SM-S948 (S26 Ultra)", null, "S948", false, false),
        P("6.12.58-android16-6-p3cde1d4-abogkiF971BXXS5AZL5-4k", "SM-F971B (Z Fold)", null, "F971", false, false),
        P("6.12.58-android16-6-p3cde1d4-abogkiF971USQS5AZL7-4k", "SM-F971U (Z Fold)", null, "F971", false, false),
        P("6.12.58-android16-6-p3cde1d4-abogkiF976BXXS5AZL5-4k", "SM-F976B (Z Fold)", null, "F976", false, true),
        P("6.12.69-android16-6-p964381c-abogkiS948USQU6ZZKU-4k", "SM-S948U1 (S26 Ultra)", null, "S948", false, false),
        P("6.12.69-android16-6-pef2bbf9-abogkiS942BXXU7ZZLC-4k", "SM-S942B (S26)", null, "S942", false, false),
        P("6.12.69-android16-6-pc8e829d-abogkiS942BXXS7BZL3-4k", "SM-S942B (S26)", null, "S942", true, false),
        P("6.12.69-android16-6-p84ec37b-abogkiS942USQS7BZL5-4k", "SM-S942U/S942U1 (S26)", null, "S942", false, false),
        P("6.12.69-android16-6-p79489ee-abogkiS942USQU7ZZLF-4k", "SM-S942U/S942U1 (S26 Beta 3 Hotfix)", null, "S942", true, false),
        P("6.12.69-android16-6-pef2bbf9-abogkiS947BXXU7ZZLC-4k", "SM-S947B (S26+)", null, "S947", false, false),
        P("6.12.69-android16-6-pef2bbf9-abogkiS947BXXU7ZZLF-4k", "SM-S947B (S26+ Beta 3 Hotfix)", null, "S947", false, false),
        P("6.12.69-android16-6-p84ec37b-abogkiS947USQS7BZL5-4k", "SM-S947U/S947U1 (S26+)", null, "S947", false, false),
        P("6.12.69-android16-6-p79489ee-abogkiS947USQU7ZZLF-4k", "SM-S947U/S947U1 (S26+ Beta 3 Hotfix)", null, "S947", true, false),
        P("6.12.69-android16-6-abA165FXXSCEZL2-4k", "SM-A165F (A16)", null, "A165", false, false),
        P("6.12.69-android16-6-abA245FXXSEGZK2-4k", "SM-A245F (A24)", null, "A245", false, false),
        P("6.12.69-android16-6-p84ec37b-abogkiS948BXXS7BZL3-4k", "SM-S948B (S26 Ultra)", null, "S948", false, true),
        P("6.12.69-android16-6-pb4d3caf-abogkiS948BXXS4BZIG-4k", "SM-S948B (S26 Ultra)", null, "S948", false, false),
        P("6.12.69-android16-6-p79489ee-abogkiS948BXXU7ZZLC-4k", "SM-S948B (S26 Ultra)", null, "S948", false, true),
        P("6.12.69-android16-6-p79489ee-abogkiS948BXXU7ZZLF-4k", "SM-S948B (S26 Ultra Beta 3 Hotfix)", null, "S948", true, false),
        P("6.12.69-android16-6-p84ec37b-abogkiS948NKSS7BZL5-4k", "SM-S948N (S26 Ultra)", null, "S948", false, false),
        P("6.12.69-android16-6-p79489ee-abogkiS948NKSU7ZZLF-4k", "SM-S948N (S26 Ultra Beta 3 Hotfix)", null, "S948", true, false),
        P("6.12.69-android16-6-p84ec37b-abogkiS948USQS7BZL3-4k", "SM-S948U/S948U1 (S26 Ultra)", null, "S948", false, false),
        P("6.12.69-android16-6-p84ec37b-abogkiS948USQS7BZL5-4k", "SM-S948U/S948U1 (S26 Ultra)", null, "S948", false, true),
        P("6.12.69-android16-6-p79489ee-abogkiS948USQU7ZZLC-4k", "SM-S948U/S948U1 (S26 Ultra)", null, "S948", true, true),
        P("6.12.69-android16-6-p79489ee-abogkiS948USQU7ZZLF-4k", "SM-S948U/S948U1 (S26 Ultra Beta 3 Hotfix)", null, "S948", true, true),
        P("6.1.162-android14-11", "SM-A556E (A55 GKI)", "#1 SMP PREEMPT Fri Oct  3 09:30:15 UTC 2025", "A556", true, false),
        P("6.1.162-android14-11", "SM-A566B (A56 GKI)", "#1 SMP PREEMPT Fri Oct  9 05:31:23 UTC 2026", "A566", true, false),
        P("6.1.162-android14-11", "SM-S926B (S24+)", "#1 SMP PREEMPT Mon Dec  7 05:40:56 UTC 2026", "S926", false, false),
    )

    val byRelease = profiles.filter { release == it.key }
    val match = when {
        byRelease.isEmpty() -> null
        byRelease.size == 1 -> byRelease.first()
        else -> {
            val byVersion = byRelease.firstOrNull { p -> p.verHint != null && version.contains(p.verHint) }
            val byModel = byRelease.firstOrNull { p -> p.modelHint != null && (model.contains(p.modelHint, true) || device.contains(p.modelHint, true)) }
            byVersion ?: byModel ?: byRelease.first()
        }
    }
    return if (match != null) {
        val verified = if (exploitMode == "99491") match.verified99491 else match.verified98260
        AutoProfileMatch(match.key, match.label, verified, release)
    } else {
        AutoProfileMatch(null, "No matching profile", null, release)
    }
}

private fun resolveAutoProfileLabel(exploitMode: String): String {
    val m = detectAutoProfile(exploitMode)
    val status = when (m.verified) {
        true -> "verified"
        false -> "unverified"
        null -> if (m.key == null) "no match" else "unknown"
    }
    return if (m.key == null) "No match · ${m.release}" else "${m.label} · $status"
}

private fun appVersion(context: Context): String = runCatching {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName
}.getOrNull()?.takeIf { it.isNotEmpty() } ?: "1.7.7"

private fun openUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.onFailure {
        Toast.makeText(context, context.getString(R.string.no_link_app), Toast.LENGTH_SHORT).show()
    }
}
