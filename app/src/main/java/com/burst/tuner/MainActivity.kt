package com.burst.tuner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private val BgDark = Color(0xFF0A0D12)
private val CardDark = Color(0xFF131822)
private val CardElevated = Color(0xFF1A2130)
private val Accent = Color(0xFF00E5A3)
private val Danger = Color(0xFFFF5C7A)
private val Warn = Color(0xFFFFB74D)
private val TextMuted = Color(0xFF8C97AB)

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
    var pickerMode by remember { mutableStateOf<String?>(null) } // "game" or "podcast"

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

@Composable
private fun HeaderStatusCard(
    status: ShizukuStatus,
    statusBanner: String,
    isRunning: Boolean,
    progress: Float,
    onRequestPerm: () -> Unit,
    onOpenShizuku: () -> Unit,
    onOpenDev: () -> Unit
) {
    val dotColor = when (status) {
        ShizukuStatus.READY -> Accent
        ShizukuStatus.NO_PERMISSION -> Warn
        ShizukuStatus.NOT_RUNNING -> Danger
    }
    val statusText = when (status) {
        ShizukuStatus.READY -> "Shizuku Ready • UID 2000"
        ShizukuStatus.NO_PERMISSION -> "Permission Required"
        ShizukuStatus.NOT_RUNNING -> "Shizuku Not Running"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardDark,
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("BurstTuner", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
                        Spacer(Modifier.width(7.dp))
                        Text(statusText, fontSize = 12.sp, color = dotColor, fontWeight = FontWeight.Medium)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (status == ShizukuStatus.NO_PERMISSION) {
                        SmallPillButton("Grant", Accent) { onRequestPerm() }
                    } else if (status == ShizukuStatus.NOT_RUNNING) {
                        SmallPillButton("Shizuku", Warn) { onOpenShizuku() }
                        SmallPillButton("Dev Opts", Color(0xFF4C8DFF)) { onOpenDev() }
                    } else {
                        SmallPillButton("Dev Opts", TextMuted) { onOpenDev() }
                    }
                }
            }
            if (statusBanner.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(statusBanner, fontSize = 12.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (isRunning) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(4.dp)),
                    color = Accent,
                    trackColor = CardElevated
                )
            }
        }
    }
}

@Composable
private fun ProfilesTab(
    profiles: List<TunerProfile>,
    selectedId: String,
    activeProfile: TunerProfile,
    isRunning: Boolean,
    onSelect: (String) -> Unit,
    onEdit: (String) -> Unit,
    onDelete: (String) -> Unit,
    onNew: () -> Unit,
    onApply: () -> Unit,
    onRevert: () -> Unit,
    onLaunchPodcast: () -> Unit,
    onLaunchTarget: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Profile Builds", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            SmallPillButton("+ New Profile", Accent) { onNew() }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(profiles, key = { it.id }) { p ->
                val selected = p.id == selectedId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(p.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) CardElevated else CardDark,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) Accent else Color.White.copy(alpha = 0.06f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(p.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                SmallPillButton("Edit", TextMuted) { onEdit(p.id) }
                                if (!p.isBuiltIn) {
                                    SmallPillButton("Del", Danger) { onDelete(p.id) }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Target: ${p.targetGameName} • ${p.subtitle}", fontSize = 12.sp, color = TextMuted)
                        Spacer(Modifier.height(6.dp))
                        Text(p.resolutionHint(), fontSize = 11.sp, color = Accent)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onApply,
                enabled = !isRunning,
                modifier = Modifier.weight(1.4f).height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black)
            ) {
                Text("APPLY PROFILE", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            OutlinedButton(
                onClick = onRevert,
                enabled = !isRunning,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Danger.copy(alpha = 0.6f))
            ) {
                Text("REVERT ALL", color = Danger, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (activeProfile.resolvedPodcastPackage() != null) {
        
