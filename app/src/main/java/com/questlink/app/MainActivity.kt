package com.questlink.app

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private val io = Executors.newSingleThreadExecutor()
    private val ui = Handler(Looper.getMainLooper())
    private val api = ApiClient()
    private lateinit var adb: AdbLayer
    private var worker: CommandWorker? = null

    private lateinit var hostEdit: EditText
    private lateinit var connectPortEdit: EditText
    private lateinit var pairPortEdit: EditText
    private lateinit var pairCodeEdit: EditText
    private lateinit var linkKeyEdit: EditText
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        adb = LibAdbLayer(applicationContext)

        hostEdit = findViewById(R.id.hostEdit)
        connectPortEdit = findViewById(R.id.connectPortEdit)
        pairPortEdit = findViewById(R.id.pairPortEdit)
        pairCodeEdit = findViewById(R.id.pairCodeEdit)
        linkKeyEdit = findViewById(R.id.linkKeyEdit)
        statusText = findViewById(R.id.statusText)

        findViewById<Button>(R.id.linkButton).setOnClickListener { startLink() }
    }

    private fun status(msg: String) {
        ui.post { statusText.text = msg }
    }

    private fun startLink() {
        val host = hostEdit.text.toString().trim()
        val connectPort = connectPortEdit.text.toString().trim().toIntOrNull()
        val pairPort = pairPortEdit.text.toString().trim().toIntOrNull()
        val code = pairCodeEdit.text.toString().trim()
        val key = linkKeyEdit.text.toString().trim().uppercase()

        if (host.isEmpty() || connectPort == null || connectPort !in 1..65535 ||
            pairPort == null || pairPort !in 1..65535 ||
            !code.matches(Regex("\\d{6}")) || key.isEmpty()) {
            status("check every field: port numbers, 6-digit code, and the link key")
            return
        }

        io.execute {
            try {
                status("pairing...")
                adb.pair(host, pairPort, code)
                ui.post { pairCodeEdit.setText("") }   // clear the code once used

                status("connecting...")
                adb.connect(host, connectPort)

                status("linking to the website...")
                val link = api.linkDevice(key)
                getSharedPreferences(Config.PREFS, MODE_PRIVATE).edit()
                    .putString(Config.PREF_DEVICE_ID, link.deviceId)
                    .putString(Config.PREF_DEVICE_TOKEN, link.deviceToken)
                    .apply()

                worker?.stop()
                worker = CommandWorker(api, adb, link.deviceToken) { msg -> status(msg) }.also { it.start() }

                status("linked. the website is reading the build now.")
            } catch (e: NotImplementedError) {
                status("ADB layer not wired yet: ${e.message}")
            } catch (e: ApiException) {
                status("website said no: ${e.message}")
            } catch (e: Exception) {
                status("failed: ${e.message}")
            }
        }
    }

    override fun onDestroy() {
        worker?.stop()
        io.shutdownNow()
        super.onDestroy()
    }
}
