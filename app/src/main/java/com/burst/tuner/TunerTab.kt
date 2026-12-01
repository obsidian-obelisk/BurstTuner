package com.burst.tuner

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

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
