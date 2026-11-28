package com.gauravraj.gapb.network

import android.content.Context
import android.net.Uri
import com.gauravraj.gapb.notifications.NotificationHelper
import com.gauravraj.gapb.security.E2EEncryptionManager
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsClient
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Enables offline chatting & small file sharing over Bluetooth & Wi-Fi Direct
 * using Google Nearby Connections API without internet.
 */
class NearbyChatManager(private val context: Context) {

    private val client: ConnectionsClient = Nearby.getConnectionsClient(context)
    private val serviceId = "com.gauravraj.gapb.OFFLINE_MESH"

    private val _connectedEndpoints = MutableStateFlow<Map<String, String>>(emptyMap())
    val connectedEndpoints: StateFlow<Map<String, String>> = _connectedEndpoints

    private var onMessageReceived: ((peerId: String, peerName: String, decryptedText: String) -> Unit)? = null

    fun setOnMessageReceivedListener(listener: (String, String, String) -> Unit) {
        onMessageReceived = listener
    }

    fun startOfflineMesh(localDisplayName: String) {
        val advertisingOptions = AdvertisingOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build()
        client.startAdvertising(localDisplayName, serviceId, connectionLifecycleCallback, advertisingOptions)

        val discoveryOptions = DiscoveryOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build()
        client.startDiscovery(serviceId, endpointDiscoveryCallback, discoveryOptions)
    }

    fun stopOfflineMesh() {
        client.stopAdvertising()
        client.stopDiscovery()
        client.stopAllEndpoints()
    }

    fun sendEncryptedOfflineMessage(endpointId: String, plainText: String) {
        val key = E2EEncryptionManager.generateDemoSessionKey()
        val encrypted = E2EEncryptionManager.encryptText(plainText, key)
        val payload = Payload.fromBytes(encrypted.toByteArray(Charsets.UTF_8))
        client.sendPayload(endpointId, payload)
    }

    fun sendOfflineFile(endpointId: String, fileUri: Uri) {
        val pfd = context.contentResolver.openFileDescriptor(fileUri, "r") ?: return
        val payload = Payload.fromFile(pfd)
        client.sendPayload(endpointId, payload)
    }

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            client.requestConnection("GAPB_User", endpointId, connectionLifecycleCallback)
        }

        override fun onEndpointLost(endpointId: String) {
            _connectedEndpoints.value = _connectedEndpoints.value - endpointId
        }
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, connectionInfo: ConnectionInfo) {
            client.acceptConnection(endpointId, payloadCallback)
            _connectedEndpoints.value = _connectedEndpoints.value + (endpointId to connectionInfo.endpointName)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (!result.status.isSuccess) {
                _connectedEndpoints.value = _connectedEndpoints.value - endpointId
            }
        }

        override fun onDisconnected(endpointId: String) {
            _connectedEndpoints.value = _connectedEndpoints.value - endpointId
        }
    }

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            if (payload.type == Payload.Type.BYTES) {
                val encrypted = payload.asBytes()?.toString(Charsets.UTF_8) ?: return
                val key = E2EEncryptionManager.generateDemoSessionKey()
                val decrypted = E2EEncryptionManager.decryptText(encrypted, key)
                val peerName = _connectedEndpoints.value[endpointId] ?: "Nearby Friend"

                NotificationHelper.showMessageNotification(
                    context = context,
                    senderName = peerName,
                    messagePreview = decrypted,
                    isOffline = true
                )
                onMessageReceived?.invoke(endpointId, peerName, decrypted)
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }
}
