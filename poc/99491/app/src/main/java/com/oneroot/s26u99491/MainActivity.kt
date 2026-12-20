package com.oneroot.s26u99491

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
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.graphics.Brush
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
import com.oneroot.s26u99491.ui.AppThemeStyle
import com.oneroot.s26u99491.ui.ActionRow
import com.oneroot.s26u99491.ui.Glyph
import com.oneroot.s26u99491.ui.GlyphIcon
import com.oneroot.s26u99491.ui.Group
import com.oneroot.s26u99491.ui.GroupDivider
import com.oneroot.s26u99491.ui.GroupHeader
import com.oneroot.s26u99491.ui.InfoRow
import com.oneroot.s26u99491.ui.MonoFamily
import com.oneroot.s26u99491.ui.officialColorScheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import com.oneroot.s26u99491.ui.PageTitle
import com.oneroot.s26u99491.ui.Palette
import com.oneroot.s26u99491.ui.ThemeConfig
import com.oneroot.s26u99491.ui.PrimaryButton
import com.oneroot.s26u99491.ui.SecondaryButton
import com.oneroot.s26u99491.ui.StatusDot
import com.oneroot.s26u99491.ui.Text
import com.oneroot.s26u99491.ui.textStyle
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
        window.isStatusBarContrastEnforced = false
        window.isNavigationBarContrastEnforced = false
        val dark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        Palette.applyTheme(dark)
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
    val prefs = remember { context.getSharedPreferences("theme", android.content.Context.MODE_PRIVATE) }
    var themeStyle by rememberSaveable { mutableStateOf(prefs.getString("style", AppThemeStyle.ONEUI.id) ?: AppThemeStyle.ONEUI.id) }
    var themeDark by rememberSaveable { mutableStateOf(prefs.getBoolean("dark", true)) }
    var themeAmoled by rememberSaveable { mutableStateOf(prefs.getBoolean("amoled", false)) }
    var themeMono by rememberSaveable { mutableStateOf(prefs.getBoolean("mono", false)) }
    var themeMode by rememberSaveable { mutableStateOf(prefs.getString("mode", "material3") ?: "material3") }
    androidx.compose.runtime.LaunchedEffect(themeMode) {
        prefs.edit().putString("mode", themeMode).apply()
    }
    val materialScheme = remember(themeMode, themeDark) {
        if (themeMode == "material3") officialColorScheme(context, themeDark) else null
    }
    androidx.compose.runtime.LaunchedEffect(materialScheme) {
        Palette.applyMaterialScheme(materialScheme)
    }
    val themeConfig = ThemeConfig(AppThemeStyle.fromId(themeStyle), themeDark, themeAmoled, themeMono)
    androidx.compose.runtime.LaunchedEffect(themeConfig) {
        Palette.apply(themeConfig)
        prefs.edit().putString("style", themeConfig.style.id).putBoolean("dark", themeConfig.dark)
            .putBoolean("amoled", themeConfig.amoled).putBoolean("mono", themeConfig.monochrome).apply()
    }
    val logs by ExploitController.logs.collectAsState()
    val busy by ExploitController.busy.collectAsState()
    val outcome by ExploitController.outcome.collectAsState()
    val shizukuStatus by ExploitController.shizukuStatus.collectAsState()
    val managers by ExploitController.managers.collectAsState()
    val profiles by ExploitController.profiles.collectAsState()
    val selectedProfile by ExploitController.selectedProfile.collectAsState()
    val deviceRelease by ExploitController.deviceRelease.collectAsState()
    val selectedManager by ExploitController.selectedManager.collectAsState()
    val disableModules by ExploitController.disableModules.collectAsState()
    val autoSoftReboot by ExploitController.autoSoftReboot.collectAsState()
    val advancedMode by ExploitController.advancedMode.collectAsState()
    val deployed by ExploitController.deployed.collectAsState()

    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showClean by remember { mutableStateOf(false) }
    var showManagers by remember { mutableStateOf(false) }
    var showProfiles by remember { mutableStateOf(false) }
    var settingsSub by rememberSaveable { mutableStateOf("root") }
    var pendingProfile by remember { mutableStateOf<DeviceProfile?>(null) }
    var showFirstRunManagerPrompt by remember { mutableStateOf(false) }
    var firstRunManagerPromptDone by remember { mutableStateOf(false) }
    LaunchedEffect(selectedManager, managers) {
        if (!firstRunManagerPromptDone && selectedManager == null && managers.isNotEmpty()) {
            showFirstRunManagerPrompt = true
        }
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
                modifier = Modifier.fillMaxSize(),
                animationSpec = tween(180),
                label = "page"
            ) { page ->
                when (page) {
                    0 -> RootScreen(
                        busy = busy,
                        shizukuStatus = shizukuStatus,
                        deployed = deployed,
                        outcome = outcome,
                        logs = logs,
                        selectedManager = selectedManager,
                        onGrant = { ExploitController.requestShizuku() },
                        onDeploy = { ExploitController.deploy() },
                        onRun = { ExploitController.run() },
                        onOpenManager = { ExploitController.openKernelSu(context) },
                        onOpenSettings = { tab = 1 },
                        onOpenLogs = {
                            settingsSub = "logs"
                            tab = 1
                        },
                        onCopyLogs = { ExploitController.copyLog(context) }
                    )
                    1 -> SettingsScreen(
                        version = appVersion(context),
                        sub = settingsSub,
                        onSubChange = { settingsSub = it },
                        themeConfig = themeConfig,
                        onThemeStyle = { themeStyle = it.id },
                        onThemeDark = { themeDark = it },
                        onThemeAmoled = { themeAmoled = it },
                        onThemeMono = { themeMono = it },
                        managers = managers,
                        selectedManager = selectedManager,
                        profiles = profiles,
                        selectedProfile = selectedProfile,
                        deviceRelease = deviceRelease,
                        disableModules = disableModules,
                        autoSoftReboot = autoSoftReboot,
                        advancedMode = advancedMode,
                        busy = busy,
                        themeMode = themeMode,
                        onThemeMode = { themeMode = it },
                        onPickManager = {
                            ExploitController.refreshSuManagers()
                            showManagers = true
                        },
                        onOpenManager = { ExploitController.openKernelSu(context) },
                        onOpenProfiles = { showProfiles = true },
                        onToggleModules = {
                            ExploitController.setDisableModules(!disableModules)
                        },
                        onToggleAutoSoftReboot = {
                            ExploitController.setAutoSoftReboot(!autoSoftReboot)
                        },
                        onToggleAdvanced = { ExploitController.setAdvancedMode(it) },
                        onClean = { showClean = true }
                    )
                    else -> SettingsScreen(
                        version = appVersion(context),
                        sub = settingsSub,
                        onSubChange = { settingsSub = it },
                        themeConfig = themeConfig,
                        onThemeStyle = { themeStyle = it.id },
                        onThemeDark = { themeDark = it },
                        onThemeAmoled = { themeAmoled = it },
                        onThemeMono = { themeMono = it },
                        managers = managers,
                        selectedManager = selectedManager,
                        profiles = profiles,
                        selectedProfile = selectedProfile,
                        deviceRelease = deviceRelease,
                        disableModules = disableModules,
                        autoSoftReboot = autoSoftReboot,
                        advancedMode = advancedMode,
                        busy = busy,
                        themeMode = themeMode,
                        onThemeMode = { themeMode = it },
                        onPickManager = {
                            ExploitController.refreshSuManagers()
                            showManagers = true
                        },
                        onOpenManager = { ExploitController.openKernelSu(context) },
                        onOpenProfiles = { showProfiles = true },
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
        }

        BottomNav(
            useMaterial3 = themeMode == "material3",
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        )
    }

    }
    if (themeMode == "material3") {
        androidx.compose.material3.MaterialTheme(colorScheme = materialScheme ?: officialColorScheme(context, themeDark), content = themedContent)
    } else {
        themedContent()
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

    if (showProfiles) {
        ProfilePickerDialog(
            profiles = profiles,
            selected = selectedProfile,
            deviceRelease = deviceRelease,
            onSelect = { prof ->
                if (advancedMode && prof.release != deviceRelease) {
                    pendingProfile = prof
                } else {
                    ExploitController.selectProfile(prof)
                    showProfiles = false
                }
            },
            onDismiss = { showProfiles = false }
        )
    }

    pendingProfile?.let { prof ->
        androidx.compose.ui.window.Dialog(onDismissRequest = { pendingProfile = null }) {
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
                Text(prof.label, textStyle(13f, Palette.Muted))
                Text(prof.release, textStyle(11f, Palette.Muted2, family = MonoFamily))
                Spacer(Modifier.height(20.dp))
                PrimaryButton(
                    stringResource(R.string.payload_warning_continue),
                    onClick = {
                        ExploitController.selectProfile(prof)
                        pendingProfile = null
                        showProfiles = false
                    }
                )
                Spacer(Modifier.height(10.dp))
                SecondaryButton(stringResource(R.string.cancel), Modifier.fillMaxWidth(), onClick = { pendingProfile = null })
            }
        }
    }

    outcome?.let { result ->
        OutcomeDialog(
            outcome = result,
            autoSoftReboot = autoSoftReboot,
            onDismiss = { ExploitController.dismissOutcome() },
            onOpenKernelSu = { ExploitController.openKernelSu(context) },
        )
    }
}

@Composable
private fun RootScreen(
    busy: Boolean,
    shizukuStatus: ShizukuStatus,
    deployed: Boolean,
    outcome: RunOutcome?,
    logs: List<LogEntry>,
    selectedManager: SuManager?,
    onGrant: () -> Unit,
    onDeploy: () -> Unit,
    onRun: () -> Unit,
    onOpenManager: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLogs: () -> Unit,
    onCopyLogs: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 10.dp, bottom = 88.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.app_title),
                    textStyle(32f, Palette.Text, FontWeight.Bold, letterSpacing = -0.4f)
                )
                Spacer(Modifier.height(4.dp))
                Text("${Build.MANUFACTURER} ${Build.MODEL}", textStyle(14f, Palette.Muted))
            }
            Spacer(Modifier.width(12.dp))
            Box {
                StatusDot(
                    if (busy) Palette.Warn else Palette.Success,
                    if (busy) stringResource(R.string.status_running) else stringResource(R.string.status_ready)
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        GroupHeader(stringResource(R.string.header_setup))
        Group {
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
                glyph = Glyph.Shield,
                title = stringResource(R.string.su_manager),
                subtitle = selectedManager?.let { "${it.label} · ${it.packageName}" }
                    ?: stringResource(R.string.select_manager),
                trailing = if (selectedManager != null) stringResource(R.string.action_open) else stringResource(R.string.action_select),
                trailingColor = if (selectedManager != null) Palette.Success else Palette.Accent,
                iconTint = if (selectedManager != null) Palette.Success else Palette.Accent,
                enabled = !busy,
                divider = false,
                onClick = { if (selectedManager != null) onOpenManager() else onOpenSettings() }
            )
        }

        Spacer(Modifier.height(18.dp))

        // Single-step CTA: advances through Grant -> Deploy -> Start ->
        // Open manager as each stage completes.
        val stepLabel: String
        val stepEnabled: Boolean
        val stepAction: () -> Unit
        when {
            busy -> {
                stepLabel = stringResource(R.string.step_running)
                stepEnabled = false
                stepAction = {}
            }
            shizukuStatus == ShizukuStatus.NOT_RUNNING -> {
                stepLabel = stringResource(R.string.step_shizuku_not_running)
                stepEnabled = false
                stepAction = {}
            }
            shizukuStatus == ShizukuStatus.NOT_GRANTED -> {
                stepLabel = stringResource(R.string.step_grant_shizuku)
                stepEnabled = true
                stepAction = onGrant
            }
            outcome == RunOutcome.ROOTED -> {
                stepLabel = stringResource(R.string.step_open_manager)
                stepEnabled = selectedManager != null
                stepAction = onOpenManager
            }
            !deployed -> {
                stepLabel = stringResource(R.string.deploy_payload)
                stepEnabled = true
                stepAction = onDeploy
            }
            selectedManager == null -> {
                stepLabel = stringResource(R.string.start_exploit)
                stepEnabled = false
                stepAction = {}
            }
            else -> {
                stepLabel = stringResource(R.string.start_exploit)
                stepEnabled = true
                stepAction = onRun
            }
        }
        if (Palette.materialScheme != null) {
            androidx.compose.material3.Button(
                onClick = stepAction,
                enabled = stepEnabled,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                androidx.compose.material3.Text(stepLabel)
            }
        } else {
            PrimaryButton(stepLabel, enabled = stepEnabled, onClick = stepAction)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            when {
                busy -> stringResource(R.string.start_hint_ready)
                shizukuStatus == ShizukuStatus.NOT_GRANTED -> stringResource(R.string.start_hint_grant)
                shizukuStatus == ShizukuStatus.NOT_RUNNING -> stringResource(R.string.start_hint_shizuku)
                outcome == RunOutcome.ROOTED -> stringResource(R.string.step_hint_rooted)
                !deployed -> stringResource(R.string.step_hint_deploy)
                selectedManager == null -> stringResource(R.string.start_hint_no_manager)
                else -> stringResource(R.string.start_hint_ready)
            },
            textStyle(12.5f, Palette.Muted2),
            Modifier.padding(start = 4.dp)
        )

        GroupHeader(stringResource(R.string.home_recent_output))
        Group {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                if (logs.isEmpty()) {
                    Text(
                        stringResource(R.string.no_output),
                        textStyle(13f, Palette.TextDim),
                        Modifier.padding(8.dp)
                    )
                } else {
                    logs.takeLast(6).forEach { entry -> LogRow(entry) }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(stringResource(R.string.copy_log), Modifier.weight(1f), onClick = onCopyLogs)
            SecondaryButton(stringResource(R.string.view_run_logs), Modifier.weight(1f), onClick = onOpenLogs)
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun TerminalCard(logs: List<LogEntry>, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()

    LaunchedEffect(logs.lastOrNull()?.id) {
        if (logs.isNotEmpty()) {
            listState.scrollToItem(logs.lastIndex)
        }
    }

    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Palette.Surface)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.output), textStyle(15f, Palette.Text, FontWeight.SemiBold), Modifier.weight(1f))
            Text("${logs.size}/600", textStyle(12f, Palette.Muted2, family = MonoFamily))
        }
        GroupDivider(startPadding = 0.dp)
        Box(Modifier.fillMaxWidth().weight(1f)) {
            if (logs.isEmpty()) {
                EmptyConsole()
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    items(logs, key = { it.id }) { entry ->
                        LogRow(entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun LogRow(entry: LogEntry) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            entry.time,
            textStyle(11f, Palette.Muted2, family = MonoFamily),
            Modifier.width(62.dp)
        )
        Text(
            entry.message,
            textStyle(12.5f, colorFor(entry.level), family = MonoFamily, lineHeight = 18f),
            Modifier.weight(1f)
        )
    }
}

@Composable
private fun EmptyConsole() {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlyphIcon(Glyph.Terminal, Palette.Muted2, Modifier.size(30.dp))
        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(R.string.no_output),
            textStyle(14f, Palette.TextDim, FontWeight.Medium),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.no_output_hint),
            textStyle(12.5f, Palette.Muted2),
            textAlign = TextAlign.Center
        )
    }
}

private fun colorFor(level: LogLevel): Color = when (level) {
    LogLevel.SUCCESS -> Palette.Success
    LogLevel.WARN -> Palette.Warn
    LogLevel.DANGER -> Palette.Danger
    LogLevel.MUTED -> Palette.Muted
    LogLevel.INFO -> Palette.Log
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
    onThemeStyle: (AppThemeStyle) -> Unit,
    onThemeDark: (Boolean) -> Unit,
    onThemeAmoled: (Boolean) -> Unit,
    onThemeMono: (Boolean) -> Unit,
    managers: List<SuManager>,
    selectedManager: SuManager?,
    profiles: List<DeviceProfile>,
    selectedProfile: DeviceProfile?,
    deviceRelease: String,
    disableModules: Boolean,
    autoSoftReboot: Boolean,
    advancedMode: Boolean,
    busy: Boolean,
    themeMode: String,
    onThemeMode: (String) -> Unit,
    onPickManager: () -> Unit,
    onOpenManager: () -> Unit,
    onOpenProfiles: () -> Unit,
    onToggleModules: () -> Unit,
    onToggleAutoSoftReboot: () -> Unit,
    onToggleAdvanced: (Boolean) -> Unit,
    onClean: () -> Unit
) {
    BackHandler(enabled = sub != "root") { onSubChange("root") }
    when (sub) {
        "about" -> AboutScreen(version) { onSubChange("root") }
        "device" -> DeviceInfoScreen(version, deviceRelease, selectedProfile) { onSubChange("root") }
        "logs" -> RunLogsScreen { onSubChange("root") }
        else -> {
            var showTheme by remember { mutableStateOf(false) }
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 10.dp, bottom = 88.dp)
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
                            glyph = Glyph.Shield,
                            title = selectedProfile?.label ?: "Device profile",
                            subtitle = selectedProfile?.let { prof ->
                                val buildTag = prof.release.substringAfter("abogki", prof.id).substringBefore("-4k").ifBlank { prof.id }
                                val match = if (prof.release == deviceRelease) "matched" else "manual"
                                val badge = if (prof.tested) "✓ Verified" else "✕ Not verified"
                                val beta = if (prof.beta.isNotBlank()) " · ${prof.beta}" else ""
                                val oneUi = if (prof.oneUi.isNotBlank()) " · ${prof.oneUi}" else ""
                                "$buildTag$oneUi$beta · $badge · $match"
                            } ?: if (profiles.isEmpty()) "No bundled profiles" else "Select profile for this build",
                            trailing = if (selectedProfile != null) "Change" else "Select",
                            trailingColor = if (selectedProfile?.tested == true) Palette.Success else Palette.Danger,
                            iconTint = if (selectedProfile?.tested == true) Palette.Success else Palette.Danger,
                            enabled = !busy && profiles.isNotEmpty(),
                            divider = true,
                            onClick = onOpenProfiles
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
            .padding(horizontal = 20.dp)
            .padding(top = 10.dp, bottom = 88.dp)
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
                Text("woshigenm", textStyle(14f, Palette.Text, FontWeight.SemiBold))
                Spacer(Modifier.height(4.dp))
                Text("CVE-2026-99491 original PoC", textStyle(13f, Palette.Muted, lineHeight = 18f))
                Spacer(Modifier.height(14.dp))
                Text("gsmchen", textStyle(14f, Palette.Text, FontWeight.SemiBold))
                Spacer(Modifier.height(4.dp))
                Text("CVE-2026-99491 Samsung S25 (SM-S936U) PoC", textStyle(13f, Palette.Muted, lineHeight = 18f))
                Spacer(Modifier.height(14.dp))
                Text("jonrazta89", textStyle(14f, Palette.Text, FontWeight.SemiBold))
                Spacer(Modifier.height(4.dp))
                Text("S26U port and app integration", textStyle(13f, Palette.Muted, lineHeight = 18f))
                Spacer(Modifier.height(14.dp))
                Text("thecaticorn01", textStyle(14f, Palette.Text, FontWeight.SemiBold))
                Spacer(Modifier.height(4.dp))
                Text("Manager-agnostic KO extraction, Shizuku compatibility fixes, and app redesign", textStyle(13f, Palette.Muted, lineHeight = 18f))
                Spacer(Modifier.height(14.dp))
                Text("Thank You", textStyle(14f, Palette.Text, FontWeight.SemiBold))
                Spacer(Modifier.height(4.dp))
                Text("@fahadalijaved @wr3cckl3ss & @Vikramaditya015", textStyle(13f, Palette.Muted, lineHeight = 18f))
                Spacer(Modifier.height(14.dp))
                Text(stringResource(R.string.credits_body), textStyle(12.5f, Palette.Muted2, lineHeight = 18f))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DeviceInfoScreen(
    version: String,
    deviceRelease: String,
    selectedProfile: DeviceProfile?,
    onBack: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 10.dp, bottom = 88.dp)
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
            InfoRow("Kernel release", deviceRelease.ifBlank { stringResource(R.string.unknown) })
            InfoRow("ABI", Build.SUPPORTED_ABIS.firstOrNull()?.toString() ?: stringResource(R.string.unknown))
            InfoRow(stringResource(R.string.label_workdir), ExploitController.WORK)
            InfoRow(
                "Payload profile",
                selectedProfile?.let { "${it.label} · ${it.release}" } ?: "—",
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
                .padding(horizontal = 20.dp)
                .padding(top = 10.dp, bottom = 88.dp)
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
            .padding(horizontal = 20.dp)
            .padding(top = 10.dp, bottom = 88.dp)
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
private fun ThemeGlassDialog(
    config: ThemeConfig,
    onStyle: (AppThemeStyle) -> Unit,
    onDark: (Boolean) -> Unit,
    onAmoled: (Boolean) -> Unit,
    onMono: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Palette.SurfaceHigh.copy(alpha = 0.92f),
                            Palette.Surface.copy(alpha = 0.88f),
                            Palette.Bg.copy(alpha = 0.94f)
                        )
                    )
                )
                .padding(1.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(29.dp))
                    .background(Palette.Surface.copy(alpha = 0.72f))
                    .padding(20.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Theme", textStyle(24f, Palette.Text, FontWeight.Bold))
                        Spacer(Modifier.height(4.dp))
                        Text("Live preview · liquid glass", textStyle(12f, Palette.Muted))
                    }
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Palette.Accent.copy(alpha = 0.16f))
                            .clickable { onDismiss() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) { Text("Done", textStyle(12f, Palette.Accent, FontWeight.SemiBold)) }
                }
                Spacer(Modifier.height(18.dp))
                Text("STYLE", textStyle(11f, Palette.Muted2, FontWeight.SemiBold, letterSpacing = 1.1f))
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
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(if (selected) 30.dp else 24.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(color)
                                    .clickable { onStyle(style) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(Color.White))
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(style.label.take(4), textStyle(8f, if (selected) Palette.Text else Palette.Muted2))
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("MODE", textStyle(11f, Palette.Muted2, FontWeight.SemiBold, letterSpacing = 1.1f))
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeToggle("Dark", config.dark, { onDark(it) }, Modifier.weight(1f))
                    ThemeToggle("AMOLED", config.amoled, { onAmoled(it) }, Modifier.weight(1f), enabled = config.dark)
                    ThemeToggle("Mono", config.monochrome, { onMono(it) }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(14.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Palette.Accent.copy(alpha = 0.10f))
                        .padding(12.dp)
                ) {
                    Text("Tip: Crimson uses #D1001F. Tap colors for live preview.", textStyle(11f, Palette.Muted, lineHeight = 16f))
                }
            }
        }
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
            .background(Palette.Surface)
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
    val bg = if (checked) Palette.Accent.copy(alpha = 0.18f) else Palette.SurfaceHigh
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
        Text(label, textStyle(12f, fg, if (checked) FontWeight.SemiBold else FontWeight.Medium))
    }
}

@Composable
private fun ProfilePickerDialog(
    profiles: List<DeviceProfile>,
    selected: DeviceProfile?,
    deviceRelease: String,
    onSelect: (DeviceProfile) -> Unit,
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
            Text("Device profile", textStyle(21f, Palette.Text, FontWeight.Bold))
            Spacer(Modifier.height(6.dp))
            Text(
                "Select the payload/profile matching this device build. Auto-match uses uname -r.",
                textStyle(13f, Palette.Muted, lineHeight = 18f)
            )
            Spacer(Modifier.height(8.dp))
            Text("Device: ${deviceRelease.ifBlank { "unknown" }}", textStyle(12f, Palette.Accent))
            Spacer(Modifier.height(16.dp))
            if (profiles.isEmpty()) {
                Text("No bundled profiles found.", textStyle(14f, Palette.TextDim))
            } else {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    profiles.forEachIndexed { index, profile ->
                        val isSel = profile.id == selected?.id
                        val isMatch = profile.release == deviceRelease
                        val buildTag = profile.release.substringAfter("abogki", profile.id).substringBefore("-4k").ifBlank { profile.id }
                        val testBadge = if (profile.tested) "✓ Verified" else "✕ Not verified"
                        val betaBadge = if (profile.beta.isNotBlank()) " · ${profile.beta}" else ""
                        val oneUiBadge = if (profile.oneUi.isNotBlank()) " · ${profile.oneUi}" else ""
                        ActionRow(
                            glyph = if (isSel) Glyph.Check else if (profile.tested) Glyph.Check else Glyph.Warning,
                            title = profile.label,
                            subtitle = "$buildTag$oneUiBadge$betaBadge · $testBadge" + if (isMatch) " · matches this device" else "",
                            trailing = when {
                                isSel -> "Selected"
                                isMatch -> "Match"
                                profile.tested -> "✓"
                                else -> "✕"
                            },
                            trailingColor = when {
                                isSel -> Palette.Accent
                                isMatch -> Palette.Success
                                profile.tested -> Palette.Success
                                else -> Palette.Danger
                            },
                            iconTint = when {
                                isSel -> Palette.Accent
                                profile.tested -> Palette.Success
                                else -> Palette.Danger
                            },
                            divider = index != profiles.lastIndex,
                            onClick = { onSelect(profile) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            SecondaryButton("Close", Modifier.fillMaxWidth(), onClick = onDismiss)
        }
    }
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
                        stringResource(R.string.ok),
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
