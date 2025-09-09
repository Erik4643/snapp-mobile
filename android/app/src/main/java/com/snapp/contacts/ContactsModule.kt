package com.snapp.contacts

import android.database.Cursor
import android.provider.ContactsContract
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod

class ContactsModule(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {

    override fun getName(): String {
        return "Contacts"
    }

    @ReactMethod
    fun getContacts(promise: Promise) {
        val context = reactApplicationContext
        val contactsList = Arguments.createArray()

        try {
            val contentResolver = context.contentResolver
            val cursor: Cursor? = contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null,
                null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
            )

            cursor?.use {
                while (it.moveToNext()) {
                    val name = it.getString(0)
                    val phoneNumber = it.getString(1)

                    val contactMap = Arguments.createMap()
                    contactMap.putString("name", name)
                    contactMap.putString("phoneNumber", phoneNumber)
                    contactsList.pushMap(contactMap)
                }
            }

            promise.resolve(contactsList)
        } catch (e: Exception) {
            promise.reject("GET_CONTACTS_ERROR", "Failed to get contacts: ${e.message}")
        }
    }
}
