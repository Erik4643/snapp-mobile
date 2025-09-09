
package com.snapp.autofill

import android.content.Context
import android.content.IntentFilter
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.modules.core.DeviceEventManagerModule
import com.google.android.gms.auth.api.phone.SmsRetriever

class OTPModule(private val reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {

    private var receiver: MySMSBroadcastReceiver? = null
    private var isReceiverRegistered = false

    override fun getName(): String = "OTPModule"

    private fun sendEvent(eventName: String, data: String?) {
        reactContext
            .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            .emit(eventName, data)
    }

    private fun registerReceiver(context: Context) {
        receiver = MySMSBroadcastReceiver().apply {
            initListener(object : MySMSBroadcastReceiver.Listener {
                override fun onOtpReceived(value: String?) {
                    sendEvent("onOTPReceived", value)
                    unregisterReceiver(context)
                    startSmsRetriever(context)
                }
            })
        }

        val filter = IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            ContextCompat.registerReceiver(
                context,
                receiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }
        isReceiverRegistered = true
    }

    private fun unregisterReceiver(context: Context) {
        if (isReceiverRegistered) {
            try {
                context.unregisterReceiver(receiver)
            } catch (e: Exception) {
                Log.e("OTPModule", "Unregister failed: ${e.message}")
            }
            isReceiverRegistered = false
            receiver = null
        }
    }

    private fun startSmsRetriever(context: Context) {
        val task = SmsRetriever.getClient(context).startSmsRetriever()
        task.addOnSuccessListener {
            registerReceiver(context)
        }
        task.addOnFailureListener {
            sendEvent("onOTPError", "Failed to start SMS retriever")
        }
    }

    @ReactMethod
    fun startListeningForOTP() {
        startSmsRetriever(reactContext)
    }

    @ReactMethod
    fun stopListeningForOTP() {
        unregisterReceiver(reactContext)
    }

    // ✅ Required for NativeEventEmitter in RN >= 0.65
    @ReactMethod
    fun addListener(eventName: String?) {
        // No-op: Required for RN to work with NativeEventEmitter
    }

    @ReactMethod
    fun removeListeners(count: Int) {
        // No-op: Required for RN to work with NativeEventEmitter
    }
}

