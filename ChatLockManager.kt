package com.gauravraj.gapb.security

import android.content.Context
import android.content.SharedPreferences
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class ChatLockManager(context: Context) {

    private val prefs: SharedPreferences

    init {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        prefs = EncryptedSharedPreferences.create(
            context,
            "gapb_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun savePin(pin: String) {
        prefs.edit().putString("chat_lock_pin", pin).apply()
    }

    fun getPin(): String {
        return prefs.getString("chat_lock_pin", "1234") ?: "1234"
    }

    fun verifyPin(inputPin: String): Boolean {
        return inputPin == getPin()
    }

    fun isChatLocked(chatId: String): Boolean {
        return prefs.getBoolean("lock_$chatId", false)
    }

    fun setChatLocked(chatId: String, locked: Boolean) {
        prefs.edit().putBoolean("lock_$chatId", locked).apply()
    }

    fun setLoggedInPhone(phone: String) {
        prefs.edit().putString("logged_in_phone", phone).apply()
    }

    fun getLoggedInPhone(): String? {
        return prefs.getString("logged_in_phone", null)
    }

    fun isVibrationEnabled(): Boolean {
        return prefs.getBoolean("vibration_enabled", true)
    }

    fun setVibrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("vibration_enabled", enabled).apply()
    }

    fun canUseBiometric(context: Context): Boolean {
        val manager = BiometricManager.from(context)
        return manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
            BiometricManager.BIOMETRIC_SUCCESS
    }

    fun promptBiometricUnlock(
        activity: FragmentActivity,
        chatName: String,
        onSuccess: () -> Unit,
        onFallbackToPin: () -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onFallbackToPin()
                }
            }
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock $chatName")
            .setSubtitle("GAPB Secure Chat Lock")
            .setNegativeButtonText("Use PIN")
            .build()
        biometricPrompt.authenticate(promptInfo)
    }
}
