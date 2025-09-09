package com.snapp

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.facebook.react.bridge.ActivityEventListener
import com.facebook.react.bridge.BaseActivityEventListener
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date

class CameraModule(reactContext: ReactApplicationContext) :
    ReactContextBaseJavaModule(reactContext) {
    override fun getName(): String {
        return "Camera"
    }

    private var mImagePickerPromise: Promise? = null
    private var mCurrentPhotoPath: String? = null

    @ReactMethod
    fun openGallery(promise: Promise) {
        val currentActivity = currentActivity
        if (currentActivity == null) {
            promise.reject("ACTIVITY_NULL", "Activity is null")
            return
        }

        mImagePickerPromise = promise
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI)
        currentActivity.startActivityForResult(intent, IMAGE_PICKER_REQUEST)
    }

    @ReactMethod
    fun openCamera(promise: Promise) {
        val currentActivity = currentActivity
        if (currentActivity == null) {
            promise.reject("ACTIVITY_NULL", "Activity is null")
            return
        }

        if (!isCameraAvailable(currentActivity)) {
            promise.reject("CAMERA_NOT_AVAILABLE", "Camera is not available on this device")
            return
        }

        mImagePickerPromise = promise
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(currentActivity.packageManager) != null) {
            try {
                val photoFile = createImageFile()
                val photoUri = FileProvider.getUriForFile(
                    currentActivity,
                    "com.snapp.fileprovider",
                    photoFile
                )
                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
                currentActivity.startActivityForResult(intent, CAMERA_CAPTURE_REQUEST)
            } catch (e: IOException) {
                promise.reject("IMAGE_FILE_ERROR", "Error creating image file")
            }
        } else {
            promise.reject("CAMERA_INTENT_ERROR", "Failed to create camera intent")
        }
    }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        val imageFileName = "JPEG_" + timeStamp + "_"

        val storageDir = File(
            Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES
            ), "CameraModule"
        )

        if (!storageDir.exists()) {
            storageDir.mkdirs()
        }

        val imageFile = File.createTempFile(
            imageFileName,
            ".jpg",
            storageDir
        )

        mCurrentPhotoPath = imageFile.absolutePath

        return imageFile
    }

    private fun isCameraAvailable(context: Context): Boolean {
        return context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA)
    }

    private val mActivityEventListener: ActivityEventListener =
        object : BaseActivityEventListener() {
            override fun onActivityResult(
                activity: Activity,
                requestCode: Int,
                resultCode: Int,
                data: Intent?
            ) {
                if (mImagePickerPromise == null) {
                    return
                }

                when (requestCode) {
                    IMAGE_PICKER_REQUEST -> {
                        if (resultCode == Activity.RESULT_OK) {
                            val selectedImageUri = data?.data
                            if (selectedImageUri != null) {
                                mImagePickerPromise?.resolve(selectedImageUri.toString())
                            } else {
                                mImagePickerPromise?.resolve(null)
                            }
                        } else if (resultCode == Activity.RESULT_CANCELED) {
                            mImagePickerPromise?.resolve(null)
                        } else {
                            mImagePickerPromise?.reject("IMAGE_PICKER_ERROR", "Unexpected result from image picker")
                        }
                    }
                    CAMERA_CAPTURE_REQUEST -> if (resultCode == Activity.RESULT_OK) {
                        val resultUri =
                            Uri.fromFile(File(mCurrentPhotoPath))
                        if (resultUri != null) {
                            mImagePickerPromise!!.resolve(resultUri.toString())
                        } else {
                            mImagePickerPromise!!.reject(
                                "IMAGE_URI_NULL",
                                "Image URI is null"
                            )
                        }
                    } else if (resultCode == Activity.RESULT_CANCELED) {
                        mImagePickerPromise?.resolve(null)
                    } else {
                        mImagePickerPromise!!.reject(
                            "IMAGE_CAPTURE_ERROR",
                            "Error capturing image"
                        )
                    }
                }
                mImagePickerPromise = null
            }
        }

    init {
        reactContext.addActivityEventListener(mActivityEventListener)
    }

    companion object {
        private const val IMAGE_PICKER_REQUEST = 1
        private const val CAMERA_CAPTURE_REQUEST = 2
    }
}