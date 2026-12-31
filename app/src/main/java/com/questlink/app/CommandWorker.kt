package com.questlink.app

/**
 * Polls the server outward for queued commands, runs allowed ones through the
 * ADB layer, and sends the output back. Outbound only, so it works behind NAT.
 */
class CommandWorker(
    private val api: ApiClient,
    private val adb: AdbLayer,
    private val token: String,
    private val onStatus: (String) -> Unit
) {
    @Volatile private var running = false
    private var thread: Thread? = null

    fun start() {
        if (running) return
        running = true
        thread = Thread({ loop() }, "quest-link-worker").also { it.start() }
    }

    fun stop() {
        running = false
        thread?.interrupt()
    }

    private fun loop() {
        while (running) {
            try {
                val next = api.nextCommand(token)
                if (next == null) {
                    Thread.sleep(1500)
                    continue
                }
                val (cmdId, command) = next
                val output = if (allowed(command)) runSafely(command)
                             else "refused: command is not on the allowlist"
                api.sendResult(token, cmdId, output)
            } catch (e: InterruptedException) {
                break
            } catch (e: Exception) {
                onStatus("worker error: ${e.message}")
                Thread.sleep(5000)
            }
        }
    }

    private fun runSafely(command: String): String = try {
        adb.shell(command)
    } catch (e: Throwable) {
        "error: ${e.message}"
    }

    private fun allowed(cmd: String): Boolean {
        val c = cmd.trim()
        if (c.isEmpty() || c.length > Config.MAX_COMMAND_LEN) return false
        if (c.any { it in Config.FORBIDDEN_CHARS }) return false
        return Config.ALLOWED_PREFIXES.any { c == it || c.startsWith("$it ") }
    }
}
