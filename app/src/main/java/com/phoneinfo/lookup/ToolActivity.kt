package com.phoneinfo.lookup

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ToolActivity : Activity() {

    private lateinit var input: EditText
    private lateinit var resultView: TextView
    private lateinit var statusView: TextView
    private var tool: String = "Mobile Number"
    private val DEV_URL = "https://t.me/AnonymouschatbotR"
    private val UPDATE_URL = "https://t.me/rajputbioh"

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun box(bg: Int, stroke: Int, r: Int) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(r).toFloat()
        setColor(bg)
        setStroke(dp(1), stroke)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (MainActivity.isExpired(this)) { showMsg("Version Expired", "Please update the app to continue.", UPDATE_URL, "Update Now"); return }
        if (MainActivity.isMaint(this)) { showMsg("Under Maintenance", "Service is temporarily unavailable.", DEV_URL, "Contact Owner"); return }
        tool = intent.getStringExtra("tool") ?: "Mobile Number"
        buildUi()
    }

    override fun onResume() {
        super.onResume()
        if (MainActivity.isExpired(this)) { showMsg("Version Expired", "Please update the app to continue.", UPDATE_URL, "Update Now"); return }
        if (MainActivity.isMaint(this)) { showMsg("Under Maintenance", "Service is temporarily unavailable.", DEV_URL, "Contact Owner"); return }
    }

    private fun showMsg(title: String, sub: String, url: String, btnText: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(24))
            setBackgroundColor(Color.parseColor("#F5F6F8"))
        }
        root.addView(TextView(this).apply {
            text = title; textSize = 22f; setTextColor(Color.parseColor("#0F172A"))
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = sub; textSize = 13f; setTextColor(Color.parseColor("#6B7280"))
            gravity = Gravity.CENTER; setPadding(0, dp(10), 0, dp(20))
        })
        root.addView(Button(this).apply {
            text = btnText; isAllCaps = false; setTextColor(Color.WHITE)
            background = box(Color.parseColor("#2563EB"), Color.parseColor("#2563EB"), 12)
            setOnClickListener { try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) {} }
        })
        val b2 = Button(this).apply {
            text = "Contact Owner"; isAllCaps = false; setTextColor(Color.WHITE)
            background = box(Color.parseColor("#0EA5E9"), Color.parseColor("#0EA5E9"), 12)
            setOnClickListener { try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(DEV_URL))) } catch (_: Exception) {} }
        }
        root.addView(b2, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(10) })
        setContentView(root)
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            setBackgroundColor(Color.parseColor("#F5F6F8"))
        }

        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val back = TextView(this).apply {
            text = "←"; textSize = 24f; setTextColor(Color.parseColor("#111827"))
            setPadding(dp(4), dp(4), dp(16), dp(4))
            setOnClickListener { finish() }
        }
        val title = TextView(this).apply {
            text = tool; textSize = 20f; setTextColor(Color.parseColor("#111827"))
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        top.addView(back); top.addView(title)
        root.addView(top)

        root.addView(TextView(this).apply {
            text = subtitle(tool); textSize = 12f; setTextColor(Color.parseColor("#6B7280"))
            setPadding(0, dp(2), 0, dp(16))
        })

        val inputBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = box(Color.WHITE, Color.parseColor("#E5E7EB"), 14)
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        inputBox.addView(TextView(this).apply {
            text = "SEARCH QUERY"; textSize = 10f; setTextColor(Color.parseColor("#9CA3AF")); letterSpacing = 0.08f
        })
        input = EditText(this).apply {
            hint = hintFor(tool)
            setHintTextColor(Color.parseColor("#9CA3AF"))
            setTextColor(Color.parseColor("#111827")); textSize = 16f
            inputType = InputType.TYPE_CLASS_TEXT
            filters = arrayOf(InputFilter.LengthFilter(80))
            background = null; setPadding(0, dp(6), 0, dp(4))
        }
        inputBox.addView(input)

        val searchBtn = Button(this).apply {
            text = "SEARCH"; isAllCaps = false; textSize = 15f; setTextColor(Color.WHITE)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            background = box(Color.parseColor("#2563EB"), Color.parseColor("#2563EB"), 12)
            setOnClickListener { doSearch() }
        }

        statusView = TextView(this).apply {
            text = ""; textSize = 11f; setTextColor(Color.parseColor("#2563EB")); setPadding(0, dp(10), 0, dp(6))
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = box(Color.WHITE, Color.parseColor("#E5E7EB"), 14)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        card.addView(TextView(this).apply {
            text = "RESULT"; textSize = 10f; setTextColor(Color.parseColor("#9CA3AF")); letterSpacing = 0.08f; setPadding(0, 0, 0, dp(8))
        })
        resultView = TextView(this).apply {
            text = "Enter query and tap Search"
            textSize = 13f; setTextColor(Color.parseColor("#111827"))
            typeface = Typeface.MONOSPACE; setTextIsSelectable(true); setLineSpacing(dp(2).toFloat(), 1f)
        }
        card.addView(ScrollView(this).apply { addView(resultView); isFillViewport = true })

        val contactBtn = Button(this).apply {
            text = "Contact Owner"; isAllCaps = false; textSize = 14f; setTextColor(Color.WHITE)
            background = box(Color.parseColor("#0EA5E9"), Color.parseColor("#0EA5E9"), 12)
            setOnClickListener { try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(DEV_URL))) } catch (_: Exception) {} }
        }

        root.addView(inputBox, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(searchBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(12) })
        root.addView(statusView)
        root.addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0).apply { weight = 1f; topMargin = dp(12) })
        root.addView(contactBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(12) })
        setContentView(root)
    }

    private fun subtitle(t: String): String = when (t) {
        "Mobile Number" -> "India · name, address, SIM details"
        "Telegram Username" -> "Telegram username lookup"
        "Telegram ID" -> "Telegram numeric ID info"
        "Truecaller" -> "Name & number lookup"
        "Pakistan CNIC" -> "CNIC details"
        "GST Search" -> "GST number search"
        "Pincode Info" -> "Pincode details"
        "Vehicle Info" -> "Vehicle registration info"
        "IFSC Code" -> "Bank branch details"
        "IP Address" -> "IP geolocation"
        "Weather" -> "City weather"
        else -> ""
    }

    private fun hintFor(t: String): String = when (t) {
        "Mobile Number" -> "10 digit mobile number"
        "Telegram Username" -> "@username"
        "Telegram ID" -> "Telegram numeric ID"
        "Truecaller" -> "10 digit number"
        "Pakistan CNIC" -> "13 digit CNIC"
        "GST Search" -> "Business name"
        "Pincode Info" -> "6 digit pincode"
        "Vehicle Info" -> "e.g. RJ14CV0002"
        "IFSC Code" -> "e.g. SBIN0001234"
        "IP Address" -> "e.g. 106.192.134.155"
        "Weather" -> "City name"
        else -> "Enter query"
    }

    private fun normalizeQuery(qRaw: String): String {
        val digits = qRaw.replace(Regex("[^0-9]"), "")
        return if (tool == "Mobile Number") {
            when {
                digits.length == 10 -> "91$digits"
                digits.length == 12 && digits.startsWith("91") -> digits
                digits.length == 11 && digits.startsWith("0") -> "91" + digits.substring(1)
                else -> qRaw.trim()
            }
        } else qRaw.trim()
    }

    private fun buildUrl(qRaw: String): String {
        val q = normalizeQuery(qRaw)
        return when (tool) {
            "Mobile Number" ->
                "https://deeposint.felixrdx.xyz/api/developer/Cyb3rB4nn3r/?key=9c8c8ebe8355255bb2c4cd2e002476cf&query=" + Uri.encode(q)
            "Telegram Username" ->
                "https://rootx-osint.in/?type=tg_num&key=NazzzX&query=" + Uri.encode(q)
            "Telegram ID" ->
                "https://rootx-osint.in/?type=leakosint&key=teamkorn&query=" + Uri.encode(q)
            "Truecaller" ->
                "https://rack-72au.onrender.com/truecaller?q=" + Uri.encode(q)
            "Pakistan CNIC" ->
                "https://rack-72au.onrender.com/pak-cnic?q=" + Uri.encode(q)
            "GST Search" ->
                "https://rack-gstinfo.vercel.app/all-search?name=" + Uri.encode(q)
            "Pincode Info" ->
                "https://rack-pincodeapi.vercel.app/api?search=" + Uri.encode(q)
            "Vehicle Info" ->
                "https://vehicleinfo-byrack.vercel.app/api?search=" + Uri.encode(q)
            "IFSC Code" ->
                "https://vercei-kappa.vercel.app/ifsc?code=" + Uri.encode(q)
            "IP Address" ->
                "https://ip-dwy8.onrender.com/api/rackipapi?ip=" + Uri.encode(q)
            "Weather" ->
                "https://rack-weather.vercel.app/api/weather/" + Uri.encode(q)
            else -> ""
        }
    }

    private fun doSearch() {
        val q = input.text.toString().trim()
        if (q.isBlank()) { statusView.text = "Enter query first"; return }
        statusView.text = "Searching..."; resultView.text = "Please wait..."
        Thread {
            val raw = fetch(buildUrl(q))
            runOnUiThread {
                statusView.text = "Done · " + tool
                val pretty = formatJson(raw)
                resultView.text = if (pretty.isNotBlank()) pretty else "No data / raw:\n" + raw.take(500)
            }
        }.start()
    }

    private fun fetch(url: String): String = try {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 8000; c.readTimeout = 12000
        c.instanceFollowRedirects = true
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10)")
        val code = c.responseCode
        val s = (if (code in 200..299) c.inputStream else c.errorStream)?.bufferedReader()?.readText() ?: ""
        if (code !in 200..299) "HTTP $code: ${s.take(200)}" else s
    } catch (e: Exception) { "ERR: ${e.message}" }

    private fun formatJson(t: String): String {
        return try {
            val sb = StringBuilder()
            val tr = t.trim()
            if (tr.startsWith("[")) walkArray(JSONArray(tr), 0, sb)
            else walkObject(JSONObject(tr), 0, sb)
            sb.toString().trim()
        } catch (_: Exception) { "" }
    }

    private fun skipKey(k: String): Boolean = k.lowercase().let {
        it.contains("developer") || it.contains("dev_name") || it.contains("devname") ||
            it.contains("api_key") || it.contains("rate_limit") || it.contains("key_expiry") ||
            it.contains("username") || it.contains("owner") || it.contains("admin") ||
            it.contains("credits") || it.contains("api_info")
    }

    private fun walkObject(o: JSONObject, d: Int, sb: StringBuilder) {
        val ks = o.keys(); val ind = "  ".repeat(d)
        while (ks.hasNext()) {
            val k = ks.next(); if (skipKey(k)) continue
            val v = o.get(k)
            when (v) {
                is JSONObject -> { sb.append(ind).append(k.replace("_", " ").uppercase()).append("\n"); walkObject(v, d + 1, sb) }
                is JSONArray -> { sb.append(ind).append(k.replace("_", " ").uppercase()).append("\n"); walkArray(v, d + 1, sb) }
                else -> if (v.toString().isNotBlank()) sb.append(ind).append(k.replace("_", " ")).append(": ").append(v).append("\n")
            }
        }
    }

    private fun walkArray(a: JSONArray, d: Int, sb: StringBuilder) {
        val ind = "  ".repeat(d)
        for (i in 0 until a.length()) {
            val v = a.get(i)
            when (v) {
                is JSONObject -> { sb.append(ind).append("• ").append(i + 1).append("\n"); walkObject(v, d + 1, sb) }
                is JSONArray -> walkArray(v, d + 1, sb)
                else -> sb.append(ind).append("• ").append(v).append("\n")
            }
        }
    }
}
