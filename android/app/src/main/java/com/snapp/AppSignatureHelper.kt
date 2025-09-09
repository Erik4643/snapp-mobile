package com.snapp

import android.content.Context
import android.content.pm.PackageManager
import android.util.Base64
import android.util.Log
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException

object AppSignatureHelper {
    private const val TAG = "AppSignatureHelper"

    fun getAppSignature(context: Context): String? {
        return try {
            val packageName = context.packageName
            val packageInfo = context.packageManager.getPackageInfo(
                packageName,
                PackageManager.GET_SIGNING_CERTIFICATES
            )

            val signingInfo = packageInfo.signingInfo
            if (signingInfo == null) {
                Log.e(TAG, "SigningInfo is null")
                return null
            }

            val signatures = signingInfo.apkContentsSigners
            if (signatures.isEmpty()) {
                Log.e(TAG, "No signatures found")
                return null
            }

            for (signature in signatures) {
                val md = MessageDigest.getInstance("SHA-256")
                md.update(signature.toByteArray())
                val hashSignature = md.digest()

                // Truncate to 9 bytes to get 11 chars base64 string
                val truncatedHash = hashSignature.copyOfRange(0, 9)
                val base64Hash = Base64.encodeToString(truncatedHash, Base64.NO_PADDING or Base64.NO_WRAP)
                Log.d(TAG, "App Hash: $base64Hash")
                return base64Hash
            }
            null
        } catch (e: PackageManager.NameNotFoundException) {
            Log.e(TAG, "Package not found", e)
            null
        } catch (e: NoSuchAlgorithmException) {
            Log.e(TAG, "No SHA-256 algorithm", e)
            null
        }
    }
}
