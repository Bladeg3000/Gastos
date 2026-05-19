package com.expense.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class PreferencesManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun savePinHash(hash: String) {
        prefs.edit().putString(PIN_HASH_KEY, hash).apply()
    }

    fun getPinHash(): String? {
        return prefs.getString(PIN_HASH_KEY, null)
    }

    fun isPinSet(): Boolean {
        return prefs.contains(PIN_HASH_KEY)
    }

    fun clearPin() {
        prefs.edit().remove(PIN_HASH_KEY).apply()
    }

    companion object {
        private const val PIN_HASH_KEY = "pin_hash"
    }
}
