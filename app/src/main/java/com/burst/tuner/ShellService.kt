package com.burst.tuner

import kotlin.system.exitProcess

class ShellService : IShellService.Stub() {
    override fun destroy() {
        exitProcess(0)
    }

    override fun exec(command: String): String {
        return try {
            val process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(true)
                .start()
            val output = process.inputStream.bufferedReader().use { it.readText() }.trim()
            val code = process.waitFor()
            if (output.isEmpty()) "[exit=$code]" else "$output\n[exit=$code]"
        } catch (t: Throwable) {
            "[error] ${t.message ?: t.javaClass.simpleName}"
        }
    }
}
