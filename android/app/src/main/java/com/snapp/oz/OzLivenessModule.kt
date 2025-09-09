package com.snapp.oz

import android.app.Activity
import android.content.Intent
import android.util.Log
import com.facebook.react.bridge.*
import com.ozforensics.liveness.sdk.core.OzLivenessSDK
import com.ozforensics.liveness.sdk.network.OzConnection
import com.ozforensics.liveness.sdk.security.LicenseSource
import com.ozforensics.liveness.sdk.core.OzLivenessResultCode
import com.ozforensics.liveness.sdk.core.model.OzAction
import com.ozforensics.liveness.sdk.core.model.OzAbstractMedia
import com.ozforensics.liveness.sdk.core.StatusListener
import com.ozforensics.liveness.sdk.exceptions.OzException
import com.snapp.R

class OzLivenessModule(reactContext: ReactApplicationContext) :
    ReactContextBaseJavaModule(reactContext), ActivityEventListener {

    private var livenessPromise: Promise? = null
    private var sdkInitialized: Boolean = false
    private var token: String? = null

    init {
        reactContext.addActivityEventListener(this)
    }

    override fun getName(): String = "OzLivenessModule"

    /** Initialize SDK and set API connection */
    @ReactMethod
    fun initializeSDKWithHost(host: String, username: String, password: String, promise: Promise) {
        try {
            // Initialize license
//            OzLivenessSDK.init(
//                reactApplicationContext,
//                // listOf(LicenseSource.LicenseAssetId(R.raw.forensics))
//
//            )
try {
    OzLivenessSDK.init(
        reactApplicationContext,
        listOf(LicenseSource.LicenseAssetId(R.raw.forensics))
    )
    Log.i("OzLivenessModule", "✅ SDK initialized")
      
} catch (e: Exception) {
    Log.e("OzLivenessModule", "❌ SDK init failed: ${e.message}", e)
}


            // Set API connection
            OzLivenessSDK.setApiConnection(
                OzConnection.fromCredentials(host, username, password),
                object : StatusListener<String?> {
                    override fun onSuccess(result: String?) {
                        sdkInitialized = true
                        token = result // save token
                        promise.resolve(result ?: "")
                        Log.i("OzLivenessModule", "✅ SDK initialized with token")
                    }

                    override fun onError(error: OzException) {
                        sdkInitialized = false
                        promise.reject("INIT_ERROR", error.message, error)
                        Log.e("OzLivenessModule", "SDK initialization failed: ${error.message}")
                    }
                }
            )
        } catch (e: Exception) {
            sdkInitialized = false
            promise.reject("INIT_EXCEPTION", e.message, e)
        }
    }

    /** Start Liveness Session */
    @ReactMethod
    fun startLiveness(promise: Promise) {
        if (!sdkInitialized) {
            promise.reject("NOT_INITIALIZED", "SDK is not initialized")
            return
        }

        val activity = currentActivity
        if (activity == null) {
            promise.reject("NO_ACTIVITY", "Current activity is null")
            return
        }

        if (token.isNullOrEmpty()) {
            promise.reject("NO_TOKEN", "Token not available. Re-initialize SDK.")
            return
        }

        livenessPromise = promise

        try {
          val actions = listOf(OzAction.Scan)  
val intent = OzLivenessSDK.createStartIntent(actions)

activity.runOnUiThread {
    activity.startActivityForResult(intent, REQUEST_CODE_SDK)
}

Log.i("OzLivenessModule", "✅ Liveness session started")
        } catch (e: Exception) {
            promise.reject("LIVENESS_ERROR", e.message, e)
            Log.e("OzLivenessModule", "Failed to start liveness: ${e.message}")
        }
    }

    /** Handle result */
    override fun onActivityResult(activity: Activity?, requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode != REQUEST_CODE_SDK) return
        val promise = livenessPromise ?: return

        try {
            when (resultCode) {
                OzLivenessResultCode.SUCCESS -> {
                    val mediaList: List<OzAbstractMedia>? = OzLivenessSDK.getResultFromIntent(data)
                    val map: WritableMap = Arguments.createMap()
                    val mediaArray: WritableArray = Arguments.createArray()

                    mediaList?.forEach { media ->
                        val uriField = media.javaClass.getDeclaredField("uri")
                        uriField.isAccessible = true
                        val uriValue = uriField.get(media)?.toString()
                        if (!uriValue.isNullOrEmpty()) {
                            val mediaMap: WritableMap = Arguments.createMap()
                            if (uriValue.endsWith(".mp4") || uriValue.contains("video")) {
                                mediaMap.putString("video", uriValue)
                            } else {
                                mediaMap.putString("image", uriValue)
                            }
                            mediaArray.pushMap(mediaMap)
                        }
                    }

                    map.putBoolean("passed", true)
                    map.putArray("media", mediaArray)
                    promise.resolve(map)
                }

                OzLivenessResultCode.USER_CLOSED_LIVENESS -> {
                    promise.reject("USER_CLOSED", "User closed liveness check")
                }

                else -> {
                    promise.reject("FAILED", "Error code: $resultCode")
                }
            }
        } catch (e: Exception) {
            promise.reject("RESULT_ERROR", e.message, e)
        } finally {
            livenessPromise = null
        }
    }

    override fun onNewIntent(intent: Intent?) {}

    companion object {
        private const val REQUEST_CODE_SDK = 12345
    }
}
