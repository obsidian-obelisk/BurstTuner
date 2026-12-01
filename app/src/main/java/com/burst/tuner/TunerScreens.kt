package com.burst.tuner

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

internal val BgDark = Color(0xFF0A0D12)
internal val CardDark = Color(0xFF131822)
internal val CardElevated = Color(0xFF1A2130)
internal val Accent = Color(0xFF00E5A3)
internal val Danger = Color(0xFFFF5C7A)
internal val Warn = Color(0xFFFFB74D)
internal val TextMuted = Color(0xFF8C97AB)

@Composable
internal fun HeaderStatusCard(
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
internal fun ProfilesTab(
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
                    modifier = Modifier.fillMaxWidth().clickable { onSelect(p.id) },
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
                OutlinedButton(
                    onClick = onLaunchPodcast,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("1. Open Audio", fontSize = 12.sp, color = Color.White)
                }
            }
            if (activeProfile.resolvedTargetPackage() != null) {
                OutlinedButton(
                    onClick = onLaunchTarget,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "2. Launch ${activeProfile.targetGameName}",
                        fontSize = 12.sp,
                        color = Accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun TunerTab(
    profile: TunerProfile,
    onChange: (TunerProfile) -> Unit,
    onPickTargetGame: () -> Unit,
    onPickPodcastApp: () -> Unit,
    onApply: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = profile.name,
            onValueChange = { onChange(profile.copy(name = it)) },
            label = { Text("Profile Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        SectionCard("Target Game / App (Optional)") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(profile.targetGameName.ifEmpty { "Global Only" }, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(profile.targetGamePackage.ifEmpty { "Device tweaks only" }, fontSize = 11.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SmallPillButton("Pick App", Accent) { onPickTargetGame() }
                    if (profile.targetGamePackage.isNotEmpty()) {
                        SmallPillButton("Clear", TextMuted) {
                            onChange(profile.copy(targetGameName = "Global Only", targetGamePackage = ""))
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = profile.targetGamePackage,
                onValueChange = {
                    onChange(profile.copy(targetGamePackage = it, targetGameName = it.substringAfterLast('.').ifEmpty { "Target App" }))
                },
                label = { Text("Or enter package name manually") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        SectionCard("Display & Resolution") {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("540p" to "540x1200", "720p" to "720x1600", "1080p" to "1080p", "custom" to "Custom").forEach { (key, label) ->
                    SleekChip(label, profile.resPreset == key) { onChange(profile.copy(resPreset = key)) }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(profile.resolutionHint(), fontSize = 12.sp, color = Accent)
            if (profile.resPreset == "custom") {
                Spacer(Modifier.height(8.dp))
                SliderRow("Width: ${profile.customWidth}px", profile.customWidth.toFloat(), 360f..1080f, 0) {
                    val w = (it.roundToInt() / 10) * 10
                    val h = (w * 20) / 9
                    val dpi = (w * 39) / 100
                    onChange(profile.copy(customWidth = w, customHeight = h, customDpi = dpi))
                }
                Text("Auto Aspect (9:20): ${profile.customWidth}x${profile.customHeight} • ${profile.customDpi} dpi", fontSize = 11.sp, color = TextMuted)
            }
            ToggleRow("Force 60Hz Refresh Rate", "Cleaner pacing & lower heat", profile.force60Hz) { onChange(profile.copy(force60Hz = it)) }
        }

        SectionCard("Thermals & PowerHAL") {
            ToggleRow("Override Thermal Service (0)", "Blocks Android/game software throttle", profile.thermalOverride) { onChange(profile.copy(thermalOverride = it)) }
            ToggleRow("Block PowerKeeper via AppOps", "Safe 0%-brick FPS uncap", profile.powerKeeperBlock) { onChange(profile.copy(powerKeeperBlock = it)) }
            ToggleRow("HyperOS High Power Mode", "Sets power_mode=high", profile.hyperOsHighPower) { onChange(profile.copy(hyperOsHighPower = it)) }
            ToggleRow("HyperOS Game OOM Whitelist", "Adds target game to RT scheduler", profile.gameOomWhitelist) { onChange(profile.copy(gameOomWhitelist = it)) }
            ToggleRow("Doze & Standby Whitelist", "Active priority for target game", profile.dozeWhitelist) { onChange(profile.copy(dozeWhitelist = it)) }
        }

        SectionCard("4GB RAM & Storage Engine") {
            SliderRow("Max Cached Apps: ${profile.maxCachedProcesses}", profile.maxCachedProcesses.toFloat(), 1f..16f, 14) {
                onChange(profile.copy(maxCachedProcesses = it.roundToInt()))
            }
            SliderRow("Idle Evict Timeout: ${profile.maxEmptySeconds}s", profile.maxEmptySeconds.toFloat(), 15f..180f, 10) {
                onChange(profile.copy(maxEmptySeconds = it.roundToInt()))
            }
            ToggleRow("Cached App Freezer", "Freezes idle apps to 0% CPU", profile.appFreezer) { onChange(profile.copy(appFreezer = it)) }
            ToggleRow("Force-Stop RAM Hogs", "Kills browsers/social apps pre-launch", profile.killRamHogs) { onChange(profile.copy(killRamHogs = it)) }
            ToggleRow("Trim Storage Caches + Kill Idle", "Frees temp buffers cleanly", profile.trimCaches) { onChange(profile.copy(trimCaches = it)) }
            ToggleRow("Pre-Compile Target App ART", "Speeds Java wrapper execution", profile.preCompileTarget) { onChange(profile.copy(preCompileTarget = it)) }
        }

        SectionCard("Radios, UI & Background App Protection") {
            ToggleRow("Airplane Mode ON + Wi-Fi ON", "Cuts cellular modem RAM & heat", profile.airplaneWifiOnly) { onChange(profile.copy(airplaneWifiOnly = it)) }
            ToggleRow("Bluetooth OFF", "Use wired audio/speaker", profile.disableBluetooth) { onChange(profile.copy(disableBluetooth = it)) }
            ToggleRow("GPS / Location OFF", "Stops GMS location wakeups", profile.disableLocation) { onChange(profile.copy(disableLocation = it)) }
            ToggleRow("Disable Blurs & Transparency", "Saves HyperOS compositor GPU", profile.disableBlurs) { onChange(profile.copy(disableBlurs = it)) }
            ToggleRow("Disable Animations (0x)", "Instant UI transitions", profile.disableAnimations) { onChange(profile.copy(disableAnimations = it)) }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Protected Background App", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                SmallPillButton("Pick App", Accent) { onPickPodcastApp() }
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("musicolet" to "Musicolet", "poweramp" to "Poweramp", "none" to "None", "custom" to "Custom").forEach { (k, label) ->
                    SleekChip(label, profile.podcastMode == k) { onChange(profile.copy(podcastMode = k)) }
                }
            }
            if (profile.podcastMode == "custom") {
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = profile.customPodcastPkg,
                    onValueChange = { onChange(profile.copy(customPodcastPkg = it)) },
                    label = { Text("Package Name (e.g. com.app.audio)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        SectionCard("Anti-Debug Automation") {
            ToggleRow(
                "Auto-Disable USB & Wireless Debugging",
                "Runs last for games with anti-debug checks (turn Wireless Debugging back ON to revert)",
                profile.autoDisableDebugging
            ) { onChange(profile.copy(autoDisableDebugging = it)) }
        }

        Button(
            onClick = onApply,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black)
        ) {
            Text("APPLY THIS PROFILE NOW", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
internal fun ConsoleTab(
    logs: List<String>,
    isRunning: Boolean,
    onRunCommand: (String) -> Unit,
    onClear: () -> Unit
) {
    var input by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                "Temp" to "dumpsys battery | grep temperature",
                "Thermal" to "dumpsys thermalservice | grep -iE \"IsStatusOverride|Thermal Status\"",
                "RAM Top 15" to "dumpsys meminfo -s | head -n 20",
                "Res" to "wm size && wm density",
                "Clocks" to "cat /sys/devices/system/cpu/cpu*/cpufreq/scaling_max_freq 2>/dev/null"
            ).forEach { (label, cmd) ->
                SleekChip(label, false) { onRunCommand(cmd) }
            }
            SleekChip("Clear", false, Danger) { onClear() }
        }

        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
