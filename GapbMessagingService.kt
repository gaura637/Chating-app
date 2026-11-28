package com.gauravraj.gapb.notifications

import com.gauravraj.gapb.security.E2EEncryptionManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Handles incoming Online push notifications via Firebase Cloud Messaging.
 */
class GapbMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val sender = remoteMessage.data["senderName"] ?: "GAPB Contact"
        val encryptedBody = remoteMessage.data["encryptedBody"] ?: ""
        val key = E2EEncryptionManager.generateDemoSessionKey()
        val decrypted = if (encryptedBody.isNotEmpty()) {
            E2EEncryptionManager.decryptText(encryptedBody, key)
        } else {
            remoteMessage.notification?.body ?: "New encrypted message"
        }

        NotificationHelper.showMessageNotification(
            context = applicationContext,
            senderName = sender,
            messagePreview = decrypted,
            isOffline = false
        )
    }
}
