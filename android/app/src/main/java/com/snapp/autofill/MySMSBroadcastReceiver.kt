package com.snapp.autofill

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Status

class MySMSBroadcastReceiver : BroadcastReceiver() {

    private var listener: Listener? = null

    fun initListener(listener: Listener) {
        this.listener = listener
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == SmsRetriever.SMS_RETRIEVED_ACTION) {
            val extras = intent.extras
            extras?.let {
                val status = it.get(SmsRetriever.EXTRA_STATUS) as? Status
                if (status?.statusCode == CommonStatusCodes.SUCCESS) {
                    val message = it.getString(SmsRetriever.EXTRA_SMS_MESSAGE)
                    val otp = Regex("\\d{6,}").find(message ?: "")?.value
                    Log.d("OTPModule", "Extracted OTP: $otp")
                    listener?.onOtpReceived(otp)
                } else {
                    Log.e("OTPModule", "SMS retrieval failed with status: $status")
                }
            }
        }
    }

    interface Listener {
        fun onOtpReceived(value: String?)
    }
}
//
//package com.snapp.autofill
//
//import android.content.BroadcastReceiver
//import android.content.Context
//import android.content.Intent
//import android.os.Bundle
//import android.util.Log
//import com.google.android.gms.auth.api.phone.SmsRetriever
//
//class MySMSBroadcastReceiver : BroadcastReceiver() {
//
//    interface Listener {
//        fun onOtpReceived(value: String?)
//    }
//
//    private var listener: Listener? = null
//
//    fun initListener(listener: Listener) {
//        this.listener = listener
//    }
//
//    override fun onReceive(context: Context?, intent: Intent?) {
//        if (intent == null || intent.action != SmsRetriever.SMS_RETRIEVED_ACTION) return
//
//        val extras: Bundle? = intent.extras
//        val status = extras?.get(SmsRetriever.EXTRA_STATUS) as? com.google.android.gms.common.api.Status
//
//        when (status?.statusCode) {
//            com.google.android.gms.common.api.CommonStatusCodes.SUCCESS -> {
//                val message = extras.getString(SmsRetriever.EXTRA_SMS_MESSAGE)
//                Log.d("MySMSReceiver", "SMS received: $message")
//                val otp = parseOTP(message)
//                listener?.onOtpReceived(otp)
//            }
//            com.google.android.gms.common.api.CommonStatusCodes.TIMEOUT -> {
//                Log.e("MySMSReceiver", "SMS Retriever Timeout")
//                listener?.onOtpReceived(null)
//            }
//            else -> {
//                Log.e("MySMSReceiver", "SMS Retriever Unknown status: ${status?.statusCode}")
//                listener?.onOtpReceived(null)
//            }
//        }
//    }
//
//    // Simple OTP parsing logic - adjust regex if your OTP format differs
//    private fun parseOTP(message: String?): String? {
//        if (message == null) return null
//
//        // Commonly OTPs are 4-6 digit numbers - adjust regex if needed
//        val otpRegex = Regex("(\\d{6,})")
//        val match = otpRegex.find(message)
//        return match?.value
//    }
//}
