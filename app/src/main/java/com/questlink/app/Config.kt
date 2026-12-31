package com.questlink.app

object Config {
    const val API_BASE = "https://adbquest.onrender.com"
    const val PREFS = "quest_link"
    const val PREF_DEVICE_ID = "device_id"
    const val PREF_DEVICE_TOKEN = "device_token"

    // Must match the server's rules. The server enforces them too.
    val ALLOWED_PREFIXES = listOf("devices", "shell getprop")
    const val FORBIDDEN_CHARS = ";|&\$`<>\\\n\r()[]{}*?~'\""
    const val MAX_COMMAND_LEN = 500
}
