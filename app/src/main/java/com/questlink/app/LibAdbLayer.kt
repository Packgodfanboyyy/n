package com.questlink.app

import android.content.Context
import io.github.muntashirakon.adb.AbsAdbConnectionManager

/**
 * ADB layer backed by libadb-android 3.1.1. The manager is QuestAdbConnectionManager,
 * a port of the library's sample. Keys live in the app's files dir.
 */
class LibAdbLayer(context: Context) : AdbLayer {

    private val manager: AbsAdbConnectionManager by lazy {
        QuestAdbConnectionManager.getInstance(context)
    }

    // README: pair(host, port, pairingCode) on the manager.
    override fun pair(host: String, pairPort: Int, pairingCode: String) {
        manager.pair(host, pairPort, pairingCode)
    }

    // README table: connect(host, port).
    override fun connect(host: String, port: Int) {
        manager.connect(host, port)
    }

    // SERVICES.md: "shell:command args". README: openStream("shell:") returns an AdbStream.
    override fun shell(command: String): String {
        require(command.startsWith("shell ")) { "only shell commands run on the headset" }
        val service = "shell:" + command.removePrefix("shell ")
        val stream = manager.openStream(service)
        return stream.openInputStream().use { it.readBytes().toString(Charsets.UTF_8) }
    }
}
