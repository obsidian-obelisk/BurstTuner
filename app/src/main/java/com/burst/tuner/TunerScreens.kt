package com.burst.tuner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
