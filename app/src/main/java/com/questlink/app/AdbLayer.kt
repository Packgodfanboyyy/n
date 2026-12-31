package com.questlink.app

/**
 * On-headset ADB layer. Pairing and shell commands run here.
 * The pairing code is used only on this device and is never sent to the server.
 *
 * NOT IMPLEMENTED YET. Needs an ADB client library (for example libadb-android).
 * Its exact API must be checked before it is wired in, so this is a marked stub.
 */
interface AdbLayer {
    fun pair(host: String, pairPort: Int, pairingCode: String)
    fun connect(host: String, port: Int)
    fun shell(command: String): String
}

class UnimplementedAdbLayer : AdbLayer {
    override fun pair(host: String, pairPort: Int, pairingCode: String) = notWired()
    override fun connect(host: String, port: Int) = notWired()
    override fun shell(command: String): String = notWired()

    private fun notWired(): Nothing = throw NotImplementedError("ADB layer not wired yet")
}
