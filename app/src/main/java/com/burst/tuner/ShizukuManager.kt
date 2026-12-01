package com.burst.tuner

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.DeadObjectException
import android.os.IBinder
import android.provider.Settings
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import rikka.shizuku.Shizuku

enum class ShizukuStatus {
    NOT_RUNNING,
    NO_PERMISSION,
    READY
}

data class LaunchableApp(
    val label: String,
    val packageName: String
)

object ShizukuManager {
    private const val REQ_CODE = 1001
    private var initialized = false

    private val _status = MutableStateFlow(ShizukuStatus.NOT_RUNNING)
    val status: StateFlow<ShizukuStatus> = _status

    private var service: IShellService? = null
    private var pendingBind: CompletableDeferred<IShellService>? = null

    private val args = Shizuku.UserServiceArgs(
        ComponentName(BuildConfig.APPLICATION_ID, ShellService::class.java.name)
    )
        .daemon(false)
        .processNameSuffix("shell")
        .debuggable(BuildConfig.DEBUG)
        .version(BuildConfig.VERSION_CODE)

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val stub = if (binder != null && binder.isBinderAlive) {
                IShellService.Stub.asInterface(binder)
            } else null
            service = stub
            if (stub != null) {
                pendingBind?.complete(stub)
            } else {
                pendingBind?.completeExceptionally(IllegalStateException("Null Shizuku binder"))
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
        }
    }

    fun init() {
        if (initialized) {
            refreshStatus()
            return
        }
        initialized = true
        Shizuku.addBinderReceivedListenerSticky { refreshStatus() }
        Shizuku.addBinderDeadListener {
            service = null
            _status.value = ShizukuStatus.NOT_RUNNING
        }
        Shizuku.addRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == REQ_CODE) {
                _status.value = if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    ShizukuStatus.READY
                } else {
                    ShizukuStatus.NO_PERMISSION
                }
            }
        }
        refreshStatus()
    }

    fun refreshStatus() {
        _status.value = when {
            !Shizuku.pingBinder() -> ShizukuStatus.NOT_RUNNING
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> ShizukuStatus.READY
            else -> ShizukuStatus.NO_PERMISSION
        }
    }

    fun requestPermission() {
        if (!Shizuku.pingBinder()) {
            _status.value = ShizukuStatus.NOT_RUNNING
            return
        }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
            _status.value = ShizukuStatus.READY
        } else {
            Shizuku.requestPermission(REQ_CODE)
        }
    }

    private suspend fun getService(): IShellService = withContext(Dispatchers.IO) {
        val current = service
        if (current != null && current.asBinder().isBinderAlive) return@withContext current

        val deferred = CompletableDeferred<IShellService>()
        pendingBind = deferred
        Shizuku.bindUserService(args, connection)
        withTimeout(7_000L) { deferred.await() }
    }

    suspend fun run(command: String, allowDisconnect: Boolean = false): String = withContext(Dispatchers.IO) {
        try {
            val svc = getService()
            svc.exec(command)
        } catch (e: DeadObjectException) {
            service = null
            refreshStatus()
            if (allowDisconnect) {
                "Debugging stopped (Shizuku closed cleanly as expected)."
            } else {
                "[error] Shizuku disconnected: ${e.message}"
            }
        } catch (t: Throwable) {
            if (allowDisconnect && !Shizuku.pingBinder()) {
                service = null
                refreshStatus()
                "Debugging stopped (Shizuku closed cleanly as expected)."
            } else {
                "[error] ${t.message ?: t.javaClass.simpleName}"
            }
        }
    }

    fun getInstalledApps(context: Context): List<LaunchableApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        return pm.queryIntentActivities(intent, 0)
            .mapNotNull { ri ->
                val pkg = ri.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = ri.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
                LaunchableApp(label = label, packageName = pkg)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    fun openShizuku(context: Context): Boolean = launchApp(context, "moe.shizuku.privileged.api")

    fun launchApp(context: Context, packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        return if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        } else false
    }

    fun openDevOptions(context: Context) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Throwable) {
            context.startActivity(
                Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
