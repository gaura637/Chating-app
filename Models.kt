package com.gauravraj.gapb.data

enum class ConnectionMode {
    ONLINE,
    OFFLINE_P2P
}

data class ChatThread(
    val id: String,
    val name: String,
    val phoneOrPeerId: String,
    val lastMessage: String,
    val timestamp: String,
    val isLocked: Boolean = false,
    val isOfflinePeer: Boolean = false,
    val unreadCount: Int = 0
)

data class ChatMessage(
    val id: String,
    val chatId: String,
    val senderName: String,
    val encryptedPayload: String,
    val plainPreview: String,
    val timestamp: String,
    val isFromMe: Boolean,
    val isEncrypted: Boolean = true,
    val attachmentName: String? = null,
    val attachmentSizeKb: Int? = null,
    val mode: ConnectionMode = ConnectionMode.ONLINE
)
