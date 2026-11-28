package com.gauravraj.gapb.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

object ShareAppHelper {

    fun shareAppInvite(context: Context) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Join me on GAPB!")
            putExtra(
                Intent.EXTRA_TEXT,
                "Hey! Chat with me online & offline with End-to-End Encryption on GAPB (Made by Gaurav Raj). Ask me for the APK or download it to join!"
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share GAPB with Friends"))
    }

    /**
     * Copies the installed GAPB APK to cache and shares it directly via Bluetooth/Nearby/WhatsApp.
     */
    fun shareInstalledApk(context: Context) {
        try {
            val sourceApk = File(context.applicationInfo.sourceDir)
            val destApk = File(context.cacheDir, "GAPB_v1.0.apk")
            sourceApk.copyTo(destApk, overwrite = true)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                destApk
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Send GAPB APK to Friend"))
        } catch (e: Exception) {
            shareAppInvite(context)
        }
    }
}
