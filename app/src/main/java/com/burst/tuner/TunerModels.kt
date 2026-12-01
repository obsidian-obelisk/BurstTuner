package com.burst.tuner

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ShellStep(
    val label: String,
    val command: String,
    val allowDisconnect: Boolean = false
)

data class TunerProfile(
    val id: String,
    val name: String,
    val subtitle: String,
    val isBuiltIn: Boolean = false,
    val targetGameName: String = "Fortnite",
    val targetGamePackage: String = "com.epicgames.fortnite",
    val resPreset: String = "540p", // "1080p", "720p", "540p", "custom"
    val customWidth: Int = 540,
    val customHeight: Int = 1200,
    val customDpi: Int = 210,
    val force60Hz: Boolean = true,
    val thermalOverride: Boolean = true,
    val powerKeeperBlock: Boolean = true,
    val hyperOsHighPower: Boolean = true,
    val gameOomWhitelist: Boolean = true,
    val dozeWhitelist: Boolean = true,
    val maxCachedProcesses: Int = 2,
    val maxEmptySeconds: Int = 30,
    val appFreezer: Boolean = true,
    val disableBlurs: Boolean = true,
    val disableAnimations: Boolean = true,
    val preCompileTarget: Boolean = true,
    val killRamHogs: Boolean = true,
    val trimCaches: Boolean = true,
    val disableBluetooth: Boolean = true,
    val disableLocation: Boolean = true,
    val airplaneWifiOnly: Boolean = true,
    val podcastMode: String = "musicolet", // "none", "musicolet", "poweramp", "custom"
    val customPodcastPkg: String = "",
    val autoDisableDebugging: Boolean = true
) {
    fun resolvedTargetPackage(): String? = targetGamePackage.trim().takeIf { it.isNotEmpty() }

    fun resolvedPodcastPackage(): String? = when (podcastMode) {
        "musicolet" -> "in.krosbits.musicolet"
        "poweramp" -> "com.maxmpz.audioplayer"
        "custom" -> customPodcastPkg.trim().takeIf { it.isNotEmpty() }
        else -> null
    }

    fun resolutionHint(): String {
        val isFortnite = targetGamePackage.trim() == "com.epicgames.fortnite"
        return when (resPreset) {
            "540p" -> if (isFortnite) "540x1200 • Set Fortnite 3D Res = 80%" else "540x1200 • 75% fewer display pixels"
            "720p" -> if (isFortnite) "720x1600 • Set Fortnite 3D Res = 60%" else "720x1600 • 55% fewer display pixels"
            "1080p" -> if (isFortnite) "Native 1080p • Set Fortnite 3D Res = 40%" else "Native 1080p • Stock screen resolution"
            else -> {
                if (isFortnite) {
                    val pct = ((432f / customWidth.coerceAtLeast(360)) * 100f).toInt().coerceIn(35, 100)
                    "${customWidth}x${customHeight} • Suggested Fortnite 3D Res = ~$pct%"
                } else {
                    "${customWidth}x${customHeight} (${customDpi} dpi)"
                }
            }
        }
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("subtitle", subtitle)
        put("isBuiltIn", isBuiltIn)
        put("targetGameName", targetGameName)
        put("targetGamePackage", targetGamePackage)
        put("resPreset", resPreset)
        put("customWidth", customWidth)
        put("customHeight", customHeight)
        put("customDpi", customDpi)
        put("force60Hz", force60Hz)
        put("thermalOverride", thermalOverride)
        put("powerKeeperBlock", powerKeeperBlock)
        put("hyperOsHighPower", hyperOsHighPower)
        put("gameOomWhitelist", gameOomWhitelist)
        put("dozeWhitelist", dozeWhitelist)
        put("maxCachedProcesses", maxCachedProcesses)
        put("maxEmptySeconds", maxEmptySeconds)
        put("appFreezer", appFreezer)
        put("disableBlurs", disableBlurs)
        put("disableAnimations", disableAnimations)
        put("preCompileTarget", preCompileTarget)
        put("killRamHogs", killRamHogs)
        put("trimCaches", trimCaches)
        put("disableBluetooth", disableBluetooth)
        put("disableLocation", disableLocation)
        put("airplaneWifiOnly", airplaneWifiOnly)
        put("podcastMode", podcastMode)
        put("customPodcastPkg", customPodcastPkg)
        put("autoDisableDebugging", autoDisableDebugging)
    }

    companion object {
        fun fromJson(o: JSONObject): TunerProfile = TunerProfile(
            id = o.optString("id", System.currentTimeMillis().toString()),
            name = o.optString("name", "Custom Profile"),
            subtitle = o.optString("subtitle", "Custom build"),
            isBuiltIn = o.optBoolean("isBuiltIn", false),
            targetGameName = o.optString("targetGameName", "Fortnite"),
            targetGamePackage = o.optString("targetGamePackage", "com.epicgames.fortnite"),
            resPreset = o.optString("resPreset", "540p"),
            customWidth = o.optInt("customWidth", 540),
            customHeight = o.optInt("customHeight", 1200),
            customDpi = o.optInt("customDpi", 210),
            force60Hz = o.optBoolean("force60Hz", true),
            thermalOverride = o.optBoolean("thermalOverride", true),
            powerKeeperBlock = o.optBoolean("powerKeeperBlock", true),
            hyperOsHighPower = o.optBoolean("hyperOsHighPower", true),
            gameOomWhitelist = o.optBoolean("gameOomWhitelist", true),
            dozeWhitelist = o.optBoolean("dozeWhitelist", true),
            maxCachedProcesses = o.optInt("maxCachedProcesses", 2),
            maxEmptySeconds = o.optInt("maxEmptySeconds", 30),
            appFreezer = o.optBoolean("appFreezer", true),
            disableBlurs = o.optBoolean("disableBlurs", true),
            disableAnimations = o.optBoolean("disableAnimations", true),
            preCompileTarget = o.optBoolean("preCompileTarget", true),
            killRamHogs = o.optBoolean("killRamHogs", true),
            trimCaches = o.optBoolean("trimCaches", true),
            disableBluetooth = o.optBoolean("disableBluetooth", true),
            disableLocation = o.optBoolean("disableLocation", true),
            airplaneWifiOnly = o.optBoolean("airplaneWifiOnly", true),
            podcastMode = o.optString("podcastMode", "musicolet"),
            customPodcastPkg = o.optString("customPodcastPkg", ""),
            autoDisableDebugging = o.optBoolean("autoDisableDebugging", true)
        )
    }
}

object ProfileDefaults {
    fun builtIns(): List<TunerProfile> = listOf(
        TunerProfile(
            id = "preset_540_max",
            name = "540p Max Burst + Podcast",
            subtitle = "540x1200 • Musicolet protected • Full RAM & thermal bypass",
            isBuiltIn = true,
            resPreset = "540p",
            podcastMode = "musicolet"
        ),
        TunerProfile(
            id = "preset_720_clean",
            name = "720p Clean HUD",
            subtitle = "720x1600 • Sharper menus • Full RAM & thermal bypass",
            isBuiltIn = true,
            resPreset = "720p",
            podcastMode = "musicolet"
        ),
        TunerProfile(
            id = "preset_pure_solo",
            name = "540p Pure Gaming (No Audio App)",
            subtitle = "540x1200 • Max 1 cached app • Zero background audio",
            isBuiltIn = true,
            resPreset = "540p",
            maxCachedProcesses = 1,
            podcastMode = "none"
        ),
        TunerProfile(
            id = "preset_native_safe",
            name = "Native 1080p Tuned",
            subtitle = "1080x2400 • Stock resolution • Full optimizations",
            isBuiltIn = true,
            resPreset = "1080p",
            podcastMode = "musicolet"
        )
    )
}

class ProfileStore(context: Context) {
    private val prefs = context.getSharedPreferences("burst_tuner_prefs", Context.MODE_PRIVATE)

    fun load(): List<TunerProfile> {
        val raw = prefs.getString("profiles_json", null) ?: return ProfileDefaults.builtIns()
        return try {
            val arr = JSONArray(raw)
            val list = buildList {
                for (i in 0 until arr.length()) {
                    add(TunerProfile.fromJson(arr.getJSONObject(i)))
                }
            }
            list.ifEmpty { ProfileDefaults.builtIns() }
        } catch (_: Throwable) {
            ProfileDefaults.builtIns()
        }
    }

    fun save(profiles: List<TunerProfile>) {
        val arr = JSONArray()
        profiles.forEach { arr.put(it.toJson()) }
        prefs.edit().putString("profiles_json", arr.toString()).apply()
    }

    fun getSelectedId(): String = prefs.getString("selected_id", "preset_540_max") ?: "preset_540_max"

    fun setSelectedId(id: String) {
        prefs.edit().putString("selected_id", id).apply()
    }
}

object CommandEngine {
    private const val BASE_OOM_LIST = "com.tencent.dm,com.mobile.legends,com.miHoYo.bh3.bilibili"

    private val hogPackages = listOf(
        "com.android.chrome",
        "com.google.android.youtube",
        "com.google.android.googlequicksearchbox",
        "com.android.vending",
        "com.google.android.apps.wellbeing",
        "com.mi.globalbrowser",
        "com.android.thememanager",
        "com.miui.gallery",
        "com.miui.player",
        "com.miui.videoplayer",
        "com.facebook.katana",
        "com.instagram.android",
        "com.zhiliaoapp.musically",
        "com.whatsapp",
        "com.discord",
        "com.google.android.inputmethod.latin"
    )

    fun buildApplySteps(p: TunerProfile): List<ShellStep> = buildList {
        val targetPkg = p.resolvedTargetPackage()
        val podcastPkg = p.resolvedPodcastPackage()

        if (p.thermalOverride) {
            add(ShellStep("Thermal override -> 0", "cmd thermalservice override-status 0"))
        }
        if (p.powerKeeperBlock) {
            add(
                ShellStep(
                    "Block PowerKeeper throttler",
                    "appops set com.miui.powerkeeper WRITE_SETTINGS deny && " +
                        "appops set com.miui.powerkeeper GET_USAGE_STATS deny && " +
                        "appops set com.miui.powerkeeper RUN_IN_BACKGROUND deny"
                )
            )
        }
        if (p.hyperOsHighPower) {
            add(ShellStep("HyperOS power_mode -> high", "settings put system power_mode high"))
        }
        if (p.gameOomWhitelist && targetPkg != null) {
            val fullList = if (BASE_OOM_LIST.contains(targetPkg)) BASE_OOM_LIST else "$BASE_OOM_LIST,$targetPkg"
            add(
                ShellStep(
                    "HyperOS Game OOM whitelist (${p.targetGameName})",
                    "settings put system perf_game_oom_enable true && " +
                        "settings put system perf_proc_game_List \"$fullList\""
                )
            )
        }
        if (p.dozeWhitelist && targetPkg != null) {
            add(
                ShellStep(
                    "Doze whitelist ${p.targetGameName}",
                    "dumpsys deviceidle whitelist +$targetPkg && " +
                        "am set-standby-bucket $targetPkg active"
                )
            )
        }
        if (podcastPkg != null && podcastPkg != targetPkg) {
            add(
                ShellStep(
                    "Protect background app ($podcastPkg)",
                    "dumpsys deviceidle whitelist +$podcastPkg && am set-standby-bucket $podcastPkg active"
                )
            )
        }

        val emptyMillis = p.maxEmptySeconds * 1000L
        add(
            ShellStep(
                "RAM cached limit=${p.maxCachedProcesses}, evict=${p.maxEmptySeconds}s",
                "device_config set_sync_disabled_for_tests persistent && " +
                    "device_config put activity_manager max_cached_processes ${p.maxCachedProcesses} && " +
                    "device_config put activity_manager max_empty_time_millis $emptyMillis"
            )
        )
        if (p.appFreezer) {
            add(ShellStep("Enable cached app freezer", "settings put global cached_apps_freezer enabled"))
        }
        if (p.force60Hz) {
            add(
                ShellStep(
                    "Lock display to 60Hz",
                    "settings put system user_refresh_rate 60 && " +
                        "settings put system peak_refresh_rate 60.0 && " +
                        "settings put system min_refresh_rate 60.0"
                )
            )
        }
        if (p.disableBlurs) {
            add(
                ShellStep(
                    "Disable OS blurs & transparency",
                    "settings put global disable_window_blurs 1 && " +
                        "settings put global accessibility_reduce_transparency 1"
                )
            )
        }
        if (p.disableAnimations) {
            add(
                ShellStep(
                    "Disable animations (0x)",
                    "settings put global window_animation_scale 0 && " +
                        "settings put global transition_animation_scale 0 && " +
                        "settings put global animator_duration_scale 0"
                )
            )
        }
        if (p.disableLocation) {
            add(ShellStep("Turn off GPS / Location", "settings put secure location_mode 0"))
        }
        if (p.disableBluetooth) {
            add(ShellStep("Turn off Bluetooth", "svc bluetooth disable"))
        }
        if (p.airplaneWifiOnly) {
            add(
                ShellStep(
                    "Airplane Mode ON + Wi-Fi ON",
                    "cmd connectivity airplane-mode enable && sleep 1 && " +
                        "cmd wifi set-wifi-enabled enabled; svc wifi enable"
                )
            )
        }

        when (p.resPreset) {
            "540p" -> add(ShellStep("Resolution -> 540x1200 (210 dpi)", "wm size 540x1200 && wm density 210"))
            "720p" -> add(ShellStep("Resolution -> 720x1600 (280 dpi)", "wm size 720x1600 && wm density 280"))
            "custom" -> add(
                ShellStep(
                    "Resolution -> ${p.customWidth}x${p.customHeight} (${p.customDpi} dpi)",
                    "wm size ${p.customWidth}x${p.customHeight} && wm density ${p.customDpi}"
                )
            )
        }

        if (p.preCompileTarget && targetPkg != null) {
            add(
                ShellStep(
                    "Compile ${p.targetGameName} ART (speed)",
                    "cmd package compile -m speed -f $targetPkg"
                )
            )
        }
        if (p.killRamHogs) {
            val filtered = hogPackages.filterNot { it == podcastPkg || it == targetPkg }
            val cmd = filtered.joinToString("; ") { "am force-stop $it 2>/dev/null" }
            add(ShellStep("Force-stop RAM hogs", cmd))
        }
        if (p.trimCaches) {
            add(ShellStep("Trim caches & kill idle apps", "pm trim-caches 2000M && am kill-all"))
        }
        if (p.autoDisableDebugging) {
            add(
                ShellStep(
                    "Disable USB & Wireless Debugging",
                    "settings put global adb_enabled 0; settings put global adb_wifi_enabled 0",
                    allowDisconnect = true
                )
            )
        }
    }

    fun buildRevertSteps(p: TunerProfile): List<ShellStep> = buildList {
        val targetPkg = p.resolvedTargetPackage()
        val podcastPkg = p.resolvedPodcastPackage()

        add(ShellStep("Reset resolution & DPI", "wm size reset && wm density reset"))
        add(ShellStep("Reset thermal override", "cmd thermalservice reset"))
        add(ShellStep("Restore PowerKeeper permissions", "appops reset com.miui.powerkeeper"))
        add(
            ShellStep(
                "Restore HyperOS power & OOM defaults",
                "settings put system power_mode middle && " +
                    "settings put system perf_game_oom_enable \"\" && " +
                    "settings put system perf_proc_game_List \"$BASE_OOM_LIST\""
            )
        )
        add(
            ShellStep(
                "Restore Doze whitelist",
                buildString {
                    append("dumpsys deviceidle whitelist -com.epicgames.fortnite")
                    if (targetPkg != null && targetPkg != "com.epicgames.fortnite") {
                        append(" ; dumpsys deviceidle whitelist -$targetPkg")
                    }
                    if (podcastPkg != null) {
                        append(" ; dumpsys deviceidle whitelist -$podcastPkg")
                    }
                }
            )
        )
        add(
            ShellStep(
                "Restore RAM limits & freezer",
                "device_config delete activity_manager max_cached_processes; " +
                    "device_config delete activity_manager max_empty_time_millis; " +
                    "device_config set_sync_disabled_for_tests none; " +
                    "settings put global cached_apps_freezer default"
            )
        )
        add(
            ShellStep(
                "Restore 90Hz & UI animations/blurs",
                "settings put system user_refresh_rate 90; " +
                    "settings delete system peak_refresh_rate; " +
                    "settings delete system min_refresh_rate; " +
                    "settings put global disable_window_blurs 0; " +
                    "settings put global accessibility_reduce_transparency 0; " +
                    "settings put global window_animation_scale 1; " +
                    "settings put global transition_animation_scale 1; " +
                    "settings put global animator_duration_scale 1"
            )
        )
        add(
            ShellStep(
                "Restore radios & GPS",
                "cmd connectivity airplane-mode disable; " +
                    "settings put secure location_mode 3; " +
                    "svc bluetooth enable"
            )
        )
        if (targetPkg != null) {
            add(ShellStep("Reset ${p.targetGameName} ART profile", "cmd package compile --reset $targetPkg"))
        }
    }
}
