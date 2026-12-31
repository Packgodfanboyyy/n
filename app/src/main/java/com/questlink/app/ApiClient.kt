package com.questlink.app

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ApiException(val code: Int, message: String) : Exception("HTTP $code: $message")

class ApiClient(private val base: String = Config.API_BASE) {

    data class Link(val deviceId: String, val deviceToken: String)

    private fun open(path: String, method: String, token: String? = null): HttpURLConnection {
        val conn = URL(base + path).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.connectTimeout = 10_000
        conn.readTimeout = 30_000
        if (token != null) conn.setRequestProperty("X-Device-Token", token)
        if (method == "POST") {
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
        }
        return conn
    }

    private fun writeJson(conn: HttpURLConnection, body: JSONObject) {
        conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
    }

    private fun readBody(conn: HttpURLConnection): String {
        val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
        return stream?.bufferedReader()?.use { it.readText() } ?: ""
    }

    // Sends only the link key. The pairing code never leaves the headset.
    // The server reads codename and build from the headset itself.
    fun linkDevice(key: String): Link {
        val conn = open("/api/devices/link", "POST")
        writeJson(conn, JSONObject().put("key", key))
        val code = conn.responseCode
        val text = readBody(conn)
        if (code !in 200..299) throw ApiException(code, text)
        val json = JSONObject(text)
        return Link(json.getString("deviceId"), json.getString("deviceToken"))
    }

    // Returns null when there is no work waiting (HTTP 204).
    fun nextCommand(token: String): Pair<String, String>? {
        val conn = open("/api/device/commands", "GET", token)
        val code = conn.responseCode
        if (code == 204) return null
        val text = readBody(conn)
        if (code !in 200..299) throw ApiException(code, text)
        val json = JSONObject(text)
        return Pair(json.getString("cmdId"), json.getString("command"))
    }

    fun sendResult(token: String, cmdId: String, output: String) {
        val conn = open("/api/device/results", "POST", token)
        writeJson(conn, JSONObject().put("cmdId", cmdId).put("output", output))
        val code = conn.responseCode
        if (code !in 200..299) throw ApiException(code, readBody(conn))
    }
}
