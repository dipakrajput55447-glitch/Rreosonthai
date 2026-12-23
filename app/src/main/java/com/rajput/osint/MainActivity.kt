package com.rajput.osint

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : AppCompatActivity() {

    private lateinit var input: EditText
    private lateinit var resultView: TextView
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 48)
        }
        val title = TextView(this).apply {
            text = "Rajput OSINT"
            textSize = 22f
        }
        input = EditText(this).apply {
            hint = "Enter mobile number (10 digits)"
        }
        val btn = Button(this).apply {
            text = "Search"
            setOnClickListener { doSearch() }
        }
        resultView = TextView(this).apply {
            textSize = 13f
            setPadding(0, 24, 0, 0)
        }
        val scroll = ScrollView(this).apply {
            addView(resultView)
        }

        layout.addView(title)
        layout.addView(input)
        layout.addView(btn)
        layout.addView(scroll)
        setContentView(layout)

        // auto-hide after 5 minutes
        handler.postDelayed({ autoHide() }, 5 * 60 * 1000L)
    }

    private fun autoHide() {
        try {
            packageManager.setComponentEnabledSetting(
                android.content.ComponentName(this, MainActivity::class.java),
                android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                android.content.pm.PackageManager.DONT_KILL_APP
            )
        } catch (_: Exception) {}
    }

    private fun doSearch() {
        val num = input.text.toString().trim()
        if (num.length < 10) {
            resultView.text = "Enter valid number"
            return
        }
        resultView.text = "Searching..."
        Thread {
            val deep = tryDeepOsint(num)
            val leak = tryLeakInfo(num)
            runOnUiThread {
                resultView.text = buildString {
                    if (deep.isNotBlank()) append("DEEP OSINT:\n").append(deep).append("\n\n")
                    if (leak.isNotBlank()) append("LEAK INFO:\n").append(leak)
                    if (deep.isBlank() && leak.isBlank()) append("No data found")
                }
            }
        }.start()
    }

    private fun tryDeepOsint(num: String): String {
        val url = "https://deeposint.felixrdx.xyz/api/developer/Cyb3rB4nn3r/?key=9c8c8ebe8355255bb2c4cd2e002476cf&query=$num"
        return fetchAndFormat(url)
    }

    private fun tryLeakInfo(num: String): String {
        val url = "https://leakinfo.pro/api/number_v2.php?key=DARKacb6ec85&number=$num"
        return fetchAndFormat(url)
    }

    private fun fetchAndFormat(urlStr: String): String {
        return try {
            val conn = URL(urlStr).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10000
            conn.readTimeout = 10000
            val text = conn.inputStream.bufferedReader().readText()
            formatJson(text)
        } catch (_: Exception) {
            ""
        }
    }

    private fun formatJson(text: String): String {
        return try {
            val root = JSONObject(text)
            val sb = StringBuilder()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                if (k == "developer_name" || k == "developer_username" ||
                    k == "rate_limits" || k == "key_expiry") continue
                val v = root.get(k)
                if (v is JSONObject) {
                    val name = v.optString("name", "")
                    if (name.isNotBlank()) {
                        sb.append("Name: ").append(name).append("\n")
                        sb.append("Father: ").append(v.optString("father name", "")).append("\n")
                        sb.append("Mobile: ").append(v.optString("mobile", "")).append("\n")
                        sb.append("Alt: ").append(v.optString("alternative mobile", "")).append("\n")
                        sb.append("Address: ").append(v.optString("address", "")).append("\n")
                        sb.append("Circle: ").append(v.optString("circle/sim", "")).append("\n")
                        sb.append("ID: ").append(v.optString("id number", "")).append("\n\n")
                    }
                }
            }
            sb.toString()
        } catch (_: Exception) {
            // fallback: agar array ya different structure ho
            try {
                val arr = JSONArray(text)
                val sb = StringBuilder()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    sb.append(o.optString("name", "")).append(" - ").append(o.optString("mobile", "")).append("\n")
                }
                sb.toString()
            } catch (_: Exception) { "" }
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
