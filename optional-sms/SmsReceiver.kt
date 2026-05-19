package com.cardtracker.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import org.json.JSONArray
import org.json.JSONObject

/**
 * [선택 기능] 들어오는 문자 중 카드 결제/승인 문자를 가로채 대기열(SharedPreferences)에 저장합니다.
 * 앱이 다시 열릴 때 MainActivity 가 이 대기열을 읽어 WebView 의 importSms() 로 전달합니다.
 *
 * 사용하려면 optional-sms/INTEGRATION.md 를 따라 매니페스트·권한·MainActivity 를 수정하세요.
 */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        // 멀티파트 문자를 하나로 합침
        val body = messages.joinToString("") { it.messageBody ?: "" }

        // 카드 결제로 보이는 문자만 통과 (스팸·일반 문자 제외)
        if (!body.contains("승인") && !body.contains("결제") && !body.contains("취소")) return
        if (!body.contains("원")) return

        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val queue = JSONArray(prefs.getString(KEY_QUEUE, "[]"))
        queue.put(JSONObject().put("text", body))
        prefs.edit().putString(KEY_QUEUE, queue.toString()).apply()
    }

    companion object {
        const val PREFS = "pending_sms"
        const val KEY_QUEUE = "queue"
    }
}
