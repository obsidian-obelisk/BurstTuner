package com.burst.tuner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val BurstColors = darkColorScheme(
    primary = Accent,
    onPrimary = Color.Black,
    secondary = Color(0xFF4C8DFF),
    background = BgDark,
    surface = CardDark,
    onBackground = Color(0xFFF2F5FA),
    onSurface = Color(0xFFF2F5FA),
    error = Danger
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ShizukuManager.init()
        setContent {
            MaterialTheme(colorScheme = BurstColors) {
                BurstTunerApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ShizukuManager.refreshStatus()
    }
}

@Composable
fun BurstTunerApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { ProfileStore(context) }

    var profiles by remember { mutableStateOf(store.load()) }
    var selectedId by remember { mutableStateOf(store.getSelectedId()) }
    var activeTab by remember { mutableIntStateOf(0) }

    val shizukuStatus by ShizukuManager.status.collectAsState()
    var logs by remember { mutableStateOf(listOf("BurstTuner ready. Grant Shizuku to run tweaks.")) }
    var isRunning by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var statusBanner by remember { mutableStateOf("") }
    var showNewDialog by remember { mutableStateOf(false) }
    var pickerMode by remember { mutableStateOf<String?>(null) }

    val activeProfile = profiles.firstOrNull { it.id == selectedId } ?: profiles.first()

    fun appendLog(line: String) {
        logs = (logs + line).takeLast(140)
    }

    fun updateProfile(updated: TunerProfile) {
        profiles = profiles.map { if (it.id == updated.id) updated else it }
        store.save(profiles)
    }

    fun executeBatch(title: String, steps: List<ShellStep>) {
        if (isRunning) return
        if (shizukuStatus != ShizukuStatus.READY) {
            statusBanner = "Shizuku is not ready."
            return
        }
        scope.launch {
            isRunning = true
            progress = 0f
            statusBanner = "$title..."
            appendLog("=== $title (${steps.size} steps) ===")
            steps.forEachIndexed { idx, step ->
                statusBanner = "${idx + 1}/${steps.size}: ${step.label}"
                appendLog("> ${step.label}")
                val res = ShizukuManager.run(step.command, step.allowDisconnect)
                appendLog("  $res")
                progress = (idx + 1).toFloat() / steps.size.toFloat()
            }
            statusBanner = "$title finished."
            isRunning = false
        }
    }

    Scaffold(
        containerColor = BgDark,
        bottomBar = {
            NavigationBar(containerColor = CardDark) {
                listOf("Profiles", "Tuner", "Console").forEachIndexed { idx, label ->
                    NavigationBarItem(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (activeTab == idx) Accent else TextMuted.copy(alpha = 0.4f))
                            )
                        },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedTextColor = Accent,
                            unselectedTextColor = TextMuted,
                            indicatorColor = Accent.copy(alpha = 0.14f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            HeaderStatusCard(
                status = shizukuStatus,
                statusBanner = statusBanner,
                isRunning = isRunning,
                progress = progress,
                onRequestPerm = { ShizukuManager.requestPermission() },
                onOpenShizuku = {
                    if (!ShizukuManager.openShizuku(context)) {
                        statusBanner = "Install Shizuku first."
                    }
                },
                onOpenDev = { ShizukuManager.openDevOptions(context) }
            )

            Spacer(Modifier.height(12.dp))

            when (activeTab) {
                0 -> ProfilesTab(
                    profiles = profiles,
                    selectedId = activeProfile.id,
                    activeProfile = activeProfile,
                    isRunning = isRunning,
                    onSelect = {
                        selectedId = it
                        store.setSelectedId(it)
                    },
                    onEdit = {
                        selectedId = it
                        store.setSelectedId(it)
                        activeTab = 1
                    },
                    onDelete = { id ->
                        if (profiles.size > 1) {
                            profiles = profiles.filterNot { it.id == id }
                            store.save(profiles)
                            if (selectedId == id) {
                                selectedId = profiles.first().id
                                store.setSelectedId(selectedId)
                            }
                        }
                    },
                    onNew = { showNewDialog = true },
                    onApply = { executeBatch("Apply: ${activeProfile.name}", CommandEngine.buildApplySteps(activeProfile)) },
                    onRevert = { executeBatch("Revert All", CommandEngine.buildRevertSteps(activeProfile)) },
                    onLaunchPodcast = {
                        val pkg = activeProfile.resolvedPodcastPackage()
                        if (pkg != null && !ShizukuManager.launchApp(context, pkg)) {
                            statusBanner = "Background app ($pkg) not installed."
                        }
                    },
                    onLaunchTarget = {
                        val pkg = activeProfile.resolvedTargetPackage()
                        if (pkg == null) {
                            statusBanner = "No target game selected."
                        } else if (!ShizukuManager.launchApp(context, pkg)) {
                            statusBanner = "${activeProfile.targetGameName} ($pkg) not found."
                        }
                    }
                )

                1 -> TunerTab(
                    profile = activeProfile,
                    onChange = { updateProfile(it) },
                    onPickTargetGame = { pickerMode = "game" },
                    onPickPodcastApp = { pickerMode = "podcast" },
                    onApply = { executeBatch("Apply: ${activeProfile.name}", CommandEngine.buildApplySteps(activeProfile)) }
                )

                2 -> ConsoleTab(
                    logs = logs,
                    isRunning = isRunning,
                    onRunCommand = { cmd ->
                        if (cmd.isNotBlank()) {
                            scope.launch {
                                isRunning = true
                                appendLog("$ $cmd")
                                appendLog(ShizukuManager.run(cmd))
                                isRunning = false
                            }
                        }
                    },
                    onClear = { logs = emptyList() }
                )
            }
        }
    }

    if (showNewDialog) {
        NewProfileDialog(
            baseProfile = activeProfile,
            onDismiss = { showNewDialog = false },
            onCreate = { newName ->
                val created = activeProfile.copy(
                    id = "custom_${System.currentTimeMillis()}",
                    name = newName.trim().ifEmpty { "Custom Profile" },
                    subtitle = "Target: ${activeProfile.targetGameName}",
                    isBuiltIn = false
                )
                profiles = profiles + created
                store.save(profiles)
                selectedId = created.id
                store.setSelectedId(created.id)
                showNewDialog = false
                activeTab = 1
            }
        )
    }

    pickerMode?.let { mode ->
        AppPickerDialog(
            title = if (mode == "game") "Pick Target Game / App" else "Pick Protected Background App",
            onDismiss = { pickerMode = null },
            onSelect = { app ->
                if (mode == "game") {
                    updateProfile(
                        activeProfile.copy(
                            targetGameName = app.label,
                            targetGamePackage = app.packageName,
                            subtitle = "Target: ${app.label} • ${activeProfile.resPreset}"
                        )
                    )
                } else {
                    updateProfile(
                        activeProfile.copy(
                            podcastMode = "custom",
                            customPodcastPkg = app.packageName
                        )
                    )
                }
                pickerMode = null
            }
        )
    }
}
